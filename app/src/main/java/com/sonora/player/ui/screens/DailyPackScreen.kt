package com.sonora.player.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.repository.DailyFiveItem
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.AnimatedWaveformBars
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.theme.CoralAccent
import com.sonora.player.ui.theme.LavenderSecondary
import com.sonora.player.ui.util.rememberArtworkPalette
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class PackStage {
    SEALED,
    REVEALING,
    SUMMARY
}

@Composable
fun DailyPackScreen(
    viewModel: SonoraMainViewModel,
    onFinishToHome: () -> Unit
) {
    val dailyFive by viewModel.dailyFive.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val haptic = LocalHapticFeedback.current

    var stage by remember { mutableStateOf(PackStage.SEALED) }
    var cardIndex by remember { mutableIntStateOf(0) }

    // Autoplay each song as its card is shown
    LaunchedEffect(stage, cardIndex, dailyFive.size) {
        if (stage == PackStage.REVEALING && cardIndex in dailyFive.indices) {
            viewModel.playbackController.playSongs(
                songs = listOf(dailyFive[cardIndex].song),
                startIndex = 0,
                source = PlaybackSource.DAILY_FIVE
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF14131C),
                        Color(0xFF0E0E12),
                        Color(0xFF1A1624)
                    )
                )
            )
            .padding(20.dp)
    ) {
        // Top-right Skip button always available
        TextButton(
            onClick = {
                viewModel.markTodayPackOpened()
                onFinishToHome()
            },
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Text("Skip", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.8f))
        }

        if (dailyFive.isEmpty()) {
            LaunchedEffect(Unit) {
                viewModel.markTodayPackOpened()
                onFinishToHome()
            }
            return@Box
        }

        AnimatedContent(
            targetState = stage,
            modifier = Modifier.fillMaxSize(),
            label = "packStage"
        ) { currentStage ->
            when (currentStage) {
                PackStage.SEALED -> {
                    SealedPackView(
                        hapticsEnabled = prefs.hapticsEnabled,
                        onTornOpen = {
                            viewModel.markTodayPackOpened()
                            if (prefs.hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            stage = PackStage.REVEALING
                        }
                    )
                }

                PackStage.REVEALING -> {
                    val item = dailyFive.getOrNull(cardIndex)
                    if (item != null) {
                        RevealCardView(
                            item = item,
                            cardNumber = cardIndex + 1,
                            totalCards = dailyFive.size,
                            isPlaying = playbackState.isPlaying,
                            hapticsEnabled = prefs.hapticsEnabled,
                            onFlickedOff = {
                                if (cardIndex < dailyFive.lastIndex) {
                                    cardIndex++
                                } else {
                                    stage = PackStage.SUMMARY
                                }
                            }
                        )
                    }
                }

                PackStage.SUMMARY -> {
                    PackSummaryView(
                        items = dailyFive,
                        onPlayAll = {
                            viewModel.markTodayPackOpened()
                            viewModel.playbackController.playSongs(
                                songs = dailyFive.map { it.song },
                                startIndex = 0,
                                source = PlaybackSource.DAILY_FIVE
                            )
                            onFinishToHome()
                        },
                        onExit = {
                            viewModel.markTodayPackOpened()
                            onFinishToHome()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SealedPackView(
    hapticsEnabled: Boolean,
    onTornOpen: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var tearProgress by remember { mutableFloatStateOf(0f) }
    var lastTickStep by remember { mutableIntStateOf(0) }
    val shimmer = rememberInfiniteTransition(label = "foilShimmer")
    val shimmerOffset by shimmer.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    val todayText = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy"))

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "YOUR DAILY PACK",
            style = MaterialTheme.typography.labelLarge,
            color = CoralAccent
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Five curated tracks for today",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))

        // Foil Packet Card
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF231F35), Color(0xFF332638), Color(0xFF1B1B28)),
                        start = Offset(shimmerOffset, 0f),
                        end = Offset(shimmerOffset + 450f, 700f)
                    )
                )
        ) {
            // Subtle foil ring art
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.linearGradient(listOf(CoralAccent.copy(alpha = 0.25f), LavenderSecondary.copy(alpha = 0.25f))),
                    radius = size.minDimension * 0.38f
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.10f),
                    radius = size.minDimension * 0.24f
                )
            }

            // Tear Strip at top of packet
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                CoralAccent.copy(alpha = 0.9f),
                                LavenderSecondary.copy(alpha = 0.9f)
                            )
                        )
                    )
                    .pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onHorizontalDrag = { _, dragAmount ->
                                tearProgress = (tearProgress + (dragAmount / size.width.toFloat())).coerceIn(0f, 1f)
                                val step = (tearProgress * 10).toInt()
                                if (step > lastTickStep && hapticsEnabled) {
                                    lastTickStep = step
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                if (tearProgress >= 0.72f) {
                                    onTornOpen()
                                }
                            },
                            onDragEnd = {
                                if (tearProgress < 0.72f) {
                                    tearProgress = 0f
                                    lastTickStep = 0
                                }
                            }
                        )
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.offset { IntOffset((tearProgress * 220f).roundToInt(), 0) }
                ) {
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.Black)
                    Text(
                        text = if (tearProgress > 0.1f) "KEEP SLIDING…" else "SLIDE TO TEAR OPEN",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CoralAccent,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "SONORA",
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White
                )
                Text(
                    text = "DAILY FIVE EDITION",
                    style = MaterialTheme.typography.labelLarge,
                    color = LavenderSecondary
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = todayText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.65f)
                )
            }
        }
    }
}

@Composable
private fun RevealCardView(
    item: DailyFiveItem,
    cardNumber: Int,
    totalCards: Int,
    isPlaying: Boolean,
    hapticsEnabled: Boolean,
    onFlickedOff: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val palette = rememberArtworkPalette(item.song.albumArtUri)

    val offsetX = remember(item.song.id) { Animatable(0f) }
    val offsetY = remember(item.song.id) { Animatable(0f) }
    val entranceScale = remember(item.song.id) { Animatable(0.82f) }

    LaunchedEffect(item.song.id) {
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CARD $cardNumber OF $totalCards",
            style = MaterialTheme.typography.labelLarge,
            color = CoralAccent
        )
        Spacer(Modifier.height(16.dp))

        Surface(
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .scale(entranceScale.value)
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .rotate(offsetX.value / 28f)
                .pointerInput(item.song.id) {
                    detectDragGestures(
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo(offsetY.value + dragAmount.y)
                            }
                        },
                        onDragEnd = {
                            val dist = abs(offsetX.value) + abs(offsetY.value)
                            if (dist > 220f) {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    val targetX = if (abs(offsetX.value) >= abs(offsetY.value)) {
                                        if (offsetX.value >= 0) 1400f else -1400f
                                    } else offsetX.value * 2f
                                    val targetY = if (abs(offsetY.value) > abs(offsetX.value)) {
                                        if (offsetY.value >= 0) 1600f else -1600f
                                    } else offsetY.value * 2f
                                    launch { offsetX.animateTo(targetX, tween(220)) }
                                    offsetY.animateTo(targetY, tween(220))
                                    onFlickedOff()
                                }
                            } else {
                                scope.launch {
                                    launch { offsetX.animateTo(0f, spring()) }
                                    offsetY.animateTo(0f, spring())
                                }
                            }
                        }
                    )
                }
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.primary.copy(alpha = 0.38f),
                                palette.background,
                                Color(0xFF14141B)
                            )
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ArtworkImage(
                    artUri = item.song.albumArtUri,
                    contentDescription = item.song.title,
                    cornerRadius = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    AnimatedWaveformBars(
                        isPlaying = isPlaying,
                        barColor = CoralAccent,
                        modifier = Modifier.size(width = 24.dp, height = 16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (item.isFreshPick) "FRESH FIND · ${item.song.genre}" else "ROTATION · ${item.song.genre}",
                        style = MaterialTheme.typography.labelSmall,
                        color = CoralAccent
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = item.song.title,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.song.artistName,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = item.reason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = LavenderSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            text = "Swipe card in any direction to flick to next",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun PackSummaryView(
    items: List<DailyFiveItem>,
    onPlayAll: () -> Unit,
    onExit: () -> Unit
) {
    val mood = computePackMood(items)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 42.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("TODAY'S MOOD", style = MaterialTheme.typography.labelLarge, color = CoralAccent)
            Spacer(Modifier.height(6.dp))
            Text(
                text = mood.first,
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = mood.second,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(items, key = { _, it -> it.song.id }) { idx, item ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF1D1C26),
                    modifier = Modifier.width(156.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("#${idx + 1}", style = MaterialTheme.typography.labelSmall, color = CoralAccent)
                        Spacer(Modifier.height(6.dp))
                        ArtworkImage(
                            artUri = item.song.albumArtUri,
                            contentDescription = item.song.title,
                            modifier = Modifier.size(132.dp),
                            cornerRadius = 14.dp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(item.song.title, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.song.artistName, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.68f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onExit,
                shape = CircleShape,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Text("Exit", color = Color.White)
            }
            Button(
                onClick = onPlayAll,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = CoralAccent),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(6.dp))
                Text("Play All", color = Color.Black)
            }
        }
    }
}

private fun computePackMood(items: List<DailyFiveItem>): Pair<String, String> {
    val topGenre = items.groupingBy { it.song.genre }.eachCount().maxByOrNull { it.value }?.key ?: "Eclectic"
    val hour = LocalTime.now().hour
    return when {
        hour >= 21 || hour < 5 -> "Midnight Velvet" to "Deep $topGenre tones tailored for late-night listening."
        hour in 5..10 -> "Golden Morning" to "A crisp $topGenre blend to ease into your day."
        items.count { it.isFreshPick } >= 2 -> "Curious Explorer" to "Familiar favorites paired with fresh $topGenre discoveries."
        else -> "Gallery Resonance" to "A balanced $topGenre mix pulled straight from your rotation."
    }
}
