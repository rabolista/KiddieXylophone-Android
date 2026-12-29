package com.rabolista.kiddiexylophone

import com.rabolista.kiddiexylophone.ads.AdMobIds
import com.rabolista.kiddiexylophone.ads.AdPlacement
import com.rabolista.kiddiexylophone.ads.AdScreen
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdPlacementTest {
    @Test fun bannersStayOnCalmScreens() {
        assertTrue(AdPlacement.showBanner(AdScreen.Songs, recording = false, echoInProgress = false))
        assertTrue(AdPlacement.showBanner(AdScreen.Settings, recording = false, echoInProgress = false))
        assertFalse(AdPlacement.showBanner(AdScreen.Play, recording = false, echoInProgress = false))
        assertFalse(AdPlacement.showBanner(AdScreen.SongPlay, recording = false, echoInProgress = false))
        assertFalse(AdPlacement.showBanner(AdScreen.Echo, recording = false, echoInProgress = false))
    }

    @Test fun bannersHideWhileRecordingOrEchoIsActive() {
        assertFalse(AdPlacement.showBanner(AdScreen.Songs, recording = true, echoInProgress = false))
        assertFalse(AdPlacement.showBanner(AdScreen.Settings, recording = true, echoInProgress = false))
        assertFalse(AdPlacement.showBanner(AdScreen.Songs, recording = false, echoInProgress = true))
        assertFalse(AdPlacement.showBanner(AdScreen.Settings, recording = false, echoInProgress = true))
    }

    @Test fun googleTestIdsAreRejectedForRelease() {
        assertTrue(AdMobIds.isGoogleTestId(AdMobIds.GOOGLE_TEST_APP_ID))
        assertTrue(AdMobIds.isGoogleTestId(AdMobIds.GOOGLE_TEST_BANNER_ID))
        assertFalse(AdMobIds.isReleaseAppId(""))
        assertFalse(AdMobIds.isReleaseBannerId(""))
        assertFalse(AdMobIds.isReleaseAppId(AdMobIds.GOOGLE_TEST_APP_ID))
        assertFalse(AdMobIds.isReleaseBannerId(AdMobIds.GOOGLE_TEST_BANNER_ID))
        assertTrue(AdMobIds.isReleaseAppId("ca-app-pub-9241118886665900~8919527643"))
        assertTrue(AdMobIds.isReleaseBannerId("ca-app-pub-9241118886665900/6293364302"))
    }
}
