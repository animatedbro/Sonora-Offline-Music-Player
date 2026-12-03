package com.sonora.player.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.domain.stats.MonthlyInsights
import androidx.compose.ui.platform.LocalContext
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.util.CharacterPortraitImage
import com.sonora.player.ui.util.PortraitCatalog
import java.time.LocalDate
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.theme.CoralAccent
import com.sonora.player.ui.theme.LavenderSecondary
import com.sonora.player.ui.util.ShareHelper
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    viewModel: SonoraMainViewModel,
    onBack: () -> Unit
) {
    var selectedMonth by remember { mutableStateOf(YearMonth.now()) }
    var insights by remember { mutableStateOf<MonthlyInsights?>(null) }
    val context = LocalContext.current

    LaunchedEffect(selectedMonth) {
        insights = viewModel.loadMonthlyInsights(selectedMonth)
    }

    val bgAnim = rememberInfiniteTransition(label = "insightsBg")
    val drift by bgAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4800, easing = LinearEasing), RepeatMode.Reverse),
        label = "insightsDrift"
    )

    val monthLabel = selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        CoralAccent.copy(alpha = 0.22f),
                        LavenderSecondary.copy(alpha = 0.14f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        // Animated drifting bubbly gradient orbs
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = CoralAccent.copy(alpha = 0.18f),
                radius = size.width * 0.45f,
                center = Offset(size.width * (0.15f + drift * 0.16f), size.height * 0.16f)
            )
            drawCircle(
                color = LavenderSecondary.copy(alpha = 0.16f),
                radius = size.width * 0.40f,
                center = Offset(size.width * (0.88f - drift * 0.14f), size.height * 0.48f)
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(R.string.insights_title), style = MaterialTheme.typography.headlineLarge, fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    insights?.let { data ->
                        IconButton(onClick = {
                            val bmp = renderInsightsCardBitmap(data, monthLabel)
                            ShareHelper.shareBitmapAsPng(context, bmp, "sonora_insights_${data.monthKey}.png", "Sonora Insights — $monthLabel")
                        }) {
                            Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.share_as_image))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedMonth = selectedMonth.minusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(monthLabel, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif)
                    IconButton(
                        onClick = { if (selectedMonth.isBefore(YearMonth.now())) selectedMonth = selectedMonth.plusMonths(1) },
                        enabled = selectedMonth.isBefore(YearMonth.now())
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
            }

            val data = insights
            if (data == null || data.totalMinutes == 0 && data.topSongs.isEmpty()) {
                EmptyStateView(
                    title = "No listening stats for $monthLabel",
                    subtitle = "Play songs for at least 30 seconds to build your monthly gallery.",
                    modifier = Modifier.weight(1f)
                )
                return@Column
            }

            // Animated counting KPIs
            val animatedMins by animateIntAsState(targetValue = data.totalMinutes, animationSpec = tween(900), label = "animMins")
            val animatedUnique by animateIntAsState(targetValue = data.uniqueSongsCount, animationSpec = tween(900), label = "animUnique")

            LazyColumn(
                contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BubblyStatTile("MINUTES", "$animatedMins", listOf(CoralAccent, LavenderSecondary), Modifier.weight(1f))
                        BubblyStatTile("UNIQUE SONGS", "$animatedUnique", listOf(LavenderSecondary, Color(0xFF77C9A4)), Modifier.weight(1f))
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        BubblyStatTile("MOST ACTIVE", data.mostActiveDayLabel, listOf(Color(0xFFF3A6B8), CoralAccent), Modifier.weight(1f))
                        BubblyStatTile("PEAK HOUR", "${data.peakListeningHour}:00", listOf(Color(0xFF77C9A4), LavenderSecondary), Modifier.weight(1f))
                    }
                }
                item {
                    val todayKey = remember { LocalDate.now().toString() }
                    val portraitUri = remember(todayKey) { PortraitCatalog.dailyInsightsPortrait(context, todayKey) }
                    val reaction = remember(data, monthLabel, todayKey) {
                        PortraitCatalog.insightsReaction(
                            totalMinutes = data.totalMinutes,
                            uniqueSongs = data.uniqueSongsCount,
                            topArtist = data.topArtists.firstOrNull()?.artistName,
                            monthLabel = monthLabel,
                            dateKey = todayKey
                        )
                    }
                    if (!portraitUri.isNullOrBlank()) {
                        val popSlide = remember(portraitUri) { Animatable(120f) }
                        val popScale = remember(portraitUri) { Animatable(0.76f) }
                        LaunchedEffect(portraitUri) {
                            popSlide.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                        }
                        LaunchedEffect(portraitUri) {
                            popScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow))
                        }
                        val pAnim = rememberInfiniteTransition(label = "insightsPortraitMotion")
                        val bobY by pAnim.animateFloat(-4f, 4f, infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse), label = "bobY")
                        val tilt by pAnim.animateFloat(-1.8f, 1.8f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse), label = "tilt")
                        val sparklePhase by pAnim.animateFloat(0f, 1f, infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse), label = "sparkle")

                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.84f),
                            border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(CoralAccent.copy(alpha = 0.65f), LavenderSecondary.copy(alpha = 0.65f)))),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val cx = size.width * 0.82f
                                    val cy = size.height * 0.56f
                                    drawCircle(CoralAccent.copy(alpha = 0.14f + sparklePhase * 0.08f), 46f + sparklePhase * 12f, Offset(cx, cy))
                                    drawCircle(LavenderSecondary.copy(alpha = 0.28f), 58f + sparklePhase * 14f, Offset(cx, cy), style = Stroke(2.5f))
                                    // Two twinkling 4-point sparkles around portrait
                                    listOf(
                                        Triple(size.width * 0.66f, size.height * 0.22f, 9f + sparklePhase * 5f),
                                        Triple(size.width * 0.93f, size.height * 0.28f, 12f - sparklePhase * 4f)
                                    ).forEach { (sx, sy, sr) ->
                                        val sp = Path().apply {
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
                                        drawPath(sp, CoralAccent.copy(alpha = 0.72f))
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 18.dp, top = 12.dp, bottom = 0.dp, end = 8.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(bottom = 14.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = CoralAccent.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                "DAILY STATS REACTION",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CoralAccent,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Text(
                                            text = reaction,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    CharacterPortraitImage(
                                        assetUri = portraitUri,
                                        contentDescription = "Character reaction to stats",
                                        modifier = Modifier
                                            .size(128.dp)
                                            .offset { IntOffset(popSlide.value.roundToInt(), bobY.roundToInt()) }
                                            .scale(popScale.value)
                                            .rotate(tilt)
                                    )
                                }
                            }
                        }
                    }
                }

                if (data.topSongs.isNotEmpty()) {
                    item {
                        val maxScore = data.topSongs.maxOfOrNull { it.score }?.coerceAtLeast(0.01) ?: 1.0
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            border = BorderStroke(1.5.dp, CoralAccent.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("Top 5 Songs", style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Serif)
                                data.topSongs.forEachIndexed { idx, s ->
                                    val barFraction by animateFloatAsState(
                                        targetValue = (s.score / maxScore).toFloat().coerceIn(0.15f, 1f),
                                        animationSpec = tween(700 + idx * 120),
                                        label = "songBar_$idx"
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("${idx + 1}", style = MaterialTheme.typography.displayMedium, color = CoralAccent, modifier = Modifier.width(34.dp))
                                            ArtworkImage(s.artUri, s.title, modifier = Modifier.size(46.dp), cornerRadius = 12.dp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Text("${s.artistName} · ${s.playCount} plays · ${s.minutesListened}m", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(barFraction)
                                                .height(6.dp)
                                                .clip(CircleShape)
                                                .background(Brush.horizontalGradient(listOf(CoralAccent, LavenderSecondary)))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (data.topArtists.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            border = BorderStroke(1.5.dp, LavenderSecondary.copy(alpha = 0.4f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Top 5 Artists", style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Serif)
                                data.topArtists.forEachIndexed { idx, a ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${idx + 1}", style = MaterialTheme.typography.displayMedium, color = LavenderSecondary, modifier = Modifier.width(34.dp))
                                        Column {
                                            Text(a.artistName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("${a.playCount} plays · ${a.minutesListened} min", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (data.topGenres.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            border = BorderStroke(1.5.dp, CoralAccent.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Top 5 Genres", style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Serif)
                                data.topGenres.forEachIndexed { idx, g ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${idx + 1}", style = MaterialTheme.typography.headlineLarge, color = CoralAccent, modifier = Modifier.width(34.dp))
                                        Text("${g.genre} · ${g.minutesListened} min", style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    FilledTonalButton(
                        onClick = {
                            val bmp = renderInsightsCardBitmap(data, monthLabel)
                            ShareHelper.shareBitmapAsPng(context, bmp, "sonora_insights_${data.monthKey}.png", "Sonora Insights — $monthLabel")
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = CoralAccent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.share_as_image), color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun BubblyStatTile(
    label: String,
    value: String,
    gradient: List<Color>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
        border = BorderStroke(1.5.dp, gradient[0].copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(gradient.map { it.copy(alpha = 0.16f) }))
                .padding(16.dp)
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = gradient[0], fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontFamily = FontFamily.Serif)
        }
    }
}

private fun renderInsightsCardBitmap(data: MonthlyInsights, monthLabel: String): Bitmap {
    val w = 1080
    val h = 1350
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(0xFF0E0E12.toInt())

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFF4F1EC.toInt()
        textSize = 64f
        typeface = Typeface.SERIF
    }
    val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF8A73.toInt()
        textSize = 40f
        typeface = Typeface.DEFAULT_BOLD
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFA7A4B2.toInt()
        textSize = 36f
    }

    canvas.drawText("SONORA INSIGHTS", 80f, 130f, accentPaint)
    canvas.drawText(monthLabel, 80f, 210f, titlePaint)
    canvas.drawText("${data.totalMinutes} minutes · ${data.uniqueSongsCount} songs", 80f, 290f, bodyPaint)

    var y = 420f
    canvas.drawText("TOP SONGS", 80f, y, accentPaint)
    y += 60f
    data.topSongs.forEachIndexed { i, s ->
        canvas.drawText("${i + 1}. ${s.title} — ${s.artistName}", 80f, y, titlePaint.apply { textSize = 38f })
        y += 62f
    }

    y += 50f
    canvas.drawText("TOP ARTISTS", 80f, y, accentPaint)
    y += 60f
    data.topArtists.forEachIndexed { i, a ->
        canvas.drawText("${i + 1}. ${a.artistName} (${a.minutesListened}m)", 80f, y, bodyPaint)
        y += 56f
    }

    return bmp
}
