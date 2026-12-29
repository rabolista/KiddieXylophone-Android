package com.rabolista.kiddiexylophone.ui

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.rabolista.kiddiexylophone.BuildConfig
import com.rabolista.kiddiexylophone.ads.ChildDirectedAds
import com.rabolista.kiddiexylophone.ui.theme.Muted
import com.rabolista.kiddiexylophone.ui.theme.Nunito

/**
 * Small 320x50 banner in a labeled frame. Hidden until an ad actually loads,
 * and hidden again if loading fails, so a missing network never changes play.
 */
@Composable
fun FamilyBannerAd(modifier: Modifier = Modifier) {
    if (!ChildDirectedAds.ready) return
    LoadedFamilyBannerAd(modifier)
}

@Composable
private fun LoadedFamilyBannerAd(modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var loaded by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val adView = remember {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            adUnitId = BuildConfig.ADMOB_BANNER_AD_UNIT_ID
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }
    }

    DisposableEffect(adView, lifecycleOwner) {
        adView.adListener = object : AdListener() {
            override fun onAdLoaded() {
                loaded = true
                failed = false
            }

            override fun onAdFailedToLoad(error: LoadAdError) {
                loaded = false
                failed = true
            }
        }
        try {
            adView.loadAd(ChildDirectedAds.bannerRequest())
        } catch (_: Throwable) {
            failed = true
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> adView.pause()
                Lifecycle.Event.ON_RESUME -> adView.resume()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            adView.destroy()
        }
    }

    if (failed || !loaded) return

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .border(1.dp, Color(0xFFD0D0D5), RoundedCornerShape(12.dp))
            .background(Color(0xFFF4F4F6), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { contentDescription = "Advertisement" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            "Advertisement",
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = Muted,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        AndroidView(
            factory = { adView },
            modifier = Modifier.wrapContentHeight(),
        )
    }
}
