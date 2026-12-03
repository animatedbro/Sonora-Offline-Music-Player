package com.sonora.player.ui.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.util.Random

object PortraitCatalog {
    private fun listAllPortraits(context: Context): List<String> = runCatching {
        context.assets.list("portraits")
            ?.filter { it.endsWith(".webp") }
            ?.sorted()
            ?: emptyList()
    }.getOrDefault(emptyList())

    /**
     * Returns [count] distinct character portraits (one per character group when available)
     * seeded by [dateKey], so each card in today's pack gets a different character reacting to it
     * and refreshes every new day.
     */
    fun dailyPackPortraits(context: Context, dateKey: String, count: Int = 5): List<String> {
        val all = listAllPortraits(context)
        if (all.isEmpty()) return emptyList()
        val grouped = all.groupBy { it.substringBefore("_") }.values.toMutableList()
        val rng = Random(dateKey.hashCode().toLong() * 1315423911L + 97L)
        grouped.shuffle(rng)

        val picked = mutableListOf<String>()
        var idx = 0
        while (picked.size < count && grouped.isNotEmpty()) {
            val group = grouped[idx % grouped.size]
            val choice = group[rng.nextInt(group.size)]
            val uri = "file:///android_asset/portraits/$choice"
            if (uri !in picked || picked.size >= all.size) {
                picked.add(uri)
            }
            idx++
        }
        return picked
    }

    /**
     * Returns one random character portrait for Insights, changing each day.
     */
    fun dailyInsightsPortrait(context: Context, dateKey: String): String? {
        val all = listAllPortraits(context)
        if (all.isEmpty()) return null
        val rng = Random(dateKey.hashCode().toLong() * 2654435761L + 17L)
        val choice = all[rng.nextInt(all.size)]
        return "file:///android_asset/portraits/$choice"
    }

    fun packReaction(cardIndex: Int, isFreshPick: Boolean, genre: String, dateKey: String): String {
        val freshLines = listOf(
            "NEW OBSESSION!",
            "FRESH FIND!",
            "TRUST THIS ONE!",
            "HIDDEN GEM!",
            "PURE HEAT!"
        )
        val rotationLines = listOf(
            "CERTIFIED BOP!",
            "ALL-OUT PLAY!",
            "RUN IT BACK!",
            "NEEDS MAX VOL!",
            "TIMELESS VIBE!"
        )
        val g = genre.takeIf { it.isNotBlank() && !it.equals("Unknown", ignoreCase = true) }
        val pool = if (isFreshPick) freshLines else rotationLines
        val rng = Random(dateKey.hashCode().toLong() + cardIndex * 37L)
        val base = pool[rng.nextInt(pool.size)]
        return if (g != null && cardIndex % 2 == 1) "${g.uppercase()} HIT!" else base
    }

    fun insightsReaction(
        totalMinutes: Int,
        uniqueSongs: Int,
        topArtist: String?,
        monthLabel: String,
        dateKey: String
    ): String {
        val rng = Random(dateKey.hashCode().toLong() + totalMinutes * 13L)
        val artistPart = topArtist?.takeIf { it.isNotBlank() }
        val options = buildList {
            if (totalMinutes >= 600 && artistPart != null) {
                add("${totalMinutes} mins in $monthLabel?! $artistPart practically owns your headphones!")
            } else if (totalMinutes >= 120) {
                add("${totalMinutes} minutes locked in for $monthLabel — your taste is undefeated!")
            } else {
                add("Warming up $monthLabel with ${totalMinutes}m so far — let's keep the streak rolling!")
            }
            if (uniqueSongs >= 30) {
                add("$uniqueSongs different tracks explored! You never stay on one lane for long.")
            } else if (artistPart != null) {
                add("$artistPart at #1 in $monthLabel? Honestly, elite taste.")
            }
        }
        return options[rng.nextInt(options.size)]
    }
}

@Composable
fun CharacterPortraitImage(
    assetUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    alignment: Alignment = Alignment.BottomEnd
) {
    if (assetUri.isNullOrBlank()) return
    val context = LocalContext.current
    val request = remember(assetUri) {
        ImageRequest.Builder(context)
            .data(assetUri)
            .crossfade(160)
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = contentDescription,
        contentScale = ContentScale.Fit,
        alignment = alignment,
        modifier = modifier
    )
}
