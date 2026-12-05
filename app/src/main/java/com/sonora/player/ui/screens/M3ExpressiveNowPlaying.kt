package com.sonora.player.ui.screens

import android.graphics.Matrix
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.graphics.shapes.CornerRounding
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.star
import androidx.graphics.shapes.toPath
import androidx.media3.common.Player
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.UserPreferences
import com.sonora.player.domain.lyrics.LrcLine
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.util.ArtworkPaletteColors
import com.sonora.player.ui.util.ShareHelper
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private enum class ExpressiveArtShape {
    COOKIE_10,
    SOFT_BURST_12,
    CLOVER_4,
    SUNNY_8,
    PENTAGON,
    FLOWER_6;

    fun toPolygon(): RoundedPolygon = when (this) {
        COOKIE_10 -> RoundedPolygon.star(
            numVerticesPerRadius = 10,
            radius = 1f,
            innerRadius = 0.80f,
            rounding = CornerRounding(0.26f, smoothing = 0.8f),
            innerRounding = CornerRounding(0.26f, smoothing = 0.8f)
        )
        SOFT_BURST_12 -> RoundedPolygon.star(
            numVerticesPerRadius = 12,
            radius = 1f,
            innerRadius = 0.76f,
            rounding = CornerRounding(0.20f, smoothing = 0.9f),
            innerRounding = CornerRounding(0.22f, smoothing = 0.9f)
        )
        CLOVER_4 -> RoundedPolygon.star(
            numVerticesPerRadius = 4,
            radius = 1f,
            innerRadius = 0.68f,
            rounding = CornerRounding(0.36f, smoothing = 1f),
            innerRounding = CornerRounding(0.24f, smoothing = 1f)
        )
        SUNNY_8 -> RoundedPolygon.star(
            numVerticesPerRadius = 8,
            radius = 1f,
            innerRadius = 0.74f,
            rounding = CornerRounding(0.24f, smoothing = 0.9f),
            innerRounding = CornerRounding(0.24f, smoothing = 0.9f)
        )
        PENTAGON -> RoundedPolygon(
            numVertices = 5,
            radius = 1f,
            rounding = CornerRounding(0.28f, smoothing = 0.9f)
        )
        FLOWER_6 -> RoundedPolygon.star(
            numVerticesPerRadius = 6,
            radius = 1f,
            innerRadius = 0.72f,
            rounding = CornerRounding(0.32f, smoothing = 1f),
            innerRounding = CornerRounding(0.28f, smoothing = 1f)
        )
    }.normalized()
}

private val SquirclePolygon: RoundedPolygon by lazy {
    RoundedPolygon(
        numVertices = 4,
        radius = 1f,
        rounding = CornerRounding(0.42f, smoothing = 1f)
    ).normalized()
}

private class ExpressiveMorphShape(
    private val morph: Morph,
    private val progress: Float
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val androidPath = morph.toPath(progress = progress.coerceIn(0f, 1f))
        val matrix = Matrix().apply {
            setScale(size.width, size.height)
        }
        androidPath.transform(matrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun M3ExpressiveNowPlayingLayout(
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
    onOpenMore: () -> Unit,
    onLyricsClick: () -> Unit,
    onTapToFullscreenLyrics: () -> Unit,
    onChangeLyricsSource: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Respect Android Accessibility "Remove animations" setting
    val reduceMotion = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }

    // Smooth color crossfade on song change (light + dark safe)
    val cPrimary by animateColorAsState(
        targetValue = palette.primary,
        animationSpec = tween(if (reduceMotion) 0 else 650),
        label = "m3Primary"
    )
    val cSecondary by animateColorAsState(
        targetValue = palette.secondary,
        animationSpec = tween(if (reduceMotion) 0 else 650),
        label = "m3Secondary"
    )
    val cTertiary = MaterialTheme.colorScheme.tertiary
    val surfaceBg = MaterialTheme.colorScheme.background
    val onBg = MaterialTheme.colorScheme.onBackground

    // Continuous 60fps drift + rotation read ONLY in drawBehind / graphicsLayer (zero full-screen recomposition)
    val infinite = rememberInfiniteTransition(label = "m3ExpLoop")
    val blobPhase = if (!reduceMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
            label = "m3Blob"
        )
    } else remember { mutableStateOf(0.5f) }

    val artSpin = if (!reduceMotion && state.isPlaying) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(34000, easing = LinearEasing), RepeatMode.Restart),
            label = "m3Spin"
        )
    } else remember { mutableStateOf(0f) }

    val wavePhase = if (!reduceMotion && state.isPlaying) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1450, easing = LinearEasing), RepeatMode.Restart),
            label = "m3Wave"
        )
    } else remember { mutableStateOf(0f) }

    // Per-song expressive polygon picked by hashing song ID + morph on track change + morph to squircle on pause
    val targetShapeKind = remember(song.id) {
        val entries = ExpressiveArtShape.entries
        entries[abs(song.id.hashCode()) % entries.size]
    }
    var prevPolygon by remember { mutableStateOf(targetShapeKind.toPolygon()) }
    var activePolygon by remember { mutableStateOf(targetShapeKind.toPolygon()) }
    val trackMorphProgress = remember { Animatable(1f) }
    val swipeSquish = remember { Animatable(1f) }
    val swipeOffsetX = remember { Animatable(0f) }

    LaunchedEffect(song.id) {
        val nextPoly = targetShapeKind.toPolygon()
        if (nextPoly != activePolygon) {
            prevPolygon = activePolygon
            activePolygon = nextPoly
            if (!reduceMotion) {
                trackMorphProgress.snapTo(0f)
                launch {
                    trackMorphProgress.animateTo(
                        1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                    )
                }
                launch {
                    swipeSquish.snapTo(0.84f)
                    swipeSquish.animateTo(
                        1f,
                        spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                    )
                }
            }
        }
    }

    // Blend between track polygon (playing) and soft squircle (paused)
    val playToPauseMorph by animateFloatAsState(
        targetValue = if (state.isPlaying) 0f else 1f,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = 280f),
        label = "m3PauseMorph"
    )
    val tapSquish = remember { Animatable(1f) }

    val displayMorph = remember(prevPolygon, activePolygon, playToPauseMorph) {
        val basePoly = if (trackMorphProgress.value < 0.99f) prevPolygon else activePolygon
        Morph(basePoly, SquirclePolygon)
    }
    val trackSwapMorph = remember(prevPolygon, activePolygon) { Morph(prevPolygon, activePolygon) }

    // Title weight animates heavier when playing (850) and lighter when paused (500)
    val titleWeight by animateIntAsState(
        targetValue = if (state.isPlaying) 850 else 500,
        animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.78f, stiffness = 300f),
        label = "m3TitleWeight"
    )

    // Root container with layered drawBehind organic tonal shapes
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceBg)
            .drawBehind {
                val p = blobPhase.value
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            cPrimary.copy(alpha = 0.16f),
                            cSecondary.copy(alpha = 0.10f),
                            cTertiary.copy(alpha = 0.08f)
                        )
                    )
                )
                drawCircle(
                    color = cPrimary.copy(alpha = 0.22f),
                    radius = size.width * 0.62f,
                    center = Offset(size.width * (0.88f - p * 0.12f), size.height * (0.14f + p * 0.08f))
                )
                drawCircle(
                    color = cSecondary.copy(alpha = 0.18f),
                    radius = size.width * 0.54f,
                    center = Offset(size.width * (0.12f + p * 0.14f), size.height * (0.76f - p * 0.08f))
                )
            }
    ) {
        // Oversized bleeding expressive artwork in top-right (non-centered, bold, cropped)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 58.dp, y = (-18).dp)
                .size(340.dp)
                .graphicsLayer {
                    val s = tapSquish.value * swipeSquish.value
                    scaleX = s
                    scaleY = s
                    translationX = swipeOffsetX.value
                    rotationZ = artSpin.value
                }
                .clip(
                    if (trackMorphProgress.value < 0.99f && state.isPlaying) {
                        ExpressiveMorphShape(trackSwapMorph, trackMorphProgress.value)
                    } else {
                        ExpressiveMorphShape(displayMorph, playToPauseMorph)
                    }
                )
                .background(MaterialTheme.colorScheme.primaryContainer)
                .pointerInput(song.id) {
                    detectTapGestures(
                        onTap = {
                            if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            scope.launch {
                                if (!reduceMotion) {
                                    tapSquish.snapTo(0.88f)
                                    tapSquish.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
                                }
                            }
                            onTogglePlayPause()
                        }
                    )
                }
                .pointerInput(song.id) {
                    var dragSum = 0f
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragSum += dragAmount
                            scope.launch { swipeOffsetX.snapTo((dragSum * 0.35f).coerceIn(-90f, 90f)) }
                        },
                        onDragEnd = {
                            if (abs(dragSum) > 120f) {
                                if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (dragSum < 0) onNext() else onPrev()
                            }
                            dragSum = 0f
                            scope.launch {
                                swipeOffsetX.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 360f))
                            }
                        },
                        onDragCancel = {
                            dragSum = 0f
                            scope.launch { swipeOffsetX.animateTo(0f, spring()) }
                        }
                    )
                }
        ) {
            if (!song.albumArtUri.isNullOrBlank()) {
                ArtworkImage(
                    artUri = song.albumArtUri,
                    contentDescription = song.title,
                    cornerRadius = 0.dp,
                    decodeSizePx = 720,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.size(110.dp)
                )
            }
            if (lyricsEnabled) {
                InPlaceLyricsBox(parsedLyrics, activeLyricIndex, onTapToFullscreenLyrics, onChangeLyricsSource)
            }
        }

        // Foreground UI Column: Top Bar + Overlapping Title + Wavy Slider + Expressive Transport
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar (Dismiss pill on left, Queue pill on right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDismiss()
                    },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Back", tint = onBg)
                    }
                }
                Surface(
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenQueue()
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.QueueMusic, contentDescription = "Queue", tint = onBg)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // Oversized Overlapping Title + Contrasting Tonal Artist Pill
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, surfaceBg.copy(alpha = 0.78f), surfaceBg.copy(alpha = 0.92f))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(top = 18.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = song.title,
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight(titleWeight),
                    color = onBg,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .basicMarquee()
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = song.artistName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Draggable Wavy Seek Bar (flattens smoothly when paused, drawn in Canvas with zero recomposition)
            val duration = state.durationMs.coerceAtLeast(1L)
            val progress = (state.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
            val waveAmp by animateFloatAsState(
                targetValue = if (state.isPlaying && !reduceMotion) 1f else 0f,
                animationSpec = tween(if (reduceMotion) 0 else 420),
                label = "m3WaveAmp"
            )
            ExpressiveWavySlider(
                progress = progress,
                waveAmplitude = waveAmp,
                wavePhaseProvider = { wavePhase.value },
                activeColor = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                onSeekFraction = { frac -> onSeek((frac * duration).toLong()) }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    ShareHelper.formatDuration(state.positionMs),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = onBg.copy(alpha = 0.8f)
                )
                Text(
                    ShareHelper.formatDuration(state.durationMs),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = onBg.copy(alpha = 0.8f)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Morphing Play/Pause + Connected Prev/Next Button Group
            val playInteraction = remember { MutableInteractionSource() }
            val playPressed by playInteraction.collectIsPressedAsState()
            val playSquish by animateFloatAsState(
                targetValue = if (playPressed && !reduceMotion) 0.90f else 1f,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                label = "playSquish"
            )
            val playCorner by animateDpAsState(
                targetValue = if (state.isPlaying) 22.dp else 40.dp,
                animationSpec = if (reduceMotion) tween(0) else spring(dampingRatio = 0.65f, stiffness = 340f),
                label = "playCorner"
            )

            val prevInteraction = remember { MutableInteractionSource() }
            val prevPressed by prevInteraction.collectIsPressedAsState()
            val prevSquish by animateFloatAsState(
                targetValue = if (prevPressed && !reduceMotion) 0.90f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "prevSquish"
            )

            val nextInteraction = remember { MutableInteractionSource() }
            val nextPressed by nextInteraction.collectIsPressedAsState()
            val nextSquish by animateFloatAsState(
                targetValue = if (nextPressed && !reduceMotion) 0.90f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "nextSquish"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Morphing Play/Pause Button
                Surface(
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePlayPause()
                    },
                    interactionSource = playInteraction,
                    shape = RoundedCornerShape(playCorner),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1.35f)
                        .height(76.dp)
                        .graphicsLayer {
                            scaleX = playSquish
                            scaleY = playSquish
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        AnimatedContent(targetState = state.isPlaying, label = "playPauseIcon") { playing ->
                            Icon(
                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (playing) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                // Connected Button Group for Previous & Next
                Row(
                    modifier = Modifier
                        .weight(1.55f)
                        .height(76.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = {
                            if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onPrev()
                        },
                        interactionSource = prevInteraction,
                        shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp, topEnd = 8.dp, bottomEnd = 8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = prevSquish
                                scaleY = prevSquish
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(32.dp))
                        }
                    }
                    Surface(
                        onClick = {
                            if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNext()
                        },
                        interactionSource = nextInteraction,
                        shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp, topEnd = 28.dp, bottomEnd = 28.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = nextSquish
                                scaleY = nextSquish
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Compact Secondary Action Rail (48dp touch targets, shape + tonal color morph on active state)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveTogglePill(
                    active = state.shuffleEnabled,
                    activeColor = MaterialTheme.colorScheme.tertiaryContainer,
                    activeContent = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleShuffle()
                    }
                ) { tint ->
                    Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = tint, modifier = Modifier.size(20.dp))
                }
                ExpressiveTogglePill(
                    active = state.repeatMode != Player.REPEAT_MODE_OFF,
                    activeColor = MaterialTheme.colorScheme.tertiaryContainer,
                    activeContent = MaterialTheme.colorScheme.onTertiaryContainer,
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCycleRepeat()
                    }
                ) { tint ->
                    Icon(
                        if (state.repeatMode == Player.REPEAT_MODE_ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Repeat",
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                ExpressiveTogglePill(
                    active = isLiked,
                    activeColor = MaterialTheme.colorScheme.primaryContainer,
                    activeContent = MaterialTheme.colorScheme.onPrimaryContainer,
                    onClick = onToggleLike
                ) { tint ->
                    Icon(
                        if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                ExpressiveTogglePill(
                    active = lyricsEnabled,
                    activeColor = MaterialTheme.colorScheme.secondaryContainer,
                    activeContent = MaterialTheme.colorScheme.onSecondaryContainer,
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onLyricsClick()
                    }
                ) { tint ->
                    Icon(Icons.Rounded.Lyrics, contentDescription = "Lyrics", tint = tint, modifier = Modifier.size(20.dp))
                }
                ExpressiveTogglePill(
                    active = false,
                    activeColor = MaterialTheme.colorScheme.surfaceVariant,
                    activeContent = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = {
                        if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenMore()
                    }
                ) { tint ->
                    Icon(Icons.Rounded.MoreHoriz, contentDescription = "More options", tint = tint, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ExpressiveTogglePill(
    active: Boolean,
    activeColor: Color,
    activeContent: Color,
    onClick: () -> Unit,
    content: @Composable (Color) -> Unit
) {
    val corner by animateDpAsState(
        targetValue = if (active) 24.dp else 14.dp,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "toggleCorner"
    )
    val bg by animateColorAsState(
        targetValue = if (active) activeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        animationSpec = tween(240),
        label = "toggleBg"
    )
    val fg = if (active) activeContent else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(corner),
        color = bg,
        modifier = Modifier.size(50.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            content(fg)
        }
    }
}

@Composable
private fun ExpressiveWavySlider(
    progress: Float,
    waveAmplitude: Float,
    wavePhaseProvider: () -> Float,
    activeColor: Color,
    trackColor: Color,
    onSeekFraction: (Float) -> Unit
) {
    var dragFraction by remember { mutableFloatStateOf(-1f) }
    val displayFraction = if (dragFraction >= 0f) dragFraction else progress.coerceIn(0f, 1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onSeekFraction(frac)
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    },
                    onDragEnd = {
                        if (dragFraction >= 0f) onSeekFraction(dragFraction)
                        dragFraction = -1f
                    },
                    onDragCancel = { dragFraction = -1f }
                )
            }
    ) {
        val midY = size.height / 2f
        val activeX = size.width * displayFraction
        val phase = wavePhaseProvider()

        // Remaining straight track
        drawLine(
            color = trackColor,
            start = Offset(activeX, midY),
            end = Offset(size.width, midY),
            strokeWidth = 6f,
            cap = StrokeCap.Round
        )

        // Active wavy path (flattens to straight line when waveAmplitude == 0f)
        if (activeX > 2f) {
            val path = Path()
            val amp = 7f * waveAmplitude
            val steps = (activeX / 5f).toInt().coerceIn(8, 120)
            for (i in 0..steps) {
                val x = (i.toFloat() / steps) * activeX
                val y = midY + amp * sin(x * 0.055f - phase)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = activeColor, style = Stroke(width = 8f, cap = StrokeCap.Round))
        }

        // Expressive thumb dot
        drawCircle(
            color = activeColor,
            radius = if (dragFraction >= 0f) 13f else 10f,
            center = Offset(activeX, midY)
        )
    }
}
