package com.example.ui.trading

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.CandlePoint
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.EnteredTradeMarker
import com.example.domain.model.OnChainTokenHolding
import com.example.domain.model.RiskConfig
import com.example.domain.model.SolanaCluster
import com.example.domain.model.SwapQuotePreview
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.TradeSide
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DUsdcCoin
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroLcdChipBg
import com.example.ui.theme.RetroLcdGridLine
import com.example.ui.theme.RetroLcdScreenBg
import com.example.ui.theme.RetroLcdTextMuted
import com.example.ui.theme.RetroLcdTextPrimary
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun UsdcChartViewport(
    totalBalanceUsdc: Double,
    availableUsdc: Double,
    selectedOrderUsdc: Double,
    estimatedSlippagePct: Double,
    activeToken: TokenPairUsdc?,
    activeHolding: OnChainTokenHolding?,
    activeSwapQuote: SwapQuotePreview?,
    cluster: SolanaCluster,
    isWalletConnected: Boolean,
    candles: List<CandlePoint>,
    selectedTimeframe: ChartTimeframe,
    feedSource: String,
    marketErrorMessage: String?,
    markers: List<EnteredTradeMarker> = emptyList(),
    riskConfig: RiskConfig = RiskConfig(),
    sellPercentOverride: Double? = null,
    solBalance: Double = 0.0,
    onOpenPairSelector: () -> Unit,
    onOpenRiskSheet: () -> Unit = {},
    onOpenSizeSheet: () -> Unit = {},
    onOpenConvertSolToUsdc: () -> Unit = {},
    onRetryFeed: () -> Unit,
    onClearMarkers: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inspectedIndex by remember(activeToken?.id, selectedTimeframe) {
        mutableStateOf<Int?>(null)
    }

    val tokenSymbol = activeToken?.symbol ?: "--"
    val spotPrice = activeToken?.priceUsdc ?: candles.lastOrNull()?.close ?: 0.0
    val changePct = activeToken?.change24hPct ?: 0.0
    val isPositive = changePct >= 0.0
    val deltaArrow = if (isPositive) "▲" else "▼"
    val deltaColor = if (isPositive) PositiveGreen else NegativeRed

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        // Ultra-compact Row 1: Wallet Equity + Cluster/Timeframe + Feed status
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val balanceText = if (isWalletConnected) {
                "EQUITY ${Formatters.formatUsdc(totalBalanceUsdc, includeSymbol = true)}"
            } else {
                "WALLET OFFLINE"
            }
            Text(
                text = balanceText,
                style = RetroTypography.lcdMeta,
                fontWeight = FontWeight.Bold,
                color = if (isWalletConnected) RetroLcdTextPrimary else RetroLcdTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(4.dp))
            val isLive = feedSource.contains("Live", ignoreCase = true)
            val isOffline = marketErrorMessage != null
            Text(
                text = when {
                    isOffline -> "● RETRY"
                    isLive -> "● LIVE"
                    else -> "● SYNC"
                },
                style = RetroTypography.lcdMeta,
                color = when {
                    isOffline -> NegativeRed
                    isLive -> PositiveGreen
                    else -> WarningAmber
                },
                modifier = Modifier
                    .clickable(enabled = isOffline, onClick = onRetryFeed)
                    .padding(horizontal = 4.dp)
            )
            Text(
                text = "${cluster.label.uppercase()}•${selectedTimeframe.label.uppercase()}",
                style = RetroTypography.lcdMeta,
                color = if (cluster == SolanaCluster.MAINNET_BETA) SolanaTeal else SolanaGold,
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(RetroLcdChipBg)
                    .border(
                        1.dp,
                        (if (cluster == SolanaCluster.MAINNET_BETA) SolanaTeal else SolanaGold).copy(alpha = 0.45f),
                        RoundedCornerShape(5.dp)
                    )
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        // Compact Row 2: Pair Selector + Live Spot Price & 24h Delta
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .testTag("pair_selector_button")
                    .clip(RoundedCornerShape(7.dp))
                    .background(RetroLcdChipBg)
                    .border(1.dp, SolanaCyan.copy(alpha = 0.40f), RoundedCornerShape(7.dp))
                    .clickable(onClick = onOpenPairSelector)
                    .padding(horizontal = 7.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon3DUsdcCoin(size = 15.dp)
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "$tokenSymbol/USDC",
                    style = RetroTypography.pairTitle,
                    fontSize = 13.sp,
                    color = RetroLcdTextPrimary
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select token pair",
                    tint = SolanaCyan,
                    modifier = Modifier.size(15.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (spotPrice > 0.0) Formatters.formatTokenPrice(spotPrice) else "SYNCING…",
                    style = RetroTypography.priceReadout,
                    fontSize = 14.sp,
                    color = SolanaCyan,
                    maxLines = 1
                )
                Text(
                    text = if (activeToken != null) "$deltaArrow${Formatters.formatSignedPct(changePct)}" else "--",
                    style = RetroTypography.lcdMeta,
                    color = deltaColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Maximized TradingView-style Graph Viewport
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("trading_chart_canvas")
                .clip(RoundedCornerShape(8.dp))
                .background(RetroLcdScreenBg)
                .border(1.dp, RetroLcdGridLine, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (candles.isNotEmpty()) {
                val validIdx = inspectedIndex?.coerceIn(0, candles.lastIndex)
                val hudCandle = validIdx?.let { candles[it] } ?: candles.last()

                CandlestickCanvas(
                    candles = candles,
                    liveSpotPrice = spotPrice,
                    timeframe = selectedTimeframe,
                    inspectedIndex = validIdx,
                    markers = markers,
                    riskConfig = riskConfig,
                    onInspectIndex = { inspectedIndex = it },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 2.dp, end = 2.dp, top = 2.dp, bottom = 2.dp)
                )

                // Top-left OHLCV HUD (TradingView style: shows O / H / L / C / V at inspected candle or live)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(4.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(RetroLcdChipBg.copy(alpha = 0.88f))
                            .border(
                                1.dp,
                                (if (validIdx != null) SolanaCyan else RetroLcdGridLine).copy(alpha = 0.65f),
                                RoundedCornerShape(5.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val isBullHud = hudCandle.close >= hudCandle.open
                        Text(
                            text = "O ${compactAxisPrice(hudCandle.open)}",
                            style = RetroTypography.lcdMeta,
                            fontSize = 9.sp,
                            color = RetroLcdTextMuted
                        )
                        Text(
                            text = "H ${compactAxisPrice(hudCandle.high)}",
                            style = RetroTypography.lcdMeta,
                            fontSize = 9.sp,
                            color = PositiveGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "L ${compactAxisPrice(hudCandle.low)}",
                            style = RetroTypography.lcdMeta,
                            fontSize = 9.sp,
                            color = NegativeRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "C ${compactAxisPrice(hudCandle.close)}",
                            style = RetroTypography.lcdMeta,
                            fontSize = 9.sp,
                            color = if (isBullHud) PositiveGreen else NegativeRed
                        )
                        if (validIdx != null) {
                            Text(
                                text = "×",
                                style = RetroTypography.lcdMeta,
                                fontSize = 10.sp,
                                color = SolanaCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { inspectedIndex = null }
                                    .padding(horizontal = 2.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (activeHolding != null && activeHolding.uiAmount > 0.0) {
                            Text(
                                text = "HOLD ${Formatters.formatTokenAmount(activeHolding.uiAmount)}",
                                style = RetroTypography.lcdMeta,
                                fontSize = 9.sp,
                                color = PositiveGreen,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(RetroLcdChipBg.copy(alpha = 0.86f))
                                    .border(1.dp, PositiveGreen.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        if (markers.isNotEmpty()) {
                            val buyCount = markers.count { it.side == TradeSide.BUY }
                            val sellCount = markers.count { it.side == TradeSide.SELL }
                            Text(
                                text = "${if (buyCount > 0) "▲$buyCount " else ""}${if (sellCount > 0) "▼$sellCount " else ""}CLR",
                                style = RetroTypography.lcdMeta,
                                fontSize = 9.sp,
                                color = SolanaGold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(RetroLcdChipBg.copy(alpha = 0.86f))
                                    .border(1.dp, SolanaGold.copy(alpha = 0.45f), RoundedCornerShape(4.dp))
                                    .clickable(onClick = onClearMarkers)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }

                // Bottom-left CoinGecko Attribution Link (>= 10sp) overlay inside chart area
                Text(
                    text = "Powered by CoinGecko ↗",
                    style = RetroTypography.lcdMeta,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SolanaTeal,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 5.dp, bottom = 19.dp)
                        .testTag("chart_coingecko_attribution")
                        .clip(RoundedCornerShape(4.dp))
                        .background(RetroLcdChipBg.copy(alpha = 0.85f))
                        .border(1.dp, SolanaTeal.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse("https://www.coingecko.com/en/api"))
                                )
                            }
                        }
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .padding(12.dp)
                        .clickable(onClick = onRetryFeed)
                ) {
                    Text(
                        text = marketErrorMessage ?: "LOADING LIVE COINGECKO / GECKOTERMINAL OHLCV…",
                        style = RetroTypography.lcdMeta,
                        color = if (marketErrorMessage != null) NegativeRed else RetroLcdTextMuted,
                        textAlign = TextAlign.Center
                    )
                    if (marketErrorMessage != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "[ TAP TO RETRY LIVE FEED ]",
                            style = RetroTypography.lcdMeta,
                            color = SolanaCyan
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Very Bold & High-Visibility Bottom Graph HUD: USDC | SL | TP | LOT SIZE
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chart_bottom_hud")
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF0A1220))
                .border(1.5.dp, SolanaCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                .padding(horizontal = 5.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Account USDC Balance (tappable to convert SOL -> USDC when SOL is held)
            val showSwapHint = isWalletConnected && availableUsdc < 1.0 && solBalance >= 0.005
            Box(
                modifier = Modifier
                    .weight(1.22f)
                    .testTag("chart_hud_usdc")
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (showSwapHint) Color(0xFF102A22) else Color(0xFF1A1608))
                    .border(
                        1.dp,
                        if (showSwapHint) SolanaTeal else SolanaGold.copy(alpha = 0.85f),
                        RoundedCornerShape(6.dp)
                    )
                    .clickable(onClick = onOpenConvertSolToUsdc)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (showSwapHint) {
                        "USDC $0•SWAP"
                    } else {
                        "USDC ${Formatters.formatUsdc(availableUsdc)}"
                    },
                    style = RetroTypography.lcdMeta,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (showSwapHint) SolanaTeal else SolanaGold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 2. Stop Loss (SL -50%)
            Box(
                modifier = Modifier
                    .weight(0.92f)
                    .testTag("chart_hud_sl")
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF2B0D12))
                    .border(
                        1.dp,
                        if (riskConfig.enabled) NegativeRed else NegativeRed.copy(alpha = 0.45f),
                        RoundedCornerShape(6.dp)
                    )
                    .clickable(onClick = onOpenRiskSheet)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (riskConfig.enabled) "SL -${riskConfig.stopLossPct.roundToInt()}%" else "SL OFF",
                    style = RetroTypography.lcdMeta,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (riskConfig.enabled) Color(0xFFFF6B6B) else Color(0xFFFCA5A5),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 3. Take Profit (TP +100%)
            Box(
                modifier = Modifier
                    .weight(0.96f)
                    .testTag("chart_hud_tp")
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0A2619))
                    .border(
                        1.dp,
                        if (riskConfig.enabled) SolanaTeal else PositiveGreen.copy(alpha = 0.45f),
                        RoundedCornerShape(6.dp)
                    )
                    .clickable(onClick = onOpenRiskSheet)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (riskConfig.enabled) "TP +${riskConfig.takeProfitPct.roundToInt()}%" else "TP OFF",
                    style = RetroTypography.lcdMeta,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    color = if (riskConfig.enabled) SolanaTeal else Color(0xFF86EFAC),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 4. Trade Lot Size (LOT $100 / Sell %)
            val lotLabel = if (sellPercentOverride != null) {
                "LOT $${Formatters.formatUsdcWhole(selectedOrderUsdc)}•${sellPercentOverride.roundToInt()}%"
            } else {
                "LOT $${Formatters.formatUsdcWhole(selectedOrderUsdc)}"
            }
            Box(
                modifier = Modifier
                    .weight(1.05f)
                    .testTag("chart_hud_lot")
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0B2239))
                    .border(1.dp, SolanaCyan, RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenSizeSheet)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = lotLabel,
                    style = RetroTypography.lcdMeta,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CandlestickCanvas(
    candles: List<CandlePoint>,
    liveSpotPrice: Double,
    timeframe: ChartTimeframe,
    inspectedIndex: Int?,
    markers: List<EnteredTradeMarker>,
    riskConfig: RiskConfig,
    onInspectIndex: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val pulseTransition = rememberInfiniteTransition(label = "spot_pulse")
    val spotPulse by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "spot_pulse_alpha"
    )

    val axisStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Medium,
            color = RetroLcdTextMuted
        )
    }
    val tagStyle = remember {
        TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.Bold,
            color = RetroConsoleInk
        )
    }

    Canvas(
        modifier = modifier
            .pointerInput(candles) {
                if (candles.isEmpty()) return@pointerInput
                detectTapGestures(
                    onDoubleTap = { onInspectIndex(null) },
                    onTap = { offset ->
                        val rightGutterPx = 56.dp.toPx()
                        val plotW = (size.width - rightGutterPx).coerceAtLeast(1f)
                        val idx = ((offset.x / plotW) * candles.size)
                            .toInt()
                            .coerceIn(0, candles.lastIndex)
                        onInspectIndex(if (inspectedIndex == idx) null else idx)
                    }
                )
            }
            .pointerInput(candles) {
                if (candles.isEmpty()) return@pointerInput
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        val rightGutterPx = 56.dp.toPx()
                        val plotW = (size.width - rightGutterPx).coerceAtLeast(1f)
                        val idx = ((offset.x / plotW) * candles.size)
                            .toInt()
                            .coerceIn(0, candles.lastIndex)
                        onInspectIndex(idx)
                    },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        val rightGutterPx = 56.dp.toPx()
                        val plotW = (size.width - rightGutterPx).coerceAtLeast(1f)
                        val idx = ((change.position.x / plotW) * candles.size)
                            .toInt()
                            .coerceIn(0, candles.lastIndex)
                        onInspectIndex(idx)
                    }
                )
            }
    ) {
        if (candles.isEmpty()) return@Canvas

        val totalW = size.width
        val totalH = size.height
        val rightAxisW = 54.dp.toPx()
        val bottomAxisH = 16.dp.toPx()
        val plotW = (totalW - rightAxisW).coerceAtLeast(40f)
        val plotH = (totalH - bottomAxisH).coerceAtLeast(40f)
        val volumeHeight = plotH * 0.16f
        val chartHeight = (plotH - volumeHeight - 4f).coerceAtLeast(30f)

        val dashGrid = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f)
        val dashCrosshair = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
        val dashTarget = PathEffect.dashPathEffect(floatArrayOf(7f, 4f), 0f)

        val candleMin = candles.minOf { it.low }
        val candleMax = candles.maxOf { it.high }
        val baseSpan = max(candleMax - candleMin, candleMax * 0.002)

        // Include live price + nearby trade markers in Y-scale cleanly
        var minPrice = candleMin
        var maxPrice = candleMax
        if (liveSpotPrice > 0.0) {
            minPrice = minOf(minPrice, liveSpotPrice)
            maxPrice = maxOf(maxPrice, liveSpotPrice)
        }
        markers.forEach { m ->
            if (m.entryPriceUsdc in (candleMin - baseSpan * 0.5)..(candleMax + baseSpan * 0.5)) {
                minPrice = minOf(minPrice, m.entryPriceUsdc)
                maxPrice = maxOf(maxPrice, m.entryPriceUsdc)
            }
        }
        val pad = max((maxPrice - minPrice) * 0.08, maxPrice * 0.001)
        val scaleMin = (minPrice - pad).coerceAtLeast(0.0)
        val scaleMax = maxPrice + pad
        val priceSpan = max(scaleMax - scaleMin, scaleMax * 0.002)
        val maxVolume = max(candles.maxOf { it.volume }, 1.0)

        fun priceToY(p: Double): Float {
            val norm = ((p - scaleMin) / priceSpan).toFloat().coerceIn(0f, 1f)
            return chartHeight - norm * (chartHeight - 10f) - 5f
        }

        // 1. TradingView-style horizontal & vertical dashed grid lines + axis ticks
        val gridRows = 4
        for (i in 0..gridRows) {
            val frac = i.toFloat() / gridRows
            val y = 6f + frac * (chartHeight - 12f)
            val priceAtY = scaleMax - frac * (scaleMax - scaleMin)
            drawLine(
                color = RetroLcdGridLine.copy(alpha = 0.72f),
                start = Offset(0f, y),
                end = Offset(plotW, y),
                strokeWidth = 1f,
                pathEffect = dashGrid
            )
            val labelText = compactAxisPrice(priceAtY)
            val measured = textMeasurer.measure(labelText, style = axisStyle)
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(plotW + 4f, (y - measured.size.height / 2f).coerceIn(0f, plotH - measured.size.height))
            )
        }

        val stepX = plotW / candles.size.coerceAtLeast(1)
        val gridCols = 4
        for (c in 1..gridCols) {
            val idx = ((candles.size - 1) * c / (gridCols + 1)).coerceIn(0, candles.lastIndex)
            val x = idx * stepX + stepX / 2f
            drawLine(
                color = RetroLcdGridLine.copy(alpha = 0.55f),
                start = Offset(x, 0f),
                end = Offset(x, plotH),
                strokeWidth = 1f,
                pathEffect = dashGrid
            )
            val tLabel = formatAxisTime(candles[idx].timestampSec, timeframe)
            val tMeasured = textMeasurer.measure(tLabel, style = axisStyle)
            drawText(
                textLayoutResult = tMeasured,
                topLeft = Offset(
                    (x - tMeasured.size.width / 2f).coerceIn(2f, plotW - tMeasured.size.width - 2f),
                    plotH + 2f
                )
            )
        }

        // Axis separator lines
        drawLine(
            color = RetroLcdGridLine,
            start = Offset(plotW, 0f),
            end = Offset(plotW, plotH),
            strokeWidth = 1f
        )
        drawLine(
            color = RetroLcdGridLine,
            start = Offset(0f, plotH),
            end = Offset(plotW, plotH),
            strokeWidth = 1f
        )

        // 2. Armed SL/TP preview bands relative to live price (when risk config is armed)
        if (riskConfig.enabled && liveSpotPrice > 0.0) {
            val previewTp = riskConfig.takeProfitPriceFor(liveSpotPrice, TradeSide.BUY)
            val previewSl = riskConfig.stopLossPriceFor(liveSpotPrice, TradeSide.BUY)
            if (previewTp != null) {
                val tpY = priceToY(previewTp)
                drawLine(
                    color = PositiveGreen.copy(alpha = 0.50f),
                    start = Offset(0f, tpY),
                    end = Offset(plotW, tpY),
                    strokeWidth = 1.2f,
                    pathEffect = dashTarget
                )
                drawRightAxisBadge(
                    textMeasurer = textMeasurer,
                    label = "TP +${riskConfig.takeProfitPct.roundToInt()}%",
                    y = tpY,
                    plotW = plotW,
                    rightAxisW = rightAxisW,
                    bgColor = PositiveGreen.copy(alpha = 0.85f),
                    style = tagStyle
                )
            }
            if (previewSl != null) {
                val slY = priceToY(previewSl)
                drawLine(
                    color = NegativeRed.copy(alpha = 0.50f),
                    start = Offset(0f, slY),
                    end = Offset(plotW, slY),
                    strokeWidth = 1.2f,
                    pathEffect = dashTarget
                )
                drawRightAxisBadge(
                    textMeasurer = textMeasurer,
                    label = "SL -${riskConfig.stopLossPct.roundToInt()}%",
                    y = slY,
                    plotW = plotW,
                    rightAxisW = rightAxisW,
                    bgColor = NegativeRed.copy(alpha = 0.85f),
                    style = tagStyle.copy(color = Color.White)
                )
            }
        }

        // 3. Candlesticks & Volume bars
        val bodyWidth = (stepX * 0.58f).coerceIn(3f, 15f)
        candles.forEachIndexed { idx, candle ->
            val centerX = idx * stepX + stepX / 2f
            val isBull = candle.close >= candle.open
            val candleColor = if (isBull) PositiveGreen else NegativeRed
            val isInspected = idx == inspectedIndex

            if (candle.volume > 0.0) {
                val volRatio = (candle.volume / maxVolume).toFloat().coerceIn(0.05f, 1f)
                val vBarH = volRatio * volumeHeight
                drawRect(
                    color = candleColor.copy(alpha = if (isInspected) 0.58f else 0.28f),
                    topLeft = Offset(centerX - bodyWidth / 2f, plotH - vBarH),
                    size = Size(bodyWidth, vBarH)
                )
            }

            val highY = priceToY(candle.high)
            val lowY = priceToY(candle.low)
            drawLine(
                color = if (isInspected) Color.White else candleColor,
                start = Offset(centerX, highY),
                end = Offset(centerX, lowY),
                strokeWidth = if (isInspected) 2.5f else 1.8f,
                cap = StrokeCap.Round
            )

            // Subtle High (head) & Low (bottom) horizontal caps on inspected or recent candles
            if (isInspected) {
                drawLine(
                    color = PositiveGreen,
                    start = Offset(centerX - bodyWidth * 0.7f, highY),
                    end = Offset(centerX + bodyWidth * 0.7f, highY),
                    strokeWidth = 2f
                )
                drawLine(
                    color = NegativeRed,
                    start = Offset(centerX - bodyWidth * 0.7f, lowY),
                    end = Offset(centerX + bodyWidth * 0.7f, lowY),
                    strokeWidth = 2f
                )
            }

            val openY = priceToY(candle.open)
            val closeY = priceToY(candle.close)
            val topY = minOf(openY, closeY)
            val bodyH = max(abs(closeY - openY), 3f)
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(candleColor, candleColor.copy(alpha = if (isInspected) 1f else 0.80f))
                ),
                topLeft = Offset(centerX - bodyWidth / 2f, topY),
                size = Size(bodyWidth, bodyH)
            )
            if (isInspected) {
                drawRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(centerX - bodyWidth / 2f, topY),
                    size = Size(bodyWidth, bodyH),
                    style = Stroke(width = 1.4f)
                )
            }
        }

        // 4. Entered Trade Markers: Green ▲ BUY & Red ▼ SELL pointing to the exact entry candle/price + SL/TP
        markers.forEach { marker ->
            val isBuy = marker.side == TradeSide.BUY
            val markerColor = if (isBuy) PositiveGreen else NegativeRed
            val matchedIdx = candles.indexOfLast { it.timestampSec <= marker.timestampSec }
                .let { if (it < 0) candles.lastIndex else it }
            val markerX = (matchedIdx * stepX + stepX / 2f).coerceIn(10f, plotW - 10f)
            val entryY = priceToY(marker.entryPriceUsdc)

            // Horizontal dashed entry line
            drawLine(
                color = markerColor.copy(alpha = 0.85f),
                start = Offset(0f, entryY),
                end = Offset(plotW, entryY),
                strokeWidth = 1.5f,
                pathEffect = dashTarget
            )

            // Draw SL/TP lines attached to this entered trade
            marker.takeProfitPriceUsdc?.let { tpPrice ->
                val tpY = priceToY(tpPrice)
                drawLine(
                    color = PositiveGreen.copy(alpha = 0.65f),
                    start = Offset(markerX, tpY),
                    end = Offset(plotW, tpY),
                    strokeWidth = 1.3f,
                    pathEffect = dashTarget
                )
            }
            marker.stopLossPriceUsdc?.let { slPrice ->
                val slY = priceToY(slPrice)
                drawLine(
                    color = NegativeRed.copy(alpha = 0.65f),
                    start = Offset(markerX, slY),
                    end = Offset(plotW, slY),
                    strokeWidth = 1.3f,
                    pathEffect = dashTarget
                )
            }

            // Entry anchor ring + directional triangle indicator pointing at the trade spot
            drawCircle(
                color = RetroLcdScreenBg,
                radius = 5.5f,
                center = Offset(markerX, entryY)
            )
            drawCircle(
                color = markerColor,
                radius = 4f,
                center = Offset(markerX, entryY)
            )

            val pointerPath = Path().apply {
                if (isBuy) {
                    // Upward green pointer triangle just below the entry spot pointing UP to it
                    moveTo(markerX, entryY + 5f)
                    lineTo(markerX - 6f, entryY + 15f)
                    lineTo(markerX + 6f, entryY + 15f)
                    close()
                } else {
                    // Downward red pointer triangle just above the entry spot pointing DOWN to it
                    moveTo(markerX, entryY - 5f)
                    lineTo(markerX - 6f, entryY - 15f)
                    lineTo(markerX + 6f, entryY - 15f)
                    close()
                }
            }
            drawPath(path = pointerPath, color = markerColor)

            // Compact entry tag chip next to pointer
            val badgeLabel = if (isBuy) "BUY" else "SELL"
            val badgeMeasured = textMeasurer.measure(badgeLabel, style = tagStyle)
            val chipW = badgeMeasured.size.width + 8f
            val chipH = badgeMeasured.size.height + 4f
            val chipX = (markerX - chipW / 2f).coerceIn(2f, plotW - chipW - 2f)
            val chipY = if (isBuy) {
                (entryY + 16f).coerceAtMost(plotH - chipH - 2f)
            } else {
                (entryY - 16f - chipH).coerceAtLeast(2f)
            }
            drawRoundRect(
                color = markerColor,
                topLeft = Offset(chipX, chipY),
                size = Size(chipW, chipH),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawText(
                textLayoutResult = badgeMeasured,
                topLeft = Offset(chipX + 4f, chipY + 2f)
            )

            drawRightAxisBadge(
                textMeasurer = textMeasurer,
                label = compactAxisPrice(marker.entryPriceUsdc),
                y = entryY,
                plotW = plotW,
                rightAxisW = rightAxisW,
                bgColor = markerColor,
                style = tagStyle.copy(color = if (isBuy) RetroConsoleInk else Color.White)
            )
        }

        // 5. Live Price Spotlight Line + Pulsing Dot + Right-Axis Highlighted Price Pill
        val effectiveLivePrice = if (liveSpotPrice > 0.0) liveSpotPrice else candles.last().close
        val liveY = priceToY(effectiveLivePrice)
        val lastCenterX = (candles.lastIndex * stepX + stepX / 2f).coerceAtMost(plotW - 4f)
        val isSpotUp = effectiveLivePrice >= candles.last().open
        val spotlightColor = if (isSpotUp) SolanaCyan else NegativeRed

        drawLine(
            color = spotlightColor.copy(alpha = 0.25f),
            start = Offset(0f, liveY),
            end = Offset(plotW, liveY),
            strokeWidth = 4f
        )
        drawLine(
            color = spotlightColor,
            start = Offset(0f, liveY),
            end = Offset(plotW, liveY),
            strokeWidth = 1.6f,
            pathEffect = dashCrosshair
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(spotlightColor.copy(alpha = spotPulse * 0.7f), Color.Transparent),
                center = Offset(lastCenterX, liveY),
                radius = 14f
            ),
            radius = 14f,
            center = Offset(lastCenterX, liveY)
        )
        drawCircle(
            color = spotlightColor,
            radius = 4.2f,
            center = Offset(lastCenterX, liveY)
        )
        drawRightAxisBadge(
            textMeasurer = textMeasurer,
            label = compactAxisPrice(effectiveLivePrice),
            y = liveY,
            plotW = plotW,
            rightAxisW = rightAxisW,
            bgColor = spotlightColor,
            style = tagStyle.copy(color = if (isSpotUp) RetroConsoleInk else Color.White)
        )

        // 6. Interactive Crosshair Grid when user taps or drags anywhere on the chart
        if (inspectedIndex != null && inspectedIndex in candles.indices) {
            val c = candles[inspectedIndex]
            val cx = inspectedIndex * stepX + stepX / 2f
            val cy = priceToY(c.close)

            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(cx, 0f),
                end = Offset(cx, plotH),
                strokeWidth = 1.2f,
                pathEffect = dashCrosshair
            )
            drawLine(
                color = Color.White.copy(alpha = 0.72f),
                start = Offset(0f, cy),
                end = Offset(plotW, cy),
                strokeWidth = 1.2f,
                pathEffect = dashCrosshair
            )
            drawCircle(
                color = Color.White,
                radius = 4f,
                center = Offset(cx, cy)
            )

            drawRightAxisBadge(
                textMeasurer = textMeasurer,
                label = compactAxisPrice(c.close),
                y = cy,
                plotW = plotW,
                rightAxisW = rightAxisW,
                bgColor = Color.White,
                style = tagStyle.copy(color = RetroConsoleInk)
            )

            val timeLabel = formatAxisTime(c.timestampSec, timeframe)
            val tMeasured = textMeasurer.measure(timeLabel, style = tagStyle)
            val pillW = tMeasured.size.width + 8f
            val pillH = tMeasured.size.height + 2f
            val pillX = (cx - pillW / 2f).coerceIn(2f, plotW - pillW - 2f)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(pillX, plotH + 1f),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawText(
                textLayoutResult = tMeasured,
                topLeft = Offset(pillX + 4f, plotH + 2f)
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRightAxisBadge(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    label: String,
    y: Float,
    plotW: Float,
    rightAxisW: Float,
    bgColor: Color,
    style: TextStyle
) {
    val measured = textMeasurer.measure(label, style = style)
    val badgeH = (measured.size.height + 4f)
    val badgeW = (rightAxisW - 3f).coerceAtLeast(measured.size.width + 6f)
    val top = (y - badgeH / 2f).coerceIn(1f, size.height - 16.dp.toPx() - badgeH)
    drawRoundRect(
        color = bgColor,
        topLeft = Offset(plotW + 2f, top),
        size = Size(badgeW, badgeH),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(plotW + 5f, top + 2f)
    )
}

private fun compactAxisPrice(price: Double): String = when {
    price <= 0.0 -> "0.00"
    price < 0.0001 -> String.format(Locale.US, "%.7f", price)
    price < 0.01 -> String.format(Locale.US, "%.5f", price)
    price < 1.0 -> String.format(Locale.US, "%.4f", price)
    price < 1000.0 -> String.format(Locale.US, "%.2f", price)
    else -> String.format(Locale.US, "%.0f", price)
}

private fun formatAxisTime(timestampSec: Long, timeframe: ChartTimeframe): String {
    val pattern = if (timeframe == ChartTimeframe.T1D || timeframe == ChartTimeframe.T4H) {
        "MM/dd"
    } else {
        "HH:mm"
    }
    return SimpleDateFormat(pattern, Locale.US).format(Date(timestampSec * 1000L))
}
