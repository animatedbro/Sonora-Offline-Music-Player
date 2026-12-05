package com.sonora.player.playback

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.annotation.OptIn
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import com.google.android.gms.cast.framework.CastContext
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.widget.SonoraWidgetUpdater
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.UserPreferencesRepository
import com.sonora.player.data.repository.MusicRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class PlaybackUiState(
    val currentSong: SongEntity? = null,
    val queue: List<SongEntity> = emptyList(),
    val currentIndex: Int = 0,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerRemainingSec: Int? = null,
    val abLoopPointA: Long? = null,
    val abLoopPointB: Long? = null,
    val abLoopActive: Boolean = false,
    val isCasting: Boolean = false,
    val castDeviceName: String? = null
)

@Singleton
class PlaybackController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val musicRepository: MusicRepository,
    private val prefs: UserPreferencesRepository,
    private val audioEffectsManager: AudioEffectsManager,
    private val playEventLogger: PlayEventLogger,
    private val localCastHttpServer: LocalCastHttpServer
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    private var currentQueueSongs: List<SongEntity> = emptyList()
    private var sleepTimerJob: Job? = null
    private var progressJob: Job? = null
    private var castPlayer: CastPlayer? = null
    private var castInitialized = false

    @OptIn(UnstableApi::class)
    fun initCastIfAvailable() {
        if (castInitialized) return
        castInitialized = true
        runCatching {
            val castCtx = CastContext.getSharedInstance(context)
            val cp = CastPlayer(castCtx)
            castPlayer = cp
            cp.setSessionAvailabilityListener(object : SessionAvailabilityListener {
                override fun onCastSessionAvailable() {
                    val deviceName = runCatching {
                        castCtx.sessionManager.currentCastSession?.castDevice?.friendlyName
                    }.getOrNull() ?: "Chromecast"
                    _state.update { it.copy(isCasting = true, castDeviceName = deviceName) }
                    castCurrentTrack()
                }
                override fun onCastSessionUnavailable() {
                    localCastHttpServer.stop()
                    _state.update { it.copy(isCasting = false, castDeviceName = null) }
                }
            })
        }
    }

    @OptIn(UnstableApi::class)
    fun castCurrentTrack() {
        val cp = castPlayer ?: return
        if (!cp.isCastSessionAvailable) return
        val song = _state.value.currentSong ?: return
        val httpUrl = localCastHttpServer.registerTrack(song.id, song.contentUri, song.mimeType) ?: return
        mediaController?.pause()
        val item = MediaItem.Builder()
            .setMediaId(song.id.toString())
            .setUri(httpUrl)
            .setMimeType(song.mimeType.ifBlank { "audio/mpeg" })
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(song.title)
                    .setArtist(song.artistName)
                    .setAlbumTitle(song.albumName)
                    .build()
            )
            .build()
        cp.setMediaItem(item)
        cp.prepare()
        cp.play()
    }
    private val isUiForeground = MutableStateFlow(true)

    fun setUiForeground(foreground: Boolean) {
        isUiForeground.value = foreground
        if (foreground) {
            mediaController?.let { c ->
                _state.update {
                    it.copy(
                        positionMs = c.currentPosition.coerceAtLeast(0L),
                        durationMs = it.currentSong?.durationMs ?: c.duration.coerceAtLeast(0L)
                    )
                }
            }
        }
    }

    init {
        connectController()
    }

    private fun connectController() {
        val token = SessionToken(context, ComponentName(context, SonoraMediaService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            val controller = runCatching { future.get() }.getOrNull() ?: return@addListener
            mediaController = controller
            attachListener(controller)
            restoreLastQueueIfEmpty(controller)
            startProgressTicker()
        }, ContextCompat.getMainExecutor(context))
    }

    private fun attachListener(controller: MediaController) {
        controller.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                val s = _state.value.currentSong
                SonoraWidgetUpdater.updateAll(context, s?.title ?: "Sonora", s?.artistName ?: "Offline Library", isPlaying, s?.albumArtUri)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                syncStateFromController(controller)
            }

            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                _state.update { it.copy(shuffleEnabled = shuffleModeEnabled) }
            }

            override fun onRepeatModeChanged(repeatMode: Int) {
                _state.update { it.copy(repeatMode = repeatMode) }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                syncStateFromController(controller)
            }
        })
        syncStateFromController(controller)
    }

    private fun restoreLastQueueIfEmpty(controller: MediaController) {
        if (controller.mediaItemCount > 0) return
        scope.launch {
            val snap = prefs.getSnapshot()
            controller.shuffleModeEnabled = if (snap.persistentShuffleEnabled) snap.shuffleEnabled else false
            controller.repeatMode = snap.repeatMode
            val ids = snap.lastQueueIds.split(",").mapNotNull { it.toLongOrNull() }
            if (ids.isEmpty()) return@launch
            val map = musicRepository.getSongsByIds(ids).associateBy { it.id }
            val restored = ids.mapNotNull { map[it] }
            if (restored.isEmpty()) return@launch
            currentQueueSongs = restored
            val items = restored.map { it.toMediaItem() }
            val startIdx = snap.lastQueueIndex.coerceIn(0, items.lastIndex)
            controller.setMediaItems(items, startIdx, snap.lastPositionMs)
            controller.prepare()
            controller.playWhenReady = false
            syncStateFromController(controller)
        }
    }

    private fun syncStateFromController(controller: MediaController) {
        val idx = controller.currentMediaItemIndex
        val currentId = controller.currentMediaItem?.mediaId?.toLongOrNull()
        val song = currentQueueSongs.getOrNull(idx) ?: currentQueueSongs.firstOrNull { it.id == currentId }
        SonoraWidgetUpdater.updateAll(context, song?.title ?: "Sonora", song?.artistName ?: "Offline Library", controller.isPlaying, song?.albumArtUri)
        _state.update {
            it.copy(
                currentSong = song,
                queue = currentQueueSongs,
                currentIndex = idx.coerceAtLeast(0),
                isPlaying = controller.isPlaying,
                positionMs = controller.currentPosition.coerceAtLeast(0L),
                durationMs = (song?.durationMs ?: controller.duration).coerceAtLeast(0L),
                shuffleEnabled = controller.shuffleModeEnabled,
                repeatMode = controller.repeatMode,
                playbackSpeed = controller.playbackParameters.speed
            )
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                val c = mediaController
                val curState = _state.value
                if (c != null && c.isPlaying && (isUiForeground.value || curState.abLoopActive)) {
                    val pos = c.currentPosition.coerceAtLeast(0L)
                    if (curState.abLoopActive && curState.abLoopPointA != null && curState.abLoopPointB != null) {
                        if (pos >= curState.abLoopPointB) {
                            c.seekTo(curState.abLoopPointA)
                        }
                    }
                    if (pos != curState.positionMs) {
                        _state.update {
                            it.copy(
                                positionMs = pos,
                                durationMs = it.currentSong?.durationMs ?: c.duration.coerceAtLeast(0L)
                            )
                        }
                    }
                    delay(100L)
                } else {
                    delay(600L)
                }
            }
        }
    }

    fun playSongs(
        songs: List<SongEntity>,
        startIndex: Int = 0,
        source: PlaybackSource = PlaybackSource.QUEUE,
        startPositionMs: Long = 0L
    ) {
        if (songs.isEmpty()) return
        val controller = mediaController ?: return
        playEventLogger.onTrackStoppedOrSwiped()
        controller.sendCustomCommand(
            SessionCommand(SonoraMediaService.CMD_SET_SOURCE, Bundle.EMPTY),
            Bundle().apply { putString(SonoraMediaService.ARG_SOURCE, source.name) }
        )
        currentQueueSongs = songs
        val idx = startIndex.coerceIn(0, songs.lastIndex)
        controller.setMediaItems(songs.map { it.toMediaItem() }, idx, startPositionMs)
        controller.prepare()
        controller.play()
        syncStateFromController(controller)
    }

    fun playSingleWithPreload(
        current: SongEntity,
        next: SongEntity?,
        source: PlaybackSource,
        startPositionMs: Long = 0L
    ) {
        val list = if (next != null && next.id != current.id) listOf(current, next) else listOf(current)
        playSongs(list, startIndex = 0, source = source, startPositionMs = startPositionMs)
    }

    fun togglePlayPause() {
        val c = mediaController ?: return
        if (c.isPlaying) c.pause() else {
            if (c.playbackState == Player.STATE_IDLE) c.prepare()
            c.play()
        }
    }

    fun pause() {
        mediaController?.pause()
    }

    fun skipNext() {
        playEventLogger.onTrackStoppedOrSwiped()
        mediaController?.seekToNextMediaItem()
    }

    fun skipPrevious() {
        playEventLogger.onTrackStoppedOrSwiped()
        val c = mediaController ?: return
        if (c.currentPosition > 3000L) c.seekTo(0L) else c.seekToPreviousMediaItem()
    }

    fun seekTo(positionMs: Long) {
        mediaController?.seekTo(positionMs.coerceAtLeast(0L))
        _state.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
    }

    fun toggleShuffle() {
        val c = mediaController ?: return
        val next = !c.shuffleModeEnabled
        c.shuffleModeEnabled = next
        scope.launch { prefs.setShuffleEnabled(next) }
    }

    fun cycleRepeatMode() {
        val c = mediaController ?: return
        val next = when (c.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        c.repeatMode = next
        scope.launch { prefs.setRepeatMode(next) }
    }

    fun setPlaybackSpeed(speed: Float) {
        mediaController?.setPlaybackSpeed(speed)
        _state.update { it.copy(playbackSpeed = speed) }
    }

    fun playNextInQueue(song: SongEntity) {
        val c = mediaController ?: return
        if (currentQueueSongs.isEmpty()) {
            playSongs(listOf(song), 0, PlaybackSource.QUEUE)
            return
        }
        val insertIdx = (c.currentMediaItemIndex + 1).coerceAtMost(currentQueueSongs.size)
        val mutable = currentQueueSongs.toMutableList()
        mutable.add(insertIdx, song)
        currentQueueSongs = mutable
        c.addMediaItem(insertIdx, song.toMediaItem())
        syncStateFromController(c)
    }

    fun addToQueue(song: SongEntity) {
        val c = mediaController ?: return
        if (currentQueueSongs.isEmpty()) {
            playSongs(listOf(song), 0, PlaybackSource.QUEUE)
            return
        }
        currentQueueSongs = currentQueueSongs + song
        c.addMediaItem(song.toMediaItem())
        syncStateFromController(c)
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val c = mediaController ?: return
        if (fromIndex !in currentQueueSongs.indices || toIndex !in currentQueueSongs.indices) return
        val mutable = currentQueueSongs.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        currentQueueSongs = mutable
        c.moveMediaItem(fromIndex, toIndex)
        syncStateFromController(c)
    }

    fun jumpToQueueIndex(index: Int) {
        val c = mediaController ?: return
        if (index in currentQueueSongs.indices) {
            c.seekToDefaultPosition(index)
            c.play()
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        mediaController?.volume = 1.0f
        if (minutes == null || minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        sleepTimerJob = scope.launch {
            var remaining = minutes * 60
            val fadeEnabled = prefs.getSnapshot().sleepFadeOutEnabled
            while (remaining > 0) {
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
                if (fadeEnabled && remaining <= 10) {
                    mediaController?.volume = (remaining / 10f).coerceIn(0.05f, 1.0f)
                }
                delay(1000L)
                remaining--
            }
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            mediaController?.pause()
            mediaController?.volume = 1.0f
        }
    }

    fun setAbPointA() {
        val pos = mediaController?.currentPosition?.coerceAtLeast(0L) ?: return
        _state.update { it.copy(abLoopPointA = pos) }
    }

    fun setAbPointB() {
        val pos = mediaController?.currentPosition?.coerceAtLeast(0L) ?: return
        _state.update {
            val a = it.abLoopPointA ?: 0L
            val validB = if (pos > a + 500L) pos else a + 2000L
            it.copy(abLoopPointA = a, abLoopPointB = validB, abLoopActive = true)
        }
    }

    fun clearAbLoop() {
        _state.update { it.copy(abLoopPointA = null, abLoopPointB = null, abLoopActive = false) }
    }

    fun getEqualizerState(): EqualizerState = audioEffectsManager.getEqualizerState()
    fun setEqualizerEnabled(enabled: Boolean) = audioEffectsManager.setEqualizerEnabled(enabled)
    fun setBandLevel(band: Int, levelMb: Short) = audioEffectsManager.setBandLevel(band, levelMb)
    fun applyPreset(index: Int) = audioEffectsManager.applyPreset(index)
    fun setReplayGain(enabled: Boolean) = audioEffectsManager.setReplayGainEnabled(enabled)
    fun setGaplessPlayback(enabled: Boolean) {
        mediaController?.sendCustomCommand(
            SessionCommand(SonoraMediaService.CMD_SET_GAPLESS, Bundle.EMPTY),
            Bundle().apply { putBoolean(SonoraMediaService.ARG_GAPLESS, enabled) }
        )
    }

    private fun SongEntity.toMediaItem(): MediaItem {
        val extras = Bundle().apply { putLong("durationMs", durationMs) }
        val metadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtist(artistName)
            .setAlbumTitle(albumName)
            .setArtworkUri(albumArtUri?.let { Uri.parse(it) })
            .setExtras(extras)
            .build()
        return MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(contentUri)
            .setMediaMetadata(metadata)
            .build()
    }
}
