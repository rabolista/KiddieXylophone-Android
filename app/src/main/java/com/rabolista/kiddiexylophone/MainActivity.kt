package com.rabolista.kiddiexylophone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.rabolista.kiddiexylophone.ui.LaunchConfig
import com.rabolista.kiddiexylophone.ui.KiddieApp
import com.rabolista.kiddiexylophone.ui.theme.AppTab
import com.rabolista.kiddiexylophone.ui.theme.KiddieTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
        )
        val tones = (application as KiddieXylophoneApp).tones
        tones.start()
        val launch = readLaunch()
        setContent {
            KiddieTheme {
                KiddieApp(launch)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (application as KiddieXylophoneApp).tones.start()
    }

    override fun onStop() {
        (application as KiddieXylophoneApp).tones.stop()
        super.onStop()
    }

    /**
     * Debug-only screenshot hook, the same idea as the iOS `-demoData` launch argument.
     * Release builds ignore it. Example:
     * adb shell am start -n com.rabolista.kiddiexylophone/.MainActivity --es screen playalong --ez demo true
     */
    private fun readLaunch(): LaunchConfig {
        if (!BuildConfig.DEBUG) return LaunchConfig()
        val screen = intent?.getStringExtra("screen")
        val demo = intent?.getBooleanExtra("demo", false) == true
        if (screen == null && !demo) return LaunchConfig()
        return LaunchConfig(
            demo = demo,
            tab = when (screen) {
                "songs", "playalong" -> AppTab.Songs
                "echo" -> AppTab.Echo
                "settings" -> AppTab.Settings
                else -> AppTab.Play
            },
            songId = if (screen == "playalong") "twinkle" else null,
            songPreview = screen == "playalong",
            echoPreview = screen == "echo",
        )
    }
}
