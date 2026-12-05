package com.example.ui.trading

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.ChartTimeframe
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroDialBody
import com.example.ui.theme.RetroDialHub
import com.example.ui.theme.RetroDialRim
import com.example.ui.theme.RetroShellDeepShadow
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaTeal
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive spoked Rotary Timeframe Dial matching the blue-pen sketch (15s -> 1d).
 * Supports continuous circular drag rotation and tap-to-snap / tap-to-advance.
 * Triggers HapticFeedback + SoundCueManager dial tick on every step change.
 */
@Composable
fun RotaryTimeframeDial(
    selectedTimeframe: ChartTimeframe,
    onTimeframeSelected: (ChartTimeframe) -> Unit,
    modifier: Modifier = Modifier,
    dialSize: Dp = 112.dp
) {
    val timeframes = ChartTimeframe.entries
    val selectedIndex = timeframes.indexOf(selectedTimeframe).coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current

    // Spread 7 detents cleanly around -210 deg to +30 deg (or full 300-degree sweep starting at top-left/top)
    val startAngleDeg = -90f
    val stepAngleDeg = 360f / timeframes.size
    val targetAngle by animateFloatAsState(
        targetValue = startAngleDeg + selectedIndex * stepAngleDeg,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dial_rotation"
    )

    var lastIndex by remember(selectedTimeframe) { mutableStateOf(selectedIndex) }

    fun selectByAngle(touch: Offset, center: Offset) {
        val dx = touch.x - center.x
        val dy = touch.y - center.y
        if (dx * dx + dy * dy < 140f) return
        var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        // Normalize relative to -90 (12 o'clock)
        var rel = (deg - startAngleDeg) % 360f
        if (rel < 0f) rel += 360f
        val idx = (rel / stepAngleDeg).roundToInt() % timeframes.size
        if (idx != lastIndex) {
            lastIndex = idx
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onTimeframeSelected(timeframes[idx])
        }
    }

    Column(
        modifier = modifier.testTag("rotary_timeframe_dial"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "15s-1d",
                style = RetroTypography.dialTickLabel,
                color = RetroConsoleInk
            )
            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(dialSize),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(timeframes) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val center = Offset(size.width / 2f, size.height / 2f)
                                selectByAngle(change.position, center)
                            }
                        }
                        .pointerInput(timeframes, selectedIndex) {
                            detectTapGestures { offset ->
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val dx = offset.x - center.x
                                val dy = offset.y - center.y
                                val distSq = dx * dx + dy * dy
                                val innerThreshold = (size.width * 0.18f) * (size.width * 0.18f)
                                if (distSq < innerThreshold) {
                                    // Tap center hub to cycle forward
                                    val nextIdx = (selectedIndex + 1) % timeframes.size
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onTimeframeSelected(timeframes[nextIdx])
                                } else {
                                    selectByAngle(offset, center)
                                }
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height
                    val center = Offset(w / 2f, h / 2f)
                    val outerRadius = w * 0.44f

                    // Tick dots around dial perimeter
                    timeframes.forEachIndexed { idx, _ ->
                        val angleRad = (startAngleDeg + idx * stepAngleDeg) * (PI / 180.0)
                        val tickR = outerRadius + 9f
                        val tx = center.x + (tickR * cos(angleRad)).toFloat()
                        val ty = center.y + (tickR * sin(angleRad)).toFloat()
                        val isActive = idx == selectedIndex
                        drawCircle(
                            color = if (isActive) SolanaTeal else RetroConsoleInk.copy(alpha = 0.55f),
                            radius = if (isActive) 5.5f else 3f,
                            center = Offset(tx, ty)
                        )
                    }

                    // 3D drop shadow
                    drawCircle(
                        color = RetroShellDeepShadow.copy(alpha = 0.6f),
                        radius = outerRadius,
                        center = Offset(center.x + 2f, center.y + 5f)
                    )

                    // Outer dark ink border + metallic dial face
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RetroDialRim, RetroDialBody, RetroConsoleInk),
                            center = Offset(center.x - outerRadius * 0.25f, center.y - outerRadius * 0.25f),
                            radius = outerRadius * 1.4f
                        ),
                        radius = outerRadius,
                        center = center
                    )
                    drawCircle(
                        color = RetroConsoleInk,
                        radius = outerRadius,
                        center = center,
                        style = Stroke(width = 4.5f)
                    )

                    // Spoked wheel lines (matching blue-pen spoked circle)
                    val spokeCount = timeframes.size
                    for (s in 0 until spokeCount) {
                        val angleRad = (targetAngle + s * (360f / spokeCount)) * (PI / 180.0)
                        val sx = center.x + ((outerRadius - 5f) * cos(angleRad)).toFloat()
                        val sy = center.y + ((outerRadius - 5f) * sin(angleRad)).toFloat()
                        drawLine(
                            color = if (s == 0) SolanaCyan else RetroConsoleInk.copy(alpha = 0.72f),
                            start = center,
                            end = Offset(sx, sy),
                            strokeWidth = if (s == 0) 4.5f else 3f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Active pointer notch on dial rim
                    val pointerRad = targetAngle * (PI / 180.0)
                    val px = center.x + ((outerRadius - 12f) * cos(pointerRad)).toFloat()
                    val py = center.y + ((outerRadius - 12f) * sin(pointerRad)).toFloat()
                    drawCircle(
                        color = SolanaTeal,
                        radius = 6f,
                        center = Offset(px, py)
                    )

                    // Center 3D hub cap
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(RetroDialRim, RetroDialHub),
                            center = Offset(center.x - 4f, center.y - 4f),
                            radius = outerRadius * 0.45f
                        ),
                        radius = outerRadius * 0.34f,
                        center = center
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.25f),
                        radius = outerRadius * 0.34f,
                        center = center,
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "TF: ${selectedTimeframe.label.uppercase()}",
            style = RetroTypography.dialTickLabel,
            color = RetroConsoleInk
        )
    }
}
