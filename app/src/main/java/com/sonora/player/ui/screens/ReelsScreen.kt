package com.sonora.player.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.AddToPlaylistDialog
import com.sonora.player.ui.components.AnimatedWaveformBars
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.util.ShareHelper
import com.sonora.player.ui.util.rememberArtworkPalette
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelsScreen(
    viewModel: SonoraMainViewModel,
    onOpenNowPlaying: () -> Unit
) {
    val reelsQueue by viewModel.reelsQueue.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    if (reelsQueue.isEmpty()) {
        EmptyStateView(
            title = "Nothing to spin yet",
            subtitle = "Add some audio files to your phone to start your endless Reels discovery feed.",
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    val pagerState = rememberPagerState(pageCount = { reelsQueue.size })
    var detailsSong by remember { mutableStateOf<SongEntity?>(null) }
    var playlistTargetSong by remember { mutableStateOf<SongEntity?>(null) }

    LaunchedEffect(pagerState.settledPage, reelsQueue.size) {
        if (reelsQueue.isNotEmpty()) {
            viewModel.playReelsAt(pagerState.settledPage)
        }
    }

    VerticalPager(
        state = pagerState,
        modifier = Modifier.fillMaxSize()
    ) { page ->
        val song = reelsQueue[page]
        val isCurrent = playbackState.currentSong?.id == song.id
        val isPlaying = isCurrent && playbackState.isPlaying
        val isLiked = song.id in likedIds
        val palette = rememberArtworkPalette(song.albumArtUri)

        var showHeartBurst by remember { mutableStateOf(false) }
        var showMenu by remember { mutableStateOf(false) }

        LaunchedEffect(showHeartBurst) {
            if (showHeartBurst) {
                delay(650L)
                showHeartBurst = false
            }
        }

        val artBreath by animateFloatAsState(
            targetValue = if (isPlaying) 1.0f else 0.93f,
            animationSpec = spring(stiffness = Spring.StiffnessLow),
            label = "reelsArtBreath"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background)
                .pointerInput(song.id) {
                    detectTapGestures(
                        onTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.playbackController.togglePlayPause()
                        },
                        onDoubleTap = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.setLiked(song.id, true)
                            showHeartBurst = true
                        },
                        onLongPress = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            detailsSong = song
                        }
                    )
                }
                .pointerInput(song.id) {
                    var dragTotal = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { dragTotal = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragTotal += dragAmount
                            if (dragTotal > 120f) {
                                dragTotal = 0f
                                onOpenNowPlaying()
                            }
                        }
                    )
                }
        ) {
            // Blurred color-matched full-bleed background
            if (!song.albumArtUri.isNullOrBlank()) {
                AsyncImage(
                    model = song.albumArtUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(48.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.background.copy(alpha = 0.55f),
                                palette.background.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
            )

            // Center large artwork
            ArtworkImage(
                artUri = song.albumArtUri,
                contentDescription = song.title,
                cornerRadius = 28.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 80.dp)
                    .fillMaxWidth(0.76f)
                    .aspectRatio(1f)
                    .scale(artBreath)
            )

            // Pause indicator
            if (isCurrent && !isPlaying) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 80.dp)
                        .size(68.dp)
                        .background(Color.Black.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Pause, contentDescription = "Paused", tint = Color.White, modifier = Modifier.size(34.dp))
                }
            }

            // Double-tap heart burst
            AnimatedVisibility(
                visible = showHeartBurst,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 80.dp)
            ) {
                Icon(
                    Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(110.dp)
                )
            }

            // Floating right-side actions
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 14.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconButton(onClick = { viewModel.toggleLike(song.id) }) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (isLiked) MaterialTheme.colorScheme.primary else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(onClick = { playlistTargetSong = song }) {
                    Icon(
                        Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = "Add to playlist",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                IconButton(onClick = { viewModel.playbackController.addToQueue(song) }) {
                    Icon(
                        Icons.Rounded.QueueMusic,
                        contentDescription = "Add to queue",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                IconButton(onClick = { ShareHelper.shareSongLocally(context, song) }) {
                    Icon(
                        Icons.Rounded.Share,
                        contentDescription = "Share locally",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "More", tint = Color.White)
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(text = { Text("Open Now Playing") }, onClick = { showMenu = false; onOpenNowPlaying() })
                        DropdownMenuItem(text = { Text("Song info") }, onClick = { showMenu = false; detailsSong = song })
                        DropdownMenuItem(text = { Text("Hide song") }, onClick = { showMenu = false; viewModel.hideSong(song.id) })
                    }
                }
            }

            // Bottom title, artist, waveform & thin progress bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 76.dp, bottom = 24.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedWaveformBars(
                        isPlaying = isPlaying,
                        barColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(width = 28.dp, height = 18.dp)
                    )
                    Text(
                        text = "  ${song.genre}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${song.artistName} · ${song.albumName}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(14.dp))
                val progress = if (isCurrent && playbackState.durationMs > 0) {
                    (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.2f)
                )
            }
        }
    }

    detailsSong?.let { song ->
        ModalBottomSheet(onDismissRequest = { detailsSong = null }) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(song.title, style = MaterialTheme.typography.headlineMedium)
                Text("Artist: ${song.artistName}", style = MaterialTheme.typography.bodyLarge)
                Text("Album: ${song.albumName}", style = MaterialTheme.typography.bodyLarge)
                Text("Genre: ${song.genre}", style = MaterialTheme.typography.bodyLarge)
                Text("Duration: ${ShareHelper.formatDuration(song.durationMs)}", style = MaterialTheme.typography.bodyMedium)
                if (song.year > 0) Text("Year: ${song.year}", style = MaterialTheme.typography.bodyMedium)
                Text("Format: ${song.mimeType}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }

    playlistTargetSong?.let { target ->
        AddToPlaylistDialog(
            playlists = playlists,
            onSelectPlaylist = { plId -> viewModel.addSongToPlaylist(plId, target.id) },
            onCreateNew = { name -> viewModel.createPlaylistAndAdd(name, target.id) },
            onDismiss = { playlistTargetSong = null }
        )
    }
}
