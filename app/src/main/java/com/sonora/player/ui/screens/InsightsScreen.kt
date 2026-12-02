package com.sonora.player.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.domain.stats.MonthlyInsights
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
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

    val monthLabel = selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.insights_title), style = MaterialTheme.typography.headlineLarge) },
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
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { selectedMonth = selectedMonth.minusMonths(1) }) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
            }
            Text(monthLabel, style = MaterialTheme.typography.headlineMedium)
            IconButton(
                onClick = { if (selectedMonth.isBefore(YearMonth.now())) selectedMonth = selectedMonth.plusMonths(1) },
                enabled = selectedMonth.isBefore(YearMonth.now())
            ) {
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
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

        LazyColumn(
            contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("Minutes", "${data.totalMinutes}", Modifier.weight(1f))
                    StatTile("Unique Songs", "${data.uniqueSongsCount}", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatTile("Most Active", data.mostActiveDayLabel, Modifier.weight(1f))
                    StatTile("Peak Hour", "${data.peakListeningHour}:00", Modifier.weight(1f))
                }
            }

            if (data.topSongs.isNotEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Top 5 Songs", style = MaterialTheme.typography.headlineMedium)
                            data.topSongs.forEachIndexed { idx, s ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${idx + 1}",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.width(34.dp)
                                    )
                                    ArtworkImage(s.artUri, s.title, modifier = Modifier.size(44.dp), cornerRadius = 10.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                                        Text("${s.artistName} · ${s.playCount} plays · ${s.minutesListened}m", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (data.topArtists.isNotEmpty()) {
                item {
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Top 5 Artists", style = MaterialTheme.typography.headlineMedium)
                            data.topArtists.forEachIndexed { idx, a ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.width(34.dp))
                                    Column {
                                        Text(a.artistName, style = MaterialTheme.typography.titleMedium)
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
                    Surface(shape = RoundedCornerShape(22.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Top 5 Genres", style = MaterialTheme.typography.headlineMedium)
                            data.topGenres.forEachIndexed { idx, g ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${idx + 1}", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(34.dp))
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
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.share_as_image))
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium)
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
