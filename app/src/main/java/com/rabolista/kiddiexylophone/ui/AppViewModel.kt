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
import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.DemoData
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.Note
import com.rabolista.kiddiexylophone.model.ProgressSnapshot
import com.rabolista.kiddiexylophone.model.Recording
import com.rabolista.kiddiexylophone.model.SettingsSnapshot
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AppViewModel(application: Application, private val demo: Boolean) : AndroidViewModel(application) {
    private val store = DeviceStore(application)
    private val tones get() = getApplication<KiddieXylophoneApp>().tones
    private val persistMutex = Mutex()
    private var snapshot = SettingsSnapshot(current = initialSettings(demo))
    private val litTokens = mutableMapOf<Int, Int>()

    /** Shared by every screen. Instrument, labels, and progress move together. */
    var settings by mutableStateOf(initialSettings(demo))
        private set
    var lit by mutableStateOf(setOf<Int>())
        private set

    val instrument get() = settings.instrument
    val labelStyle get() = settings.labelStyle
    val progress get() = settings.progress

    init {
        if (demo) {
            snapshot = snapshot.copy(loaded = true)
        } else {
            viewModelScope.launch {
                val stored = store.read()
                snapshot = snapshot.applyLoaded(stored.settings)
                settings = snapshot.current
                if (snapshot.dirty) persist()
            }
        }
    }

    fun label(note: Note): String? = labelStyle.label(note)

    fun setInstrument(value: Instrument, preview: Boolean) {
        val next = snapshot.withInstrument(value)
        if (next != snapshot) {
            snapshot = next
            settings = snapshot.current
            persist()
        }
        if (preview) tones.play(Note.all[4].frequency, settings.instrument)
    }

    fun chooseLabelStyle(value: LabelStyle) {
        val next = snapshot.withLabelStyle(value)
        if (next != snapshot) {
            snapshot = next
            settings = snapshot.current
            persist()
        }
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
        updateProgress { it.recordStars(songId, count) }
    }

    fun recordEcho(score: Int) {
        updateProgress { it.recordEcho(score) }
    }

    fun saveRecording(recording: Recording) {
        updateProgress { it.save(recording) }
    }

    fun deleteRecording(id: String) {
        updateProgress { it.delete(id) }
    }

    fun renameRecording(id: String, name: String) {
        updateProgress { it.rename(id, name) }
    }

    private fun updateProgress(transform: (ProgressSnapshot) -> ProgressSnapshot) {
        val next = snapshot.withProgress(transform(snapshot.current.progress))
        if (next == snapshot) return
        snapshot = next
        settings = snapshot.current
        persist()
    }

    private fun persist() {
        if (demo || !snapshot.loaded) return
        val toWrite = StoredState(snapshot.current)
        viewModelScope.launch {
            persistMutex.withLock { store.write(toWrite) }
        }
    }

    companion object {
        private fun initialSettings(demo: Boolean) = AppSettings(
            progress = if (demo) DemoData.progress() else ProgressSnapshot(),
        )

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
