package com.sonora.player.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sonora.player.data.local.entity.AlbumEntity
import com.sonora.player.data.local.entity.ArtistEntity
import com.sonora.player.data.local.entity.GenreEntity
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.PlaylistEntity
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.UserPreferences
import com.sonora.player.data.preferences.ArtworkCornerStyle
import com.sonora.player.data.preferences.ArtworkMotionStyle
import com.sonora.player.data.preferences.HoldToBrowseStyle
import com.sonora.player.data.preferences.NowPlayingStyle
import com.sonora.player.data.preferences.AppSkin
import com.sonora.player.data.preferences.BackgroundAtmosphere
import com.sonora.player.data.preferences.BottomNavStyle
import com.sonora.player.data.preferences.GridCardFrameStyle
import com.sonora.player.data.preferences.HomeHeaderStyle
import com.sonora.player.data.preferences.IconographyStyle
import com.sonora.player.data.preferences.MiniPlayerArch
import com.sonora.player.data.preferences.NowPlayingButtonStyle
import com.sonora.player.data.preferences.ProgressBarStyle
import com.sonora.player.data.preferences.ScreenTransitionStyle
import com.sonora.player.data.preferences.SongRowStyle
import com.sonora.player.data.preferences.VisualizerStyle
import com.sonora.player.data.preferences.UserPreferencesRepository
import com.sonora.player.data.preferences.effective
import com.sonora.player.data.repository.BackupRepository
import com.sonora.player.data.repository.DailyFiveItem
import com.sonora.player.data.local.entity.SongLyricsEntity
import com.sonora.player.data.repository.DailyRecommendationRepository
import com.sonora.player.data.repository.LyricsRepository
import com.sonora.player.domain.lyrics.LrcMassProgress
import com.sonora.player.domain.lyrics.LrclibMassDownloader
import com.sonora.player.data.repository.MusicRepository
import com.sonora.player.data.repository.PlaylistRepository
import com.sonora.player.data.repository.SmartPlaylistType
import com.sonora.player.data.repository.StatsRepository
import com.sonora.player.domain.stats.MonthlyInsights
import com.sonora.player.domain.stats.WrappedReport
import com.sonora.player.playback.PlaybackController
import com.sonora.player.playback.PlaybackUiState
import com.sonora.player.ui.theme.AppColorScheme
import com.sonora.player.ui.theme.AppFontStyle
import com.sonora.player.ui.theme.ThemeMode
import com.sonora.player.ui.util.SearchMatcher
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.net.Uri
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class SonoraMainViewModel @Inject constructor(
    val playbackController: PlaybackController,
    private val musicRepository: MusicRepository,
    private val playlistRepository: PlaylistRepository,
    private val dailyRepo: DailyRecommendationRepository,
    private val statsRepository: StatsRepository,
    private val backupRepository: BackupRepository,
    private val lyricsRepository: LyricsRepository,
    private val lrclibMassDownloader: LrclibMassDownloader,
    private val prefsRepo: UserPreferencesRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val effectivePreferences: StateFlow<UserPreferences> = prefsRepo.preferences
        .map { it.effective() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPreferences())

    val allSongs: StateFlow<List<SongEntity>> = musicRepository.observeVisibleSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyAdded: StateFlow<List<SongEntity>> = musicRepository.observeRecentlyAdded(12)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayed: StateFlow<List<SongEntity>> = musicRepository.observeRecentlyPlayed(24)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyListenedAlbums: StateFlow<List<AlbumEntity>> = combine(
        recentlyPlayed,
        musicRepository.observeAlbums()
    ) { recentSongs, allAlbums ->
        val albumById = allAlbums.associateBy { it.id }
        recentSongs.mapNotNull { albumById[it.albumId] }.distinctBy { it.id }.take(10)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val likedSongIds: StateFlow<Set<Long>> = musicRepository.observeLikedSongIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val likedSongs: StateFlow<List<SongEntity>> = musicRepository.observeLikedSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playCounts: StateFlow<Map<Long, Int>> = musicRepository.observePlayCounts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val dailyFive: StateFlow<List<DailyFiveItem>> = dailyRepo.observeTodayDailyFive()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyPack: StateFlow<List<DailyFiveItem>> = dailyRepo.observeTodayDailyPack()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = playlistRepository.observePlaylists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val artists: StateFlow<List<ArtistEntity>> = musicRepository.observeArtists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val albums: StateFlow<List<AlbumEntity>> = musicRepository.observeAlbums()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val genres: StateFlow<List<GenreEntity>> = musicRepository.observeGenres()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hiddenSongs: StateFlow<List<SongEntity>> = musicRepository.observeHiddenSongs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSearches: StateFlow<List<String>> = musicRepository.observeRecentSearches()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archivedWrappedYears: StateFlow<List<Int>> = statsRepository.observeArchivedWrappedYears()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    val lrcMassProgress: StateFlow<LrcMassProgress> = lrclibMassDownloader.progress

    private val _reelsQueue = MutableStateFlow<List<SongEntity>>(emptyList())
    val reelsQueue: StateFlow<List<SongEntity>> = _reelsQueue.asStateFlow()

    private val _currentMonthInsights = MutableStateFlow<MonthlyInsights?>(null)
    val currentMonthInsights: StateFlow<MonthlyInsights?> = _currentMonthInsights.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun onPermissionGrantedAndScan(forceFull: Boolean = false) {
        viewModelScope.launch {
            _isScanning.value = true
            runCatching {
                musicRepository.scanLibrary(forceFullRescan = forceFull)
                backupRepository.tryAutoRestoreIfDatabaseEmpty()
                dailyRepo.ensureTodayGenerated(forceRegenerate = false)
                refreshMonthlyInsights(YearMonth.now())
            }
            _isScanning.value = false
            if (_reelsQueue.value.isEmpty()) {
                reshuffleReels(seed = System.nanoTime())
            }
        }
    }

    fun refreshMonthlyInsights(month: YearMonth) {
        viewModelScope.launch {
            _currentMonthInsights.value = statsRepository.getMonthlyInsights(month)
        }
    }

    suspend fun loadMonthlyInsights(month: YearMonth): MonthlyInsights =
        statsRepository.getMonthlyInsights(month)

    suspend fun loadWrappedReport(year: Int): WrappedReport =
        statsRepository.getOrGenerateWrapped(year)

    fun isWrappedUnlocked(): Boolean {
        val now = LocalDate.now()
        return statsRepository.isWrappedUnlockedForYear(now.year, now)
    }

    /**
     * Smart shuffle for Reels:
     * - Fresh random seed every cold start or re-entry after backgrounding
     * - Weighted so liked songs appear slightly more often
     * - Never places the same artist twice in a row (unless library has only 1 artist)
     * - Appends a fresh reshuffled cycle when approaching the end (endless feed)
     */
    fun reshuffleReels(seed: Long = System.nanoTime(), append: Boolean = false) {
        viewModelScope.launch {
            val songs = musicRepository.getVisibleSongsSync()
            if (songs.isEmpty()) {
                _reelsQueue.value = emptyList()
                return@launch
            }
            val liked = likedSongIds.value
            val rng = Random(seed)
            val weighted = buildSmartShuffledList(songs, liked, rng)
            _reelsQueue.value = if (append) _reelsQueue.value + weighted else weighted
        }
    }

    private fun buildSmartShuffledList(
        songs: List<SongEntity>,
        likedIds: Set<Long>,
        rng: Random
    ): List<SongEntity> {
        val pool = songs.toMutableList().apply { shuffle(rng) }
        // Give liked songs a slight front-bias by sorting on random key boosted for likes
        val scored = pool.map { song ->
            val boost = if (song.id in likedIds) 0.25 else 0.0
            song to (rng.nextDouble() + boost)
        }.sortedByDescending { it.second }.map { it.first }.toMutableList()

        val result = mutableListOf<SongEntity>()
        while (scored.isNotEmpty()) {
            val lastArtist = result.lastOrNull()?.artistName
            val idx = scored.indexOfFirst { it.artistName != lastArtist }
            val pickIdx = if (idx >= 0) idx else 0
            result.add(scored.removeAt(pickIdx))
        }
        return result
    }

    fun playReelsAt(index: Int) {
        val list = _reelsQueue.value
        val current = list.getOrNull(index) ?: return
        val next = list.getOrNull(index + 1)
        val startMs = if (preferences.value.reelsStartFromHighlight && current.durationMs > 40_000L) {
            (current.durationMs * 0.28).toLong()
        } else 0L
        playbackController.playSingleWithPreload(
            current = current,
            next = next,
            source = PlaybackSource.REELS,
            startPositionMs = startMs
        )
        if (index >= list.size - 3) {
            reshuffleReels(seed = System.nanoTime(), append = true)
        }
    }

    fun onAppBackgrounded() {
        viewModelScope.launch {
            prefsRepo.markBackgrounded(System.currentTimeMillis())
            backupRepository.autoMirrorToPublicDocuments()
        }
    }

    fun checkReelsReshuffleOnForeground() {
        viewModelScope.launch {
            val lastBg = prefsRepo.getSnapshot().lastBackgroundedAtMs
            if (lastBg > 0 && System.currentTimeMillis() - lastBg > 60_000L) {
                reshuffleReels(seed = System.nanoTime(), append = false)
            }
        }
    }

    fun toggleLike(songId: Long) {
        viewModelScope.launch { musicRepository.toggleLike(songId) }
    }

    fun setLiked(songId: Long, liked: Boolean) {
        viewModelScope.launch { musicRepository.setLiked(songId, liked) }
    }

    fun hideSong(songId: Long) {
        viewModelScope.launch { musicRepository.hideSong(songId) }
    }

    fun unhideSong(songId: Long) {
        viewModelScope.launch { musicRepository.unhideSong(songId) }
    }

    fun createPlaylistAndAdd(name: String, songId: Long? = null) {
        viewModelScope.launch {
            val id = playlistRepository.createPlaylist(name)
            if (songId != null) playlistRepository.addSongToPlaylist(id, songId)
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { playlistRepository.addSongToPlaylist(playlistId, songId) }
    }

    fun createCustomPlaylist(
        name: String,
        description: String,
        coverArtUri: String?,
        gradientIndex: Int,
        useCollageCover: Boolean
    ) {
        viewModelScope.launch {
            playlistRepository.createCustomPlaylist(name, description, coverArtUri, gradientIndex, useCollageCover)
        }
    }

    fun addSongsToPlaylist(playlistId: Long, songIds: List<Long>) {
        viewModelScope.launch {
            playlistRepository.addSongsToPlaylist(playlistId, songIds)
            _statusMessage.value = "Added ${songIds.size} songs to playlist"
        }
    }

    fun updatePlaylistCustomization(
        playlistId: Long,
        name: String,
        description: String,
        coverArtUri: String?,
        gradientIndex: Int,
        useCollageCover: Boolean,
        headerStyle: String = "BUBBLY_HERO",
        browseStyle: String = "BUBBLY_CARDS",
        iconStyle: String = "COLLAGE_4",
        motionStyle: String = "BOKEH_DRIFT"
    ) {
        viewModelScope.launch {
            playlistRepository.updatePlaylistCustomization(
                playlistId, name, description, coverArtUri, gradientIndex, useCollageCover,
                headerStyle, browseStyle, iconStyle, motionStyle
            )
        }
    }

    fun renamePlaylist(playlistId: Long, newName: String) {
        viewModelScope.launch { playlistRepository.renamePlaylist(playlistId, newName) }
    }

    fun deletePlaylist(playlistId: Long) {
        viewModelScope.launch { playlistRepository.deletePlaylist(playlistId) }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
        viewModelScope.launch { playlistRepository.removeSongFromPlaylist(playlistId, songId) }
    }

    fun reorderPlaylist(playlistId: Long, orderedSongIds: List<Long>) {
        viewModelScope.launch { playlistRepository.reorderPlaylist(playlistId, orderedSongIds) }
    }

    fun observePlaylistSongs(playlistId: Long): Flow<List<SongEntity>> =
        playlistRepository.observePlaylistSongs(playlistId)

    fun observeSmartPlaylist(type: SmartPlaylistType): Flow<List<SongEntity>> =
        playlistRepository.observeSmartPlaylistSongs(type)

    fun observeSongsByGenre(genre: String): Flow<List<SongEntity>> =
        musicRepository.observeSongsByGenre(genre)

    fun observeSongsByArtist(artist: String): Flow<List<SongEntity>> =
        musicRepository.observeSongsByArtist(artist)

    fun observeSongsByAlbum(albumId: Long): Flow<List<SongEntity>> =
        musicRepository.observeSongsByAlbum(albumId)

    fun saveSearchQuery(query: String) {
        viewModelScope.launch { musicRepository.saveSearchQuery(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { musicRepository.clearRecentSearches() }
    }

    fun observeLyrics(songId: Long): Flow<SongLyricsEntity?> =
        lyricsRepository.observeLyrics(songId)

    fun loadLocalLrc(song: SongEntity) {
        viewModelScope.launch {
            val res = lyricsRepository.loadFromLocalLrcFile(song)
            _statusMessage.value = if (res.isSuccess) {
                "Loaded lyrics from ${res.getOrNull()?.sourceLabel}"
            } else {
                res.exceptionOrNull()?.message ?: "No matching local .lrc file found"
            }
        }
    }

    fun startMassLrcDownload(treeUri: Uri) {
        viewModelScope.launch {
            lrclibMassDownloader.downloadForDirectory(treeUri)
        }
    }
    private val syncedFetchAttempted = mutableSetOf<Long>()
    fun ensureSyncedLyrics(song: SongEntity, hasSyncedAlready: Boolean) {
        if (hasSyncedAlready || !syncedFetchAttempted.add(song.id)) return
        viewModelScope.launch {
            val embedded = lyricsRepository.loadEmbeddedLyrics(song)
            val embeddedHasSync = embedded?.rawLrc?.let { Regex("""\[\d{1,3}:\d{2}""").containsMatchIn(it) } == true
            if (!embeddedHasSync) {
                val fetched = lrclibMassDownloader.fetchSyncedOnlyForSong(song.title, song.artistName, song.albumName, song.durationMs)
                if (!fetched.isNullOrBlank()) {
                    lyricsRepository.saveTypedLrc(song, fetched)
                }
            }
        }
    }
    fun tryLoadEmbeddedLyrics(song: SongEntity) {
        viewModelScope.launch {
            lyricsRepository.loadEmbeddedLyrics(song)
        }
    }
    fun importLrc(songId: Long, uri: Uri) {
        viewModelScope.launch {
            val res = lyricsRepository.importLrcFromUri(songId, uri)
            _statusMessage.value = if (res.isSuccess) {
                "Imported .lrc lyrics"
            } else {
                "Failed to import .lrc file"
            }
        }
    }

    fun saveTypedLrc(song: SongEntity, rawLrc: String) {
        viewModelScope.launch {
            val res = lyricsRepository.saveTypedLrc(song, rawLrc)
            _statusMessage.value = if (res.isSuccess) {
                "Saved ${res.getOrNull()?.sourceLabel}"
            } else {
                "Failed to save .lrc"
            }
        }
    }

    fun updateSongMetadata(
        songId: Long,
        title: String,
        artistName: String,
        albumName: String,
        genre: String,
        albumArtUri: String? = null
    ) {
        viewModelScope.launch {
            musicRepository.updateSongMetadata(songId, title, artistName, albumName, genre, albumArtUri)
            _statusMessage.value = "Updated song info"
        }
    }

    fun setSongSortOption(name: String) { viewModelScope.launch { prefsRepo.setSongSortOption(name) } }
    fun setSongFilterChip(name: String) { viewModelScope.launch { prefsRepo.setSongFilterChip(name) } }
    fun setSongsGridView(isGrid: Boolean) { viewModelScope.launch { prefsRepo.setSongsGridView(isGrid) } }
    fun setDailyPackEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setDailyPackEnabled(enabled) } }
    fun markTodayPackOpened() {
        viewModelScope.launch { prefsRepo.setLastOpenedPackDate(LocalDate.now().toString()) }
    }

    fun clearLyrics(songId: Long) {
        viewModelScope.launch { lyricsRepository.clearLyrics(songId) }
    }

    fun searchAll(query: String): SearchResults {
        if (query.isBlank()) return SearchResults()
        val songs = allSongs.value.mapNotNull { s ->
            val score = maxOf(
                SearchMatcher.score(query, s.title),
                (SearchMatcher.score(query, s.artistName) * 0.85).toInt(),
                (SearchMatcher.score(query, s.albumName) * 0.75).toInt()
            )
            if (score > 0) s to score else null
        }.sortedByDescending { it.second }.map { it.first }

        val matchedAlbums = albums.value.mapNotNull { a ->
            val score = maxOf(
                SearchMatcher.score(query, a.title),
                (SearchMatcher.score(query, a.artistName) * 0.75).toInt()
            )
            if (score > 0) a to score else null
        }.sortedByDescending { it.second }.map { it.first }

        val matchedArtists = artists.value.mapNotNull { ar ->
            val score = SearchMatcher.score(query, ar.name)
            if (score > 0) ar to score else null
        }.sortedByDescending { it.second }.map { it.first }

        val matchedGenres = genres.value.mapNotNull { g ->
            val score = SearchMatcher.score(query, g.name)
            if (score > 0) g to score else null
        }.sortedByDescending { it.second }.map { it.first }

        val matchedPlaylists = playlists.value.mapNotNull { pl ->
            val score = SearchMatcher.score(query, pl.name)
            if (score > 0) pl to score else null
        }.sortedByDescending { it.second }.map { it.first }

        return SearchResults(songs, matchedArtists, matchedAlbums, matchedGenres, matchedPlaylists)
    }

    // Settings mutations
    fun setThemeMode(mode: ThemeMode) { viewModelScope.launch { prefsRepo.setThemeMode(mode) } }
    fun setAppColorScheme(scheme: AppColorScheme) { viewModelScope.launch { prefsRepo.setAppColorScheme(scheme) } }
    fun setNowPlayingStyle(style: NowPlayingStyle) { viewModelScope.launch { prefsRepo.setNowPlayingStyle(style) } }
    fun setProgressBarStyle(style: ProgressBarStyle) { viewModelScope.launch { prefsRepo.setProgressBarStyle(style) } }
    fun setArtworkCornerStyle(style: ArtworkCornerStyle) { viewModelScope.launch { prefsRepo.setArtworkCornerStyle(style) } }
    fun setArtworkMotionStyle(style: ArtworkMotionStyle) { viewModelScope.launch { prefsRepo.setArtworkMotionStyle(style) } }
    fun setHapticsEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setHapticsEnabled(enabled) } }
    fun setCompactSongRows(enabled: Boolean) { viewModelScope.launch { prefsRepo.setCompactSongRows(enabled) } }
    fun setHoldToBrowseStyle(style: HoldToBrowseStyle) { viewModelScope.launch { prefsRepo.setHoldToBrowseStyle(style) } }
    fun setAppFontStyle(style: AppFontStyle) { viewModelScope.launch { prefsRepo.setAppFontStyle(style) } }
    fun setShowRowArtwork(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowRowArtwork(enabled) } }
    fun setKeepScreenOnNowPlaying(enabled: Boolean) { viewModelScope.launch { prefsRepo.setKeepScreenOnNowPlaying(enabled) } }
    fun setShakeToSkip(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShakeToSkip(enabled) } }
    fun setShowTrackDuration(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowTrackDuration(enabled) } }
    fun setGaplessPlayback(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setGaplessPlayback(enabled)
            playbackController.setGaplessPlayback(enabled)
        }
    }
    fun setAutoResumeOnLaunch(enabled: Boolean) { viewModelScope.launch { prefsRepo.setAutoResumeOnLaunch(enabled) } }
    fun setSmartPreviousRestart(enabled: Boolean) { viewModelScope.launch { prefsRepo.setSmartPreviousRestart(enabled) } }
    fun setReelsDoubleTapLike(enabled: Boolean) { viewModelScope.launch { prefsRepo.setReelsDoubleTapLike(enabled) } }
    fun setAnimatedLyricsEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setAnimatedLyricsEnabled(enabled) } }
    fun setLyricBlurEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setLyricBlurEnabled(enabled) } }
    fun setLyricBlurStrength(strength: Float) { viewModelScope.launch { prefsRepo.setLyricBlurStrength(strength) } }
    fun setLyricSyncOffset(songId: Long, offsetMs: Long) { viewModelScope.launch { prefsRepo.setLyricSyncOffset(songId, offsetMs) } }
    fun setPersistentShuffleEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setPersistentShuffleEnabled(enabled) } }
    fun setChromecastEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setChromecastEnabled(enabled) } }
    fun setShowQualityBadgesOnPlayer(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowQualityBadgesOnPlayer(enabled) } }
    fun setShowGenreTags(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowGenreTags(enabled) } }
    fun setConfirmDestructiveActions(enabled: Boolean) { viewModelScope.launch { prefsRepo.setConfirmDestructiveActions(enabled) } }
    fun setAutoBackupEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setAutoBackupEnabled(enabled) } }
    fun setPauseOnVolumeZero(enabled: Boolean) { viewModelScope.launch { prefsRepo.setPauseOnVolumeZero(enabled) } }
    fun setSleepFadeOutEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setSleepFadeOutEnabled(enabled) } }
    fun setAbLoopEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setAbLoopEnabled(enabled) } }
    fun setShowMoodPillsOnHome(enabled: Boolean) { viewModelScope.launch { prefsRepo.setShowMoodPillsOnHome(enabled) } }
    fun setMiniWrappedEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setMiniWrappedEnabled(enabled) } }
    fun setPlaylistPortraitReactionEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setPlaylistPortraitReactionEnabled(enabled) } }
    fun setIntroRouletteEnabled(enabled: Boolean) { viewModelScope.launch { prefsRepo.setIntroRouletteEnabled(enabled) } }
    fun addCustomMusicFolder(treeUri: String) {
        viewModelScope.launch {
            prefsRepo.addCustomMusicFolder(treeUri)
            onPermissionGrantedAndScan(forceFull = true)
        }
    }
    fun removeCustomMusicFolder(treeUri: String) {
        viewModelScope.launch {
            prefsRepo.removeCustomMusicFolder(treeUri)
            onPermissionGrantedAndScan(forceFull = true)
        }
    }
    fun setAppSkin(skin: AppSkin) { viewModelScope.launch { prefsRepo.setAppSkin(skin) } }
    fun setBottomNavStyle(v: BottomNavStyle) { viewModelScope.launch { prefsRepo.setBottomNavStyle(v) } }
    fun setSongRowStyle(v: SongRowStyle) { viewModelScope.launch { prefsRepo.setSongRowStyle(v) } }
    fun setBackgroundAtmosphere(v: BackgroundAtmosphere) { viewModelScope.launch { prefsRepo.setBackgroundAtmosphere(v) } }
    fun setMiniPlayerArch(v: MiniPlayerArch) { viewModelScope.launch { prefsRepo.setMiniPlayerArch(v) } }
    fun setGridCardFrameStyle(v: GridCardFrameStyle) { viewModelScope.launch { prefsRepo.setGridCardFrameStyle(v) } }
    fun setHomeHeaderStyle(v: HomeHeaderStyle) { viewModelScope.launch { prefsRepo.setHomeHeaderStyle(v) } }
    fun setVisualizerStyle(v: VisualizerStyle) { viewModelScope.launch { prefsRepo.setVisualizerStyle(v) } }
    fun setNowPlayingButtonStyle(v: NowPlayingButtonStyle) { viewModelScope.launch { prefsRepo.setNowPlayingButtonStyle(v) } }
    fun setScreenTransitionStyle(v: ScreenTransitionStyle) { viewModelScope.launch { prefsRepo.setScreenTransitionStyle(v) } }
    fun setIconographyStyle(v: IconographyStyle) { viewModelScope.launch { prefsRepo.setIconographyStyle(v) } }
    fun submitIntroRouletteScore(score: Int) { viewModelScope.launch { prefsRepo.updateIntroRouletteHighScore(score) } }

    fun playMoodMix(mood: String) {
        val songs = allSongs.value
        if (songs.isEmpty()) return
        val counts = playCounts.value
        val mix = when (mood) {
            "Late Night" -> songs.sortedByDescending { if (it.genre.contains("R&B", true) || it.genre.contains("Lo-Fi", true) || it.genre.contains("Ambient", true)) 2 else 1 }.shuffled()
            "Morning Focus" -> songs.sortedBy { it.durationMs }.shuffled()
            "High Energy" -> songs.sortedByDescending { counts[it.id] ?: 0 }
            "Forgotten Gems" -> songs.filter { (counts[it.id] ?: 0) <= 1 }.ifEmpty { songs }.shuffled()
            else -> songs.shuffled()
        }.take(20)
        playbackController.playSongs(mix, 0, PlaybackSource.QUEUE)
    }

    fun findDuplicateOrTinyTracks(): List<Pair<SongEntity, String>> {
        val songs = allSongs.value
        val flagged = mutableListOf<Pair<SongEntity, String>>()
        val seenKeys = mutableSetOf<String>()
        songs.forEach { s ->
            val key = "${s.title.trim().lowercase()}|${s.artistName.trim().lowercase()}"
            if (!seenKeys.add(key)) {
                flagged.add(s to "Possible duplicate track")
            } else if (s.sizeBytes in 1L..750_000L) {
                flagged.add(s to "Low file size (${s.sizeBytes / 1024} KB)")
            } else if (s.durationMs in 1L..35_000L) {
                flagged.add(s to "Very short clip (${s.durationMs / 1000}s)")
            }
        }
        return flagged
    }
    fun setMinDurationSec(sec: Int) { viewModelScope.launch { prefsRepo.setMinDurationSec(sec) } }
    fun setReelsStartFromHighlight(enabled: Boolean) { viewModelScope.launch { prefsRepo.setReelsStartFromHighlight(enabled) } }
    fun setCrossfadeSec(sec: Int) { viewModelScope.launch { prefsRepo.setCrossfadeSec(sec) } }
    fun setReplayGain(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setReplayGainEnabled(enabled)
            playbackController.setReplayGain(enabled)
        }
    }
    fun mergeGenres(oldGenre: String, newGenre: String) {
        viewModelScope.launch {
            musicRepository.mergeOrRenameGenre(oldGenre, newGenre)
            _statusMessage.value = "Merged \"$oldGenre\" into \"$newGenre\""
        }
    }
    fun clearListeningHistory() {
        viewModelScope.launch {
            musicRepository.clearListeningHistory()
            _statusMessage.value = "Listening history cleared"
        }
    }
    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            val res = backupRepository.exportToUri(uri)
            _statusMessage.value = if (res.isSuccess) "Backup exported locally" else "Backup export failed"
        }
    }
    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            val res = backupRepository.importFromUri(uri)
            _statusMessage.value = if (res.isSuccess) "Backup restored" else "Backup import failed"
        }
    }
}

data class SearchResults(
    val songs: List<SongEntity> = emptyList(),
    val artists: List<ArtistEntity> = emptyList(),
    val albums: List<AlbumEntity> = emptyList(),
    val genres: List<GenreEntity> = emptyList(),
    val playlists: List<PlaylistEntity> = emptyList()
)
