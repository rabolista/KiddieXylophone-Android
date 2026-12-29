package com.rabolista.kiddiexylophone.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.BoxWithConstraints
import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.Song
import com.rabolista.kiddiexylophone.ui.theme.EmojiText
import com.rabolista.kiddiexylophone.ui.theme.Ink
import com.rabolista.kiddiexylophone.ui.theme.Muted
import com.rabolista.kiddiexylophone.ui.theme.Nunito
import com.rabolista.kiddiexylophone.ui.theme.StarGold
import com.rabolista.kiddiexylophone.ui.theme.StarsView

@Composable
fun SongsScreen(settings: AppSettings, showBanner: Boolean, onOpen: (Song) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp
        Column(Modifier.fillMaxSize()) {
            Text(
                "Songs",
                modifier = Modifier.padding(start = 20.dp, top = 8.dp, end = 20.dp),
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (wide) 40.sp else 34.sp,
                color = Ink,
            )
            Row(
                Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, tint = StarGold, modifier = Modifier.height(18.dp))
                Text(
                    "  ${settings.progress.totalStars} of ${Song.all.size * 3} stars",
                    fontFamily = Nunito,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                )
            }
            if (showBanner) {
                FamilyBannerAd()
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(if (wide) 280.dp else 160.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(if (wide) 24.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                items(Song.all, key = { it.id }) { song ->
                    SongCard(
                        song = song,
                        stars = settings.progress.stars[song.id] ?: 0,
                        wide = wide,
                        onClick = { onOpen(song) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SongCard(song: Song, stars: Int, wide: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 4.dp,
    ) {
        Column(
            Modifier.padding(if (wide) 28.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            EmojiText(song.emoji, if (wide) 72.sp else 44.sp)
            Spacer(Modifier.height(if (wide) 14.dp else 8.dp))
            Text(
                song.title,
                fontFamily = Nunito,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (wide) 22.sp else 16.sp,
                textAlign = TextAlign.Center,
                color = Ink,
                minLines = 2,
                maxLines = 2,
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "●".repeat(song.difficulty) + "○".repeat(3 - song.difficulty),
                    color = Muted,
                    fontSize = 12.sp,
                )
                Spacer(Modifier.weight(1f))
                StarsView(stars, if (wide) 22.dp else 14.dp)
            }
        }
    }
}
