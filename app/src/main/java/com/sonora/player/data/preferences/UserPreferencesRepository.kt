package com.sonora.player.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sonora.player.ui.theme.ThemeMode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sonora_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val minDurationSec: Int = 30,
    val reelsStartFromHighlight: Boolean = false,
    val crossfadeSec: Int = 0,
    val replayGainEnabled: Boolean = false,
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
        val MIN_DURATION_SEC = intPreferencesKey("min_duration_sec")
        val REELS_HIGHLIGHT = booleanPreferencesKey("reels_start_highlight")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val REPLAY_GAIN = booleanPreferencesKey("replay_gain")
        val LAST_QUEUE_IDS = stringPreferencesKey("last_queue_ids")
        val LAST_QUEUE_INDEX = intPreferencesKey("last_queue_index")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
        val LAST_BG_AT_MS = longPreferencesKey("last_bg_at_ms")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.DARK,
            minDurationSec = prefs[Keys.MIN_DURATION_SEC] ?: 30,
            reelsStartFromHighlight = prefs[Keys.REELS_HIGHLIGHT] ?: false,
            crossfadeSec = prefs[Keys.CROSSFADE_SEC] ?: 0,
            replayGainEnabled = prefs[Keys.REPLAY_GAIN] ?: false,
            lastQueueIds = prefs[Keys.LAST_QUEUE_IDS] ?: "",
            lastQueueIndex = prefs[Keys.LAST_QUEUE_INDEX] ?: 0,
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
            lastBackgroundedAtMs = prefs[Keys.LAST_BG_AT_MS] ?: 0L
        )
    }

    suspend fun getSnapshot(): UserPreferences = preferences.first()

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
