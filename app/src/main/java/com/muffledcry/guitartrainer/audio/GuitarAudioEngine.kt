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
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.exp
import kotlin.random.Random

interface GuitarAudioPlayer {
    fun pluckNote(midi: Int)
    fun playChord(midiNotes: List<Int>, arpeggiate: Boolean = false)
    fun playSequence(midiNotes: List<Int>, noteDurationMs: Long = 380L, onNoteActive: (Int?) -> Unit = {})
    /** Simultaneous attacks with individual sounding lengths (milliseconds).
     * Test/fallback players may delegate to existing note/chord playback. */
    fun playTimedPitches(notes: List<Pair<Int, Long>>) {
        if (notes.size == 1) pluckNote(notes[0].first)
        else if (notes.isNotEmpty()) playChord(notes.map { it.first }, arpeggiate = false)
    }
    /** Short bounded acoustic metronome click (downbeat accent, main beat, or subdivision). */
    fun playMetronomeClick(accent: Boolean, isBeat: Boolean) {}
    fun stopAll()
    fun release()
}

/**
 * Pure Kotlin Karplus-Strong plucked acoustic guitar synthesizer.
 * Generates warm, natural-decaying PCM16 guitar samples without requiring external soundfonts.
 */
object KarplusStrongSynthesizer {
    const val SAMPLE_RATE = 44100

    fun synthesizeNote(midi: Int, durationMs: Int = 850, gain: Float = 0.55f): ShortArray {
        val freq = NoteSpelling.midiToFrequencyHz(midi.coerceIn(0, 127))
        // Scores may include pitches outside the guitar's fret range. Keep
        // those exact MIDI frequencies audible (including extremes) instead
        // of clamping the pitch to the plucked-string model's useful range.
        if (midi !in 35..90) {
            val samples = (SAMPLE_RATE * durationMs) / 1000
            val fade = minOf(1200, (samples / 4).coerceAtLeast(1))
            return ShortArray(samples) { i ->
                val t = i.toDouble() / SAMPLE_RATE
                val release = ((samples - i).toDouble() / fade).coerceAtMost(1.0)
                (sin(2 * PI * freq * t) * exp(-t * 4.0) * release * gain * Short.MAX_VALUE)
                    .toInt().coerceIn(-32768, 32767).toShort()
            }
        }
        val period = (SAMPLE_RATE / freq).roundToInt().coerceAtLeast(3)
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
        val releaseSamples = minOf(1200, (totalSamples / 4).coerceAtLeast(1))
        val decay = 0.996f
        for (s in 0 until totalSamples) {
            val nextIdx = (idx + 1) % period
            val sample = ring[idx]
            ring[idx] = 0.5f * (sample + ring[nextIdx]) * decay
            idx = nextIdx

            val fadeOut = if (s > totalSamples - releaseSamples) {
                (totalSamples - s).coerceAtLeast(0) / releaseSamples.toFloat()
            } else {
                1f
            }
            val scaled = (sample * gain * fadeOut * Short.MAX_VALUE)
                .coerceIn(Short.MIN_VALUE.toFloat(), Short.MAX_VALUE.toFloat())
            out[s] = scaled.toInt().toShort()
        }
        return out
    }

    /** Zero-offset mix: chord pitches start at the same PCM sample and stop
     * at their own notated length, unlike the strummed chord demo. */
    fun synthesizeSimultaneous(notes: List<Pair<Int, Long>>): ShortArray {
        if (notes.isEmpty()) return ShortArray(0)
        require(notes.size <= 32) { "Too many simultaneous pitches" }
        // A plucked guitar sample naturally decays to silence; cap very long
        // tied sounds to keep memory bounded. Transport still uses exact time.
        val lengths = notes.map { it.second.coerceIn(1, 30_000).toInt() }
        val mix = FloatArray(SAMPLE_RATE * lengths.max() / 1000)
        val gain = 0.80f / notes.size.coerceAtLeast(1)
        notes.forEachIndexed { index, (midi, _) ->
            val pcm = synthesizeNote(midi, lengths[index], gain)
            pcm.forEachIndexed { sample, value -> mix[sample] += value.toFloat() }
        }
        return ShortArray(mix.size) { i -> mix[i].coerceIn(Short.MIN_VALUE.toFloat(), Short.MAX_VALUE.toFloat()).toInt().toShort() }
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

    /** Generates a short, bounded percussive woodblock-style metronome click. */
    fun synthesizeClick(frequencyHz: Double, durationMs: Int = 25, gain: Float = 0.65f): ShortArray {
        val totalSamples = (SAMPLE_RATE * durationMs.coerceIn(10, 60)) / 1000
        return ShortArray(totalSamples) { i ->
            val t = i.toDouble() / SAMPLE_RATE
            val attack = (i.toDouble() / 22.0).coerceAtMost(1.0)
            val env = attack * exp(-t * 130.0)
            val body = sin(2.0 * PI * frequencyHz * t) + 0.35 * sin(2.0 * PI * (frequencyHz * 2.15) * t)
            (body * 0.72 * env * gain * Short.MAX_VALUE)
                .toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }
}

class AndroidGuitarAudioPlayer : GuitarAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var sequenceJob: Job? = null
    private var metronomeJob: Job? = null

    private val accentClickPcm by lazy { KarplusStrongSynthesizer.synthesizeClick(1280.0, durationMs = 28, gain = 0.72f) }
    private val beatClickPcm by lazy { KarplusStrongSynthesizer.synthesizeClick(880.0, durationMs = 24, gain = 0.56f) }
    private val subClickPcm by lazy { KarplusStrongSynthesizer.synthesizeClick(640.0, durationMs = 18, gain = 0.36f) }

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

    override fun playTimedPitches(notes: List<Pair<Int, Long>>) {
        if (notes.isEmpty()) return
        scope.launch {
            val pcm = KarplusStrongSynthesizer.synthesizeSimultaneous(notes)
            ensureActive()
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

    override fun playMetronomeClick(accent: Boolean, isBeat: Boolean) {
        val pcm = when {
            accent -> accentClickPcm
            isBeat -> beatClickPcm
            else -> subClickPcm
        }
        // Keep at most one short click active at a time (no unbounded track overlap).
        metronomeJob?.cancel()
        metronomeJob = scope.launch {
            playPcm(pcm)
        }
    }

    override fun stopAll() {
        // Also stop one-shot, metronome, and timed score sounds, not just sequences.
        scope.coroutineContext[Job]?.children?.forEach { it.cancel() }
        sequenceJob = null
        metronomeJob = null
    }

    override fun release() {
        stopAll()
        scope.cancel()
    }

    private suspend fun playPcm(pcm: ShortArray) {
        if (pcm.isEmpty()) return
        var track: AudioTrack? = null
        try {
            coroutineContext.ensureActive()
            val minBuf = AudioTrack.getMinBufferSize(
                KarplusStrongSynthesizer.SAMPLE_RATE,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            val bufferBytes = maxOf(minBuf, pcm.size * 2)
            track = AudioTrack.Builder()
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
            coroutineContext.ensureActive()
            track.play()
            delay((pcm.size * 1000L) / KarplusStrongSynthesizer.SAMPLE_RATE + 20L)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            // Audio hardware unavailable (e.g. headless test environment)
        } finally {
            track?.let {
                runCatching { it.stop() }
                runCatching { it.release() }
            }
        }
    }
}

class NoOpGuitarAudioPlayer : GuitarAudioPlayer {
    val playedNotes = mutableListOf<Int>()
    val playedChords = mutableListOf<List<Int>>()
    val playedClicks = mutableListOf<Pair<Boolean, Boolean>>()

    override fun playMetronomeClick(accent: Boolean, isBeat: Boolean) {
        playedClicks += (accent to isBeat)
    }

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

    val playedTimedPitches = mutableListOf<List<Pair<Int, Long>>>()
    override fun playTimedPitches(notes: List<Pair<Int, Long>>) {
        playedTimedPitches += notes.toList()
        super.playTimedPitches(notes)
    }

    override fun stopAll() {}
    override fun release() {}
}
