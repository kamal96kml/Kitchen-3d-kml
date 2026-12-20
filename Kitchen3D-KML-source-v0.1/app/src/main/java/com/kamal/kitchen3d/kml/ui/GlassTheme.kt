package com.kamal.kitchen3d.kml.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Liquid Glass tokens, translated from the specification:
 *  .glass        white gradient 0.55 -> 0.35, border white 0.65, shadow 0 8 32 rgba(0,0,0,.12)
 *  .glass-strong white gradient 0.78 -> 0.62  (panels)
 *  .glass-chip   white 0.45
 *  .glass-dark   rgba(20,20,22,0.82)
 * KNOWN LIMIT: real backdrop blur + saturation (18-24 dp) needs RenderEffect on a captured layer
 * (API 31+) and is scheduled for Phase 6; until then the glass is translucent gradient + border
 * + specular line + shadow only.
 */
object Glass {
    val Ink = Color(0xFF1C1C1E)
    val InkSoft = Color(0xFF3A3A3C)
    val Hairline = Color(0x1A000000)          // rgba(0,0,0,0.10)
    val Border = Color(0xA6FFFFFF)            // rgba(255,255,255,0.65)
    val Dark = Color(0xD1141416)              // rgba(20,20,22,0.82)
    val Purple = Color(0xFF8B5CF6)            // selection outline
    val PanelRadius: Dp = 28.dp

    val SkyTop = Color(0xFF7DB7F0)
    val SkyMid = Color(0xFFDCEBFA)
    val SkyBottom = Color(0xFFFFFFFF)
}

private fun Modifier.specular(radius: Dp): Modifier = drawBehind {
    // 1px highlight along the top edge, inset by the corner radius.
    val r = radius.toPx().coerceAtMost(size.height / 2)
    drawLine(
        color = Color(0xE6FFFFFF),
        start = Offset(r, 0.5f),
        end = Offset(size.width - r, 0.5f),
        strokeWidth = 1.5f
    )
}

fun Modifier.glass(shape: Shape = RoundedCornerShape(Glass.PanelRadius), strong: Boolean = false, radius: Dp = 28.dp): Modifier {
    val colors = if (strong) listOf(Color(0xC7FFFFFF), Color(0x9EFFFFFF))
    else listOf(Color(0x8CFFFFFF), Color(0x59FFFFFF))
    return this
        .shadow(14.dp, shape, ambientColor = Color(0x1F000000), spotColor = Color(0x1F000000))
        .clip(shape)
        .background(Brush.verticalGradient(colors))
        .border(1.dp, Glass.Border, shape)
        .specular(radius)
}

fun Modifier.glassChip(shape: Shape = CircleShape): Modifier =
    this.clip(shape).background(Color(0x73FFFFFF)).border(1.dp, Color(0x80FFFFFF), shape)

fun Modifier.glassDark(shape: Shape = CircleShape): Modifier =
    this.clip(shape).background(Glass.Dark)
