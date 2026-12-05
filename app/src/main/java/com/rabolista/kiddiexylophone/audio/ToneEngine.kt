package com.rabolista.kiddiexylophone.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Process
import com.rabolista.kiddiexylophone.model.Instrument
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import kotlin.math.max

/**
 * Polyphonic stream matching the iOS live synthesizer.
 * A small AudioTrack is fed from a high-priority thread; notes are mixed in process.
 */
class ToneEngine(context: Context) {
    private val sampleRate: Int = preferredSampleRate(context)
    private val lock = ReentrantLock()
    private val voices = mutableListOf<SynthVoice>()

    @Volatile private var running = false
    private var thread: Thread? = null
    private var track: AudioTrack? = null

    fun start() {
        if (running) return
        val created = try {
            createTrack(sampleRate)
        } catch (_: Exception) {
            try {
                createTrack(44100)
            } catch (_: Exception) {
                null
            }
        } ?: return
        track = created
        running = true
        try {
            created.play()
        } catch (_: Exception) {
            running = false
            created.release()
            track = null
            return
        }
        thread = Thread({ renderLoop(created) }, "KiddieXylophoneAudio").also { it.start() }
    }

    fun stop() {
        running = false
        val current = track
        try {
            current?.pause()
        } catch (_: Exception) {
        }
        try {
            current?.flush()
        } catch (_: Exception) {
        }
        try {
            current?.stop()
        } catch (_: Exception) {
        }
        thread?.join(400)
        thread = null
        try {
            current?.release()
        } catch (_: Exception) {
        }
        track = null
        lock.withLock { voices.clear() }
    }

    fun play(frequency: Double, instrument: Instrument, volume: Double = 0.45) {
        if (!running) start()
        if (!running) return
        val rate = track?.sampleRate?.takeIf { it > 0 } ?: sampleRate
        val voice = buildVoice(frequency, instrument, rate.toDouble(), volume)
        lock.withLock { addVoice(voices, voice) }
    }

    private fun renderLoop(audio: AudioTrack) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO)
        val frames = 256
        val mixed = FloatArray(frames)
        val pcm = ShortArray(frames)
        while (running) {
            lock.withLock {
                render(voices, frames).copyInto(mixed)
            }
            if (!running) break
            for (i in 0 until frames) {
                val clamped = mixed[i].coerceIn(-1f, 1f)
                pcm[i] = (clamped * 32767f).toInt().toShort()
            }
            try {
                audio.write(pcm, 0, frames, AudioTrack.WRITE_BLOCKING)
            } catch (_: Exception) {
                if (!running) break
            }
        }
    }

    private fun createTrack(rate: Int): AudioTrack {
        val min = AudioTrack.getMinBufferSize(
            rate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        require(min > 0) { "No audio buffer for $rate" }
        val bufferBytes = max(min, 256 * 2)
        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(rate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(bufferBytes)
            .apply {
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    setPerformanceMode(AudioTrack.PERFORMANCE_MODE_LOW_LATENCY)
                }
            }
            .build()
    }

    companion object {
        private fun preferredSampleRate(context: Context): Int {
            val manager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            return manager.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)
                ?.toIntOrNull()
                ?.takeIf { it > 0 }
                ?: 48000
        }
    }
}
