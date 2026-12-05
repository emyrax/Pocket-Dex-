package com.example.ui.portfolio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.solana.SolanaDevnetManager
import com.example.domain.model.Position
import com.example.domain.model.TradeRecord
import com.example.domain.model.TradeSide
import com.example.ui.PocketDexUiState
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.components.Icon3DUsdcCoin
import com.example.ui.components.ModernTopBar
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PortfolioScreen(
    uiState: PocketDexUiState,
    onClosePosition: (String) -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val overallPnlColor = if (uiState.overallPnlUsdc >= 0) PositiveGreen else NegativeRed

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .testTag("portfolio_screen")
    ) {
        ModernTopBar(
            title = "Portfolio & Positions",
            subtitle = "Paper USDC accounting & simulated slippage",
            walletState = uiState.walletState,
            onWalletClick = onOpenWallet
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Split Balance Cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(DarkSurface)
                            .border(1.dp, SolanaCyan.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon3DUsdcCoin(size = 20.dp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Available USDC",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Formatters.formatUsdc(uiState.snapshot.availableUsdc),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Devnet Paper",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolanaCyan,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSurfaceElevated)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "Total Portfolio",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Formatters.formatUsdc(uiState.totalPortfolioUsdc),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "PnL: ${Formatters.formatSignedUsdc(uiState.overallPnlUsdc)} (${Formatters.formatSignedPct(uiState.overallPnlPct)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = overallPnlColor
                        )
                        Text(
                            text = "Max DD: ${String.format("%.2f%%", uiState.snapshot.maxDrawdownPct)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Open Positions Section
            item {
                Text(
                    text = "Open Positions (${uiState.snapshot.positions.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (uiState.snapshot.positions.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "No open positions yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap Buy on the Trading Deck to open a simulated USDC position.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(uiState.snapshot.positions, key = { it.id }) { pos ->
                    val currentPrice = uiState.marketPricesMap[pos.tokenId] ?: pos.entryPriceUsdc
                    OpenPositionCard(
                        position = pos,
                        currentPrice = currentPrice,
                        onCloseClick = { onClosePosition(pos.tokenId) }
                    )
                }
            }

            // Trade History Section
            item {
                Text(
                    text = "Trade History (${uiState.snapshot.tradeHistory.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (uiState.snapshot.tradeHistory.isEmpty()) {
                item {
                    Text(
                        text = "Executed trades and simulated slippage logs will appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            } else {
                items(uiState.snapshot.tradeHistory, key = { it.id }) { record ->
                    TradeHistoryRow(
                        record = record,
                        onOpenExplorer = {
                            val txUrl = record.devnetTxSignature?.let {
                                SolanaDevnetManager.explorerTxUrl(it)
                            } ?: uiState.walletState.publicKeyBase58?.let {
                                SolanaDevnetManager.explorerAddressUrl(it)
                            } ?: "https://explorer.solana.com/?cluster=devnet"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(txUrl)))
                            }
                        }
                    )
                }
            }
            item {
                Spacer(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .height(92.dp)
                )
            }
        }
    }
}

@Composable
private fun OpenPositionCard(
    position: Position,
    currentPrice: Double,
    onCloseClick: () -> Unit
) {
    val pnl = position.unrealizedPnlUsdc(currentPrice)
    val pnlPct = position.unrealizedPnlPct(currentPrice)
    val pnlColor = if (pnl >= 0) PositiveGreen else NegativeRed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DarkSurface)
            .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon3DSolanaBadge(size = 30.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Long ${position.tokenSymbol} / USDC",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "PnL: ${Formatters.formatSignedUsdc(pnl)} (${Formatters.formatSignedPct(pnlPct)})",
                        style = MaterialTheme.typography.labelMedium,
                        color = pnlColor
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Entry Price", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(Formatters.formatTokenPrice(position.entryPriceUsdc), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Live CoinGecko Price", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(Formatters.formatTokenPrice(currentPrice), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Size", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                "${Formatters.formatTokenAmount(position.tokenAmount)} ${position.tokenSymbol} (${Formatters.formatUsdc(position.currentValueUsdc(currentPrice))})",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }

        Button(
            onClick = onCloseClick,
            colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("close_position_${position.tokenSymbol}")
        ) {
            Text(
                text = "Close Position",
                color = DarkCanvas,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun TradeHistoryRow(
    record: TradeRecord,
    onOpenExplorer: () -> Unit
) {
    val isBuy = record.side == TradeSide.BUY
    val amountText = if (isBuy) {
        "-${Formatters.formatUsdc(record.usdcAmount)}"
    } else {
        "+${Formatters.formatUsdc(record.usdcAmount)}"
    }
    val amountColor = if (isBuy) TextPrimary else PositiveGreen

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurface)
            .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isBuy) {
                    "Swap USDC for ${Formatters.formatTokenAmount(record.tokenAmount)} ${record.tokenSymbol}"
                } else {
                    "Sell ${Formatters.formatTokenAmount(record.tokenAmount)} ${record.tokenSymbol} for USDC"
                },
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Slippage: ${String.format("%.2f%%", record.slippagePct)} (Simulated) • ${Formatters.formatTime(record.timestampMillis)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            record.realizedPnlUsdc?.let { pnl ->
                Text(
                    text = "Realized PnL: ${Formatters.formatSignedUsdc(pnl)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (pnl >= 0) PositiveGreen else NegativeRed
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall,
                color = amountColor,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "View on Explorer",
                style = MaterialTheme.typography.labelSmall,
                color = SolanaCyan,
                modifier = Modifier
                    .clickable(onClick = onOpenExplorer)
                    .padding(vertical = 2.dp)
            )
        }
    }
}
