package com.rabolista.kiddiexylophone.model

/**
 * Stars earned per song, best Echo score and saved recordings.
 * Pure snapshot so the rules can be unit tested; DataStore persists it on device.
 */
data class ProgressSnapshot(
    val stars: Map<String, Int> = emptyMap(),
    val bestEcho: Int = 0,
    val recordings: List<Recording> = emptyList(),
) {
    val totalStars: Int get() = stars.values.sum()

    /** Keep the better star count. A worse replay does not replace a better one. */
    fun recordStars(songId: String, count: Int): ProgressSnapshot {
        val previous = stars[songId] ?: 0
        if (count <= previous) return this
        return copy(stars = stars + (songId to count))
    }

    fun recordEcho(score: Int): ProgressSnapshot {
        if (score <= bestEcho) return this
        return copy(bestEcho = score)
    }

    fun save(recording: Recording): ProgressSnapshot =
        copy(recordings = listOf(recording) + recordings)

    fun delete(id: String): ProgressSnapshot =
        copy(recordings = recordings.filterNot { it.id == id })

    fun rename(id: String, name: String): ProgressSnapshot {
        val trimmed = name.trim().ifEmpty { "My song" }
        if (recordings.none { it.id == id }) return this
        return copy(recordings = recordings.map { if (it.id == id) it.copy(name = trimmed) else it })
    }
}

/** Same seed the iOS app uses for the `-demoData` screenshot launch argument. */
object DemoData {
    fun progress(): ProgressSnapshot = ProgressSnapshot(
        stars = mapOf(
            "hotcross" to 3,
            "mary" to 3,
            "twinkle" to 2,
            "row" to 1,
            "scale" to 3,
        ),
        bestEcho = 7,
    )
}

/** 0 mistakes = 3 stars, 1–3 mistakes = 2, anything more = 1. */
object StarScoring {
    fun forMistakes(mistakes: Int): Int = when {
        mistakes <= 0 -> 3
        mistakes <= 3 -> 2
        else -> 1
    }
}
