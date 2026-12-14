package dev.brahmkshatriya.echo.ui.settings

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.preference.Preference
import androidx.preference.PreferenceCategory
import androidx.preference.PreferenceFragmentCompat
import androidx.preference.SwitchPreferenceCompat
import dev.brahmkshatriya.echo.R
import dev.brahmkshatriya.echo.common.models.ImageHolder.Companion.toResourceImageHolder
import dev.brahmkshatriya.echo.playback.audio.SoundSettings
import dev.brahmkshatriya.echo.playback.audio.SoundSettings.OutputSettings
import dev.brahmkshatriya.echo.playback.listener.EffectsListener.Companion.GLOBAL_FX
import dev.brahmkshatriya.echo.playback.listener.EffectsListener.Companion.globalFx
import dev.brahmkshatriya.echo.ui.player.PlayerViewModel
import dev.brahmkshatriya.echo.ui.player.audiofx.AudioEffectsBottomSheet.Companion.onEqualizerClicked
import dev.brahmkshatriya.echo.utils.ui.prefs.MaterialListPreference
import dev.brahmkshatriya.echo.utils.ui.prefs.TransitionPreference
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class SettingsAudioFragment : BaseSettingsFragment() {
    override val title get() = getString(R.string.audio)
    override val icon get() = R.drawable.ic_equalizer.toResourceImageHolder()
    override val creator = { AudioPreference() }

    class AudioPreference : PreferenceFragmentCompat() {

        private val viewModel by activityViewModel<PlayerViewModel>()

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            configure()
        }

        override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
            val context = preferenceManager.context
            preferenceManager.sharedPreferencesName = GLOBAL_FX
            preferenceManager.sharedPreferencesMode = Context.MODE_PRIVATE
            val preferences = preferenceManager.sharedPreferences ?: return
            val screen = preferenceManager.createPreferenceScreen(context)
            preferenceScreen = screen

            PreferenceCategory(context).apply {
                title = getString(R.string.effects)
                key = "effects"
                isIconSpaceReserved = false
                layoutResource = R.layout.preference_category
                screen.addPreference(this)

                TransitionPreference(context).apply {
                    key = "equalizer"
                    title = getString(R.string.equalizer)
                    summary = getString(R.string.equalizer_fifteen)
                    layoutResource = R.layout.preference
                    isIconSpaceReserved = false
                    setOnPreferenceClickListener {
                        if (viewModel.playerState.session.value == 0) {
                            Toast.makeText(
                                requireContext(),
                                getString(R.string.equalizer_require_playback),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            this@AudioPreference.onEqualizerClicked()
                        }
                        true
                    }
                    addPreference(this)
                }

                SwitchPreferenceCompat(context).apply {
                    key = SoundSettings.CLARITY_ENABLED
                    title = getString(R.string.clarity_beta)
                    summary = getString(R.string.clarity_desc)
                    layoutResource = R.layout.preference_switch
                    isIconSpaceReserved = false
                    setDefaultValue(false)
                    onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, _ ->
                        val prefs = requireContext().globalFx()
                        SoundSettings.refresh(prefs, prefs)
                        true
                    }
                    addPreference(this)
                }

                SwitchPreferenceCompat(context).apply {
                    key = SoundSettings.SPATIAL_ENABLED
                    title = getString(R.string.spatial_beta)
                    summary = getString(R.string.spatial_desc)
                    layoutResource = R.layout.preference_switch
                    isIconSpaceReserved = false
                    setDefaultValue(false)
                    onPreferenceChangeListener = Preference.OnPreferenceChangeListener { _, _ ->
                        val prefs = requireContext().globalFx()
                        SoundSettings.refresh(prefs, prefs)
                        true
                    }
                    addPreference(this)
                }

                SwitchPreferenceCompat(context).apply {
                    key = OutputSettings.SYSTEM_AUDIO_EFFECTS
                    title = getString(R.string.system_audio_effects)
                    summary = getString(R.string.system_audio_effects_desc)
                    layoutResource = R.layout.preference_switch
                    isIconSpaceReserved = false
                    setDefaultValue(true)
                    addPreference(this)
                }
            }

            PreferenceCategory(context).apply {
                title = getString(R.string.output_bit_perfect)
                key = "output"
                isIconSpaceReserved = false
                layoutResource = R.layout.preference_category
                screen.addPreference(this)

                MaterialListPreference(context).apply {
                    key = OutputSettings.BIT_PERFECT_OUTPUT
                    title = getString(R.string.bit_perfect_output)
                    summary = getString(R.string.bit_perfect_desc)
                    layoutResource = R.layout.preference
                    isIconSpaceReserved = false
                    entries = arrayOf(getString(R.string.off), getString(R.string.on))
                    entryValues = arrayOf("off", "on")
                    value = preferences.getString(OutputSettings.BIT_PERFECT_OUTPUT, "off")
                    addPreference(this)
                }

                MaterialListPreference(context).apply {
                    key = OutputSettings.OUTPUT_PRECISION
                    title = getString(R.string.output_precision)
                    summary = getString(R.string.output_precision_summary)
                    layoutResource = R.layout.preference
                    isIconSpaceReserved = false
                    entries = arrayOf(getString(R.string.pcm_16), getString(R.string.float_32))
                    entryValues = arrayOf("pcm_16", "float_32")
                    value = preferences.getString(OutputSettings.OUTPUT_PRECISION, "float_32")
                    addPreference(this)
                }

                SwitchPreferenceCompat(context).apply {
                    key = OutputSettings.PREFER_USB_DAC
                    title = getString(R.string.prefer_usb_dac)
                    summary = getString(R.string.prefer_usb_dac_desc)
                    layoutResource = R.layout.preference_switch
                    isIconSpaceReserved = false
                    setDefaultValue(true)
                    addPreference(this)
                }
            }
        }
    }
}