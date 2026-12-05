package com.sonora.player.domain.lyrics

data class LrcLine(
    val timeMs: Long,
    val text: String
)

object LrcParser {
    private val timestampRegex = Regex("""\[(\d{1,3}):(\d{2})(?:[.:](\d{1,3}))?]""")
    private val offsetRegex = Regex("""\[offset:\s*([+-]?\d+)\s*]""", RegexOption.IGNORE_CASE)

    fun parse(raw: String): List<LrcLine> {
        if (raw.isBlank()) return emptyList()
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
            return lines.sortedBy { it.timeMs }
        }

        return raw.lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .mapIndexed { idx, text -> LrcLine(timeMs = idx * 4000L, text = text) }
    }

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
