package com.rabolista.kiddiexylophone.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabolista.kiddiexylophone.model.Instrument
import com.rabolista.kiddiexylophone.ui.theme.Accent
import com.rabolista.kiddiexylophone.ui.theme.EmojiText
import com.rabolista.kiddiexylophone.ui.theme.Ink
import com.rabolista.kiddiexylophone.ui.theme.Nunito

/**
 * The four sound choices. [selected] is the one shared instrument; each chip is keyed
 * so a filled background cannot stick to a different name.
 */
@Composable
fun InstrumentPicker(
    selected: Instrument,
    onSelect: (Instrument) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (instrument in Instrument.entries) {
            key(instrument.storageKey) {
                InstrumentChip(
                    instrument = instrument,
                    selected = instrument == selected,
                    onClick = { onSelect(instrument) },
                )
            }
        }
    }
}

@Composable
private fun InstrumentChip(
    instrument: Instrument,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Accent else Color.White)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            }
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        EmojiText(instrument.emoji, 16.sp)
        Spacer(Modifier.width(6.dp))
        Text(
            instrument.title,
            color = if (selected) Color.White else Ink,
            fontFamily = Nunito,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
        )
    }
}
