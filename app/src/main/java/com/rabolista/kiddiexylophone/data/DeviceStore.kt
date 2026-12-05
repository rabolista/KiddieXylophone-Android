package com.rabolista.kiddiexylophone.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.ProgressSnapshot
import com.rabolista.kiddiexylophone.model.RecordingsJson
import com.rabolista.kiddiexylophone.model.StarsJson
import kotlinx.coroutines.flow.first

private val Context.kiddieStore by preferencesDataStore(name = "kiddie_xylophone")

data class StoredState(
    val instrument: Instrument = Instrument.Xylophone,
    val labelStyle: LabelStyle = LabelStyle.Letters,
    val progress: ProgressSnapshot = ProgressSnapshot(),
)

/** Stars, scores, recordings and settings. On this device only. */
class DeviceStore(private val context: Context) {
    suspend fun read(): StoredState = try {
        val prefs = context.kiddieStore.data.first()
        StoredState(
            instrument = Instrument.fromKey(prefs[Keys.instrument]) ?: Instrument.Xylophone,
            labelStyle = LabelStyle.fromKey(prefs[Keys.labelStyle]) ?: LabelStyle.Letters,
            progress = ProgressSnapshot(
                stars = StarsJson.decode(prefs[Keys.stars] ?: "{}"),
                bestEcho = prefs[Keys.bestEcho] ?: 0,
                recordings = RecordingsJson.decode(prefs[Keys.recordings] ?: "[]"),
            ),
        )
    } catch (_: Exception) {
        StoredState()
    }

    suspend fun write(state: StoredState) {
        context.kiddieStore.edit { prefs ->
            prefs[Keys.instrument] = state.instrument.storageKey
            prefs[Keys.labelStyle] = state.labelStyle.storageKey
            prefs[Keys.stars] = StarsJson.encode(state.progress.stars)
            prefs[Keys.bestEcho] = state.progress.bestEcho
            prefs[Keys.recordings] = RecordingsJson.encode(state.progress.recordings)
        }
    }

    private object Keys {
        val instrument = stringPreferencesKey("instrument")
        val labelStyle = stringPreferencesKey("labelStyle")
        val stars = stringPreferencesKey("stars")
        val bestEcho = intPreferencesKey("bestEcho")
        val recordings = stringPreferencesKey("recordings")
    }
}
