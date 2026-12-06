package com.example.ui.portfolio

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.solana.SolanaDevnetManager
import com.example.domain.model.OnChainTokenHolding
import com.example.domain.model.OnChainTxItem
import com.example.domain.model.SolanaCluster
import com.example.ui.PocketDexUiState
import com.example.ui.components.CoinGeckoAttributionBadge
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
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PortfolioScreen(
    uiState: PocketDexUiState,
    onSwapHoldingToUsdc: (String) -> Unit,
    onRefreshWallet: () -> Unit,
    onConnectWallet: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenConvertSolToUsdc: () -> Unit = {},
    onSwitchCluster: (SolanaCluster) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wallet = uiState.walletState
    val cluster = wallet.cluster

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .testTag("portfolio_screen")
    ) {
        ModernTopBar(
            title = "On-Chain Portfolio",
            subtitle = "Real Solana ${cluster.label} SPL balances & CoinGecko valuation",
            walletState = wallet,
            onWalletClick = onOpenWallet
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Split Real Balance Cards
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
                                text = "SPL USDC",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = Formatters.formatUsdc(uiState.availableUsdc),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (wallet.isConnected) "Verified On-Chain" else "Not Connected",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (wallet.isConnected) SolanaCyan else TextMuted,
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
                            text = "Total Wallet Equity",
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
                        val solUsd = wallet.devnetSolBalance * uiState.solPriceUsdc
                        Text(
                            text = "SOL: ${String.format("%.4f", wallet.devnetSolBalance)} (${Formatters.formatUsdc(solUsd)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolanaTeal
                        )
                        Text(
                            text = "${wallet.holdings.size} SPL token accounts",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        if (wallet.canSignTransactions && wallet.devnetSolBalance >= 0.005) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Convert SOL → USDC",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = DarkCanvas,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SolanaTeal)
                                    .clickable(onClick = onOpenConvertSolToUsdc)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .testTag("portfolio_convert_sol_button")
                            )
                        }
                    }
                }
            }

            uiState.crossClusterSolHint?.let { hint ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(SolanaCyan.copy(alpha = 0.14f))
                            .border(1.dp, SolanaCyan, RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${String.format(java.util.Locale.US, "%.4f", hint.solBalance)} SOL found on ${hint.cluster.label}",
                                style = MaterialTheme.typography.titleSmall,
                                color = SolanaCyan,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Switch network to trade or convert your ${hint.cluster.label} SOL.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { onSwitchCluster(hint.cluster) },
                            colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Text("Switch", color = DarkCanvas, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            // Seeker Hardware SGT / SKR Status + CoinGecko Valuation Attribution
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (wallet.isConnected) {
                            Box(
                                modifier = Modifier
                                    .testTag("portfolio_sgt_badge")
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(DarkSurface)
                                    .border(
                                        1.dp,
                                        if (wallet.hasSeekerGenesisToken) SolanaTeal.copy(alpha = 0.65f) else DarkCardBorder,
                                        RoundedCornerShape(99.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = if (wallet.hasSeekerGenesisToken) "SGT Verified" else "No SGT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (wallet.hasSeekerGenesisToken) SolanaTeal else TextMuted,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .testTag("portfolio_skr_badge")
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(DarkSurface)
                                    .border(1.dp, SolanaGold.copy(alpha = 0.50f), RoundedCornerShape(99.dp))
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${Formatters.formatTokenAmount(wallet.skrBalance)} SKR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolanaGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    CoinGeckoAttributionBadge(includeGeckoTerminal = false, compact = true)
                }
            }

            if (!wallet.isConnected) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(DarkSurface)
                            .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon3DSolanaBadge(size = 40.dp)
                        Text(
                            text = "Connect a Smart Wallet for Live Holdings",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Authorize Phantom, Solflare, or Seeker Seed Vault — or inspect any .sol domain in Wallet Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onConnectWallet,
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Connect MWA", color = DarkCanvas)
                            }
                            OutlinedButton(
                                onClick = onOpenWallet,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Watch .sol", color = SolanaCyan)
                            }
                        }
                    }
                }
            } else {
                // SPL Token Holdings Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "On-Chain SPL Holdings (${wallet.holdings.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Sync RPC",
                            style = MaterialTheme.typography.labelLarge,
                            color = SolanaCyan,
                            modifier = Modifier
                                .clickable(onClick = onRefreshWallet)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (wallet.holdings.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkSurface)
                                .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp))
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No non-USDC SPL token balances on ${cluster.label}",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Swap USDC into Solana tokens on the Trading Deck to see live holdings here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(wallet.holdings, key = { it.tokenAccountAddress }) { holding ->
                        OnChainHoldingCard(
                            holding = holding,
                            clusterLabel = cluster.label,
                            canSign = wallet.canSignTransactions,
                            onSwapToUsdc = { onSwapHoldingToUsdc(holding.mintAddress) },
                            onOpenMintExplorer = {
                                val url = SolanaDevnetManager.explorerAddressUrl(holding.mintAddress, cluster)
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                        )
                    }
                }

                // On-Chain Transaction History
                item {
                    Text(
                        text = "Confirmed On-Chain History (${wallet.recentTxs.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                if (wallet.recentTxs.isEmpty()) {
                    item {
                        Text(
                            text = "No recent transactions returned by ${cluster.label} RPC for this address.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                } else {
                    items(wallet.recentTxs, key = { it.signature }) { tx ->
                        OnChainTxRow(
                            tx = tx,
                            onOpenExplorer = {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(tx.explorerUrl)))
                                }
                            }
                        )
                    }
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
private fun OnChainHoldingCard(
    holding: OnChainTokenHolding,
    clusterLabel: String,
    canSign: Boolean,
    onSwapToUsdc: () -> Unit,
    onOpenMintExplorer: () -> Unit
) {
    val chColor = if (holding.change24hPct >= 0) PositiveGreen else NegativeRed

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
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (!holding.iconUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = holding.iconUrl,
                        contentDescription = "${holding.symbol} icon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                } else {
                    Icon3DSolanaBadge(size = 34.dp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${holding.symbol} (${holding.name})",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mint: ${holding.mintAddress.take(6)}…${holding.mintAddress.takeLast(4)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolanaCyan,
                        modifier = Modifier.clickable(onClick = onOpenMintExplorer)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.formatUsdc(holding.usdcValue),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = Formatters.formatSignedPct(holding.change24hPct),
                    style = MaterialTheme.typography.labelSmall,
                    color = chColor
                )
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("On-Chain Balance", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                "${Formatters.formatTokenAmount(holding.uiAmount)} ${holding.symbol}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Live CoinGecko Spot", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(
                if (holding.usdcPrice > 0.0) Formatters.formatTokenPrice(holding.usdcPrice) else "Unpriced",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }

        if (canSign) {
            Button(
                onClick = onSwapToUsdc,
                colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("swap_to_usdc_${holding.symbol}")
            ) {
                Text(
                    text = "Sell Holding on $clusterLabel (MWA)",
                    color = DarkCanvas,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun OnChainTxRow(
    tx: OnChainTxItem,
    onOpenExplorer: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurface)
            .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpenExplorer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${tx.signature.take(10)}…${tx.signature.takeLast(8)}",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            val timeStr = tx.blockTimeSec?.let { Formatters.formatTime(it * 1000L) } ?: "Slot #${tx.slot}"
            Text(
                text = "${if (tx.isSuccess) "Confirmed" else "Failed"} • $timeStr",
                style = MaterialTheme.typography.bodySmall,
                color = if (tx.isSuccess) PositiveGreen else NegativeRed
            )
            if (!tx.memo.isNullOrBlank()) {
                Text(
                    text = tx.memo,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }

        Text(
            text = "Explorer ↗",
            style = MaterialTheme.typography.labelLarge,
            color = SolanaCyan
        )
    }
}
