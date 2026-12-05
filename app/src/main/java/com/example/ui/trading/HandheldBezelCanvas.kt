package com.example.ui.trading

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroBezelInner
import com.example.ui.theme.RetroBezelOuter
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroLcdScreenBg
import com.example.ui.theme.RetroShellDeepShadow
import com.example.ui.theme.RetroShellYellow
import com.example.ui.theme.RetroShellYellowHighlight
import com.example.ui.theme.RetroShellYellowMid
import com.example.ui.theme.RetroShellYellowShadow
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.WarningAmber

/**
 * Full-bleed retro handheld casing canvas:
 * - Edge-to-edge yellow shell with molded 3D highlights & beveled seams
 * - Simulated corner hardware rivets
 * - Top-right pulsing live status LED
 * - High-contrast dark LCD screen housing matching the blue-pen sketch
 */
@Composable
fun HandheldBezelCanvas(
    isWalletConnected: Boolean,
    isLiveFeed: Boolean,
    screenWeightFraction: Float = 0.62f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val pulseTransition = rememberInfiniteTransition(label = "led_pulse")
    val ledAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 950),
            repeatMode = RepeatMode.Reverse
        ),
        label = "led_alpha"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val splitY = h * screenWeightFraction

            // 1. Full-bleed molded yellow handheld chassis
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        RetroShellYellowHighlight,
                        RetroShellYellow,
                        RetroShellYellowMid,
                        RetroShellYellowShadow
                    )
                ),
                size = size
            )

            // Outer console edge bevel & dark ink trim
            val rimInset = 4f
            drawRoundRect(
                color = RetroConsoleInk,
                topLeft = Offset(rimInset, rimInset),
                size = Size(w - rimInset * 2f, h - rimInset * 2f),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 6f)
            )

            // Upper LCD bezel housing (recessed high-contrast frame)
            val bezelMarginX = w * 0.025f
            val bezelTop = h * 0.012f
            val bezelHeight = splitY - bezelTop - 8f
            val bezelWidth = w - bezelMarginX * 2f

            // Bezel drop shadow
            drawRoundRect(
                color = RetroShellDeepShadow.copy(alpha = 0.45f),
                topLeft = Offset(bezelMarginX + 3f, bezelTop + 5f),
                size = Size(bezelWidth, bezelHeight),
                cornerRadius = CornerRadius(26f, 26f)
            )
            // Outer bezel
            drawRoundRect(
                color = RetroBezelOuter,
                topLeft = Offset(bezelMarginX, bezelTop),
                size = Size(bezelWidth, bezelHeight),
                cornerRadius = CornerRadius(24f, 24f)
            )
            // High-contrast bezel rim
            drawRoundRect(
                color = RetroConsoleInk,
                topLeft = Offset(bezelMarginX, bezelTop),
                size = Size(bezelWidth, bezelHeight),
                cornerRadius = CornerRadius(24f, 24f),
                style = Stroke(width = 5f)
            )
            // Inner OLED/LCD display surface
            val screenInset = 12f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(RetroBezelInner, RetroLcdScreenBg)
                ),
                topLeft = Offset(bezelMarginX + screenInset, bezelTop + screenInset),
                size = Size(bezelWidth - screenInset * 2f, bezelHeight - screenInset * 2f),
                cornerRadius = CornerRadius(18f, 18f)
            )

            // Blue-pen sketch corner details: top-left '<:' glyph & top-right curved corner accent
            val glyphX = bezelMarginX + screenInset + 18f
            val glyphY = bezelTop + screenInset + 22f
            val cornerGlyph = Path().apply {
                moveTo(glyphX + 12f, glyphY - 7f)
                lineTo(glyphX, glyphY)
                lineTo(glyphX + 12f, glyphY + 7f)
            }
            drawPath(
                path = cornerGlyph,
                color = SolanaCyan.copy(alpha = 0.65f),
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )
            drawCircle(
                color = SolanaCyan.copy(alpha = 0.65f),
                radius = 2.5f,
                center = Offset(glyphX + 20f, glyphY - 4f)
            )
            drawCircle(
                color = SolanaCyan.copy(alpha = 0.65f),
                radius = 2.5f,
                center = Offset(glyphX + 20f, glyphY + 4f)
            )

            // Top-right corner curved accent + pulsing status LED
            val ledCenter = Offset(w - bezelMarginX - screenInset - 26f, bezelTop + screenInset + 22f)
            val ledColor = when {
                isWalletConnected -> PositiveGreen
                isLiveFeed -> SolanaCyan
                else -> WarningAmber
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ledColor.copy(alpha = ledAlpha * 0.65f), Color.Transparent),
                    center = ledCenter,
                    radius = 22f
                ),
                radius = 22f,
                center = ledCenter
            )
            drawCircle(
                color = RetroConsoleInk,
                radius = 8.5f,
                center = ledCenter
            )
            drawCircle(
                color = ledColor.copy(alpha = ledAlpha),
                radius = 6f,
                center = ledCenter
            )

            // Horizontal molded deck seam separating upper screen & lower hardware deck
            drawLine(
                color = RetroShellDeepShadow.copy(alpha = 0.65f),
                start = Offset(bezelMarginX, splitY),
                end = Offset(w - bezelMarginX, splitY),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = RetroShellYellowHighlight.copy(alpha = 0.7f),
                start = Offset(bezelMarginX, splitY + 3f),
                end = Offset(w - bezelMarginX, splitY + 3f),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )

            // Speaker grill slots at bottom-right edge (classic handheld hardware touch)
            val slotStartX = w * 0.84f
            val slotStartY = h * 0.90f
            for (i in 0..3) {
                val yOff = i * 11f
                drawLine(
                    color = RetroShellDeepShadow.copy(alpha = 0.55f),
                    start = Offset(slotStartX + i * 3f, slotStartY + yOff),
                    end = Offset(slotStartX + 28f + i * 3f, slotStartY + yOff - 8f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }

            // 4 Simulated Corner Hardware Rivets (metallic slotted screws)
            val rivetPositions = listOf(
                Offset(w * 0.032f, h * 0.022f),
                Offset(w * 0.968f, h * 0.022f),
                Offset(w * 0.042f, h * 0.972f),
                Offset(w * 0.958f, h * 0.972f)
            )
            for (pos in rivetPositions) {
                drawCircle(
                    color = RetroShellDeepShadow,
                    radius = 9f,
                    center = Offset(pos.x + 1f, pos.y + 1.5f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B)),
                        center = Offset(pos.x - 2f, pos.y - 2f),
                        radius = 11f
                    ),
                    radius = 8f,
                    center = pos
                )
                drawLine(
                    color = RetroConsoleInk,
                    start = Offset(pos.x - 4.5f, pos.y - 2.5f),
                    end = Offset(pos.x + 4.5f, pos.y + 2.5f),
                    strokeWidth = 2f,
                    cap = StrokeCap.Round
                )
            }
        }

        content()
    }
}
