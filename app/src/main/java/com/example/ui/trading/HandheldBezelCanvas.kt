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
    screenWeightFraction: Float = 0.70f,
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
            val rimInset = 3f
            drawRoundRect(
                color = RetroConsoleInk,
                topLeft = Offset(rimInset, rimInset),
                size = Size(w - rimInset * 2f, h - rimInset * 2f),
                cornerRadius = CornerRadius(20f, 20f),
                style = Stroke(width = 5f)
            )

            // Upper LCD bezel housing (expanded to 70%+ with minimal upper/side padding)
            val bezelMarginX = w * 0.014f
            val bezelTop = h * 0.004f
            val bezelHeight = (splitY - bezelTop - 4f).coerceAtLeast(120f)
            val bezelWidth = w - bezelMarginX * 2f

            // Bezel drop shadow
            drawRoundRect(
                color = RetroShellDeepShadow.copy(alpha = 0.42f),
                topLeft = Offset(bezelMarginX + 2f, bezelTop + 3f),
                size = Size(bezelWidth, bezelHeight),
                cornerRadius = CornerRadius(20f, 20f)
            )
            // Outer bezel
            drawRoundRect(
                color = RetroBezelOuter,
                topLeft = Offset(bezelMarginX, bezelTop),
                size = Size(bezelWidth, bezelHeight),
                cornerRadius = CornerRadius(18f, 18f)
            )
            // High-contrast bezel rim
            drawRoundRect(
                color = RetroConsoleInk,
                topLeft = Offset(bezelMarginX, bezelTop),
                size = Size(bezelWidth, bezelHeight),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = 4f)
            )
            // Inner OLED/LCD display surface
            val screenInset = 6f
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(RetroBezelInner, RetroLcdScreenBg)
                ),
                topLeft = Offset(bezelMarginX + screenInset, bezelTop + screenInset),
                size = Size(bezelWidth - screenInset * 2f, bezelHeight - screenInset * 2f),
                cornerRadius = CornerRadius(14f, 14f)
            )

            // Blue-pen sketch corner details: top-left '<:' glyph & top-right LED
            val glyphX = bezelMarginX + screenInset + 12f
            val glyphY = bezelTop + screenInset + 16f
            val cornerGlyph = Path().apply {
                moveTo(glyphX + 10f, glyphY - 6f)
                lineTo(glyphX, glyphY)
                lineTo(glyphX + 10f, glyphY + 6f)
            }
            drawPath(
                path = cornerGlyph,
                color = SolanaCyan.copy(alpha = 0.65f),
                style = Stroke(width = 2.5f, cap = StrokeCap.Round)
            )
            drawCircle(
                color = SolanaCyan.copy(alpha = 0.65f),
                radius = 2.2f,
                center = Offset(glyphX + 17f, glyphY - 3.5f)
            )
            drawCircle(
                color = SolanaCyan.copy(alpha = 0.65f),
                radius = 2.2f,
                center = Offset(glyphX + 17f, glyphY + 3.5f)
            )

            // Top-right corner pulsing status LED
            val ledCenter = Offset(w - bezelMarginX - screenInset - 18f, bezelTop + screenInset + 16f)
            val ledColor = when {
                isWalletConnected -> PositiveGreen
                isLiveFeed -> SolanaCyan
                else -> WarningAmber
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ledColor.copy(alpha = ledAlpha * 0.65f), Color.Transparent),
                    center = ledCenter,
                    radius = 18f
                ),
                radius = 18f,
                center = ledCenter
            )
            drawCircle(
                color = RetroConsoleInk,
                radius = 7.5f,
                center = ledCenter
            )
            drawCircle(
                color = ledColor.copy(alpha = ledAlpha),
                radius = 5.2f,
                center = ledCenter
            )

            // Horizontal molded deck seam separating upper screen & lower hardware deck
            drawLine(
                color = RetroShellDeepShadow.copy(alpha = 0.65f),
                start = Offset(bezelMarginX, splitY),
                end = Offset(w - bezelMarginX, splitY),
                strokeWidth = 3.5f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = RetroShellYellowHighlight.copy(alpha = 0.7f),
                start = Offset(bezelMarginX, splitY + 2.5f),
                end = Offset(w - bezelMarginX, splitY + 2.5f),
                strokeWidth = 1.5f,
                cap = StrokeCap.Round
            )

            // Compact speaker grill slots at bottom-right edge
            val slotStartX = w * 0.87f
            val slotStartY = h * 0.935f
            for (i in 0..2) {
                val yOff = i * 9f
                drawLine(
                    color = RetroShellDeepShadow.copy(alpha = 0.50f),
                    start = Offset(slotStartX + i * 3f, slotStartY + yOff),
                    end = Offset(slotStartX + 22f + i * 3f, slotStartY + yOff - 6f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }

            // 4 Simulated Corner Hardware Rivets (metallic slotted screws)
            val rivetPositions = listOf(
                Offset(w * 0.024f, h * 0.015f),
                Offset(w * 0.976f, h * 0.015f),
                Offset(w * 0.032f, h * 0.980f),
                Offset(w * 0.968f, h * 0.980f)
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
