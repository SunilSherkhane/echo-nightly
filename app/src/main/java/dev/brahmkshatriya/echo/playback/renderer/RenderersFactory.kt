package dev.brahmkshatriya.echo.playback.renderer

import android.content.Context
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.SonicAudioProcessor
import dev.brahmkshatriya.echo.playback.audio.SoundSettings.OutputSettings
import dev.brahmkshatriya.echo.playback.audio.SoundProcessor
import dev.brahmkshatriya.echo.playback.listener.EffectsListener.Companion.globalFx
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.SilenceSkippingAudioProcessor

@androidx.annotation.OptIn(UnstableApi::class)
class RenderersFactory(
    context: Context
) : DefaultRenderersFactory(context) {

    private val outputPrefs = context.globalFx()
    private val forceFloatOutput =
        outputPrefs.getString(OutputSettings.OUTPUT_PRECISION, "float_32") == "float_32"
    private val bitPerfect =
        outputPrefs.getString(OutputSettings.BIT_PERFECT_OUTPUT, "off") == "on"

    override fun buildAudioSink(
        context: Context,
        enableFloatOutput: Boolean,
        enableAudioTrackPlaybackParams: Boolean
    ) = run {
        val silenceSkippingAudioProcessor = SilenceSkippingAudioProcessor(
            2_000_000,
            (20_000 / 2_000_000).toFloat(),
            2_000_000,
            0,
            256,
        )
        val processorChain: Array<AudioProcessor> = if (bitPerfect) {
            arrayOf(SoundProcessor(), silenceSkippingAudioProcessor)
        } else {
            arrayOf(SoundProcessor(), silenceSkippingAudioProcessor, SonicAudioProcessor())
        }

        DefaultAudioSink.Builder(context)
            .setEnableFloatOutput(forceFloatOutput)
            .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
            .setAudioProcessorChain(
                DefaultAudioSink.DefaultAudioProcessorChain(*processorChain)
            )
            .build()
    }
}