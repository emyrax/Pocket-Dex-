package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.LiquidityTier
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroShellYellow
import com.example.ui.theme.RetroShellYellowHighlight
import com.example.ui.theme.RetroShellYellowShadow
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaPurple
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.WarningAmber

/**
 * Custom 3D-shaded SVG-style Compose vector icons with specular rims, bevels, and depth shadows.
 */
@Composable
fun Icon3DTradeDeck(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Soft drop shadow
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.16f, h * 0.12f),
            size = Size(w * 0.72f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // 3D console body
        val bodyBrush = Brush.linearGradient(
            colors = if (selected) {
                listOf(RetroShellYellowHighlight, RetroShellYellow, RetroShellYellowShadow)
            } else {
                listOf(Color(0xFF64748B), Color(0xFF3B4659), Color(0xFF1E2430))
            },
            start = Offset(w * 0.15f, 0f),
            end = Offset(w * 0.85f, h)
        )
        drawRoundRect(
            brush = bodyBrush,
            topLeft = Offset(w * 0.14f, h * 0.06f),
            size = Size(w * 0.72f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // Specular bevel highlight
        drawRoundRect(
            color = Color.White.copy(alpha = if (selected) 0.5f else 0.2f),
            topLeft = Offset(w * 0.14f, h * 0.06f),
            size = Size(w * 0.72f, h * 0.84f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = w * 0.045f)
        )
        // Mini screen inside console
        drawRoundRect(
            color = Color(0xFF0A1019),
            topLeft = Offset(w * 0.24f, h * 0.16f),
            size = Size(w * 0.52f, h * 0.34f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        // Glowing mini candles
        val glowColor = if (selected) SolanaTeal else SolanaCyan.copy(alpha = 0.75f)
        drawLine(glowColor, Offset(w * 0.35f, h * 0.40f), Offset(w * 0.35f, h * 0.26f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        drawLine(NegativeRed, Offset(w * 0.49f, h * 0.42f), Offset(w * 0.49f, h * 0.30f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        drawLine(glowColor, Offset(w * 0.63f, h * 0.36f), Offset(w * 0.63f, h * 0.21f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
        // 3D D-pad / dial + A/B dots
        drawCircle(
            color = RetroConsoleInk,
            radius = w * 0.095f,
            center = Offset(w * 0.34f, h * 0.69f)
        )
        drawCircle(
            color = if (selected) PositiveGreen else Color(0xFF94A3B8),
            radius = w * 0.065f,
            center = Offset(w * 0.64f, h * 0.64f)
        )
        drawCircle(
            color = if (selected) NegativeRed else Color(0xFF64748B),
            radius = w * 0.065f,
            center = Offset(w * 0.53f, h * 0.75f)
        )
    }
}

@Composable
fun Icon3DMarkets(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val radius = w * 0.42f
        val center = Offset(w * 0.5f, h * 0.5f)
        // Shadow
        drawCircle(
            color = Color.Black.copy(alpha = 0.4f),
            radius = radius,
            center = Offset(center.x, center.y + h * 0.06f)
        )
        // 3D metallic orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (selected) {
                    listOf(Color(0xFFBAE6FD), SolanaCyan, Color(0xFF0369A1))
                } else {
                    listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B))
                },
                center = Offset(w * 0.36f, h * 0.34f),
                radius = radius * 1.4f
            ),
            radius = radius,
            center = center
        )
        // Inner dark dial face
        drawCircle(
            color = Color(0xFF0D131F),
            radius = radius * 0.72f,
            center = center
        )
        // 3D chart bars inside orb
        val barBrush = Brush.verticalGradient(
            colors = if (selected) listOf(SolanaTeal, SolanaCyan) else listOf(Color(0xFFCBD5E1), Color(0xFF64748B))
        )
        drawRoundRect(barBrush, Offset(w * 0.31f, h * 0.50f), Size(w * 0.10f, h * 0.18f), CornerRadius(3f, 3f))
        drawRoundRect(barBrush, Offset(w * 0.45f, h * 0.38f), Size(w * 0.10f, h * 0.30f), CornerRadius(3f, 3f))
        drawRoundRect(barBrush, Offset(w * 0.59f, h * 0.30f), Size(w * 0.10f, h * 0.38f), CornerRadius(3f, 3f))
        // Rim specular
        drawCircle(
            color = Color.White.copy(alpha = if (selected) 0.55f else 0.22f),
            radius = radius,
            center = center,
            style = Stroke(width = w * 0.04f)
        )
    }
}

@Composable
fun Icon3DPortfolio(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Drop shadow
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(w * 0.10f, h * 0.24f),
            size = Size(w * 0.80f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // Top coin peeking out
        drawCircle(
            brush = Brush.linearGradient(
                colors = if (selected) listOf(SolanaGold, Color(0xFFD97706)) else listOf(Color(0xFFCBD5E1), Color(0xFF64748B))
            ),
            radius = w * 0.18f,
            center = Offset(w * 0.52f, h * 0.25f)
        )
        // 3D wallet body
        val walletBrush = Brush.linearGradient(
            colors = if (selected) {
                listOf(Color(0xFF34D399), Color(0xFF059669), Color(0xFF065F46))
            } else {
                listOf(Color(0xFF64748B), Color(0xFF334155), Color(0xFF1E293B))
            },
            start = Offset(0f, h * 0.2f),
            end = Offset(w, h * 0.9f)
        )
        drawRoundRect(
            brush = walletBrush,
            topLeft = Offset(w * 0.10f, h * 0.22f),
            size = Size(w * 0.80f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // Clasp
        drawRoundRect(
            color = if (selected) SolanaGold else Color(0xFF94A3B8),
            topLeft = Offset(w * 0.60f, h * 0.43f),
            size = Size(w * 0.30f, h * 0.18f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawCircle(
            color = Color(0xFF0F172A),
            radius = w * 0.045f,
            center = Offset(w * 0.72f, h * 0.52f)
        )
        // Top highlight edge
        drawRoundRect(
            color = Color.White.copy(alpha = if (selected) 0.45f else 0.18f),
            topLeft = Offset(w * 0.10f, h * 0.22f),
            size = Size(w * 0.80f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = w * 0.04f)
        )
    }
}

@Composable
fun Icon3DTrophy(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cupBrush = Brush.linearGradient(
            colors = if (selected) {
                listOf(Color(0xFFFEF08A), SolanaGold, Color(0xFFB45309))
            } else {
                listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B))
            }
        )
        // Pedestal
        drawRoundRect(
            brush = cupBrush,
            topLeft = Offset(w * 0.32f, h * 0.76f),
            size = Size(w * 0.36f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
        )
        drawRect(
            brush = cupBrush,
            topLeft = Offset(w * 0.44f, h * 0.60f),
            size = Size(w * 0.12f, h * 0.18f)
        )
        // Handles
        drawCircle(
            color = if (selected) SolanaGold else Color(0xFF64748B),
            radius = w * 0.14f,
            center = Offset(w * 0.24f, h * 0.34f),
            style = Stroke(width = w * 0.07f)
        )
        drawCircle(
            color = if (selected) SolanaGold else Color(0xFF64748B),
            radius = w * 0.14f,
            center = Offset(w * 0.76f, h * 0.34f),
            style = Stroke(width = w * 0.07f)
        )
        // Main chalice
        val cupPath = Path().apply {
            moveTo(w * 0.25f, h * 0.14f)
            lineTo(w * 0.75f, h * 0.14f)
            lineTo(w * 0.68f, h * 0.50f)
            quadraticTo(w * 0.50f, h * 0.68f, w * 0.32f, h * 0.50f)
            close()
        }
        drawPath(cupPath, brush = cupBrush)
        drawPath(
            cupPath,
            color = Color.White.copy(alpha = if (selected) 0.5f else 0.2f),
            style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun Icon3DAudioLab(
    selected: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val speakerBrush = Brush.linearGradient(
            colors = if (selected) {
                listOf(Color(0xFFC4B5FD), SolanaPurple, Color(0xFF5B21B6))
            } else {
                listOf(Color(0xFF94A3B8), Color(0xFF475569), Color(0xFF1E293B))
            }
        )
        val conePath = Path().apply {
            moveTo(w * 0.14f, h * 0.38f)
            lineTo(w * 0.34f, h * 0.38f)
            lineTo(w * 0.58f, h * 0.16f)
            lineTo(w * 0.58f, h * 0.84f)
            lineTo(w * 0.34f, h * 0.62f)
            lineTo(w * 0.14f, h * 0.62f)
            close()
        }
        drawPath(conePath, brush = speakerBrush)
        drawPath(
            conePath,
            color = Color.White.copy(alpha = if (selected) 0.45f else 0.2f),
            style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
        )
        val waveColor = if (selected) SolanaTeal else Color(0xFF64748B)
        drawArc(
            color = waveColor,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(w * 0.56f, h * 0.30f),
            size = Size(w * 0.22f, h * 0.40f),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
        )
        drawArc(
            color = waveColor.copy(alpha = 0.7f),
            startAngle = -52f,
            sweepAngle = 104f,
            useCenter = false,
            topLeft = Offset(w * 0.62f, h * 0.18f),
            size = Size(w * 0.30f, h * 0.64f),
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun Icon3DUsdcCoin(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.44f
        val c = Offset(w * 0.5f, h * 0.5f)
        drawCircle(
            color = Color.Black.copy(alpha = 0.4f),
            radius = r,
            center = Offset(c.x, c.y + h * 0.06f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF93C5FD), Color(0xFF2563EB), Color(0xFF1E3A8A)),
                center = Offset(w * 0.35f, h * 0.32f),
                radius = r * 1.4f
            ),
            radius = r,
            center = c
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.45f),
            radius = r,
            center = c,
            style = Stroke(width = w * 0.05f)
        )
        // Inner ring
        drawCircle(
            color = Color.White.copy(alpha = 0.7f),
            radius = r * 0.68f,
            center = c,
            style = Stroke(width = w * 0.045f)
        )
        // Stylized $ center bar + S wave
        drawLine(
            color = Color.White,
            start = Offset(c.x, h * 0.27f),
            end = Offset(c.x, h * 0.73f),
            strokeWidth = w * 0.07f,
            cap = StrokeCap.Round
        )
        val sPath = Path().apply {
            moveTo(w * 0.60f, h * 0.37f)
            cubicTo(w * 0.40f, h * 0.32f, w * 0.38f, h * 0.50f, w * 0.50f, h * 0.50f)
            cubicTo(w * 0.62f, h * 0.50f, w * 0.60f, h * 0.68f, w * 0.40f, h * 0.63f)
        }
        drawPath(
            sPath,
            color = Color.White,
            style = Stroke(width = w * 0.07f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun Icon3DSolanaBadge(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.46f
        val c = Offset(w * 0.5f, h * 0.5f)
        drawCircle(
            brush = Brush.linearGradient(listOf(Color(0xFF1F2937), Color(0xFF0B0F17))),
            radius = r,
            center = c
        )
        drawCircle(
            brush = Brush.linearGradient(listOf(SolanaTeal, SolanaPurple)),
            radius = r,
            center = c,
            style = Stroke(width = w * 0.06f)
        )
        val barBrush = Brush.linearGradient(listOf(SolanaTeal, SolanaCyan, SolanaPurple))
        // Three slanted Solana bars
        fun drawBar(y: Float, slantRight: Boolean) {
            val dx = if (slantRight) w * 0.08f else -w * 0.08f
            val path = Path().apply {
                moveTo(w * 0.28f + dx, y)
                lineTo(w * 0.72f + dx, y)
                lineTo(w * 0.68f - dx, y + h * 0.09f)
                lineTo(w * 0.24f - dx, y + h * 0.09f)
                close()
            }
            drawPath(path, brush = barBrush)
        }
        drawBar(h * 0.27f, true)
        drawBar(h * 0.46f, false)
        drawBar(h * 0.65f, true)
    }
}

@Composable
fun Icon3DLiquidityGauge(
    tier: LiquidityTier,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = w * 0.14f
        val arcTopLeft = Offset(w * 0.12f, h * 0.22f)
        val arcSize = Size(w * 0.76f, h * 0.76f)

        // Background shadow arc
        drawArc(
            color = Color(0xFF1E293B),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )
        // Colored segments
        drawArc(
            color = NegativeRed,
            startAngle = 180f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        drawArc(
            color = WarningAmber,
            startAngle = 240f,
            sweepAngle = 58f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        drawArc(
            color = PositiveGreen,
            startAngle = 303f,
            sweepAngle = 57f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )

        // Needle angle
        val pivot = Offset(w * 0.5f, h * 0.62f)
        val needleEnd = when (tier) {
            LiquidityTier.LOW -> Offset(w * 0.24f, h * 0.44f)
            LiquidityTier.MEDIUM -> Offset(w * 0.50f, h * 0.26f)
            LiquidityTier.HIGH -> Offset(w * 0.76f, h * 0.44f)
        }
        drawLine(
            color = Color.White,
            start = pivot,
            end = needleEnd,
            strokeWidth = w * 0.08f,
            cap = StrokeCap.Round
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.White, TextMuted)),
            radius = w * 0.11f,
            center = pivot
        )
    }
}

/**
 * 3D-shaded upward green arrow vector icon for the Buy hardware button.
 */
@Composable
fun Icon3DBuyUpArrow(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun arrowPath(offsetX: Float, offsetY: Float): Path = Path().apply {
            moveTo(w * 0.50f + offsetX, h * 0.10f + offsetY)
            lineTo(w * 0.86f + offsetX, h * 0.50f + offsetY)
            lineTo(w * 0.65f + offsetX, h * 0.50f + offsetY)
            lineTo(w * 0.65f + offsetX, h * 0.88f + offsetY)
            lineTo(w * 0.35f + offsetX, h * 0.88f + offsetY)
            lineTo(w * 0.35f + offsetX, h * 0.50f + offsetY)
            lineTo(w * 0.14f + offsetX, h * 0.50f + offsetY)
            close()
        }

        // Deep 3D bevel extrusion shadow
        drawPath(
            path = arrowPath(0f, h * 0.08f),
            color = Color(0xFF064E3B)
        )
        // Lit emerald-to-green gradient face
        drawPath(
            path = arrowPath(0f, 0f),
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF86EFAC), PositiveGreen, Color(0xFF15803D)),
                start = Offset(w * 0.2f, h * 0.1f),
                end = Offset(w * 0.8f, h * 0.9f)
            )
        )
        // Specular highlight rim
        drawPath(
            path = arrowPath(0f, 0f),
            color = Color.White.copy(alpha = 0.72f),
            style = Stroke(width = w * 0.055f, join = StrokeJoin.Round)
        )
    }
}

/**
 * 3D-shaded downward red arrow vector icon for the Sell hardware button.
 */
@Composable
fun Icon3DSellDownArrow(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun arrowPath(offsetX: Float, offsetY: Float): Path = Path().apply {
            moveTo(w * 0.35f + offsetX, h * 0.12f + offsetY)
            lineTo(w * 0.65f + offsetX, h * 0.12f + offsetY)
            lineTo(w * 0.65f + offsetX, h * 0.50f + offsetY)
            lineTo(w * 0.86f + offsetX, h * 0.50f + offsetY)
            lineTo(w * 0.50f + offsetX, h * 0.90f + offsetY)
            lineTo(w * 0.14f + offsetX, h * 0.50f + offsetY)
            lineTo(w * 0.35f + offsetX, h * 0.50f + offsetY)
            close()
        }

        // Deep 3D bevel extrusion shadow
        drawPath(
            path = arrowPath(0f, h * 0.08f),
            color = Color(0xFF450A0A)
        )
        // Lit crimson-to-red gradient face
        drawPath(
            path = arrowPath(0f, 0f),
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFCA5A5), NegativeRed, Color(0xFF991B1B)),
                start = Offset(w * 0.2f, h * 0.1f),
                end = Offset(w * 0.8f, h * 0.9f)
            )
        )
        // Specular highlight rim
        drawPath(
            path = arrowPath(0f, 0f),
            color = Color.White.copy(alpha = 0.72f),
            style = Stroke(width = w * 0.055f, join = StrokeJoin.Round)
        )
    }
}

/**
 * 3D-shaded Lockscreen Alert beacon bell with lightning wave accents.
 */
@Composable
fun Icon3DAlertBell(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        // 3D clapper base shadow
        drawCircle(
            color = Color(0xFF7F1D1D),
            radius = w * 0.11f,
            center = Offset(w * 0.50f, h * 0.83f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFEF08A), SolanaGold)),
            radius = w * 0.09f,
            center = Offset(w * 0.50f, h * 0.81f)
        )

        val bellPath = Path().apply {
            moveTo(w * 0.50f, h * 0.14f)
            cubicTo(w * 0.26f, h * 0.16f, w * 0.24f, h * 0.44f, w * 0.20f, h * 0.64f)
            lineTo(w * 0.12f, h * 0.74f)
            lineTo(w * 0.88f, h * 0.74f)
            lineTo(w * 0.80f, h * 0.64f)
            cubicTo(w * 0.76f, h * 0.44f, w * 0.74f, h * 0.16f, w * 0.50f, h * 0.14f)
            close()
        }

        drawPath(
            path = bellPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFEF08A), WarningAmber, Color(0xFFDC2626)),
                start = Offset(w * 0.2f, h * 0.15f),
                end = Offset(w * 0.8f, h * 0.75f)
            )
        )
        drawPath(
            path = bellPath,
            color = Color.White.copy(alpha = 0.65f),
            style = Stroke(width = w * 0.045f, join = StrokeJoin.Round)
        )
    }
}

/**
 * 3D isometric CategoryBasket cube icon for sector index swaps.
 */
@Composable
fun Icon3DBasketCube(
    modifier: Modifier = Modifier,
    size: Dp = 26.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val topFace = Path().apply {
            moveTo(w * 0.50f, h * 0.10f)
            lineTo(w * 0.88f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.50f)
            lineTo(w * 0.12f, h * 0.30f)
            close()
        }
        val leftFace = Path().apply {
            moveTo(w * 0.12f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.90f)
            lineTo(w * 0.12f, h * 0.70f)
            close()
        }
        val rightFace = Path().apply {
            moveTo(w * 0.88f, h * 0.30f)
            lineTo(w * 0.50f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.90f)
            lineTo(w * 0.88f, h * 0.70f)
            close()
        }

        drawPath(topFace, brush = Brush.linearGradient(listOf(SolanaTeal, SolanaCyan)))
        drawPath(leftFace, brush = Brush.linearGradient(listOf(SolanaPurple, Color(0xFF4C1D95))))
        drawPath(rightFace, brush = Brush.linearGradient(listOf(SolanaGold, Color(0xFFB45309))))
        listOf(topFace, leftFace, rightFace).forEach { face ->
            drawPath(
                path = face,
                color = Color.White.copy(alpha = 0.45f),
                style = Stroke(width = w * 0.035f, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Gamified 3D pixel-game BUY boost icon: chunky emerald UP arrow with dark pixel outline & '+' heal sparks.
 */
@Composable
fun Icon3DGameBuyBoost(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun upPath(dx: Float, dy: Float): Path = Path().apply {
            moveTo(w * 0.46f + dx, h * 0.12f + dy)
            lineTo(w * 0.80f + dx, h * 0.50f + dy)
            lineTo(w * 0.61f + dx, h * 0.50f + dy)
            lineTo(w * 0.61f + dx, h * 0.86f + dy)
            lineTo(w * 0.31f + dx, h * 0.86f + dy)
            lineTo(w * 0.31f + dx, h * 0.50f + dy)
            lineTo(w * 0.12f + dx, h * 0.50f + dy)
            close()
        }

        // Pixel drop shadow
        drawPath(upPath(w * 0.04f, h * 0.08f), color = RetroConsoleInk)
        // Bright emerald gradient body
        drawPath(
            path = upPath(0f, 0f),
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFBBF7D0), Color(0xFF22C55E), Color(0xFF15803D))
            )
        )
        // Crisp dark pixel-art outline
        drawPath(
            path = upPath(0f, 0f),
            color = RetroConsoleInk,
            style = Stroke(width = w * 0.075f, join = StrokeJoin.Miter)
        )
        // Mini pixel '+' spark top-right
        val px = w * 0.80f
        val py = h * 0.24f
        drawLine(Color(0xFF86EFAC), Offset(px - w * 0.09f, py), Offset(px + w * 0.09f, py), strokeWidth = w * 0.075f)
        drawLine(Color(0xFF86EFAC), Offset(px, py - h * 0.09f), Offset(px, py + h * 0.09f), strokeWidth = w * 0.075f)
    }
}

/**
 * Gamified 3D pixel-game SELL debuff icon: chunky crimson DOWN arrow with dark pixel outline & debuff accent.
 */
@Composable
fun Icon3DGameSellDebuff(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun downPath(dx: Float, dy: Float): Path = Path().apply {
            moveTo(w * 0.31f + dx, h * 0.14f + dy)
            lineTo(w * 0.61f + dx, h * 0.14f + dy)
            lineTo(w * 0.61f + dx, h * 0.50f + dy)
            lineTo(w * 0.80f + dx, h * 0.50f + dy)
            lineTo(w * 0.46f + dx, h * 0.88f + dy)
            lineTo(w * 0.12f + dx, h * 0.50f + dy)
            lineTo(w * 0.31f + dx, h * 0.50f + dy)
            close()
        }

        // Pixel drop shadow
        drawPath(downPath(w * 0.04f, h * 0.08f), color = RetroConsoleInk)
        // Crimson gradient body
        drawPath(
            path = downPath(0f, 0f),
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFCA5A5), Color(0xFFEF4444), Color(0xFF991B1B))
            )
        )
        // Crisp dark pixel-art outline
        drawPath(
            path = downPath(0f, 0f),
            color = RetroConsoleInk,
            style = Stroke(width = w * 0.075f, join = StrokeJoin.Miter)
        )
        // Mini downward debuff chevron accent
        drawLine(Color(0xFFFCA5A5), Offset(w * 0.81f, h * 0.16f), Offset(w * 0.81f, h * 0.34f), strokeWidth = w * 0.07f)
        drawLine(Color(0xFFFCA5A5), Offset(w * 0.74f, h * 0.27f), Offset(w * 0.81f, h * 0.36f), strokeWidth = w * 0.06f)
        drawLine(Color(0xFFFCA5A5), Offset(w * 0.88f, h * 0.27f), Offset(w * 0.81f, h * 0.36f), strokeWidth = w * 0.06f)
    }
}

/**
 * Gamified 3D pixel-game Danger Warning Triangle ('!') inspired by the pixel asset sheet.
 */
@Composable
fun Icon3DGameWarningTriangle(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun triPath(dx: Float, dy: Float): Path = Path().apply {
            moveTo(w * 0.50f + dx, h * 0.10f + dy)
            lineTo(w * 0.90f + dx, h * 0.86f + dy)
            lineTo(w * 0.10f + dx, h * 0.86f + dy)
            close()
        }

        // Pixel drop shadow
        drawPath(triPath(w * 0.03f, h * 0.07f), color = RetroConsoleInk)
        // Warm golden-amber danger fill
        drawPath(
            path = triPath(0f, 0f),
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFEF08A), SolanaGold, Color(0xFFF59E0B))
            )
        )
        // Thick dark pixel-art border
        drawPath(
            path = triPath(0f, 0f),
            color = RetroConsoleInk,
            style = Stroke(width = w * 0.08f, join = StrokeJoin.Round)
        )
        // Bold crimson exclamation '!' inside triangle
        drawLine(
            color = Color(0xFFDC2626),
            start = Offset(w * 0.50f, h * 0.34f),
            end = Offset(w * 0.50f, h * 0.61f),
            strokeWidth = w * 0.11f,
            cap = StrokeCap.Square
        )
        drawRect(
            color = Color(0xFFDC2626),
            topLeft = Offset(w * 0.445f, h * 0.68f),
            size = Size(w * 0.11f, h * 0.10f)
        )
    }
}

/**
 * Gamified 3D pixel-game Magic Spark 4-point star for SL/TP Risk Shield controls.
 */
@Composable
fun Icon3DGameMagicSpark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        fun starPath(cx: Float, cy: Float, outerR: Float, innerR: Float): Path = Path().apply {
            moveTo(cx, cy - outerR)
            lineTo(cx + innerR, cy - innerR)
            lineTo(cx + outerR, cy)
            lineTo(cx + innerR, cy + innerR)
            lineTo(cx, cy + outerR)
            lineTo(cx - innerR, cy + innerR)
            lineTo(cx - outerR, cy)
            lineTo(cx - innerR, cy - innerR)
            close()
        }

        // Shadow & main 4-point spark
        drawPath(
            path = starPath(w * 0.48f, h * 0.55f, w * 0.36f, w * 0.12f),
            color = RetroConsoleInk
        )
        val mainStar = starPath(w * 0.46f, h * 0.50f, w * 0.36f, w * 0.12f)
        drawPath(
            path = mainStar,
            brush = Brush.linearGradient(listOf(Color(0xFFFEF08A), SolanaGold, WarningAmber))
        )
        drawPath(
            path = mainStar,
            color = RetroConsoleInk,
            style = Stroke(width = w * 0.065f, join = StrokeJoin.Round)
        )

        // Top-right mini spark
        val miniStar = starPath(w * 0.80f, h * 0.24f, w * 0.14f, w * 0.05f)
        drawPath(miniStar, color = SolanaTeal)
        drawPath(miniStar, color = RetroConsoleInk, style = Stroke(width = w * 0.045f, join = StrokeJoin.Round))
    }
}

/**
 * Gamified 3D pixel-game Loot Bag / Balance Drop icon for Trade Size & Insufficient Balance Quest Guard.
 */
@Composable
fun Icon3DGameLootBag(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val bagPath = Path().apply {
            moveTo(w * 0.34f, h * 0.16f)
            lineTo(w * 0.66f, h * 0.16f)
            lineTo(w * 0.58f, h * 0.30f)
            cubicTo(w * 0.86f, h * 0.38f, w * 0.88f, h * 0.82f, w * 0.72f, h * 0.88f)
            lineTo(w * 0.28f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.82f, w * 0.14f, h * 0.38f, w * 0.42f, h * 0.30f)
            close()
        }

        // Bag shadow
        drawOval(
            color = RetroConsoleInk.copy(alpha = 0.55f),
            topLeft = Offset(w * 0.20f, h * 0.82f),
            size = Size(w * 0.60f, h * 0.12f)
        )
        // Golden pouch fill
        drawPath(
            path = bagPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFFDE68A), Color(0xFFF59E0B), Color(0xFFB45309)))
        )
        drawPath(
            path = bagPath,
            color = RetroConsoleInk,
            style = Stroke(width = w * 0.07f, join = StrokeJoin.Round)
        )
        // Red tie ribbon
        drawLine(
            color = NegativeRed,
            start = Offset(w * 0.35f, h * 0.31f),
            end = Offset(w * 0.65f, h * 0.31f),
            strokeWidth = w * 0.09f,
            cap = StrokeCap.Round
        )
        // Glowing cyan gem emblem in bag center
        val gemPath = Path().apply {
            moveTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.64f, h * 0.60f)
            lineTo(w * 0.50f, h * 0.76f)
            lineTo(w * 0.36f, h * 0.60f)
            close()
        }
        drawPath(gemPath, brush = Brush.linearGradient(listOf(Color(0xFFE0F2FE), SolanaCyan, Color(0xFF0284C7))))
        drawPath(gemPath, color = RetroConsoleInk, style = Stroke(width = w * 0.05f, join = StrokeJoin.Round))
    }
}

