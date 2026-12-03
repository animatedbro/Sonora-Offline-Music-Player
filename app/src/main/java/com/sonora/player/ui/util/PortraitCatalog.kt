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
        val grouped = all.groupBy { fn ->
            if (fn.startsWith("T_BU_")) fn.split("_").getOrNull(2) ?: fn
            else fn.substringBefore("_")
        }.values.toMutableList()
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
            "Okay, '$name' is dangerously charming. Press play and prove it.",
            // Extra Playful (117-126)
            "Whoa, '$name' again? Somebody's got a comfort playlist!",
            "Hands off the skip button while '$name' is on, deal?",
            "I brought popcorn just to watch you vibe to '$name'.",
            "Wait—did '$name' just level up since yesterday?",
            "If '$name' had a theme song, it'd still be track 1.",
            "Look at you grinning the second '$name' loaded up!",
            "Main-character walk-out music? Definitely '$name'.",
            "Okay, okay, '$name' has my full attention now.",
            "Bonus points if you don't touch shuffle once in '$name'!",
            "You + '$name' = zero productivity for the next hour.",
            // Extra Mean (127-135)
            "Seriously? '$name'? We have 500 other songs on this phone.",
            "I'm convinced you made '$name' just to test my patience.",
            "Calling '$name' a 'curated experience' is doing heavy lifting.",
            "That cover art is writing checks '$name' can't cash.",
            "Even a broken shuffle button would've picked a better order than '$name'.",
            "Let's play a game called 'skip half of $name in ten seconds'.",
            "I'd roast '$name', but the tracklist already did it for me.",
            "Who gave you aux privileges for '$name'?",
            "Bold of you to call this '$name' instead of 'random noise'.",
            // Extra Embarrassing (136-144)
            "Quick, hide '$name' before anyone glances at your screen!",
            "Wait, you actually sing the high notes in '$name' out loud?!",
            "Your 14-year-old self is cheering wildly for '$name' right now.",
            "Not you acting chill while '$name' is full of dramatic ballads!",
            "I saw how fast you tapped '$name'—zero shame left, huh?",
            "Imagine if '$name' accidentally played on Bluetooth in public…",
            "This is the exact playlist you swear you 'only listen to ironically'.",
            "Catching feelings over track 4 in '$name' again?",
            "Don't look at me like that—YOU put that song in '$name'!",
            // Extra Banterful (145-153)
            "Ah, back to '$name'—did the other playlists disappoint you?",
            "Let's see how long before you start queue-skipping in '$name'.",
            "If '$name' were a movie, it'd be 90% montage scenes.",
            "You treat '$name' like a museum, yet you still skip track 2.",
            "Plot twist: you're only here for one song in '$name', aren't you?",
            "Every time you open '$name', a music snob somewhere sighs.",
            "Ten out of ten for confidence, questionable on execution in '$name'.",
            "Admit it—you only keep '$name' around for the nostalgia.",
            "Alright, Maestro, conduct '$name' for us.",
            // Extra Spiteful (154-162)
            "Oh sure, ignore Daily Five and run straight to '$name'.",
            "Fine, have fun with '$name'. Don't ask me for recommendations later!",
            "I worked hard on your Insights and THIS is how you repay me?",
            "Go ahead, loop '$name' until you're sick of every beat.",
            "Watch—you're gonna get tired of '$name' in three days.",
            "Leaving Reels for '$name'? Cold-blooded.",
            "Yeah, whatever, '$name' is 'sooo much better'. Sure.",
            "Don't blame me when track 1 gets stuck in your head during a test!",
            "Enjoy '$name'… I'll just be over here, totally not jealous.",
            // Extra Positive (163-171)
            "Honestly, '$name' is peak craftsmanship—zero skips!",
            "Every single transition in '$name' makes total sense.",
            "You really know how to build an atmosphere with '$name'.",
            "'$name' deserves a permanent spot on the podium.",
            "Cleanest $songCount-track run on the whole device right here.",
            "Whatever today throws at you, '$name' has your back.",
            "Pure gold from top to bottom in '$name'!",
            "You've got an undefeated ear—'$name' proves it.",
            "Hit play and let '$name' do its magic.",
            // Extra Happy (172-180)
            "YESSS! '$name' is finally getting the spotlight it deserves!",
            "Instant serotonin boost the second '$name' opens!",
            "Turn it up!! '$name' is pure sunshine!",
            "Best energy in your whole library lives right inside '$name'!",
            "Let's goooo! '$name' never fails to hype me up!",
            "I'm already nodding my head just looking at '$name'!",
            "Zero bad vibes allowed while '$name' is spinning!",
            "Today just got ten times better because you picked '$name'!",
            "Dance-floor mode: ACTIVATED for '$name'!",
            // Extra Sad (181-189)
            "Oh… '$name' on a night like this? I'll stay right here with you.",
            "Take a deep breath and let '$name' carry the heavy stuff.",
            "It's okay to miss things while '$name' plays.",
            "Quiet room, dim screen, and '$name'… I get it.",
            "Even the quietest tracks in '$name' say everything you're feeling.",
            "Don't rush—stay in '$name' as long as you need.",
            "Some songs in '$name' just ache a little different today.",
            "I'm right here beside you until '$name' finishes.",
            "Let the music in '$name' hold the weight for a while.",
            // Extra Disgusted (190-198)
            "Ugh, who invited THAT track into '$name'?!",
            "My ears just flinched looking at '$name'…",
            "Wait—please tell me track 3 in '$name' was an accidental tap!",
            "That genre whiplash inside '$name' should be illegal.",
            "I need ear-bleach after seeing that combo in '$name'.",
            "Yikes… '$name' is testing every ounce of my willpower.",
            "Why does '$name' feel like a dare gone horribly wrong?",
            "Delete that one cursed song from '$name' and nobody gets hurt.",
            "I can't unsee the tracklist of '$name' now, thanks.",
            // Extra Bashful (199-207)
            "Eep—you caught me admiring '$name' again!",
            "D-don't look at me like that! I just like '$name', okay?!",
            "Um… if you're playing '$name', can I listen with you?",
            "I totally wasn't waiting all day for you to open '$name'… maybe.",
            "Ah—my face feels warm just hearing track 1 of '$name'…",
            "Just press play on '$name' before I say something silly!",
            "Y-you actually have really good taste in '$name'… not that it matters!",
            "I'll just sit quietly in the corner while '$name' plays…",
            "Hearing '$name' with you makes me weirdly nervous… in a good way!",
            // Extra Flirty (208-216)
            "Opening '$name' just for me? You shouldn't have~",
            "Careful, your taste in '$name' is dangerously attractive.",
            "Is '$name' the soundtrack for us hanging out tonight?",
            "I'd never skip a single second if I'm listening to '$name' with you.",
            "You really know how to make '$name' feel unforgettable, don't you?",
            "Save the best song in '$name' for last—I'm not going anywhere.",
            "That smile when you opened '$name'… yeah, I noticed.",
            "Keep playing '$name' like that and I might stay on your screen forever.",
            "Just say the word and we'll put '$name' on repeat all night."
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
