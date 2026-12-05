package com.sonora.player.domain.lyrics

data class LrcLine(
    val timeMs: Long,
    val text: String
)

data class ParsedLrc(
    val lines: List<LrcLine>,
    val isSynced: Boolean
)

object LrcParser {
    private val timestampRegex = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
    private val offsetRegex = Regex("""\[offset:\s*([+-]?\d+)\s*]""", RegexOption.IGNORE_CASE)

    fun parseWithMeta(
        raw: String,
        songDurationMs: Long = 0L,
        vocalStartMs: Long = 0L,
        activeVocalSlotsMs: List<Long> = emptyList()
    ): ParsedLrc {
        if (raw.isBlank()) return ParsedLrc(emptyList(), isSynced = false)
        val lines = mutableListOf<LrcLine>()
        var hasTimestamps = false
        var fileOffsetMs = 0L

        raw.lines().forEach { line ->
            offsetRegex.find(line)?.let { m ->
                fileOffsetMs = m.groupValues[1].toLongOrNull() ?: 0L
            }
            val matches = timestampRegex.findAll(line).toList()
            if (matches.isNotEmpty()) {
                hasTimestamps = true
                val lyricText = line.replace(timestampRegex, "").trim()
                if (lyricText.isNotBlank()) {
                    matches.forEach { m ->
                        val min = m.groupValues[1].toLongOrNull() ?: 0L
                        val sec = m.groupValues[2].toLongOrNull() ?: 0L
                        val fracStr = m.groupValues[3]
                        val ms = when (fracStr.length) {
                            1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                            2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                            3 -> fracStr.toLongOrNull() ?: 0L
                            else -> 0L
                        }
                        val totalMs = (min * 60_000L + sec * 1000L + ms - fileOffsetMs).coerceAtLeast(0L)
                        lines.add(LrcLine(totalMs, lyricText))
                    }
                }
            }
        }

        if (hasTimestamps && lines.isNotEmpty()) {
            return ParsedLrc(lines.sortedBy { it.timeMs }, isSynced = true)
        }

        // Plain-text lyrics: start cleanly at vocalStartMs and pace across actual remaining track duration
        val plainLines = raw.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (plainLines.isEmpty()) return ParsedLrc(emptyList(), isSynced = false)

        val startMs = vocalStartMs.coerceAtLeast(0L)
        val timed = if (activeVocalSlotsMs.size >= plainLines.size * 2) {
            // Map lines proportionally across real vocal-active frames (automatically pausing through instrumental breaks)
            plainLines.mapIndexed { idx, text ->
                val slotIdx = ((idx.toFloat() / plainLines.size.toFloat()) * activeVocalSlotsMs.size).toInt()
                    .coerceIn(0, activeVocalSlotsMs.lastIndex)
                LrcLine(timeMs = activeVocalSlotsMs[slotIdx], text = text)
            }
        } else {
            val usableEndMs = if (songDurationMs > startMs + 5000L) songDurationMs - 4000L else startMs + plainLines.size * 4000L
            val stepMs = ((usableEndMs - startMs) / plainLines.size.coerceAtLeast(1)).coerceIn(2200L, 6500L)
            plainLines.mapIndexed { idx, text ->
                LrcLine(timeMs = startMs + idx * stepMs, text = text)
            }
        }
        return ParsedLrc(timed, isSynced = false)
    }

    fun parse(raw: String, songDurationMs: Long = 0L, vocalStartMs: Long = 0L, activeVocalSlotsMs: List<Long> = emptyList()): List<LrcLine> =
        parseWithMeta(raw, songDurationMs, vocalStartMs, activeVocalSlotsMs).lines

    fun findActiveIndex(lines: List<LrcLine>, positionMs: Long, syncOffsetMs: Long = 0L): Int {
        if (lines.isEmpty()) return -1
        val effectivePos = positionMs + syncOffsetMs
        if (effectivePos < lines[0].timeMs) return -1
        var active = 0
        for (i in lines.indices) {
            if (lines[i].timeMs <= effectivePos) active = i else break
        }
        return active
    }
}
