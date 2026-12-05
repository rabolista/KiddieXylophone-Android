package com.rabolista.kiddiexylophone.audio

import com.rabolista.kiddiexylophone.model.Instrument
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

/**
 * One ringing note. The sample loop matches the iOS ToneEngine: sine partials,
 * a 3 ms attack, exponential decay to 1/1000, then a tanh limiter on the mix.
 */
class SynthVoice(
    val increments: DoubleArray,
    val amps: DoubleArray,
    var gain: Double,
    val decayPerSample: Double,
    val attackSamples: Int,
) {
    val phases: DoubleArray = DoubleArray(increments.size)
    var age: Int = 0

    fun nextSample(): Double {
        var sample = 0.0
        for (i in phases.indices) {
            sample += sin(phases[i]) * amps[i]
            phases[i] += increments[i]
            if (phases[i] > 2 * PI) phases[i] -= 2 * PI
        }
        val attack = minOf(1.0, age.toDouble() / attackSamples.toDouble())
        val out = sample * gain * attack
        gain *= decayPerSample
        age += 1
        return out
    }

    fun isDead(): Boolean = gain < 0.0005
}

fun buildVoice(
    frequency: Double,
    instrument: Instrument,
    sampleRate: Double,
    volume: Double = 0.45,
): SynthVoice {
    val freq = frequency * instrument.octaveShift
    val partials = instrument.partials.filter { freq * it.ratio < sampleRate / 2.2 }
    val total = partials.sumOf { it.amplitude }.let { if (it == 0.0) 1.0 else it }
    return SynthVoice(
        increments = partials.map { 2 * PI * freq * it.ratio / sampleRate }.toDoubleArray(),
        amps = partials.map { it.amplitude / total }.toDoubleArray(),
        gain = volume,
        decayPerSample = 0.001.pow(1.0 / (instrument.decay * sampleRate)),
        attackSamples = max(1, (0.003 * sampleRate).toInt()),
    )
}

/** Drop the oldest voice once more than 12 are already ringing, then add. Same cap as iOS. */
fun addVoice(voices: MutableList<SynthVoice>, voice: SynthVoice) {
    if (voices.size > 12) voices.removeAt(0)
    voices.add(voice)
}

fun render(voices: MutableList<SynthVoice>, frames: Int): FloatArray {
    val out = FloatArray(frames)
    for (frame in 0 until frames) {
        var sample = 0.0
        for (voice in voices) sample += voice.nextSample()
        out[frame] = (tanh(sample * 0.9) * 0.8).toFloat()
    }
    voices.removeAll { it.isDead() }
    return out
}
