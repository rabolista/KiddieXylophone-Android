package com.rabolista.kiddiexylophone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabolista.kiddiexylophone.model.AppSettings
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.Song
import com.rabolista.kiddiexylophone.ui.theme.EmojiText
import com.rabolista.kiddiexylophone.ui.theme.Ink
import com.rabolista.kiddiexylophone.ui.theme.Muted
import com.rabolista.kiddiexylophone.ui.theme.Nunito

@Composable
fun SettingsScreen(app: AppViewModel, settings: AppSettings, showBanner: Boolean) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            "Settings",
            fontFamily = Nunito,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 34.sp,
            color = Ink,
            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp),
        )
        if (showBanner) {
            FamilyBannerAd()
        }
        SectionLabel("Sound")
        Card {
            InstrumentRow(app, settings)
        }
        SectionLabel("Bar labels")
        LabelPicker(app, settings)
        SectionLabel("Progress")
        Card {
            InfoRow("Song stars", "${settings.progress.totalStars} of ${Song.all.size * 3}")
            InfoRow("Best Echo score", "${settings.progress.bestEcho}")
            InfoRow("Saved songs", "${settings.progress.recordings.size}")
        }
        SectionLabel("For grown-ups")
        Card {
            Text(
                "Songs and Settings can show a small banner ad, kept away from the xylophone bars and game controls. Ads are treated as child-directed, limited to a G rating, and not personalized. Google's ad service may receive an IP address, ad interactions, diagnostic data, and an app identifier or other device identifiers. The advertising ID is not used. Stars, scores and recordings stay on this device. There are no in-app purchases. The music features have no links out of the app, but tapping an ad may open a website or app store. Music still works without internet.",
                fontFamily = Nunito,
                color = Muted,
                fontSize = 15.sp,
                modifier = Modifier.padding(16.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp),
        fontFamily = Nunito,
        fontWeight = FontWeight.SemiBold,
        color = Muted,
        fontSize = 14.sp,
    )
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White),
    ) { content() }
}

@Composable
private fun InstrumentRow(app: AppViewModel, settings: AppSettings) {
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable { open = true }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Instrument", fontFamily = Nunito, fontWeight = FontWeight.SemiBold, color = Ink, modifier = Modifier.weight(1f))
            EmojiText(settings.instrument.emoji, 16.sp)
            Text(
                "  ${settings.instrument.title}",
                fontFamily = Nunito,
                color = Ink,
            )
            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = Muted)
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            Instrument.entries.forEach { instrument ->
                DropdownMenuItem(
                    text = {
                        Text("${instrument.emoji}  ${instrument.title}", fontFamily = Nunito)
                    },
                    onClick = {
                        app.setInstrument(instrument, preview = false)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun LabelPicker(app: AppViewModel, settings: AppSettings) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Color(0xFFE7E7EA))
            .padding(4.dp),
    ) {
        for (style in LabelStyle.entries) {
            LabelOption(
                title = style.title,
                selected = settings.labelStyle == style,
                onClick = { app.chooseLabelStyle(style) },
            )
        }
    }
}

@Composable
private fun RowScope.LabelOption(title: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .weight(1f)
            .clip(CircleShape)
            .background(if (selected) Color.White else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            title,
            fontFamily = Nunito,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = Ink,
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontFamily = Nunito, color = Ink, modifier = Modifier.weight(1f))
        Text(value, fontFamily = Nunito, fontWeight = FontWeight.SemiBold, color = Ink)
    }
}
