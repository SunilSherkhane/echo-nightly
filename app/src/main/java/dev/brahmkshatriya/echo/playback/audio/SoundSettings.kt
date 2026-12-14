package dev.brahmkshatriya.echo.playback.audio

import android.content.SharedPreferences

/**
 * Live audio DSP settings shared by the render pipeline and the UI.
 *
 * Clarity and spatial are now simple on/off features. The preference file may
 * still contain legacy numeric values (0..100) from the old sliders; those are
 * only used as a fallback when no boolean exists anywhere, so upgrades keep
 * existing custom effects intact.
 *
 * Both values are 0..1 and read on the audio thread, so they are volatile.
 */
object SoundSettings {
    const val SPATIAL_WIDTH = "spatial_width"
    const val CLARITY = "clarity"
    const val CLARITY_ENABLED = "clarity_enabled"
    const val SPATIAL_ENABLED = "spatial_enabled"
    private const val LEGACY_BASS_BOOST = "bass_boost"

    object OutputSettings {
        const val SYSTEM_AUDIO_EFFECTS = "system_audio_effects"
        const val BIT_PERFECT_OUTPUT = "bit_perfect_output"
        const val OUTPUT_PRECISION = "output_precision"
        const val PREFER_USB_DAC = "prefer_usb_dac"
    }

    @Volatile
    var spatial: Float = 0f

    @Volatile
    var clarity: Float = 0f

    fun refresh(prefs: SharedPreferences?, global: SharedPreferences? = null) {
        val clarityEnabled = enabled(prefs, global, CLARITY_ENABLED, CLARITY)
        val spatialEnabled = enabled(prefs, global, SPATIAL_ENABLED, SPATIAL_WIDTH)
        clarity = if (clarityEnabled) 1f else 0f
        spatial = if (spatialEnabled) 0.75f else 0f
    }

    private fun enabled(
        prefs: SharedPreferences?,
        global: SharedPreferences?,
        key: String,
        legacyKey: String,
    ): Boolean {
        prefs?.let {
            if (it.contains(key)) return it.getBoolean(key, false)
        }
        global?.let {
            if (it.contains(key)) return it.getBoolean(key, false)
        }
        val legacy = prefs?.getInt(legacyKey, 0) ?: 0
        return legacy > 0 || (global?.getInt(legacyKey, 0) ?: 0) > 0
    }
}