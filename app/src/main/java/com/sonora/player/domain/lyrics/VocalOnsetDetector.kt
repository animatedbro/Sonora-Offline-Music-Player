package com.sonora.player.domain.lyrics

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import com.sonora.player.data.local.entity.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Offline vocal-onset detector using MediaExtractor + MediaCodec.
 * Scans up to the first 45 seconds of a track in 200ms frames, applying a simple
 * band-emphasizing differentiator (isolating mid-range vocal energy over sub-bass/chords)
 * to locate when singing begins after an instrumental intro.
 */
object VocalOnsetDetector {
    private val cache = ConcurrentHashMap<Long, Long>()

    suspend fun detectFirstVocalMs(context: Context, song: SongEntity): Long = withContext(Dispatchers.IO) {
        cache[song.id]?.let { return@withContext it }

        val detected = runCatching { analyzeIntro(context, Uri.parse(song.contentUri), song.durationMs) }
            .getOrDefault(0L)
        cache[song.id] = detected
        detected
    }

    private fun analyzeIntro(context: Context, uri: Uri, songDurationMs: Long): Long {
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
            if (audioTrack < 0 || format == null) return 0L

            extractor.selectTrack(audioTrack)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return 0L
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val maxAnalyzeMs = minOf(45_000L, (songDurationMs * 0.45).toLong().coerceAtLeast(15_000L))
            val samplesPerWindow = (sampleRate * 0.2).toInt().coerceAtLeast(1600) // 200ms window
            val windowEnergies = mutableListOf<Double>()

            var accSq = 0.0
            var accCount = 0
            var prevSample = 0f
            var prevDiff = 0f
            var inputDone = false
            var outputDone = false
            val info = MediaCodec.BufferInfo()

            while (!outputDone && windowEnergies.size * 200L < maxAnalyzeMs) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val size = extractor.readSampleData(inBuf, 0)
                            if (size < 0 || extractor.sampleTime / 1000L > maxAnalyzeMs) {
                                codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(inIdx, 0, size, extractor.sampleTime, 0)
                                extractor.advance()
                            }
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 5000)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        outBuf.order(ByteOrder.LITTLE_ENDIAN)
                        val shortBuf = outBuf.asShortBuffer()
                        var i = 0
                        while (i < shortBuf.remaining()) {
                            // Downmix to mono
                            var mono = 0f
                            for (ch in 0 until channels) {
                                if (i < shortBuf.remaining()) {
                                    mono += shortBuf.get(i) / 32768f
                                    i++
                                }
                            }
                            mono /= channels

                            // Simple band-pass proxy: high-pass (diff) + mild smoothing attenuates deep bass & harsh hiss
                            val hp = mono - 0.85f * prevSample
                            prevSample = mono
                            val bp = 0.55f * hp + 0.45f * prevDiff
                            prevDiff = bp

                            accSq += (bp * bp).toDouble()
                            accCount++
                            if (accCount >= samplesPerWindow) {
                                windowEnergies.add(sqrt(accSq / accCount))
                                accSq = 0.0
                                accCount = 0
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                } else if (outIdx == MediaCodec.INFO_TRY_AGAIN_LATER && inputDone) {
                    break
                }
            }

            if (windowEnergies.size < 10) return 0L

            // First 1.6s baseline (skipping initial 400ms silence/fade)
            val baselineSlice = windowEnergies.subList(2, minOf(10, windowEnergies.size))
            val sortedBase = baselineSlice.sorted()
            val baseline = sortedBase[sortedBase.size / 2].coerceAtLeast(0.002)
            val peak = windowEnergies.maxOrNull() ?: baseline

            // If intro is already near peak energy (track starts with full vocals/band immediately), onset = 0ms
            if (baseline >= peak * 0.62) return 0L

            val threshold = maxOf(baseline * 1.95, peak * 0.44)
            // Require 3 consecutive 200ms windows (600ms sustained vocal presence) above threshold
            for (w in 2 until windowEnergies.size - 2) {
                if (windowEnergies[w] >= threshold &&
                    windowEnergies[w + 1] >= threshold * 0.92 &&
                    windowEnergies[w + 2] >= threshold * 0.90
                ) {
                    val detectedMs = w * 200L
                    return if (detectedMs >= 1600L) detectedMs else 0L
                }
            }
            return 0L
        } finally {
            runCatching { codec?.stop(); codec?.release() }
            runCatching { extractor.release() }
        }
    }
}
