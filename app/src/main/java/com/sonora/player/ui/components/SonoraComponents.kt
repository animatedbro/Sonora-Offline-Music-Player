package com.sonora.player.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import com.sonora.player.data.preferences.ProgressBarStyle
import java.io.File
import kotlin.math.PI
import kotlin.math.sin
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import androidx.compose.ui.platform.LocalContext
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.data.local.entity.SongEntity
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.sonora.player.data.preferences.MiniPlayerArch
import com.sonora.player.data.preferences.NowPlayingStyle
import com.sonora.player.data.preferences.SongRowStyle
import com.sonora.player.data.preferences.VisualizerStyle
import androidx.compose.ui.text.font.FontStyle
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.ui.util.rememberArtworkPalette
import com.sonora.player.ui.util.ShareHelper

@Composable
fun ArtworkImage(
    artUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
    decodeSizePx: Int = 256
) {
    val context = LocalContext.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.size(28.dp)
        )
        if (!artUri.isNullOrBlank()) {
            val request = remember(artUri, decodeSizePx) {
                ImageRequest.Builder(context)
                    .data(artUri)
                    .size(decodeSizePx)
                    .precision(Precision.INEXACT)
                    .allowRgb565(true)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .crossfade(false)
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun AnimatedWaveformBars(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barColor: Color = MaterialTheme.colorScheme.primary,
    barCount: Int = 5,
    visualizerStyle: VisualizerStyle = VisualizerStyle.DEFAULT
) {
    SonoraStyledVisualizer(
        isPlaying = isPlaying,
        style = visualizerStyle,
        barColor = barColor,
        barCount = barCount,
        modifier = modifier
    )
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary
        Canvas(modifier = Modifier.size(112.dp)) {
            drawCircle(
                brush = Brush.linearGradient(listOf(primary.copy(alpha = 0.22f), secondary.copy(alpha = 0.22f))),
                radius = size.minDimension / 2f
            )
            drawCircle(
                color = primary.copy(alpha = 0.45f),
                radius = size.minDimension / 3.4f
            )
            drawCircle(
                color = secondary.copy(alpha = 0.8f),
                radius = size.minDimension / 8f
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(18.dp))
            Surface(
                onClick = onAction,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
fun LoadingSkeletonList(count: Int = 6) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(count) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                )
                Spacer(Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.35f)
                            .height(11.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    playbackState: PlaybackUiState,
    onTogglePlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onOpenNowPlaying: () -> Unit,
    nowPlayingStyle: NowPlayingStyle = NowPlayingStyle.DEFAULT,
    progressBarStyle: ProgressBarStyle = ProgressBarStyle.NORMAL,
    miniPlayerArch: MiniPlayerArch = MiniPlayerArch.DEFAULT,
    visualizerStyle: VisualizerStyle = VisualizerStyle.DEFAULT,
    modifier: Modifier = Modifier
) {
    val song = playbackState.currentSong ?: return
    val haptic = LocalHapticFeedback.current
    val palette = rememberArtworkPalette(song.albumArtUri)
    val progress = if (playbackState.durationMs > 0) {
        (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    if (miniPlayerArch != MiniPlayerArch.DEFAULT) {
        when (miniPlayerArch) {
            MiniPlayerArch.FLOATING_VINYL_COIN -> {
                val coinAngle = if (playbackState.isPlaying) {
                    val spinTrans = rememberInfiniteTransition(label = "coinSpin")
                    spinTrans.animateFloat(0f, 360f, infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart), label = "coinA").value
                } else 0f
                Row(
                    modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Surface(
                        onClick = onOpenNowPlaying,
                        shape = CircleShape,
                        color = palette.primary.copy(alpha = 0.24f),
                        border = BorderStroke(2.dp, palette.primary)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            ArtworkImage(song.albumArtUri, song.title, modifier = Modifier.size(40.dp).rotate(if (playbackState.isPlaying) coinAngle else 0f), cornerRadius = 20.dp)
                            Spacer(Modifier.width(10.dp))
                            Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.width(140.dp))
                            IconButton(onClick = { onTogglePlayPause() }) {
                                Icon(if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null)
                            }
                        }
                    }
                }
                return
            }
            MiniPlayerArch.TAPE_DECK -> {
                val reelAngle = if (playbackState.isPlaying) {
                    val reelTrans = rememberInfiniteTransition(label = "reelSpin")
                    reelTrans.animateFloat(0f, 360f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart), label = "reelA").value
                } else 0f
                Surface(
                    onClick = onOpenNowPlaying,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row { Text("◉", color = MaterialTheme.colorScheme.primary, modifier = Modifier.rotate(if (playbackState.isPlaying) reelAngle else 0f)); Spacer(Modifier.width(4.dp)); Text("◉", color = MaterialTheme.colorScheme.secondary, modifier = Modifier.rotate(if (playbackState.isPlaying) reelAngle else 0f)) }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.titleMedium, fontFamily = FontFamily.Monospace, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${ShareHelper.formatDuration(playbackState.positionMs)} / ${ShareHelper.formatDuration(playbackState.durationMs)}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                        }
                        IconButton(onClick = onTogglePlayPause) { Icon(if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null) }
                        IconButton(onClick = onSkipNext) { Icon(Icons.Rounded.SkipNext, contentDescription = null) }
                    }
                }
                return
            }
            MiniPlayerArch.MINIMAL_LYRIC_TICKER -> {
                Surface(
                    onClick = onOpenNowPlaying,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkImage(song.albumArtUri, song.title, modifier = Modifier.size(34.dp), cornerRadius = 8.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("♪ ${song.title} — ${song.artistName}", style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        IconButton(onClick = onTogglePlayPause) { Icon(if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null) }
                    }
                }
                return
            }
            else -> Unit
        }
    }

    when (nowPlayingStyle) {
        NowPlayingStyle.DEFAULT -> {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clickable(onClick = onOpenNowPlaying),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 6.dp
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArtworkImage(
                            artUri = song.albumArtUri,
                            contentDescription = stringResource(R.string.cd_album_art),
                            modifier = Modifier.size(44.dp),
                            cornerRadius = 10.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artistName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (playbackState.isPlaying) {
                            AnimatedWaveformBars(
                                isPlaying = true,
                                modifier = Modifier
                                    .size(width = 22.dp, height = 16.dp)
                                    .padding(end = 4.dp)
                            )
                        }
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        }) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause)
                            )
                        }
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkipNext()
                        }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next))
                        }
                    }
                    SonoraProgressBar(
                        progress = progress,
                        style = progressBarStyle,
                        isPlaying = playbackState.isPlaying
                    )
                }
            }
        }

        NowPlayingStyle.BUBBLY_POP -> {
            // Pill-shaped colorful pop capsule with circular art & chunky play pill
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(onClick = onOpenNowPlaying),
                shape = CircleShape,
                color = palette.primary.copy(alpha = 0.24f),
                border = BorderStroke(2.dp, palette.primary.copy(alpha = 0.75f)),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtworkImage(
                        artUri = song.albumArtUri,
                        contentDescription = stringResource(R.string.cd_album_art),
                        modifier = Modifier.size(48.dp),
                        cornerRadius = 24.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            song.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "${song.artistName} · ${song.genre}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    AnimatedWaveformBars(
                        isPlaying = playbackState.isPlaying,
                        barColor = palette.primary,
                        barCount = 5,
                        visualizerStyle = visualizerStyle,
                        modifier = Modifier
                            .size(width = 26.dp, height = 18.dp)
                            .padding(end = 8.dp)
                    )
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        shape = CircleShape,
                        color = palette.primary,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = Color.Black
                            )
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipNext()
                    }) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next))
                    }
                }
            }
        }

        NowPlayingStyle.ARTISTIC_GALLERY -> {
            // Sleek editorial split-tone gallery bar with serif title & soft matte surface
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .clickable(onClick = onOpenNowPlaying),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArtworkImage(
                        artUri = song.albumArtUri,
                        contentDescription = stringResource(R.string.cd_album_art),
                        modifier = Modifier.size(44.dp),
                        cornerRadius = 22.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            song.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            song.artistName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)),
                        color = Color.Transparent,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSkipNext()
                    }) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next))
                    }
                }
            }
        }

        NowPlayingStyle.JAP_RNB -> {
            // Persona 3 Reload inspired slanted mini-player using the song artwork's own color scheme
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .clickable(onClick = onOpenNowPlaying),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
                color = palette.background.copy(alpha = 0.96f),
                border = BorderStroke(1.5.dp, palette.primary)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArtworkImage(
                            artUri = song.albumArtUri,
                            contentDescription = stringResource(R.string.cd_album_art),
                            modifier = Modifier.size(44.dp),
                            cornerRadius = 6.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                song.title.uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                song.artistName,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.secondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onTogglePlayPause()
                            },
                            shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 2.dp, bottomStart = 2.dp),
                            color = palette.primary,
                            modifier = Modifier.size(width = 44.dp, height = 36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = Color.Black
                                )
                            }
                        }
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSkipNext()
                        }) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = stringResource(R.string.cd_next), tint = palette.primary)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = palette.primary,
                        trackColor = palette.secondary.copy(alpha = 0.25f)
                    )
                }
            }
        }
    }
}

@Composable
fun SongRowItem(
    song: SongEntity,
    isPlayingCurrent: Boolean,
    isLiked: Boolean,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToQueue: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onHideSong: () -> Unit,
    onEditSong: (() -> Unit)? = null,
    songRowStyle: SongRowStyle = SongRowStyle.DEFAULT,
    trackIndex: Int = 0,
    showArtwork: Boolean = true,
    showDuration: Boolean = true,
    modifier: Modifier = Modifier,
    trailingExtra: (@Composable () -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val primary = MaterialTheme.colorScheme.primary
    val durationSuffix = if (showDuration) " · ${ShareHelper.formatDuration(song.durationMs)}" else ""

    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            when (songRowStyle) {
                SongRowStyle.NEWSPAPER_ZINE -> {
                    Text(
                        text = "%02d".format(trackIndex + 1),
                        style = MaterialTheme.typography.headlineMedium,
                        fontFamily = FontFamily.Serif,
                        color = if (isPlayingCurrent) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.width(42.dp)
                    )
                }
                SongRowStyle.VINYL_SLEEVE_STRIP -> {
                    if (showArtwork) {
                        ArtworkImage(
                            artUri = song.albumArtUri,
                            contentDescription = song.title,
                            modifier = Modifier.size(50.dp),
                            cornerRadius = 25.dp
                        )
                        Spacer(Modifier.width(14.dp))
                    }
                }
                SongRowStyle.SLANTED_ARCADE -> {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .height(42.dp)
                            .background(if (isPlayingCurrent) primary else MaterialTheme.colorScheme.secondary)
                    )
                    Spacer(Modifier.width(10.dp))
                    if (showArtwork) {
                        ArtworkImage(song.albumArtUri, song.title, modifier = Modifier.size(46.dp), cornerRadius = 6.dp)
                        Spacer(Modifier.width(12.dp))
                    }
                }
                else -> {
                    if (showArtwork) {
                        ArtworkImage(
                            artUri = song.albumArtUri,
                            contentDescription = song.title,
                            modifier = Modifier.size(52.dp),
                            cornerRadius = 12.dp
                        )
                        Spacer(Modifier.width(14.dp))
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (songRowStyle == SongRowStyle.SLANTED_ARCADE) song.title.uppercase() else song.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (songRowStyle == SongRowStyle.NEWSPAPER_ZINE || songRowStyle == SongRowStyle.SLANTED_ARCADE) FontWeight.Bold else FontWeight.Medium,
                    color = if (isPlayingCurrent) primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${song.artistName}$durationSuffix",
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = if (songRowStyle == SongRowStyle.NEWSPAPER_ZINE) FontStyle.Italic else FontStyle.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            trailingExtra?.invoke()
            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_like),
                    tint = if (isLiked) primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "More options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(text = { Text("Play next") }, onClick = { menuExpanded = false; onPlayNext() })
                    DropdownMenuItem(text = { Text("Add to queue") }, onClick = { menuExpanded = false; onAddToQueue() })
                    DropdownMenuItem(text = { Text("Add to playlist") }, onClick = { menuExpanded = false; onAddToPlaylist() })
                    if (onEditSong != null) {
                        DropdownMenuItem(text = { Text("Edit info") }, onClick = { menuExpanded = false; onEditSong() })
                    }
                    DropdownMenuItem(text = { Text("Hide song") }, onClick = { menuExpanded = false; onHideSong() })
                }
            }
        }
    }

    if (songRowStyle == SongRowStyle.POP_STICKER_CARDS) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, if (isPlayingCurrent) primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
            modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            rowContent()
        }
    } else {
        Box(modifier = modifier) {
            rowContent()
        }
    }
}

@Composable
fun AddToPlaylistDialog(
    playlists: List<PlaylistEntity>,
    onSelectPlaylist: (Long) -> Unit,
    onCreateNew: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }

    if (showCreate) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("New playlist") },
            text = {
                androidx.compose.material3.OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Playlist name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newName.isNotBlank()) onCreateNew(newName)
                        onDismiss()
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Add to playlist") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (playlists.isEmpty()) {
                        Text("No playlists yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        playlists.forEach { pl ->
                            Surface(
                                onClick = {
                                    onSelectPlaylist(pl.id)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = pl.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCreate = true }) { Text("New playlist") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}


@Composable
fun SonoraProgressBar(
    progress: Float,
    style: ProgressBarStyle,
    isPlaying: Boolean,
    onSeekFraction: ((Float) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)

    val wavePhase = if (isPlaying && style == ProgressBarStyle.WAVY) {
        val phaseTransition = rememberInfiniteTransition(label = "wavePhase")
        phaseTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wavePhaseVal"
        ).value
    } else 0f

    val strokePx = when (style) {
        ProgressBarStyle.THIN -> 4f
        ProgressBarStyle.THICK -> 16f
        ProgressBarStyle.ROUNDED -> 12f
        ProgressBarStyle.WAVY -> 8f
        ProgressBarStyle.GRADIENT -> 10f
        ProgressBarStyle.NORMAL -> 8f
    }

    val touchModifier = if (onSeekFraction != null) {
        modifier
            .height(28.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onSeekFraction((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            }
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    onSeekFraction((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
                }
            }
    } else {
        modifier.height(6.dp)
    }

    Canvas(modifier = touchModifier.fillMaxWidth()) {
        val cy = size.height / 2f
        val activeEnd = size.width * clamped
        val cap = if (style == ProgressBarStyle.NORMAL) StrokeCap.Butt else StrokeCap.Round

        // Background track
        drawLine(
            color = trackColor,
            start = Offset(0f, cy),
            end = Offset(size.width, cy),
            strokeWidth = strokePx,
            cap = cap
        )

        if (activeEnd <= 1f) return@Canvas

        if (style == ProgressBarStyle.WAVY) {
            val path = Path()
            val amp = if (isPlaying) 6f else 2f
            val freq = 0.055f
            val step = 4f
            path.moveTo(0f, cy + amp * sin(wavePhase))
            var x = step
            while (x <= activeEnd) {
                val y = cy + amp * sin(x * freq + wavePhase)
                path.lineTo(x, y)
                x += step
            }
            drawPath(
                path = path,
                brush = Brush.horizontalGradient(listOf(primary, secondary)),
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        } else if (style == ProgressBarStyle.GRADIENT) {
            drawLine(
                brush = Brush.horizontalGradient(listOf(primary, secondary)),
                start = Offset(0f, cy),
                end = Offset(activeEnd, cy),
                strokeWidth = strokePx,
                cap = StrokeCap.Round
            )
        } else {
            drawLine(
                color = primary,
                start = Offset(0f, cy),
                end = Offset(activeEnd, cy),
                strokeWidth = strokePx,
                cap = cap
            )
        }

        if (onSeekFraction != null) {
            drawCircle(
                color = primary,
                radius = (strokePx * 0.9f).coerceAtLeast(10f),
                center = Offset(activeEnd, cy)
            )
        }
    }
}


@Composable
fun AlphabetFastScroller(
    items: List<String>,
    onScrollToIndex: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val alphabet = remember { ('A'..'Z').toList() }
    val haptic = LocalHapticFeedback.current
    var activeLetter by remember { mutableStateOf<Char?>(null) }
    var columnHeightPx by remember { mutableStateOf(1) }

    fun jumpToY(y: Float) {
        val frac = (y / columnHeightPx.toFloat()).coerceIn(0f, 0.999f)
        val letterIdx = (frac * alphabet.size).toInt().coerceIn(0, alphabet.lastIndex)
        val letter = alphabet[letterIdx]
        if (activeLetter != letter) {
            activeLetter = letter
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        val exactIdx = items.indexOfFirst { it.trimStart().startsWith(letter, ignoreCase = true) }
        val targetIdx = if (exactIdx >= 0) {
            exactIdx
        } else {
            // Find nearest following letter if exact letter has no entries
            items.indexOfFirst {
                val c = it.trimStart().firstOrNull()?.uppercaseChar() ?: 'Z'
                c >= letter
            }.let { if (it >= 0) it else (items.lastIndex).coerceAtLeast(0) }
        }
        if (targetIdx in items.indices) {
            onScrollToIndex(targetIdx)
        }
    }

    Row(
        modifier = modifier.fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        activeLetter?.let { ch ->
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = ch.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(26.dp)
                .padding(vertical = 8.dp)
                .onSizeChanged { columnHeightPx = it.height.coerceAtLeast(1) }
                .pointerInput(items) {
                    detectTapGestures { offset ->
                        jumpToY(offset.y)
                        activeLetter = null
                    }
                }
                .pointerInput(items) {
                    detectVerticalDragGestures(
                        onDragStart = { offset -> jumpToY(offset.y) },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            jumpToY(change.position.y)
                        },
                        onDragEnd = { activeLetter = null },
                        onDragCancel = { activeLetter = null }
                    )
                },
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            alphabet.forEach { letter ->
                val isActive = activeLetter == letter
                Text(
                    text = letter.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun EditSongMetadataDialog(
    song: SongEntity,
    onSave: (String, String, String, String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var title by remember(song.id) { mutableStateOf(song.title) }
    var artist by remember(song.id) { mutableStateOf(song.artistName) }
    var album by remember(song.id) { mutableStateOf(song.albumName) }
    var genre by remember(song.id) { mutableStateOf(song.genre) }
    var customArtUri by remember(song.id) { mutableStateOf(song.albumArtUri) }

    val artPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val dir = File(context.filesDir, "custom_art").apply { mkdirs() }
                val dest = File(dir, "song_${song.id}_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                customArtUri = dest.toURI().toString()
            }
        }
    }

    val palette = rememberArtworkPalette(customArtUri)

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                palette.primary.copy(alpha = 0.34f),
                                palette.secondary.copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ArtworkImage(
                        artUri = customArtUri,
                        contentDescription = song.title,
                        modifier = Modifier.size(64.dp),
                        cornerRadius = 14.dp
                    )
                    Spacer(Modifier.size(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Edit Track Info", style = MaterialTheme.typography.headlineMedium)
                        TextButton(
                            onClick = { artPicker.launch(arrayOf("image/*")) },
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text("Change artwork")
                        }
                    }
                }

                androidx.compose.material3.OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Song name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.material3.OutlinedTextField(
                    value = artist,
                    onValueChange = { artist = it },
                    label = { Text("Artist name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.material3.OutlinedTextField(
                    value = album,
                    onValueChange = { album = it },
                    label = { Text("Album name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                androidx.compose.material3.OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(Modifier.size(8.dp))
                    androidx.compose.material3.Button(
                        onClick = { onSave(title, artist, album, genre, customArtUri) }
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
