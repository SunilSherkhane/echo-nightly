package dev.brahmkshatriya.echo.playback.audio

import androidx.media3.common.audio.AudioProcessor.AudioFormat
import androidx.media3.common.audio.AudioProcessor.UnhandledAudioFormatException
import androidx.media3.common.audio.BaseAudioProcessor
import java.nio.ByteBuffer
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Real-time DSP: a power-normalized EQ + stereo width + limiter.
 *
 * The EQ is four RBJ biquads (low shelf, mud cut, presence, air high shelf) whose
 * gains scale with the user's `clarity` value. A makeup gain is derived from the
 * combined magnitude response so loudness stays roughly constant across settings.
 * Stereo width uses a mid/side side-gain, which preserves the mono sum exactly.
 */
class SoundProcessor : BaseAudioProcessor() {
    private val low = arrayOf(Biquad(), Biquad())
    private val mud = arrayOf(Biquad(), Biquad())
    private val presence = arrayOf(Biquad(), Biquad())
    private val air = arrayOf(Biquad(), Biquad())

    private var sampleRate = 48000
    private var lastSampleRate = 0
    private var lastClarity = -1f
    private var lastSpatial = -1f
    private var makeup = 1f
    private var releaseCoef = 0.9996f
    private var limiterGain = 1f

    override fun onConfigure(input: AudioFormat): AudioFormat {
        return when (input.encoding) {
            // AudioProcessor.ENCODING_PCM_16BIT_BIT / ENCODING_PCM_FLOAT (2 / 4).
            2, 4 -> {
                sampleRate = input.sampleRate
                input
            }
            else -> throw UnhandledAudioFormatException("Unsupported PCM encoding", input)
        }
    }

    override fun queueInput(input: ByteBuffer) {
        if (!input.hasRemaining()) return
        check(input.remaining() % inputAudioFormat.bytesPerFrame == 0)

        val channels = inputAudioFormat.channelCount
        // Surround is passed through untouched; the DSP is designed for stereo/mono.
        if (channels > 2) {
            val output = replaceOutputBuffer(input.remaining())
            output.put(input)
            output.flip()
            return
        }

        val clarity = SoundSettings.clarity
        val spatial = SoundSettings.spatial
        if (clarity == 0f && spatial == 0f) {
            val output = replaceOutputBuffer(input.remaining())
            output.put(input)
            output.flip()
            return
        }

        if (clarity != lastClarity || sampleRate != lastSampleRate) {
            configureFilters(clarity, sampleRate)
            lastClarity = clarity
            lastSampleRate = sampleRate
        }
        lastSpatial = spatial

        val output = replaceOutputBuffer(input.remaining())
        val isFloat = inputAudioFormat.encoding == 4
        val sideGain = 1f + spatial * 0.7f
        val makeupGain = makeup

        while (input.hasRemaining()) {
            val left = if (isFloat) input.getFloat() else input.getShort() / 32768f
            val right = if (channels > 1) {
                if (isFloat) input.getFloat() else input.getShort() / 32768f
            } else {
                left
            }

            val l = processChannel(0, left)
            val r = processChannel(1, right)

            // Mid/side width. Mono is unaffected (side is zero).
            val mid = (l + r) * 0.5f
            val side = (l - r) * 0.5f * sideGain
            val wl = mid + side
            val wr = mid - side

            // Peak limiter: instant attack, short release.
            val peak = max(abs(wl), abs(wr))
            val target = if (peak > 0.9f) 0.9f / peak else 1f
            limiterGain = if (target < limiterGain) target
            else limiterGain + (target - limiterGain) * releaseCoef

            val gl = wl * limiterGain * makeupGain
            val gr = wr * limiterGain * makeupGain

            if (isFloat) {
                output.putFloat(gl)
                if (channels > 1) output.putFloat(gr)
            } else {
                output.putShort((gl * 32768f).toInt().toShort())
                if (channels > 1) output.putShort((gr * 32768f).toInt().toShort())
            }
        }
        output.flip()
    }

    override fun onFlush() {
        limiterGain = 1f
    }

    override fun onReset() {
        limiterGain = 1f
        resetFilters()
    }

    private fun configureFilters(clarity: Float, fs: Int) {
        val bass = 4f * clarity
        val mudGain = -4f * clarity
        val presenceGain = 3f * clarity
        val airGain = 3.5f * clarity
        for (channel in 0..1) {
            low[channel].lowShelf(120f, bass, 1f, fs)
            mud[channel].peaking(300f, mudGain, 1f, fs)
            presence[channel].peaking(3000f, presenceGain, 1.2f, fs)
            air[channel].highShelf(10000f, airGain, 1f, fs)
        }
        releaseCoef = exp(-1f / (0.05f * fs))
        makeup = computeMakeup(fs)
    }

    private fun resetFilters() {
        for (channel in 0..1) {
            low[channel].reset()
            mud[channel].reset()
            presence[channel].reset()
            air[channel].reset()
        }
    }

    private fun processChannel(channel: Int, sample: Float): Float {
        return low[channel].process(
            mud[channel].process(
                presence[channel].process(
                    air[channel].process(sample)
                )
            )
        )
    }

    /** Average power of the combined response, inverted so the output is loudness-matched. */
    private fun computeMakeup(fs: Int): Float {
        val count = 48
        val lowFreq = 31f
        val highFreq = 16000f
        val denominator = (count - 1).toFloat()
        var power = 0f
        for (i in 0 until count) {
            val freq = lowFreq * (highFreq / lowFreq).pow(i / denominator)
            var gain = 1f
            gain *= 10f.pow(low[0].magnitudeDb(freq, fs) / 10f)
            gain *= 10f.pow(mud[0].magnitudeDb(freq, fs) / 10f)
            gain *= 10f.pow(presence[0].magnitudeDb(freq, fs) / 10f)
            gain *= 10f.pow(air[0].magnitudeDb(freq, fs) / 10f)
            power += gain
        }
        power /= count
        return (1f / sqrt(power)).coerceIn(0.25f, 4f)
    }

    private class Biquad {
        private var b0 = 1f
        private var b1 = 0f
        private var b2 = 0f
        private var a1 = 0f
        private var a2 = 0f
        private var z1 = 0f
        private var z2 = 0f

        fun reset() {
            z1 = 0f
            z2 = 0f
        }

        fun peaking(frequency: Float, gainDb: Float, q: Float, fs: Int) {
            val a = 10f.pow(gainDb / 40f)
            val w0 = 2f * PI.toFloat() * frequency / fs
            val cosine = cos(w0)
            val sine = sin(w0)
            val alpha = sine / (2f * q)
            val a0 = 1f + alpha / a
            b0 = (1f + alpha * a) / a0
            b1 = (-2f * cosine) / a0
            b2 = (1f - alpha * a) / a0
            a1 = (-2f * cosine) / a0
            a2 = (1f - alpha / a) / a0
            reset()
        }

        fun lowShelf(frequency: Float, gainDb: Float, slope: Float, fs: Int) {
            val a = 10f.pow(gainDb / 40f)
            val w0 = 2f * PI.toFloat() * frequency / fs
            val cosine = cos(w0)
            val sine = sin(w0)
            val alpha = sine / 2f * sqrt((a + 1f / a) * (1f / slope - 1f) + 2f)
            val sqrtA = sqrt(a)
            val a0 = (a + 1f) + (a - 1f) * cosine + 2f * sqrtA * alpha
            b0 = a * ((a + 1f) - (a - 1f) * cosine + 2f * sqrtA * alpha) / a0
            b1 = 2f * a * ((a - 1f) - (a + 1f) * cosine) / a0
            b2 = a * ((a + 1f) - (a - 1f) * cosine - 2f * sqrtA * alpha) / a0
            a1 = -2f * ((a - 1f) + (a + 1f) * cosine) / a0
            a2 = ((a + 1f) + (a - 1f) * cosine - 2f * sqrtA * alpha) / a0
            reset()
        }

        fun highShelf(frequency: Float, gainDb: Float, slope: Float, fs: Int) {
            val a = 10f.pow(gainDb / 40f)
            val w0 = 2f * PI.toFloat() * frequency / fs
            val cosine = cos(w0)
            val sine = sin(w0)
            val alpha = sine / 2f * sqrt((a + 1f / a) * (1f / slope - 1f) + 2f)
            val sqrtA = sqrt(a)
            val a0 = (a + 1f) - (a - 1f) * cosine + 2f * sqrtA * alpha
            b0 = a * ((a + 1f) + (a - 1f) * cosine + 2f * sqrtA * alpha) / a0
            b1 = -2f * a * ((a - 1f) + (a + 1f) * cosine) / a0
            b2 = a * ((a + 1f) + (a - 1f) * cosine - 2f * sqrtA * alpha) / a0
            a1 = 2f * ((a - 1f) - (a + 1f) * cosine) / a0
            a2 = ((a + 1f) - (a - 1f) * cosine - 2f * sqrtA * alpha) / a0
            reset()
        }

        fun process(input: Float): Float {
            val output = b0 * input + z1
            z1 = b1 * input - a1 * output + z2
            z2 = b2 * input - a2 * output
            return output
        }

        fun magnitudeDb(frequency: Float, fs: Int): Float {
            val w = 2f * PI.toFloat() * frequency / fs
            val cosine = cos(w)
            val sine = sin(w)
            val cosine2 = cos(2f * w)
            val sine2 = sin(2f * w)
            val numRe = b0 + b1 * cosine + b2 * cosine2
            val numIm = -b1 * sine - b2 * sine2
            val denRe = 1f + a1 * cosine + a2 * cosine2
            val denIm = -a1 * sine - a2 * sine2
            val numerator = numRe * numRe + numIm * numIm
            val denominator = denRe * denRe + denIm * denIm
            return 10f * log10((numerator + 1e-12f) / (denominator + 1e-12f))
        }
    }
}