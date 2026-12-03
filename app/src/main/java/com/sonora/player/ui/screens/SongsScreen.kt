package com.sonora.player.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.AddToPlaylistDialog
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import androidx.compose.ui.graphics.Brush
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import java.io.File
import com.sonora.player.ui.components.SongRowItem
import com.sonora.player.ui.util.rememberArtworkPalette
import kotlinx.coroutines.launch

enum class SongSortOption(val label: String) {
    TITLE("Title"),
    ARTIST("Artist"),
    ALBUM("Album"),
    DATE_ADDED("Date added"),
    DURATION("Duration"),
    MOST_PLAYED("Most played")
}

enum class SongFilterChip(val label: String) {
    ALL("All"),
    LIKED("Liked"),
    RECENTLY_ADDED("Recently added"),
    NEVER_PLAYED("Never played")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SongsScreen(
    viewModel: SonoraMainViewModel,
    onOpenSearch: () -> Unit
) {
    val allSongs by viewModel.allSongs.collectAsState()
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playCounts by viewModel.playCounts.collectAsState()
    val playlists by viewModel.playlists.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()

    val prefs by viewModel.preferences.collectAsState()
    val sortOption = runCatching { SongSortOption.valueOf(prefs.songSortOption) }.getOrDefault(SongSortOption.TITLE)
    val filterChip = runCatching { SongFilterChip.valueOf(prefs.songFilterChip) }.getOrDefault(SongFilterChip.ALL)
    val isGridView = prefs.songsGridView

    var showSortMenu by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }
    var playlistTargetSong by remember { mutableStateOf<SongEntity?>(null) }
    var editTargetSong by remember { mutableStateOf<SongEntity?>(null) }

    val filteredAndSorted = remember(allSongs, likedIds, playCounts, sortOption, filterChip) {
        val filtered = when (filterChip) {
            SongFilterChip.ALL -> allSongs
            SongFilterChip.LIKED -> allSongs.filter { it.id in likedIds }
            SongFilterChip.RECENTLY_ADDED -> allSongs.sortedByDescending { it.dateAdded }.take(40)
            SongFilterChip.NEVER_PLAYED -> allSongs.filter { (playCounts[it.id] ?: 0) == 0 }
        }
        when (sortOption) {
            SongSortOption.TITLE -> filtered.sortedBy { it.title.lowercase() }
            SongSortOption.ARTIST -> filtered.sortedBy { it.artistName.lowercase() }
            SongSortOption.ALBUM -> filtered.sortedBy { it.albumName.lowercase() }
            SongSortOption.DATE_ADDED -> filtered.sortedByDescending { it.dateAdded }
            SongSortOption.DURATION -> filtered.sortedByDescending { it.durationMs }
            SongSortOption.MOST_PLAYED -> filtered.sortedByDescending { playCounts[it.id] ?: 0 }
        }
    }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val alphabet = ('A'..'Z').toList()

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Text(
                    text = if (selectedIds.isNotEmpty()) "${selectedIds.size} selected" else stringResource(R.string.nav_songs),
                    style = MaterialTheme.typography.headlineLarge
                )
            },
            actions = {
                if (selectedIds.isNotEmpty()) {
                    IconButton(onClick = {
                        val chosen = filteredAndSorted.filter { it.id in selectedIds }
                        viewModel.playbackController.playSongs(chosen, 0, PlaybackSource.QUEUE)
                        selectedIds = emptySet()
                    }) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Play selected")
                    }
                }
                IconButton(onClick = { viewModel.setSongsGridView(!isGridView) }) {
                    Icon(
                        imageVector = if (isGridView) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                        contentDescription = "Toggle view"
                    )
                }
                Box {
                    IconButton(onClick = { showSortMenu = true }) {
                        Icon(Icons.Rounded.Sort, contentDescription = "Sort")
                    }
                    DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                        SongSortOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = { viewModel.setSongSortOption(opt.name); showSortMenu = false }
                            )
                        }
                    }
                }
                IconButton(onClick = onOpenSearch) {
                    Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search))
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SongFilterChip.entries) { chip ->
                FilterChip(
                    selected = filterChip == chip,
                    onClick = { viewModel.setSongFilterChip(chip.name) },
                    label = { Text(chip.label) }
                )
            }
        }

        if (filteredAndSorted.isEmpty()) {
            EmptyStateView(
                title = "No matching tracks",
                subtitle = "Try another filter or rescan your library in Settings.",
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(150.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(filteredAndSorted, key = { _, s -> s.id }) { idx, song ->
                    Surface(
                        onClick = { viewModel.playbackController.playSongs(filteredAndSorted, idx, PlaybackSource.QUEUE) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            ArtworkImage(
                                artUri = song.albumArtUri,
                                contentDescription = song.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f),
                                cornerRadius = 12.dp
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(song.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(song.artistName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.weight(1f)) {
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(bottom = 120.dp, end = 22.dp)
                ) {
                    itemsIndexed(filteredAndSorted, key = { _, s -> s.id }) { idx, song ->
                        val isSelected = song.id in selectedIds
                        SongRowItem(
                            song = song,
                            isPlayingCurrent = playbackState.currentSong?.id == song.id,
                            isLiked = song.id in likedIds,
                            onClick = {
                                if (selectedIds.isNotEmpty()) {
                                    selectedIds = if (isSelected) selectedIds - song.id else selectedIds + song.id
                                } else {
                                    viewModel.playbackController.playSongs(filteredAndSorted, idx, PlaybackSource.QUEUE)
                                }
                            },
                            onToggleLike = { viewModel.toggleLike(song.id) },
                            onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                            onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                            onAddToPlaylist = { playlistTargetSong = song },
                            onHideSong = { viewModel.hideSong(song.id) },
                            onEditSong = { editTargetSong = song },
                            modifier = Modifier
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    else Color.Transparent
                                )
                                .combinedClickable(
                                    onClick = {
                                        if (selectedIds.isNotEmpty()) {
                                            selectedIds = if (isSelected) selectedIds - song.id else selectedIds + song.id
                                        } else {
                                            viewModel.playbackController.playSongs(filteredAndSorted, idx, PlaybackSource.QUEUE)
                                        }
                                    },
                                    onLongClick = {
                                        selectedIds = if (isSelected) selectedIds - song.id else selectedIds + song.id
                                    }
                                )
                        )
                    }
                }

                // A-Z Fast Scroller side index
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    alphabet.forEach { letter ->
                        Text(
                            text = letter.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .combinedClickable(onClick = {
                                    val targetIdx = filteredAndSorted.indexOfFirst {
                                        it.title.startsWith(letter, ignoreCase = true)
                                    }
                                    if (targetIdx >= 0) {
                                        scope.launch { listState.scrollToItem(targetIdx) }
                                    }
                                })
                        )
                    }
                }
            }
        }
    }

    editTargetSong?.let { target ->
        EditSongMetadataDialog(
            song = target,
            onSave = { title, artist, album, genre, artUri ->
                viewModel.updateSongMetadata(target.id, title, artist, album, genre, artUri)
                editTargetSong = null
            },
            onDismiss = { editTargetSong = null }
        )
    }

    playlistTargetSong?.let { target ->
        AddToPlaylistDialog(
            playlists = playlists,
            onSelectPlaylist = { plId -> viewModel.addSongToPlaylist(plId, target.id) },
            onCreateNew = { name -> viewModel.createPlaylistAndAdd(name, target.id) },
            onDismiss = { playlistTargetSong = null }
        )
    }
}


@Composable
private fun EditSongMetadataDialog(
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
                        androidx.compose.material3.TextButton(
                            onClick = { artPicker.launch(arrayOf("image/*")) },
                            contentPadding = PaddingValues(0.dp)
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
                    androidx.compose.material3.TextButton(onClick = onDismiss) {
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
