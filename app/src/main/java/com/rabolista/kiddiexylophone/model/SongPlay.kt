package com.rabolista.kiddiexylophone.model

enum class SongPhase { Ready, Listening, Playing, Finished }

data class SongPlayState(
    val phase: SongPhase = SongPhase.Ready,
    val position: Int = 0,
    val mistakes: Int = 0,
    val earned: Int = 0,
    val shake: Int = 0,
)

object SongPlay {
    /** Seconds per beat while listening. Same tempo as the iOS app. */
    const val BEAT_SECONDS = 0.42
    val fanfare = listOf(0, 2, 4, 7)

    fun listenDelayMillis(beats: Double): Long = (beats * BEAT_SECONDS * 1000.0).toLong()

    fun statusText(state: SongPlayState, noteCount: Int): String = when (state.phase) {
        SongPhase.Ready -> "Listen first, or start playing!"
        SongPhase.Listening -> "Listen…"
        SongPhase.Playing -> "Tap the glowing bar • ${state.position}/$noteCount"
        SongPhase.Finished -> "You did it!"
    }

    fun hint(state: SongPlayState, notes: List<Int>): Int? =
        if (state.phase == SongPhase.Playing) notes.getOrNull(state.position) else null

    fun inputEnabled(state: SongPlayState): Boolean = state.phase != SongPhase.Listening

    fun listen(state: SongPlayState): SongPlayState =
        state.copy(phase = SongPhase.Listening, position = 0, mistakes = 0, earned = 0)

    fun stopListening(state: SongPlayState): SongPlayState =
        state.copy(phase = SongPhase.Ready, position = 0)

    fun startPlaying(state: SongPlayState): SongPlayState =
        state.copy(phase = SongPhase.Playing, position = 0, mistakes = 0, earned = 0)

    fun closeCelebration(state: SongPlayState): SongPlayState =
        state.copy(phase = SongPhase.Ready, position = 0)

    fun mistakeMessage(mistakes: Int): String =
        if (mistakes == 0) "Perfect, no mistakes!"
        else "$mistakes oops${if (mistakes == 1) "" else "es"}"

    fun tap(state: SongPlayState, index: Int, notes: List<Int>): TapResult {
        if (state.phase != SongPhase.Playing || state.position >= notes.size) {
            return TapResult.Ignored(state)
        }
        if (index == notes[state.position]) {
            val next = state.position + 1
            if (next == notes.size) {
                val stars = StarScoring.forMistakes(state.mistakes)
                return TapResult.Finished(
                    state.copy(position = next, phase = SongPhase.Finished, earned = stars),
                    stars,
                )
            }
            return TapResult.Advance(state.copy(position = next))
        }
        return TapResult.Miss(state.copy(mistakes = state.mistakes + 1, shake = state.shake + 1))
    }

    sealed interface TapResult {
        data class Advance(val state: SongPlayState) : TapResult
        data class Miss(val state: SongPlayState) : TapResult
        data class Finished(val state: SongPlayState, val stars: Int) : TapResult
        data class Ignored(val state: SongPlayState) : TapResult
    }
}
