package com.sonora.player

import com.sonora.player.data.scanner.GenreNormalizer
import org.junit.Assert.assertEquals
import org.junit.Test

class GenreNormalizerTest {

    @Test
    fun `normalizes common hip hop and rnb variants`() {
        assertEquals("Hip Hop", GenreNormalizer.normalize("hip-hop"))
        assertEquals("Hip Hop", GenreNormalizer.normalize("hiphop"))
        assertEquals("Hip Hop", GenreNormalizer.normalize("Hip Hop"))
        assertEquals("R&B", GenreNormalizer.normalize("rnb"))
        assertEquals("Lo-Fi", GenreNormalizer.normalize("lo fi"))
        assertEquals("Unknown Genre", GenreNormalizer.normalize(null))
        assertEquals("Unknown Genre", GenreNormalizer.normalize("<unknown>"))
    }
}
