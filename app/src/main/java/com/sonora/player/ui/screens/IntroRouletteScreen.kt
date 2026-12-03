package com.sonora.player.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.theme.BubblyMint
import com.sonora.player.ui.theme.BubblyPink
import com.sonora.player.ui.theme.BubblyTangerine
import kotlinx.coroutines.delay

@Composable
fun IntroRouletteScreen(
    viewModel: SonoraMainViewModel,
    onClose: () -> Unit
) {
    val allSongs by viewModel.allSongs.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val haptic = LocalHapticFeedback.current

    if (allSongs.size < 4) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            IconButton(onClick = onClose, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(Icons.Rounded.Close, contentDescription = "Close")
            }
            EmptyStateView(
                title = "Need at least 4 songs",
                subtitle = "Add a few more tracks to your device to play Intro Roulette!",
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    var round by remember { mutableIntStateOf(1) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var timeLeftSec by remember { mutableFloatStateOf(8.0f) }
    var selectedId by remember { mutableStateOf<Long?>(null) }

    val roundData = remember(round, allSongs.size) {
        val shuffled = allSongs.shuffled()
        val answer = shuffled.first()
        val choices = shuffled.take(4).shuffled()
        answer to choices
    }
    val answer = roundData.first
    val choices = roundData.second

    fun playSnippet(song: SongEntity) {
        val startMs = if (song.durationMs > 25_000L) (song.durationMs * 0.30).toLong() else 0L
        viewModel.playbackController.playSongs(listOf(song), 0, PlaybackSource.QUEUE, startMs)
    }

    LaunchedEffect(round) {
        selectedId = null
        timeLeftSec = 8.0f
        playSnippet(answer)
        while (timeLeftSec > 0f && selectedId == null) {
            delay(100L)
            timeLeftSec = (timeLeftSec - 0.1f).coerceAtLeast(0f)
            if (timeLeftSec <= 4.0f && timeLeftSec > 3.9f) {
                viewModel.playbackController.pause()
            }
        }
        if (selectedId == null) {
            combo = 0
            selectedId = -1L
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.playbackController.pause() }
    }

    val motion = rememberInfiniteTransition(label = "rouletteMotion")
    val drift by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = LinearEasing), RepeatMode.Reverse),
        label = "rouletteDrift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF1A102B), Color(0xFF0E0E12), Color(0xFF1E1329)))
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(BubblyPink.copy(alpha = 0.22f), size.width * 0.42f, Offset(size.width * (0.15f + drift * 0.15f), size.height * 0.16f))
            drawCircle(BubblyMint.copy(alpha = 0.18f), size.width * 0.36f, Offset(size.width * (0.85f - drift * 0.14f), size.height * 0.78f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = CircleShape, color = BubblyPink.copy(alpha = 0.25f)) {
                    Text(
                        "HIGH SCORE: ${maxOf(prefs.introRouletteHighScore, score)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = BubblyMint,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            Spacer(Modifier.height(10.dp))
            Text("INTRO ROULETTE", style = MaterialTheme.typography.labelLarge, color = BubblyTangerine, fontWeight = FontWeight.Bold)
            Text("Guess the Track!", style = MaterialTheme.typography.displayMedium, fontFamily = FontFamily.Serif, color = Color.White)
            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = CircleShape, color = BubblyPink) {
                    Text("Score: $score", style = MaterialTheme.typography.labelLarge, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
                Surface(shape = CircleShape, color = BubblyMint) {
                    Text("Combo: x${combo.coerceAtLeast(1)}", style = MaterialTheme.typography.labelLarge, color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
            }

            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { (timeLeftSec / 8.0f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(8.dp),
                color = if (timeLeftSec > 3f) BubblyMint else BubblyPink,
                trackColor = Color.White.copy(alpha = 0.16f)
            )
            Spacer(Modifier.height(6.dp))
            Text("${"%.1f".format(timeLeftSec)}s remaining", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))

            Spacer(Modifier.height(18.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(choices, key = { it.id }) { choice ->
                    val isPicked = selectedId == choice.id
                    val isCorrect = choice.id == answer.id
                    val borderColor = when {
                        selectedId == null -> Color.White.copy(alpha = 0.25f)
                        isCorrect -> BubblyMint
                        isPicked -> BubblyPink
                        else -> Color.White.copy(alpha = 0.12f)
                    }
                    Surface(
                        onClick = {
                            if (selectedId == null) {
                                selectedId = choice.id
                                viewModel.playbackController.pause()
                                if (choice.id == answer.id) {
                                    if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    combo++
                                    score += 100 * combo
                                    viewModel.submitIntroRouletteScore(score)
                                } else {
                                    if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    combo = 0
                                }
                            }
                        },
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF1F1830),
                        border = BorderStroke(2.5.dp, borderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ArtworkImage(
                                artUri = choice.albumArtUri,
                                contentDescription = choice.title,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                cornerRadius = 16.dp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(choice.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                            Text(choice.artistName, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.68f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            if (selectedId != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { playSnippet(answer) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = BubblyMint),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, tint = Color.Black)
                        Text(" Replay", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { round++ },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = BubblyPink),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text("Next Round", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
