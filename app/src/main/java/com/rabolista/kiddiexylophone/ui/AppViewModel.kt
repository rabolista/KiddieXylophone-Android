package com.rabolista.kiddiexylophone.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.rabolista.kiddiexylophone.KiddieXylophoneApp
import com.rabolista.kiddiexylophone.data.DeviceStore
import com.rabolista.kiddiexylophone.data.StoredState
import com.rabolista.kiddiexylophone.model.DemoData
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.Note
import com.rabolista.kiddiexylophone.model.ProgressSnapshot
import com.rabolista.kiddiexylophone.model.Recording
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AppViewModel(application: Application, private val demo: Boolean) : AndroidViewModel(application) {
    private val store = DeviceStore(application)
    private val tones get() = getApplication<KiddieXylophoneApp>().tones
    private val persistMutex = Mutex()
    private var loaded = false
    private var dirty = false
    private val litTokens = mutableMapOf<Int, Int>()

    var instrument by mutableStateOf(Instrument.Xylophone)
        private set
    var labelStyle by mutableStateOf(LabelStyle.Letters)
        private set
    var lit by mutableStateOf(setOf<Int>())
        private set
    var progress by mutableStateOf(if (demo) DemoData.progress() else ProgressSnapshot())
        private set

    init {
        viewModelScope.launch {
            val stored = store.read()
            if (!demo && !dirty) {
                instrument = stored.instrument
                labelStyle = stored.labelStyle
                progress = stored.progress
            }
            loaded = true
            if (dirty && !demo) persist()
        }
    }

    fun label(note: Note): String? = labelStyle.label(note)

    fun setInstrument(value: Instrument, preview: Boolean) {
        instrument = value
        dirty = true
        persist()
        if (preview) tones.play(Note.all[4].frequency, value)
    }

    fun chooseLabelStyle(value: LabelStyle) {
        labelStyle = value
        dirty = true
        persist()
    }

    fun strike(index: Int, lightForMs: Long = 250) {
        val note = Note.all.getOrNull(index) ?: return
        tones.play(note.frequency, instrument)
        lit = lit + index
        val token = (litTokens[index] ?: 0) + 1
        litTokens[index] = token
        viewModelScope.launch {
            kotlinx.coroutines.delay(lightForMs)
            if (litTokens[index] == token) lit = lit - index
        }
    }

    fun recordStars(songId: String, count: Int) {
        progress = progress.recordStars(songId, count)
        dirty = true
        persist()
    }

    fun recordEcho(score: Int) {
        progress = progress.recordEcho(score)
        dirty = true
        persist()
    }

    fun saveRecording(recording: Recording) {
        progress = progress.save(recording)
        dirty = true
        persist()
    }

    fun deleteRecording(id: String) {
        progress = progress.delete(id)
        dirty = true
        persist()
    }

    fun renameRecording(id: String, name: String) {
        progress = progress.rename(id, name)
        dirty = true
        persist()
    }

    private fun persist() {
        if (demo || !loaded) return
        val snapshot = StoredState(instrument, labelStyle, progress)
        viewModelScope.launch {
            persistMutex.withLock { store.write(snapshot) }
        }
    }

    companion object {
        fun factory(demo: Boolean): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
                val application = checkNotNull(
                    extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY],
                )
                @Suppress("UNCHECKED_CAST")
                return AppViewModel(application, demo) as T
            }
        }
    }
}
