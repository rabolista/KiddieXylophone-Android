package com.rabolista.kiddiexylophone.model

import kotlin.math.max

enum class EchoLevel(val title: String, val bars: List<Int>) {
    Easy("Easy (4 bars)", listOf(0, 2, 4, 7)),
    Normal("Normal (8 bars)", (0..7).toList()),
}

enum class EchoPhase { Idle, Showing, YourTurn, GameOver }

data class EchoState(
    val phase: EchoPhase = EchoPhase.Idle,
    val level: EchoLevel = EchoLevel.Easy,
    val sequence: List<Int> = emptyList(),
    val inputIndex: Int = 0,
    val message: String = EchoGame.IDLE_MESSAGE,
) {
    /** Notes completed. A failed round does not count the note that was missed. */
    val score: Int
        get() = max(0, sequence.size - if (phase == EchoPhase.GameOver) 1 else 0)
}

object EchoGame {
    const val IDLE_MESSAGE = "Listen, then play it back!"
    val praises = listOf("Great!", "Awesome!", "You got it!", "Super!")

    /** Gap between demo notes. Shrinks a little as the tune grows, but never under 0.3s. */
    fun gapSeconds(length: Int): Double = max(0.3, 0.6 - length * 0.02)

    fun displayedScore(state: EchoState): Int =
        if (state.phase == EchoPhase.Idle) 0 else state.score

    fun inputEnabled(state: EchoState): Boolean = state.phase != EchoPhase.Showing

    /** Bars that are faded and can't be played. None while waiting on the start screen. */
    fun dimmed(state: EchoState): Set<Int> =
        if (state.phase == EchoPhase.Idle) emptySet()
        else (0..7).toSet() - state.level.bars.toSet()

    fun stopped(state: EchoState): EchoState = EchoState(level = state.level)

    fun startRound(state: EchoState, note: Int, reset: Boolean): EchoState {
        val base = if (reset) state.copy(sequence = emptyList(), inputIndex = 0) else state
        return base.copy(
            sequence = base.sequence + note,
            inputIndex = 0,
            phase = EchoPhase.Showing,
            message = "Listen…",
        )
    }

    fun shown(state: EchoState): EchoState {
        val count = state.sequence.size
        val word = if (count == 1) "note" else "notes"
        return state.copy(phase = EchoPhase.YourTurn, message = "Your turn! ($count $word)")
    }

    fun tap(state: EchoState, index: Int, praise: String): TapResult {
        if (state.phase != EchoPhase.YourTurn) return TapResult.Ignored(state)
        if (index == state.sequence[state.inputIndex]) {
            val next = state.inputIndex + 1
            if (next == state.sequence.size) {
                return TapResult.RoundComplete(
                    state.copy(inputIndex = next, phase = EchoPhase.Showing, message = praise),
                )
            }
            return TapResult.Continue(state.copy(inputIndex = next))
        }
        val remembered = state.sequence.size - 1
        val word = if (remembered == 1) "note" else "notes"
        return TapResult.GameOver(
            state = state.copy(
                phase = EchoPhase.GameOver,
                message = "Oops! You remembered $remembered $word.",
            ),
            remembered = remembered,
        )
    }

    sealed interface TapResult {
        data class Continue(val state: EchoState) : TapResult
        data class RoundComplete(val state: EchoState) : TapResult
        data class GameOver(val state: EchoState, val remembered: Int) : TapResult
        data class Ignored(val state: EchoState) : TapResult
    }
}
