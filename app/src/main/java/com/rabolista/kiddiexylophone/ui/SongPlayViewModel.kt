package com.rabolista.kiddiexylophone.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rabolista.kiddiexylophone.model.Song
import com.rabolista.kiddiexylophone.model.SongPhase
import com.rabolista.kiddiexylophone.model.SongPlay
import com.rabolista.kiddiexylophone.model.SongPlayState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SongPlayViewModel(private val app: AppViewModel) : ViewModel() {
    var songId by mutableStateOf<String?>(null)
        private set
    var state by mutableStateOf(SongPlayState())
        private set

    private var job: Job? = null

    fun open(song: Song) {
        if (songId == song.id) return
        job?.cancel()
        songId = song.id
        state = SongPlayState()
    }

    /** Forget the open song so the next visit starts from the beginning. */
    fun abandon() {
        job?.cancel()
        songId = null
        state = SongPlayState()
    }

    fun previewPlaying(song: Song, position: Int) {
        job?.cancel()
        songId = song.id
        state = SongPlayState(phase = SongPhase.Playing, position = position)
    }

    fun listen(song: Song) {
        job?.cancel()
        state = SongPlay.listen(state)
        job = viewModelScope.launch {
            for ((i, note) in song.notes.withIndex()) {
                if (!isActive) return@launch
                state = state.copy(position = i)
                app.strike(note, 300)
                delay(SongPlay.listenDelayMillis(song.beats[i]))
            }
            state = state.copy(position = song.notes.size)
            delay(400)
            if (isActive) state = SongPlay.stopListening(state)
        }
    }

    fun stopListening() {
        job?.cancel()
        state = SongPlay.stopListening(state)
    }

    fun startPlaying() {
        job?.cancel()
        state = SongPlay.startPlaying(state)
    }

    fun closeCelebration() {
        state = SongPlay.closeCelebration(state)
    }

    fun tap(song: Song, index: Int) {
        when (val result = SongPlay.tap(state, index, song.notes)) {
            is SongPlay.TapResult.Ignored -> Unit
            is SongPlay.TapResult.Advance -> state = result.state
            is SongPlay.TapResult.Miss -> state = result.state
            is SongPlay.TapResult.Finished -> {
                state = result.state
                app.recordStars(song.id, result.stars)
                job = viewModelScope.launch {
                    delay(400)
                    for (note in SongPlay.fanfare) {
                        if (!isActive) return@launch
                        app.strike(note, 200)
                        delay(90)
                    }
                }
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
                return SongPlayViewModel(app) as T
            }
        }
    }
}
