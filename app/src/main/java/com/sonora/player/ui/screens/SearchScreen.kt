package com.sonora.player.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonora.player.R
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.ui.SonoraMainViewModel
import com.sonora.player.ui.components.ArtworkImage
import com.sonora.player.ui.components.EmptyStateView
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.ui.components.EditSongMetadataDialog
import com.sonora.player.ui.components.SongRowItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    viewModel: SonoraMainViewModel,
    onBack: () -> Unit,
    onOpenAlbum: (Long) -> Unit,
    onOpenArtist: (String) -> Unit,
    onOpenGenre: (String) -> Unit,
    onOpenPlaylist: (Long) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var editTargetSong by remember { mutableStateOf<SongEntity?>(null) }
    val recentSearches by viewModel.recentSearches.collectAsState()
    val likedIds by viewModel.likedSongIds.collectAsState()
    val playbackState by viewModel.playbackState.collectAsState()
    val allSongs by viewModel.allSongs.collectAsState()

    val results = remember(query, allSongs) {
        viewModel.searchAll(query)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Search") },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                }
            }
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text(stringResource(R.string.search_hint)) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        if (query.isBlank()) {
            if (recentSearches.isNotEmpty()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent searches", style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { viewModel.clearRecentSearches() }) {
                            Text("Clear")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentSearches.forEach { term ->
                            AssistChip(onClick = { query = term }, label = { Text(term) })
                        }
                    }
                }
            } else {
                EmptyStateView(
                    title = "Search your library",
                    subtitle = "Find songs, artists, albums, genres, and playlists offline.",
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            val isEmpty = results.songs.isEmpty() && results.artists.isEmpty() &&
                results.albums.isEmpty() && results.genres.isEmpty() && results.playlists.isEmpty()
            if (isEmpty) {
                EmptyStateView(
                    title = "Nothing found for \"$query\"",
                    subtitle = "Check spelling or try another keyword.",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (results.albums.isNotEmpty()) {
                        item {
                            Text(
                                "Albums",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(results.albums, key = { "album_${it.id}" }) { album ->
                                    Surface(
                                        onClick = {
                                            viewModel.saveSearchQuery(query)
                                            onOpenAlbum(album.id)
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.width(152.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            ArtworkImage(
                                                artUri = album.artUri,
                                                contentDescription = album.title,
                                                modifier = Modifier.size(132.dp),
                                                cornerRadius = 14.dp
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Text(album.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${album.artistName} · ${album.songCount} tracks", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (results.artists.isNotEmpty()) {
                        item {
                            Text(
                                "Artists",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        items(results.artists, key = { "artist_${it.name}" }) { artist ->
                            Surface(
                                onClick = {
                                    viewModel.saveSearchQuery(query)
                                    onOpenArtist(artist.name)
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(artist.name, style = MaterialTheme.typography.titleMedium)
                                        Text("${artist.songCount} songs · ${artist.albumCount} albums", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    if (results.songs.isNotEmpty()) {
                        item {
                            Text(
                                "Songs",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        itemsIndexed(results.songs.take(25), key = { _, s -> "song_${s.id}" }) { idx, song ->
                            SongRowItem(
                                song = song,
                                isPlayingCurrent = playbackState.currentSong?.id == song.id,
                                isLiked = song.id in likedIds,
                                onClick = {
                                    viewModel.saveSearchQuery(query)
                                    viewModel.playbackController.playSongs(results.songs, idx, PlaybackSource.SEARCH)
                                },
                                onToggleLike = { viewModel.toggleLike(song.id) },
                                onPlayNext = { viewModel.playbackController.playNextInQueue(song) },
                                onAddToQueue = { viewModel.playbackController.addToQueue(song) },
                                onAddToPlaylist = {},
                                onHideSong = { viewModel.hideSong(song.id) },
                                onEditSong = { editTargetSong = song }
                            )
                        }
                    }

                    if (results.genres.isNotEmpty()) {
                        item {
                            Text(
                                "Genres",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        results.genres.forEach { genre ->
                            item(key = "genre_${genre.name}") {
                                Text(
                                    text = "${genre.name} · ${genre.songCount} songs",
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.saveSearchQuery(query)
                                            onOpenGenre(genre.name)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }

                    if (results.playlists.isNotEmpty()) {
                        item {
                            Text(
                                "Playlists",
                                style = MaterialTheme.typography.headlineMedium,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                            )
                        }
                        results.playlists.forEach { pl ->
                            item(key = "pl_${pl.id}") {
                                Text(
                                    text = pl.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.saveSearchQuery(query)
                                            onOpenPlaylist(pl.id)
                                        }
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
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
}
