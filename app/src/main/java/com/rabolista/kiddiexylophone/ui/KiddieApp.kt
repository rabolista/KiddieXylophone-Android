package com.rabolista.kiddiexylophone.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rabolista.kiddiexylophone.ads.AdPlacement
import com.rabolista.kiddiexylophone.ads.AdScreen
import com.rabolista.kiddiexylophone.model.EchoPhase
import com.rabolista.kiddiexylophone.model.Song
import com.rabolista.kiddiexylophone.ui.theme.AppTab
import com.rabolista.kiddiexylophone.ui.theme.KidTabBar
import com.rabolista.kiddiexylophone.ui.theme.PlayfulBackground

data class LaunchConfig(
    val tab: AppTab = AppTab.Play,
    val songId: String? = null,
    val demo: Boolean = false,
    val songPreview: Boolean = false,
    val echoPreview: Boolean = false,
)

@Composable
fun KiddieApp(launch: LaunchConfig) {
    val app = viewModel<AppViewModel>(factory = AppViewModel.factory(launch.demo))
    val play = viewModel<FreePlayViewModel>(factory = FreePlayViewModel.factory(app))
    val songs = viewModel<SongPlayViewModel>(factory = SongPlayViewModel.factory(app))
    val echo = viewModel<EchoViewModel>(factory = EchoViewModel.factory(app))

    // Read the shared snapshot here so whichever tab is on screen recomposes when the
    // instrument, labels, or scores change. The chips and Settings cannot drift apart.
    val settings = app.settings

    var tabName by rememberSaveable { mutableStateOf(launch.tab.name) }
    var songId by rememberSaveable { mutableStateOf(launch.songId) }
    val tab = AppTab.valueOf(tabName)

    LaunchedEffect(launch.songPreview, launch.echoPreview) {
        if (launch.songPreview) songs.previewPlaying(Song.byId("twinkle"), position = 2)
        if (launch.echoPreview) echo.previewYourTurn()
    }

    BackHandler(enabled = tab == AppTab.Songs && songId != null) {
        songs.abandon()
        songId = null
    }

    val adScreen = when (tab) {
        AppTab.Play -> AdScreen.Play
        AppTab.Songs -> if (songId == null) AdScreen.Songs else AdScreen.SongPlay
        AppTab.Echo -> AdScreen.Echo
        AppTab.Settings -> AdScreen.Settings
    }
    val echoInProgress = echo.state.phase == EchoPhase.Showing || echo.state.phase == EchoPhase.YourTurn
    val showBanner = AdPlacement.showBanner(
        screen = adScreen,
        recording = play.isRecording,
        echoInProgress = echoInProgress,
    )

    Box(Modifier.fillMaxSize()) {
        PlayfulBackground(Modifier.fillMaxSize())
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                KidTabBar(selected = tab) { chosen ->
                    tabName = chosen.name
                }
            },
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(bottom = 12.dp),
            ) {
                when (tab) {
                    AppTab.Play -> FreePlayScreen(app, play, settings)
                    AppTab.Songs -> {
                        val open = songId
                        if (open == null) {
                            SongsScreen(settings, showBanner = showBanner) { songId = it.id }
                        } else {
                            SongPlayScreen(
                                app,
                                settings,
                                Song.byId(open),
                                songs,
                                onBack = {
                                    songs.abandon()
                                    songId = null
                                },
                            )
                        }
                    }
                    AppTab.Echo -> EchoScreen(app, echo, settings)
                    AppTab.Settings -> SettingsScreen(app, settings, showBanner = showBanner)
                }
            }
        }
    }
}
