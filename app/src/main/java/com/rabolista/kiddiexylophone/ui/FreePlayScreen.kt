package com.rabolista.kiddiexylophone.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.ui.theme.Accent
import com.rabolista.kiddiexylophone.ui.theme.BigButton
import com.rabolista.kiddiexylophone.ui.theme.EmojiText
import com.rabolista.kiddiexylophone.ui.theme.Ink
import com.rabolista.kiddiexylophone.ui.theme.Muted
import com.rabolista.kiddiexylophone.ui.theme.Nunito
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreePlayScreen(app: AppViewModel, play: FreePlayViewModel, settings: AppSettings) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(bottom = 8.dp),
    ) {
        PlayTitleBar(onMySongs = { play.showRecordings = true })
        InstrumentPicker(
            selected = settings.instrument,
            onSelect = { app.setInstrument(it, preview = true) },
        )
        Spacer(Modifier.height(8.dp))
        XylophoneView(
            app = app,
            labelStyle = settings.labelStyle,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            onStrike = play::onStrike,
        )
        RecorderBar(play, settings, Modifier.padding(top = 8.dp))
    }
    if (play.showRecordings) {
        ModalBottomSheet(onDismissRequest = { play.showRecordings = false }) {
            RecordingsSheet(app, play, settings)
        }
    }
    if (play.showSave) {
        NameDialog(
            title = "Name your song",
            initial = play.pendingName,
            confirm = "Save",
            dismiss = "Throw away",
            onConfirm = play::save,
            onDismiss = play::discard,
        )
    }
    play.renameTarget?.let { recording ->
        NameDialog(
            title = "Rename song",
            initial = recording.name,
            confirm = "Save",
            dismiss = "Cancel",
            onConfirm = play::confirmRename,
            onDismiss = play::cancelRename,
        )
    }
}

@Composable
private fun PlayTitleBar(onMySongs: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .padding(horizontal = 8.dp),
    ) {
        Text(
            "Play",
            modifier = Modifier.align(Alignment.Center),
            fontFamily = Nunito,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Ink,
        )
        Surface(
            onClick = onMySongs,
            modifier = Modifier.align(Alignment.CenterEnd),
            shape = RoundedCornerShape(50),
            color = Color.White,
            shadowElevation = 2.dp,
        ) {
            Icon(
                Icons.Rounded.QueueMusic,
                contentDescription = "My Songs",
                tint = Accent,
                modifier = Modifier.padding(10.dp),
            )
        }
    }
}

@Composable
private fun RecorderBar(
    play: FreePlayViewModel,
    settings: AppSettings,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (play.isRecording) {
            var now by remember { mutableLongStateOf(System.nanoTime()) }
            LaunchedEffect(play.recordStartNs) {
                while (true) {
                    now = System.nanoTime()
                    delay(500)
                }
            }
            val seconds = ((now - play.recordStartNs) / 1_000_000_000L).toInt().coerceAtLeast(0)
            Text(
                "${seconds}s  •  ${play.hits.size} notes",
                color = Color(0xFFE53935),
                fontFamily = Nunito,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
            Spacer(Modifier.width(16.dp))
            BigButton("Stop", Icons.Rounded.Stop, Color.Gray, onClick = play::stopRecording)
        } else {
            BigButton(
                "Record",
                Icons.Rounded.FiberManualRecord,
                Color(0xFFE53935),
                onClick = play::startRecording,
            )
            val latest = settings.progress.recordings.firstOrNull()
            if (latest != null) {
                Spacer(Modifier.width(12.dp))
                val playing = play.playingId == latest.id
                BigButton(
                    text = if (playing) "Stop" else "Play last",
                    icon = if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                    color = Color(0xFF34C759),
                    onClick = { play.play(latest) },
                )
            }
        }
    }
}

@Composable
private fun RecordingsSheet(app: AppViewModel, play: FreePlayViewModel, settings: AppSettings) {
    Column(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Text(
            "My Songs",
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = Ink,
        )
        Spacer(Modifier.height(12.dp))
        if (settings.progress.recordings.isEmpty()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                EmojiText("🎵", 48.sp)
                Spacer(Modifier.height(8.dp))
                Text("No songs yet", fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Text(
                    "Tap Record, play some bars, then tap Stop.",
                    fontFamily = Nunito,
                    color = Muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        settings.progress.recordings.forEach { recording ->
            val instrument = Instrument.fromKey(recording.instrument)?.title.orEmpty()
            val playing = play.playingId == recording.id
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(recording.name, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "${recording.hits.size} notes • ${recording.durationSeconds}s • $instrument",
                        fontFamily = Nunito,
                        color = Muted,
                        fontSize = 13.sp,
                    )
                }
                IconButton(onClick = { play.beginRename(recording) }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Rename")
                }
                IconButton(onClick = { play.play(recording) }) {
                    Icon(
                        if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Stop" else "Play",
                        tint = Accent,
                        modifier = Modifier.size(32.dp),
                    )
                }
                IconButton(onClick = {
                    if (playing) play.stopPlayback()
                    app.deleteRecording(recording.id)
                }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = Color(0xFFE53935))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun NameDialog(
    title: String,
    initial: String,
    confirm: String,
    dismiss: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(initial) { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontFamily = Nunito, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                placeholder = { Text("My song") },
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(name) }) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismiss) } },
    )
}
