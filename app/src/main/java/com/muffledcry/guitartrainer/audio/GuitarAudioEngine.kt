package com.muffledcry.guitartrainer.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.muffledcry.guitartrainer.domain.NoteSpelling
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

interface GuitarAudioPlayer {
    fun pluckNote(midi: Int)
    fun playChord(midiNotes: List<Int>, arpeggiate: Boolean = false)
    fun playSequence(midiNotes: List<Int>, noteDurationMs: Long = 380L, onNoteActive: (Int?) -> Unit = {})
    fun stopAll()
    fun release()
}

/**
 * Pure Kotlin Karplus-Strong plucked acoustic guitar synthesizer.
 * Generates warm, natural-decaying PCM16 guitar samples without requiring external soundfonts.
 */
object KarplusStrongSynthesizer {
    const val SAMPLE_RATE = 22050

    fun synthesizeNote(midi: Int, durationMs: Int = 850, gain: Float = 0.55f): ShortArray {
        val freq = NoteSpelling.midiToFrequencyHz(midi).coerceIn(60.0, 2000.0)
        val period = (SAMPLE_RATE / freq).roundToInt().coerceAtLeast(16)
        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val ring = FloatArray(period)
        val rng = Random(midi * 31 + period)

        // Initialize delay line with soft-filtered noise burst for warm nylon/steel pluck
        var prevNoise = 0f
        for (i in 0 until period) {
            val white = rng.nextFloat() * 2f - 1f
            prevNoise = 0.55f * white + 0.45f * prevNoise
            ring[i] = prevNoise
        }

        val out = ShortArray(totalSamples)
        var idx = 0
        val decay = 0.996f
        for (s in 0 until totalSamples) {
            val nextIdx = (idx + 1) % period
            val sample = ring[idx]
            ring[idx] = 0.5f * (sample + ring[nextIdx]) * decay
            idx = nextIdx

            val fadeOut = if (s > totalSamples - 1200) {
                (totalSamples - s).coerceAtLeast(0) / 1200f
            } else {
                1f
            }
            val scaled = (sample * gain * fadeOut * Short.MAX_VALUE)
                .coerceIn(Short.MIN_VALUE.toFloat(), Short.MAX_VALUE.toFloat())
            out[s] = scaled.toInt().toShort()
        }
        return out
    }

    fun synthesizeStrum(midiNotes: List<Int>, strumDelayMs: Int = 32, durationMs: Int = 1150): ShortArray {
        if (midiNotes.isEmpty()) return ShortArray(0)
        val sorted = midiNotes.sorted()
        val delaySamples = (SAMPLE_RATE * strumDelayMs) / 1000
        val noteSamples = (SAMPLE_RATE * durationMs) / 1000
        val totalSamples = noteSamples + delaySamples * (sorted.size - 1)
        val mix = FloatArray(totalSamples)
        val perStringGain = (0.72f / sorted.size.coerceAtLeast(2))

        sorted.forEachIndexed { idx, midi ->
            val noteBuf = synthesizeNote(midi, durationMs, gain = 1f)
            val offset = idx * delaySamples
            for (i in noteBuf.indices) {
                val dst = offset + i
                if (dst < totalSamples) {
                    mix[dst] += noteBuf[i] * perStringGain
                }
            }
        }

        return ShortArray(totalSamples) { i ->
            mix[i].coerceIn(Short.MIN_VALUE.toFloat(), Short.MAX_VALUE.toFloat()).toInt().toShort()
        }
    }
}

class AndroidGuitarAudioPlayer : GuitarAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var sequenceJob: Job? = null

    override fun pluckNote(midi: Int) {
        scope.launch {
            val pcm = KarplusStrongSynthesizer.synthesizeNote(midi, durationMs = 750)
            playPcm(pcm)
        }
    }

    override fun playChord(midiNotes: List<Int>, arpeggiate: Boolean) {
        if (midiNotes.isEmpty()) return
        scope.launch {
            val delayMs = if (arpeggiate) 170 else 30
            val durMs = if (arpeggiate) 900 else 1150
            val pcm = KarplusStrongSynthesizer.synthesizeStrum(midiNotes, strumDelayMs = delayMs, durationMs = durMs)
            playPcm(pcm)
        }
    }

    override fun playSequence(midiNotes: List<Int>, noteDurationMs: Long, onNoteActive: (Int?) -> Unit) {
        sequenceJob?.cancel()
        sequenceJob = scope.launch {
            for (midi in midiNotes) {
                if (!isActive) break
                onNoteActive(midi)
                val pcm = KarplusStrongSynthesizer.synthesizeNote(midi, durationMs = (noteDurationMs + 220).toInt())
                launch { playPcm(pcm) }
                delay(noteDurationMs)
            }
            onNoteActive(null)
        }
    }

    override fun stopAll() {
        sequenceJob?.cancel()
        sequenceJob = null
    }

    override fun release() {
        stopAll()
        scope.cancel()
    }

    private fun playPcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                KarplusStrongSynthesizer.SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufferBytes = maxOf(minBuf, pcm.size * 2)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(KarplusStrongSynthesizer.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bufferBytes)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val waitMs = (pcm.size * 1000L) / KarplusStrongSynthesizer.SAMPLE_RATE + 60L
            Thread.sleep(waitMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio hardware unavailable (e.g. headless test environment)
        }
    }
}

class NoOpGuitarAudioPlayer : GuitarAudioPlayer {
    val playedNotes = mutableListOf<Int>()
    val playedChords = mutableListOf<List<Int>>()

    override fun pluckNote(midi: Int) {
        playedNotes += midi
    }

    override fun playChord(midiNotes: List<Int>, arpeggiate: Boolean) {
        playedChords += midiNotes
    }

    override fun playSequence(midiNotes: List<Int>, noteDurationMs: Long, onNoteActive: (Int?) -> Unit) {
        playedNotes += midiNotes
        onNoteActive(midiNotes.lastOrNull())
    }

    override fun stopAll() {}
    override fun release() {}
}
