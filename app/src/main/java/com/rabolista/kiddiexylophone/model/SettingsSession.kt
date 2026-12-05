package com.rabolista.kiddiexylophone.model

/**
 * One snapshot of everything the screens share: instrument, bar labels, and progress.
 * Play, Settings, Songs, and the note that is actually heard all read this object,
 * so they cannot show two different instruments at once.
 */
data class AppSettings(
    val instrument: Instrument = Instrument.Xylophone,
    val labelStyle: LabelStyle = LabelStyle.Letters,
    val progress: ProgressSnapshot = ProgressSnapshot(),
) {
    /** The chip that should be filled. Exactly one instrument matches. */
    fun selectedInstrument(): Instrument = instrument

    fun isSelected(chip: Instrument): Boolean = chip == instrument

    companion object {
        fun fromStored(
            instrumentKey: String?,
            labelKey: String?,
            progress: ProgressSnapshot,
        ): AppSettings = AppSettings(
            instrument = Instrument.fromKey(instrumentKey) ?: Instrument.Xylophone,
            labelStyle = LabelStyle.fromKey(labelKey) ?: LabelStyle.Letters,
            progress = progress,
        )
    }
}

/**
 * Applies disk loads and user edits onto [AppSettings].
 * A late load must not clobber a choice the child already made, and a load of a
 * missing or unknown key stays on Xylophone (the iOS default), never another instrument.
 */
data class SettingsSnapshot(
    val current: AppSettings = AppSettings(),
    val dirty: Boolean = false,
    val loaded: Boolean = false,
) {
    fun applyLoaded(stored: AppSettings): SettingsSnapshot =
        if (dirty) copy(loaded = true) else copy(current = stored, loaded = true)

    fun withInstrument(instrument: Instrument): SettingsSnapshot =
        if (current.instrument == instrument) this
        else copy(current = current.copy(instrument = instrument), dirty = true)

    fun withLabelStyle(labelStyle: LabelStyle): SettingsSnapshot =
        if (current.labelStyle == labelStyle) this
        else copy(current = current.copy(labelStyle = labelStyle), dirty = true)

    fun withProgress(progress: ProgressSnapshot): SettingsSnapshot =
        if (current.progress == progress) this
        else copy(current = current.copy(progress = progress), dirty = true)
}
