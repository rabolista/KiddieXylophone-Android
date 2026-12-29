package com.rabolista.kiddiexylophone.ads

/**
 * Banner placement rules for a child-directed app.
 *
 * Families policy forbids ads that interfere with play or sit where a child
 * usually taps. Ads stay on the calmer screens, one banner per page, and hide
 * while a tune is recording or Echo is in a round.
 */
enum class AdScreen {
    Play,
    Songs,
    SongPlay,
    Echo,
    Settings,
}

object AdPlacement {
    fun showBanner(
        screen: AdScreen,
        recording: Boolean,
        echoInProgress: Boolean,
    ): Boolean {
        if (recording || echoInProgress) return false
        return screen == AdScreen.Songs || screen == AdScreen.Settings
    }
}
