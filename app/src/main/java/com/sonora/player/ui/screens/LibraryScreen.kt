package com.sonora.player.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.ui.components.AlphabetFastScroller
import kotlinx.coroutines.launch
import java.io.File
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import com.sonora.player.data.preferences.HoldToBrowseStyle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.sonora.player.ui.util.rememberArtworkPalette
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.repository.SmartPlaylistType
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.ui.components.SongRowItem

private val playlistGradients = listOf(
    listOf(Color(0xFFFF8A73), Color(0xFF9B8CFF)),
    listOf(Color(0xFF77C9A4), Color(0xFF5D8BF4)),
    listOf(Color(0xFFF3A6B8), Color(0xFFFFD6A5)),
    listOf(Color(0xFF9B8CFF), Color(0xFFF3A6B8)),
    listOf(Color(0xFF81B29A), Color(0xFFF2CC8F)),
    listOf(Color(0xFFFF9A8B), Color(0xFFFF6A88))
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun LibraryScreen(
    viewModel: SonoraMainViewModel,
    onOpenSearch: () -> Unit,
    onOpenPlaylist: (Long) -> Unit,
    onOpenSmartPlaylist: (SmartPlaylistType) -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenArtist: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Playlists", "Liked", "Albums", "Artists")

    val playlists by viewModel.playlists.collectAsState()
    val likedSongs by viewModel.likedSongs.collectAsState()
    val albums by viewModel.albums.collectAsState()
    val artists by viewModel.artists.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showCreatePlaylist by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }

    val sortedAlbums = remember(albums) { albums.sortedBy { it.title.lowercase() } }
    val sortedArtists = remember(artists) { artists.sortedBy { it.name.lowercase() } }
    val albumGridState = rememberLazyGridState()
    val artistListState = rememberLazyListState()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(R.string.nav_library), style = MaterialTheme.typography.headlineLarge) },
            actions = {
                if (selectedTab == 0) {
                    IconButton(onClick = { showCreatePlaylist = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create playlist")
                    }
                }
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search))
                }
            }
        )

        SecondaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 120.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text("Smart Mixes", style = MaterialTheme.typography.headlineMedium)
                    }
                    items(SmartPlaylistType.entries) { smart ->
                        Surface(
                            onClick = { onOpenSmartPlaylist(smart) },
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text(smart.title, style = MaterialTheme.typography.titleMedium)
                                    Text(smart.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(8.dp))
                        Text("Your Playlists", style = MaterialTheme.typography.headlineMedium)
                    }

                    if (playlists.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No playlists yet",
                                subtitle = "Tap + above to design a custom bubbly playlist."
                            )
                        }
                    } else {
                        items(playlists, key = { it.id }) { pl ->
                            val grad = playlistGradients[pl.gradientIndex.coerceIn(playlistGradients.indices)]
                            val plSongs by viewModel.observePlaylistSongs(pl.id).collectAsState(initial = emptyList())
                            val collageArts = plSongs.mapNotNull { it.albumArtUri }.distinct().take(4)

                            Surface(
                                shape = RoundedCornerShape(28.dp),
                                tonalElevation = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(28.dp))
                                    .combinedClickable(
                                        onClick = { onOpenPlaylist(pl.id) },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            editingPlaylist = pl
                                        }
                                    )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(Brush.linearGradient(grad.map { it.copy(alpha = 0.34f) }))
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (!pl.useCollageCover && !pl.coverArtUri.isNullOrBlank()) {
                                        ArtworkImage(pl.coverArtUri, pl.name, modifier = Modifier.size(64.dp), cornerRadius = 16.dp)
                                    } else {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                ArtworkImage(collageArts.getOrNull(0), pl.name, modifier = Modifier.size(30.dp), cornerRadius = 8.dp)
                                                ArtworkImage(collageArts.getOrNull(1) ?: collageArts.getOrNull(0), pl.name, modifier = Modifier.size(30.dp), cornerRadius = 8.dp)
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                                ArtworkImage(collageArts.getOrNull(2) ?: collageArts.getOrNull(0), pl.name, modifier = Modifier.size(30.dp), cornerRadius = 8.dp)
                                                ArtworkImage(collageArts.getOrNull(3) ?: collageArts.getOrNull(1) ?: collageArts.getOrNull(0), pl.name, modifier = Modifier.size(30.dp), cornerRadius = 8.dp)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pl.name, style = MaterialTheme.typography.titleLarge, fontFamily = FontFamily.Serif)
                                        if (pl.description.isNotBlank()) {
                                            Text(pl.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        } else {
                                            Text("${plSongs.size} songs · Hold to customize", style = MaterialTheme.typography.bodyMedium, color = grad[0])
                                        }
                                    }
                                    IconButton(onClick = { viewModel.deletePlaylist(pl.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete playlist")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                if (likedSongs.isEmpty()) {
                    EmptyStateView(
                        title = "No liked songs yet",
                        subtitle = "Tap the heart on any track to keep it close.",
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                        itemsIndexed(likedSongs, key = { _, s -> s.id }) { idx, song ->
                            SongRowItem(
                                song = song,
                                isPlayingCurrent = playbackState.currentSong?.id == song.id,
                                isLiked = true,
                                onClick = { viewModel.playbackController.playSongs(likedSongs, idx, PlaybackSource.PLAYLIST) },
                                onToggleLike = { viewModel.toggleLike(song.id) },
                                onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                                onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                                onAddToPlaylist = {},
                                onHideSong = { viewModel.hideSong(song.id) }
                            )
                        }
                    }
                }
            }
            2 -> {
                // Albums: Tap = Play album, Hold = Expand, plus A-Z Fast Scroller
                Box(modifier = Modifier.weight(1f)) {
                    LazyVerticalGrid(
                        state = albumGridState,
                        columns = GridCells.Adaptive(146.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 34.dp, top = 16.dp, bottom = 120.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(sortedAlbums, key = { it.id }) { album ->
                            val albumSongs by viewModel.observeSongsByAlbum(album.id).collectAsState(initial = emptyList())
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .combinedClickable(
                                        onClick = {
                                            if (albumSongs.isNotEmpty()) {
                                                viewModel.playbackController.playSongs(albumSongs, 0, PlaybackSource.QUEUE)
                                            }
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onOpenAlbum(album.id)
                                        }
                                    )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    ArtworkImage(
                                        artUri = album.artUri,
                                        contentDescription = album.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f),
                                        cornerRadius = 12.dp
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(album.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${album.artistName} · ${album.songCount}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    AlphabetFastScroller(
                        items = sortedAlbums.map { it.title },
                        onScrollToIndex = { idx -> scope.launch { albumGridState.scrollToItem(idx) } },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }
            3 -> {
                // Artists: Tap = Play, Hold = Expand, plus A-Z Fast Scroller
                Box(modifier = Modifier.weight(1f)) {
                    LazyColumn(
                        state = artistListState,
                        contentPadding = PaddingValues(end = 30.dp, bottom = 120.dp)
                    ) {
                        items(sortedArtists, key = { it.name }) { artist ->
                            val artistSongs by viewModel.observeSongsByArtist(artist.name).collectAsState(initial = emptyList())
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = {
                                            if (artistSongs.isNotEmpty()) {
                                                viewModel.playbackController.playSongs(artistSongs, 0, PlaybackSource.QUEUE)
                                            }
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onOpenArtist(artist.name)
                                        }
                                    )
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artist.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${artist.songCount} songs · ${artist.albumCount} albums · Hold to browse", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play artist")
                            }
                        }
                    }
                    AlphabetFastScroller(
                        items = sortedArtists.map { it.name },
                        onScrollToIndex = { idx -> scope.launch { artistListState.scrollToItem(idx) } },
                        modifier = Modifier.align(Alignment.CenterEnd)
                    )
                }
            }
        }
    }

    if (showCreatePlaylist) {
        PlaylistCustomizerDialog(
            existing = null,
            onSave = { name, desc, artUri, gradIdx, useCollage ->
                viewModel.createCustomPlaylist(name, desc, artUri, gradIdx, useCollage)
                showCreatePlaylist = false
            },
            onDismiss = { showCreatePlaylist = false }
        )
    }

    editingPlaylist?.let { pl ->
        PlaylistCustomizerDialog(
            existing = pl,
            onSave = { name, desc, artUri, gradIdx, useCollage ->
                viewModel.updatePlaylistCustomization(pl.id, name, desc, artUri, gradIdx, useCollage)
                editingPlaylist = null
            },
            onDismiss = { editingPlaylist = null }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaylistCustomizerDialog(
    existing: PlaylistEntity?,
    onSave: (String, String, String?, Int, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var description by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var gradIdx by remember(existing?.id) { mutableStateOf(existing?.gradientIndex ?: 0) }
    var useCollage by remember(existing?.id) { mutableStateOf(existing?.useCollageCover ?: true) }
    var customArtUri by remember(existing?.id) { mutableStateOf(existing?.coverArtUri) }

    val artPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val dir = File(context.filesDir, "playlist_art").apply { mkdirs() }
                val dest = File(dir, "pl_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                customArtUri = dest.toURI().toString()
                useCollage = false
            }
        }
    }

    val grad = playlistGradients[gradIdx.coerceIn(playlistGradients.indices)]

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(grad[0].copy(alpha = 0.34f), grad[1].copy(alpha = 0.20f), MaterialTheme.colorScheme.surface)))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (existing == null) "Design Playlist" else "Customize Playlist",
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = FontFamily.Serif
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Playlist name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Vibe / description (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())

                Text("Bubbly Pop Gradient", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    playlistGradients.forEachIndexed { idx, colors ->
                        Surface(
                            onClick = { gradIdx = idx },
                            shape = CircleShape,
                            border = if (gradIdx == idx) BorderStroke(2.5.dp, Color.White) else null,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(colors)))
                        }
                    }
                }

                Text("Cover Artwork", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { useCollage = true }, shape = CircleShape) {
                        Text(if (useCollage) "✓ 4-Art Collage" else "4-Art Collage")
                    }
                    FilledTonalButton(onClick = { artPicker.launch(arrayOf("image/*")) }, shape = CircleShape) {
                        Text(if (!useCollage && customArtUri != null) "✓ Custom Art" else "Pick Image")
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                onSave(name, description, customArtUri, gradIdx, useCollage)
                            }
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = grad[0])
                    ) {
                        Text(if (existing == null) "Create" else "Save", color = Color.Black)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumDetailScreen(
    viewModel: SonoraMainViewModel,
    albumId: Long,
    onBack: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()
    val albums by viewModel.albums.collectAsState()
    val album = albums.firstOrNull { it.id == albumId }
    val songs by viewModel.observeSongsByAlbum(albumId).collectAsState(initial = emptyList())
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val artUri = album?.artUri ?: songs.firstOrNull()?.albumArtUri
    val palette = rememberArtworkPalette(artUri)
    val isRedesign = prefs.holdToBrowseStyle == HoldToBrowseStyle.REDESIGN

    val orbAnim = rememberInfiniteTransition(label = "albumOrbs")
    val drift by orbAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Reverse),
        label = "albumDrift"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.primary.copy(alpha = 0.44f),
                        palette.secondary.copy(alpha = 0.24f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        if (prefs.holdToBrowseStyle == HoldToBrowseStyle.NEON_WAVE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val horizonY = size.height * 0.34f
                for (i in 0..7) {
                    val y = horizonY * (i / 7f)
                    drawLine(palette.primary.copy(alpha = 0.25f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                }
                for (i in 0..6) {
                    val x = size.width * (i / 6f)
                    drawLine(palette.secondary.copy(alpha = 0.20f), Offset(x, 0f), Offset(x, horizonY), strokeWidth = 2f)
                }
            }
        } else if (isRedesign) {
            // Subtle floating glowing bokeh orbs in the album's own color scheme
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = palette.primary.copy(alpha = 0.22f),
                    radius = size.width * 0.40f,
                    center = Offset(size.width * (0.20f + drift * 0.12f), size.height * 0.18f)
                )
                drawCircle(
                    color = palette.secondary.copy(alpha = 0.20f),
                    radius = size.width * 0.34f,
                    center = Offset(size.width * (0.85f - drift * 0.10f), size.height * 0.36f)
                )
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(album?.title ?: "Album", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            if (prefs.holdToBrowseStyle == HoldToBrowseStyle.EDITORIAL_POSTER) {
                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkImage(artUri = artUri, contentDescription = album?.title ?: "Album", modifier = Modifier.size(104.dp), cornerRadius = 2.dp)
                        Spacer(Modifier.width(18.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ARCHIVAL EDITION", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                            Spacer(Modifier.height(4.dp))
                            Text(album?.title ?: "Album", style = MaterialTheme.typography.headlineLarge, fontFamily = FontFamily.Serif, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(album?.artistName ?: "", style = MaterialTheme.typography.bodyLarge, fontFamily = FontFamily.Serif)
                        }
                    }
                }
            } else if (isRedesign || prefs.holdToBrowseStyle == HoldToBrowseStyle.NEON_WAVE) {
                // Bubbly Vinyl-Sleeve Bubble Hero
                Surface(
                    shape = RoundedCornerShape(34.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.45f)),
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    listOf(palette.primary.copy(alpha = 0.28f), palette.secondary.copy(alpha = 0.18f))
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ArtworkImage(
                            artUri = artUri,
                            contentDescription = album?.title ?: "Album",
                            modifier = Modifier.size(138.dp),
                            cornerRadius = 28.dp
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            album?.title ?: songs.firstOrNull()?.albumName ?: "Album",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            album?.artistName ?: songs.firstOrNull()?.artistName ?: "",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = palette.primary.copy(alpha = 0.24f)) {
                                Text("${songs.size} tracks", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                            }
                            if ((album?.year ?: 0) > 0) {
                                Surface(shape = CircleShape, color = palette.secondary.copy(alpha = 0.24f)) {
                                    Text("${album?.year}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
                                }
                            }
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        ArtworkImage(artUri = artUri, contentDescription = album?.title ?: "Album", modifier = Modifier.size(92.dp), cornerRadius = 18.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(album?.title ?: "Album", style = MaterialTheme.typography.headlineMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(album?.artistName ?: "", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${songs.size} tracks", style = MaterialTheme.typography.bodyMedium, color = palette.primary)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs, 0, PlaybackSource.QUEUE) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(6.dp))
                    Text("Play Album", color = Color.Black)
                }
                FilledTonalButton(
                    onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs.shuffled(), 0, PlaybackSource.QUEUE) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Shuffle")
                }
            }

            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                itemsIndexed(songs, key = { _, s -> s.id }) { idx, song ->
                    SongRowItem(
                        song = song,
                        isPlayingCurrent = playbackState.currentSong?.id == song.id,
                        isLiked = song.id in likedIds,
                        onClick = { viewModel.playbackController.playSongs(songs, idx, PlaybackSource.QUEUE) },
                        onToggleLike = { viewModel.toggleLike(song.id) },
                        onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                        onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                        onAddToPlaylist = {},
                        onHideSong = { viewModel.hideSong(song.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArtistDetailScreen(
    viewModel: SonoraMainViewModel,
    artistName: String,
    onBack: () -> Unit
) {
    val prefs by viewModel.preferences.collectAsState()
    val songs by viewModel.observeSongsByArtist(artistName).collectAsState(initial = emptyList())
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val artUri = songs.firstOrNull()?.albumArtUri
    val palette = rememberArtworkPalette(artUri)
    val style = prefs.holdToBrowseStyle

    val beamAnim = rememberInfiniteTransition(label = "artistBeams")
    val sway by beamAnim.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "artistSway"
    )

    val bgBrush = when (style) {
        HoldToBrowseStyle.NEON_WAVE -> Brush.verticalGradient(listOf(Color(0xFF19082E), Color(0xFF0A0518), Color(0xFF05030B)))
        HoldToBrowseStyle.EDITORIAL_POSTER -> Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.background))
        else -> Brush.verticalGradient(listOf(palette.primary.copy(alpha = 0.36f), palette.secondary.copy(alpha = 0.22f), MaterialTheme.colorScheme.background))
    }

    Box(modifier = Modifier.fillMaxSize().background(bgBrush)) {
        when (style) {
            HoldToBrowseStyle.NEON_WAVE -> {
                // Animated Synthwave horizon grid
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val horizonY = size.height * 0.36f
                    val gridOffset = sway * 28f
                    for (i in 0..8) {
                        val y = (horizonY * (i / 8f) + gridOffset) % horizonY
                        drawLine(Color(0xFF00F0FF).copy(alpha = 0.28f), Offset(0f, y), Offset(size.width, y), strokeWidth = 2f)
                    }
                    for (i in 0..6) {
                        val x = size.width * (i / 6f)
                        drawLine(Color(0xFFFF2A85).copy(alpha = 0.24f), Offset(x, 0f), Offset(x, horizonY), strokeWidth = 2f)
                    }
                }
            }
            HoldToBrowseStyle.EDITORIAL_POSTER -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawLine(
                        palette.primary.copy(alpha = 0.30f),
                        Offset(20.dp.toPx(), 0f),
                        Offset(20.dp.toPx(), size.height * (0.4f + sway * 0.2f)),
                        strokeWidth = 3f
                    )
                }
            }
            HoldToBrowseStyle.REDESIGN -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val shift = sway * 110f
                    val beam = Path().apply {
                        moveTo(size.width * 0.1f + shift, 0f)
                        lineTo(size.width * 0.55f + shift, 0f)
                        lineTo(size.width * 0.9f - shift, size.height * 0.45f)
                        lineTo(size.width * 0.2f - shift, size.height * 0.45f)
                        close()
                    }
                    drawPath(beam, color = palette.secondary.copy(alpha = 0.16f))
                }
            }
            HoldToBrowseStyle.DEFAULT -> Unit
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(artistName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )

            when (style) {
                HoldToBrowseStyle.NEON_WAVE -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF120824),
                        border = BorderStroke(2.dp, Color(0xFF00F0FF)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            ArtworkImage(artUri = artUri, contentDescription = artistName, modifier = Modifier.size(88.dp), cornerRadius = 8.dp)
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("SYNTH // ARTIST", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFF2A85))
                                Text(artistName.uppercase(), style = MaterialTheme.typography.headlineMedium, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${songs.size} tracks", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF00F0FF))
                            }
                        }
                    }
                }
                HoldToBrowseStyle.EDITORIAL_POSTER -> {
                    Surface(
                        shape = RoundedCornerShape(2.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("ARTIST MONOGRAPH", style = MaterialTheme.typography.labelSmall, color = palette.primary)
                            Spacer(Modifier.height(6.dp))
                            Text(artistName, style = MaterialTheme.typography.displayMedium, fontFamily = FontFamily.Serif, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("${songs.size} archival recordings", style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Serif, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                else -> {
                    Surface(
                        shape = RoundedCornerShape(if (style == HoldToBrowseStyle.REDESIGN) 34.dp else 22.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        border = if (style == HoldToBrowseStyle.REDESIGN) BorderStroke(1.5.dp, palette.secondary.copy(alpha = 0.5f)) else null,
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(2.5.dp, palette.primary),
                                modifier = Modifier.size(if (style == HoldToBrowseStyle.REDESIGN) 98.dp else 84.dp)
                            ) {
                                ArtworkImage(artUri = artUri, contentDescription = artistName, modifier = Modifier.fillMaxSize(), cornerRadius = 50.dp)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Surface(shape = CircleShape, color = palette.secondary.copy(alpha = 0.28f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("SPOTLIGHT ARTIST", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(artistName, style = MaterialTheme.typography.headlineLarge, fontFamily = FontFamily.Serif, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text("${songs.size} tracks in your library", style = MaterialTheme.typography.bodyMedium, color = palette.primary)
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs, 0, PlaybackSource.QUEUE) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = if (style == HoldToBrowseStyle.NEON_WAVE) Color(0xFF00F0FF) else palette.primary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                    Spacer(Modifier.width(6.dp))
                    Text("Play All", color = Color.Black)
                }
                FilledTonalButton(
                    onClick = { if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs.shuffled(), 0, PlaybackSource.QUEUE) },
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Shuffle, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Shuffle")
                }
            }

            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                itemsIndexed(songs, key = { _, s -> s.id }) { idx, song ->
                    SongRowItem(
                        song = song,
                        isPlayingCurrent = playbackState.currentSong?.id == song.id,
                        isLiked = song.id in likedIds,
                        onClick = { viewModel.playbackController.playSongs(songs, idx, PlaybackSource.QUEUE) },
                        onToggleLike = { viewModel.toggleLike(song.id) },
                        onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                        onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                        onAddToPlaylist = {},
                        onHideSong = { viewModel.hideSong(song.id) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistDetailScreen(
    viewModel: SonoraMainViewModel,
    playlistId: Long?,
    smartType: SmartPlaylistType?,
    onBack: () -> Unit
) {
    val playlists by viewModel.playlists.collectAsState()
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()

    val songs by if (playlistId != null) {
        viewModel.observePlaylistSongs(playlistId).collectAsState(initial = emptyList())
    } else {
        viewModel.observeSmartPlaylist(smartType ?: SmartPlaylistType.MOST_PLAYED).collectAsState(initial = emptyList())
    }

    val title = if (playlistId != null) {
        playlists.firstOrNull { it.id == playlistId }?.name ?: "Playlist"
    } else {
        smartType?.title ?: "Smart Mix"
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            }
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs, 0, PlaybackSource.PLAYLIST)
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Play")
            }
            FilledTonalButton(
                onClick = {
                    if (songs.isNotEmpty()) viewModel.playbackController.playSongs(songs.shuffled(), 0, PlaybackSource.PLAYLIST)
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Shuffle")
            }
        }

        if (songs.isEmpty()) {
            EmptyStateView(
                title = "Empty playlist",
                subtitle = "Add songs from the Songs tab or Reels.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(contentPadding = PaddingValues(bottom = 120.dp)) {
                itemsIndexed(songs, key = { _, s -> s.id }) { idx, song ->
                    SongRowItem(
                        song = song,
                        isPlayingCurrent = playbackState.currentSong?.id == song.id,
                        isLiked = song.id in likedIds,
                        onClick = { viewModel.playbackController.playSongs(songs, idx, PlaybackSource.PLAYLIST) },
                        onToggleLike = { viewModel.toggleLike(song.id) },
                        onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                        onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                        onAddToPlaylist = {},
                        onHideSong = {
                            if (playlistId != null) viewModel.removeSongFromPlaylist(playlistId, song.id)
                            else viewModel.hideSong(song.id)
                        },
                        trailingExtra = if (playlistId != null) {
                            {
                                Row {
                                    if (idx > 0) {
                                        IconButton(onClick = {
                                            val reordered = songs.map { it.id }.toMutableList()
                                            val item = reordered.removeAt(idx)
                                            reordered.add(idx - 1, item)
                                            viewModel.reorderPlaylist(playlistId, reordered)
                                        }) {
                                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "Move up", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (idx < songs.lastIndex) {
                                        IconButton(onClick = {
                                            val reordered = songs.map { it.id }.toMutableList()
                                            val item = reordered.removeAt(idx)
                                            reordered.add(idx + 1, item)
                                            viewModel.reorderPlaylist(playlistId, reordered)
                                        }) {
                                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "Move down", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        } else null
                    )
                }
            }
        }
    }
}
