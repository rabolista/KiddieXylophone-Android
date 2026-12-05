package com.rabolista.kiddiexylophone.model

import kotlin.math.roundToInt
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class Hit(
    val note: Int,
    val time: Double,
)

@Serializable
data class Recording(
    val id: String,
    val name: String,
    val dateEpochMs: Long,
    val instrument: String,
    val hits: List<Hit>,
) {
    /** Seconds from the first stored hit to the last. Leading silence is removed on save. */
    val duration: Double get() = hits.lastOrNull()?.time ?: 0.0

    val durationSeconds: Int get() = duration.roundToInt()
}

/** Shift hit times so the first note is at 0, keeping the gaps. */
fun normalizeHits(hits: List<Hit>): List<Hit> {
    val start = hits.firstOrNull()?.time ?: 0.0
    return hits.map { it.copy(time = it.time - start) }
}

fun defaultRecordingName(existingCount: Int): String = "Song ${existingCount + 1}"

/**
 * Build a recording the way the iOS app does when the child taps Save:
 * drop an empty take, trim the name, and start the timeline at the first hit.
 */
fun prepareRecording(
    name: String,
    hits: List<Hit>,
    instrument: Instrument,
    id: String,
    nowEpochMs: Long,
): Recording? {
    if (hits.isEmpty()) return null
    val trimmed = name.trim()
    return Recording(
        id = id,
        name = trimmed.ifEmpty { "My song" },
        dateEpochMs = nowEpochMs,
        instrument = instrument.storageKey,
        hits = normalizeHits(hits),
    )
}

private val recordingJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

object RecordingsJson {
    fun encode(items: List<Recording>): String = recordingJson.encodeToString(items)

    fun decode(text: String): List<Recording> = try {
        recordingJson.decodeFromString(text)
    } catch (_: Exception) {
        emptyList()
    }
}

object StarsJson {
    fun encode(stars: Map<String, Int>): String = recordingJson.encodeToString(stars)

    fun decode(text: String): Map<String, Int> = try {
        recordingJson.decodeFromString(text)
    } catch (_: Exception) {
        emptyMap()
    }
}
