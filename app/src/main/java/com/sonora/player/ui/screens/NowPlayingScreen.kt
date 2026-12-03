package com.sonora.player.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.sonora.player.R
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.ArtworkCornerStyle
import com.sonora.player.data.preferences.ArtworkMotionStyle
import com.sonora.player.data.preferences.NowPlayingStyle
import com.sonora.player.data.preferences.UserPreferences
import com.sonora.player.domain.lyrics.LrcLine
import com.sonora.player.domain.lyrics.LrcParser
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.SonoraProgressBar
import com.sonora.player.ui.util.ArtworkPaletteColors
import com.sonora.player.ui.util.ShareHelper
import com.sonora.player.ui.util.rememberArtworkPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    viewModel: SonoraMainViewModel,
    onDismiss: () -> Unit
) {
    val state by viewModel.playbackState.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val likedIds by viewModel.likedSongIds.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val song = state.currentSong
    val haptic = LocalHapticFeedback.current

    var showQueueSheet by remember { mutableStateOf(false) }
    var showEqSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }
    var showLyricsSourceDialog by remember { mutableStateOf(false) }
    var showTypeLrcDialog by remember { mutableStateOf(false) }
    var lyricsEnabled by remember { mutableStateOf(false) }
    var showImmersiveLyrics by remember { mutableStateOf(false) }

    val lyricsEntity by remember(song?.id) {
        if (song != null) viewModel.observeLyrics(song.id) else kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)

    val parsedLyrics = remember(lyricsEntity?.rawLrc) {
        lyricsEntity?.rawLrc?.let { LrcParser.parse(it) }.orEmpty()
    }
    val activeLyricIndex = remember(parsedLyrics, state.positionMs) {
        LrcParser.findActiveIndex(parsedLyrics, state.positionMs)
    }

    val lrcImportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null && song != null) {
            viewModel.importLrc(song.id, uri)
            lyricsEnabled = true
        }
    }

    val palette = rememberArtworkPalette(song?.albumArtUri)
    val artScale by animateFloatAsState(
        targetValue = if (prefs.artworkMotionStyle == ArtworkMotionStyle.BREATHING && !state.isPlaying) 0.92f else 1.0f,
        label = "artScale"
    )
    val spinTransition = rememberInfiniteTransition(label = "artSpin")
    val spinAngle by spinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spinAngle"
    )
    val effectiveRotation = if (prefs.artworkMotionStyle == ArtworkMotionStyle.SLOW_SPIN && state.isPlaying) spinAngle else 0f
    val artCorner = when (prefs.artworkCornerStyle) {
        ArtworkCornerStyle.SHARP -> 8.dp
        ArtworkCornerStyle.SOFT -> 28.dp
        ArtworkCornerStyle.VINYL_CIRCLE -> 200.dp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.primary.copy(alpha = 0.40f),
                        palette.secondary.copy(alpha = 0.25f),
                        palette.background.copy(alpha = 0.96f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        if (song == null) {
            Text(
                "Nothing playing",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.Center)
            )
            return@Box
        }

        if (showImmersiveLyrics) {
            ImmersiveFullScreenLyrics(
                songTitle = song.title,
                artistName = song.artistName,
                artUri = song.albumArtUri,
                lines = parsedLyrics,
                activeIndex = activeLyricIndex,
                onSeekToLine = { viewModel.playbackController.seekTo(it.timeMs) },
                onExitImmersive = { showImmersiveLyrics = false }
            )
        } else {
            val onHapticTick = {
                if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            val onToggleLike = {
                if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.toggleLike(song.id)
            }
            val onLyricsClick = {
                if (parsedLyrics.isEmpty()) showLyricsSourceDialog = true
                else lyricsEnabled = !lyricsEnabled
            }

            when (prefs.nowPlayingStyle) {
                NowPlayingStyle.DEFAULT -> DefaultNowPlayingLayout(
                    song = song,
                    state = state,
                    prefs = prefs,
                    palette = palette,
                    isLiked = song.id in likedIds,
                    artCorner = artCorner,
                    artScale = artScale,
                    effectiveRotation = effectiveRotation,
                    lyricsEnabled = lyricsEnabled,
                    parsedLyrics = parsedLyrics,
                    activeLyricIndex = activeLyricIndex,
                    statusMessage = statusMessage,
                    onDismiss = onDismiss,
                    onOpenQueue = { showQueueSheet = true },
                    onToggleLike = onToggleLike,
                    onSeek = { viewModel.playbackController.seekTo(it) },
                    onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                    onPrev = { viewModel.playbackController.skipPrevious() },
                    onTogglePlayPause = { onHapticTick(); viewModel.playbackController.togglePlayPause() },
                    onNext = { viewModel.playbackController.skipNext() },
                    onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                    onOpenSleep = { showSleepSheet = true },
                    onOpenSpeed = { showSpeedSheet = true },
                    onOpenEq = { showEqSheet = true },
                    onLyricsClick = onLyricsClick,
                    onTapToFullscreenLyrics = { showImmersiveLyrics = true },
                    onChangeLyricsSource = { showLyricsSourceDialog = true }
                )

                NowPlayingStyle.BUBBLY_POP -> BubblyPopNowPlayingLayout(
                    song = song,
                    state = state,
                    prefs = prefs,
                    palette = palette,
                    isLiked = song.id in likedIds,
                    artScale = artScale,
                    effectiveRotation = effectiveRotation,
                    lyricsEnabled = lyricsEnabled,
                    parsedLyrics = parsedLyrics,
                    activeLyricIndex = activeLyricIndex,
                    onDismiss = onDismiss,
                    onOpenQueue = { showQueueSheet = true },
                    onToggleLike = onToggleLike,
                    onSeek = { viewModel.playbackController.seekTo(it) },
                    onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                    onPrev = { viewModel.playbackController.skipPrevious() },
                    onTogglePlayPause = { onHapticTick(); viewModel.playbackController.togglePlayPause() },
                    onNext = { viewModel.playbackController.skipNext() },
                    onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                    onOpenSleep = { showSleepSheet = true },
                    onOpenSpeed = { showSpeedSheet = true },
                    onOpenEq = { showEqSheet = true },
                    onLyricsClick = onLyricsClick,
                    onTapToFullscreenLyrics = { showImmersiveLyrics = true },
                    onChangeLyricsSource = { showLyricsSourceDialog = true }
                )

                NowPlayingStyle.JAP_RNB -> JapRnbNowPlayingLayout(
                    song = song,
                    state = state,
                    prefs = prefs,
                    isLiked = song.id in likedIds,
                    lyricsEnabled = lyricsEnabled,
                    parsedLyrics = parsedLyrics,
                    activeLyricIndex = activeLyricIndex,
                    onDismiss = onDismiss,
                    onOpenQueue = { showQueueSheet = true },
                    onToggleLike = onToggleLike,
                    onSeek = { viewModel.playbackController.seekTo(it) },
                    onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                    onPrev = { viewModel.playbackController.skipPrevious() },
                    onTogglePlayPause = { onHapticTick(); viewModel.playbackController.togglePlayPause() },
                    onNext = { viewModel.playbackController.skipNext() },
                    onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                    onOpenSleep = { showSleepSheet = true },
                    onOpenSpeed = { showSpeedSheet = true },
                    onOpenEq = { showEqSheet = true },
                    onLyricsClick = onLyricsClick,
                    onTapToFullscreenLyrics = { showImmersiveLyrics = true },
                    onChangeLyricsSource = { showLyricsSourceDialog = true }
                )

                NowPlayingStyle.ARTISTIC_GALLERY -> ArtisticGalleryNowPlayingLayout(
                    song = song,
                    state = state,
                    prefs = prefs,
                    palette = palette,
                    isLiked = song.id in likedIds,
                    artScale = artScale,
                    effectiveRotation = effectiveRotation,
                    lyricsEnabled = lyricsEnabled,
                    parsedLyrics = parsedLyrics,
                    activeLyricIndex = activeLyricIndex,
                    onDismiss = onDismiss,
                    onOpenQueue = { showQueueSheet = true },
                    onToggleLike = onToggleLike,
                    onSeek = { viewModel.playbackController.seekTo(it) },
                    onToggleShuffle = { viewModel.playbackController.toggleShuffle() },
                    onPrev = { viewModel.playbackController.skipPrevious() },
                    onTogglePlayPause = { onHapticTick(); viewModel.playbackController.togglePlayPause() },
                    onNext = { viewModel.playbackController.skipNext() },
                    onCycleRepeat = { viewModel.playbackController.cycleRepeatMode() },
                    onOpenSleep = { showSleepSheet = true },
                    onOpenSpeed = { showSpeedSheet = true },
                    onOpenEq = { showEqSheet = true },
                    onLyricsClick = onLyricsClick,
                    onTapToFullscreenLyrics = { showImmersiveLyrics = true },
                    onChangeLyricsSource = { showLyricsSourceDialog = true }
                )
            }
        }
    }

    if (showLyricsSourceDialog) {
        AlertDialog(
            onDismissRequest = { showLyricsSourceDialog = false },
            title = { Text("Load Lyrics") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Choose how to load .lrc lyrics for \"${song?.title ?: ""}\":",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        onClick = {
                            showLyricsSourceDialog = false
                            song?.let {
                                viewModel.loadLocalLrc(it)
                                lyricsEnabled = true
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Lyrics, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Use local .lrc file", style = MaterialTheme.typography.titleMedium)
                                Text("Auto-detects matching .lrc next to the audio file", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            showLyricsSourceDialog = false
                            lrcImportLauncher.launch(arrayOf("*/*"))
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Import my own .lrc", style = MaterialTheme.typography.titleMedium)
                                Text("Pick an .lrc file from your device storage", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Surface(
                        onClick = {
                            showLyricsSourceDialog = false
                            showTypeLrcDialog = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Type my own .lrc", style = MaterialTheme.typography.titleMedium)
                                Text("Write or paste lyrics and save as a .lrc file", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLyricsSourceDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showTypeLrcDialog && song != null) {
        var typedLrc by remember(song.id) {
            mutableStateOf(
                lyricsEntity?.rawLrc ?: "[00:00.00] ${song.title}\n[00:05.00] "
            )
        }
        AlertDialog(
            onDismissRequest = { showTypeLrcDialog = false },
            title = { Text("Write .lrc Lyrics") },
            text = {
                OutlinedTextField(
                    value = typedLrc,
                    onValueChange = { typedLrc = it },
                    label = { Text("Paste or type LRC / lyrics") },
                    minLines = 6,
                    maxLines = 12,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (typedLrc.isNotBlank()) {
                            viewModel.saveTypedLrc(song, typedLrc)
                            lyricsEnabled = true
                        }
                        showTypeLrcDialog = false
                    }
                ) { Text("Save & Use .lrc") }
            },
            dismissButton = {
                TextButton(onClick = { showTypeLrcDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showQueueSheet) {
        ModalBottomSheet(onDismissRequest = { showQueueSheet = false }) {
            Text("Up Next", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            LazyColumn(modifier = Modifier.height(380.dp)) {
                itemsIndexed(state.queue) { idx, qSong ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                qSong.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (idx == state.currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(qSong.artistName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (idx > 0) {
                            IconButton(onClick = { viewModel.playbackController.moveQueueItem(idx, idx - 1) }) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up")
                            }
                        }
                        if (idx < state.queue.lastIndex) {
                            IconButton(onClick = { viewModel.playbackController.moveQueueItem(idx, idx + 1) }) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEqSheet) {
        var eqState by remember { mutableStateOf(viewModel.playbackController.getEqualizerState()) }
        ModalBottomSheet(onDismissRequest = { showEqSheet = false }) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Equalizer", style = MaterialTheme.typography.headlineMedium)
                    Switch(
                        checked = eqState.enabled,
                        onCheckedChange = {
                            viewModel.playbackController.setEqualizerEnabled(it)
                            eqState = viewModel.playbackController.getEqualizerState()
                        }
                    )
                }
                Spacer(Modifier.height(12.dp))
                eqState.bandLevelsMb.forEachIndexed { idx, level ->
                    val freq = eqState.centerFreqsHz.getOrNull(idx) ?: 0
                    Text("${freq} Hz", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = level.toFloat(),
                        onValueChange = { newVal ->
                            viewModel.playbackController.setBandLevel(idx, newVal.toInt().toShort())
                            eqState = viewModel.playbackController.getEqualizerState()
                        },
                        valueRange = eqState.minLevelMb.toFloat()..eqState.maxLevelMb.toFloat()
                    )
                }
            }
        }
    }

    if (showSpeedSheet) {
        ModalBottomSheet(onDismissRequest = { showSpeedSheet = false }) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Playback Speed", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                    TextButton(
                        onClick = {
                            viewModel.playbackController.setPlaybackSpeed(spd)
                            showSpeedSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("${spd}x")
                    }
                }
            }
        }
    }

    if (showSleepSheet) {
        ModalBottomSheet(onDismissRequest = { showSleepSheet = false }) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Sleep Timer", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(12.dp))
                listOf(15, 30, 45, 60).forEach { mins ->
                    TextButton(
                        onClick = {
                            viewModel.playbackController.setSleepTimer(mins)
                            showSleepSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("$mins minutes")
                    }
                }
                TextButton(
                    onClick = {
                        viewModel.playbackController.setSleepTimer(null)
                        showSleepSheet = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Turn off sleep timer", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

// ==============================================================================
// STYLE 1: DEFAULT (Clean Gallery)
// ==============================================================================
@Composable
private fun DefaultNowPlayingLayout(
    song: SongEntity,
    state: PlaybackUiState,
    prefs: UserPreferences,
    palette: ArtworkPaletteColors,
    isLiked: Boolean,
    artCorner: Dp,
    artScale: Float,
    effectiveRotation: Float,
    lyricsEnabled: Boolean,
    parsedLyrics: List<LrcLine>,
    activeLyricIndex: Int,
    statusMessage: String?,
    onDismiss: () -> Unit,
    onOpenQueue: () -> Unit,
    onToggleLike: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenEq: () -> Unit,
    onLyricsClick: () -> Unit,
    onTapToFullscreenLyrics: () -> Unit,
    onChangeLyricsSource: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onDismiss) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_back), modifier = Modifier.size(30.dp))
            }
            Text("NOW PLAYING", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            IconButton(onClick = onOpenQueue) {
                Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue")
            }
        }

        Spacer(Modifier.weight(0.4f))

        AnimatedContent(
            targetState = lyricsEnabled && parsedLyrics.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1f),
            label = "artOrLyricsDefault"
        ) { showLyricsInPlace ->
            if (showLyricsInPlace) {
                InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
            } else {
                ArtworkImage(
                    artUri = song.albumArtUri,
                    contentDescription = song.title,
                    cornerRadius = artCorner,
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(artScale)
                        .rotate(effectiveRotation)
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(song.title, style = MaterialTheme.typography.headlineLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(4.dp))
                Text("${song.artistName} · ${song.albumName}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_like),
                    tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }

        statusMessage?.let { msg ->
            Spacer(Modifier.height(6.dp))
            Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(14.dp))

        val duration = state.durationMs.coerceAtLeast(1L)
        SonoraProgressBar(
            progress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
            style = prefs.progressBarStyle,
            isPlaying = state.isPlaying,
            onSeekFraction = { onSeek((it * duration).toLong()) }
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(ShareHelper.formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(ShareHelper.formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onToggleShuffle) {
                Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onPrev) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), modifier = Modifier.size(34.dp))
            }
            FilledIconButton(
                onClick = onTogglePlayPause,
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.size(72.dp)
            ) {
                Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_pause), tint = Color.Black, modifier = Modifier.size(38.dp))
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = onCycleRepeat) {
                Icon(if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            IconButton(onClick = onOpenSleep) { Icon(Icons.Rounded.NightlightRound, contentDescription = "Sleep timer", tint = if (state.sleepTimerRemainingSec != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
            IconButton(onClick = onOpenSpeed) { Icon(Icons.Rounded.Speed, contentDescription = "Playback speed") }
            IconButton(onClick = onOpenEq) { Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizer") }
            IconButton(onClick = onLyricsClick) { Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = if (lyricsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        Spacer(Modifier.weight(0.4f))
    }
}

// ==============================================================================
// STYLE 2: BUBBLY ART POP (Vibrant color blobs, tilted sticker card, chunky pill dock!)
// ==============================================================================
@Composable
private fun BubblyPopNowPlayingLayout(
    song: SongEntity,
    state: PlaybackUiState,
    prefs: UserPreferences,
    palette: ArtworkPaletteColors,
    isLiked: Boolean,
    artScale: Float,
    effectiveRotation: Float,
    lyricsEnabled: Boolean,
    parsedLyrics: List<LrcLine>,
    activeLyricIndex: Int,
    onDismiss: () -> Unit,
    onOpenQueue: () -> Unit,
    onToggleLike: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenEq: () -> Unit,
    onLyricsClick: () -> Unit,
    onTapToFullscreenLyrics: () -> Unit,
    onChangeLyricsSource: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        // Playful pop-art background bubbles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = palette.primary.copy(alpha = 0.25f), radius = size.width * 0.52f, center = Offset(size.width * 0.15f, size.height * 0.18f))
            drawCircle(color = palette.secondary.copy(alpha = 0.22f), radius = size.width * 0.45f, center = Offset(size.width * 0.88f, size.height * 0.42f))
            drawCircle(color = palette.primary.copy(alpha = 0.18f), radius = size.width * 0.36f, center = Offset(size.width * 0.22f, size.height * 0.82f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bubbly Pill Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(onClick = onDismiss, shape = CircleShape, color = palette.primary.copy(alpha = 0.28f)) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_back), modifier = Modifier.padding(10.dp))
                }
                Surface(shape = CircleShape, color = palette.primary) {
                    Text(
                        "POP MIX · ${song.genre.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                Surface(onClick = onOpenQueue, shape = CircleShape, color = palette.secondary.copy(alpha = 0.28f)) {
                    Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue", modifier = Modifier.padding(10.dp))
                }
            }

            Spacer(Modifier.weight(0.5f))

            // Tilted Sticker Card Artwork or Lyrics
            AnimatedContent(
                targetState = lyricsEnabled && parsedLyrics.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth(0.80f)
                    .aspectRatio(1f)
                    .rotate(if (lyricsEnabled) 0f else -2.5f)
                    .scale(artScale),
                label = "artOrLyricsPop"
            ) { showLyricsInPlace ->
                if (showLyricsInPlace) {
                    InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
                } else {
                    Surface(
                        shape = RoundedCornerShape(42.dp),
                        color = palette.primary.copy(alpha = 0.35f),
                        border = BorderStroke(3.dp, palette.secondary),
                        tonalElevation = 12.dp
                    ) {
                        Box(modifier = Modifier.padding(12.dp)) {
                            ArtworkImage(
                                artUri = song.albumArtUri,
                                contentDescription = song.title,
                                cornerRadius = 32.dp,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(effectiveRotation)
                            )
                            Surface(
                                shape = CircleShape,
                                color = palette.secondary,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    ShareHelper.formatDuration(song.durationMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Bubbly Title Pill Banner
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(song.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(song.artistName, style = MaterialTheme.typography.bodyLarge, color = palette.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Surface(
                        onClick = onToggleLike,
                        shape = CircleShape,
                        color = if (isLiked) palette.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_like),
                                tint = if (isLiked) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            val duration = state.durationMs.coerceAtLeast(1L)
            SonoraProgressBar(
                progress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                style = prefs.progressBarStyle,
                isPlaying = state.isPlaying,
                onSeekFraction = { onSeek((it * duration).toLong()) }
            )

            Spacer(Modifier.height(14.dp))

            // Chunky Pill Control Dock
            Surface(
                shape = CircleShape,
                color = palette.primary.copy(alpha = 0.22f),
                border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffleEnabled) palette.primary else MaterialTheme.colorScheme.onSurface)
                    }
                    IconButton(onClick = onPrev) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), modifier = Modifier.size(32.dp))
                    }
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = RoundedCornerShape(24.dp),
                        color = palette.primary,
                        modifier = Modifier.size(width = 80.dp, height = 56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = Color.Black,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), modifier = Modifier.size(32.dp))
                    }
                    IconButton(onClick = onCycleRepeat) {
                        Icon(if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) palette.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PopToolPill("Lyrics", lyricsEnabled, palette.primary, Modifier.weight(1f), onLyricsClick)
                PopToolPill("EQ", false, palette.secondary, Modifier.weight(1f), onOpenEq)
                PopToolPill("${state.playbackSpeed}x", false, palette.secondary, Modifier.weight(1f), onOpenSpeed)
                PopToolPill("Timer", state.sleepTimerRemainingSec != null, palette.primary, Modifier.weight(1f), onOpenSleep)
            }

            Spacer(Modifier.weight(0.3f))
        }
    }
}

@Composable
private fun PopToolPill(
    label: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (active) accent else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
        modifier = modifier.height(36.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (active) Color.Black else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ==============================================================================
// STYLE 3: ARTISTIC AESTHETIC (Editorial Art-Book / Asymmetric Vinyl Sleeve)
// ==============================================================================
@Composable
private fun ArtisticGalleryNowPlayingLayout(
    song: SongEntity,
    state: PlaybackUiState,
    prefs: UserPreferences,
    palette: ArtworkPaletteColors,
    isLiked: Boolean,
    artScale: Float,
    effectiveRotation: Float,
    lyricsEnabled: Boolean,
    parsedLyrics: List<LrcLine>,
    activeLyricIndex: Int,
    onDismiss: () -> Unit,
    onOpenQueue: () -> Unit,
    onToggleLike: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenEq: () -> Unit,
    onLyricsClick: () -> Unit,
    onTapToFullscreenLyrics: () -> Unit,
    onChangeLyricsSource: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        palette.primary.copy(alpha = 0.28f),
                        palette.background.copy(alpha = 0.96f),
                        MaterialTheme.colorScheme.background
                    ),
                    center = Offset(750f, 520f),
                    radius = 1200f
                )
            )
    ) {
        // Subtle organic brushstroke / vinyl halo rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = palette.secondary.copy(alpha = 0.14f),
                radius = size.width * 0.62f,
                center = Offset(size.width * 0.72f, size.height * 0.42f)
            )
            drawCircle(
                color = palette.primary.copy(alpha = 0.10f),
                radius = size.width * 0.44f,
                center = Offset(size.width * 0.20f, size.height * 0.24f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            // Editorial top bar with title FIRST (magazine cover style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_back), modifier = Modifier.size(28.dp))
                }
                Text(
                    text = song.genre.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.primary
                )
                IconButton(onClick = onOpenQueue) {
                    Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue")
                }
            }

            Spacer(Modifier.height(8.dp))

            // Large Serif Editorial Headline at the top
            Text(
                text = song.title,
                style = MaterialTheme.typography.displayMedium,
                fontFamily = FontFamily.Serif,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${song.artistName}  ·  ${song.albumName}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onToggleLike) {
                    Icon(
                        imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_like),
                        tint = if (isLiked) palette.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.weight(0.4f))

            // Asymmetric Circular Vinyl / Art-Book Centerpiece
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2.2f),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = lyricsEnabled && parsedLyrics.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f)
                        .scale(artScale),
                    label = "artOrLyricsEditorial"
                ) { showLyricsInPlace ->
                    if (showLyricsInPlace) {
                        InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            ArtworkImage(
                                artUri = song.albumArtUri,
                                contentDescription = song.title,
                                cornerRadius = 240.dp,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .rotate(effectiveRotation)
                            )
                            // Center vinyl spindle hole
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.background,
                                border = BorderStroke(2.dp, palette.primary.copy(alpha = 0.6f)),
                                modifier = Modifier.size(34.dp)
                            ) {}
                        }
                    }
                }
            }

            Spacer(Modifier.weight(0.3f))

            val duration = state.durationMs.coerceAtLeast(1L)
            SonoraProgressBar(
                progress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                style = prefs.progressBarStyle,
                isPlaying = state.isPlaying,
                onSeekFraction = { onSeek((it * duration).toLong()) }
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ShareHelper.formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Serif)
                Text(ShareHelper.formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Serif)
            }

            Spacer(Modifier.height(14.dp))

            // Sleek Floating Editorial Control Strip
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffleEnabled) palette.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = onPrev) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), modifier = Modifier.size(30.dp))
                    }
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    IconButton(onClick = onNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), modifier = Modifier.size(30.dp))
                    }
                    IconButton(onClick = onCycleRepeat) {
                        Icon(if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) palette.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = onLyricsClick) { Text(if (lyricsEnabled) "Vinyl" else "Lyrics", fontFamily = FontFamily.Serif) }
                TextButton(onClick = onOpenEq) { Text("Tone", fontFamily = FontFamily.Serif) }
                TextButton(onClick = onOpenSpeed) { Text("${state.playbackSpeed}x", fontFamily = FontFamily.Serif) }
                TextButton(onClick = onOpenSleep) { Text("Sleep", fontFamily = FontFamily.Serif) }
            }
        }
    }
}

// ==============================================================================
// STYLE 4: JAP R&B (Persona 3 Reload Inspired — Midnight Blue, Electric Cyan, Sleek Slanted Shards!)
// ==============================================================================
@Composable
private fun JapRnbNowPlayingLayout(
    song: SongEntity,
    state: PlaybackUiState,
    prefs: UserPreferences,
    isLiked: Boolean,
    lyricsEnabled: Boolean,
    parsedLyrics: List<LrcLine>,
    activeLyricIndex: Int,
    onDismiss: () -> Unit,
    onOpenQueue: () -> Unit,
    onToggleLike: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onPrev: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onCycleRepeat: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenEq: () -> Unit,
    onLyricsClick: () -> Unit,
    onTapToFullscreenLyrics: () -> Unit,
    onChangeLyricsSource: () -> Unit
) {
    val p3DeepNavy = Color(0xFF051126)
    val p3RoyalBlue = Color(0xFF0D2E63)
    val p3Cyan = Color(0xFF1EE3CF)
    val p3Ice = Color(0xFFB8F8F2)

    val anim = rememberInfiniteTransition(label = "p3rMotion")
    val drift by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "p3Drift"
    )
    val pulseScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.94f,
        label = "p3Pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(p3RoyalBlue, p3DeepNavy, Color(0xFF030914)))
            )
    ) {
        // Animated P3R-inspired slanted water/shard polygons
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shift = drift * 40f
            val shard1 = Path().apply {
                moveTo(0f, size.height * 0.14f + shift)
                lineTo(size.width * 0.85f, 0f)
                lineTo(size.width, size.height * 0.22f - shift)
                lineTo(0f, size.height * 0.36f + shift)
                close()
            }
            drawPath(shard1, color = p3Cyan.copy(alpha = 0.10f))

            val shard2 = Path().apply {
                moveTo(size.width * 0.2f, size.height * 0.72f - shift)
                lineTo(size.width, size.height * 0.56f + shift)
                lineTo(size.width, size.height * 0.84f)
                lineTo(0f, size.height * 0.92f)
                close()
            }
            drawPath(shard2, color = p3Cyan.copy(alpha = 0.12f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Slanted Top HUD Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDismiss,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                    modifier = Modifier.graphicsLayer { rotationZ = -3f }
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_back), tint = Color.White, modifier = Modifier.padding(8.dp))
                }

                Surface(
                    color = p3Cyan,
                    shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
                    modifier = Modifier.graphicsLayer { rotationZ = -2.5f }
                ) {
                    Text(
                        text = if (state.isPlaying) "▶ FULL MOON // PLAYING" else "❚❚ STANDBY",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = p3DeepNavy,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    onClick = onOpenQueue,
                    color = Color.White.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp),
                    modifier = Modifier.graphicsLayer { rotationZ = 3f }
                ) {
                    Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue", tint = p3Cyan, modifier = Modifier.padding(8.dp))
                }
            }

            Spacer(Modifier.weight(0.45f))

            // Artwork with electric cyan offset slab & dynamic slight tilt
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f)
                    .scale(pulseScale)
                    .graphicsLayer { rotationZ = if (lyricsEnabled) 0f else -2f + drift * 2.5f }
            ) {
                if (!lyricsEnabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(x = 10.dp, y = 10.dp)
                            .background(p3Cyan, RoundedCornerShape(14.dp))
                    )
                }
                AnimatedContent(
                    targetState = lyricsEnabled && parsedLyrics.isNotEmpty(),
                    modifier = Modifier.fillMaxSize(),
                    label = "artOrLyricsP3R"
                ) { showLyricsInPlace ->
                    if (showLyricsInPlace) {
                        InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.5.dp, Color.White),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            ArtworkImage(
                                artUri = song.albumArtUri,
                                contentDescription = song.title,
                                cornerRadius = 12.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // High-Contrast Slanted Title & Artist HUD Block
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
                        modifier = Modifier.graphicsLayer { rotationZ = -1f }
                    ) {
                        Text(
                            text = song.title.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = p3DeepNavy,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${song.artistName} // ${song.genre}",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        color = p3Ice,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                Surface(
                    onClick = onToggleLike,
                    shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
                    color = if (isLiked) p3Cyan else Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_like),
                            tint = if (isLiked) p3DeepNavy else Color.White
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            val duration = state.durationMs.coerceAtLeast(1L)
            SonoraProgressBar(
                progress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                style = prefs.progressBarStyle,
                isPlaying = state.isPlaying,
                onSeekFraction = { onSeek((it * duration).toLong()) }
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ShareHelper.formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, color = p3Cyan, fontWeight = FontWeight.Bold)
                Text(ShareHelper.formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
            }

            Spacer(Modifier.height(14.dp))

            // Playful Angled P3R Command Deck
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffleEnabled) p3Cyan else Color.White.copy(alpha = 0.6f))
                }
                Surface(
                    onClick = onPrev,
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = Color.White)
                    }
                }
                Surface(
                    onClick = onTogglePlayPause,
                    color = p3Cyan,
                    shape = RoundedCornerShape(topStart = 22.dp, bottomEnd = 22.dp, topEnd = 4.dp, bottomStart = 4.dp),
                    modifier = Modifier
                        .size(width = 86.dp, height = 62.dp)
                        .graphicsLayer { rotationZ = -3f }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = p3DeepNavy,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Surface(
                    onClick = onNext,
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 14.dp),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = Color.White)
                    }
                }
                IconButton(onClick = onCycleRepeat) {
                    Icon(if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) p3Cyan else Color.White.copy(alpha = 0.6f))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                P3RShardPill("LYRICS", lyricsEnabled, p3Cyan, p3DeepNavy, Modifier.weight(1f), onLyricsClick)
                P3RShardPill("EQ", false, p3Cyan, p3DeepNavy, Modifier.weight(1f), onOpenEq)
                P3RShardPill("${state.playbackSpeed}X", false, p3Cyan, p3DeepNavy, Modifier.weight(1f), onOpenSpeed)
                P3RShardPill("TIMER", state.sleepTimerRemainingSec != null, p3Cyan, p3DeepNavy, Modifier.weight(1f), onOpenSleep)
            }

            Spacer(Modifier.weight(0.25f))
        }
    }
}

@Composable
private fun P3RShardPill(
    label: String,
    active: Boolean,
    cyan: Color,
    navy: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(topStart = 10.dp, bottomEnd = 10.dp),
        color = if (active) cyan else Color.White.copy(alpha = 0.12f),
        modifier = modifier
            .height(34.dp)
            .graphicsLayer { rotationZ = -2f }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = if (active) navy else Color.White
            )
        }
    }
}

@Composable
private fun InPlaceLyricsBox(
    lines: List<LrcLine>,
    activeIndex: Int,
    onTapToFullscreen: () -> Unit,
    onChangeSource: () -> Unit
) {
    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && activeIndex < lines.size) {
            listState.animateScrollToItem((activeIndex - 1).coerceAtLeast(0))
        }
    }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier
            .fillMaxSize()
            .clickable(onClick = onTapToFullscreen)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(18.dp)) {
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(lines) { idx, line ->
                    val isActive = idx == activeIndex
                    Text(
                        text = line.text,
                        style = if (isActive) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(onClick = onChangeSource) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = "Change .lrc", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onTapToFullscreen) {
                    Icon(Icons.Rounded.Fullscreen, contentDescription = "Immersive lyrics", modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ImmersiveFullScreenLyrics(
    songTitle: String,
    artistName: String,
    artUri: String?,
    lines: List<LrcLine>,
    activeIndex: Int,
    onSeekToLine: (LrcLine) -> Unit,
    onExitImmersive: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(activeIndex) {
        if (activeIndex >= 0 && activeIndex < lines.size) {
            listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { onExitImmersive() })
            }
    ) {
        if (!artUri.isNullOrBlank()) {
            AsyncImage(
                model = artUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(56.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.65f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 28.dp)
        ) {
            Text(songTitle, style = MaterialTheme.typography.titleLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("$artistName · Tap anywhere to exit", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.65f), maxLines = 1)

            Spacer(Modifier.height(16.dp))

            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 56.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(lines) { idx, line ->
                    val isActive = idx == activeIndex
                    Text(
                        text = line.text,
                        style = if (isActive) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineMedium,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.38f),
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSeekToLine(line) }
                    )
                }
            }
        }
    }
}
