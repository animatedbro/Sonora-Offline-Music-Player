package com.sonora.player.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.components.SongRowItem
import kotlin.math.abs

private val genreGradients = listOf(
    listOf(Color(0xFFFF8A73), Color(0xFF9B8CFF)),
    listOf(Color(0xFF77C9A4), Color(0xFF4E89AE)),
    listOf(Color(0xFFF3A6B8), Color(0xFFE8A87C)),
    listOf(Color(0xFF9B8CFF), Color(0xFF5D8BF4)),
    listOf(Color(0xFFE07A5F), Color(0xFF3D405B)),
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

        // Tap = Play genre songs, Hold (Long-Press) = Expand & browse genre songs
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(genres, key = { it.name }) { genre ->
                val colors = genreGradients[abs(genre.gradientSeed) % genreGradients.size]
                val genreSongs by viewModel.observeSongsByGenre(genre.name).collectAsState(initial = emptyList())
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clip(RoundedCornerShape(22.dp))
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
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.align(Alignment.BottomStart)) {
                            Text(
                                text = genre.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.Black
                            )
                            Text(
                                text = "${genre.songCount} songs · Hold to browse",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Black.copy(alpha = 0.72f)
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
    val songs by viewModel.observeSongsByGenre(genreName).collectAsState(initial = emptyList())
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val topArtists = songs.groupBy { it.artistName }.entries
        .sortedByDescending { it.value.size }
        .take(5)
        .map { it.key }

    val gradientColors = genreGradientFor(genreName)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        gradientColors[0].copy(alpha = 0.30f),
                        gradientColors[1].copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        TopAppBar(
            title = { Text(genreName, style = MaterialTheme.typography.headlineMedium) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            },
            colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        Surface(
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Brush.linearGradient(gradientColors))
                    .padding(18.dp)
            ) {
                Column {
                    Text(genreName, style = MaterialTheme.typography.displayMedium, color = Color.Black)
                    Text("${songs.size} songs", style = MaterialTheme.typography.bodyLarge, color = Color.Black.copy(alpha = 0.75f))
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
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Play")
            }
            FilledTonalButton(
                onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs.shuffled(), 0, PlaybackSource.QUEUE) },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Shuffle")
            }
        }

        if (topArtists.isNotEmpty()) {
            Text(
                text = "Top artists: ${topArtists.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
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
