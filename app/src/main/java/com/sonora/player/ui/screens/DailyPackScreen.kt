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
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.platform.LocalContext
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.util.CharacterPortraitImage
import com.sonora.player.ui.util.PortraitCatalog
import java.time.LocalDate
import com.sonora.player.ui.components.AnimatedWaveformBars
import com.sonora.player.ui.components.ArtworkImage
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val P5Black = Color(0xFF09090B)
private val P5Crimson = Color(0xFFE60012)
private val P5CrimsonBright = Color(0xFFFF1E34)
private val P5Gold = Color(0xFFFFD600)
private val P5White = Color(0xFFFAFAFA)

private fun p5SlantShape(skewPx: Float = 26f) = GenericShape { size, _ ->
    val s = skewPx.coerceAtMost(size.width * 0.2f)
    moveTo(s, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width - s, size.height)
    lineTo(0f, size.height)
    close()
}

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
    val dailyFive by viewModel.dailyPack.collectAsState()
    val context = LocalContext.current
    val todayKey = remember { LocalDate.now().toString() }
    val packPortraits = remember(todayKey) { PortraitCatalog.dailyPackPortraits(context, todayKey, 5) }
    val playbackState by viewModel.playbackState.collectAsState()
    val prefs by viewModel.preferences.collectAsState()
    val haptic = LocalHapticFeedback.current

    var stage by remember { mutableStateOf(PackStage.SEALED) }
    var cardIndex by remember { mutableIntStateOf(0) }

    // Animated P5 Showtime starburst & crimson diagonal slash background
    val showtimeAnim = rememberInfiniteTransition(label = "p5ShowtimeBg")
    val rayAngle by showtimeAnim.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "p5RaySpin"
    )
    val slashSweep by showtimeAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "p5Slash"
    )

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
                Brush.verticalGradient(listOf(P5Black, Color(0xFF1A0407), P5Black))
            )
    ) {
        // Persona 5 Showtime radiating starburst & dynamic crimson diagonal slashes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.48f
            val radius = size.maxDimension * 0.9f
            val rayCount = 12
            for (i in 0 until rayCount) {
                val a1 = Math.toRadians((rayAngle + i * (360f / rayCount)).toDouble())
                val a2 = Math.toRadians((rayAngle + i * (360f / rayCount) + 12f).toDouble())
                val path = Path().apply {
                    moveTo(cx, cy)
                    lineTo((cx + radius * cos(a1)).toFloat(), (cy + radius * sin(a1)).toFloat())
                    lineTo((cx + radius * cos(a2)).toFloat(), (cy + radius * sin(a2)).toFloat())
                    close()
                }
                drawPath(path, color = P5Crimson.copy(alpha = if (i % 2 == 0) 0.16f else 0.06f))
            }

            val shift = slashSweep * 70f
            val slash = Path().apply {
                moveTo(0f, size.height * 0.72f - shift)
                lineTo(size.width, size.height * 0.54f + shift)
                lineTo(size.width, size.height * 0.64f + shift)
                lineTo(0f, size.height * 0.82f - shift)
                close()
            }
            drawPath(slash, color = P5CrimsonBright.copy(alpha = 0.25f))
        }

        // Top-right skewed Skip button
        Surface(
            onClick = {
                viewModel.markTodayPackOpened()
                onFinishToHome()
            },
            shape = p5SlantShape(18f),
            color = P5White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(20.dp)
                .graphicsLayer { rotationZ = -2f }
        ) {
            Text(
                "SKIP >>",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = P5Black,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        if (dailyFive.isEmpty()) {
            LaunchedEffect(Unit) {
                viewModel.markTodayPackOpened()
                onFinishToHome()
            }
            return@Box
        }

        Box(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            AnimatedContent(
                targetState = stage,
                modifier = Modifier.fillMaxSize(),
                label = "p5PackStage"
            ) { currentStage ->
                when (currentStage) {
                    PackStage.SEALED -> {
                        SealedShowtimePackView(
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
                            ShowtimeRevealCardView(
                                item = item,
                                cardNumber = cardIndex + 1,
                                totalCards = dailyFive.size,
                                portraitUri = packPortraits.getOrNull(cardIndex),
                                reactionText = PortraitCatalog.packReaction(cardIndex, item.isFreshPick, item.song.genre, todayKey),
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
                        ShowtimeSummaryView(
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
}

@Composable
private fun SealedShowtimePackView(
    hapticsEnabled: Boolean,
    onTornOpen: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var tearProgress by remember { mutableFloatStateOf(0f) }
    var lastTickStep by remember { mutableIntStateOf(0) }
    val pulse = rememberInfiniteTransition(label = "p5CallingCard")
    val cardTilt by pulse.animateFloat(
        initialValue = -2.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "p5CardTilt"
    )
    val todayText = LocalDate.now().format(DateTimeFormatter.ofPattern("MMM d, yyyy"))

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = P5Crimson,
            shape = p5SlantShape(22f),
            modifier = Modifier.graphicsLayer { rotationZ = -2f }
        ) {
            Text(
                text = "IT'S SHOWTIME!",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = P5White,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "DAILY FIVE CALLING CARD",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = P5White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(26.dp))

        // P5R Calling-Card Foil Packet
        Box(
            modifier = Modifier
                .fillMaxWidth(0.80f)
                .aspectRatio(0.68f)
                .graphicsLayer { rotationZ = cardTilt }
        ) {
            // Crimson offset shadow slab
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(x = 10.dp, y = 10.dp)
                    .background(P5Crimson, RoundedCornerShape(14.dp))
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = P5Black,
                border = BorderStroke(3.dp, P5White),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Tear Strip across the top
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.horizontalGradient(listOf(P5Crimson, P5Gold))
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
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = P5Black)
                            Text(
                                text = if (tearProgress > 0.1f) "UNLEASHING…" else "SLIDE FOR SHOWTIME",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Black,
                                color = P5Black
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = P5Gold, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(14.dp))
                        Surface(color = P5White, shape = p5SlantShape(16f)) {
                            Text(
                                text = "SONORA",
                                style = MaterialTheme.typography.displayMedium,
                                fontWeight = FontWeight.Black,
                                color = P5Black,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "TAKE YOUR TRACKS",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black,
                            color = P5CrimsonBright
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = todayText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = P5White.copy(alpha = 0.72f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowtimeRevealCardView(
    item: DailyFiveItem,
    cardNumber: Int,
    totalCards: Int,
    portraitUri: String?,
    reactionText: String,
    isPlaying: Boolean,
    hapticsEnabled: Boolean,
    onFlickedOff: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val offsetX = remember(item.song.id) { Animatable(-600f) }
    val offsetY = remember(item.song.id) { Animatable(0f) }
    val entranceScale = remember(item.song.id) { Animatable(0.76f) }

    // Snappy P5 Showtime slam-in entrance
    LaunchedEffect(item.song.id) {
        launch {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        }
        entranceScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = P5Gold,
            shape = p5SlantShape(18f),
            modifier = Modifier.graphicsLayer { rotationZ = -2f }
        ) {
            Text(
                text = "SHOWTIME // $cardNumber OF $totalCards",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Black,
                color = P5Black,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .scale(entranceScale.value)
                .offset { IntOffset(offsetX.value.roundToInt(), offsetY.value.roundToInt()) }
                .rotate(-2f + offsetX.value / 26f)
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
                            if (dist > 200f) {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                scope.launch {
                                    val targetX = if (abs(offsetX.value) >= abs(offsetY.value)) {
                                        if (offsetX.value >= 0) 1400f else -1400f
                                    } else offsetX.value * 2f
                                    val targetY = if (abs(offsetY.value) > abs(offsetX.value)) {
                                        if (offsetY.value >= 0) 1600f else -1600f
                                    } else offsetY.value * 2f
                                    launch { offsetX.animateTo(targetX, tween(190)) }
                                    offsetY.animateTo(targetY, tween(190))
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
            // Bold crimson offset slab
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 10.dp, y = 10.dp)
                    .background(P5Crimson, RoundedCornerShape(12.dp))
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = P5Black,
                border = BorderStroke(3.dp, P5White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    ) {
                        ArtworkImage(
                            artUri = item.song.albumArtUri,
                            contentDescription = item.song.title,
                            cornerRadius = 6.dp,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (!portraitUri.isNullOrBlank()) {
                            val charOffset = remember(item.song.id) { Animatable(140f) }
                            LaunchedEffect(item.song.id) {
                                charOffset.animateTo(
                                    0f,
                                    spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                            CharacterPortraitImage(
                                assetUri = portraitUri,
                                contentDescription = "Character reaction",
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(144.dp)
                                    .offset { IntOffset(charOffset.value.roundToInt(), 0) }
                            )
                            Surface(
                                color = P5Gold,
                                shape = p5SlantShape(14f),
                                border = BorderStroke(2.dp, P5Black),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .graphicsLayer { rotationZ = -3f }
                            ) {
                                Text(
                                    text = reactionText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = P5Black,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        AnimatedWaveformBars(
                            isPlaying = isPlaying,
                            barColor = P5Gold,
                            modifier = Modifier.size(width = 24.dp, height = 16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (item.isFreshPick) "FRESH PICK · ${item.song.genre.uppercase()}" else "ROTATION · ${item.song.genre.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = P5Gold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Surface(color = P5White, shape = p5SlantShape(14f)) {
                        Text(
                            text = item.song.title.uppercase(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = P5Black,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = item.song.artistName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = P5CrimsonBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = item.reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = P5White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text(
            text = "FLICK CARD IN ANY DIRECTION",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Black,
            color = P5White.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun ShowtimeSummaryView(
    items: List<DailyFiveItem>,
    onPlayAll: () -> Unit,
    onExit: () -> Unit
) {
    val mood = computePackMood(items)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                color = P5Crimson,
                shape = p5SlantShape(18f),
                modifier = Modifier.graphicsLayer { rotationZ = -2f }
            ) {
                Text(
                    "ALL-OUT SHOWTIME MOOD",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = P5White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Surface(color = P5White, shape = p5SlantShape(18f)) {
                Text(
                    text = mood.first.uppercase(),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                    color = P5Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = mood.second,
                style = MaterialTheme.typography.bodyLarge,
                color = P5White.copy(alpha = 0.85f),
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
                    shape = RoundedCornerShape(10.dp),
                    color = P5Black,
                    border = BorderStroke(2.dp, P5White),
                    modifier = Modifier.width(158.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("0${idx + 1}", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, color = P5Gold)
                        Spacer(Modifier.height(6.dp))
                        ArtworkImage(
                            artUri = item.song.albumArtUri,
                            contentDescription = item.song.title,
                            modifier = Modifier.size(134.dp),
                            cornerRadius = 6.dp
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(item.song.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = P5White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.song.artistName, style = MaterialTheme.typography.bodyMedium, color = P5CrimsonBright, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
            Surface(
                onClick = onExit,
                shape = p5SlantShape(18f),
                color = P5Black,
                border = BorderStroke(2.dp, P5White),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("EXIT", fontWeight = FontWeight.Black, color = P5White)
                }
            }
            Surface(
                onClick = onPlayAll,
                shape = p5SlantShape(18f),
                color = P5Crimson,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = P5White)
                    Spacer(Modifier.width(6.dp))
                    Text("PLAY ALL", fontWeight = FontWeight.Black, color = P5White)
                }
            }
        }
    }
}

private fun computePackMood(items: List<DailyFiveItem>): Pair<String, String> {
    val topGenre = items.groupingBy { it.song.genre }.eachCount().maxByOrNull { it.value }?.key ?: "Eclectic"
    val hour = LocalTime.now().hour
    return when {
        hour >= 21 || hour < 5 -> "Midnight Phantom" to "Deep $topGenre tones tailored for late-night listening."
        hour in 5..10 -> "Golden Dawn" to "A crisp $topGenre blend to launch your day."
        items.count { it.isFreshPick } >= 2 -> "Wildcard Explorer" to "Familiar favorites paired with fresh $topGenre discoveries."
        else -> "Velvet Showtime" to "A bold $topGenre mix pulled straight from your rotation."
    }
}
