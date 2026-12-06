package com.example.ui.trading

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ChartTimeframe
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroDialBody
import com.example.ui.theme.RetroDialRim
import com.example.ui.theme.RetroShellDeepShadow
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Larger tactile 3D Arcade Joystick Timeframe Controller (15s -> 1d).
 * Supports continuous radial thumb drag tilt and tap-to-snap / center-tap cycling
 * with spring physics, chrome shaft rendering, and synchronized haptic detents.
 */
@Composable
fun RotaryTimeframeDial(
    selectedTimeframe: ChartTimeframe,
    onTimeframeSelected: (ChartTimeframe) -> Unit,
    modifier: Modifier = Modifier,
    dialSize: Dp = 88.dp
) {
    val timeframes = ChartTimeframe.entries
    val selectedIndex = timeframes.indexOf(selectedTimeframe).coerceAtLeast(0)
    val haptic = LocalHapticFeedback.current

    val startAngleDeg = -90f
    val stepAngleDeg = 360f / timeframes.size
    val targetAngle by animateFloatAsState(
        targetValue = startAngleDeg + selectedIndex * stepAngleDeg,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "joystick_angle"
    )

    var isActivelyDragging by remember { mutableStateOf(false) }
    val stickTiltFraction by animateFloatAsState(
        targetValue = if (isActivelyDragging) 0.34f else 0.25f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "joystick_tilt"
    )

    var lastIndex by remember(selectedTimeframe) { mutableStateOf(selectedIndex) }

    fun selectByAngle(touch: Offset, center: Offset) {
        val dx = touch.x - center.x
        val dy = touch.y - center.y
        if (dx * dx + dy * dy < 80f) return
        val deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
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
        Box(
            modifier = Modifier
                .size(dialSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(timeframes) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                isActivelyDragging = true
                                val center = Offset(size.width / 2f, size.height / 2f)
                                selectByAngle(offset, center)
                            },
                            onDragEnd = { isActivelyDragging = false },
                            onDragCancel = { isActivelyDragging = false }
                        ) { change, _ ->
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
                            val innerThreshold = (size.width * 0.20f) * (size.width * 0.20f)
                            if (distSq < innerThreshold) {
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
                val gateRadius = w * 0.43f

                // Outer arcade gate plate shadow
                drawCircle(
                    color = RetroShellDeepShadow.copy(alpha = 0.65f),
                    radius = gateRadius,
                    center = Offset(center.x + 2f, center.y + 5f)
                )

                // Dark metallic recessed arcade joystick base plate
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF1F2937), Color(0xFF0B0E14)),
                        center = center,
                        radius = gateRadius
                    ),
                    radius = gateRadius,
                    center = center
                )
                drawCircle(
                    color = RetroConsoleInk,
                    radius = gateRadius,
                    center = center,
                    style = Stroke(width = 4.5f)
                )

                // Radial 7-way timeframe gate notches around perimeter
                timeframes.forEachIndexed { idx, _ ->
                    val angleRad = (startAngleDeg + idx * stepAngleDeg) * (PI / 180.0)
                    val tickR = gateRadius + 6.5f
                    val tx = center.x + (tickR * cos(angleRad)).toFloat()
                    val ty = center.y + (tickR * sin(angleRad)).toFloat()
                    val innerLineR = gateRadius * 0.62f
                    val ix = center.x + (innerLineR * cos(angleRad)).toFloat()
                    val iy = center.y + (innerLineR * sin(angleRad)).toFloat()
                    val outerLineR = gateRadius * 0.90f
                    val ox = center.x + (outerLineR * cos(angleRad)).toFloat()
                    val oy = center.y + (outerLineR * sin(angleRad)).toFloat()

                    val isActive = idx == selectedIndex
                    drawLine(
                        color = if (isActive) SolanaTeal else Color.White.copy(alpha = 0.20f),
                        start = Offset(ix, iy),
                        end = Offset(ox, oy),
                        strokeWidth = if (isActive) 4.5f else 2f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = if (isActive) SolanaTeal else RetroConsoleInk.copy(alpha = 0.72f),
                        radius = if (isActive) 5.5f else 3f,
                        center = Offset(tx, ty)
                    )
                }

                // Dust washer collar in center
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(RetroDialRim, RetroDialBody, RetroConsoleInk),
                        center = center,
                        radius = gateRadius * 0.44f
                    ),
                    radius = gateRadius * 0.40f,
                    center = center
                )
                drawCircle(
                    color = SolanaCyan.copy(alpha = 0.55f),
                    radius = gateRadius * 0.40f,
                    center = center,
                    style = Stroke(width = 2.2f)
                )

                // Tilted 3D joystick head position
                val rad = targetAngle * (PI / 180.0)
                val stickTravel = gateRadius * stickTiltFraction
                val knobCenter = Offset(
                    x = center.x + (stickTravel * cos(rad)).toFloat(),
                    y = center.y + (stickTravel * sin(rad)).toFloat()
                )

                // Chrome joystick shaft
                drawLine(
                    color = Color(0xFF475569),
                    start = Offset(center.x + 2f, center.y + 3f),
                    end = Offset(knobCenter.x + 2f, knobCenter.y + 3f),
                    strokeWidth = w * 0.105f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFFF8FAFC), Color(0xFF94A3B8), Color(0xFF334155)),
                        start = center,
                        end = knobCenter
                    ),
                    start = center,
                    end = knobCenter,
                    strokeWidth = w * 0.095f,
                    cap = StrokeCap.Round
                )

                // 3D glossy arcade ball-top joystick knob
                val knobRadius = gateRadius * 0.40f
                drawCircle(
                    color = Color.Black.copy(alpha = 0.50f),
                    radius = knobRadius,
                    center = Offset(knobCenter.x + 2f, knobCenter.y + 5f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFFCA5A5),
                            NegativeRed,
                            Color(0xFF7F1D1D)
                        ),
                        center = Offset(
                            knobCenter.x - knobRadius * 0.30f,
                            knobCenter.y - knobRadius * 0.32f
                        ),
                        radius = knobRadius * 1.35f
                    ),
                    radius = knobRadius,
                    center = knobCenter
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.45f),
                    radius = knobRadius,
                    center = knobCenter,
                    style = Stroke(width = 2.2f)
                )
                // Specular highlight dot on ball top
                drawCircle(
                    color = Color.White.copy(alpha = 0.70f),
                    radius = knobRadius * 0.22f,
                    center = Offset(
                        knobCenter.x - knobRadius * 0.34f,
                        knobCenter.y - knobRadius * 0.34f
                    )
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(RetroConsoleInk)
                .border(1.dp, SolanaGold.copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = "TIME ${selectedTimeframe.label.uppercase()}",
                style = RetroTypography.dialTickLabel,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = SolanaTeal
            )
        }
    }
}
