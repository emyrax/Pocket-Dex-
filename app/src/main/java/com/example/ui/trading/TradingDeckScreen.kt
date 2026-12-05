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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.PocketDexUiState
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DLiquidityGauge
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.components.Icon3DUsdcCoin
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroShellYellow
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-bleed edge-to-edge retro handheld Trading Deck screen.
 * Fills the entire viewport with zero outer padding, hosting the LCD chart viewport
 * and tactile hardware controls inside the yellow console shell.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TradingDeckScreen(
    uiState: PocketDexUiState,
    isBottomNavVisible: Boolean,
    onToggleBottomNav: () -> Unit,
    onSelectToken: (String) -> Unit,
    onSelectTimeframe: (com.example.domain.model.ChartTimeframe) -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit,
    onOrderSizeUp: () -> Unit,
    onOrderSizeDown: () -> Unit,
    onToggleAudio: () -> Unit,
    onConnectWallet: () -> Unit,
    onDisconnectWallet: () -> Unit,
    onClaimPaperUsdc: () -> Unit,
    onOpenWalletSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPairSheet by remember { mutableStateOf(false) }
    var showWalletDeckSheet by remember { mutableStateOf(false) }

    val activeToken = uiState.activeToken
    val activePosition = activeToken?.let { token ->
        uiState.snapshot.positions.firstOrNull { it.tokenId == token.id }
    }
    val navClearance by animateDpAsState(
        targetValue = if (isBottomNavVisible) 80.dp else 44.dp,
        label = "deck_nav_clearance"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("trading_deck_screen")
    ) {
        HandheldBezelCanvas(
            isWalletConnected = uiState.walletState.isConnected,
            isLiveFeed = uiState.marketFeedSource.contains("Live", ignoreCase = true) ||
                uiState.marketFeedSource.contains("Proxy", ignoreCase = true),
            screenWeightFraction = if (isBottomNavVisible) 0.56f else 0.60f,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(bottom = navClearance)
            ) {
                // Upper LCD Chart & Telemetry Viewport inside the console bezel
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(if (isBottomNavVisible) 0.56f else 0.60f)
                ) {
                    UsdcChartViewport(
                        totalBalanceUsdc = uiState.totalPortfolioUsdc,
                        availableUsdc = uiState.snapshot.availableUsdc,
                        selectedOrderUsdc = uiState.selectedOrderUsdc,
                        estimatedSlippagePct = uiState.estimatedSlippagePct,
                        activeToken = activeToken,
                        openPosition = activePosition,
                        candles = uiState.activeCandles,
                        selectedTimeframe = uiState.selectedTimeframe,
                        feedSource = uiState.marketFeedSource,
                        onOpenPairSelector = { showPairSheet = true }
                    )
                }

                // Lower Tactile Yellow Handheld Control Deck
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    ArcadeActionDeck(
                        selectedTimeframe = uiState.selectedTimeframe,
                        selectedOrderUsdc = uiState.selectedOrderUsdc,
                        audioEnabled = uiState.snapshot.audioConfig.masterEnabled,
                        isBottomNavVisible = isBottomNavVisible,
                        walletState = uiState.walletState,
                        onSelectTimeframe = onSelectTimeframe,
                        onBuyClick = onBuyClick,
                        onSellClick = onSellClick,
                        onOrderSizeUp = onOrderSizeUp,
                        onOrderSizeDown = onOrderSizeDown,
                        onToggleAudio = onToggleAudio,
                        onWalletButtonClick = { showWalletDeckSheet = true },
                        onToggleBottomNav = onToggleBottomNav
                    )
                }
            }
        }

        // Bring-up pill button shown at bottom-center when bottom nav is hidden on Trading Deck
        AnimatedVisibility(
            visible = !isBottomNavVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = 8.dp)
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
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Show bottom navigation",
                        tint = RetroShellYellow,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SHOW NAV",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = RetroShellYellow
                    )
                }
            }
        }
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
                Text(
                    text = "Select Solana / USDC Pair",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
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
                                Icon3DSolanaBadge(size = 30.dp)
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
                            text = if (uiState.walletState.isConnected) {
                                "Devnet Wallet Connected"
                            } else {
                                "Solana Devnet & Paper USDC"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.walletState.publicKeyBase58 ?: "Connect Phantom, Solflare, or Seeker Seed Vault",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Button(
                    onClick = {
                        onClaimPaperUsdc()
                        showWalletDeckSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "Deposit +2,500 Paper USDC",
                        color = DarkSurface,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (!uiState.walletState.isConnected) {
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
                            color = DarkSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                } else {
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
                    Text("Open Full Wallet & Proxy Settings", color = SolanaCyan)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
