package com.example.ui.trading

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.model.CandlePoint
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.Position
import com.example.domain.model.TokenPairUsdc
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DUsdcCoin
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroLcdChipBg
import com.example.ui.theme.RetroLcdGridLine
import com.example.ui.theme.RetroLcdScreenBg
import com.example.ui.theme.RetroLcdTextMuted
import com.example.ui.theme.RetroLcdTextPrimary
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaTeal
import kotlin.math.abs
import kotlin.math.max

@Composable
fun UsdcChartViewport(
    totalBalanceUsdc: Double,
    availableUsdc: Double,
    selectedOrderUsdc: Double,
    estimatedSlippagePct: Double,
    activeToken: TokenPairUsdc?,
    openPosition: Position?,
    candles: List<CandlePoint>,
    selectedTimeframe: ChartTimeframe,
    feedSource: String,
    onOpenPairSelector: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        // Top Telemetry Row: TOTAL BALANCE: XX,XXX.XX USDC + Devnet badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 22.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TOTAL BALANCE: ${Formatters.formatUsdc(totalBalanceUsdc, includeSymbol = true)}",
                style = RetroTypography.balanceHeader,
                color = RetroLcdTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = selectedTimeframe.label.uppercase(),
                style = RetroTypography.lcdMeta,
                color = SolanaTeal,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RetroLcdChipBg)
                    .border(1.dp, SolanaTeal.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Pair Selector + Live USDC Price
        val tokenSymbol = activeToken?.symbol ?: "BONK"
        val spotPrice = activeToken?.priceUsdc ?: 0.0
        val changePct = activeToken?.change24hPct ?: 0.0
        val isPositive = changePct >= 0.0
        val deltaArrow = if (isPositive) "▲" else "▼"
        val deltaColor = if (isPositive) PositiveGreen else NegativeRed

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .testTag("pair_selector_button")
                    .clip(RoundedCornerShape(8.dp))
                    .background(RetroLcdChipBg)
                    .border(1.dp, SolanaCyan.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenPairSelector)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon3DUsdcCoin(size = 18.dp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$tokenSymbol/USDC",
                    style = RetroTypography.pairTitle,
                    color = RetroLcdTextPrimary
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select token pair",
                    tint = SolanaCyan,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "1 $tokenSymbol = ${Formatters.formatTokenPrice(spotPrice)}",
                    style = RetroTypography.priceReadout,
                    color = RetroLcdTextPrimary,
                    maxLines = 1
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PRICE CHANGE: ",
                        style = RetroTypography.lcdMeta,
                        color = RetroLcdTextMuted
                    )
                    Text(
                        text = "$deltaArrow (${Formatters.formatSignedPct(changePct)})",
                        style = RetroTypography.deltaReadout,
                        color = deltaColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Pool Liquidity + Slippage + Active Position Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val liqStr = activeToken?.let { Formatters.formatCompactUsd(it.poolLiquidityUsd) } ?: "$0"
            Text(
                text = "LIQ: $liqStr • EST SLIP: ${String.format("%.2f%%", estimatedSlippagePct)}",
                style = RetroTypography.lcdMeta,
                color = SolanaCyan
            )
            Text(
                text = if (feedSource.contains("Live", ignoreCase = true) || feedSource.contains("Proxy", ignoreCase = true)) {
                    "● LIVE"
                } else {
                    "● CACHE"
                },
                style = RetroTypography.lcdMeta,
                color = if (feedSource.contains("Live", ignoreCase = true) || feedSource.contains("Proxy", ignoreCase = true)) {
                    PositiveGreen
                } else {
                    RetroLcdTextMuted
                }
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Expanded Candlestick + Volume Chart Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(RetroLcdScreenBg)
                .border(1.dp, RetroLcdGridLine, RoundedCornerShape(10.dp))
        ) {
            CandlestickCanvas(
                candles = candles,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            )

            if (openPosition != null && activeToken != null) {
                val pnl = openPosition.unrealizedPnlUsdc(activeToken.priceUsdc)
                val pnlPct = openPosition.unrealizedPnlPct(activeToken.priceUsdc)
                val pnlColor = if (pnl >= 0) PositiveGreen else NegativeRed
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(RetroLcdChipBg.copy(alpha = 0.88f))
                        .border(1.dp, pnlColor.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "POS ${Formatters.formatTokenAmount(openPosition.tokenAmount)} $tokenSymbol • ${Formatters.formatSignedUsdc(pnl)} (${Formatters.formatSignedPct(pnlPct)})",
                        style = RetroTypography.lcdMeta,
                        color = pnlColor
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // LCD Footer: AVAILABLE USDC & Active Order Size
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AVAILABLE: ${Formatters.formatUsdc(availableUsdc, includeSymbol = true)}",
                style = RetroTypography.availableFooter,
                color = RetroLcdTextPrimary
            )
            Text(
                text = "ORDER: $${Formatters.formatUsdcWhole(selectedOrderUsdc)}",
                style = RetroTypography.availableFooter,
                color = SolanaTeal
            )
        }
    }
}

@Composable
private fun CandlestickCanvas(
    candles: List<CandlePoint>,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (candles.isEmpty()) return@Canvas

        val w = size.width
        val h = size.height
        val volumeHeight = h * 0.20f
        val chartHeight = h - volumeHeight - 6f

        // Subtle horizontal retro gridlines
        val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
        for (i in 1..3) {
            val y = (chartHeight / 4f) * i
            drawLine(
                color = RetroLcdGridLine,
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.5f,
                pathEffect = dash
            )
        }

        val minPrice = candles.minOf { it.low }
        val maxPrice = candles.maxOf { it.high }
        val priceSpan = max(maxPrice - minPrice, maxPrice * 0.002)
        val maxVolume = max(candles.maxOf { it.volume }, 1.0)

        val stepX = w / candles.size.coerceAtLeast(1)
        val bodyWidth = (stepX * 0.56f).coerceIn(3f, 16f)

        fun priceToY(p: Double): Float {
            val norm = ((p - minPrice) / priceSpan).toFloat().coerceIn(0f, 1f)
            return chartHeight - norm * (chartHeight - 10f) - 5f
        }

        candles.forEachIndexed { idx, candle ->
            val centerX = idx * stepX + stepX / 2f
            val isBull = candle.close >= candle.open
            val candleColor = if (isBull) PositiveGreen else NegativeRed

            // Volume bar at bottom
            val volRatio = (candle.volume / maxVolume).toFloat().coerceIn(0.05f, 1f)
            val vBarH = volRatio * volumeHeight
            drawRect(
                color = candleColor.copy(alpha = 0.28f),
                topLeft = Offset(centerX - bodyWidth / 2f, h - vBarH),
                size = Size(bodyWidth, vBarH)
            )

            // Candle wick
            val highY = priceToY(candle.high)
            val lowY = priceToY(candle.low)
            drawLine(
                color = candleColor,
                start = Offset(centerX, highY),
                end = Offset(centerX, lowY),
                strokeWidth = 2f,
                cap = StrokeCap.Round
            )

            // Candle body
            val openY = priceToY(candle.open)
            val closeY = priceToY(candle.close)
            val topY = minOf(openY, closeY)
            val bodyH = max(abs(closeY - openY), 3f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(candleColor, candleColor.copy(alpha = 0.78f))
                ),
                topLeft = Offset(centerX - bodyWidth / 2f, topY),
                size = Size(bodyWidth, bodyH)
            )
        }

        // Last price dashed marker line
        val lastCloseY = priceToY(candles.last().close)
        drawLine(
            color = SolanaCyan.copy(alpha = 0.65f),
            start = Offset(0f, lastCloseY),
            end = Offset(w, lastCloseY),
            strokeWidth = 1.5f,
            pathEffect = dash
        )
    }
}
