package com.sonora.player.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.domain.stats.WrappedReport
import com.sonora.player.ui.SonoraMainViewModel
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import com.sonora.player.ui.util.CharacterPortraitImage
import com.sonora.player.ui.util.PortraitCatalog
import com.sonora.player.ui.util.ShareHelper
import kotlin.math.roundToInt
import kotlinx.coroutines.delay

@Composable
fun WrappedScreen(
    viewModel: SonoraMainViewModel,
    year: Int,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val allSongs by viewModel.allSongs.collectAsState()
    var report by remember { mutableStateOf<WrappedReport?>(null) }
    var slideIndex by remember { mutableIntStateOf(0) }
    val totalSlides = 10
    val wrappedPortraits = remember(year) { PortraitCatalog.wrappedPortraits(context, year, totalSlides) }

    LaunchedEffect(year) {
        report = viewModel.loadWrappedReport(year)
    }

    // Auto-advance every 6 seconds
    LaunchedEffect(slideIndex, report) {
        if (report != null && slideIndex < totalSlides - 1) {
            delay(6000L)
            slideIndex++
        }
    }

    // Soundtrack snippet on song slides (slide 4 = Top 5 Songs, slide 0 = Top #1 song preview)
    LaunchedEffect(slideIndex, report) {
        val topSongId = report?.topSongs?.firstOrNull()?.songId ?: return@LaunchedEffect
        if (slideIndex == 4) {
            val song = allSongs.firstOrNull { it.id == topSongId } ?: return@LaunchedEffect
            val startPos = if (song.durationMs > 30_000L) song.durationMs / 4L else 0L
            viewModel.playbackController.playSongs(listOf(song), 0, PlaybackSource.WRAPPED, startPos)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.playbackController.pause()
        }
    }

    val gradients = listOf(
        listOf(Color(0xFF0E0E12), Color(0xFF281B29)),
        listOf(Color(0xFF1B192E), Color(0xFF3E2942)),
        listOf(Color(0xFF142426), Color(0xFF234743)),
        listOf(Color(0xFF29191E), Color(0xFF542D30)),
        listOf(Color(0xFF161626), Color(0xFF342E5C))
    )
    val bgColors = gradients[slideIndex % gradients.size]

    val motion = rememberInfiniteTransition(label = "wrappedMotion")
    val orbDrift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Reverse),
        label = "wrappedOrb"
    )
    val animMins by animateIntAsState(targetValue = report?.totalMinutes ?: 0, animationSpec = tween(1100), label = "wMins")
    val animUnique by animateIntAsState(targetValue = report?.uniqueSongsCount ?: 0, animationSpec = tween(1100), label = "wUniq")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(bgColors))
            .pointerInput(totalSlides) {
                detectTapGestures { offset ->
                    if (offset.x < size.width / 3f) {
                        if (slideIndex > 0) slideIndex--
                    } else {
                        if (slideIndex < totalSlides - 1) slideIndex++ else onClose()
                    }
                }
            }
            .padding(20.dp)
    ) {
        // Animated background motion graphics
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFFF8A73).copy(alpha = 0.22f),
                radius = size.width * (0.38f + orbDrift * 0.08f),
                center = Offset(size.width * (0.2f + orbDrift * 0.25f), size.height * 0.28f)
            )
            drawCircle(
                color = Color(0xFF9B8CFF).copy(alpha = 0.20f),
                radius = size.width * (0.35f + (1f - orbDrift) * 0.08f),
                center = Offset(size.width * (0.85f - orbDrift * 0.25f), size.height * 0.72f)
            )
        }

        // Top progress bars
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(totalSlides) { idx ->
                    LinearProgressIndicator(
                        progress = { if (idx <= slideIndex) 1f else 0f },
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp),
                        color = Color(0xFFFF8A73),
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SONORA WRAPPED $year", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFF8A73))
                Row {
                    report?.let { r ->
                        IconButton(onClick = {
                            val bmp = renderWrappedSlideBitmap(r, slideIndex)
                            ShareHelper.shareBitmapAsPng(context, bmp, "sonora_wrapped_${year}_$slideIndex.png", "Sonora Wrapped $year")
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = "Share slide", tint = Color.White)
                        }
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }

        val r = report
        if (r != null) {
            AnimatedContent(
                targetState = slideIndex,
                modifier = Modifier.align(Alignment.Center),
                label = "wrappedSlide"
            ) { idx ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (idx) {
                        0 -> {
                            Text("Your $year in Sound", style = MaterialTheme.typography.displayLarge, color = Color.White, textAlign = TextAlign.Center)
                            Text("Jan 1 – Dec 1 · Strictly offline", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.75f))
                        }
                        1 -> {
                            Text("$animMins", style = MaterialTheme.typography.displayLarge, color = Color(0xFFFF8A73))
                            Text("minutes listened", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                            Text("That's ${r.equivalentDays} full days of music.", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f))
                        }
                        2 -> {
                            Text("Your Top Genre", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.75f))
                            Text(r.topGenre, style = MaterialTheme.typography.displayLarge, color = Color(0xFF9B8CFF), textAlign = TextAlign.Center)
                        }
                        3 -> {
                            Text("Top 5 Artists", style = MaterialTheme.typography.displayMedium, color = Color.White)
                            r.topArtists.forEachIndexed { i, a ->
                                Text("${i + 1}. ${a.artistName} · ${a.minutesListened}m", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.9f))
                            }
                        }
                        4 -> {
                            val top = r.topSongs.firstOrNull()
                            Text("Your #1 Song", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFF8A73))
                            Text(top?.title ?: "—", style = MaterialTheme.typography.displayMedium, color = Color.White, textAlign = TextAlign.Center)
                            Text(top?.artistName ?: "", style = MaterialTheme.typography.headlineMedium, color = Color.White.copy(alpha = 0.8f))
                            Spacer(Modifier.height(8.dp))
                            r.topSongs.drop(1).forEachIndexed { i, s ->
                                Text("${i + 2}. ${s.title}", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f))
                            }
                        }
                        5 -> {
                            Text("Top 5 Genres", style = MaterialTheme.typography.displayMedium, color = Color.White)
                            r.topGenres.forEachIndexed { i, g ->
                                Text("${i + 1}. ${g.genre} (${g.minutesListened}m)", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.9f))
                            }
                        }
                        6 -> {
                            Text("Busiest Day", style = MaterialTheme.typography.titleLarge, color = Color.White.copy(alpha = 0.75f))
                            Text(r.busiestDayLabel, style = MaterialTheme.typography.displayLarge, color = Color(0xFFFF8A73))
                            Text("${r.busiestDayMinutes} minutes · Longest streak: ${r.longestStreakDays} days", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        }
                        7 -> {
                            Text("$animUnique", style = MaterialTheme.typography.displayLarge, color = Color(0xFF9B8CFF))
                            Text("different songs across ${r.uniqueArtistsCount} artists", style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                        }
                        8 -> {
                            Text("Listening Personality", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFF8A73))
                            Text(r.personality.title, style = MaterialTheme.typography.displayLarge, color = Color.White, textAlign = TextAlign.Center)
                            Text(r.personality.description, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
                        }
                        else -> {
                            Text("Wrapped $year Summary", style = MaterialTheme.typography.displayMedium, color = Color(0xFFFF8A73))
                            Text("${r.totalMinutes} mins · Top Genre: ${r.topGenre}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("#1 Artist: ${r.topArtists.firstOrNull()?.artistName ?: "—"}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("#1 Song: ${r.topSongs.firstOrNull()?.title ?: "—"}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(r.personality.title, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF9B8CFF))
                        }
                    }
                    val slidePortrait = wrappedPortraits.getOrNull(idx)
                    if (!slidePortrait.isNullOrBlank()) {
                        val slideOffset = remember(idx) { Animatable(90f) }
                        val charPop = remember(idx) { Animatable(0.68f) }
                        LaunchedEffect(idx) {
                            slideOffset.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                        }
                        LaunchedEffect(idx) {
                            charPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                        }
                        val wAnim = rememberInfiniteTransition(label = "wrappedPortraitMotion")
                        val wBob by wAnim.animateFloat(-3.5f, 3.5f, infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Reverse), label = "wBob")
                        val wTilt by wAnim.animateFloat(-2.2f, 2.2f, infiniteRepeatable(tween(2100, easing = LinearEasing), RepeatMode.Reverse), label = "wTilt")
                        val wRay by wAnim.animateFloat(0f, 360f, infiniteRepeatable(tween(12000, easing = LinearEasing), RepeatMode.Restart), label = "wRay")
                        val wPulse by wAnim.animateFloat(0f, 1f, infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Reverse), label = "wPulse")

                        Spacer(Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White.copy(alpha = 0.11f),
                            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(Color(0xFFFF8A73).copy(alpha = 0.75f), Color(0xFF9B8CFF).copy(alpha = 0.75f)))),
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset { IntOffset(0, slideOffset.value.roundToInt()) }
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val cx = size.width * 0.84f
                                    val cy = size.height * 0.58f
                                    val rMax = 74f
                                    repeat(8) { rayIdx ->
                                        val a1 = Math.toRadians((wRay + rayIdx * 45f).toDouble())
                                        val a2 = Math.toRadians((wRay + rayIdx * 45f + 16f).toDouble())
                                        val rayPath = Path().apply {
                                            moveTo(cx, cy)
                                            lineTo((cx + rMax * cos(a1)).toFloat(), (cy + rMax * sin(a1)).toFloat())
                                            lineTo((cx + rMax * cos(a2)).toFloat(), (cy + rMax * sin(a2)).toFloat())
                                            close()
                                        }
                                        drawPath(rayPath, Color(0xFFFF8A73).copy(alpha = 0.16f))
                                    }
                                    drawCircle(Color(0xFF9B8CFF).copy(alpha = 0.30f), 42f + wPulse * 10f, Offset(cx, cy), style = Stroke(2f))
                                    val sx = size.width * 0.70f
                                    val sy = size.height * 0.24f
                                    val sr = 8f + wPulse * 5f
                                    val star = Path().apply {
                                        moveTo(sx, sy - sr)
                                        lineTo(sx + sr * 0.28f, sy - sr * 0.28f)
                                        lineTo(sx + sr, sy)
                                        lineTo(sx + sr * 0.28f, sy + sr * 0.28f)
                                        lineTo(sx, sy + sr)
                                        lineTo(sx - sr * 0.28f, sy + sr * 0.28f)
                                        lineTo(sx - sr, sy)
                                        lineTo(sx - sr * 0.28f, sy - sr * 0.28f)
                                        close()
                                    }
                                    drawPath(star, Color(0xFFFFD166).copy(alpha = 0.85f))
                                }
                                Row(
                                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 6.dp, bottom = 0.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Text(
                                        text = PortraitCatalog.wrappedReaction(idx, r),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(bottom = 12.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    CharacterPortraitImage(
                                        assetUri = slidePortrait,
                                        contentDescription = "Wrapped character reaction",
                                        modifier = Modifier
                                            .size(110.dp)
                                            .offset { IntOffset(0, wBob.roundToInt()) }
                                            .scale(charPop.value)
                                            .rotate(wTilt)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun renderWrappedSlideBitmap(report: WrappedReport, slideIndex: Int): Bitmap {
    val bmp = Bitmap.createBitmap(1080, 1350, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(0xFF0E0E12.toInt())

    val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF8A73.toInt()
        textSize = 44f
        typeface = Typeface.DEFAULT_BOLD
    }
    val title = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF4F1EC.toInt()
        textSize = 72f
        typeface = Typeface.SERIF
    }
    val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFA7A4B2.toInt()
        textSize = 40f
    }

    canvas.drawText("SONORA WRAPPED ${report.year}", 80f, 140f, accent)
    canvas.drawText("${report.totalMinutes} minutes listened", 80f, 300f, title)
    canvas.drawText("Top Genre: ${report.topGenre}", 80f, 420f, sub)
    canvas.drawText("Top Artist: ${report.topArtists.firstOrNull()?.artistName ?: "—"}", 80f, 500f, sub)
    canvas.drawText("Top Song: ${report.topSongs.firstOrNull()?.title ?: "—"}", 80f, 580f, sub)
    canvas.drawText(report.personality.title, 80f, 720f, accent)
    canvas.drawText("Slide ${slideIndex + 1} / 10", 80f, 1240f, sub)
    return bmp
}
