package com.rabolista.kiddiexylophone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.EchoGame
import com.rabolista.kiddiexylophone.model.EchoLevel
import com.rabolista.kiddiexylophone.model.EchoPhase
import com.rabolista.kiddiexylophone.ui.theme.BigButton
import com.rabolista.kiddiexylophone.ui.theme.Ink
import com.rabolista.kiddiexylophone.ui.theme.Muted
import com.rabolista.kiddiexylophone.ui.theme.Nunito

@Composable
fun EchoScreen(app: AppViewModel, echo: EchoViewModel, settings: AppSettings) {
    val state = echo.state
    Column(
        Modifier
            .fillMaxSize()
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(52.dp), contentAlignment = Alignment.Center) {
            Text("Echo Game", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink)
        }
        Scoreboard(EchoGame.displayedScore(state), settings.progress.bestEcho)
        Text(
            state.message,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            color = Ink,
            textAlign = TextAlign.Center,
        )
        XylophoneView(
            app = app,
            labelStyle = settings.labelStyle,
            enabled = EchoGame.inputEnabled(state),
            dimmed = EchoGame.dimmed(state),
            onStrike = echo::tap,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
        )
        EchoControls(echo, Modifier.height(64.dp))
    }
}

@Composable
private fun Scoreboard(score: Int, best: Int) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Color.White)
            .padding(horizontal = 28.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        ScoreColumn(score, "Score")
        ScoreColumn(best, "Best")
    }
}

@Composable
private fun ScoreColumn(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", fontFamily = Nunito, fontWeight = FontWeight.ExtraBold, fontSize = 34.sp, color = Ink)
        Text(label, fontFamily = Nunito, fontSize = 12.sp, color = Muted)
    }
}

@Composable
private fun EchoControls(echo: EchoViewModel, modifier: Modifier = Modifier) {
    val state = echo.state
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (state.phase) {
            EchoPhase.Idle, EchoPhase.GameOver -> {
                LevelMenu(state.level, echo::setLevel)
                androidx.compose.foundation.layout.Spacer(Modifier.padding(6.dp))
                BigButton(
                    text = if (state.phase == EchoPhase.Idle) "Start" else "Try again",
                    icon = Icons.Rounded.PlayArrow,
                    color = Color(0xFF34C759),
                    onClick = echo::start,
                )
            }
            EchoPhase.Showing, EchoPhase.YourTurn -> {
                BigButton("Stop", Icons.Rounded.Stop, Color.Gray, onClick = echo::stop)
            }
        }
    }
}

@Composable
private fun LevelMenu(level: EchoLevel, onSelect: (EchoLevel) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        androidx.compose.material3.Surface(
            onClick = { open = true },
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 2.dp,
        ) {
            Text(
                level.title,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                color = Ink,
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            EchoLevel.entries.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(choice.title, fontFamily = Nunito) },
                    onClick = {
                        onSelect(choice)
                        open = false
                    },
                )
            }
        }
    }
}
