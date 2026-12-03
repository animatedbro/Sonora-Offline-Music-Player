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
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.EditNote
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.sonora.player.R
import com.sonora.player.data.preferences.ArtworkCornerStyle
import com.sonora.player.data.preferences.ArtworkMotionStyle
import com.sonora.player.data.preferences.NowPlayingStyle
import androidx.compose.foundation.BorderStroke
import com.sonora.player.domain.lyrics.LrcLine
import com.sonora.player.domain.lyrics.LrcParser
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.SonoraProgressBar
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
                        palette.primary.copy(alpha = 0.36f),
                        palette.secondary.copy(alpha = 0.24f),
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
            // Full-Screen Immersive Lyrics Mode: controls hidden + blurred song artwork background ONLY here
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
                    IconButton(onClick = { showQueueSheet = true }) {
                        Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue")
                    }
                }

                Spacer(Modifier.weight(0.4f))

                // When lyrics are enabled, replace the song artwork in-place with the synced lyrics view!
                AnimatedContent(
                    targetState = lyricsEnabled && parsedLyrics.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .aspectRatio(1f),
                    label = "artOrLyrics"
                ) { showLyricsInPlace ->
                    if (showLyricsInPlace) {
                        InPlaceLyricsBox(
                            lines = parsedLyrics,
                            activeIndex = activeLyricIndex,
                            onTapToFullscreen = { showImmersiveLyrics = true },
                            onChangeSource = { showLyricsSourceDialog = true }
                        )
                    } else {
                        when (prefs.nowPlayingStyle) {
                            NowPlayingStyle.DEFAULT -> {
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
                            NowPlayingStyle.BUBBLY_POP -> {
                                Surface(
                                    shape = RoundedCornerShape(42.dp),
                                    color = palette.primary.copy(alpha = 0.30f),
                                    border = BorderStroke(3.dp, palette.secondary.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .scale(artScale)
                                ) {
                                    Box(modifier = Modifier.padding(14.dp)) {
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
                                            color = palette.primary,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(10.dp)
                                        ) {
                                            Text(
                                                text = song.genre,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            NowPlayingStyle.ARTISTIC_GALLERY -> {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .scale(artScale)
                                ) {
                                    ArtworkImage(
                                        artUri = song.albumArtUri,
                                        contentDescription = song.title,
                                        cornerRadius = 4.dp,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp)
                                            .rotate(effectiveRotation)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = song.title,
                            style = MaterialTheme.typography.headlineLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${song.artistName} · ${song.albumName}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.toggleLike(song.id)
                    }) {
                        val liked = song.id in likedIds
                        Icon(
                            imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_like),
                            tint = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                statusMessage?.let { msg ->
                    Spacer(Modifier.height(6.dp))
                    Text(msg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }

                Spacer(Modifier.height(14.dp))

                val duration = state.durationMs.coerceAtLeast(1L)
                val progressFraction = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                SonoraProgressBar(
                    progress = progressFraction,
                    style = prefs.progressBarStyle,
                    isPlaying = state.isPlaying,
                    onSeekFraction = { frac ->
                        viewModel.playbackController.seekTo((frac * duration).toLong())
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(ShareHelper.formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(ShareHelper.formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.playbackController.toggleShuffle() }) {
                        Icon(
                            Icons.Rounded.Shuffle,
                            contentDescription = "Shuffle",
                            tint = if (state.shuffleEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { viewModel.playbackController.skipPrevious() }) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), modifier = Modifier.size(34.dp))
                    }
                    FilledIconButton(
                        onClick = {
                            if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.playbackController.togglePlayPause()
                        },
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = if (prefs.nowPlayingStyle == NowPlayingStyle.BUBBLY_POP) palette.primary else MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = Color.Black,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                    IconButton(onClick = { viewModel.playbackController.skipNext() }) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), modifier = Modifier.size(34.dp))
                    }
                    IconButton(onClick = { viewModel.playbackController.cycleRepeatMode() }) {
                        Icon(
                            imageVector = if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    IconButton(onClick = { showSleepSheet = true }) {
                        Icon(
                            Icons.Rounded.NightlightRound,
                            contentDescription = "Sleep timer",
                            tint = if (state.sleepTimerRemainingSec != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showSpeedSheet = true }) {
                        Icon(Icons.Rounded.Speed, contentDescription = "Playback speed")
                    }
                    IconButton(onClick = { showEqSheet = true }) {
                        Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizer")
                    }
                    IconButton(onClick = {
                        if (parsedLyrics.isEmpty()) {
                            showLyricsSourceDialog = true
                        } else {
                            lyricsEnabled = !lyricsEnabled
                        }
                    }) {
                        Icon(
                            Icons.Rounded.Lyrics,
                            contentDescription = "Lyrics",
                            tint = if (lyricsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.weight(0.4f))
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
                androidx.compose.material3.OutlinedTextField(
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
        // Blurred background artwork ONLY during full-screen lyrics mode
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

            // Playback controls are completely hidden in immersive full-screen lyrics mode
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
