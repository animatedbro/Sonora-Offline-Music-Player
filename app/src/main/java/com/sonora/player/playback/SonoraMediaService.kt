package com.sonora.player.playback

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.TrackSelectionParameters.AudioOffloadPreferences
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.sonora.player.MainActivity
import com.sonora.player.data.local.entity.PlaybackSource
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
class SonoraMediaService : MediaSessionService() {

    @Inject lateinit var playEventLogger: PlayEventLogger
    @Inject lateinit var audioEffectsManager: AudioEffectsManager
    @Inject lateinit var prefs: UserPreferencesRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var player: ExoPlayer
    private var mediaSession: MediaSession? = null
    private var currentSource: PlaybackSource = PlaybackSource.QUEUE

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val trackSelector = DefaultTrackSelector(this).apply {
            setParameters(
                buildUponParameters()
                    .setAudioOffloadPreferences(
                        AudioOffloadPreferences.Builder()
                            .setAudioOffloadMode(AudioOffloadPreferences.AUDIO_OFFLOAD_MODE_ENABLED)
                            .setIsGaplessSupportRequired(false)
                            .build()
                    )
                    .build()
            )
        }
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15_000, 30_000, 1_000, 2_000)
            .build()

        player = ExoPlayer.Builder(this)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, true) // Handles audio focus + calls automatically
            .setHandleAudioBecomingNoisy(true) // Auto-pause on headphone/Bluetooth unplug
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

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(launchIntent)
            .setCallback(object : MediaSession.Callback {
                override fun onConnect(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): MediaSession.ConnectionResult {
                    val sessionCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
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
            })
            .build()
    }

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

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val p = mediaSession?.player
        if (p == null || !p.playWhenReady || p.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        playEventLogger.onTrackStoppedOrSwiped()
        persistQueueSnapshot()
        audioEffectsManager.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CMD_SET_SOURCE = "com.sonora.player.SET_SOURCE"
        const val ARG_SOURCE = "source"
        const val CMD_SET_GAPLESS = "com.sonora.player.SET_GAPLESS"
        const val ARG_GAPLESS = "gapless" 
    }
}
