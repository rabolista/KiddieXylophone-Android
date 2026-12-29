package com.rabolista.kiddiexylophone.ads

import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AgeRestrictedTreatment
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.ads.mediation.admob.AdMobAdapter

/**
 * Child-directed AdMob setup. Request flags are applied before the SDK
 * initializes or any ad is loaded. The AdMob console can cap content at G,
 * but it has no app-level child-directed switch, so every request is tagged
 * here. Failures never escape into the music app.
 */
object ChildDirectedAds {
    var ready by mutableStateOf(false)
        private set

    fun configureAndInitialize(application: Application) {
        try {
            applyChildDirectedConfiguration()
        } catch (_: Throwable) {
            return
        }
        Thread({
            try {
                MobileAds.initialize(application) {
                    Handler(Looper.getMainLooper()).post { ready = true }
                }
            } catch (_: Throwable) {
                // Offline, missing Play services, or a bad ID: keep the app running.
            }
        }, "gma-init").start()
    }

    fun bannerRequest(): AdRequest {
        val extras = Bundle().apply {
            // Official non-personalized ads extra for the Google Mobile Ads SDK.
            putInt("npa", 1)
        }
        return AdRequest.Builder()
            .addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            .build()
    }

    @Suppress("DEPRECATION")
    private fun applyChildDirectedConfiguration() {
        val configuration = MobileAds.getRequestConfiguration()
            .toBuilder()
            // Current age-treatment API. CHILD is the replacement for TFCD true.
            .setAgeRestrictedTreatment(AgeRestrictedTreatment.CHILD)
            // Deprecated COPPA tag, still documented to disable IBA and AAID.
            .setTagForChildDirectedTreatment(
                RequestConfiguration.TAG_FOR_CHILD_DIRECTED_TREATMENT_TRUE,
            )
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            .setPublisherPrivacyPersonalizationState(
                RequestConfiguration.PublisherPrivacyPersonalizationState.DISABLED,
            )
            .build()
        MobileAds.setRequestConfiguration(configuration)
    }
}
