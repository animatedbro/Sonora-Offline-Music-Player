package com.sonora.player.playback

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import com.sonora.player.MainActivity
import com.sonora.player.data.local.dao.SongDao
import com.sonora.player.data.local.entity.PlaybackSource
import com.sonora.player.data.local.entity.SongEntity
import com.sonora.player.data.preferences.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SonoraMediaService : MediaLibraryService() {

    @Inject lateinit var playEventLogger: PlayEventLogger
    @Inject lateinit var audioEffectsManager: AudioEffectsManager
    @Inject lateinit var prefs: UserPreferencesRepository
    @Inject lateinit var songDao: SongDao

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var player: ExoPlayer
    private var mediaLibrarySession: MediaLibrarySession? = null
    private var currentSource: PlaybackSource = PlaybackSource.QUEUE

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val renderersFactory = object : DefaultRenderersFactory(this) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setEnableFloatOutput(true)
                    .setEnableAudioTrackPlaybackParams(true)
                    .build()
            }
        }.setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)

        player = ExoPlayer.Builder(this, renderersFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        serviceScope.launch {
            val snapshot = prefs.getSnapshot()
            audioEffectsManager.setReplayGainEnabled(snapshot.replayGainEnabled)
        }

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioEffectsManager.attachToAudioSession(audioSessionId)
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val songId = mediaItem?.mediaId?.toLongOrNull() ?: return
                val dur = mediaItem.mediaMetadata.extras?.getLong("durationMs") ?: player.duration.coerceAtLeast(0L)
                val isRepeat = reason == Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO || isRepeat) {
                    playEventLogger.onTrackCompleted()
                }
                playEventLogger.onTrackStarted(
                    songId = songId,
                    durationMs = dur,
                    source = currentSource,
                    isPlaying = player.isPlaying,
                    forceNewSession = isRepeat
                )
                persistQueueSnapshot()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                playEventLogger.onIsPlayingChanged(isPlaying)
                if (!isPlaying) persistQueueSnapshot()
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    playEventLogger.onTrackCompleted()
                }
            }
        })

        val launchIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            player,
            object : MediaLibrarySession.Callback {
                override fun onConnect(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): MediaSession.ConnectionResult {
                    val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_AND_LIBRARY_COMMANDS.buildUpon()
                        .add(SessionCommand(CMD_SET_SOURCE, Bundle.EMPTY))
                        .add(SessionCommand(CMD_SET_GAPLESS, Bundle.EMPTY))
                        .build()
                    return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                        .setAvailableSessionCommands(sessionCommands)
                        .build()
                }

                override fun onCustomCommand(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    customCommand: SessionCommand,
                    args: Bundle
                ): ListenableFuture<SessionResult> {
                    when (customCommand.customAction) {
                        CMD_SET_SOURCE -> {
                            val src = args.getString(ARG_SOURCE)?.let {
                                runCatching { PlaybackSource.valueOf(it) }.getOrNull()
                            } ?: PlaybackSource.QUEUE
                            currentSource = src
                        }
                        CMD_SET_GAPLESS -> {
                            val enabled = args.getBoolean(ARG_GAPLESS, true)
                            player.pauseAtEndOfMediaItems = !enabled
                        }
                    }
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }

                override fun onGetLibraryRoot(
                    session: MediaLibrarySession,
                    browser: MediaSession.ControllerInfo,
                    params: LibraryParams?
                ): ListenableFuture<LibraryResult<MediaItem>> {
                    val rootItem = MediaItem.Builder()
                        .setMediaId(ROOT_ID)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle("Sonora")
                                .setIsBrowsable(true)
                                .setIsPlayable(false)
                                .build()
                        )
                        .build()
                    return Futures.immediateFuture(LibraryResult.ofItem(rootItem, params))
                }

                override fun onGetChildren(
                    session: MediaLibrarySession,
                    browser: MediaSession.ControllerInfo,
                    parentId: String,
                    page: Int,
                    pageSize: Int,
                    params: LibraryParams?
                ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> {
                    val future = SettableFuture.create<LibraryResult<ImmutableList<MediaItem>>>()
                    serviceScope.launch(Dispatchers.IO) {
                        val minMs = prefs.getSnapshot().minDurationSec * 1000L
                        val items: List<MediaItem> = when {
                            parentId == ROOT_ID -> listOf(
                                browsableFolder(NODE_SONGS, "All Songs"),
                                browsableFolder(NODE_LIKED, "Liked Songs"),
                                browsableFolder(NODE_ALBUMS, "Albums"),
                                browsableFolder(NODE_ARTISTS, "Artists")
                            )
                            parentId == NODE_SONGS -> {
                                songDao.getVisibleSongsSync(minMs).map { it.toPlayableMediaItem() }
                            }
                            parentId == NODE_LIKED -> {
                                songDao.observeLikedSongs().first().map { it.toPlayableMediaItem() }
                            }
                            parentId == NODE_ALBUMS -> {
                                songDao.observeAlbums().first().map { album ->
                                    browsableFolder("$PREFIX_ALBUM${album.id}", album.title, album.artistName)
                                }
                            }
                            parentId == NODE_ARTISTS -> {
                                songDao.observeArtists().first().map { artist ->
                                    browsableFolder("$PREFIX_ARTIST${artist.name}", artist.name, "${artist.songCount} songs")
                                }
                            }
                            parentId.startsWith(PREFIX_ALBUM) -> {
                                val albumId = parentId.removePrefix(PREFIX_ALBUM).toLongOrNull() ?: -1L
                                songDao.observeSongsByAlbum(albumId).first().map { it.toPlayableMediaItem() }
                            }
                            parentId.startsWith(PREFIX_ARTIST) -> {
                                val artistName = parentId.removePrefix(PREFIX_ARTIST)
                                songDao.observeSongsByArtist(artistName).first().map { it.toPlayableMediaItem() }
                            }
                            else -> emptyList()
                        }
                        val paged = if (pageSize > 0) {
                            val from = (page * pageSize).coerceAtMost(items.size)
                            val to = ((page + 1) * pageSize).coerceAtMost(items.size)
                            items.subList(from, to)
                        } else items
                        future.set(LibraryResult.ofItemList(ImmutableList.copyOf(paged), params))
                    }
                    return future
                }

                override fun onAddMediaItems(
                    mediaSession: MediaSession,
                    controller: MediaSession.ControllerInfo,
                    mediaItems: MutableList<MediaItem>
                ): ListenableFuture<MutableList<MediaItem>> {
                    val future = SettableFuture.create<MutableList<MediaItem>>()
                    serviceScope.launch(Dispatchers.IO) {
                        val ids = mediaItems.mapNotNull { it.mediaId.toLongOrNull() }
                        val byId = if (ids.isEmpty()) emptyMap() else songDao.getSongsByIds(ids).associateBy { it.id }
                        val resolved = mediaItems.map { item ->
                            val song = item.mediaId.toLongOrNull()?.let { byId[it] }
                            song?.toPlayableMediaItem() ?: item
                        }.toMutableList()
                        future.set(resolved)
                    }
                    return future
                }
            }
        ).setSessionActivity(launchIntent).build()
    }

    private fun browsableFolder(id: String, title: String, subtitle: String? = null): MediaItem =
        MediaItem.Builder()
            .setMediaId(id)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setSubtitle(subtitle)
                    .setIsBrowsable(true)
                    .setIsPlayable(false)
                    .build()
            )
            .build()

    private fun SongEntity.toPlayableMediaItem(): MediaItem =
        MediaItem.Builder()
            .setMediaId(id.toString())
            .setUri(Uri.parse(contentUri))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtist(artistName)
                    .setAlbumTitle(albumName)
                    .setArtworkUri(albumArtUri?.takeIf { it.isNotBlank() }?.let { Uri.parse(it) })
                    .setIsBrowsable(false)
                    .setIsPlayable(true)
                    .setExtras(Bundle().apply { putLong("durationMs", durationMs) })
                    .build()
            )
            .build()

    private fun persistQueueSnapshot() {
        val ids = (0 until player.mediaItemCount).mapNotNull {
            player.getMediaItemAt(it).mediaId.toLongOrNull()
        }
        val idx = player.currentMediaItemIndex
        val pos = player.currentPosition.coerceAtLeast(0L)
        serviceScope.launch(Dispatchers.IO) {
            prefs.savePlaybackState(ids, idx, pos)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? = mediaLibrarySession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = mediaLibrarySession?.player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        playEventLogger.onTrackStoppedOrSwiped()
        persistQueueSnapshot()
        audioEffectsManager.release()
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CMD_SET_SOURCE = "com.sonora.player.SET_SOURCE"
        const val ARG_SOURCE = "source"
        const val CMD_SET_GAPLESS = "com.sonora.player.SET_GAPLESS"
        const val ARG_GAPLESS = "gapless"

        private const val ROOT_ID = "sonora_root"
        private const val NODE_SONGS = "sonora_songs"
        private const val NODE_LIKED = "sonora_liked"
        private const val NODE_ALBUMS = "sonora_albums"
        private const val NODE_ARTISTS = "sonora_artists"
        private const val PREFIX_ALBUM = "sonora_album_"
        private const val PREFIX_ARTIST = "sonora_artist_"
    }
}
