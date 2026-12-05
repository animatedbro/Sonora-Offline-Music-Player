package com.sonora.player.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sonora.player.ui.theme.AppColorScheme
import com.sonora.player.ui.theme.AppFontStyle
import com.sonora.player.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sonora_prefs")

enum class ProgressBarStyle(val label: String) {
    NORMAL("Normal"),
    WAVY("Wavy"),
    ROUNDED("Rounded"),
    THIN("Thin"),
    THICK("Thick"),
    GRADIENT("Gradient")
}

enum class ArtworkCornerStyle(val label: String) {
    SHARP("Sharp"),
    SOFT("Soft"),
    VINYL_CIRCLE("Vinyl")
}

enum class NowPlayingStyle(val label: String) {
    DEFAULT("Default"),
    BUBBLY_POP("Bubbly Art Pop"),
    ARTISTIC_GALLERY("Artistic Aesthetic"),
    JAP_RNB("Jap R&B"),
    M3_EXPRESSIVE("Material 3 Expressive")
}

enum class HoldToBrowseStyle(val label: String) {
    DEFAULT("Default"),
    REDESIGN("Bubbly Pop"),
    NEON_WAVE("Neon Synthwave"),
    EDITORIAL_POSTER("Editorial Poster")
}

enum class ArtworkMotionStyle(val label: String) {
    BREATHING("Breathing"),
    SLOW_SPIN("Spinning"),
    STATIC("Static")
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val appSkin: AppSkin = AppSkin.DEFAULT,
    val appColorScheme: AppColorScheme = AppColorScheme.DEFAULT,
    val minDurationSec: Int = 30,
    val reelsStartFromHighlight: Boolean = false,
    val crossfadeSec: Int = 0,
    val replayGainEnabled: Boolean = false,
    val shuffleEnabled: Boolean = false,
    val repeatMode: Int = 0,
    val nowPlayingStyle: NowPlayingStyle = NowPlayingStyle.DEFAULT,
    val progressBarStyle: ProgressBarStyle = ProgressBarStyle.WAVY,
    val artworkCornerStyle: ArtworkCornerStyle = ArtworkCornerStyle.SOFT,
    val artworkMotionStyle: ArtworkMotionStyle = ArtworkMotionStyle.BREATHING,
    val hapticsEnabled: Boolean = true,
    val compactSongRows: Boolean = false,
    val holdToBrowseStyle: HoldToBrowseStyle = HoldToBrowseStyle.REDESIGN,
    val appFontStyle: AppFontStyle = AppFontStyle.EDITORIAL_SERIF,
    val showRowArtwork: Boolean = true,
    val keepScreenOnNowPlaying: Boolean = false,
    val shakeToSkip: Boolean = false,
    val showTrackDuration: Boolean = true,
    val gaplessPlayback: Boolean = true,
    val autoResumeOnLaunch: Boolean = false,
    val smartPreviousRestart: Boolean = true,
    val reelsDoubleTapLike: Boolean = true,
    val showGenreTags: Boolean = true,
    val showQualityBadgesOnPlayer: Boolean = true,
    val chromecastEnabled: Boolean = true,
    val animatedLyricsEnabled: Boolean = true,
    val lyricBlurEnabled: Boolean = true,
    val lyricBlurStrength: Float = 2.5f,
    val persistentShuffleEnabled: Boolean = true,
    val lyricSyncOffsets: Map<Long, Long> = emptyMap(),
    val confirmDestructiveActions: Boolean = true,
    val autoBackupEnabled: Boolean = true,
    val pauseOnVolumeZero: Boolean = false,
    val sleepFadeOutEnabled: Boolean = true,
    val abLoopEnabled: Boolean = true,
    val showMoodPillsOnHome: Boolean = true,
    val miniWrappedEnabled: Boolean = true,
    val introRouletteEnabled: Boolean = true,
    val playlistPortraitReactionEnabled: Boolean = true,
    val introRouletteHighScore: Int = 0,
    val customMusicFolders: List<String> = emptyList(),
    val bottomNavStyle: BottomNavStyle = BottomNavStyle.DEFAULT,
    val songRowStyle: SongRowStyle = SongRowStyle.DEFAULT,
    val backgroundAtmosphere: BackgroundAtmosphere = BackgroundAtmosphere.DEFAULT,
    val miniPlayerArch: MiniPlayerArch = MiniPlayerArch.DEFAULT,
    val gridCardFrameStyle: GridCardFrameStyle = GridCardFrameStyle.DEFAULT,
    val homeHeaderStyle: HomeHeaderStyle = HomeHeaderStyle.DEFAULT,
    val visualizerStyle: VisualizerStyle = VisualizerStyle.DEFAULT,
    val nowPlayingButtonStyle: NowPlayingButtonStyle = NowPlayingButtonStyle.DEFAULT,
    val screenTransitionStyle: ScreenTransitionStyle = ScreenTransitionStyle.DEFAULT,
    val iconographyStyle: IconographyStyle = IconographyStyle.DEFAULT,
    val songSortOption: String = "TITLE",
    val songFilterChip: String = "ALL",
    val songsGridView: Boolean = false,
    val dailyPackEnabled: Boolean = true,
    val lastOpenedPackDate: String = "",
    val lastQueueIds: String = "",
    val lastQueueIndex: Int = 0,
    val lastPositionMs: Long = 0L,
    val lastBackgroundedAtMs: Long = 0L
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val APP_SKIN = stringPreferencesKey("app_skin")
        val CUSTOM_MUSIC_FOLDERS = stringSetPreferencesKey("custom_music_folders")
        val APP_COLOR_SCHEME = stringPreferencesKey("app_color_scheme")
        val MIN_DURATION_SEC = intPreferencesKey("min_duration_sec")
        val REELS_HIGHLIGHT = booleanPreferencesKey("reels_start_highlight")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val REPLAY_GAIN = booleanPreferencesKey("replay_gain")
        val SHUFFLE_ENABLED = booleanPreferencesKey("shuffle_enabled")
        val REPEAT_MODE = intPreferencesKey("repeat_mode")
        val NOW_PLAYING_STYLE = stringPreferencesKey("now_playing_style")
        val PROGRESS_STYLE = stringPreferencesKey("progress_bar_style")
        val ARTWORK_CORNER = stringPreferencesKey("artwork_corner_style")
        val ARTWORK_MOTION = stringPreferencesKey("artwork_motion_style")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val COMPACT_ROWS = booleanPreferencesKey("compact_song_rows")
        val HOLD_TO_BROWSE = stringPreferencesKey("hold_to_browse_style")
        val APP_FONT_STYLE = stringPreferencesKey("app_font_style")
        val SHOW_ROW_ARTWORK = booleanPreferencesKey("show_row_artwork")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on_now_playing")
        val SHAKE_TO_SKIP = booleanPreferencesKey("shake_to_skip")
        val SHOW_TRACK_DURATION = booleanPreferencesKey("show_track_duration")
        val GAPLESS_PLAYBACK = booleanPreferencesKey("gapless_playback")
        val AUTO_RESUME = booleanPreferencesKey("auto_resume_on_launch")
        val SMART_PREV = booleanPreferencesKey("smart_previous_restart")
        val REELS_DOUBLE_TAP = booleanPreferencesKey("reels_double_tap_like")
        val SHOW_GENRE_TAGS = booleanPreferencesKey("show_genre_tags")
        val SHOW_QUALITY_BADGES = booleanPreferencesKey("show_quality_badges")
        val CHROMECAST_ENABLED = booleanPreferencesKey("chromecast_enabled")
        val ANIMATED_LYRICS = booleanPreferencesKey("animated_lyrics_enabled")
        val LYRIC_BLUR = booleanPreferencesKey("lyric_blur_enabled")
        val LYRIC_BLUR_STRENGTH = floatPreferencesKey("lyric_blur_strength")
        val PERSISTENT_SHUFFLE = booleanPreferencesKey("persistent_shuffle_enabled")
        val LYRIC_SYNC_OFFSETS = stringPreferencesKey("lyric_sync_offsets")
        val CONFIRM_DESTRUCTIVE = booleanPreferencesKey("confirm_destructive")
        val AUTO_BACKUP = booleanPreferencesKey("auto_backup_enabled")
        val PAUSE_VOL_ZERO = booleanPreferencesKey("pause_on_volume_zero")
        val SLEEP_FADE_OUT = booleanPreferencesKey("sleep_fade_out_enabled")
        val AB_LOOP_ENABLED = booleanPreferencesKey("ab_loop_enabled")
        val SHOW_MOOD_PILLS = booleanPreferencesKey("show_mood_pills_on_home")
        val MINI_WRAPPED_ENABLED = booleanPreferencesKey("mini_wrapped_enabled")
        val INTRO_ROULETTE_ENABLED = booleanPreferencesKey("intro_roulette_enabled")
        val PLAYLIST_PORTRAIT_REACTION = booleanPreferencesKey("playlist_portrait_reaction_enabled")
        val INTRO_ROULETTE_HIGH = intPreferencesKey("intro_roulette_high_score")
        val BOTTOM_NAV_STYLE = stringPreferencesKey("bottom_nav_style")
        val SONG_ROW_STYLE = stringPreferencesKey("song_row_style")
        val BG_ATMOSPHERE = stringPreferencesKey("bg_atmosphere")
        val MINI_PLAYER_ARCH = stringPreferencesKey("mini_player_arch")
        val GRID_CARD_FRAME = stringPreferencesKey("grid_card_frame")
        val HOME_HEADER_STYLE = stringPreferencesKey("home_header_style")
        val VISUALIZER_STYLE = stringPreferencesKey("visualizer_style")
        val NP_BUTTON_STYLE = stringPreferencesKey("np_button_style")
        val SCREEN_TRANSITION = stringPreferencesKey("screen_transition")
        val ICONOGRAPHY_STYLE = stringPreferencesKey("iconography_style")
        val SONG_SORT = stringPreferencesKey("song_sort_option")
        val SONG_FILTER = stringPreferencesKey("song_filter_chip")
        val SONGS_GRID = booleanPreferencesKey("songs_grid_view")
        val DAILY_PACK_ENABLED = booleanPreferencesKey("daily_pack_enabled")
        val LAST_OPENED_PACK_DATE = stringPreferencesKey("last_opened_pack_date")
        val LAST_QUEUE_IDS = stringPreferencesKey("last_queue_ids")
        val LAST_QUEUE_INDEX = intPreferencesKey("last_queue_index")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val LAST_BG_AT_MS = longPreferencesKey("last_bg_at_ms")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.DARK,
            appSkin = prefs[Keys.APP_SKIN]?.let { runCatching { AppSkin.valueOf(it) }.getOrNull() } ?: AppSkin.DEFAULT,
            appColorScheme = prefs[Keys.APP_COLOR_SCHEME]?.let { runCatching { AppColorScheme.valueOf(it) }.getOrNull() }
                ?: AppColorScheme.DEFAULT,
            minDurationSec = prefs[Keys.MIN_DURATION_SEC] ?: 30,
            reelsStartFromHighlight = prefs[Keys.REELS_HIGHLIGHT] ?: false,
            crossfadeSec = prefs[Keys.CROSSFADE_SEC] ?: 0,
            replayGainEnabled = prefs[Keys.REPLAY_GAIN] ?: false,
            shuffleEnabled = prefs[Keys.SHUFFLE_ENABLED] ?: false,
            repeatMode = prefs[Keys.REPEAT_MODE] ?: 0,
            nowPlayingStyle = prefs[Keys.NOW_PLAYING_STYLE]?.let { runCatching { NowPlayingStyle.valueOf(it) }.getOrNull() } ?: NowPlayingStyle.DEFAULT,
            progressBarStyle = prefs[Keys.PROGRESS_STYLE]?.let { runCatching { ProgressBarStyle.valueOf(it) }.getOrNull() }
                ?: ProgressBarStyle.WAVY,
            artworkCornerStyle = prefs[Keys.ARTWORK_CORNER]?.let { runCatching { ArtworkCornerStyle.valueOf(it) }.getOrNull() }
                ?: ArtworkCornerStyle.SOFT,
            artworkMotionStyle = prefs[Keys.ARTWORK_MOTION]?.let { runCatching { ArtworkMotionStyle.valueOf(it) }.getOrNull() }
                ?: ArtworkMotionStyle.BREATHING,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            compactSongRows = prefs[Keys.COMPACT_ROWS] ?: false,
            holdToBrowseStyle = prefs[Keys.HOLD_TO_BROWSE]?.let { runCatching { HoldToBrowseStyle.valueOf(it) }.getOrNull() }
                ?: HoldToBrowseStyle.REDESIGN,
            appFontStyle = prefs[Keys.APP_FONT_STYLE]?.let { runCatching { AppFontStyle.valueOf(it) }.getOrNull() }
                ?: AppFontStyle.EDITORIAL_SERIF,
            showRowArtwork = prefs[Keys.SHOW_ROW_ARTWORK] ?: true,
            keepScreenOnNowPlaying = prefs[Keys.KEEP_SCREEN_ON] ?: false,
            shakeToSkip = prefs[Keys.SHAKE_TO_SKIP] ?: false,
            showTrackDuration = prefs[Keys.SHOW_TRACK_DURATION] ?: true,
            gaplessPlayback = prefs[Keys.GAPLESS_PLAYBACK] ?: true,
            autoResumeOnLaunch = prefs[Keys.AUTO_RESUME] ?: false,
            smartPreviousRestart = prefs[Keys.SMART_PREV] ?: true,
            reelsDoubleTapLike = prefs[Keys.REELS_DOUBLE_TAP] ?: true,
            showGenreTags = prefs[Keys.SHOW_GENRE_TAGS] ?: true,
            showQualityBadgesOnPlayer = prefs[Keys.SHOW_QUALITY_BADGES] ?: true,
            chromecastEnabled = prefs[Keys.CHROMECAST_ENABLED] ?: true,
            animatedLyricsEnabled = prefs[Keys.ANIMATED_LYRICS] ?: true,
            lyricBlurEnabled = prefs[Keys.LYRIC_BLUR] ?: true,
            lyricBlurStrength = prefs[Keys.LYRIC_BLUR_STRENGTH] ?: 2.5f,
            persistentShuffleEnabled = prefs[Keys.PERSISTENT_SHUFFLE] ?: true,
            lyricSyncOffsets = (prefs[Keys.LYRIC_SYNC_OFFSETS] ?: "")
                .split(";")
                .mapNotNull { entry ->
                    val parts = entry.split(":")
                    if (parts.size == 2) {
                        val id = parts[0].toLongOrNull()
                        val off = parts[1].toLongOrNull()
                        if (id != null && off != null) id to off else null
                    } else null
                }.toMap(),
            confirmDestructiveActions = prefs[Keys.CONFIRM_DESTRUCTIVE] ?: true,
            autoBackupEnabled = prefs[Keys.AUTO_BACKUP] ?: true,
            pauseOnVolumeZero = prefs[Keys.PAUSE_VOL_ZERO] ?: false,
            sleepFadeOutEnabled = prefs[Keys.SLEEP_FADE_OUT] ?: true,
            abLoopEnabled = prefs[Keys.AB_LOOP_ENABLED] ?: true,
            showMoodPillsOnHome = prefs[Keys.SHOW_MOOD_PILLS] ?: true,
            miniWrappedEnabled = prefs[Keys.MINI_WRAPPED_ENABLED] ?: true,
            introRouletteEnabled = prefs[Keys.INTRO_ROULETTE_ENABLED] ?: true,
            playlistPortraitReactionEnabled = prefs[Keys.PLAYLIST_PORTRAIT_REACTION] ?: true,
            introRouletteHighScore = prefs[Keys.INTRO_ROULETTE_HIGH] ?: 0,
            customMusicFolders = (prefs[Keys.CUSTOM_MUSIC_FOLDERS] ?: emptySet()).sorted(),
            bottomNavStyle = prefs[Keys.BOTTOM_NAV_STYLE]?.let { runCatching { BottomNavStyle.valueOf(it) }.getOrNull() } ?: BottomNavStyle.DEFAULT,
            songRowStyle = prefs[Keys.SONG_ROW_STYLE]?.let { runCatching { SongRowStyle.valueOf(it) }.getOrNull() } ?: SongRowStyle.DEFAULT,
            backgroundAtmosphere = prefs[Keys.BG_ATMOSPHERE]?.let { runCatching { BackgroundAtmosphere.valueOf(it) }.getOrNull() } ?: BackgroundAtmosphere.DEFAULT,
            miniPlayerArch = prefs[Keys.MINI_PLAYER_ARCH]?.let { runCatching { MiniPlayerArch.valueOf(it) }.getOrNull() } ?: MiniPlayerArch.DEFAULT,
            gridCardFrameStyle = prefs[Keys.GRID_CARD_FRAME]?.let { runCatching { GridCardFrameStyle.valueOf(it) }.getOrNull() } ?: GridCardFrameStyle.DEFAULT,
            homeHeaderStyle = prefs[Keys.HOME_HEADER_STYLE]?.let { runCatching { HomeHeaderStyle.valueOf(it) }.getOrNull() } ?: HomeHeaderStyle.DEFAULT,
            visualizerStyle = prefs[Keys.VISUALIZER_STYLE]?.let { runCatching { VisualizerStyle.valueOf(it) }.getOrNull() } ?: VisualizerStyle.DEFAULT,
            nowPlayingButtonStyle = prefs[Keys.NP_BUTTON_STYLE]?.let { runCatching { NowPlayingButtonStyle.valueOf(it) }.getOrNull() } ?: NowPlayingButtonStyle.DEFAULT,
            screenTransitionStyle = prefs[Keys.SCREEN_TRANSITION]?.let { runCatching { ScreenTransitionStyle.valueOf(it) }.getOrNull() } ?: ScreenTransitionStyle.DEFAULT,
            iconographyStyle = prefs[Keys.ICONOGRAPHY_STYLE]?.let { runCatching { IconographyStyle.valueOf(it) }.getOrNull() } ?: IconographyStyle.DEFAULT,
            songSortOption = prefs[Keys.SONG_SORT] ?: "TITLE",
            songFilterChip = prefs[Keys.SONG_FILTER] ?: "ALL",
            songsGridView = prefs[Keys.SONGS_GRID] ?: false,
            dailyPackEnabled = prefs[Keys.DAILY_PACK_ENABLED] ?: true,
            lastOpenedPackDate = prefs[Keys.LAST_OPENED_PACK_DATE] ?: "",
            lastQueueIds = prefs[Keys.LAST_QUEUE_IDS] ?: "",
            lastQueueIndex = prefs[Keys.LAST_QUEUE_INDEX] ?: 0,
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
            lastBackgroundedAtMs = prefs[Keys.LAST_BG_AT_MS] ?: 0L
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferences.first()

    suspend fun setAppColorScheme(scheme: AppColorScheme) {
        context.dataStore.edit { it[Keys.APP_COLOR_SCHEME] = scheme.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setMinDurationSec(seconds: Int) {
        context.dataStore.edit { it[Keys.MIN_DURATION_SEC] = seconds }
    }

    suspend fun setReelsStartFromHighlight(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REELS_HIGHLIGHT] = enabled }
    }

    suspend fun setCrossfadeSec(seconds: Int) {
        context.dataStore.edit { it[Keys.CROSSFADE_SEC] = seconds.coerceIn(0, 12) }
    }

    suspend fun setReplayGainEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REPLAY_GAIN] = enabled }
    }

    suspend fun setShuffleEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHUFFLE_ENABLED] = enabled }
    }

    suspend fun setRepeatMode(mode: Int) {
        context.dataStore.edit { it[Keys.REPEAT_MODE] = mode }
    }

    suspend fun setNowPlayingStyle(style: NowPlayingStyle) {
        context.dataStore.edit { it[Keys.NOW_PLAYING_STYLE] = style.name }
    }

    suspend fun setProgressBarStyle(style: ProgressBarStyle) {
        context.dataStore.edit { it[Keys.PROGRESS_STYLE] = style.name }
    }

    suspend fun setArtworkCornerStyle(style: ArtworkCornerStyle) {
        context.dataStore.edit { it[Keys.ARTWORK_CORNER] = style.name }
    }

    suspend fun setArtworkMotionStyle(style: ArtworkMotionStyle) {
        context.dataStore.edit { it[Keys.ARTWORK_MOTION] = style.name }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSongSortOption(name: String) {
        context.dataStore.edit { it[Keys.SONG_SORT] = name }
    }

    suspend fun setSongFilterChip(name: String) {
        context.dataStore.edit { it[Keys.SONG_FILTER] = name }
    }

    suspend fun setDailyPackEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_PACK_ENABLED] = enabled }
    }

    suspend fun setLastOpenedPackDate(dateKey: String) {
        context.dataStore.edit { it[Keys.LAST_OPENED_PACK_DATE] = dateKey }
    }

    suspend fun setSongsGridView(isGrid: Boolean) {
        context.dataStore.edit { it[Keys.SONGS_GRID] = isGrid }
    }

    suspend fun setAppFontStyle(style: AppFontStyle) { context.dataStore.edit { it[Keys.APP_FONT_STYLE] = style.name } }
    suspend fun setShowRowArtwork(enabled: Boolean) { context.dataStore.edit { it[Keys.SHOW_ROW_ARTWORK] = enabled } }
    suspend fun setKeepScreenOnNowPlaying(enabled: Boolean) { context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled } }
    suspend fun setShakeToSkip(enabled: Boolean) { context.dataStore.edit { it[Keys.SHAKE_TO_SKIP] = enabled } }
    suspend fun setGaplessPlayback(enabled: Boolean) { context.dataStore.edit { it[Keys.GAPLESS_PLAYBACK] = enabled } }
    suspend fun setAutoResumeOnLaunch(enabled: Boolean) { context.dataStore.edit { it[Keys.AUTO_RESUME] = enabled } }
    suspend fun setSmartPreviousRestart(enabled: Boolean) { context.dataStore.edit { it[Keys.SMART_PREV] = enabled } }
    suspend fun setReelsDoubleTapLike(enabled: Boolean) { context.dataStore.edit { it[Keys.REELS_DOUBLE_TAP] = enabled } }
    suspend fun setAnimatedLyricsEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.ANIMATED_LYRICS] = enabled } }
    suspend fun setLyricBlurEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.LYRIC_BLUR] = enabled } }
    suspend fun setLyricBlurStrength(strength: Float) { context.dataStore.edit { it[Keys.LYRIC_BLUR_STRENGTH] = strength.coerceIn(0.5f, 4.0f) } }
    suspend fun setLyricSyncOffset(songId: Long, offsetMs: Long) {
        context.dataStore.edit { prefs ->
            val map = (prefs[Keys.LYRIC_SYNC_OFFSETS] ?: "")
                .split(";")
                .mapNotNull { entry ->
                    val parts = entry.split(":")
                    if (parts.size == 2) {
                        val id = parts[0].toLongOrNull()
                        val off = parts[1].toLongOrNull()
                        if (id != null && off != null) id to off else null
                    } else null
                }.toMap().toMutableMap()
            if (offsetMs == 0L) map.remove(songId) else map[songId] = offsetMs
            prefs[Keys.LYRIC_SYNC_OFFSETS] = map.entries.joinToString(";") { "${it.key}:${it.value}" }
        }
    }
    suspend fun setPersistentShuffleEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.PERSISTENT_SHUFFLE] = enabled } }
    suspend fun setChromecastEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.CHROMECAST_ENABLED] = enabled } }
    suspend fun setShowQualityBadgesOnPlayer(enabled: Boolean) { context.dataStore.edit { it[Keys.SHOW_QUALITY_BADGES] = enabled } }
    suspend fun setShowGenreTags(enabled: Boolean) { context.dataStore.edit { it[Keys.SHOW_GENRE_TAGS] = enabled } }
    suspend fun setConfirmDestructiveActions(enabled: Boolean) { context.dataStore.edit { it[Keys.CONFIRM_DESTRUCTIVE] = enabled } }
    suspend fun setAutoBackupEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.AUTO_BACKUP] = enabled } }
    suspend fun setSleepFadeOutEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.SLEEP_FADE_OUT] = enabled } }
    suspend fun setAbLoopEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.AB_LOOP_ENABLED] = enabled } }
    suspend fun setShowMoodPillsOnHome(enabled: Boolean) { context.dataStore.edit { it[Keys.SHOW_MOOD_PILLS] = enabled } }
    suspend fun setMiniWrappedEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.MINI_WRAPPED_ENABLED] = enabled } }
    suspend fun setPlaylistPortraitReactionEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.PLAYLIST_PORTRAIT_REACTION] = enabled } }
    suspend fun setIntroRouletteEnabled(enabled: Boolean) { context.dataStore.edit { it[Keys.INTRO_ROULETTE_ENABLED] = enabled } }
    suspend fun updateIntroRouletteHighScore(score: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.INTRO_ROULETTE_HIGH] ?: 0
            if (score > current) prefs[Keys.INTRO_ROULETTE_HIGH] = score
        }
    }

    suspend fun addCustomMusicFolder(treeUri: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_MUSIC_FOLDERS] ?: emptySet()
            prefs[Keys.CUSTOM_MUSIC_FOLDERS] = current + treeUri
        }
    }
    suspend fun removeCustomMusicFolder(treeUri: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.CUSTOM_MUSIC_FOLDERS] ?: emptySet()
            prefs[Keys.CUSTOM_MUSIC_FOLDERS] = current - treeUri
        }
    }
    suspend fun setAppSkin(skin: AppSkin) { context.dataStore.edit { it[Keys.APP_SKIN] = skin.name } }
    suspend fun setBottomNavStyle(v: BottomNavStyle) { context.dataStore.edit { it[Keys.BOTTOM_NAV_STYLE] = v.name } }
    suspend fun setSongRowStyle(v: SongRowStyle) { context.dataStore.edit { it[Keys.SONG_ROW_STYLE] = v.name } }
    suspend fun setBackgroundAtmosphere(v: BackgroundAtmosphere) { context.dataStore.edit { it[Keys.BG_ATMOSPHERE] = v.name } }
    suspend fun setMiniPlayerArch(v: MiniPlayerArch) { context.dataStore.edit { it[Keys.MINI_PLAYER_ARCH] = v.name } }
    suspend fun setGridCardFrameStyle(v: GridCardFrameStyle) { context.dataStore.edit { it[Keys.GRID_CARD_FRAME] = v.name } }
    suspend fun setHomeHeaderStyle(v: HomeHeaderStyle) { context.dataStore.edit { it[Keys.HOME_HEADER_STYLE] = v.name } }
    suspend fun setVisualizerStyle(v: VisualizerStyle) { context.dataStore.edit { it[Keys.VISUALIZER_STYLE] = v.name } }
    suspend fun setNowPlayingButtonStyle(v: NowPlayingButtonStyle) { context.dataStore.edit { it[Keys.NP_BUTTON_STYLE] = v.name } }
    suspend fun setScreenTransitionStyle(v: ScreenTransitionStyle) { context.dataStore.edit { it[Keys.SCREEN_TRANSITION] = v.name } }
    suspend fun setIconographyStyle(v: IconographyStyle) { context.dataStore.edit { it[Keys.ICONOGRAPHY_STYLE] = v.name } }

    suspend fun setPauseOnVolumeZero(enabled: Boolean) { context.dataStore.edit { it[Keys.PAUSE_VOL_ZERO] = enabled } }

    suspend fun setShowTrackDuration(enabled: Boolean) { context.dataStore.edit { it[Keys.SHOW_TRACK_DURATION] = enabled } }

    suspend fun setHoldToBrowseStyle(style: HoldToBrowseStyle) {
        context.dataStore.edit { it[Keys.HOLD_TO_BROWSE] = style.name }
    }

    suspend fun setCompactSongRows(enabled: Boolean) {
        context.dataStore.edit { it[Keys.COMPACT_ROWS] = enabled }
    }

    suspend fun savePlaybackState(queueIds: List<Long>, index: Int, positionMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_QUEUE_IDS] = queueIds.joinToString(",")
            prefs[Keys.LAST_QUEUE_INDEX] = index
            prefs[Keys.LAST_POSITION_MS] = positionMs
        }
    }

    suspend fun markBackgrounded(timestampMs: Long) {
        context.dataStore.edit { it[Keys.LAST_BG_AT_MS] = timestampMs }
    }
}


fun UserPreferences.effective(): UserPreferences = when (appSkin) {
    AppSkin.DEFAULT -> this
    AppSkin.LIQUID_GLASS_POP -> copy(
        bottomNavStyle = BottomNavStyle.FLOATING_CAPSULE,
        songRowStyle = SongRowStyle.POP_STICKER_CARDS,
        backgroundAtmosphere = BackgroundAtmosphere.FLOATING_BOKEH,
        miniPlayerArch = MiniPlayerArch.DOCKED_GLASS,
        gridCardFrameStyle = GridCardFrameStyle.BORDERLESS_SOFT,
        homeHeaderStyle = HomeHeaderStyle.WEATHER_TONE_CARD,
        visualizerStyle = VisualizerStyle.SMOOTH_RIBBON_WAVE,
        nowPlayingButtonStyle = NowPlayingButtonStyle.CLEAN_CIRCLES,
        screenTransitionStyle = ScreenTransitionStyle.BOUNCY_POP_ZOOM,
        iconographyStyle = IconographyStyle.TWO_TONE_DUOTONE,
        nowPlayingStyle = NowPlayingStyle.BUBBLY_POP,
        holdToBrowseStyle = HoldToBrowseStyle.REDESIGN,
        progressBarStyle = ProgressBarStyle.WAVY,
        artworkCornerStyle = ArtworkCornerStyle.SOFT,
        appFontStyle = AppFontStyle.MODERN_SANS
    )
    AppSkin.PHANTOM_KINETIC -> copy(
        bottomNavStyle = BottomNavStyle.SKEWED_HUD_BAR,
        songRowStyle = SongRowStyle.SLANTED_ARCADE,
        backgroundAtmosphere = BackgroundAtmosphere.RETRO_HALFTONE,
        miniPlayerArch = MiniPlayerArch.SPLIT_COLOR_POP_PILL,
        gridCardFrameStyle = GridCardFrameStyle.OFFSET_POP_SHADOW,
        homeHeaderStyle = HomeHeaderStyle.ANGLED_CALLING_CARD,
        visualizerStyle = VisualizerStyle.SHARP_BRUTALIST_NEEDLES,
        nowPlayingButtonStyle = NowPlayingButtonStyle.SKEWED_ACTION_SHARDS,
        screenTransitionStyle = ScreenTransitionStyle.DIAGONAL_SLASH_WIPE,
        iconographyStyle = IconographyStyle.BOLD_FILLED_POP,
        nowPlayingStyle = NowPlayingStyle.BUBBLY_POP,
        holdToBrowseStyle = HoldToBrowseStyle.NEON_WAVE,
        progressBarStyle = ProgressBarStyle.THICK,
        artworkCornerStyle = ArtworkCornerStyle.SHARP,
        appFontStyle = AppFontStyle.MODERN_SANS
    )
    AppSkin.TACTILE_HIFI -> copy(
        bottomNavStyle = BottomNavStyle.SHARP_EDITORIAL_RAIL,
        songRowStyle = SongRowStyle.VINYL_SLEEVE_STRIP,
        backgroundAtmosphere = BackgroundAtmosphere.BLUEPRINT_SYNTH_GRID,
        miniPlayerArch = MiniPlayerArch.TAPE_DECK,
        gridCardFrameStyle = GridCardFrameStyle.VINYL_PEEKING_SLEEVE,
        homeHeaderStyle = HomeHeaderStyle.CASSETTE_STAMP,
        visualizerStyle = VisualizerStyle.CLASSIC_LED_MATRIX,
        nowPlayingButtonStyle = NowPlayingButtonStyle.HARDWARE_TACTILE_KNOBS,
        screenTransitionStyle = ScreenTransitionStyle.SLIDE_PARALLAX,
        iconographyStyle = IconographyStyle.SHARP_GEOMETRIC,
        nowPlayingStyle = NowPlayingStyle.DEFAULT,
        holdToBrowseStyle = HoldToBrowseStyle.DEFAULT,
        progressBarStyle = ProgressBarStyle.NORMAL,
        artworkCornerStyle = ArtworkCornerStyle.VINYL_CIRCLE,
        appFontStyle = AppFontStyle.MODERN_SANS
    )
    AppSkin.Y2K_CHROME_AERO -> copy(
        bottomNavStyle = BottomNavStyle.BUBBLY_POP_DOCK,
        songRowStyle = SongRowStyle.CLASSIC_GALLERY,
        backgroundAtmosphere = BackgroundAtmosphere.FLOATING_BOKEH,
        miniPlayerArch = MiniPlayerArch.DOCKED_GLASS,
        gridCardFrameStyle = GridCardFrameStyle.CIRCULAR_MEDALLION,
        homeHeaderStyle = HomeHeaderStyle.WEATHER_TONE_CARD,
        visualizerStyle = VisualizerStyle.CIRCULAR_RADIAL_BURST,
        nowPlayingButtonStyle = NowPlayingButtonStyle.CHUNKY_SQUIRCLE_DOCK,
        screenTransitionStyle = ScreenTransitionStyle.BOUNCY_POP_ZOOM,
        iconographyStyle = IconographyStyle.BOLD_FILLED_POP,
        nowPlayingStyle = NowPlayingStyle.BUBBLY_POP,
        holdToBrowseStyle = HoldToBrowseStyle.REDESIGN,
        progressBarStyle = ProgressBarStyle.GRADIENT,
        artworkCornerStyle = ArtworkCornerStyle.SOFT,
        appFontStyle = AppFontStyle.MODERN_SANS
    )
    AppSkin.SWISS_MONOGRAPH -> copy(
        bottomNavStyle = BottomNavStyle.MINIMAL_DOT_STRIP,
        songRowStyle = SongRowStyle.NEWSPAPER_ZINE,
        backgroundAtmosphere = BackgroundAtmosphere.PURE_INK,
        miniPlayerArch = MiniPlayerArch.MINIMAL_LYRIC_TICKER,
        gridCardFrameStyle = GridCardFrameStyle.POLAROID_MATTE,
        homeHeaderStyle = HomeHeaderStyle.EDITORIAL_MASTHEAD,
        visualizerStyle = VisualizerStyle.SHARP_BRUTALIST_NEEDLES,
        nowPlayingButtonStyle = NowPlayingButtonStyle.ARCHITECTURAL_OUTLINED,
        screenTransitionStyle = ScreenTransitionStyle.VERTICAL_CURTAIN,
        iconographyStyle = IconographyStyle.MINIMAL_TEXT_ONLY,
        nowPlayingStyle = NowPlayingStyle.ARTISTIC_GALLERY,
        holdToBrowseStyle = HoldToBrowseStyle.EDITORIAL_POSTER,
        progressBarStyle = ProgressBarStyle.THIN,
        artworkCornerStyle = ArtworkCornerStyle.SHARP,
        appFontStyle = AppFontStyle.EDITORIAL_SERIF
    )
}
