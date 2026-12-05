package com.rabolista.kiddiexylophone.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rabolista.kiddiexylophone.model.EchoGame
import com.rabolista.kiddiexylophone.model.EchoLevel
import com.rabolista.kiddiexylophone.model.EchoPhase
import com.rabolista.kiddiexylophone.model.EchoState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class EchoViewModel(private val app: AppViewModel) : ViewModel() {
    var state by mutableStateOf(EchoState())
        private set

    private var job: Job? = null

    fun setLevel(level: EchoLevel) {
        if (state.phase == EchoPhase.Idle || state.phase == EchoPhase.GameOver) {
            state = state.copy(level = level)
        }
    }

    fun start() {
        launchRound(reset = true, praiseDelayMs = 0)
    }

    fun stop() {
        job?.cancel()
        state = EchoGame.stopped(state)
    }

    fun tap(index: Int) {
        when (val result = EchoGame.tap(state, index, EchoGame.praises.random())) {
            is EchoGame.TapResult.Ignored -> Unit
            is EchoGame.TapResult.Continue -> state = result.state
            is EchoGame.TapResult.GameOver -> {
                state = result.state
                app.recordEcho(result.remembered)
            }
            is EchoGame.TapResult.RoundComplete -> {
                state = result.state
                launchRound(reset = false, praiseDelayMs = 800)
            }
        }
    }

    /** Screenshot helper: one note has just been shown and it is the child's turn. */
    fun previewYourTurn() {
        job?.cancel()
        val started = EchoGame.startRound(EchoState(), EchoLevel.Easy.bars.first(), reset = true)
        state = EchoGame.shown(started)
    }

    private fun launchRound(reset: Boolean, praiseDelayMs: Long) {
        job?.cancel()
        job = viewModelScope.launch {
            if (praiseDelayMs > 0) delay(praiseDelayMs)
            ensureActive()
            val note = state.level.bars.random()
            state = EchoGame.startRound(state, note, reset)
            val sequence = state.sequence
            delay(700)
            val gapMs = (EchoGame.gapSeconds(sequence.size) * 1000).toLong()
            for (n in sequence) {
                ensureActive()
                app.strike(n, (gapMs * 0.8).toLong())
                delay(gapMs)
            }
            ensureActive()
            if (state.phase == EchoPhase.Showing && state.sequence == sequence) {
                state = EchoGame.shown(state)
            }
        }
    }

    override fun onCleared() {
        job?.cancel()
    }

    companion object {
        fun factory(app: AppViewModel): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return EchoViewModel(app) as T
            }
        }
    }
}
