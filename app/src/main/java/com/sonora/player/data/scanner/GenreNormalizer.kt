package com.sonora.player.data.scanner

import java.util.Locale

object GenreNormalizer {
    private val canonicalMap = mapOf(
        "hiphop" to "Hip Hop",
        "hip hop" to "Hip Hop",
        "hip-hop" to "Hip Hop",
        "rap" to "Hip Hop",
        "rnb" to "R&B",
        "r&b" to "R&B",
        "rhythm and blues" to "R&B",
        "lofi" to "Lo-Fi",
        "lo-fi" to "Lo-Fi",
        "lo fi" to "Lo-Fi",
        "synthpop" to "Synth-Pop",
        "synth-pop" to "Synth-Pop",
        "synthwave" to "Synthwave",
        "alt rock" to "Alternative Rock",
        "alternative" to "Alternative",
        "alternative rock" to "Alternative Rock",
        "indie rock" to "Indie Rock",
        "indie pop" to "Indie Pop",
        "electronic" to "Electronic",
        "edm" to "Electronic",
        "electro" to "Electronic",
        "dnb" to "Drum & Bass",
        "drum and bass" to "Drum & Bass",
        "drum & bass" to "Drum & Bass",
        "kpop" to "K-Pop",
        "k-pop" to "K-Pop",
        "jpop" to "J-Pop",
        "j-pop" to "J-Pop",
        "soundtrack" to "Soundtrack",
        "ost" to "Soundtrack",
        "classic rock" to "Classic Rock",
        "hard rock" to "Hard Rock",
        "post rock" to "Post-Rock",
        "post-rock" to "Post-Rock",
        "folk" to "Folk",
        "acoustic" to "Acoustic",
        "jazz" to "Jazz",
        "classical" to "Classical",
        "ambient" to "Ambient",
        "metal" to "Metal",
        "heavy metal" to "Metal",
        "pop" to "Pop",
        "rock" to "Rock",
        "soul" to "Soul",
        "blues" to "Blues",
        "punk" to "Punk",
        "latin" to "Latin",
        "unknown" to "Unknown Genre",
        "other" to "Unknown Genre"
    )

    fun normalize(raw: String?, customAliases: Map<String, String> = emptyMap()): String {
        val cleaned = raw?.trim()?.replace(Regex("\\\\s+"), " ")
            ?.removeSurrounding("(", ")")
            ?.trim()
            .orEmpty()
        if (cleaned.isBlank() || cleaned.equals("<unknown>", ignoreCase = true)) {
            return "Unknown Genre"
        }
        val custom = customAliases[cleaned.lowercase(Locale.ROOT)]
        if (!custom.isNullOrBlank()) return custom

        val key = cleaned.lowercase(Locale.ROOT)
            .replace("_", " ")
            .replace(Regex("\\\\s+"), " ")
        canonicalMap[key]?.let { return it }

        val collapsed = key.replace("-", "").replace(" ", "")
        canonicalMap[collapsed]?.let { return it }

        // Title-case fallback
        return cleaned.split(" ").joinToString(" ") { word ->
            if (word.isEmpty()) word
            else word.replaceFirstChar { it.titlecase(Locale.ROOT) }
        }
    }
}
