package com.sonora.player.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.Morph
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import com.sonora.player.ui.util.ShareHelper
import kotlin.math.PI
import kotlin.math.sin

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveTitleBlock(
    title: String,
    artist: String,
    isLiked: Boolean,
    colors: M3ExpressiveColorScheme,
    reduceMotion: Boolean,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier
) {
    var useCompactSize by remember(title) { mutableStateOf(false) }
    var useMarquee by remember(title) { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            val fontSize = if (useCompactSize) 24.sp else 32.sp
            val lineHeight = if (useCompactSize) 28.sp else 36.sp

            val titleModifier = if (useMarquee && !reduceMotion) {
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        val fadePx = 24.dp.toPx().coerceAtMost(size.width * 0.2f)
                        if (fadePx > 1f) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color.Black),
                                    startX = 0f,
                                    endX = fadePx
                                ),
                                blendMode = BlendMode.DstIn
                            )
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Black, Color.Transparent),
                                    startX = size.width - fadePx,
                                    endX = size.width
                                ),
                                blendMode = BlendMode.DstIn
                            )
                        }
                    }
                    .basicMarquee(
                        iterations = Int.MAX_VALUE,
                        initialDelayMillis = 1200,
                        velocity = 42.dp
                    )
            } else {
                Modifier.fillMaxWidth()
            }

            Text(
                text = title,
                color = colors.onSurface,
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = FontWeight.ExtraBold,
                maxLines = if (useMarquee) 1 else 2,
                overflow = if (useMarquee) TextOverflow.Clip else TextOverflow.Ellipsis,
                onTextLayout = { result ->
                    if (result.hasVisualOverflow) {
                        if (!useCompactSize) {
                            useCompactSize = true
                        } else if (!useMarquee) {
                            useMarquee = true
                        }
                    }
                },
                modifier = titleModifier
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = artist,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                color = colors.secondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        M3ExpressiveFavoriteButton(
            isLiked = isLiked,
            colors = colors,
            reduceMotion = reduceMotion,
            onClick = onToggleLike
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveFavoriteButton(
    isLiked: Boolean,
    colors: M3ExpressiveColorScheme,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val motion = remember { MotionScheme.expressive() }
    val morph = remember {
        Morph(M3ExpressiveShapes.Circle, M3ExpressiveShapes.Cookie4Sided)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val morphProgress by animateFloatAsState(
        targetValue = if (isLiked) 1f else 0f,
        animationSpec = if (reduceMotion) tween(0) else motion.defaultSpatialSpec(),
        label = "fav_morph"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else if (isLiked) 1.04f else 1f,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "fav_scale"
    )

    val shape = remember(morphProgress) { MorphShape(morph = morph, progress = morphProgress) }
    val containerColor = if (isLiked) colors.primary else colors.surfaceContainerHigh
    val contentColor = if (isLiked) colors.onPrimary else colors.onSurfaceVariant

    Surface(
        modifier = modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = if (isLiked) "Remove from favorites" else "Add to favorites"
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = shape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = isLiked,
                transitionSpec = {
                    (scaleIn(initialScale = 0.7f) + fadeIn()) togetherWith
                        (scaleOut(targetScale = 0.7f) + fadeOut())
                },
                label = "fav_icon"
            ) { liked ->
                Icon(
                    imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (liked) "Favorited" else "Favorite",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveWavySeekBar(
    positionMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    colors: M3ExpressiveColorScheme,
    reduceMotion: Boolean,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val motion = remember { MotionScheme.expressive() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateAsState()
    val isResumed = lifecycleState.isAtLeast(Lifecycle.State.RESUMED)

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val playbackFraction = if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    val displayFraction = if (isDragging) dragFraction else playbackFraction
    val displayPositionMs = if (isDragging && durationMs > 0L) {
        (dragFraction * durationMs).toLong()
    } else {
        positionMs
    }

    val waveAmplitudeDp by animateDpAsState(
        targetValue = if (isPlaying && !reduceMotion) 5.dp else 0.dp,
        animationSpec = if (reduceMotion) tween(0) else motion.defaultSpatialSpec(),
        label = "wave_amp"
    )
    val thumbWidthDp by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 6.dp,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "thumb_w"
    )
    val thumbHeightDp by animateDpAsState(
        targetValue = if (isDragging) 42.dp else 36.dp,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "thumb_h"
    )

    val phaseAnim = remember { Animatable(0f) }
    LaunchedEffect(isPlaying, isResumed, reduceMotion) {
        if (!isPlaying || !isResumed || reduceMotion) {
            phaseAnim.stop()
            return@LaunchedEffect
        }
        val twoPi = (2.0 * PI).toFloat()
        while (true) {
            val start = phaseAnim.value % twoPi
            phaseAnim.snapTo(start)
            phaseAnim.animateTo(
                targetValue = start + twoPi,
                animationSpec = tween(durationMillis = 1400, easing = LinearEasing)
            )
        }
    }

    val playedPath = remember { Path() }
    val unplayedPath = remember { Path() }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .semantics {
                    contentDescription = "Seek bar"
                }
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        if (durationMs <= 0L || size.width <= 0) return@detectTapGestures
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSeek((frac * durationMs).toLong())
                    }
                }
                .pointerInput(durationMs) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            if (durationMs <= 0L || size.width <= 0) return@detectHorizontalDragGestures
                            isDragging = true
                            dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        },
                        onHorizontalDrag = { change, _ ->
                            if (durationMs <= 0L || size.width <= 0) return@detectHorizontalDragGestures
                            change.consume()
                            dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            if (isDragging && durationMs > 0L) {
                                onSeek((dragFraction * durationMs).toLong())
                            }
                            isDragging = false
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackStrokePx = 12.dp.toPx()
                val horizontalInset = trackStrokePx * 0.5f
                val usableWidth = (size.width - horizontalInset * 2f).coerceAtLeast(1f)
                val centerY = size.height * 0.5f
                val thumbX = horizontalInset + usableWidth * displayFraction

                val ampPx = waveAmplitudeDp.toPx()
                val wavelengthPx = 28.dp.toPx().coerceAtLeast(1f)
                val phase = phaseAnim.value
                val stepPx = 3.dp.toPx().coerceAtLeast(2f)

                fun buildWaveSegment(path: Path, startX: Float, endX: Float) {
                    path.reset()
                    if (endX <= startX + 0.5f) return
                    var x = startX
                    var first = true
                    while (x < endX) {
                        val angle = ((x - horizontalInset) / wavelengthPx) * (2.0 * PI).toFloat() - phase
                        val y = centerY + sin(angle) * ampPx
                        if (first) {
                            path.moveTo(x, y)
                            first = false
                        } else {
                            path.lineTo(x, y)
                        }
                        x += stepPx
                    }
                    val endAngle = ((endX - horizontalInset) / wavelengthPx) * (2.0 * PI).toFloat() - phase
                    path.lineTo(endX, centerY + sin(endAngle) * ampPx)
                }

                val trackEnd = horizontalInset + usableWidth
                if (thumbX < trackEnd - 1f) {
                    buildWaveSegment(unplayedPath, thumbX, trackEnd)
                    drawPath(
                        path = unplayedPath,
                        color = colors.primary.copy(alpha = 0.30f),
                        style = Stroke(
                            width = trackStrokePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                if (thumbX > horizontalInset + 1f) {
                    buildWaveSegment(playedPath, horizontalInset, thumbX)
                    drawPath(
                        path = playedPath,
                        color = colors.primary,
                        style = Stroke(
                            width = trackStrokePx,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }

                val tWidth = thumbWidthDp.toPx()
                val tHeight = thumbHeightDp.toPx()
                val haloPad = 2.5.dp.toPx()
                drawRoundRect(
                    color = colors.surface,
                    topLeft = Offset(thumbX - tWidth * 0.5f - haloPad, centerY - tHeight * 0.5f - haloPad),
                    size = Size(tWidth + haloPad * 2f, tHeight + haloPad * 2f),
                    cornerRadius = CornerRadius((tWidth + haloPad * 2f) * 0.5f)
                )
                drawRoundRect(
                    color = colors.primary,
                    topLeft = Offset(thumbX - tWidth * 0.5f, centerY - tHeight * 0.5f),
                    size = Size(tWidth, tHeight),
                    cornerRadius = CornerRadius(tWidth * 0.5f)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ShareHelper.formatDuration(displayPositionMs),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.onSurfaceVariant
            )
            Text(
                text = ShareHelper.formatDuration(durationMs),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = colors.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveMainControls(
    isPlaying: Boolean,
    colors: M3ExpressiveColorScheme,
    reduceMotion: Boolean,
    onPrev: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = remember { MotionScheme.expressive() }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SquishTransportButton(
            icon = Icons.Rounded.SkipPrevious,
            contentDescription = "Previous track",
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            height = 72.dp,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onPrev,
            modifier = Modifier.weight(1f)
        )

        PlayPauseMorphButton(
            isPlaying = isPlaying,
            colors = colors,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onTogglePlayPause,
            modifier = Modifier.weight(2f)
        )

        SquishTransportButton(
            icon = Icons.Rounded.SkipNext,
            contentDescription = "Next track",
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            height = 72.dp,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onNext,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SquishTransportButton(
    icon: ImageVector,
    contentDescription: String,
    containerColor: Color,
    contentColor: Color,
    height: Dp,
    motion: MotionScheme,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "transport_scale"
    )
    val cornerDp by animateDpAsState(
        targetValue = if (isPressed) 18.dp else 28.dp,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "transport_corner"
    )
    val shape = RoundedCornerShape(cornerDp)

    Surface(
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = contentDescription
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = shape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PlayPauseMorphButton(
    isPlaying: Boolean,
    colors: M3ExpressiveColorScheme,
    motion: MotionScheme,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "play_scale"
    )
    val cornerDp by animateDpAsState(
        targetValue = if (isPressed) 20.dp else if (isPlaying) 24.dp else 40.dp,
        animationSpec = if (reduceMotion) tween(0) else motion.defaultSpatialSpec(),
        label = "play_corner"
    )
    val shape = RoundedCornerShape(cornerDp)

    Surface(
        modifier = modifier
            .height(80.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = if (isPlaying) "Pause" else "Play"
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = shape,
        color = colors.primary,
        contentColor = colors.onPrimary
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    (scaleIn(initialScale = 0.72f) + fadeIn()) togetherWith
                        (scaleOut(targetScale = 0.72f) + fadeOut())
                },
                label = "play_pause_icon"
            ) { playing ->
                Icon(
                    imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    modifier = Modifier.size(38.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun M3ExpressiveSecondaryRail(
    shuffleEnabled: Boolean,
    repeatMode: Int,
    lyricsEnabled: Boolean,
    colors: M3ExpressiveColorScheme,
    reduceMotion: Boolean,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val motion = remember { MotionScheme.expressive() }
    val repeatIcon = if (repeatMode == 1) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat
    val repeatActive = repeatMode != 0

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SecondaryRailToggle(
            icon = Icons.Rounded.Shuffle,
            contentDescription = if (shuffleEnabled) "Shuffle on" else "Shuffle off",
            selected = shuffleEnabled,
            activeContainer = colors.secondaryContainer,
            activeContent = colors.onSecondaryContainer,
            inactiveContainer = colors.surfaceContainer,
            inactiveContent = colors.onSurfaceVariant,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onToggleShuffle,
            modifier = Modifier.weight(1f)
        )

        SecondaryRailToggle(
            icon = repeatIcon,
            contentDescription = when (repeatMode) {
                1 -> "Repeat one"
                2 -> "Repeat all"
                else -> "Repeat off"
            },
            selected = repeatActive,
            activeContainer = colors.secondaryContainer,
            activeContent = colors.onSecondaryContainer,
            inactiveContainer = colors.surfaceContainer,
            inactiveContent = colors.onSurfaceVariant,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onCycleRepeat,
            modifier = Modifier.weight(1f)
        )

        SecondaryRailToggle(
            icon = Icons.Rounded.Lyrics,
            contentDescription = if (lyricsEnabled) "Hide lyrics" else "Show lyrics",
            selected = lyricsEnabled,
            activeContainer = colors.tertiaryContainer,
            activeContent = colors.onTertiaryContainer,
            inactiveContainer = colors.surfaceContainer,
            inactiveContent = colors.onSurfaceVariant,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onToggleLyrics,
            modifier = Modifier.weight(1f)
        )

        SecondaryRailToggle(
            icon = Icons.Rounded.QueueMusic,
            contentDescription = "Queue",
            selected = false,
            activeContainer = colors.secondaryContainer,
            activeContent = colors.onSecondaryContainer,
            inactiveContainer = colors.surfaceContainer,
            inactiveContent = colors.onSurfaceVariant,
            motion = motion,
            reduceMotion = reduceMotion,
            onClick = onOpenQueue,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SecondaryRailToggle(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    activeContainer: Color,
    activeContent: Color,
    inactiveContainer: Color,
    inactiveContent: Color,
    motion: MotionScheme,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = if (reduceMotion) tween(0) else motion.fastSpatialSpec(),
        label = "rail_scale"
    )
    val cornerDp by animateDpAsState(
        targetValue = if (selected) 16.dp else 28.dp,
        animationSpec = if (reduceMotion) tween(0) else motion.defaultSpatialSpec(),
        label = "rail_corner"
    )
    val shape = RoundedCornerShape(cornerDp)

    Surface(
        modifier = modifier
            .height(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClickLabel = contentDescription
            ) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        shape = shape,
        color = if (selected) activeContainer else inactiveContainer,
        contentColor = if (selected) activeContent else inactiveContent
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
