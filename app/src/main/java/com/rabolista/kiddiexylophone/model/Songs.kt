package com.rabolista.kiddiexylophone.model

/**
 * Traditional, public-domain children's tunes, written on the eight bars (0 = C … 7 = high C).
 * Melodies and beat lengths are copied from the iOS app.
 */
data class Song(
    val id: String,
    val title: String,
    val emoji: String,
    val notes: List<Int>,
    val beats: List<Double>,
) {
    val difficulty: Int
        get() = when {
            notes.size < 20 -> 1
            notes.size < 40 -> 2
            else -> 3
        }

    init {
        require(notes.size == beats.size) { "$id has ${notes.size} notes and ${beats.size} beats" }
        require(notes.all { it in 0..7 }) { "$id has a note outside the eight bars" }
        require(beats.all { it > 0.0 }) { "$id has a non-positive beat" }
    }

    companion object {
        val all: List<Song> = listOf(
            Song(
                id = "hotcross",
                title = "Hot Cross Buns",
                emoji = "🥐",
                notes = listOf(2, 1, 0, 2, 1, 0, 0, 0, 0, 0, 1, 1, 1, 1, 2, 1, 0),
                beats = listOf(1.0, 1.0, 2.0, 1.0, 1.0, 2.0, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 1.0, 1.0, 2.0),
            ),
            Song(
                id = "mary",
                title = "Mary Had a Little Lamb",
                emoji = "🐑",
                notes = listOf(2, 1, 0, 1, 2, 2, 2, 1, 1, 1, 2, 4, 4, 2, 1, 0, 1, 2, 2, 2, 2, 1, 1, 2, 1, 0),
                beats = listOf(1, 1, 1, 1, 1, 1, 2, 1, 1, 2, 1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 4).map { it.toDouble() },
            ),
            Song(
                id = "twinkle",
                title = "Twinkle Twinkle Little Star",
                emoji = "⭐",
                notes = listOf(
                    0, 0, 4, 4, 5, 5, 4, 3, 3, 2, 2, 1, 1, 0,
                    4, 4, 3, 3, 2, 2, 1, 4, 4, 3, 3, 2, 2, 1,
                    0, 0, 4, 4, 5, 5, 4, 3, 3, 2, 2, 1, 1, 0,
                ),
                beats = listOf(
                    1, 1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 1, 1, 2,
                    1, 1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 1, 1, 2,
                    1, 1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 1, 1, 2,
                ).map { it.toDouble() },
            ),
            Song(
                id = "row",
                title = "Row, Row, Row Your Boat",
                emoji = "🚣",
                notes = listOf(0, 0, 0, 1, 2, 2, 1, 2, 3, 4, 7, 7, 7, 4, 4, 4, 2, 2, 2, 0, 0, 0, 4, 3, 2, 1, 0),
                beats = listOf(
                    1.5, 1.5, 1.0, 0.5, 1.5, 1.0, 0.5, 1.0, 0.5, 3.0,
                    0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5, 0.5,
                    1.0, 0.5, 1.0, 0.5, 3.0,
                ),
            ),
            Song(
                id = "london",
                title = "London Bridge",
                emoji = "🌉",
                notes = listOf(4, 5, 4, 3, 2, 3, 4, 1, 2, 3, 2, 3, 4, 4, 5, 4, 3, 2, 3, 4, 1, 4, 2, 0),
                beats = listOf(
                    1.5, 0.5, 1.0, 1.0, 1.0, 1.0, 2.0, 1.0, 1.0, 2.0, 1.0, 1.0, 2.0,
                    1.5, 0.5, 1.0, 1.0, 1.0, 1.0, 2.0, 2.0, 2.0, 1.0, 3.0,
                ),
            ),
            Song(
                id = "ode",
                title = "Ode to Joy",
                emoji = "🎻",
                notes = listOf(
                    2, 2, 3, 4, 4, 3, 2, 1, 0, 0, 1, 2, 2, 1, 1,
                    2, 2, 3, 4, 4, 3, 2, 1, 0, 0, 1, 2, 1, 0, 0,
                ),
                beats = listOf(
                    1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1.5, 0.5, 2,
                    1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1.5, 0.5, 2,
                ).map { it.toDouble() },
            ),
            Song(
                id = "jingle",
                title = "Jingle Bells",
                emoji = "🛷",
                notes = listOf(2, 2, 2, 2, 2, 2, 2, 4, 0, 1, 2, 3, 3, 3, 3, 3, 2, 2, 2, 2, 1, 1, 2, 1, 4),
                beats = listOf(
                    1, 1, 2, 1, 1, 2, 1, 1, 1.5, 0.5, 4,
                    1, 1, 1.5, 0.5, 1, 1, 1, 0.5, 0.5, 1, 1, 1, 2, 2,
                ).map { it.toDouble() },
            ),
            Song(
                id = "scale",
                title = "Up and Down the Rainbow",
                emoji = "🌈",
                notes = listOf(0, 1, 2, 3, 4, 5, 6, 7, 7, 6, 5, 4, 3, 2, 1, 0),
                beats = listOf(1, 1, 1, 1, 1, 1, 1, 2, 1, 1, 1, 1, 1, 1, 1, 2).map { it.toDouble() },
            ),
        )

        fun byId(id: String): Song = all.first { it.id == id }
    }
}
