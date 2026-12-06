package com.example.ui.trading

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.OnChainTokenHolding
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
    onSetCustomOrderUsdc: (Double) -> Unit = {},
    onSetSellPercent: (Double?) -> Unit = {},
    onToggleAudio: () -> Unit,
    onUpdateRiskConfig: (RiskConfig) -> Unit = {},
    onClearMarkers: () -> Unit = {},
    onConnectWallet: () -> Unit,
    onDisconnectWallet: () -> Unit,
    onSwitchCluster: (SolanaCluster) -> Unit,
    onRetryMarketFeed: () -> Unit,
    onOpenWalletSettings: () -> Unit,
    onOpenLockscreenAlerts: () -> Unit = {},
    onOpenConvertSolToUsdc: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showPairSheet by remember { mutableStateOf(false) }
    var showWalletDeckSheet by remember { mutableStateOf(false) }
    var showRiskSheet by remember { mutableStateOf(false) }
    var showSizeSheet by remember { mutableStateOf(false) }

    val activeToken = uiState.activeToken
    val screenWeightFraction = if (isBottomNavVisible) 0.70f else 0.73f
    val navClearance by animateDpAsState(
        targetValue = if (isBottomNavVisible) 56.dp else 4.dp,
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
                            sellPercentOverride = uiState.sellPercentOverride,
                            solBalance = uiState.walletState.devnetSolBalance,
                            onOpenPairSelector = { showPairSheet = true },
                            onOpenRiskSheet = { showRiskSheet = true },
                            onOpenSizeSheet = { showSizeSheet = true },
                            onOpenConvertSolToUsdc = onOpenConvertSolToUsdc,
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
                            sellPercentOverride = uiState.sellPercentOverride,
                            audioEnabled = uiState.snapshot.audioConfig.masterEnabled,
                            isBottomNavVisible = isBottomNavVisible,
                            walletState = uiState.walletState,
                            riskConfig = uiState.snapshot.riskConfig,
                            onSelectTimeframe = onSelectTimeframe,
                            onBuyClick = onBuyClick,
                            onSellClick = onSellClick,
                            onOrderSizeUp = onOrderSizeUp,
                            onOrderSizeDown = onOrderSizeDown,
                            onOpenSizeSheet = { showSizeSheet = true },
                            onToggleAudio = onToggleAudio,
                            onOpenRiskSheet = { showRiskSheet = true },
                            onOpenLockscreenAlerts = onOpenLockscreenAlerts,
                            onWalletButtonClick = {
                                if (uiState.walletState.canSignTransactions) {
                                    showWalletDeckSheet = true
                                } else {
                                    onConnectWallet()
                                }
                            },
                            onToggleBottomNav = onToggleBottomNav
                        )
                    }
                }
            }
        }
    }

    if (showSizeSheet) {
        TradeSizeAndSellPctSheet(
            tokenSymbol = activeToken?.symbol ?: "TOKEN",
            spotPrice = activeToken?.priceUsdc ?: 0.0,
            currentOrderUsdc = uiState.selectedOrderUsdc,
            availableUsdc = uiState.availableUsdc,
            isWalletConnected = uiState.walletState.isConnected,
            activeHolding = uiState.activeTokenHolding,
            currentSellPercent = uiState.sellPercentOverride,
            riskConfig = uiState.snapshot.riskConfig,
            onDismiss = { showSizeSheet = false },
            onApplyOrderUsdc = { amount ->
                onSetCustomOrderUsdc(amount)
            },
            onApplySellPercent = { pct ->
                onSetSellPercent(pct)
            }
        )
    }

    if (showRiskSheet) {
        RiskManagementSheet(
            tokenSymbol = activeToken?.symbol ?: "TOKEN",
            spotPrice = activeToken?.priceUsdc ?: 0.0,
            selectedOrderUsdc = uiState.selectedOrderUsdc,
            sellPercentOverride = uiState.sellPercentOverride,
            activeHolding = uiState.activeTokenHolding,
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

                // Solana Network Cluster Switcher (Mainnet-Beta / Devnet)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SolanaCluster.entries.forEach { targetCluster ->
                        val selected = uiState.walletState.cluster == targetCluster
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) SolanaCyan.copy(alpha = 0.16f) else DarkSurfaceElevated
                                )
                                .border(
                                    1.dp,
                                    if (selected) SolanaCyan else DarkCardBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSwitchCluster(targetCluster) }
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (targetCluster == SolanaCluster.MAINNET_BETA) {
                                    "Mainnet (Live)"
                                } else {
                                    "Devnet (Test)"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) SolanaCyan else TextSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }

                uiState.crossClusterSolHint?.let { hint ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(SolanaCyan.copy(alpha = 0.12f))
                            .border(1.dp, SolanaCyan.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${String.format(Locale.US, "%.4f", hint.solBalance)} SOL found on ${hint.cluster.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = SolanaCyan,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onSwitchCluster(hint.cluster) },
                            colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("Switch", color = DarkCanvas, fontWeight = FontWeight.Black)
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
                            Text("${uiState.walletState.cluster.label} SOL", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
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

                if (uiState.walletState.canSignTransactions && uiState.walletState.devnetSolBalance >= 0.005) {
                    Button(
                        onClick = {
                            showWalletDeckSheet = false
                            onOpenConvertSolToUsdc()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PositiveGreen),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("deck_sheet_convert_sol_button")
                    ) {
                        Text(
                            text = "Convert SOL → USDC (Jupiter MWA)",
                            color = DarkCanvas,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Black
                        )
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
private fun TradeSizeAndSellPctSheet(
    tokenSymbol: String,
    spotPrice: Double,
    currentOrderUsdc: Double,
    availableUsdc: Double,
    isWalletConnected: Boolean,
    activeHolding: OnChainTokenHolding?,
    currentSellPercent: Double?,
    riskConfig: RiskConfig,
    onDismiss: () -> Unit,
    onApplyOrderUsdc: (Double) -> Unit,
    onApplySellPercent: (Double?) -> Unit
) {
    var usdcInput by remember(currentOrderUsdc) {
        mutableStateOf(
            if (currentOrderUsdc % 1.0 == 0.0) currentOrderUsdc.roundToInt().toString()
            else String.format(Locale.US, "%.2f", currentOrderUsdc)
        )
    }
    var sellPctInput by remember(currentSellPercent) {
        mutableStateOf(currentSellPercent?.roundToInt()?.toString().orEmpty())
    }

    val parsedUsdc = usdcInput.toDoubleOrNull()?.takeIf { it > 0.0 } ?: currentOrderUsdc
    val parsedSellPct = sellPctInput.toDoubleOrNull()?.coerceIn(1.0, 100.0)
    val effectiveSellPct = parsedSellPct ?: currentSellPercent

    val estBuyTokens = if (spotPrice > 0.0) parsedUsdc / spotPrice else 0.0
    val estSellUsdc = when {
        effectiveSellPct != null && activeHolding != null && activeHolding.usdcValue > 0.0 ->
            activeHolding.usdcValue * (effectiveSellPct / 100.0)
        effectiveSellPct != null -> parsedUsdc * (effectiveSellPct / 100.0)
        else -> parsedUsdc
    }
    val estSellTokens = when {
        effectiveSellPct != null && activeHolding != null && activeHolding.uiAmount > 0.0 ->
            activeHolding.uiAmount * (effectiveSellPct / 100.0)
        spotPrice > 0.0 -> estSellUsdc / spotPrice
        else -> 0.0
    }

    val usdPresets = listOf(10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1000.0, 2500.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("trade_size_sheet")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon3DUsdcCoin(size = 26.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Trade Size & Sell % Selector",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$tokenSymbol Spot ${Formatters.formatTokenPrice(spotPrice)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                if (riskConfig.enabled) {
                    Text(
                        text = "SL -${riskConfig.stopLossPct.roundToInt()}% / TP +${riskConfig.takeProfitPct.roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolanaGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Section 1: Buy / Fixed USDC Order Size
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, SolanaCyan.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "USDC Trade Size (Buy / Fixed)",
                        style = MaterialTheme.typography.labelLarge,
                        color = SolanaCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "≈ ${String.format(Locale.US, "%.4f", estBuyTokens)} $tokenSymbol",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                usdPresets.chunked(4).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val selected = kotlin.math.abs(parsedUsdc - preset) < 0.01
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) SolanaCyan else DarkCanvas)
                                    .border(
                                        1.dp,
                                        if (selected) SolanaCyan else DarkCardBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        usdcInput = preset.roundToInt().toString()
                                        onApplyOrderUsdc(preset)
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$${Formatters.formatUsdcWhole(preset)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) DarkCanvas else TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                if (isWalletConnected && availableUsdc >= 4.0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "USDC Bal:",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        listOf(25, 50, 100).forEach { walletPct ->
                            val targetUsd = (availableUsdc * (walletPct / 100.0)).coerceAtLeast(1.0)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(DarkCanvas)
                                    .border(1.dp, SolanaTeal.copy(alpha = 0.5f), RoundedCornerShape(7.dp))
                                    .clickable {
                                        usdcInput = String.format(Locale.US, "%.2f", targetUsd)
                                        onApplyOrderUsdc(targetUsd)
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$walletPct%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolanaTeal,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = usdcInput,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                usdcInput = next
                            }
                        },
                        label = { Text("Custom USDC ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SolanaCyan,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_usdc_input")
                    )
                    Button(
                        onClick = {
                            usdcInput.toDoubleOrNull()?.takeIf { it >= 1.0 }?.let {
                                onApplyOrderUsdc(it)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Set $", color = DarkCanvas, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Section 2: Sell Percentage Override (%)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, NegativeRed.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sell Holding Percentage (%)",
                        style = MaterialTheme.typography.labelLarge,
                        color = NegativeRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = effectiveSellPct?.let { "${it.roundToInt()}% of $tokenSymbol" } ?: "Fixed $${Formatters.formatUsdcWhole(parsedUsdc)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (effectiveSellPct != null) NegativeRed else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = if (activeHolding != null && activeHolding.uiAmount > 0.0) {
                        "Held: ${String.format(Locale.US, "%.4f", activeHolding.uiAmount)} $tokenSymbol (${Formatters.formatUsdc(activeHolding.usdcValue)})"
                    } else {
                        "Applies when tapping SELL on the Trading Deck (or unwinds % of held SPL tokens)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val fixedSelected = currentSellPercent == null && sellPctInput.isBlank()
                    Box(
                        modifier = Modifier
                            .weight(1.1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (fixedSelected) SolanaGold else DarkCanvas)
                            .border(1.dp, if (fixedSelected) SolanaGold else DarkCardBorder, RoundedCornerShape(8.dp))
                            .clickable {
                                sellPctInput = ""
                                onApplySellPercent(null)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Fixed $",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fixedSelected) DarkCanvas else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    listOf(25.0, 50.0, 75.0, 100.0).forEach { pct ->
                        val selected = effectiveSellPct?.roundToInt() == pct.roundToInt()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) NegativeRed else DarkCanvas)
                                .border(1.dp, if (selected) NegativeRed else DarkCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    sellPctInput = pct.roundToInt().toString()
                                    onApplySellPercent(pct)
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${pct.roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) Color.White else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = sellPctInput,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) {
                                sellPctInput = next
                            }
                        },
                        label = { Text("Custom Sell % (1-100)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NegativeRed,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_sell_pct_input")
                    )
                    Button(
                        onClick = {
                            val pct = sellPctInput.toDoubleOrNull()?.coerceIn(1.0, 100.0)
                            if (pct != null) {
                                sellPctInput = pct.roundToInt().toString()
                                onApplySellPercent(pct)
                            } else {
                                onApplySellPercent(null)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Text("Apply %", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }

                if (estSellUsdc > 0.0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkCanvas)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Est. Sell Output", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Text(
                            text = "${String.format(Locale.US, "%.4f", estSellTokens)} $tokenSymbol ≈ ${Formatters.formatUsdc(estSellUsdc)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Button(
                onClick = {
                    usdcInput.toDoubleOrNull()?.takeIf { it >= 1.0 }?.let(onApplyOrderUsdc)
                    val pct = sellPctInput.toDoubleOrNull()?.coerceIn(1.0, 100.0)
                    onApplySellPercent(pct)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Confirm Trade Sizing", color = DarkCanvas, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RiskManagementSheet(
    tokenSymbol: String,
    spotPrice: Double,
    selectedOrderUsdc: Double,
    sellPercentOverride: Double?,
    activeHolding: OnChainTokenHolding?,
    initialRiskConfig: RiskConfig,
    onDismiss: () -> Unit,
    onSave: (RiskConfig) -> Unit,
    onExecuteWithRisk: (RiskConfig, TradeSide) -> Unit
) {
    var enabled by remember { mutableStateOf(initialRiskConfig.enabled) }
    var stopLossPct by remember { mutableDoubleStateOf(initialRiskConfig.stopLossPct) }
    var takeProfitPct by remember { mutableDoubleStateOf(initialRiskConfig.takeProfitPct) }
    var slText by remember { mutableStateOf(initialRiskConfig.stopLossPct.roundToInt().toString()) }
    var tpText by remember { mutableStateOf(initialRiskConfig.takeProfitPct.roundToInt().toString()) }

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

    val sellOrderUsdc = when {
        sellPercentOverride != null && activeHolding != null && activeHolding.usdcValue > 0.0 ->
            activeHolding.usdcValue * (sellPercentOverride / 100.0)
        sellPercentOverride != null -> selectedOrderUsdc * (sellPercentOverride / 100.0)
        else -> selectedOrderUsdc
    }
    val buyRiskUsd = selectedOrderUsdc * (stopLossPct / 100.0)
    val buyRewardUsd = selectedOrderUsdc * (takeProfitPct / 100.0)
    val sellRiskUsd = sellOrderUsdc * (stopLossPct / 100.0)
    val sellRewardUsd = sellOrderUsdc * (takeProfitPct / 100.0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("risk_management_sheet")
                .verticalScroll(rememberScrollState())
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
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Visual Risk Bracket (SL / TP)",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$tokenSymbol Spot ${Formatters.formatTokenPrice(spotPrice)} • R:R ${String.format(Locale.US, "1:%.1f", rrRatio)}",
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

            // Visual Proportional Distance Gauge: [ SL (-X%) <--- ENTRY ---> TP (+Y%) ]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, SolanaGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "SL -${stopLossPct.roundToInt()}% (-${Formatters.formatUsdc(buyRiskUsd)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = NegativeRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ENTRY $${Formatters.formatUsdcWhole(selectedOrderUsdc)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolanaCyan,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TP +${takeProfitPct.roundToInt()}% (+${Formatters.formatUsdc(buyRewardUsd)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = PositiveGreen,
                        fontWeight = FontWeight.Bold
                    )
                }

                val totalSpan = (stopLossPct + takeProfitPct).coerceAtLeast(1.0)
                val slFraction = (stopLossPct / totalSpan).toFloat().coerceIn(0.12f, 0.88f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(DarkCanvas)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(10.dp))
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(slFraction)
                                .fillMaxHeight()
                                .background(NegativeRed.copy(alpha = 0.72f))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f - slFraction)
                                .fillMaxHeight()
                                .background(PositiveGreen.copy(alpha = 0.72f))
                        )
                    }
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val entryX = size.width * slFraction
                        drawLine(
                            color = Color.White,
                            start = Offset(entryX, 0f),
                            end = Offset(entryX, size.height),
                            strokeWidth = 4f
                        )
                        drawCircle(
                            color = SolanaCyan,
                            radius = 7f,
                            center = Offset(entryX, size.height / 2f)
                        )
                    }
                }
            }

            // Stop Loss Section with Slider, Presets & Direct Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, NegativeRed.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Stop Loss Distance",
                            style = MaterialTheme.typography.labelLarge,
                            color = NegativeRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Max risk on Buy: -${Formatters.formatUsdc(buyRiskUsd)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    OutlinedTextField(
                        value = slText,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d{0,2}(\\.\\d{0,1})?$"))) {
                                slText = next
                                next.toDoubleOrNull()?.coerceIn(1.0, 50.0)?.let {
                                    stopLossPct = it
                                    enabled = true
                                }
                            }
                        },
                        suffix = { Text("%", color = NegativeRed) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NegativeRed,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.width(96.dp)
                    )
                }
                Slider(
                    value = stopLossPct.toFloat(),
                    onValueChange = {
                        stopLossPct = it.toDouble()
                        slText = it.roundToInt().toString()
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
                    listOf(5.0, 10.0, 15.0, 25.0, 50.0).forEach { preset ->
                        val selected = stopLossPct.roundToInt() == preset.roundToInt()
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) NegativeRed else DarkCanvas)
                                .border(1.dp, if (selected) NegativeRed else DarkCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    stopLossPct = preset
                                    slText = preset.roundToInt().toString()
                                    enabled = true
                                }
                                .padding(vertical = 7.dp),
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

            // Take Profit Section with Slider, Presets & Direct Input
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, PositiveGreen.copy(alpha = 0.40f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Take Profit Target",
                            style = MaterialTheme.typography.labelLarge,
                            color = PositiveGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target gain on Buy: +${Formatters.formatUsdc(buyRewardUsd)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    OutlinedTextField(
                        value = tpText,
                        onValueChange = { next ->
                            if (next.isEmpty() || next.matches(Regex("^\\d{0,3}(\\.\\d{0,1})?$"))) {
                                tpText = next
                                next.toDoubleOrNull()?.coerceIn(2.0, 200.0)?.let {
                                    takeProfitPct = it
                                    enabled = true
                                }
                            }
                        },
                        suffix = { Text("%", color = PositiveGreen) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PositiveGreen,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.width(102.dp)
                    )
                }
                Slider(
                    value = takeProfitPct.toFloat(),
                    onValueChange = {
                        takeProfitPct = it.toDouble()
                        tpText = it.roundToInt().toString()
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
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) PositiveGreen else DarkCanvas)
                                .border(1.dp, if (selected) PositiveGreen else DarkCardBorder, RoundedCornerShape(8.dp))
                                .clickable {
                                    takeProfitPct = preset
                                    tpText = preset.roundToInt().toString()
                                    enabled = true
                                }
                                .padding(vertical = 7.dp),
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

            // Live Buy vs Sell trigger targets + USDC P&L impact preview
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
                            .border(1.dp, PositiveGreen.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "BUY ($${Formatters.formatUsdcWhole(selectedOrderUsdc)})",
                            style = MaterialTheme.typography.labelMedium,
                            color = PositiveGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "TP: ${Formatters.formatTokenPrice(buyTp ?: spotPrice)} (+${Formatters.formatUsdc(buyRewardUsd)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "SL: ${Formatters.formatTokenPrice(buySl ?: spotPrice)} (-${Formatters.formatUsdc(buyRiskUsd)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DarkSurfaceElevated)
                            .border(1.dp, NegativeRed.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val sellLabel = sellPercentOverride?.let { "SELL ${it.roundToInt()}%" }
                            ?: "SELL ($${Formatters.formatUsdcWhole(sellOrderUsdc)})"
                        Text(
                            text = sellLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = NegativeRed,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "TP: ${Formatters.formatTokenPrice(sellTp ?: spotPrice)} (+${Formatters.formatUsdc(sellRewardUsd)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "SL: ${Formatters.formatTokenPrice(sellSl ?: spotPrice)} (-${Formatters.formatUsdc(sellRiskUsd)})",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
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
                        .height(48.dp)
                ) {
                    Text("Buy + SL/TP", color = DarkCanvas, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onExecuteWithRisk(draftConfig.copy(enabled = true), TradeSide.SELL) },
                    colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Sell + SL/TP", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = { onSave(draftConfig) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = if (enabled) "Save & Arm SL/TP on Chart" else "Save (SL/TP Disarmed)",
                    color = SolanaCyan,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
