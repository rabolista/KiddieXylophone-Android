package com.rabolista.kiddiexylophone.ads

/**
 * Google's public sample IDs. Debug builds use only these.
 * https://developers.google.com/admob/android/test-ads
 */
object AdMobIds {
    const val GOOGLE_TEST_APP_ID = "ca-app-pub-3940256099942544~3347511713"
    const val GOOGLE_TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"

    fun isGoogleTestId(id: String): Boolean =
        id.contains("3940256099942544")

    fun isReleaseAppId(id: String): Boolean {
        val value = id.trim()
        return value.startsWith("ca-app-pub-") &&
            value.contains("~") &&
            !isGoogleTestId(value)
    }

    fun isReleaseBannerId(id: String): Boolean {
        val value = id.trim()
        return value.startsWith("ca-app-pub-") &&
            value.contains("/") &&
            !value.contains("~") &&
            !isGoogleTestId(value)
    }
}
