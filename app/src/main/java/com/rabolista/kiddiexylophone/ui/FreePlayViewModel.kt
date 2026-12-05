package com.rabolista.kiddiexylophone.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rabolista.kiddiexylophone.model.Hit
import com.rabolista.kiddiexylophone.model.Recording
import com.rabolista.kiddiexylophone.model.defaultRecordingName
import com.rabolista.kiddiexylophone.model.prepareRecording
import java.util.UUID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class FreePlayViewModel(private val app: AppViewModel) : ViewModel() {
    var isRecording by mutableStateOf(false)
        private set
    var hits by mutableStateOf(listOf<Hit>())
        private set
    var recordStartNs by mutableStateOf(0L)
        private set
    var showSave by mutableStateOf(false)
        private set
    var pendingName by mutableStateOf("")
        private set
    var showRecordings by mutableStateOf(false)
    var playingId by mutableStateOf<String?>(null)
        private set
    var renameTarget by mutableStateOf<Recording?>(null)
        private set

    private var playback: Job? = null

    fun onStrike(index: Int) {
        if (!isRecording) return
        val seconds = (System.nanoTime() - recordStartNs) / 1_000_000_000.0
        hits = hits + Hit(index, seconds)
    }

    fun startRecording() {
        playback?.cancel()
        playingId = null
        hits = emptyList()
        recordStartNs = System.nanoTime()
        isRecording = true
    }

    fun stopRecording() {
        isRecording = false
        if (hits.isEmpty()) return
        pendingName = defaultRecordingName(app.progress.recordings.size)
        showSave = true
    }

    fun save(name: String) {
        val recording = prepareRecording(
            name = name,
            hits = hits,
            instrument = app.instrument,
            id = UUID.randomUUID().toString(),
            nowEpochMs = System.currentTimeMillis(),
        )
        if (recording != null) app.saveRecording(recording)
        hits = emptyList()
        showSave = false
    }

    fun discard() {
        hits = emptyList()
        showSave = false
    }

    fun play(recording: Recording) {
        playback?.cancel()
        if (playingId == recording.id) {
            playingId = null
            return
        }
        playingId = recording.id
        val saved = app.instrument
        val recorded = com.rabolista.kiddiexylophone.model.Instrument.fromKey(recording.instrument)
        if (recorded != null) app.setInstrument(recorded, preview = false)
        playback = viewModelScope.launch {
            try {
                val start = System.nanoTime()
                for (hit in recording.hits) {
                    val elapsed = (System.nanoTime() - start) / 1_000_000_000.0
                    val wait = hit.time - elapsed
                    if (wait > 0) delay((wait * 1000).toLong())
                    if (!isActive) break
                    app.strike(hit.note)
                }
                delay(500)
            } finally {
                app.setInstrument(saved, preview = false)
                if (playingId == recording.id) playingId = null
            }
        }
    }

    fun stopPlayback() {
        playback?.cancel()
        playingId = null
    }

    fun beginRename(recording: Recording) {
        renameTarget = recording
    }

    fun confirmRename(name: String) {
        val id = renameTarget?.id ?: return
        app.renameRecording(id, name)
        renameTarget = null
    }

    fun cancelRename() {
        renameTarget = null
    }

    override fun onCleared() {
        playback?.cancel()
    }

    companion object {
        fun factory(app: AppViewModel): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return FreePlayViewModel(app) as T
            }
        }
    }
}
