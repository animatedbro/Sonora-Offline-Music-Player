package com.sonora.player.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.PointMode
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.data.preferences.AppSkin
import com.sonora.player.data.preferences.BackgroundAtmosphere
import com.sonora.player.ui.theme.LocalAppSkin
import com.sonora.player.data.preferences.GridCardFrameStyle
import com.sonora.player.data.preferences.VisualizerStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun BackgroundAtmosphereOverlay(
    atmosphere: BackgroundAtmosphere,
    modifier: Modifier = Modifier
) {
    val appSkin = LocalAppSkin.current
    if (appSkin == AppSkin.DEFAULT && (atmosphere == BackgroundAtmosphere.DEFAULT || atmosphere == BackgroundAtmosphere.PURE_INK)) return

    val lifecycleOwner = LocalLifecycleOwner.current
    var isResumed by remember { mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) }
    DisposableEffect(lifecycleOwner) {
        val obs = LifecycleEventObserver { _, _ ->
            isResumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose { lifecycleOwner.lifecycle.removeObserver(obs) }
    }
    if (!isResumed) return

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val onBg = MaterialTheme.colorScheme.onBackground

    val anim = rememberInfiniteTransition(label = "bgAtmosphere")
    val drift by anim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Reverse),
        label = "bgDrift"
    )
    val grainSeeds = remember {
        val r = Random(42)
        List(160) { r.nextFloat() to r.nextFloat() }
    }

    val tertiary = MaterialTheme.colorScheme.tertiary
    Canvas(modifier = modifier.fillMaxSize()) {
        when (appSkin) {
            AppSkin.LIQUID_GLASS_POP -> {
                drawCircle(primary.copy(alpha = 0.16f), size.width * 0.45f, Offset(size.width * (0.18f + drift * 0.25f), size.height * 0.18f))
                drawCircle(secondary.copy(alpha = 0.14f), size.width * 0.40f, Offset(size.width * (0.85f - drift * 0.22f), size.height * 0.55f))
                drawCircle(tertiary.copy(alpha = 0.12f), size.width * 0.32f, Offset(size.width * (0.35f + drift * 0.18f), size.height * 0.85f))
                return@Canvas
            }
            AppSkin.PHANTOM_KINETIC -> {
                val path = Path().apply {
                    moveTo(0f, size.height * (0.15f + drift * 0.05f))
                    lineTo(size.width, size.height * (0.04f + drift * 0.03f))
                    lineTo(size.width, size.height * (0.12f + drift * 0.03f))
                    lineTo(0f, size.height * (0.24f + drift * 0.05f))
                    close()
                }
                drawPath(path, primary.copy(alpha = 0.10f))
                val step = 28f
                var y = 0f
                while (y < size.height * 0.32f) {
                    val alpha = (1f - y / (size.height * 0.32f)) * 0.20f
                    var x = 0f
                    while (x < size.width) {
                        drawCircle(secondary.copy(alpha = alpha), radius = 2.4f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
                return@Canvas
            }
            AppSkin.TACTILE_HIFI -> {
                val step = 64f
                var y = 0f
                while (y < size.height) {
                    drawLine(onBg.copy(alpha = 0.05f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }
                var x = 0f
                while (x < size.width) {
                    drawLine(onBg.copy(alpha = 0.05f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                // Subtle top hardware LED strip
                repeat(12) { idx ->
                    val active = idx < (4 + (drift * 7).toInt())
                    drawRect(
                        color = if (active) primary.copy(alpha = 0.35f) else onBg.copy(alpha = 0.06f),
                        topLeft = Offset(24f + idx * 18f, 18f),
                        size = Size(12f, 5f)
                    )
                }
                return@Canvas
            }
            AppSkin.Y2K_CHROME_AERO -> {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(primary.copy(alpha = 0.14f), Color.Transparent, secondary.copy(alpha = 0.09f))
                    )
                )
                val bubbles = listOf(
                    Triple(0.2f + drift * 0.08f, 0.22f - drift * 0.05f, 44f),
                    Triple(0.78f - drift * 0.06f, 0.38f + drift * 0.06f, 62f),
                    Triple(0.32f + drift * 0.05f, 0.72f - drift * 0.07f, 36f),
                    Triple(0.82f - drift * 0.04f, 0.84f - drift * 0.04f, 52f)
                )
                bubbles.forEach { (bx, by, r) ->
                    val c = Offset(size.width * bx, size.height * by)
                    drawCircle(primary.copy(alpha = 0.14f), r, c)
                    drawCircle(Color.White.copy(alpha = 0.22f), r * 0.35f, Offset(c.x - r * 0.28f, c.y - r * 0.28f))
                }
                return@Canvas
            }
            AppSkin.SWISS_MONOGRAPH -> {
                val colW = size.width / 4f
                for (i in 1..3) {
                    drawLine(onBg.copy(alpha = 0.06f), Offset(colW * i, 0f), Offset(colW * i, size.height), strokeWidth = 1f)
                }
                val rowH = 120f
                var y = rowH
                while (y < size.height) {
                    drawLine(onBg.copy(alpha = 0.05f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += rowH
                }
                return@Canvas
            }
            AppSkin.DEFAULT -> Unit
        }
        when (atmosphere) {
            BackgroundAtmosphere.ANALOG_FILM_GRAIN -> {
                val dotColor = onBg.copy(alpha = 0.055f)
                val shift = drift * 0.025f
                grainSeeds.forEach { (fx, fy) ->
                    drawCircle(
                        color = dotColor,
                        radius = 1.4f,
                        center = Offset(((fx + shift) % 1f) * size.width, fy * size.height)
                    )
                }
            }
            BackgroundAtmosphere.FLOATING_BOKEH -> {
                drawCircle(primary.copy(alpha = 0.14f), size.width * 0.36f, Offset(size.width * (0.2f + drift * 0.2f), size.height * 0.2f))
                drawCircle(secondary.copy(alpha = 0.12f), size.width * 0.32f, Offset(size.width * (0.85f - drift * 0.2f), size.height * 0.65f))
                drawCircle(primary.copy(alpha = 0.09f), size.width * 0.24f, Offset(size.width * 0.4f, size.height * (0.85f - drift * 0.12f)))
            }
            BackgroundAtmosphere.RETRO_HALFTONE -> {
                val step = 28f
                var y = 0f
                while (y < size.height * 0.34f) {
                    val alpha = (1f - y / (size.height * 0.34f)) * 0.18f
                    val pulseR = 2.6f + 1.4f * sin(drift * 6.283f + y * 0.03f)
                    var x = 0f
                    while (x < size.width) {
                        drawCircle(primary.copy(alpha = alpha), radius = pulseR, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
            BackgroundAtmosphere.BLUEPRINT_SYNTH_GRID -> {
                val step = 72f
                val scrollY = drift * step
                var y = scrollY % step
                while (y < size.height) {
                    drawLine(primary.copy(alpha = 0.075f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
                    y += step
                }
                var x = 0f
                while (x < size.width) {
                    drawLine(secondary.copy(alpha = 0.07f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.2f)
                    x += step
                }
            }
            else -> Unit
        }
    }
}

@Composable
fun SonoraStyledVisualizer(
    isPlaying: Boolean,
    style: VisualizerStyle,
    barColor: Color,
    barCount: Int = 5,
    modifier: Modifier = Modifier
) {
    val secondary = MaterialTheme.colorScheme.secondary
    val count = barCount.coerceAtLeast(5)
    val phases: List<androidx.compose.runtime.State<Float>>
    val waveShift: Float
    if (isPlaying) {
        val transition = rememberInfiniteTransition(label = "styledViz")
        phases = List(count) { idx ->
            transition.animateFloat(
                initialValue = 0.2f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 360 + idx * 95, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "vbar_$idx"
            )
        }
        waveShift = transition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
            label = "vWave"
        ).value
    } else {
        phases = List(count) { remember { mutableStateOf(0.24f) } }
        waveShift = 0f
    }

    Canvas(modifier = modifier) {
        when (style) {
            VisualizerStyle.CLASSIC_LED_MATRIX -> {
                val barW = size.width / (barCount * 1.8f)
                val segH = (size.height / 5f).coerceAtLeast(3f)
                for (i in 0 until barCount) {
                    val hFrac = if (isPlaying) phases[i].value else 0.25f
                    val activeSegs = (hFrac * 4).toInt().coerceIn(1, 4)
                    val x = i * barW * 1.8f
                    for (s in 0 until activeSegs) {
                        val y = size.height - (s + 1) * segH
                        val col = when (s) {
                            3 -> Color(0xFFFF6B7A)
                            2 -> Color(0xFFFFD600)
                            else -> Color(0xFF5CE6C8)
                        }
                        drawRect(col, Offset(x, y + 1f), Size(barW, segH - 2f))
                    }
                }
            }
            VisualizerStyle.SMOOTH_RIBBON_WAVE -> {
                val path = Path()
                val cy = size.height / 2f
                val amp = if (isPlaying) size.height * 0.36f else size.height * 0.08f
                path.moveTo(0f, cy)
                var x = 0f
                while (x <= size.width) {
                    val y = cy + amp * sin(x * 0.12f + waveShift)
                    path.lineTo(x, y)
                    x += 4f
                }
                drawPath(path, Brush.horizontalGradient(listOf(barColor, secondary)), style = Stroke(width = 4f))
            }
            VisualizerStyle.CIRCULAR_RADIAL_BURST -> {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val baseR = size.minDimension * 0.22f
                val count = 10
                for (i in 0 until count) {
                    val angle = (i * 36.0) * PI / 180.0
                    val len = baseR + (if (isPlaying) phases[i % phases.size].value else 0.2f) * (size.minDimension * 0.26f)
                    drawLine(
                        color = if (i % 2 == 0) barColor else secondary,
                        start = Offset(cx + (baseR * cos(angle)).toFloat(), cy + (baseR * sin(angle)).toFloat()),
                        end = Offset(cx + (len * cos(angle)).toFloat(), cy + (len * sin(angle)).toFloat()),
                        strokeWidth = 3f
                    )
                }
            }
            VisualizerStyle.SHARP_BRUTALIST_NEEDLES -> {
                val gap = size.width / barCount.toFloat()
                for (i in 0 until barCount) {
                    val hFrac = if (isPlaying) phases[i].value else 0.2f
                    val barH = size.height * hFrac
                    val x = i * gap + gap / 2f
                    drawLine(barColor, Offset(x, size.height), Offset(x, size.height - barH), strokeWidth = 2f)
                    drawCircle(secondary, radius = 2.5f, center = Offset(x, size.height - barH))
                }
            }
            else -> {
                // DEFAULT / SOFT_PILL_BARS
                val barWidth = size.width / (barCount * 2f - 1f)
                for (i in 0 until barCount) {
                    val hFraction = if (isPlaying) phases[i].value else 0.25f
                    val barH = size.height * hFraction
                    val x = i * barWidth * 2f
                    val y = (size.height - barH) / 2f
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barH),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StyledGridCardFrame(
    artUri: String?,
    title: String,
    subtitle: String,
    frameStyle: GridCardFrameStyle,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary

    when (frameStyle) {
        GridCardFrameStyle.POLAROID_MATTE -> {
            Surface(
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFFF6F3EC),
                tonalElevation = 4.dp,
                modifier = modifier
                    .clip(RoundedCornerShape(4.dp))
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            ) {
                Column(modifier = Modifier.padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 16.dp)) {
                    ArtworkImage(artUri, title, modifier = Modifier.fillMaxWidth().aspectRatio(1f), cornerRadius = 2.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, color = Color(0xFF1A191E), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5A5761), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        GridCardFrameStyle.VINYL_PEEKING_SLEEVE -> {
            val vinylSpin = rememberInfiniteTransition(label = "cardVinylSpin")
            val angle by vinylSpin.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
                label = "cardVinylAngle"
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = modifier
                    .clip(RoundedCornerShape(16.dp))
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(86.dp)
                                .offset(x = 10.dp)
                                .rotate(angle)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(primary.copy(alpha = 0.5f), Color(0xFF141418))))
                        )
                        ArtworkImage(artUri, title, modifier = Modifier.fillMaxSize().padding(end = 10.dp), cornerRadius = 10.dp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        GridCardFrameStyle.OFFSET_POP_SHADOW -> {
            Box(
                modifier = modifier
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 5.dp, y = 5.dp)
                        .background(primary, RoundedCornerShape(8.dp))
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        ArtworkImage(artUri, title, modifier = Modifier.fillMaxWidth().aspectRatio(1f), cornerRadius = 4.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        GridCardFrameStyle.CIRCULAR_MEDALLION -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = modifier
                    .clip(RoundedCornerShape(16.dp))
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                    .padding(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.5.dp, primary),
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                ) {
                    ArtworkImage(artUri, title, modifier = Modifier.fillMaxSize(), cornerRadius = 200.dp)
                }
                Spacer(Modifier.height(8.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        else -> {
            // DEFAULT / BORDERLESS_SOFT
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = modifier
                    .clip(RoundedCornerShape(18.dp))
                    .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    ArtworkImage(artUri, title, modifier = Modifier.fillMaxWidth().aspectRatio(1f), cornerRadius = 12.dp)
                    Spacer(Modifier.height(8.dp))
                    Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
