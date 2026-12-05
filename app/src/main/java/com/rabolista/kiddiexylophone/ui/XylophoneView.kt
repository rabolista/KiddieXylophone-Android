package com.rabolista.kiddiexylophone.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Text
import com.rabolista.kiddiexylophone.model.LabelStyle
import com.rabolista.kiddiexylophone.model.Note
import com.rabolista.kiddiexylophone.ui.theme.Nunito
import com.rabolista.kiddiexylophone.ui.theme.RailBrown
import com.rabolista.kiddiexylophone.ui.theme.asColor
import kotlin.math.max

/**
 * Eight rainbow bars. Tap one, or slide a finger across them for a glissando.
 * Each finger is tracked on its own so two hands can play together.
 */
@Composable
fun XylophoneView(
    app: AppViewModel,
    labelStyle: LabelStyle,
    modifier: Modifier = Modifier,
    hint: Int? = null,
    enabled: Boolean = true,
    dimmed: Set<Int> = emptySet(),
    onStrike: (Int) -> Unit = {},
) {
    val enabledState = rememberUpdatedState(enabled)
    val dimmedState = rememberUpdatedState(dimmed)
    val onStrikeState = rememberUpdatedState(onStrike)
    val pulse by rememberInfiniteTransition(label = "hint").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(600, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )

    BoxWithConstraints(modifier) {
        val spacing = maxOf(6.dp, maxWidth * 0.015f)
        val barWidth = (maxWidth - spacing * (Note.all.size - 1)) / Note.all.size
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    val spacingPx = max(6f, size.width * 0.015f)
                    val barWidthPx = (size.width - spacingPx * (Note.all.size - 1)) / Note.all.size
                    val slot = barWidthPx + spacingPx
                    val active = mutableMapOf<PointerId, Int>()
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            event.changes.forEach { change ->
                                if (!change.pressed) {
                                    active.remove(change.id)
                                    return@forEach
                                }
                                if (!enabledState.value) return@forEach
                                if (change.changedToDown()) active.remove(change.id)
                                val index = (change.position.x / slot).toInt()
                                val previous = active[change.id]
                                val blocked = index in dimmedState.value
                                if (index in Note.all.indices && !blocked && index != previous) {
                                    active[change.id] = index
                                    app.strike(index)
                                    onStrikeState.value(index)
                                }
                                change.consume()
                            }
                        }
                    }
                },
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .rotate(2.5f)
                        .clip(CircleShape)
                        .background(RailBrown),
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .rotate(-2.5f)
                        .clip(CircleShape)
                        .background(RailBrown),
                )
            }
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Note.all.forEach { note ->
                    val fraction = 1f - note.id * 0.065f
                    Bar(
                        app = app,
                        labelStyle = labelStyle,
                        note = note,
                        hint = hint == note.id,
                        pulse = pulse,
                        dimmed = note.id in dimmed,
                        enabled = enabled,
                        modifier = Modifier
                            .width(barWidth)
                            .fillMaxHeight(fraction),
                        onStrike = onStrike,
                    )
                }
            }
        }
    }
}

@Composable
private fun Bar(
    app: AppViewModel,
    labelStyle: LabelStyle,
    note: Note,
    hint: Boolean,
    pulse: Float,
    dimmed: Boolean,
    enabled: Boolean,
    modifier: Modifier,
    onStrike: (Int) -> Unit,
) {
    val isLit = note.id in app.lit
    val scale by animateFloatAsState(
        targetValue = if (isLit) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMedium),
        label = "lit",
    )
    val color = note.color.asColor()
    val alpha = when {
        dimmed -> 0.25f
        !enabled -> 0.7f
        else -> 1f
    }
    val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(
        modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.alpha = alpha
            }
            .shadow(
                elevation = if (isLit) 16.dp else 5.dp,
                shape = shape,
                ambientColor = color.copy(alpha = if (isLit) 0.85f else 0.35f),
                spotColor = color.copy(alpha = if (isLit) 0.9f else 0.4f),
            )
            .clip(shape)
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.85f), color, color.copy(alpha = 0.75f))))
            .semantics {
                role = Role.Button
                contentDescription = "${note.name} bar"
                onClick {
                    if (enabled && !dimmed) {
                        app.strike(note.id)
                        onStrike(note.id)
                    }
                    true
                }
            },
    ) {
        val peg = (maxWidth * 0.18f).coerceIn(6.dp, 12.dp)
        val labelSp = (maxWidth.value * 0.55f).coerceIn(12f, 44f).sp
        Canvas(Modifier.fillMaxSize()) {
            if (isLit) drawRect(Color.White.copy(alpha = 0.22f))
            if (hint) {
                val stroke = androidx.compose.ui.unit.lerp(2.dp, 6.dp, pulse).toPx()
                drawRoundRect(
                    color = Color.White,
                    style = Stroke(width = stroke),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                )
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(vertical = 12.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Peg(peg)
            Spacer(Modifier.weight(1f))
            val label = labelStyle.label(note)
            if (label != null) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = Nunito,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = labelSp,
                        color = Color.White,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.25f),
                            offset = Offset(0f, 1f),
                            blurRadius = 1f,
                        ),
                        textAlign = TextAlign.Center,
                    ),
                    maxLines = 1,
                )
            }
            Spacer(Modifier.weight(1f))
            Peg(peg)
        }
    }
}

@Composable
private fun Peg(size: androidx.compose.ui.unit.Dp) {
    Box(
        Modifier
            .size(size)
            .shadow(1.dp, CircleShape)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.85f)),
    )
}
