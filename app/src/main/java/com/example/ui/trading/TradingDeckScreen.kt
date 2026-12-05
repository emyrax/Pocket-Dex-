package com.example.ui.trading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.RiskConfig
import com.example.domain.model.SolanaCluster
import com.example.domain.model.TradeSide
import com.example.ui.PocketDexUiState
import com.example.ui.components.CoinGeckoAttributionBadge
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DLiquidityGauge
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.components.Icon3DUsdcCoin
import com.example.ui.components.PocketDexMascotLogo
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroShellYellow
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Full-bleed edge-to-edge retro handheld Trading Deck screen.
 * Upper graph/LCD viewport covers 70%+ of the viewport with compact upper/lower padding,
 * interactive TradingView-style OHLC crosshair, live price spotlight, SL/TP risk tools,
 * and green BUY / red SELL trade entry markers.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradingDeckScreen(
    uiState: PocketDexUiState,
    isBottomNavVisible: Boolean,
    onToggleBottomNav: () -> Unit,
    onSelectToken: (String) -> Unit,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit,
    onOrderSizeUp: () -> Unit,
    onOrderSizeDown: () -> Unit,
    onToggleAudio: () -> Unit,
    onUpdateRiskConfig: (RiskConfig) -> Unit = {},
    onClearMarkers: () -> Unit = {},
    onConnectWallet: () -> Unit,
    onDisconnectWallet: () -> Unit,
    onSwitchCluster: (SolanaCluster) -> Unit,
    onRetryMarketFeed: () -> Unit,
    onOpenWalletSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPairSheet by remember { mutableStateOf(false) }
    var showWalletDeckSheet by remember { mutableStateOf(false) }
    var showRiskSheet by remember { mutableStateOf(false) }

    val activeToken = uiState.activeToken
    val screenWeightFraction = if (isBottomNavVisible) 0.70f else 0.73f
    val navClearance by animateDpAsState(
        targetValue = if (isBottomNavVisible) 56.dp else 26.dp,
        label = "deck_nav_clearance"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("trading_deck_screen")
    ) {
        HandheldBezelCanvas(
            isWalletConnected = uiState.walletState.isConnected,
            isLiveFeed = uiState.marketFeedSource.contains("Live", ignoreCase = true) &&
                uiState.marketErrorMessage == null,
            screenWeightFraction = screenWeightFraction,
            modifier = Modifier.fillMaxSize()
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val lcdHeight = maxHeight * screenWeightFraction

                Column(modifier = Modifier.fillMaxSize()) {
                    // Upper 70%+ Graph & LCD Viewport aligned directly to bezel splitY
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(lcdHeight)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        UsdcChartViewport(
                            totalBalanceUsdc = uiState.totalPortfolioUsdc,
                            availableUsdc = uiState.availableUsdc,
                            selectedOrderUsdc = uiState.selectedOrderUsdc,
                            estimatedSlippagePct = uiState.estimatedSlippagePct,
                            activeToken = activeToken,
                            activeHolding = uiState.activeTokenHolding,
                            activeSwapQuote = uiState.activeSwapQuote,
                            cluster = uiState.walletState.cluster,
                            isWalletConnected = uiState.walletState.isConnected,
                            candles = uiState.activeCandles,
                            selectedTimeframe = uiState.selectedTimeframe,
                            feedSource = uiState.marketFeedSource,
                            marketErrorMessage = uiState.marketErrorMessage,
                            markers = uiState.activeTokenMarkers,
                            riskConfig = uiState.snapshot.riskConfig,
                            onOpenPairSelector = { showPairSheet = true },
                            onRetryFeed = onRetryMarketFeed,
                            onClearMarkers = onClearMarkers
                        )
                    }

                    // Lower Compact Hardware Deck with reduced padding beneath CONNECT WALLET
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(bottom = navClearance)
                    ) {
                        ArcadeActionDeck(
                            selectedTimeframe = uiState.selectedTimeframe,
                            selectedOrderUsdc = uiState.selectedOrderUsdc,
                            audioEnabled = uiState.snapshot.audioConfig.masterEnabled,
                            isBottomNavVisible = isBottomNavVisible,
                            walletState = uiState.walletState,
                            riskConfig = uiState.snapshot.riskConfig,
                            onSelectTimeframe = onSelectTimeframe,
                            onBuyClick = onBuyClick,
                            onSellClick = onSellClick,
                            onOrderSizeUp = onOrderSizeUp,
                            onOrderSizeDown = onOrderSizeDown,
                            onToggleAudio = onToggleAudio,
                            onOpenRiskSheet = { showRiskSheet = true },
                            onWalletButtonClick = { showWalletDeckSheet = true },
                            onToggleBottomNav = onToggleBottomNav
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !isBottomNavVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 4.dp)
        ) {
            Surface(
                color = Color(0xFF0A0A0D),
                shape = RoundedCornerShape(50),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .testTag("show_bottom_nav_button")
                    .minimumInteractiveComponentSize()
                    .border(1.5.dp, RetroShellYellow, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onToggleBottomNav)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Show bottom navigation",
                        tint = RetroShellYellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "SHOW NAV",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = RetroShellYellow
                    )
                }
            }
        }
    }

    if (showRiskSheet) {
        RiskManagementSheet(
            tokenSymbol = activeToken?.symbol ?: "TOKEN",
            spotPrice = activeToken?.priceUsdc ?: 0.0,
            initialRiskConfig = uiState.snapshot.riskConfig,
            onDismiss = { showRiskSheet = false },
            onSave = { updated ->
                onUpdateRiskConfig(updated)
                showRiskSheet = false
            },
            onExecuteWithRisk = { updated, side ->
                onUpdateRiskConfig(updated)
                showRiskSheet = false
                if (side == TradeSide.BUY) onBuyClick() else onSellClick()
            }
        )
    }

    if (showPairSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPairSheet = false },
            containerColor = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PocketDexMascotLogo(size = 28.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Solana / USDC Markets",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    CoinGeckoAttributionBadge(includeGeckoTerminal = false, compact = true)
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (uiState.tokens.isEmpty()) {
                    Text(
                        text = uiState.marketErrorMessage ?: "Syncing live CoinGecko markets…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(340.dp)
                    ) {
                        items(uiState.tokens, key = { it.id }) { token ->
                            val isSelected = token.id == activeToken?.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(DarkSurfaceElevated)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) SolanaCyan else DarkCardBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        onSelectToken(token.id)
                                        showPairSheet = false
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!token.iconUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = token.iconUrl,
                                            contentDescription = "${token.symbol} logo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Icon3DSolanaBadge(size = 30.dp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "${token.symbol} / USDC",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${token.name} • Liq ${Formatters.formatCompactUsd(token.poolLiquidityUsd)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = Formatters.formatTokenPrice(token.priceUsdc),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = Formatters.formatSignedPct(token.change24hPct),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (token.change24hPct >= 0) PositiveGreen else NegativeRed
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon3DLiquidityGauge(tier = token.liquidityTier, size = 30.dp)
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showWalletDeckSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWalletDeckSheet = false },
            containerColor = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon3DUsdcCoin(size = 32.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = when {
                                uiState.walletState.canSignTransactions -> "Smart Wallet Authorized"
                                uiState.walletState.isConnected -> "Watching Smart Wallet"
                                else -> "Connect Solana Smart Wallet"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.walletState.publicKeyBase58
                                ?: uiState.walletState.walletAvailabilityLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Network Selector (Mainnet-Beta vs Devnet)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SolanaCluster.entries.forEach { cluster ->
                        val active = uiState.walletState.cluster == cluster
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) SolanaCyan else DarkSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (active) SolanaCyan else DarkCardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSwitchCluster(cluster) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Solana ${cluster.label}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) DarkCanvas else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (uiState.walletState.isConnected) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceElevated)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("SOL", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = String.format(Locale.US, "%.4f SOL", uiState.walletState.devnetSolBalance),
                                style = MaterialTheme.typography.titleMedium,
                                color = SolanaTeal
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("SPL USDC", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = Formatters.formatUsdc(uiState.walletState.usdcBalance),
                                style = MaterialTheme.typography.titleMedium,
                                color = SolanaGold
                            )
                        }
                    }
                }

                if (!uiState.walletState.canSignTransactions) {
                    Button(
                        onClick = {
                            onConnectWallet()
                            showWalletDeckSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Connect via MWA / Seeker",
                            color = DarkCanvas,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                if (uiState.walletState.isConnected) {
                    OutlinedButton(
                        onClick = {
                            onDisconnectWallet()
                            showWalletDeckSheet = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Disconnect Wallet", color = NegativeRed)
                    }
                }

                OutlinedButton(
                    onClick = {
                        showWalletDeckSheet = false
                        onOpenWalletSettings()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Watch .sol Address, Contracts & RPC Settings", color = SolanaCyan)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RiskManagementSheet(
    tokenSymbol: String,
    spotPrice: Double,
    initialRiskConfig: RiskConfig,
    onDismiss: () -> Unit,
    onSave: (RiskConfig) -> Unit,
    onExecuteWithRisk: (RiskConfig, TradeSide) -> Unit
) {
    var enabled by remember { mutableStateOf(initialRiskConfig.enabled) }
    var stopLossPct by remember { mutableDoubleStateOf(initialRiskConfig.stopLossPct) }
    var takeProfitPct by remember { mutableDoubleStateOf(initialRiskConfig.takeProfitPct) }

    val draftConfig = RiskConfig(
        enabled = enabled,
        stopLossPct = stopLossPct,
        takeProfitPct = takeProfitPct
    )
    val activePreviewConfig = draftConfig.copy(enabled = true)
    val buySl = activePreviewConfig.stopLossPriceFor(spotPrice, TradeSide.BUY)
    val buyTp = activePreviewConfig.takeProfitPriceFor(spotPrice, TradeSide.BUY)
    val sellSl = activePreviewConfig.stopLossPriceFor(spotPrice, TradeSide.SELL)
    val sellTp = activePreviewConfig.takeProfitPriceFor(spotPrice, TradeSide.SELL)
    val rrRatio = if (stopLossPct > 0.0) takeProfitPct / stopLossPct else 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("risk_management_sheet")
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Risk Management",
                        tint = SolanaGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Risk Management (SL / TP)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$tokenSymbol Spot: ${Formatters.formatTokenPrice(spotPrice)} • R:R ${String.format(Locale.US, "1:%.1f", rrRatio)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DarkCanvas,
                        checkedTrackColor = SolanaGold
                    ),
                    modifier = Modifier.testTag("risk_enable_switch")
                )
            }

            // Stop Loss Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, NegativeRed.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Stop Loss",
                        style = MaterialTheme.typography.labelLarge,
                        color = NegativeRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "-${stopLossPct.roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = stopLossPct.toFloat(),
                    onValueChange = {
                        stopLossPct = it.toDouble()
                        enabled = true
                    },
                    valueRange = 1f..50f,
                    colors = SliderDefaults.colors(
                        thumbColor = NegativeRed,
                        activeTrackColor = NegativeRed
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2.0, 5.0, 10.0, 15.0, 25.0).forEach { preset ->
                        val selected = stopLossPct.roundToInt() == preset.roundToInt()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) NegativeRed else DarkCanvas)
                                .border(1.dp, if (selected) NegativeRed else DarkCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    stopLossPct = preset
                                    enabled = true
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "-${preset.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Take Profit Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, PositiveGreen.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Take Profit",
                        style = MaterialTheme.typography.labelLarge,
                        color = PositiveGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "+${takeProfitPct.roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Slider(
                    value = takeProfitPct.toFloat(),
                    onValueChange = {
                        takeProfitPct = it.toDouble()
                        enabled = true
                    },
                    valueRange = 2f..200f,
                    colors = SliderDefaults.colors(
                        thumbColor = PositiveGreen,
                        activeTrackColor = PositiveGreen
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5.0, 10.0, 15.0, 25.0, 50.0, 100.0).forEach { preset ->
                        val selected = takeProfitPct.roundToInt() == preset.roundToInt()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) PositiveGreen else DarkCanvas)
                                .border(1.dp, if (selected) PositiveGreen else DarkCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    takeProfitPct = preset
                                    enabled = true
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${preset.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) DarkCanvas else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Live Buy vs Sell trigger targets preview
            if (spotPrice > 0.0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceElevated)
                            .padding(10.dp)
                    ) {
                        Text("BUY Entry Targets", style = MaterialTheme.typography.labelMedium, color = PositiveGreen)
                        Text("TP: ${Formatters.formatTokenPrice(buyTp ?: spotPrice)}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("SL: ${Formatters.formatTokenPrice(buySl ?: spotPrice)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceElevated)
                            .padding(10.dp)
                    ) {
                        Text("SELL Exit Targets", style = MaterialTheme.typography.labelMedium, color = NegativeRed)
                        Text("TP: ${Formatters.formatTokenPrice(sellTp ?: spotPrice)}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        Text("SL: ${Formatters.formatTokenPrice(sellSl ?: spotPrice)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onExecuteWithRisk(draftConfig.copy(enabled = true), TradeSide.BUY) },
                    colors = ButtonDefaults.buttonColors(containerColor = PositiveGreen),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text("Buy + SL/TP", color = DarkCanvas, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onExecuteWithRisk(draftConfig.copy(enabled = true), TradeSide.SELL) },
                    colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                ) {
                    Text("Sell + SL/TP", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { onSave(draftConfig) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    text = if (enabled) "Save & Arm SL/TP on Chart" else "Save (SL/TP Disarmed)",
                    color = SolanaCyan
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
