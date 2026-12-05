package com.sonora.player.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.UserPreferences
import com.sonora.player.domain.lyrics.LrcLine
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.theme.ThemeMode
import com.sonora.player.ui.util.ArtworkPaletteColors
import com.sonora.player.ui.util.AudioQualityBadge
import com.sonora.player.ui.util.AudioQualityHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveNowPlayingLayout(
    song: SongEntity,
    state: PlaybackUiState,
    prefs: UserPreferences,
    @Suppress("UNUSED_PARAMETER") palette: ArtworkPaletteColors,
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
    onOpenMore: () -> Unit,
    onLyricsClick: () -> Unit,
    onTapToFullscreenLyrics: () -> Unit,
    onChangeLyricsSource: () -> Unit
) {
    val context = LocalContext.current
    val isDark = when (prefs.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val reduceMotion = rememberReduceMotion()
    val colors = rememberM3ExpressiveColors(
        artUri = song.albumArtUri,
        songId = song.id,
        isDark = isDark,
        reduceMotion = reduceMotion
    )

    val qualityBadge by produceState<AudioQualityBadge?>(initialValue = null, song.id) {
        value = AudioQualityHelper.resolve(context, song)
    }
    val audioInfoText = remember(qualityBadge) {
        qualityBadge?.let { "${it.codec} · ${it.detail}" }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        colors.primaryContainer.copy(alpha = if (isDark) 0.24f else 0.18f),
                        Color.Transparent
                    )
                )
            )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp)
        ) {
            val maxArtByHeight = maxHeight * 0.42f
            val maxArtByWidth = maxWidth - 8.dp
            val artSize = minOf(maxArtByWidth, maxArtByHeight).coerceAtLeast(136.dp)
            val compactLayout = maxHeight < 660.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                M3ExpressiveTopBar(
                    audioInfo = audioInfoText,
                    colors = colors,
                    onDismiss = onDismiss,
                    onOpenMore = onOpenMore
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = lyricsEnabled,
                        transitionSpec = {
                            (fadeIn(tween(if (reduceMotion) 0 else 260)) +
                                scaleIn(initialScale = 0.96f)) togetherWith
                                (fadeOut(tween(if (reduceMotion) 0 else 200)) +
                                    scaleOut(targetScale = 0.96f))
                        },
                        label = "art_lyrics_crossfade"
                    ) { showLyrics ->
                        if (showLyrics) {
                            M3ExpressiveInlineLyricsCard(
                                parsedLyrics = parsedLyrics,
                                activeLyricIndex = activeLyricIndex,
                                colors = colors,
                                onOpenFullscreen = onTapToFullscreenLyrics,
                                onChangeSource = onChangeLyricsSource,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(artSize)
                            )
                        } else {
                            M3ExpressiveArtStage(
                                song = song,
                                artSize = artSize,
                                isPlaying = state.isPlaying,
                                colors = colors,
                                reduceMotion = reduceMotion,
                                onPrev = onPrev,
                                onNext = onNext
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(if (compactLayout) 8.dp else 14.dp))

                M3ExpressiveTitleBlock(
                    title = song.title,
                    artist = song.artistName,
                    isLiked = isLiked,
                    colors = colors,
                    reduceMotion = reduceMotion,
                    onToggleLike = onToggleLike
                )

                Spacer(modifier = Modifier.height(if (compactLayout) 10.dp else 16.dp))

                M3ExpressiveWavySeekBar(
                    positionMs = state.positionMs,
                    durationMs = state.durationMs,
                    isPlaying = state.isPlaying,
                    colors = colors,
                    reduceMotion = reduceMotion,
                    onSeek = onSeek
                )

                Spacer(modifier = Modifier.height(if (compactLayout) 12.dp else 18.dp))

                M3ExpressiveMainControls(
                    isPlaying = state.isPlaying,
                    colors = colors,
                    reduceMotion = reduceMotion,
                    onPrev = onPrev,
                    onTogglePlayPause = onTogglePlayPause,
                    onNext = onNext
                )

                Spacer(modifier = Modifier.height(if (compactLayout) 10.dp else 14.dp))

                M3ExpressiveSecondaryRail(
                    shuffleEnabled = state.shuffleEnabled,
                    repeatMode = state.repeatMode,
                    lyricsEnabled = lyricsEnabled,
                    colors = colors,
                    reduceMotion = reduceMotion,
                    onToggleShuffle = onToggleShuffle,
                    onCycleRepeat = onCycleRepeat,
                    onToggleLyrics = onLyricsClick,
                    onOpenQueue = onOpenQueue
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun M3ExpressiveTopBar(
    audioInfo: String?,
    colors: M3ExpressiveColorScheme,
    onDismiss: () -> Unit,
    onOpenMore: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = "Collapse") {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onDismiss()
                },
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Collapse",
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Now Playing",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!audioInfo.isNullOrBlank()) {
                Text(
                    text = audioInfo,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = "More options") {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenMore()
                },
            shape = CircleShape,
            color = colors.surfaceContainerHigh,
            contentColor = colors.onSurface
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.MoreHoriz,
                    contentDescription = "More options",
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun M3ExpressiveArtStage(
    song: SongEntity,
    artSize: Dp,
    isPlaying: Boolean,
    colors: M3ExpressiveColorScheme,
    reduceMotion: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val motion = remember { MotionScheme.expressive() }

    val haloPolygon = remember(song.id) { M3ExpressiveShapes.haloShapeForSong(song.id) }
    val haloMorph = remember(haloPolygon) {
        Morph(M3ExpressiveShapes.Squircle, haloPolygon)
    }
    val haloMorphProgress by animateFloatAsState(
        targetValue = if (isPlaying) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else motion.defaultSpatialSpec(),
        label = "halo_morph"
    )
    val haloShape = remember(haloMorph, haloMorphProgress) {
        MorphShape(morph = haloMorph, progress = haloMorphProgress)
    }
    val haloRotation by rememberHaloRotationState(
        isPlaying = isPlaying,
        reduceMotion = reduceMotion
    )

    val trackPulseScale = remember { Animatable(1f) }
    LaunchedEffect(song.id) {
        if (!reduceMotion) {
            trackPulseScale.snapTo(0.94f)
            trackPulseScale.animateTo(1f, animationSpec = motion.defaultSpatialSpec())
        }
    }

    var dragOffsetX by remember(song.id) { mutableFloatStateOf(0f) }
    val swipeThresholdPx = with(density) { 72.dp.toPx() }
    val animatedDragX by animateFloatAsState(
        targetValue = dragOffsetX,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "art_swipe_x"
    )

    val haloSize = artSize + 24.dp
    val coverShape = RoundedCornerShape(28.dp)

    Box(
        modifier = Modifier
            .size(haloSize)
            .graphicsLayer {
                translationX = animatedDragX * 0.45f
                scaleX = trackPulseScale.value
                scaleY = trackPulseScale.value
            }
            .pointerInput(song.id) {
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-swipeThresholdPx * 1.4f, swipeThresholdPx * 1.4f)
                    },
                    onDragEnd = {
                        when {
                            dragOffsetX <= -swipeThresholdPx -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNext()
                            }
                            dragOffsetX >= swipeThresholdPx -> {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onPrev()
                            }
                        }
                        scope.launch { dragOffsetX = 0f }
                    },
                    onDragCancel = {
                        dragOffsetX = 0f
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        // Decorative expressive halo behind the album art (only the halo rotates)
        Box(
            modifier = Modifier
                .size(haloSize)
                .graphicsLayer {
                    rotationZ = haloRotation
                }
                .clip(haloShape)
                .background(colors.primaryContainer.copy(alpha = 0.72f))
        )

        // Album cover: always 100% visible, never rotated, zero overlays
        Surface(
            modifier = Modifier
                .size(artSize)
                .clip(coverShape),
            shape = coverShape,
            color = colors.surfaceContainerHighest,
            tonalElevation = 2.dp
        ) {
            if (!song.albumArtUri.isNullOrBlank()) {
                ArtworkImage(
                    artUri = song.albumArtUri,
                    contentDescription = "${song.title} album art",
                    cornerRadius = 0.dp,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Missing album art",
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun M3ExpressiveInlineLyricsCard(
    parsedLyrics: List<LrcLine>,
    activeLyricIndex: Int,
    colors: M3ExpressiveColorScheme,
    onOpenFullscreen: () -> Unit,
    onChangeSource: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = if (parsedLyrics.isNotEmpty()) onOpenFullscreen else onChangeSource
            ),
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow
    ) {
        if (parsedLyrics.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "No lyrics found",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap to search or pick a lyrics source",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val safeIndex = activeLyricIndex.coerceIn(0, parsedLyrics.lastIndex)
            val start = (safeIndex - 1).coerceAtLeast(0)
            val end = (safeIndex + 2).coerceAtMost(parsedLyrics.lastIndex)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                for (i in start..end) {
                    val isCurrent = i == safeIndex
                    Text(
                        text = parsedLyrics[i].text,
                        fontSize = if (isCurrent) 20.sp else 16.sp,
                        lineHeight = if (isCurrent) 26.sp else 22.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                        color = if (isCurrent) colors.onSurface else colors.onSurfaceVariant.copy(alpha = 0.65f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}
