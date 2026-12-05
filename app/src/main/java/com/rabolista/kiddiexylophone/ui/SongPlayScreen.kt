package com.rabolista.kiddiexylophone.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.Note
import com.rabolista.kiddiexylophone.model.Song
import com.rabolista.kiddiexylophone.model.SongPhase
import com.rabolista.kiddiexylophone.model.SongPlay
import com.rabolista.kiddiexylophone.ui.theme.Accent
import com.rabolista.kiddiexylophone.ui.theme.BigButton
import com.rabolista.kiddiexylophone.ui.theme.EmojiText
import com.rabolista.kiddiexylophone.ui.theme.Ink
import com.rabolista.kiddiexylophone.ui.theme.Nunito
import com.rabolista.kiddiexylophone.ui.theme.StarsView
import com.rabolista.kiddiexylophone.ui.theme.asColor
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun SongPlayScreen(
    app: AppViewModel,
    settings: AppSettings,
    song: Song,
    play: SongPlayViewModel,
    onBack: () -> Unit,
) {
    LaunchedEffect(song.id) { play.open(song) }
    val state = play.state
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.shake) {
        if (state.shake == 0) return@LaunchedEffect
        shake.snapTo(0f)
        shake.animateTo(1f, tween(300, easing = LinearEasing))
    }
    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = 8.dp.toPx() * sin(shake.value * PI.toFloat() * 4f)
                }
                .padding(bottom = 8.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Accent)
                }
                Text(
                    song.title,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.width(48.dp))
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                EmojiText(song.emoji, 36.sp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        SongPlay.statusText(state, song.notes.size),
                        fontFamily = Nunito,
                        fontWeight = FontWeight.Bold,
                        color = Ink,
                    )
                    LinearProgressIndicator(
                        progress = { state.position.toFloat() / song.notes.size.coerceAtLeast(1) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .height(6.dp)
                            .clip(CircleShape),
                        color = Accent,
                        trackColor = Color.Black.copy(alpha = 0.08f),
                        drawStopIndicator = {},
                    )
                }
                Spacer(Modifier.width(8.dp))
                StarsView(settings.progress.stars[song.id] ?: 0)
            }
            NoteStrip(settings, song, state.position, Modifier.padding(top = 8.dp))
            XylophoneView(
                app = app,
                labelStyle = settings.labelStyle,
                hint = SongPlay.hint(state, song.notes),
                enabled = SongPlay.inputEnabled(state),
                onStrike = { play.tap(song, it) },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
            SongControls(state.phase, play, song)
        }
        if (state.phase == SongPhase.Finished) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Celebration(state.earned, state.mistakes, play)
            }
        }
    }
}

@Composable
private fun NoteStrip(settings: AppSettings, song: Song, position: Int, modifier: Modifier = Modifier) {
    val listState = rememberLazyListState()
    LaunchedEffect(position) {
        listState.animateScrollToItem((position - 2).coerceAtLeast(0))
    }
    LazyRow(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(song.notes) { index, noteIndex ->
            val note = Note.all[noteIndex]
            val current = index == position
            val size = if (current) 30.dp else 22.dp
            Box(
                Modifier
                    .size(size)
                    .clip(CircleShape)
                    .background(note.color.asColor().copy(alpha = if (index < position) 0.3f else 1f)),
                contentAlignment = Alignment.Center,
            ) {
                val label = settings.labelStyle.label(note)
                if (!label.isNullOrEmpty()) {
                    Text(label, color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = Nunito)
                }
            }
        }
    }
}

@Composable
private fun SongControls(phase: SongPhase, play: SongPlayViewModel, song: Song) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (phase) {
            SongPhase.Ready, SongPhase.Finished -> {
                BigButton("Listen", Icons.Rounded.Hearing, Color(0xFFFF9500)) { play.listen(song) }
                Spacer(Modifier.width(14.dp))
                BigButton("Play", Icons.Rounded.PlayArrow, Color(0xFF34C759)) { play.startPlaying() }
            }
            SongPhase.Listening -> {
                BigButton("Stop", Icons.Rounded.Stop, Color.Gray, onClick = play::stopListening)
            }
            SongPhase.Playing -> {
                BigButton("Restart", Icons.Rounded.Refresh, Color.Gray, onClick = play::startPlaying)
            }
        }
    }
}

@Composable
private fun Celebration(earned: Int, mistakes: Int, play: SongPlayViewModel) {
    Column(
        Modifier
            .padding(24.dp)
            .clip(RoundedCornerShape(30.dp))
            .background(Color.White.copy(alpha = 0.96f))
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EmojiText("🎉", 64.sp)
        Text(
            "Great playing!",
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 32.sp,
            color = Ink,
        )
        Spacer(Modifier.height(8.dp))
        StarsView(earned, 40.dp)
        Spacer(Modifier.height(8.dp))
        Text(
            SongPlay.mistakeMessage(mistakes),
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = Ink,
        )
        Spacer(Modifier.height(16.dp))
        BigButton("Play again", Icons.Rounded.PlayArrow, Color(0xFF34C759), onClick = play::startPlaying)
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.TextButton(onClick = play::closeCelebration) {
            Text("Close", fontFamily = Nunito, fontWeight = FontWeight.Bold, color = Accent)
        }
    }
}
