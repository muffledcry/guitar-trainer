package com.muffledcry.guitartrainer.audio

import android.annotation.SuppressLint
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.os.SystemClock
import com.muffledcry.guitartrainer.domain.GuitarPitchDetector
import com.muffledcry.guitartrainer.domain.PitchEstimate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.PI
import kotlin.math.sin

/** Mic samples are transient RAM only; nothing stored, uploaded, or logged. */
class TunerAudio {
    private val exclusive = Mutex()
    @SuppressLint("MissingPermission") // Caller explicitly obtains RECORD_AUDIO before collection.
    fun pitches(): Flow<PitchEstimate?> = flow {
        exclusive.withLock {
            val record = openRecord()
            var started = false
            try {
                record.startRecording()
                started = record.recordingState == AudioRecord.RECORDSTATE_RECORDING
                check(started) { "Microphone did not start." }
                val sampleRate = record.sampleRate
                val frame = ShortArray(sampleRate * GuitarPitchDetector.FRAME_MS / 1000)
                var filled = 0
                var lastInputAt = SystemClock.elapsedRealtime()
                var inputStale = false
                while (true) {
                    currentCoroutineContext().ensureActive()
                    // Non-blocking read allows cancellation even if the input
                    // becomes muted, starved, or disconnected mid-capture.
                    val read = record.read(frame, filled, frame.size - filled, AudioRecord.READ_NON_BLOCKING)
                    if (read < 0) error("Microphone input unavailable.")
                    if (read == 0) {
                        val inputGap = SystemClock.elapsedRealtime() - lastInputAt
                        if (inputGap >= 5_000L) error("Microphone input stopped.")
                        if (inputGap >= 400L && !inputStale) {
                            // A starved/disconnected input must not freeze the last
                            // convincing reading on screen. Discard any partial frame.
                            emit(null)
                            filled = 0
                            inputStale = true
                        }
                        delay(10)
                        continue
                    }
                    lastInputAt = SystemClock.elapsedRealtime()
                    inputStale = false
                    filled += read
                    if (filled == frame.size) {
                        emit(GuitarPitchDetector.detect(frame, sampleRate))
                        filled = 0
                    }
                }
            } finally {
                if (started) runCatching { record.stop() }
                record.release()
            }
        }
    }.flowOn(Dispatchers.Default)

    @SuppressLint("MissingPermission")
    private fun openRecord(): AudioRecord {
        for (sampleRate in listOf(48000, 44100, 22050)) {
            val minBytes = AudioRecord.getMinBufferSize(
                sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
            )
            if (minBytes <= 0) continue
            val record = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minBytes * 2, sampleRate / 2 * 2),
                )
            } catch (e: SecurityException) {
                throw e
            } catch (_: IllegalArgumentException) {
                continue
            }
            if (record.state == AudioRecord.STATE_INITIALIZED) return record
            record.release()
        }
        error("No compatible microphone input.")
    }

    /** Short, quiet exact-frequency reference tone, distinct from synthesized guitar notes. */
    suspend fun playReference(frequencyHz: Double) = withContext(Dispatchers.IO) {
        exclusive.withLock {
            require(frequencyHz.isFinite() && frequencyHz in 45.0..500.0)
            val rate = 22050
            val samples = ShortArray(rate)
            val fadeSamples = rate / 25
            for (i in samples.indices) {
                val fade = minOf(1.0, i.toDouble() / fadeSamples, (samples.lastIndex - i).toDouble() / fadeSamples)
                val phase = 2.0 * PI * frequencyHz * i / rate
                samples[i] = (Short.MAX_VALUE * fade * (0.14 * sin(phase) + 0.05 * sin(2.0 * phase))).toInt().toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build())
                .setAudioFormat(AudioFormat.Builder()
                    .setSampleRate(rate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build())
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
            try {
                check(track.state == AudioTrack.STATE_INITIALIZED && track.write(samples, 0, samples.size) == samples.size)
                track.play()
                delay(1050)
            } finally {
                runCatching { track.stop() }
                track.release()
            }
        }
    }
}
