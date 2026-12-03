package com.sonora.player.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sonora.player.domain.stats.MonthlyInsights
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.theme.BubblyMint
import com.sonora.player.ui.theme.BubblyPink
import com.sonora.player.ui.theme.BubblyTangerine
import kotlinx.coroutines.delay
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@Composable
fun MiniWrappedScreen(
    viewModel: SonoraMainViewModel,
    onClose: () -> Unit
) {
    val lastMonth = remember { YearMonth.now().minusMonths(1) }
    val monthLabel = lastMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    var insights by remember { mutableStateOf<MonthlyInsights?>(null) }
    var slide by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        insights = viewModel.loadMonthlyInsights(lastMonth)
    }

    LaunchedEffect(slide, insights) {
        if (insights != null && slide < 2) {
            delay(5000L)
            slide++
        }
    }

    val motion = rememberInfiniteTransition(label = "miniWrappedMotion")
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Reverse),
        label = "mwDrift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF211234), Color(0xFF100E18), Color(0xFF1B142A))))
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    if (offset.x < size.width / 3f) {
                        if (slide > 0) slide--
                    } else {
                        if (slide < 2) slide++ else onClose()
                    }
                }
            }
            .padding(22.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(BubblyPink.copy(alpha = 0.24f), size.width * 0.45f, Offset(size.width * (0.2f + drift * 0.2f), size.height * 0.25f))
            drawCircle(BubblyMint.copy(alpha = 0.20f), size.width * 0.38f, Offset(size.width * (0.8f - drift * 0.2f), size.height * 0.72f))
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { idx ->
                    LinearProgressIndicator(
                        progress = { if (idx <= slide) 1f else 0f },
                        modifier = Modifier.weight(1f).height(4.dp),
                        color = BubblyPink,
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = BubblyMint) {
                    Text("LAST MONTH IN 15s · $monthLabel", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }

        val data = insights
        if (data != null) {
            AnimatedContent(
                targetState = slide,
                modifier = Modifier.align(Alignment.Center),
                label = "mwSlide"
            ) { idx ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)
                ) {
                    when (idx) {
                        0 -> {
                            Text("${data.totalMinutes}", style = MaterialTheme.typography.displayLarge, fontFamily = FontFamily.Serif, color = BubblyPink)
                            Text("minutes spun in $monthLabel", style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                            Text("${data.uniqueSongsCount} unique tracks · Peak hour ${data.peakListeningHour}:00", style = MaterialTheme.typography.bodyLarge, color = BubblyMint)
                        }
                        1 -> {
                            Text("YOUR TOP OBSESSION", style = MaterialTheme.typography.labelLarge, color = BubblyTangerine)
                            Text(data.topSongs.firstOrNull()?.title ?: "Keep spinning!", style = MaterialTheme.typography.displayMedium, fontFamily = FontFamily.Serif, color = Color.White, textAlign = TextAlign.Center)
                            Text("#1 Artist: ${data.topArtists.firstOrNull()?.artistName ?: "—"}", style = MaterialTheme.typography.headlineMedium, color = BubblyPink, textAlign = TextAlign.Center)
                        }
                        else -> {
                            Text("MONTHLY POSTCARD", style = MaterialTheme.typography.labelLarge, color = BubblyMint)
                            Text(data.topGenres.firstOrNull()?.genre ?: "Eclectic", style = MaterialTheme.typography.displayLarge, fontFamily = FontFamily.Serif, color = Color.White, textAlign = TextAlign.Center)
                            Text("Was your signature genre of $monthLabel.", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.8f), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}
