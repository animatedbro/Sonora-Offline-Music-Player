package com.sonora.player.ui.util

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.os.Build
import com.sonora.player.data.local.entity.SongEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class AudioQualityBadge(
    val codec: String,
    val detail: String,
    val isHiRes: Boolean,
    val isAtmos: Boolean
)

object AudioQualityHelper {
    private val cache = ConcurrentHashMap<Long, AudioQualityBadge>()

    suspend fun resolve(context: Context, song: SongEntity): AudioQualityBadge = withContext(Dispatchers.IO) {
        cache[song.id]?.let { return@withContext it }

        val ext = song.filePath.substringAfterLast('.', "").lowercase()
        val mime = song.mimeType.lowercase()

        var codec = when {
            "eac3" in mime || ext in setOf("eac3", "ec3") -> "ATMOS · EAC3"
            "ac3" in mime || ext == "ac3" -> "DOLBY AC3"
            "flac" in mime || ext == "flac" -> "FLAC"
            "alac" in mime || ext == "alac" -> "ALAC"
            "opus" in mime || ext == "opus" -> "OPUS"
            "wav" in mime || ext == "wav" -> "WAV"
            "ogg" in mime || ext == "ogg" -> "OGG"
            "aac" in mime || "mp4" in mime || ext in setOf("m4a", "aac") -> "AAC"
            "mpeg" in mime || ext == "mp3" -> "MP3"
            else -> ext.uppercase().ifBlank { "AUDIO" }
        }

        var sampleRateHz = 0
        var bitrateBps = 0
        var bitDepth = 0
        var isAtmos = codec.startsWith("ATMOS")

        val extractor = MediaExtractor()
        runCatching {
            extractor.setDataSource(context, Uri.parse(song.contentUri), null)
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val trackMime = fmt.getString(MediaFormat.KEY_MIME)?.lowercase() ?: ""
                if (trackMime.startsWith("audio/")) {
                    if ("eac3-joc" in trackMime || "eac3" in trackMime) {
                        codec = "ATMOS · EAC3"
                        isAtmos = true
                    } else if ("alac" in trackMime) {
                        codec = "ALAC"
                    } else if ("flac" in trackMime) {
                        codec = "FLAC"
                    } else if ("opus" in trackMime) {
                        codec = "OPUS"
                    }
                    if (fmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                        sampleRateHz = fmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    }
                    if (fmt.containsKey(MediaFormat.KEY_BIT_RATE)) {
                        bitrateBps = fmt.getInteger(MediaFormat.KEY_BIT_RATE)
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && fmt.containsKey("bits-per-sample")) {
                        bitDepth = fmt.getInteger("bits-per-sample")
                    }
                    break
                }
            }
        }
        runCatching { extractor.release() }

        val estKbps = when {
            bitrateBps > 0 -> bitrateBps / 1000
            song.durationMs > 0 && song.sizeBytes > 0 -> ((song.sizeBytes * 8L) / song.durationMs).toInt()
            else -> 0
        }

        val srText = when {
            sampleRateHz >= 1000 -> {
                val khz = sampleRateHz / 1000.0
                if (khz % 1.0 == 0.0) "${khz.toInt()}kHz" else String.format("%.1fkHz", khz)
            }
            else -> ""
        }

        val isLossless = codec in setOf("FLAC", "ALAC", "WAV")
        val isHiRes = isLossless || sampleRateHz >= 48_000

        val detailParts = buildList {
            if (bitDepth > 0) add("${bitDepth}-bit")
            if (srText.isNotBlank()) add(srText)
            if (!isLossless && estKbps > 0) add("${estKbps} kbps")
            else if (isLossless && estKbps > 0 && bitDepth == 0) add("${estKbps} kbps")
        }

        val badge = AudioQualityBadge(
            codec = codec,
            detail = detailParts.joinToString(" · "),
            isHiRes = isHiRes,
            isAtmos = isAtmos
        )
        cache[song.id] = badge
        badge
    }
}
