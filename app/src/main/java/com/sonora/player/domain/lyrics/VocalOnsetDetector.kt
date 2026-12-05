package com.sonora.player.domain.lyrics

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import com.sonora.player.data.local.entity.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class VocalTimingProfile(
    val firstVocalMs: Long = 0L,
    /** Normalized vocal-active timestamps (ms) across the track for plain-text lyric alignment */
    val activeVocalSlotsMs: List<Long> = emptyList(),
    val isComplete: Boolean = false
)

/**
 * Instant, precision offline vocal detector using a 2nd-order Biquad Bandpass (300 Hz - 2800 Hz).
 * Emits [firstVocalMs] immediately the moment sustained vocals enter (no waiting for 45s scan),
 * then streams the full-track vocal activity map so plain-text lyrics follow verses, choruses,
 * and pause through instrumental breaks.
 */
object VocalOnsetDetector {
    private val cache = ConcurrentHashMap<Long, VocalTimingProfile>()

    private class Biquad(b0: Double, b1: Double, b2: Double, a1: Double, a2: Double) {
        private val nb0 = b0.toFloat()
        private val nb1 = b1.toFloat()
        private val nb2 = b2.toFloat()
        private val na1 = a1.toFloat()
        private val na2 = a2.toFloat()
        private var x1 = 0f; private var x2 = 0f
        private var y1 = 0f; private var y2 = 0f

        fun process(x: Float): Float {
            val y = nb0 * x + nb1 * x1 + nb2 * x2 - na1 * y1 - na2 * y2
            x2 = x1; x1 = x
            y2 = y1; y1 = y
            return y
        }
    }

    private fun makeHighPass(sr: Double, freq: Double, q: Double = 0.707): Biquad {
        val w0 = 2.0 * PI * freq / sr
        val alpha = sin(w0) / (2.0 * q)
        val c = cos(w0)
        val a0 = 1.0 + alpha
        return Biquad((1.0 + c) / 2.0 / a0, -(1.0 + c) / a0, (1.0 + c) / 2.0 / a0, -2.0 * c / a0, (1.0 - alpha) / a0)
    }

    private fun makeLowPass(sr: Double, freq: Double, q: Double = 0.707): Biquad {
        val w0 = 2.0 * PI * freq / sr
        val alpha = sin(w0) / (2.0 * q)
        val c = cos(w0)
        val a0 = 1.0 + alpha
        return Biquad((1.0 - c) / 2.0 / a0, (1.0 - c) / a0, (1.0 - c) / a0, -2.0 * c / a0, (1.0 - alpha) / a0)
    }

    fun observeVocalTiming(context: Context, song: SongEntity): Flow<VocalTimingProfile> = flow {
        cache[song.id]?.let {
            emit(it)
            if (it.isComplete) return@flow
        }

        val uri = Uri.parse(song.contentUri)
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(context, uri, null)
            var audioTrack = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrack = i
                    format = fmt
                    break
                }
            }
            if (audioTrack < 0 || format == null) {
                emit(VocalTimingProfile(0L, emptyList(), true))
                return@flow
            }

            extractor.selectTrack(audioTrack)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: run {
                emit(VocalTimingProfile(0L, emptyList(), true))
                return@flow
            }
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val hp300 = makeHighPass(sampleRate.toDouble(), 300.0)
            val lp2800 = makeLowPass(sampleRate.toDouble(), 2800.0)

            val frameMs = 120L
            val samplesPerFrame = (sampleRate * (frameMs / 1000.0)).toInt().coerceAtLeast(960)
            val maxScanMs = minOf(song.durationMs.coerceAtLeast(45_000L), 360_000L)

            val frameScores = mutableListOf<Double>()
            var baseline = 0.0
            var baselineReady = false
            var firstVocalMs: Long? = null
            var consecutiveVocal = 0

            var totSq = 0.0
            var vocSq = 0.0
            var count = 0
            var inputDone = false
            var outputDone = false
            val info = MediaCodec.BufferInfo()

            while (!outputDone && frameScores.size * frameMs < maxScanMs) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(4000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            if (size < 0 || extractor.sampleTime / 1000L > maxScanMs) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 4000)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        outBuf.order(ByteOrder.LITTLE_ENDIAN)
                        val shortBuf = outBuf.asShortBuffer()
                        var i = 0
                        while (i < shortBuf.remaining()) {
                            var mono = 0f
                            for (ch in 0 until channels) {
                                if (i < shortBuf.remaining()) {
                                    mono += shortBuf.get(i) / 32768f
                                    i++
                                }
                            }
                            mono /= channels

                            val voc = lp2800.process(hp300.process(mono))
                            totSq += (mono * mono).toDouble()
                            vocSq += (voc * voc).toDouble()
                            count++

                            if (count >= samplesPerFrame) {
                                val totRms = sqrt(totSq / count).coerceAtLeast(1e-5)
                                val vocRms = sqrt(vocSq / count)
                                val ratio = (vocRms / totRms).coerceIn(0.0, 1.0)
                                val score = vocRms * (0.35 + 0.65 * ratio)
                                frameScores.add(score)

                                // Establish intro baseline from first ~1.0s (frames 2..9)
                                if (!baselineReady && frameScores.size >= 10) {
                                    val sorted = frameScores.subList(2, 10).sorted()
                                    baseline = sorted[sorted.size / 2].coerceAtLeast(0.0012)
                                    baselineReady = true
                                }

                                // Instant early detection of first vocal entry!
                                if (baselineReady && firstVocalMs == null) {
                                    val instantThresh = maxOf(baseline * 1.90, 0.018)
                                    if (score >= instantThresh) {
                                        consecutiveVocal++
                                        if (consecutiveVocal >= 3) { // 360ms sustained vocal
                                            val onsetFrame = (frameScores.size - 3).coerceAtLeast(0)
                                            val detected = onsetFrame * frameMs
                                            firstVocalMs = if (detected >= 1200L) detected else 0L
                                            val interim = VocalTimingProfile(firstVocalMs!!, emptyList(), isComplete = false)
                                            cache[song.id] = interim
                                            emit(interim)
                                        }
                                    } else {
                                        consecutiveVocal = 0
                                    }
                                }

                                totSq = 0.0
                                vocSq = 0.0
                                count = 0
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                } else if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone) {
                    break
                }
            }

            // Build vocal-active slots across the full song for plain-text alignment
            val finalOnset = firstVocalMs ?: 0L
            val activeSlots = if (frameScores.isNotEmpty()) {
                val peak = frameScores.maxOrNull() ?: baseline
                val activeThresh = maxOf(baseline * 1.55, peak * 0.28)
                val startFrame = (finalOnset / frameMs).toInt().coerceIn(0, frameScores.size)
                (startFrame until frameScores.size)
                    .filter { frameScores[it] >= activeThresh }
                    .map { it * frameMs }
            } else emptyList()

            val finalProfile = VocalTimingProfile(
                firstVocalMs = finalOnset,
                activeVocalSlotsMs = activeSlots,
                isComplete = true
            )
            cache[song.id] = finalProfile
            emit(finalProfile)
        } catch (_: Throwable) {
            emit(VocalTimingProfile(0L, emptyList(), true))
        } finally {
            runCatching { codec?.stop(); codec?.release() }
            runCatching { extractor.release() }
        }
    }.flowOn(Dispatchers.IO)
}
