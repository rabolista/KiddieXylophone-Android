package com.rabolista.kiddiexylophone

import com.rabolista.kiddiexylophone.audio.addVoice
import com.rabolista.kiddiexylophone.audio.buildVoice
import com.rabolista.kiddiexylophone.audio.render
import com.rabolista.kiddiexylophone.model.DemoData
import com.rabolista.kiddiexylophone.model.EchoGame
import com.rabolista.kiddiexylophone.model.EchoLevel
import com.rabolista.kiddiexylophone.model.EchoPhase
import com.rabolista.kiddiexylophone.model.EchoState
import com.rabolista.kiddiexylophone.model.Hit
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.Note
import com.rabolista.kiddiexylophone.model.ProgressSnapshot
import com.rabolista.kiddiexylophone.model.Recording
import com.rabolista.kiddiexylophone.model.RecordingsJson
import com.rabolista.kiddiexylophone.model.Song
import com.rabolista.kiddiexylophone.model.SongPhase
import com.rabolista.kiddiexylophone.model.SongPlay
import com.rabolista.kiddiexylophone.model.SongPlayState
import com.rabolista.kiddiexylophone.model.StarScoring
import com.rabolista.kiddiexylophone.model.StarsJson
import com.rabolista.kiddiexylophone.model.defaultRecordingName
import com.rabolista.kiddiexylophone.model.normalizeHits
import com.rabolista.kiddiexylophone.model.prepareRecording
import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicLogicTest {
    @Test fun eightBarsFromLowCToHighC() {
        assertEquals(8, Note.all.size)
        assertEquals(listOf("C", "D", "E", "F", "G", "A", "B", "C"), Note.all.map { it.name })
        assertEquals(listOf("Do", "Re", "Mi", "Fa", "Sol", "La", "Ti", "Do"), Note.all.map { it.solfege })
        assertEquals(523.25, Note.all.first().frequency, 0.001)
        assertEquals(523.25 * 2, Note.all.last().frequency, 0.001)
        assertTrue(Note.all.zipWithNext().all { (a, b) -> b.frequency > a.frequency })
    }

    @Test fun labelStyles() {
        val c = Note.all.first()
        assertEquals("C", LabelStyle.Letters.label(c))
        assertEquals("Do", LabelStyle.Solfege.label(c))
        assertNull(LabelStyle.None.label(c))
        assertEquals(LabelStyle.Letters, LabelStyle.fromKey("letters"))
        assertNull(LabelStyle.fromKey("nope"))
    }

    @Test fun instrumentRecipesMatchIos() {
        assertEquals(listOf("xylophone", "marimba", "bells", "musicBox"), Instrument.entries.map { it.storageKey })
        assertEquals(3, Instrument.Xylophone.partials.size)
        assertEquals(4, Instrument.Bells.partials.size)
        assertEquals(2.0, Instrument.MusicBox.octaveShift, 0.0)
        assertEquals(1.0, Instrument.Marimba.octaveShift, 0.0)
        assertEquals(2.6, Instrument.Bells.decay, 0.0)
        assertEquals(Instrument.Marimba, Instrument.fromKey("marimba"))
    }

    @Test fun eightPublicDomainSongs() {
        assertEquals(8, Song.all.size)
        assertEquals(
            listOf("hotcross", "mary", "twinkle", "row", "london", "ode", "jingle", "scale"),
            Song.all.map { it.id },
        )
        assertEquals(listOf(2, 1, 0), Song.byId("hotcross").notes.take(3))
        assertEquals(listOf(2, 1, 0, 1), Song.byId("mary").notes.take(4))
        assertEquals(listOf(0, 0, 4, 4), Song.byId("twinkle").notes.take(4))
        assertEquals(42, Song.byId("twinkle").notes.size)
        assertEquals((0..7).toList() + (7 downTo 0).toList(), Song.byId("scale").notes)
        assertEquals(1, Song.byId("hotcross").difficulty)
        assertEquals(1, Song.byId("scale").difficulty)
        assertEquals(2, Song.byId("mary").difficulty)
        assertEquals(3, Song.byId("twinkle").difficulty)
        Song.all.forEach { song ->
            assertEquals(song.notes.size, song.beats.size)
            assertTrue(song.notes.all { it in 0..7 })
            assertTrue(song.beats.all { it > 0 })
        }
    }

    @Test fun starScoring() {
        assertEquals(3, StarScoring.forMistakes(0))
        assertEquals(2, StarScoring.forMistakes(1))
        assertEquals(2, StarScoring.forMistakes(3))
        assertEquals(1, StarScoring.forMistakes(4))
        val kept = ProgressSnapshot(stars = mapOf("twinkle" to 3)).recordStars("twinkle", 1)
        assertEquals(3, kept.stars["twinkle"])
        val raised = ProgressSnapshot().recordStars("mary", 2).recordStars("mary", 3)
        assertEquals(3, raised.stars["mary"])
        assertEquals(12, DemoData.progress().totalStars)
        assertEquals(24, Song.all.size * 3)
        assertEquals(7, DemoData.progress().bestEcho)
    }

    @Test fun echoSequenceAndScore() {
        assertEquals(listOf(0, 2, 4, 7), EchoLevel.Easy.bars)
        assertEquals((0..7).toList(), EchoLevel.Normal.bars)
        assertEquals(0.58, EchoGame.gapSeconds(1), 0.0001)
        assertEquals(0.3, EchoGame.gapSeconds(15), 0.0001)
        assertEquals(0.3, EchoGame.gapSeconds(40), 0.0001)

        var state = EchoGame.startRound(EchoState(level = EchoLevel.Easy), note = 2, reset = true)
        assertEquals(EchoPhase.Showing, state.phase)
        assertEquals(listOf(2), state.sequence)
        assertEquals(1, state.score)
        assertEquals(0, EchoGame.displayedScore(EchoState()))
        assertEquals(setOf(1, 3, 5, 6), EchoGame.dimmed(state))
        assertTrue(EchoGame.dimmed(EchoState()).isEmpty())
        assertTrue(!EchoGame.inputEnabled(state))

        state = EchoGame.shown(state)
        assertEquals(EchoPhase.YourTurn, state.phase)
        assertEquals("Your turn! (1 note)", state.message)
        assertTrue(EchoGame.inputEnabled(state))

        val ignored = EchoGame.tap(state.copy(phase = EchoPhase.Showing), 2, "Great!")
        assertTrue(ignored is EchoGame.TapResult.Ignored)

        val wrong = EchoGame.tap(state, 0, "Great!")
        assertTrue(wrong is EchoGame.TapResult.GameOver)
        wrong as EchoGame.TapResult.GameOver
        assertEquals(0, wrong.remembered)
        assertEquals("Oops! You remembered 0 notes.", wrong.state.message)
        assertEquals(0, wrong.state.score)

        state = EchoGame.shown(EchoGame.startRound(EchoState(), 4, reset = true))
        val done = EchoGame.tap(state, 4, "Super!")
        assertTrue(done is EchoGame.TapResult.RoundComplete)
        done as EchoGame.TapResult.RoundComplete
        assertEquals("Super!", done.state.message)
        assertEquals(EchoPhase.Showing, done.state.phase)

        state = EchoGame.shown(EchoGame.startRound(done.state, 7, reset = false))
        assertEquals(listOf(4, 7), state.sequence)
        assertEquals("Your turn! (2 notes)", state.message)
        val first = EchoGame.tap(state, 4, "Great!")
        assertTrue(first is EchoGame.TapResult.Continue)
        val second = EchoGame.tap((first as EchoGame.TapResult.Continue).state, 0, "Great!")
        assertTrue(second is EchoGame.TapResult.GameOver)
        second as EchoGame.TapResult.GameOver
        assertEquals(1, second.remembered)
        assertEquals("Oops! You remembered 1 note.", second.state.message)

        val progress = ProgressSnapshot(bestEcho = 1).recordEcho(second.remembered).recordEcho(0)
        assertEquals(1, progress.bestEcho)
        assertEquals(4, progress.recordEcho(4).bestEcho)

        val stopped = EchoGame.stopped(state.copy(level = EchoLevel.Normal))
        assertEquals(EchoPhase.Idle, stopped.phase)
        assertEquals(EchoLevel.Normal, stopped.level)
        assertTrue(stopped.sequence.isEmpty())
        assertEquals(EchoGame.praises.toSet(), setOf("Great!", "Awesome!", "You got it!", "Super!"))
    }

    @Test fun playAlongAdvancesAndScores() {
        val notes = listOf(0, 2, 4)
        var state = SongPlay.startPlaying(SongPlayState())
        assertEquals("Tap the glowing bar • 0/3", SongPlay.statusText(state, 3))
        assertEquals(0, SongPlay.hint(state, notes))
        assertEquals(420L, SongPlay.listenDelayMillis(1.0))
        assertEquals(840L, SongPlay.listenDelayMillis(2.0))

        val miss = SongPlay.tap(state, 1, notes)
        assertTrue(miss is SongPlay.TapResult.Miss)
        state = (miss as SongPlay.TapResult.Miss).state
        assertEquals(0, state.position)
        assertEquals(1, state.mistakes)
        assertEquals(1, state.shake)

        state = (SongPlay.tap(state, 0, notes) as SongPlay.TapResult.Advance).state
        state = (SongPlay.tap(state, 2, notes) as SongPlay.TapResult.Advance).state
        val finished = SongPlay.tap(state, 4, notes)
        assertTrue(finished is SongPlay.TapResult.Finished)
        finished as SongPlay.TapResult.Finished
        assertEquals(2, finished.stars)
        assertEquals(SongPhase.Finished, finished.state.phase)
        assertEquals(3, finished.state.position)
        assertEquals("You did it!", SongPlay.statusText(finished.state, 3))
        assertEquals("1 oops", SongPlay.mistakeMessage(1))
        assertEquals("Perfect, no mistakes!", SongPlay.mistakeMessage(0))
        assertEquals("2 oopses", SongPlay.mistakeMessage(2))
        assertNull(SongPlay.hint(finished.state, notes))
        assertTrue(SongPlay.tap(finished.state, 0, notes) is SongPlay.TapResult.Ignored)

        val perfect = playAll(Song.byId("scale"), mistakesAt = emptySet())
        assertEquals(3, perfect)
        val fourMisses = playAll(Song.byId("scale"), mistakesAt = setOf(0, 1, 2, 3))
        assertEquals(1, fourMisses)
    }

    @Test fun recordingsRoundTripAndProgress() {
        val raw = listOf(Hit(2, 1.5), Hit(0, 2.0), Hit(4, 2.25))
        assertEquals(listOf(0.0, 0.5, 0.75), normalizeHits(raw).map { it.time })
        assertNull(prepareRecording("x", emptyList(), Instrument.Bells, "id", 0L))
        val saved = prepareRecording("  ", raw, Instrument.Bells, "id-1", 99L)
        requireNotNull(saved)
        assertEquals("My song", saved.name)
        assertEquals("bells", saved.instrument)
        assertEquals(0.75, saved.duration, 0.0001)
        assertEquals(1, saved.durationSeconds)
        assertEquals("Song 3", defaultRecordingName(2))

        val named = saved.copy(name = "Rain \"song\" 🌈")
        val encoded = RecordingsJson.encode(listOf(named))
        val decoded = RecordingsJson.decode(encoded)
        assertEquals(listOf(named), decoded)
        assertEquals(emptyList<Recording>(), RecordingsJson.decode("{not json"))
        assertEquals(mapOf("mary" to 2), StarsJson.decode(StarsJson.encode(mapOf("mary" to 2))))
        assertTrue(StarsJson.decode("nope").isEmpty())

        val store = ProgressSnapshot()
            .save(named)
            .save(named.copy(id = "id-2", name = "Second"))
        assertEquals(listOf("id-2", "id-1"), store.recordings.map { it.id })
        assertEquals("Renamed", store.rename("id-2", "  Renamed ").recordings.first().name)
        assertEquals("My song", store.rename("id-2", "   ").recordings.first().name)
        assertEquals(1, store.delete("id-2").recordings.size)
        assertEquals(store, store.rename("missing", "x"))
        assertEquals(2, store.recordEcho(2).recordEcho(1).bestEcho)
    }

    @Test fun synthMatchesTheIosRecipe() {
        val voice = buildVoice(523.25, Instrument.Xylophone, 44100.0)
        assertEquals(3, voice.amps.size)
        assertEquals(1.0, voice.amps.sum(), 1e-9)
        assertEquals(132, voice.attackSamples)
        assertEquals(0.001.powWait(Instrument.Xylophone.decay), voice.decayPerSample, 1e-12)

        val box = buildVoice(440.0, Instrument.MusicBox, 44100.0)
        val plain = buildVoice(440.0, Instrument.Xylophone, 44100.0)
        assertEquals(plain.increments[0] * 2, box.increments[0], 1e-6)
        assertEquals(4, box.amps.size)

        val filtered = buildVoice(10_000.0, Instrument.Xylophone, 22_050.0)
        assertEquals(1, filtered.amps.size)

        val voices = mutableListOf(buildVoice(523.25, Instrument.Xylophone, 44100.0))
        val early = render(voices, (0.05 * 44100).toInt())
        render(voices, 44100)
        val late = render(voices, (0.05 * 44100).toInt())
        assertTrue(early.all { it.isFinite() && it in -1f..1f })
        assertTrue(rms(early) > 0.02f)
        assertTrue(rms(late) < rms(early) * 0.1f)

        val many = mutableListOf<com.rabolista.kiddiexylophone.audio.SynthVoice>()
        repeat(14) { index ->
            addVoice(many, buildVoice(440.0, Instrument.Xylophone, 44100.0, volume = index.toDouble()))
        }
        assertEquals(13, many.size)
        assertEquals(1.0, many.first().gain, 0.0)
    }

    private fun playAll(song: Song, mistakesAt: Set<Int>): Int {
        var state = SongPlay.startPlaying(SongPlayState())
        for (step in song.notes.indices) {
            if (step in mistakesAt) {
                val wrong = (song.notes[step] + 1) % 8
                state = (SongPlay.tap(state, wrong, song.notes) as SongPlay.TapResult.Miss).state
            }
            val result = SongPlay.tap(state, song.notes[step], song.notes)
            state = when (result) {
                is SongPlay.TapResult.Advance -> result.state
                is SongPlay.TapResult.Finished -> return result.stars
                else -> error("unexpected $result")
            }
        }
        error("song did not finish")
    }

    private fun rms(samples: FloatArray): Float {
        val mean = samples.sumOf { (it * it).toDouble() } / samples.size
        return sqrt(mean).toFloat()
    }

    private fun Double.powWait(decay: Double): Double =
        Math.pow(0.001, 1.0 / (decay * 44100.0))
}
