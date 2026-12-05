package com.rabolista.kiddiexylophone.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Piano
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rabolista.kiddiexylophone.R
import com.rabolista.kiddiexylophone.model.Rgb

val Cream = Color(1f, 0.97f, 0.88f)
val Sky = Color(0.88f, 0.94f, 1f)
val Accent = Color(0xFF007AFF)
val Ink = Color(0xFF1C1C1E)
val Muted = Color(0xFF8E8E93)
val StarGold = Color(0xFFFFCC00)
val RailBrown = Color(0.55f, 0.34f, 0.18f, 0.55f)

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

fun Rgb.asColor(): Color = Color(r, g, b)

private fun Typography.nunito(): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = Nunito),
    displayMedium = displayMedium.copy(fontFamily = Nunito),
    displaySmall = displaySmall.copy(fontFamily = Nunito),
    headlineLarge = headlineLarge.copy(fontFamily = Nunito),
    headlineMedium = headlineMedium.copy(fontFamily = Nunito),
    headlineSmall = headlineSmall.copy(fontFamily = Nunito),
    titleLarge = titleLarge.copy(fontFamily = Nunito),
    titleMedium = titleMedium.copy(fontFamily = Nunito),
    titleSmall = titleSmall.copy(fontFamily = Nunito),
    bodyLarge = bodyLarge.copy(fontFamily = Nunito),
    bodyMedium = bodyMedium.copy(fontFamily = Nunito),
    bodySmall = bodySmall.copy(fontFamily = Nunito),
    labelLarge = labelLarge.copy(fontFamily = Nunito),
    labelMedium = labelMedium.copy(fontFamily = Nunito),
    labelSmall = labelSmall.copy(fontFamily = Nunito),
)

@Composable
fun KiddieTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Accent,
            onPrimary = Color.White,
            background = Cream,
            surface = Color.White,
        ),
        typography = Typography().nunito(),
        content = content,
    )
}

@Composable
fun PlayfulBackground(modifier: Modifier = Modifier) {
    Box(
        modifier.background(Brush.verticalGradient(listOf(Cream, Sky))),
    )
}

/** Emoji stay on the system font so color emoji are not dropped by Nunito. */
@Composable
fun EmojiText(emoji: String, size: TextUnit, modifier: Modifier = Modifier) {
    Text(
        text = emoji,
        modifier = modifier,
        fontSize = size,
        fontFamily = FontFamily.Default,
        textAlign = TextAlign.Center,
    )
}

@Composable
fun BigButton(
    text: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "press",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        },
        shape = CircleShape,
        color = color,
        contentColor = Color.White,
        shadowElevation = 6.dp,
        interactionSource = interaction,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(8.dp))
            Text(text, fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
fun StarsView(count: Int, size: androidx.compose.ui.unit.Dp = 16.dp) {
    Row(
        modifier = Modifier.semantics { contentDescription = "$count of 3 stars" },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        repeat(3) { index ->
            Icon(
                imageVector = if (index < count) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = null,
                tint = if (index < count) StarGold else Muted.copy(alpha = 0.45f),
                modifier = Modifier.size(size),
            )
        }
    }
}

enum class AppTab(val title: String, val icon: ImageVector) {
    Play("Play", Icons.Rounded.Piano),
    Songs("Songs", Icons.Rounded.MusicNote),
    Echo("Echo", Icons.Rounded.Psychology),
    Settings("Settings", Icons.Rounded.Settings),
}

@Composable
fun KidTabBar(selected: AppTab, onSelect: (AppTab) -> Unit) {
    Row(
        modifier = Modifier
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Color.White)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppTab.entries.forEach { tab ->
            val on = tab == selected
            Column(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (on) Accent.copy(alpha = 0.12f) else Color.Transparent)
                    .clickable(role = Role.Tab) { onSelect(tab) }
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    tab.icon,
                    contentDescription = tab.title,
                    tint = if (on) Accent else Muted,
                    modifier = Modifier.size(24.dp),
                )
                Text(
                    tab.title,
                    color = if (on) Accent else Muted,
                    fontFamily = Nunito,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
fun ScreenScaffold(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        PlayfulBackground(Modifier.fillMaxSize())
        content()
    }
}

fun TextStyle.kid(): TextStyle = copy(fontFamily = Nunito, color = Ink)
