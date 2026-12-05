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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.RepeatOn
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
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import kotlin.math.abs
import com.sonora.player.data.preferences.ProgressBarStyle
import androidx.compose.animation.core.spring
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.material.icons.rounded.DragHandle
import android.view.ContextThemeWrapper
import androidx.compose.runtime.produceState
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.framework.CastButtonFactory
import androidx.compose.ui.zIndex
import com.sonora.player.ui.util.AudioQualityBadge
import com.sonora.player.ui.util.AudioQualityHelper
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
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
import com.sonora.player.data.preferences.IconographyStyle
import com.sonora.player.data.preferences.NowPlayingButtonStyle
import com.sonora.player.data.preferences.NowPlayingStyle
import com.sonora.player.data.preferences.UserPreferences
import com.sonora.player.domain.lyrics.LrcLine
import com.sonora.player.domain.lyrics.LrcParser
import com.sonora.player.domain.lyrics.VocalOnsetDetector
import com.sonora.player.domain.lyrics.VocalTimingProfile
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.AnimatedWaveformBars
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
    val prefs by viewModel.effectivePreferences.collectAsState()
    val likedIds by viewModel.likedSongIds.collectAsState()
    val statusMessage by viewModel.statusMessage.collectAsState()
    val song = state.currentSong
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    DisposableEffect(prefs.keepScreenOnNowPlaying) {
        view.keepScreenOn = prefs.keepScreenOnNowPlaying
        onDispose { view.keepScreenOn = false }
    }

    var showQueueSheet by remember { mutableStateOf(false) }
    var showEqSheet by remember { mutableStateOf(false) }
    var showSpeedSheet by remember { mutableStateOf(false) }
    var showSleepSheet by remember { mutableStateOf(false) }
    var showAbLoopDialog by remember { mutableStateOf(false) }
    var showLyricsSourceDialog by remember { mutableStateOf(false) }
    var showTypeLrcDialog by remember { mutableStateOf(false) }
    var lyricsEnabled by remember { mutableStateOf(false) }
    var showImmersiveLyrics by remember { mutableStateOf(false) }

    val lyricsEntity by remember(song?.id) {
        if (song != null) viewModel.observeLyrics(song.id) else kotlinx.coroutines.flow.flowOf(null)
    }.collectAsState(initial = null)

    val npContext = LocalContext.current
    val hasSyncedTimestamps = remember(lyricsEntity?.rawLrc) {
        lyricsEntity?.rawLrc?.let { Regex("""\[\d{1,3}:\d{2}""").containsMatchIn(it) } == true
    }

    LaunchedEffect(song?.id, lyricsEntity?.songId, hasSyncedTimestamps) {
        if (song != null) {
            viewModel.ensureSyncedLyrics(song, hasSyncedTimestamps)
        }
    }

    val qualityBadge by produceState<AudioQualityBadge?>(initialValue = null, song?.id) {
        value = song?.let { AudioQualityHelper.resolve(npContext, it) }
    }

    val vocalTiming by produceState(initialValue = VocalTimingProfile(), song?.id, hasSyncedTimestamps) {
        if (song != null && !hasSyncedTimestamps) {
            VocalOnsetDetector.observeVocalTiming(npContext, song).collect { profile ->
                value = profile
            }
        } else {
            value = VocalTimingProfile()
        }
    }

    val parsedLyrics = remember(lyricsEntity?.rawLrc, song?.durationMs, vocalTiming) {
        lyricsEntity?.rawLrc?.let {
            LrcParser.parse(
                raw = it,
                songDurationMs = song?.durationMs ?: 0L,
                vocalStartMs = vocalTiming.firstVocalMs,
                activeVocalSlotsMs = vocalTiming.activeVocalSlotsMs
            )
        }.orEmpty()
    }
    val currentSyncOffsetMs = song?.let { prefs.lyricSyncOffsets[it.id] } ?: 0L
    val activeLyricIndex = remember(parsedLyrics, state.positionMs, currentSyncOffsetMs) {
        LrcParser.findActiveIndex(parsedLyrics, state.positionMs, currentSyncOffsetMs)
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
    val spinAngle = if (state.isPlaying && prefs.artworkMotionStyle == ArtworkMotionStyle.SLOW_SPIN) {
        val spinTransition = rememberInfiniteTransition(label = "artSpin")
        spinTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spinAngle"
        ).value
    } else 0f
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
                    palette = palette,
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

                NowPlayingStyle.M3_EXPRESSIVE -> M3ExpressiveNowPlayingLayout(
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
    LaunchedEffect(prefs.chromecastEnabled) {
        if (prefs.chromecastEnabled) {
            viewModel.playbackController.initCastIfAvailable()
        }
    }

    if (prefs.chromecastEnabled && !showImmersiveLyrics) {
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 18.dp, end = 74.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (state.isCasting && !state.castDeviceName.isNullOrBlank()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = "Casting · ${state.castDeviceName}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            AndroidView(
                factory = { ctx ->
                    val themed = ContextThemeWrapper(ctx, androidx.appcompat.R.style.Theme_AppCompat_DayNight)
                    MediaRouteButton(themed).apply {
                        runCatching { CastButtonFactory.setUpMediaRouteButton(ctx, this) }
                    }
                },
                modifier = Modifier.size(40.dp)
            )
        }
    }

    if (prefs.showQualityBadgesOnPlayer && qualityBadge != null && !showImmersiveLyrics) {
        val qb = qualityBadge!!
        Surface(
            shape = CircleShape,
            color = if (qb.isAtmos) Color(0xFF00B4D8).copy(alpha = 0.24f) else if (qb.isHiRes) MaterialTheme.colorScheme.primary.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.78f),
            border = BorderStroke(1.dp, if (qb.isAtmos) Color(0xFF00D4FF) else if (qb.isHiRes) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 64.dp)
        ) {
            val badgeText = buildString {
                if (qb.isHiRes && !qb.isAtmos) append("HI-RES · ")
                append(qb.codec)
                if (qb.detail.isNotBlank()) append(" · ${qb.detail}")
            }
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (qb.isAtmos) Color(0xFF80EEFF) else if (qb.isHiRes) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }

    AnimatedVisibility(
        visible = showImmersiveLyrics && song != null,
        enter = fadeIn(tween(300, easing = FastOutSlowInEasing)) +
            slideInVertically(tween(340, easing = FastOutSlowInEasing)) { it / 8 } +
            scaleIn(tween(320, easing = FastOutSlowInEasing), initialScale = 0.96f),
        exit = fadeOut(tween(240, easing = FastOutSlowInEasing)) +
            slideOutVertically(tween(260, easing = FastOutSlowInEasing)) { it / 8 } +
            scaleOut(tween(240, easing = FastOutSlowInEasing), targetScale = 0.96f),
        modifier = Modifier.fillMaxSize()
    ) {
        if (song != null) {
            ImmersiveFullScreenLyrics(
                songTitle = song.title,
                artistName = song.artistName,
                artUri = song.albumArtUri,
                palette = palette,
                isPlaying = state.isPlaying,
                positionMs = state.positionMs,
                durationMs = state.durationMs,
                lines = parsedLyrics,
                activeIndex = activeLyricIndex,
                animatedLyricsEnabled = prefs.animatedLyricsEnabled,
                lyricBlurEnabled = prefs.lyricBlurEnabled,
                lyricBlurStrength = prefs.lyricBlurStrength,
                syncOffsetMs = currentSyncOffsetMs,
                onAdjustSyncOffset = { deltaMs ->
                    song.let { s ->
                        val next = if (deltaMs == Long.MIN_VALUE) 0L else (currentSyncOffsetMs + deltaMs).coerceIn(-30_000L, 30_000L)
                        viewModel.setLyricSyncOffset(s.id, next)
                    }
                },
                onTogglePlayPause = { viewModel.playbackController.togglePlayPause() },
                onSeekMs = { viewModel.playbackController.seekTo(it) },
                onSeekToLine = { viewModel.playbackController.seekTo((it.timeMs - currentSyncOffsetMs).coerceAtLeast(0L)) },
                onOpenLyricsSource = { showLyricsSourceDialog = true },
                onExitImmersive = { showImmersiveLyrics = false }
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
            var draggedIdx by remember { mutableStateOf<Int?>(null) }
            var dragDeltaY by remember { mutableStateOf(0f) }
            val rowHeightPx = with(androidx.compose.ui.platform.LocalDensity.current) { 64.dp.toPx() }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Up Next", style = MaterialTheme.typography.headlineMedium)
                Text("Hold & drag handle to reorder", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            LazyColumn(modifier = Modifier.height(400.dp)) {
                itemsIndexed(state.queue, key = { idx, s -> "${idx}_${s.id}" }) { idx, qSong ->
                    val isDragging = draggedIdx == idx
                    Surface(
                        color = if (isDragging) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f) else Color.Transparent,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(if (isDragging) 10f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) dragDeltaY else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
                            }
                            .clickable { viewModel.playbackController.jumpToQueueIndex(idx) }
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.DragHandle,
                                contentDescription = "Drag to reorder",
                                tint = if (isDragging) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .pointerInput(idx, state.queue.size) {
                                        detectDragGestures(
                                            onDragStart = {
                                                draggedIdx = idx
                                                dragDeltaY = 0f
                                                if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            },
                                            onDragEnd = {
                                                draggedIdx = null
                                                dragDeltaY = 0f
                                            },
                                            onDragCancel = {
                                                draggedIdx = null
                                                dragDeltaY = 0f
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragDeltaY += dragAmount.y
                                                val current = draggedIdx ?: return@detectDragGestures
                                                if (dragDeltaY > rowHeightPx && current < state.queue.lastIndex) {
                                                    viewModel.playbackController.moveQueueItem(current, current + 1)
                                                    draggedIdx = current + 1
                                                    dragDeltaY -= rowHeightPx
                                                    if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                } else if (dragDeltaY < -rowHeightPx && current > 0) {
                                                    viewModel.playbackController.moveQueueItem(current, current - 1)
                                                    draggedIdx = current - 1
                                                    dragDeltaY += rowHeightPx
                                                    if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }
                                        )
                                    }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    qSong.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (idx == state.currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(qSong.artistName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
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

    if (prefs.abLoopEnabled && !showImmersiveLyrics && song != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                onClick = { showAbLoopDialog = true },
                shape = CircleShape,
                color = if (state.abLoopActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 64.dp, end = 20.dp)
            ) {
                Text(
                    text = if (state.abLoopActive) "A–B ON" else "A–B",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (state.abLoopActive) Color.Black else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }

    if (showAbLoopDialog) {
        AlertDialog(
            onDismissRequest = { showAbLoopDialog = false },
            title = { Text("Quick A–B Loop") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "A: ${state.abLoopPointA?.let { ShareHelper.formatDuration(it) } ?: "Not set"}  ·  B: ${state.abLoopPointB?.let { ShareHelper.formatDuration(it) } ?: "Not set"}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    TextButton(onClick = { viewModel.playbackController.setAbPointA() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Set Point A (${ShareHelper.formatDuration(state.positionMs)})")
                    }
                    TextButton(onClick = { viewModel.playbackController.setAbPointB(); showAbLoopDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Set Point B & Start Loop (${ShareHelper.formatDuration(state.positionMs)})")
                    }
                    TextButton(onClick = { viewModel.playbackController.clearAbLoop(); showAbLoopDialog = false }, modifier = Modifier.fillMaxWidth()) {
                        Text("Clear A–B Loop", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showAbLoopDialog = false }) { Text("Done") } }
        )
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
    val defaultAnim = rememberInfiniteTransition(label = "defaultNpAnim")
    val defaultDrift by defaultAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "defaultDrift"
    )
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = palette.primary.copy(alpha = 0.16f),
                radius = size.width * (0.42f + defaultDrift * 0.08f),
                center = Offset(size.width * (0.20f + defaultDrift * 0.25f), size.height * 0.25f)
            )
            drawCircle(
                color = palette.secondary.copy(alpha = 0.14f),
                radius = size.width * (0.36f + (1f - defaultDrift) * 0.08f),
                center = Offset(size.width * (0.82f - defaultDrift * 0.22f), size.height * 0.68f)
            )
        }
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
            val playBtnScale by animateFloatAsState(if (state.isPlaying) 1.06f else 0.96f, label = "playBtnScale")
            Box(modifier = Modifier.scale(playBtnScale)) {
            when (prefs.nowPlayingButtonStyle) {
                NowPlayingButtonStyle.CHUNKY_SQUIRCLE_DOCK -> {
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = RoundedCornerShape(24.dp),
                        color = palette.primary,
                        modifier = Modifier.size(width = 84.dp, height = 64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_pause), tint = Color.Black, modifier = Modifier.size(36.dp))
                        }
                    }
                }
                NowPlayingButtonStyle.ARCHITECTURAL_OUTLINED -> {
                    OutlinedIconButton(
                        onClick = onTogglePlayPause,
                        shape = RoundedCornerShape(4.dp),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface),
                        modifier = Modifier.size(68.dp)
                    ) {
                        Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_pause), modifier = Modifier.size(34.dp))
                    }
                }
                NowPlayingButtonStyle.SKEWED_ACTION_SHARDS -> {
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = skewedParallelogram(22f),
                        color = palette.primary,
                        modifier = Modifier.size(width = 86.dp, height = 58.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_pause), tint = Color.Black, modifier = Modifier.size(34.dp))
                        }
                    }
                }
                NowPlayingButtonStyle.HARDWARE_TACTILE_KNOBS -> {
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)),
                        tonalElevation = 12.dp,
                        modifier = Modifier.size(76.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_pause), tint = palette.primary, modifier = Modifier.size(36.dp))
                        }
                    }
                }
                else -> {
                    FilledIconButton(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.cd_play_pause), tint = Color.Black, modifier = Modifier.size(38.dp))
                    }
                }
            }
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = onCycleRepeat) {
                Icon(if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(14.dp))

        if (prefs.iconographyStyle == IconographyStyle.MINIMAL_TEXT_ONLY) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = onOpenSleep) { Text("TIMER", style = MaterialTheme.typography.labelSmall) }
                TextButton(onClick = onOpenSpeed) { Text("${state.playbackSpeed}X", style = MaterialTheme.typography.labelSmall) }
                TextButton(onClick = onOpenEq) { Text("EQ", style = MaterialTheme.typography.labelSmall) }
                TextButton(onClick = onLyricsClick) { Text("LYRICS", style = MaterialTheme.typography.labelSmall) }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton(onClick = onOpenSleep) { Icon(Icons.Rounded.NightlightRound, contentDescription = "Sleep timer", tint = if (state.sleepTimerRemainingSec != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                IconButton(onClick = onOpenSpeed) { Icon(Icons.Rounded.Speed, contentDescription = "Playback speed") }
                IconButton(onClick = onOpenEq) { Icon(Icons.Rounded.Equalizer, contentDescription = "Equalizer") }
                IconButton(onClick = onLyricsClick) { Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = if (lyricsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
        Spacer(Modifier.weight(0.4f))
    }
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
        // Animated playful pop-art background bubbles
        val popAnim = rememberInfiniteTransition(label = "popMotion")
        val popFloat by popAnim.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3000, easing = LinearEasing), RepeatMode.Reverse),
            label = "popFloat"
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(color = palette.primary.copy(alpha = 0.26f), radius = size.width * (0.48f + popFloat * 0.06f), center = Offset(size.width * (0.15f + popFloat * 0.10f), size.height * 0.18f))
            drawCircle(color = palette.secondary.copy(alpha = 0.24f), radius = size.width * (0.42f + (1f - popFloat) * 0.06f), center = Offset(size.width * (0.88f - popFloat * 0.12f), size.height * 0.42f))
            drawCircle(color = palette.primary.copy(alpha = 0.20f), radius = size.width * (0.32f + popFloat * 0.05f), center = Offset(size.width * 0.22f, size.height * (0.82f - popFloat * 0.08f)))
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
        val artAnim = rememberInfiniteTransition(label = "artMotion")
        val artDrift by artAnim.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(4600, easing = LinearEasing), RepeatMode.Reverse),
            label = "artDrift"
        )
        // Animated organic brushstroke / vinyl halo rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = palette.secondary.copy(alpha = 0.14f),
                radius = size.width * (0.58f + artDrift * 0.08f),
                center = Offset(size.width * (0.72f - artDrift * 0.08f), size.height * 0.42f)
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
// STYLE 4: JAP R&B (Persona 3 Reload UI — Artwork Palette, Snappy Animations, True Skewed Cut-Ins!)
// ==============================================================================
private fun skewedParallelogram(skewPx: Float = 28f): androidx.compose.foundation.shape.GenericShape =
    androidx.compose.foundation.shape.GenericShape { size, _ ->
        val s = skewPx.coerceAtMost(size.width * 0.25f)
        moveTo(s, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width - s, size.height)
        lineTo(0f, size.height)
        close()
    }

@Composable
private fun JapRnbNowPlayingLayout(
    song: SongEntity,
    state: PlaybackUiState,
    prefs: UserPreferences,
    palette: ArtworkPaletteColors,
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
    // Fast, snappy Persona 3 Reload style continuous motion
    val fastAnim = rememberInfiniteTransition(label = "p3rFast")
    val sweep by fastAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Reverse),
        label = "p3rSweep"
    )
    val spinReticle by fastAnim.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(5500, easing = LinearEasing), RepeatMode.Restart),
        label = "p3rReticle"
    )
    val pulseBeat by fastAnim.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
        label = "p3rBeat"
    )
    val artScale = if (state.isPlaying) pulseBeat else 0.94f

    val slantShape = remember { skewedParallelogram(32f) }
    val subtleSlant = remember { skewedParallelogram(20f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.primary.copy(alpha = 0.45f),
                        palette.secondary.copy(alpha = 0.28f),
                        palette.background.copy(alpha = 0.96f),
                        Color(0xFF07080D)
                    )
                )
            )
    ) {
        // Fast-moving Persona 3 Reload diagonal cut-in shards & target reticle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val offset = sweep * 110f
            val topSlash = Path().apply {
                moveTo(0f, size.height * 0.08f + offset * 0.4f)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height * 0.24f - offset * 0.5f)
                lineTo(0f, size.height * 0.36f + offset * 0.3f)
                close()
            }
            drawPath(topSlash, color = palette.primary.copy(alpha = 0.20f))

            val midSlash = Path().apply {
                moveTo(0f, size.height * 0.52f - offset * 0.6f)
                lineTo(size.width, size.height * 0.40f + offset * 0.5f)
                lineTo(size.width, size.height * 0.56f + offset * 0.4f)
                lineTo(0f, size.height * 0.68f - offset * 0.3f)
                close()
            }
            drawPath(midSlash, color = palette.secondary.copy(alpha = 0.16f))

            val bottomSlash = Path().apply {
                moveTo(size.width * 0.12f, size.height * 0.80f - offset * 0.4f)
                lineTo(size.width, size.height * 0.68f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(bottomSlash, color = palette.primary.copy(alpha = 0.22f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sharp Skewed P3R Top HUD (Genre only, no Full Moon text)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onDismiss,
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = subtleSlant,
                    border = BorderStroke(1.5.dp, palette.primary)
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    color = palette.primary,
                    shape = slantShape
                ) {
                    Text(
                        text = song.genre.uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Black,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)
                    )
                }

                Surface(
                    onClick = onOpenQueue,
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = subtleSlant,
                    border = BorderStroke(1.5.dp, palette.secondary)
                ) {
                    Icon(
                        Icons.Rounded.QueueMusic,
                        contentDescription = "Queue",
                        tint = palette.secondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.weight(0.45f))

            // Animated Rotating Geometric Reticle + Skewed Offset Artwork Shard
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                if (!lyricsEnabled) {
                    // Rotating sharp-cornered reticle frame behind artwork
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.94f)
                            .rotate(spinReticle)
                            .background(Color.Transparent)
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                color = palette.secondary.copy(alpha = 0.45f),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                            )
                        }
                    }
                    // High-contrast offset color slab
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.84f)
                            .offset(x = 10.dp, y = 10.dp)
                            .background(palette.primary)
                    )
                }

                AnimatedContent(
                    targetState = Triple(song.id, lyricsEnabled && parsedLyrics.isNotEmpty(), song.albumArtUri),
                    modifier = Modifier.fillMaxSize(0.84f),
                    label = "artOrLyricsP3R"
                ) { (_, showLyricsInPlace, art) ->
                    if (showLyricsInPlace) {
                        InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
                    } else {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            border = BorderStroke(2.5.dp, Color.White),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            ArtworkImage(
                                artUri = art,
                                contentDescription = song.title,
                                cornerRadius = 2.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Overlapping P3R High-Contrast Skewed Ribbons for Song & Artist
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = Color.White,
                        shape = subtleSlant
                    ) {
                        Text(
                            text = song.title.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = subtleSlant,
                        border = BorderStroke(1.dp, palette.secondary.copy(alpha = 0.7f)),
                        modifier = Modifier.offset(x = 10.dp)
                    ) {
                        Text(
                            text = "${song.artistName} · ${song.albumName}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.secondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    onClick = onToggleLike,
                    shape = subtleSlant,
                    color = if (isLiked) palette.primary else Color.Black.copy(alpha = 0.55f),
                    border = BorderStroke(1.5.dp, palette.primary),
                    modifier = Modifier.size(width = 52.dp, height = 46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_like),
                            tint = if (isLiked) Color.Black else Color.White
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
                Text(ShareHelper.formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, color = palette.primary, fontWeight = FontWeight.Bold)
                Text(ShareHelper.formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
            }

            Spacer(Modifier.height(14.dp))

            // Snappy Skewed P3R Command Deck
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (state.shuffleEnabled) palette.primary else Color.White.copy(alpha = 0.65f))
                }
                Surface(
                    onClick = onPrev,
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = subtleSlant,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier.size(width = 56.dp, height = 46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = Color.White)
                    }
                }
                Surface(
                    onClick = onTogglePlayPause,
                    color = palette.primary,
                    shape = slantShape,
                    modifier = Modifier.size(width = 96.dp, height = 58.dp)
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
                Surface(
                    onClick = onNext,
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = subtleSlant,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier.size(width = 56.dp, height = 46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = Color.White)
                    }
                }
                IconButton(onClick = onCycleRepeat) {
                    Icon(if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (state.repeatMode != Player.REPEAT_MODE_OFF) palette.primary else Color.White.copy(alpha = 0.65f))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                P3RShardPill("LYRICS", lyricsEnabled, palette.primary, Color.Black, subtleSlant, Modifier.weight(1f), onLyricsClick)
                P3RShardPill("EQ", false, palette.secondary, Color.Black, subtleSlant, Modifier.weight(1f), onOpenEq)
                P3RShardPill("${state.playbackSpeed}X", false, palette.secondary, Color.Black, subtleSlant, Modifier.weight(1f), onOpenSpeed)
                P3RShardPill("TIMER", state.sleepTimerRemainingSec != null, palette.primary, Color.Black, subtleSlant, Modifier.weight(1f), onOpenSleep)
            }

            Spacer(Modifier.weight(0.25f))
        }
    }
}

@Composable
private fun P3RShardPill(
    label: String,
    active: Boolean,
    accent: Color,
    darkText: Color,
    shape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = if (active) accent else Color.Black.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
        modifier = modifier.height(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Black,
                color = if (active) darkText else Color.White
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
    palette: ArtworkPaletteColors,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    lines: List<LrcLine>,
    activeIndex: Int,
    animatedLyricsEnabled: Boolean,
    lyricBlurEnabled: Boolean,
    lyricBlurStrength: Float,
    syncOffsetMs: Long,
    onAdjustSyncOffset: (Long) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekMs: (Long) -> Unit,
    onSeekToLine: (LrcLine) -> Unit,
    onOpenLyricsSource: () -> Unit,
    onExitImmersive: () -> Unit
) {
    val listState = rememberLazyListState()
    var syncedMode by remember { mutableStateOf(true) }

    // Smooth blended palette backdrop matching the reference app (no harsh box edges)
    val deepTone = Color(
        red = (palette.primary.red * 0.24f + palette.background.red * 0.76f).coerceIn(0f, 1f),
        green = (palette.primary.green * 0.24f + palette.background.green * 0.76f).coerceIn(0f, 1f),
        blue = (palette.primary.blue * 0.24f + palette.background.blue * 0.76f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val midTone = Color(
        red = (palette.secondary.red * 0.20f + palette.background.red * 0.80f).coerceIn(0f, 1f),
        green = (palette.secondary.green * 0.20f + palette.background.green * 0.80f).coerceIn(0f, 1f),
        blue = (palette.secondary.blue * 0.20f + palette.background.blue * 0.80f).coerceIn(0f, 1f),
        alpha = 1f
    )

    LaunchedEffect(activeIndex, syncedMode) {
        if (syncedMode && activeIndex >= 0 && activeIndex < lines.size) {
            listState.animateScrollToItem((activeIndex - 2).coerceAtLeast(0))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(deepTone, midTone, deepTone)))
    ) {
        if (!artUri.isNullOrBlank()) {
            AsyncImage(
                model = artUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(72.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                deepTone.copy(alpha = 0.88f),
                                midTone.copy(alpha = 0.86f),
                                deepTone.copy(alpha = 0.92f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            // Top floating Mini-Player Pill
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtworkImage(artUri, songTitle, modifier = Modifier.size(42.dp), cornerRadius = 21.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(songTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(artistName, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onTogglePlayPause) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = Color.White
                        )
                    }
                }
            }

            // Seamless DstIn alpha-blended lyrics list + Depth-of-Field blur on inactive lines
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 84.dp, horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.14f to Color.Black,
                                0.86f to Color.Black,
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            ) {
                itemsIndexed(lines) { idx, line ->
                    val isActive = syncedMode && idx == activeIndex
                    val isPast = syncedMode && activeIndex >= 0 && idx < activeIndex
                    val distance = if (syncedMode && activeIndex >= 0) abs(idx - activeIndex) else 0

                    val targetScale = if (!syncedMode) 0.96f else if (isActive) 1.03f else 0.94f
                    val animScale by animateFloatAsState(
                        targetValue = targetScale,
                        animationSpec = if (animatedLyricsEnabled) {
                            spring(dampingRatio = 0.76f, stiffness = 300f)
                        } else tween(120),
                        label = "lyricScale_$idx"
                    )
                    val animColor by animateColorAsState(
                        targetValue = when {
                            !syncedMode -> Color.White.copy(alpha = 0.92f)
                            isActive -> Color.White
                            isPast -> Color.White.copy(alpha = 0.24f)
                            else -> Color.White.copy(alpha = 0.42f)
                        },
                        animationSpec = tween(if (animatedLyricsEnabled) 360 else 120, easing = FastOutSlowInEasing),
                        label = "lyricColor_$idx"
                    )
                    val targetBlur = if (lyricBlurEnabled && syncedMode && !isActive && distance > 0) {
                        (distance.coerceAtMost(3) * lyricBlurStrength * 0.9f).dp
                    } else 0.dp
                    val animBlur by animateDpAsState(
                        targetValue = targetBlur,
                        animationSpec = tween(if (animatedLyricsEnabled) 320 else 100),
                        label = "lyricBlur_$idx"
                    )

                    Text(
                        text = line.text,
                        style = if (isActive) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.headlineMedium,
                        fontWeight = if (isActive || !syncedMode) FontWeight.Bold else FontWeight.SemiBold,
                        color = animColor,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .blur(animBlur)
                            .graphicsLayer {
                                scaleX = animScale
                                scaleY = animScale
                                transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                            }
                            .clickable { onSeekToLine(line) }
                    )
                }
            }

            // Per-song Sync Offset Adjuster (-0.5s / Reset / +0.5s)
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onAdjustSyncOffset(-500L) },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.42f)
                ) {
                    Text("-0.5s", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = { onAdjustSyncOffset(Long.MIN_VALUE) },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.42f)
                ) {
                    val label = if (syncOffsetMs == 0L) "Sync 0.0s" else String.format("Sync %+.1fs", syncOffsetMs / 1000f)
                    Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White.copy(alpha = 0.88f), modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = { onAdjustSyncOffset(500L) },
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.42f)
                ) {
                    Text("+0.5s", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                }
                val firstLineMs = lines.firstOrNull()?.timeMs ?: 0L
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = {
                        // Snap line 0 to current playback position
                        val targetOffset = firstLineMs - positionMs
                        onAdjustSyncOffset(targetOffset - syncOffsetMs)
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                ) {
                    Text("Vocals Here", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }

            // Bottom Control Dock
            val safeDur = durationMs.coerceAtLeast(1L)
            val smoothProg by animateFloatAsState(
                targetValue = (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
                animationSpec = tween(110, easing = LinearEasing),
                label = "lyricsProg"
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = onTogglePlayPause,
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(width = 64.dp, height = 52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                        SonoraProgressBar(
                            progress = smoothProg,
                            style = ProgressBarStyle.WAVY,
                            isPlaying = isPlaying,
                            onSeekFraction = { onSeekMs((it * safeDur).toLong()) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onExitImmersive,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { syncedMode = true },
                        shape = CircleShape,
                        color = if (syncedMode) MaterialTheme.colorScheme.primaryContainer else Color.Black.copy(alpha = 0.45f)
                    ) {
                        Text(
                            "Synced",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (syncedMode) MaterialTheme.colorScheme.onPrimaryContainer else Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        onClick = { syncedMode = false },
                        shape = CircleShape,
                        color = if (!syncedMode) MaterialTheme.colorScheme.primaryContainer else Color.Black.copy(alpha = 0.45f)
                    ) {
                        Text(
                            "Static",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (!syncedMode) MaterialTheme.colorScheme.onPrimaryContainer else Color.White.copy(alpha = 0.78f),
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                }
                Surface(
                    onClick = onOpenLyricsSource,
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "Lyrics options", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}


// ==============================================================================
// STYLE 5: MATERIAL 3 EXPRESSIVE (Unique Scalloped Art Stage + Asymmetric Hero Play Pill)
// ==============================================================================
@Composable
private fun M3ExpressiveNowPlayingLayout(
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
    val pulseAnim = rememberInfiniteTransition(label = "m3ScallopPulse")
    val lobeDepth by pulseAnim.animateFloat(
        initialValue = if (state.isPlaying) 0.045f else 0.02f,
        targetValue = if (state.isPlaying) 0.075f else 0.025f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lobeDepth"
    )
    val slowSpin by pulseAnim.animateFloat(
        initialValue = 0f,
        targetValue = if (state.isPlaying) 360f else 0f,
        animationSpec = infiniteRepeatable(tween(28000, easing = LinearEasing), RepeatMode.Restart),
        label = "scallopSpin"
    )

    val scallopedShape = remember(lobeDepth) {
        androidx.compose.foundation.shape.GenericShape { size, _ ->
            val cx = size.width / 2f
            val cy = size.height / 2f
            val baseR = minOf(cx, cy) * 0.92f
            val lobes = 12
            val steps = 144
            for (s in 0..steps) {
                val theta = (s.toFloat() / steps) * (2f * Math.PI.toFloat())
                val r = baseR * (1f + lobeDepth * kotlin.math.cos(lobes * theta))
                val x = cx + r * kotlin.math.cos(theta)
                val y = cy + r * kotlin.math.sin(theta)
                if (s == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    }

    val playCorner by animateDpAsState(
        targetValue = if (state.isPlaying) 36.dp else 18.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 340f),
        label = "m3HeroCorner"
    )

    val stageColor = Color(
        red = (palette.primary.red * 0.22f + MaterialTheme.colorScheme.surfaceVariant.red * 0.78f).coerceIn(0f, 1f),
        green = (palette.primary.green * 0.22f + MaterialTheme.colorScheme.surfaceVariant.green * 0.78f).coerceIn(0f, 1f),
        blue = (palette.primary.blue * 0.22f + MaterialTheme.colorScheme.surfaceVariant.blue * 0.78f).coerceIn(0f, 1f),
        alpha = 1f
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Upper Split-Tone Rounded Stage Card
        Surface(
            shape = RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp),
            color = stageColor,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.05f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = stringResource(R.string.cd_back))
                        }
                    }
                    Surface(
                        onClick = onOpenQueue,
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue")
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Unique 12-Lobe Scalloped Flower Artwork Frame
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1f)
                        .scale(artScale)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .rotate(if (state.isPlaying) slowSpin else 0f)
                            .clip(scallopedShape)
                            .background(palette.secondary.copy(alpha = 0.35f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.92f)
                            .clip(scallopedShape)
                    ) {
                        ArtworkImage(
                            artUri = song.albumArtUri,
                            contentDescription = song.title,
                            cornerRadius = 0.dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(effectiveRotation)
                        )
                    }
                    if (lyricsEnabled) {
                        InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
                    }
                }

                Spacer(Modifier.weight(1f))
            }
        }

        // Lower Expressive Control Deck
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Track Title + Artist + Inline Utility Pills
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    song.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${song.artistName} · ${song.albumName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(onClick = onOpenEq, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text("EQ", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        Surface(onClick = onOpenSpeed, shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                            Text("${state.playbackSpeed}x", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        Surface(
                            onClick = onOpenSleep,
                            shape = CircleShape,
                            color = if (state.sleepTimerRemainingSec != null) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                if (state.sleepTimerRemainingSec != null) "${state.sleepTimerRemainingSec / 60}m" else "Timer",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Chunky Wavy Scrubber Capsule
            val duration = state.durationMs.coerceAtLeast(1L)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(ShareHelper.formatDuration(state.positionMs), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    Box(modifier = Modifier.weight(1f)) {
                        SonoraProgressBar(
                            progress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f),
                            style = ProgressBarStyle.WAVY,
                            isPlaying = state.isPlaying,
                            onSeekFraction = { onSeek((it * duration).toLong()) }
                        )
                    }
                    Text(ShareHelper.formatDuration(state.durationMs), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            // Asymmetric Hero Transport Row: Wide Morphing Play/Pause + Paired Skip Squircles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onTogglePlayPause,
                    shape = RoundedCornerShape(playCorner),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1.75f)
                        .height(68.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.isPlaying) "Playing" else "Paused",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Surface(
                    onClick = onPrev,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipPrevious, contentDescription = stringResource(R.string.cd_previous), tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(28.dp))
                    }
                }
                Surface(
                    onClick = onNext,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .weight(0.9f)
                        .height(68.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // Bottom Rail: Wide Lyrics Pill + Shuffle + Repeat + Like
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onLyricsClick,
                    shape = CircleShape,
                    color = if (lyricsEnabled) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Lyrics, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Lyrics", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    onClick = onToggleShuffle,
                    shape = CircleShape,
                    color = if (state.shuffleEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", modifier = Modifier.size(20.dp))
                    }
                }
                Surface(
                    onClick = onCycleRepeat,
                    shape = CircleShape,
                    color = if (state.repeatMode != Player.REPEAT_MODE_OFF) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Repeat",
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    onClick = onToggleLike,
                    shape = CircleShape,
                    color = if (isLiked) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_like),
                            tint = if (isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
