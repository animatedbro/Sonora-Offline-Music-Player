package com.sonora.player.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.preferences.HoldToBrowseStyle
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.components.SongRowItem
import kotlin.math.abs
import kotlin.math.sin

private val genreGradients = listOf(
    listOf(Color(0xFFFF8A73), Color(0xFF9B8CFF)),
    listOf(Color(0xFF77C9A4), Color(0xFF4E89AE)),
    listOf(Color(0xFFF3A6B8), Color(0xFFE8A87C)),
    listOf(Color(0xFF9B8CFF), Color(0xFF5D8BF4)),
    listOf(Color(0xFFE07A5F), Color(0xFF6B5B95)),
    listOf(Color(0xFF81B29A), Color(0xFFF2CC8F))
)

fun genreGradientFor(name: String): List<Color> =
    genreGradients[abs(name.hashCode()) % genreGradients.size]

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun GenresScreen(
    viewModel: SonoraMainViewModel,
    onOpenSearch: () -> Unit,
    onOpenGenre: (String) -> Unit
) {
    val genres by viewModel.genres.collectAsState()
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.nav_genres), style = MaterialTheme.typography.headlineLarge) },
            actions = {
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search))
                }
            }
        )

        if (genres.isEmpty()) {
            EmptyStateView(
                title = "No genres discovered",
                subtitle = "Genres will appear automatically once your library is scanned.",
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // Visually appealing bubbly genre cards with layered vinyl rings & pill track counts
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(genres, key = { it.name }) { genre ->
                val colors = genreGradientFor(genre.name)
                val genreSongs by viewModel.observeSongsByGenre(genre.name).collectAsState(initial = emptyList())
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(142.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .combinedClickable(
                            onClick = {
                                if (genreSongs.isNotEmpty()) {
                                    viewModel.playbackController.playSongs(genreSongs, 0, PlaybackSource.QUEUE)
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenGenre(genre.name)
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(colors))
                    ) {
                        // Decorative vinyl & bubble silhouettes
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.22f),
                                radius = size.height * 0.48f,
                                center = Offset(size.width * 0.88f, size.height * 0.22f)
                            )
                            drawCircle(
                                color = Color.Black.copy(alpha = 0.10f),
                                radius = size.height * 0.34f,
                                center = Offset(size.width * 0.88f, size.height * 0.22f),
                                style = Stroke(width = 4f)
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.14f),
                                radius = size.height * 0.20f,
                                center = Offset(size.width * 0.15f, size.height * 0.18f)
                            )
                        }

                        // Song count pill top-left
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.22f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "${genre.songCount} tracks",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                text = genre.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Tap to play · Hold to browse",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Black.copy(alpha = 0.68f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreDetailScreen(
    viewModel: SonoraMainViewModel,
    genreName: String,
    onBack: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()
    val songs by viewModel.observeSongsByGenre(genreName).collectAsState(initial = emptyList())
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val gradientColors = genreGradientFor(genreName)
    val topArtists = songs.groupBy { it.artistName }.entries
        .sortedByDescending { it.value.size }
        .take(6)
        .map { it.key }

    val isRedesign = prefs.holdToBrowseStyle == HoldToBrowseStyle.REDESIGN
    val waveAnim = rememberInfiniteTransition(label = "genreWave")
    val waveShift by waveAnim.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Restart),
        label = "genreWaveShift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        gradientColors[0].copy(alpha = if (isRedesign) 0.40f else 0.28f),
                        gradientColors[1].copy(alpha = if (isRedesign) 0.20f else 0.14f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        if (isRedesign) {
            // Sleek subtle animated fluid gradient wave ribbons
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.26f)
                    var x = 0f
                    while (x <= size.width) {
                        val y = size.height * 0.26f + 26f * sin(x * 0.012f + waveShift)
                        lineTo(x, y)
                        x += 20f
                    }
                    lineTo(size.width, 0f)
                    lineTo(0f, 0f)
                    close()
                }
                drawPath(path, brush = Brush.horizontalGradient(gradientColors.map { it.copy(alpha = 0.18f) }))
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(genreName, style = MaterialTheme.typography.headlineMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            Surface(
                shape = RoundedCornerShape(if (isRedesign) 32.dp else 22.dp),
                tonalElevation = if (isRedesign) 8.dp else 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Brush.linearGradient(gradientColors))
                        .padding(if (isRedesign) 22.dp else 18.dp)
                ) {
                    Column {
                        Surface(shape = CircleShape, color = Color.Black.copy(alpha = 0.20f)) {
                            Text(
                                "GENRE COLLECTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(genreName, style = MaterialTheme.typography.displayMedium, fontFamily = FontFamily.Serif, color = Color.Black)
                        Text("${songs.size} tracks · ${topArtists.size} featured artists", style = MaterialTheme.typography.bodyLarge, color = Color.Black.copy(alpha = 0.78f))
                    }
                }
            }

            if (isRedesign && topArtists.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(topArtists) { artist ->
                        Surface(
                            shape = CircleShape,
                            color = gradientColors[0].copy(alpha = 0.24f)
                        ) {
                            Text(
                                text = artist,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs, 0, PlaybackSource.QUEUE) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = gradientColors[0]),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(6.dp))
                    Text("Play", color = Color.Black)
                }
                FilledTonalButton(
                    onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs.shuffled(), 0, PlaybackSource.QUEUE) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Shuffle")
                }
            }

            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                itemsIndexed(songs, key = { _, s -> s.id }) { idx, song ->
                    SongRowItem(
                        song = song,
                        isPlayingCurrent = playbackState.currentSong?.id == song.id,
                        isLiked = song.id in likedIds,
                        onClick = { viewModel.playbackController.playSongs(songs, idx, PlaybackSource.QUEUE) },
                        onToggleLike = { viewModel.toggleLike(song.id) },
                        onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                        onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                        onAddToPlaylist = {},
                        onHideSong = { viewModel.hideSong(song.id) }
                    )
                }
            }
        }
    }
}
