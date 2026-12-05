package com.rabolista.kiddiexylophone.model

data class Partial(val ratio: Double, val amplitude: Double)

/**
 * The sound of each instrument, made from a few sine partials with a decaying envelope.
 * Storage keys match the iOS raw values.
 */
enum class Instrument(
    val storageKey: String,
    val title: String,
    val emoji: String,
    val partials: List<Partial>,
    /** Seconds for the sound to fade to about 1/1000 of its start. */
    val decay: Double,
    val octaveShift: Double,
) {
    Xylophone(
        "xylophone", "Xylophone", "🎵",
        listOf(Partial(1.0, 1.0), Partial(3.0, 0.35), Partial(6.0, 0.12)),
        decay = 0.7, octaveShift = 1.0,
    ),
    Marimba(
        "marimba", "Marimba", "🥁",
        listOf(Partial(1.0, 1.0), Partial(4.0, 0.22), Partial(9.9, 0.05)),
        decay = 1.1, octaveShift = 1.0,
    ),
    Bells(
        "bells", "Bells", "🔔",
        listOf(Partial(1.0, 1.0), Partial(2.76, 0.55), Partial(5.4, 0.35), Partial(8.93, 0.2)),
        decay = 2.6, octaveShift = 1.0,
    ),
    MusicBox(
        "musicBox", "Music Box", "🎁",
        listOf(Partial(1.0, 1.0), Partial(2.0, 0.3), Partial(3.0, 0.15), Partial(4.0, 0.08)),
        decay = 1.4, octaveShift = 2.0,
    ),
    ;

    companion object {
        fun fromKey(key: String?): Instrument? = entries.firstOrNull { it.storageKey == key }
    }
}
