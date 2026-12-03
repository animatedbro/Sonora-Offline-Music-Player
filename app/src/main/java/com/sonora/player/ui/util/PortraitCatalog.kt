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
import com.sonora.player.domain.stats.WrappedReport
import java.util.Random

object PortraitCatalog {
    private fun listAllPortraits(context: Context): List<String> = runCatching {
        context.assets.list("portraits")
            ?.filter { it.endsWith(".webp") }
            ?.sorted()
            ?: emptyList()
    }.getOrDefault(emptyList())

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

    fun dailyInsightsPortrait(context: Context, dateKey: String): String? {
        val all = listAllPortraits(context)
        if (all.isEmpty()) return null
        val rng = Random(dateKey.hashCode().toLong() * 2654435761L + 17L)
        val choice = all[rng.nextInt(all.size)]
        return "file:///android_asset/portraits/$choice"
    }

    /**
     * Returns [count] random portraits for Wrapped, seeded by [year] so each year gets
     * a completely different set of portraits across slides.
     */
    fun wrappedPortraits(context: Context, year: Int, count: Int = 10): List<String> {
        val all = listAllPortraits(context)
        if (all.isEmpty()) return emptyList()
        val rng = Random(year.toLong() * 9973L + 53L)
        val shuffled = all.toMutableList().apply { shuffle(rng) }
        return List(count) { idx ->
            "file:///android_asset/portraits/${shuffled[idx % shuffled.size]}"
        }
    }

    fun wrappedReaction(slideIndex: Int, report: WrappedReport): String = when (slideIndex) {
        0 -> "Ready to see what you had on loop all year?!"
        1 -> "${report.totalMinutes} minutes?! Your headphones deserve a medal."
        2 -> "${report.topGenre} really had you in a total chokehold this year!"
        3 -> "${report.topArtists.firstOrNull()?.artistName ?: "Your #1 artist"} owes you a thank-you card!"
        4 -> "Played '${report.topSongs.firstOrNull()?.title ?: "that track"}' until the replay button cried!"
        5 -> "Look at that genre spread—zero skips, pure main-character energy."
        6 -> "${report.busiestDayMinutes} mins on ${report.busiestDayLabel}? Were you okay or ascending?!"
        7 -> "${report.uniqueSongsCount} tracks across ${report.uniqueArtistsCount} artists—you actually explore!"
        8 -> "'${report.personality.title}'—yeah, that fits you way too well."
        else -> "What a year! Same time next December?"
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

    /**
     * Picks a truly random portrait + random reaction dialogue every time a created playlist is opened.
     * 116 distinct lines spanning mean, playful, embarrassing, banterful, spiteful, positive, happy,
     * sad, disgusted, bashful, and flirty tones.
     */
    fun randomPlaylistPortraitAndDialogue(
        context: Context,
        playlistName: String,
        songCount: Int
    ): Pair<String?, String> {
        val all = listAllPortraits(context)
        val rng = Random(System.nanoTime())
        val portraitUri = if (all.isNotEmpty()) {
            "file:///android_asset/portraits/${all[rng.nextInt(all.size)]}"
        } else null

        val name = playlistName.ifBlank { "this playlist" }
        val dialogues = listOf(
            // Playful (1-11)
            "Oh, opening '$name' again? Don't act like you weren't just humming it!",
            "Alright DJ, show me what '$name' has been hiding.",
            "Every time you tap '$name', I already know the volume's going up.",
            "Careful, '$name' is dangerously close to becoming your whole personality.",
            "$songCount tracks in '$name'? Someone's been busy curating!",
            "Let's see if '$name' actually slaps or if you're bluffing.",
            "I'm judging every single transition in '$name' today—impress me!",
            "You really named it '$name' with a straight face, huh?",
            "Spoiler alert: you're still gonna skip to track 3.",
            "Peak aux-cord energy right here in '$name'.",
            "Okay, '$name' actually looks kinda fun—don't let it go to your head!",
            // Mean (12-22)
            "Whoa… '$name' is a bold choice to admit to publicly.",
            "You made '$name' on purpose? Bold. Questionable, but bold.",
            "I've seen better tracklists on an elevator.",
            "Honestly, '$name' feels like a cry for help.",
            "Please tell me nobody else has to hear '$name' on speaker.",
            "Did you hit shuffle on your regrets and call it '$name'?",
            "Not a single skip? Yeah, right. Keep telling yourself that.",
            "This playlist has 'I peak at 2 AM' written all over it.",
            "You really looked at $songCount songs and said 'yep, masterpiece'?",
            "I'm only staying in '$name' because I can't walk out of the app.",
            "Even my headphones are side-eyeing '$name' right now.",
            // Embarrassing (23-32)
            "Wait—you STILL listen to half the stuff in '$name'?!",
            "Imagine someone borrowing your phone and opening '$name'… yikes!",
            "You're blushing just looking at track #1, aren't you?",
            "Please never let the group chat find out '$name' exists.",
            "Oh, this is your secret 'sing in the shower' playlist, isn't it?",
            "Don't worry, your guilty pleasures in '$name' are safe with me… maybe.",
            "Why does '$name' feel like reading your 2 AM diary?",
            "I caught you smiling at that cringe track—you can't hide it!",
            "Lock the screen if anyone walks by while '$name' is playing!",
            "This is maximum 'caught lip-syncing at a red light' energy.",
            // Banterful (33-43)
            "Let me guess: you'll play one song from '$name' and get distracted.",
            "Oh look, the self-proclaimed music critic is back in '$name'.",
            "Ten bucks says you've reordered '$name' three times this week.",
            "Is '$name' a mood, or just an excuse to avoid your queue?",
            "Look at you pretending '$name' isn't 80% one artist.",
            "Ah yes, '$name'—the finest collection of 'trust me, it gets good at 1:15'.",
            "You and '$name' have a very complicated relationship, don't you?",
            "Go ahead, press play. I'll keep score of how fast you skip.",
            "Wait, did you actually finish building '$name' or just abandon it here?",
            "Another day, another dramatic stare out the window to '$name'.",
            "Sure, blame the algorithm—oh wait, YOU made '$name'!",
            // Spiteful (44-53)
            "Fine. Play '$name'. See if I care.",
            "Oh, you picked '$name' over Daily Five? Rude, honestly.",
            "I spent all day curating recommendations and you run back to '$name'?!",
            "Go on then, ignore everything else for '$name'. Typical.",
            "Don't come crying to me when you overplay '$name' by Friday.",
            "Ugh, '$name' again? You really have zero loyalty to new tracks.",
            "Yeah, yeah, '$name' is your favorite. Whatever.",
            "I hope your favorite part of track 2 gets stuck in your head all night.",
            "Sure, ditch the queue for '$name'. I'll remember this.",
            "Play '$name' all you want—you'll be back in Insights tomorrow!",
            // Positive (54-64)
            "'$name' is genuinely such a solid vibe—good call!",
            "Every track in '$name' earns its spot. Respect!",
            "You actually nailed the flow on '$name'!",
            "Nothing beats a hand-picked playlist like '$name'.",
            "Honestly? '$name' could carry an entire road trip.",
            "Clean picks, zero filler—'$name' is dialed in.",
            "There's real taste behind '$name', and it shows.",
            "This is the exact energy you needed today—enjoy '$name'!",
            "You've got a great ear—'$name' flows effortlessly.",
            "10/10 curation on '$name'. Hit play already!",
            "Whatever mood you're chasing, '$name' hits the mark.",
            // Happy (65-75)
            "Yay! '$name' always puts me in the best mood!",
            "Ooh, '$name' time! Let's turn it up!!",
            "I've been waiting for you to open '$name'—this one's pure joy!",
            "Instant smile every time '$name' starts playing!",
            "Dance break incoming—'$name' never misses!",
            "Best click of the day right here! Have fun with '$name'!",
            "Good vibes only inside '$name'—let's gooo!",
            "My favorite $songCount tracks of yours, all in one place!",
            "You look happier already just opening '$name'!",
            "Cue the confetti—'$name' is officially on!",
            "Nothing can ruin the mood once '$name' starts!",
            // Sad (76-85)
            "Oh… opening '$name' today? Everything okay?",
            "'$name' always hits a little heavier when it's quiet out…",
            "I'll sit right here with you while '$name' plays.",
            "Some playlists hold a lot of memories. Take your time with '$name'.",
            "Oof, '$name' is definitely a late-night feelings kind of list…",
            "Not '$name' again… my heart can't take track 1 right now.",
            "Rain-on-the-window energy. Let '$name' say what words can't.",
            "If you need to replay the saddest song in '$name' three times, I won't judge.",
            "Quietly cheering you on while '$name' spins.",
            "Even the melodies in '$name' sound a little wistful today.",
            // Disgusted (86-95)
            "Ew… why is THAT song sitting in '$name'?!",
            "I just looked at track 2 in '$name' and lost a little faith.",
            "Hold on, who let that audio quality into '$name'?!",
            "Blegh—skip that one before I lose my mind!",
            "Did you seriously put those two genres next to each other in '$name'?!",
            "My ears are filing a formal complaint about '$name'.",
            "Nope. No. Take that track out of '$name' immediately!",
            "What kind of cursed mashup energy is going on in '$name'?!",
            "I tried to be polite, I really did, but '$name' is wild.",
            "Gross… and yet I know you're still gonna press play.",
            // Bashful (96-105)
            "W-wait, you noticed me popping in?! Um… '$name' is nice!",
            "Ah—don't stare! Just… enjoy '$name', okay?",
            "I wasn't peeking at '$name' or anything! I just happened to be here…",
            "U-uh, your taste in '$name' is actually really cool… don't make it weird!",
            "Wait, did I say that out loud?! Just press play on '$name'!",
            "I-I organized my reaction just for '$name', so… please listen to it!",
            "Stop looking at me like that and pick a song from '$name' already!",
            "Honestly, I kind of like hanging out whenever you open '$name'…",
            "D-don't mind me! Pretend I'm not even here while '$name' plays!",
            "You actually remembered '$name' today… that's kinda sweet.",
            // Flirty (106-116)
            "Just you, me, and '$name'… pretty good company, right?",
            "With taste like '$name', no wonder you're my favorite listener.",
            "Save a spot next to you for track 1 of '$name'?",
            "Careful—playing '$name' like that might make me fall for your taste.",
            "You always know how to set the mood with '$name', don't you?",
            "Ooh, '$name' after dark? Someone's feeling bold tonight.",
            "I could listen to '$name' with you all night long.",
            "Tell me you're dedicating at least one song in '$name' to me.",
            "Smooth choice with '$name'—almost as smooth as you think you are.",
            "Don't close me too fast… '$name' sounds better when we're listening together.",
            "Okay, '$name' is dangerously charming. Press play and prove it."
        )
        val line = dialogues[rng.nextInt(dialogues.size)]
        return portraitUri to line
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
