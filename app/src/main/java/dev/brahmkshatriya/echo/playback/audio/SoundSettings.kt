package dev.brahmkshatriya.echo.playback.audio

import android.content.SharedPreferences

/**
 * Live audio DSP settings shared by the render pipeline and the UI.
 *
 * Both values are 0..1 and read on the audio thread, so they are volatile.
 * `clarity` is kept in 0..100 in prefs (and migrated from the old `bass_boost`).
 */
object SoundSettings {
    const val SPATIAL_WIDTH = "spatial_width"
    const val CLARITY = "clarity"
    private const val LEGACY_BASS_BOOST = "bass_boost"

    @Volatile
    var spatial: Float = 0f

    @Volatile
    var clarity: Float = 0f

    fun refresh(prefs: SharedPreferences?) {
        val clarity = if (prefs?.contains(CLARITY) == true) {
            prefs.getInt(CLARITY, 0)
        } else {
            prefs?.getInt(LEGACY_BASS_BOOST, 0) ?: 0
        }
        spatial = (prefs?.getInt(SPATIAL_WIDTH, 0) ?: 0).coerceIn(0, 100) / 100f
        this.clarity = clarity.coerceIn(0, 100) / 100f
    }
}