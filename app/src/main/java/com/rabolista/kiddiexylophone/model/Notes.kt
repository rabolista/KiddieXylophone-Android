package com.rabolista.kiddiexylophone.model

import kotlin.math.pow

/** sRGB color kept out of Compose so music logic can be unit tested. */
data class Rgb(val r: Float, val g: Float, val b: Float)

/**
 * The eight bars of the xylophone: one octave of C major, C5 to C6.
 * Frequencies match the iOS app: C5 = 523.25 Hz.
 */
data class Note(
    val id: Int,
    val name: String,
    val solfege: String,
    val semitone: Int,
    val color: Rgb,
) {
    val frequency: Double get() = 523.25 * 2.0.pow(semitone / 12.0)

    companion object {
        val all: List<Note> = listOf(
            Note(0, "C", "Do", 0, Rgb(0.95f, 0.26f, 0.30f)),
            Note(1, "D", "Re", 2, Rgb(1.00f, 0.55f, 0.15f)),
            Note(2, "E", "Mi", 4, Rgb(1.00f, 0.80f, 0.10f)),
            Note(3, "F", "Fa", 5, Rgb(0.35f, 0.80f, 0.30f)),
            Note(4, "G", "Sol", 7, Rgb(0.15f, 0.70f, 0.85f)),
            Note(5, "A", "La", 9, Rgb(0.25f, 0.45f, 0.95f)),
            Note(6, "B", "Ti", 11, Rgb(0.55f, 0.35f, 0.90f)),
            Note(7, "C", "Do", 12, Rgb(0.90f, 0.35f, 0.75f)),
        )
    }
}

enum class LabelStyle(val storageKey: String, val title: String) {
    Letters("letters", "C D E"),
    Solfege("solfege", "Do Re Mi"),
    None("none", "None"),
    ;

    fun label(note: Note): String? = when (this) {
        Letters -> note.name
        Solfege -> note.solfege
        None -> null
    }

    companion object {
        fun fromKey(key: String?): LabelStyle? = entries.firstOrNull { it.storageKey == key }
    }
}
