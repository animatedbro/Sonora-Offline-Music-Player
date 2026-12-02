package com.sonora.player.playback

import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import javax.inject.Inject
import javax.inject.Singleton

data class EqualizerState(
    val enabled: Boolean = false,
    val bandCount: Int = 5,
    val minLevelMb: Short = -1500,
    val maxLevelMb: Short = 1500,
    val bandLevelsMb: List<Short> = listOf(0, 0, 0, 0, 0),
    val centerFreqsHz: List<Int> = listOf(60, 230, 910, 3600, 14000),
    val presets: List<String> = listOf("Flat", "Warm", "Vocal", "Bass Boost", "Late Night")
)

@Singleton
class AudioEffectsManager @Inject constructor() {
    private var equalizer: Equalizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var currentSessionId: Int = 0
    private var eqEnabled: Boolean = false
    private var replayGainEnabled: Boolean = false

    fun attachToAudioSession(audioSessionId: Int) {
        if (audioSessionId == 0 || audioSessionId == currentSessionId) return
        release()
        currentSessionId = audioSessionId
        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply { enabled = eqEnabled }
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                setTargetGain(if (replayGainEnabled) 450 else 0)
                enabled = replayGainEnabled
            }
        }
    }

    fun getEqualizerState(): EqualizerState {
        val eq = equalizer ?: return EqualizerState(enabled = eqEnabled)
        return runCatching {
            val bands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val levels = (0 until bands).map { eq.getBandLevel(it.toShort()) }
            val freqs = (0 until bands).map { eq.getCenterFreq(it.toShort()) / 1000 }
            val presetNames = (0 until eq.numberOfPresets.toInt()).map { eq.getPresetName(it.toShort()) }
            EqualizerState(
                enabled = eqEnabled,
                bandCount = bands,
                minLevelMb = range[0],
                maxLevelMb = range[1],
                bandLevelsMb = levels,
                centerFreqsHz = freqs,
                presets = presetNames.ifEmpty { listOf("Flat", "Warm", "Vocal", "Bass Boost") }
            )
        }.getOrDefault(EqualizerState(enabled = eqEnabled))
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        eqEnabled = enabled
        runCatching { equalizer?.enabled = enabled }
    }

    fun setBandLevel(band: Int, levelMb: Short) {
        runCatching { equalizer?.setBandLevel(band.toShort(), levelMb) }
    }

    fun applyPreset(presetIndex: Int) {
        runCatching { equalizer?.usePreset(presetIndex.toShort()) }
    }

    fun setReplayGainEnabled(enabled: Boolean) {
        replayGainEnabled = enabled
        runCatching {
            loudnessEnhancer?.apply {
                setTargetGain(if (enabled) 450 else 0)
                this.enabled = enabled
            }
        }
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        loudnessEnhancer = null
        currentSessionId = 0
    }
}
