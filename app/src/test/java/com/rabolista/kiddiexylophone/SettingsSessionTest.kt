package com.rabolista.kiddiexylophone

import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.ProgressSnapshot
import com.rabolista.kiddiexylophone.model.SettingsSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsSessionTest {
    @Test fun freshInstallSelectsOnlyXylophone() {
        val settings = AppSettings()
        assertEquals(Instrument.Xylophone, settings.selectedInstrument())
        assertTrue(settings.isSelected(Instrument.Xylophone))
        assertFalse(settings.isSelected(Instrument.Bells))
        assertEquals(
            listOf(Instrument.Xylophone),
            Instrument.entries.filter { settings.isSelected(it) },
        )
    }

    @Test fun missingOrUnknownStoredInstrumentStaysXylophone() {
        val missing = AppSettings.fromStored(null, null, ProgressSnapshot())
        val unknown = AppSettings.fromStored("Bells", "nope", ProgressSnapshot())
        val blank = AppSettings.fromStored("  ", "", ProgressSnapshot())
        assertEquals(Instrument.Xylophone, missing.instrument)
        assertEquals(Instrument.Xylophone, unknown.instrument)
        assertEquals(Instrument.Xylophone, blank.instrument)
        assertEquals(LabelStyle.Letters, missing.labelStyle)
        assertFalse(missing.isSelected(Instrument.Bells))
    }

    @Test fun storedKeyIsTheSameInstrumentEverywhere() {
        val loaded = SettingsSnapshot().applyLoaded(
            AppSettings.fromStored("bells", "solfege", ProgressSnapshot(bestEcho = 4)),
        )
        val settings = loaded.current
        assertEquals(Instrument.Bells, settings.instrument)
        assertEquals(LabelStyle.Solfege, settings.labelStyle)
        assertEquals(4, settings.progress.bestEcho)
        assertEquals(
            listOf(Instrument.Bells),
            Instrument.entries.filter { settings.isSelected(it) },
        )
        assertTrue(loaded.loaded)
        assertFalse(loaded.dirty)
    }

    @Test fun aChoiceMadeBeforeLoadIsNotReplaced() {
        val chosen = SettingsSnapshot().withInstrument(Instrument.Marimba)
        val loaded = chosen.applyLoaded(
            AppSettings.fromStored("bells", "none", ProgressSnapshot(bestEcho = 9)),
        )
        assertEquals(Instrument.Marimba, loaded.current.instrument)
        assertEquals(LabelStyle.Letters, loaded.current.labelStyle)
        assertEquals(0, loaded.current.progress.bestEcho)
        assertTrue(loaded.dirty)
        assertTrue(loaded.loaded)
    }

    @Test fun editsKeepInstrumentLabelsAndProgressOnOneSnapshot() {
        val updated = SettingsSnapshot()
            .applyLoaded(AppSettings())
            .withInstrument(Instrument.MusicBox)
            .withLabelStyle(LabelStyle.None)
            .withProgress(ProgressSnapshot(bestEcho = 3))
        assertEquals(Instrument.MusicBox, updated.current.instrument)
        assertEquals(LabelStyle.None, updated.current.labelStyle)
        assertEquals(3, updated.current.progress.bestEcho)
        assertEquals(updated.current.instrument, updated.current.selectedInstrument())
    }
}
