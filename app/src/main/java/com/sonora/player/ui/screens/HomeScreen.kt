package com.sonora.player.ui.screens

import androidx.compose.foundation.background
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.HomeHeaderStyle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.components.LoadingSkeletonList
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    viewModel: SonoraMainViewModel,
    onOpenSearch: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWrapped: () -> Unit,
    onOpenDailyPack: () -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenMiniWrapped: () -> Unit,
    onOpenIntroRoulette: () -> Unit
) {
    val allSongs by viewModel.allSongs.collectAsState()
    val dailyFive by viewModel.dailyFive.collectAsState()
    val recentlyPlayed by viewModel.recentlyPlayed.collectAsState()
    val recentlyListenedAlbums by viewModel.recentlyListenedAlbums.collectAsState()
    val haptic = LocalHapticFeedback.current
    val monthInsights by viewModel.currentMonthInsights.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val isWrappedUnlocked = viewModel.isWrappedUnlocked()
    val prefs by viewModel.effectivePreferences.collectAsState()

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..20 -> "Good evening"
        else -> "Late night listening"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        when (prefs.homeHeaderStyle) {
            HomeHeaderStyle.EDITORIAL_MASTHEAD -> {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(onClick = onOpenSearch) { Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search)) }
                        IconButton(onClick = onOpenInsights) { Icon(Icons.Rounded.BarChart, contentDescription = stringResource(R.string.cd_insights)) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.cd_settings)) }
                    }
                    Text(greeting, style = MaterialTheme.typography.displayMedium, fontFamily = FontFamily.Serif)
                    Text("${allSongs.size} offline tracks · Sonora Edition", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f))
                }
            }
            HomeHeaderStyle.WEATHER_TONE_CARD -> {
                val hAnim = rememberInfiniteTransition(label = "hdrOrb")
                val hDrift by hAnim.animateFloat(0f, 1f, infiniteRepeatable(tween(3600, easing = LinearEasing), RepeatMode.Reverse), label = "hD")
                val toneGrad = when (LocalTime.now().hour) {
                    in 5..11 -> listOf(Color(0xFFFFB86C), Color(0xFFFF8A73))
                    in 12..17 -> listOf(Color(0xFF77C9A4), Color(0xFF5D8BF4))
                    else -> listOf(Color(0xFF9B8CFF), Color(0xFF2E294E))
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.background(Brush.horizontalGradient(toneGrad)).padding(16.dp + (hDrift * 2f).dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(greeting, style = MaterialTheme.typography.headlineMedium, color = Color.Black, modifier = Modifier.weight(1f))
                        IconButton(onClick = onOpenSearch) { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.Black) }
                        IconButton(onClick = onOpenInsights) { Icon(Icons.Rounded.BarChart, contentDescription = null, tint = Color.Black) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.Black) }
                    }
                }
            }
            HomeHeaderStyle.CASSETTE_STAMP -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Text("◉ ${greeting.uppercase()} · ${allSongs.size}T", style = MaterialTheme.typography.labelLarge, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onOpenSearch) { Icon(Icons.Rounded.Search, contentDescription = null) }
                    IconButton(onClick = onOpenInsights) { Icon(Icons.Rounded.BarChart, contentDescription = null) }
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = null) }
                }
            }
            HomeHeaderStyle.ANGLED_CALLING_CARD -> {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(topStart = 16.dp, bottomEnd = 16.dp), color = MaterialTheme.colorScheme.primary) {
                        Text(greeting.uppercase(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = Color.Black, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onOpenSearch) { Icon(Icons.Rounded.Search, contentDescription = null) }
                    IconButton(onClick = onOpenInsights) { Icon(Icons.Rounded.BarChart, contentDescription = null) }
                    IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = null) }
                }
            }
            else -> {
                TopAppBar(
                    title = { Text(text = greeting, style = MaterialTheme.typography.headlineLarge) },
                    actions = {
                        IconButton(onClick = onOpenSearch) { Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search)) }
                        IconButton(onClick = onOpenInsights) { Icon(Icons.Rounded.BarChart, contentDescription = stringResource(R.string.cd_insights)) }
                        IconButton(onClick = onOpenSettings) { Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.cd_settings)) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        }

        if (isScanning && allSongs.isEmpty()) {
            LoadingSkeletonList()
            return@Column
        }

        if (allSongs.isEmpty()) {
            EmptyStateView(
                title = stringResource(R.string.empty_library_title),
                subtitle = stringResource(R.string.empty_library_subtitle),
                actionLabel = stringResource(R.string.rescan_library),
                onAction = { viewModel.onPermissionGrantedAndScan(forceFull = true) },
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Time-of-Day Bubbly Mood Pills
            if (prefs.showMoodPillsOnHome) {
                item {
                    val moods = listOf(
                        "Late Night" to listOf(Color(0xFF9B8CFF), Color(0xFF5D8BF4)),
                        "Morning Focus" to listOf(Color(0xFFFFB86C), Color(0xFFFF8A73)),
                        "High Energy" to listOf(Color(0xFFFF6B9D), Color(0xFFFF8A73)),
                        "Forgotten Gems" to listOf(Color(0xFF5CE6C8), Color(0xFF77C9A4))
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(moods) { (mood, grad) ->
                            Surface(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.playMoodMix(mood)
                                },
                                shape = CircleShape
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(Brush.horizontalGradient(grad))
                                        .padding(horizontal = 18.dp, vertical = 10.dp)
                                ) {
                                    Text(mood, style = MaterialTheme.typography.labelLarge, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }

            // Mini-Wrapped Monthly Postcard
            if (prefs.miniWrappedEnabled) {
                item {
                    Surface(
                        onClick = onOpenMiniWrapped,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(Color(0xFFFF6B9D), Color(0xFF5CE6C8))))
                                .padding(18.dp)
                        ) {
                            Column {
                                Text("MONTHLY POSTCARD", style = MaterialTheme.typography.labelSmall, color = Color.Black)
                                Text("Last Month in 15 Seconds", style = MaterialTheme.typography.titleLarge, color = Color.Black)
                                Text("Tap for your 3-slide recap", style = MaterialTheme.typography.bodyMedium, color = Color.Black.copy(alpha = 0.72f))
                            }
                        }
                    }
                }
            }

            // Intro Roulette Mini-Game Card
            if (prefs.introRouletteEnabled) {
                item {
                    Surface(
                        onClick = onOpenIntroRoulette,
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(Brush.horizontalGradient(listOf(Color(0xFF9B8CFF).copy(alpha = 0.28f), Color(0xFFFF6B9D).copy(alpha = 0.24f))))
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("MINI-GAME · HIGH SCORE ${prefs.introRouletteHighScore}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text("Intro Roulette", style = MaterialTheme.typography.headlineMedium)
                                Text("Guess the track from a 4-second snippet", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                        }
                    }
                }
            }

            if (isWrappedUnlocked) {
                item {
                    Surface(
                        onClick = onOpenWrapped,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Your Sonora Wrapped is ready",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.Black
                                    )
                                    Text(
                                        text = "Relive your year in sound",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color.Black.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Your Daily Five
            if (dailyFive.isNotEmpty()) {
                item {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.daily_five_title),
                                style = MaterialTheme.typography.headlineMedium,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilledTonalButton(
                                    onClick = onOpenDailyPack,
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("Pack", maxLines = 1, softWrap = false)
                                }
                                FilledTonalButton(
                                    onClick = {
                                        viewModel.playbackController.playSongs(
                                            dailyFive.map { it.song },
                                            0,
                                            PlaybackSource.DAILY_FIVE
                                        )
                                    },
                                    shape = CircleShape,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(stringResource(R.string.play_all), maxLines = 1, softWrap = false)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        val pagerState = rememberPagerState(pageCount = { dailyFive.size })
                        HorizontalPager(
                            state = pagerState,
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            pageSpacing = 12.dp
                        ) { page ->
                            val item = dailyFive[page]
                            Surface(
                                onClick = {
                                    viewModel.playbackController.playSongs(
                                        dailyFive.map { it.song },
                                        page,
                                        PlaybackSource.DAILY_FIVE
                                    )
                                },
                                shape = RoundedCornerShape(24.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArtworkImage(
                                        artUri = item.song.albumArtUri,
                                        contentDescription = item.song.title,
                                        modifier = Modifier.size(96.dp),
                                        cornerRadius = 18.dp
                                    )
                                    Spacer(Modifier.width(16.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (item.isFreshPick) "FRESH FIND" else "IN YOUR ROTATION",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = item.song.title,
                                            style = MaterialTheme.typography.headlineMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.song.artistName,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = item.reason,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.secondary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // This month so far (Insights preview card)
            item {
                Surface(
                    onClick = onOpenInsights,
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.this_month_so_far),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            val mins = monthInsights?.totalMinutes ?: 0
                            val topArt = monthInsights?.topArtists?.firstOrNull()?.artistName ?: "Keep listening"
                            Text(
                                text = "$mins minutes · Top: $topArt",
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                        Icon(
                            Icons.Rounded.BarChart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }

            // Jump back in
            if (recentlyPlayed.isNotEmpty()) {
                item {
                    HorizontalSongStrip(
                        title = stringResource(R.string.jump_back_in),
                        songs = recentlyPlayed,
                        onSongClick = { idx ->
                            viewModel.playbackController.playSongs(recentlyPlayed, idx, PlaybackSource.QUEUE)
                        }
                    )
                }
            }

            // Recently listened albums
            if (recentlyListenedAlbums.isNotEmpty()) {
                item {
                    Column {
                        Text(
                            text = "Recently listened albums",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(recentlyListenedAlbums, key = { it.id }) { album ->
                                val albumSongs by viewModel.observeSongsByAlbum(album.id).collectAsState(initial = emptyList())
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .width(148.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                        .combinedClickable(
                                            onClick = {
                                                if (albumSongs.isNotEmpty()) {
                                                    viewModel.playbackController.playSongs(albumSongs, 0, PlaybackSource.QUEUE)
                                                }
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                onOpenAlbum(album.id)
                                            }
                                        )
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        ArtworkImage(
                                            artUri = album.artUri,
                                            contentDescription = album.title,
                                            modifier = Modifier.size(128.dp),
                                            cornerRadius = 14.dp
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(album.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(album.artistName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HorizontalSongStrip(
    title: String,
    songs: List<SongEntity>,
    onSongClick: (Int) -> Unit
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(songs, key = { _, s -> s.id }) { idx, song ->
                Column(
                    modifier = Modifier
                        .width(136.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSongClick(idx) }
                ) {
                    ArtworkImage(
                        artUri = song.albumArtUri,
                        contentDescription = song.title,
                        modifier = Modifier.size(136.dp),
                        cornerRadius = 16.dp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = song.artistName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
