package com.example.ui.ranks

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.solana.SolanaDevnetManager
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.LeaderboardPeriod
import com.example.domain.model.Milestone
import com.example.ui.PocketDexUiState
import com.example.ui.components.CoinGeckoAttributionBadge
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DTrophy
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
fun RanksScreen(
    uiState: PocketDexUiState,
    onClaimMilestone: (Milestone) -> Unit,
    onSelectLeaderboardPeriod: (LeaderboardPeriod) -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSegment by remember { mutableIntStateOf(0) } // 0 = Live DEX Flow, 1 = Milestones
    val context = LocalContext.current
    val activeSymbol = uiState.activeToken?.symbol ?: "Pool"

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .testTag("ranks_screen")
    ) {
        ModernTopBar(
            title = "On-Chain Tape & Badges",
            subtitle = "Real $activeSymbol DEX traders & verified Memo attestations",
            walletState = uiState.walletState,
            onWalletClick = onOpenWallet
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(DarkSurface)
                .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp))
                .padding(4.dp)
        ) {
            listOf("On-Chain Flow", "Milestones").forEachIndexed { idx, label ->
                val active = selectedSegment == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SolanaCyan else DarkSurface)
                        .clickable { selectedSegment = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) DarkCanvas else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (selectedSegment == 0) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LeaderboardPeriod.entries.forEach { period ->
                        val active = uiState.leaderboardPeriod == period
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (active) SolanaGold else DarkSurfaceElevated)
                                .border(
                                    1.dp,
                                    if (active) SolanaGold else DarkCardBorder,
                                    RoundedCornerShape(99.dp)
                                )
                                .clickable { onSelectLeaderboardPeriod(period) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = period.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) DarkCanvas else TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    CoinGeckoAttributionBadge(includeGeckoTerminal = true)
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.leaderboardEntries.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(DarkSurface)
                                    .border(1.dp, DarkCardBorder, RoundedCornerShape(16.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Fetching live on-chain Solana swaps for $activeSymbol from GeckoTerminal…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(uiState.leaderboardEntries, key = { "${it.rank}_${it.lastTxHash}_${it.walletFull}" }) { entry ->
                            LeaderboardRowCard(
                                entry = entry,
                                onOpenExplorer = {
                                    if (entry.lastTxExplorerUrl.isNotBlank()) {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(entry.lastTxExplorerUrl))
                                            )
                                        }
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
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.milestones, key = { it.id }) { milestone ->
                    MilestoneCard(
                        milestone = milestone,
                        isWalletBusy = uiState.walletState.isBusy,
                        onClaimClick = { onClaimMilestone(milestone) },
                        onOpenExplorer = { sig ->
                            val url = SolanaDevnetManager.explorerTxUrl(sig, uiState.walletState.cluster)
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        }
                    )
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
}

@Composable
private fun MilestoneCard(
    milestone: Milestone,
    isWalletBusy: Boolean,
    onClaimClick: () -> Unit,
    onOpenExplorer: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DarkSurface)
            .border(
                1.dp,
                when {
                    milestone.isClaimed -> PositiveGreen.copy(alpha = 0.5f)
                    milestone.isUnlocked -> SolanaGold.copy(alpha = 0.7f)
                    else -> DarkCardBorder
                },
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon3DTrophy(selected = milestone.isUnlocked, size = 34.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = milestone.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = milestone.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MEMO",
                style = MaterialTheme.typography.labelMedium,
                color = SolanaTeal,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkSurfaceElevated)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        LinearProgressIndicator(
            progress = { milestone.progressFraction },
            color = if (milestone.isUnlocked) PositiveGreen else SolanaCyan,
            trackColor = DarkSurfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(99.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${String.format("%.1f", milestone.currentValue)} / ${String.format("%.1f", milestone.targetValue)} ${milestone.unitLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )

            when {
                milestone.isClaimed && milestone.claimTxSignature != null -> {
                    OutlinedButton(
                        onClick = { onOpenExplorer(milestone.claimTxSignature) },
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text("Attested • Explorer", color = PositiveGreen, style = MaterialTheme.typography.labelMedium)
                    }
                }
                milestone.isUnlocked -> {
                    Button(
                        onClick = onClaimClick,
                        enabled = !isWalletBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("claim_milestone_${milestone.id}")
                    ) {
                        Text(
                            text = if (isWalletBusy) "Signing…" else "Attest On-Chain",
                            color = DarkCanvas,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
                else -> {
                    Text(
                        text = "Locked",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRowCard(
    entry: LeaderboardEntry,
    onOpenExplorer: () -> Unit
) {
    val flowColor = if (entry.netFlowUsd >= 0) PositiveGreen else NegativeRed
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (entry.isCurrentUser) DarkSurfaceElevated else DarkSurface)
            .border(
                width = if (entry.isCurrentUser) 1.5.dp else 1.dp,
                color = if (entry.isCurrentUser) SolanaCyan else DarkCardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onOpenExplorer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        when (entry.rank) {
                            1 -> SolanaGold.copy(alpha = 0.2f)
                            2 -> SolanaCyan.copy(alpha = 0.2f)
                            else -> DarkSurfaceElevated
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "#${entry.rank}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (entry.rank == 1) SolanaGold else TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = entry.handle,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (entry.isCurrentUser) SolanaCyan else TextPrimary
                )
                Text(
                    text = "${entry.buyCount}B / ${entry.sellCount}S • ${entry.tradeCount} txs • Explorer ↗",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = Formatters.formatCompactUsd(entry.volumeUsd),
                style = MaterialTheme.typography.titleSmall,
                color = SolanaGold,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Flow ${Formatters.formatSignedUsdc(entry.netFlowUsd)}",
                style = MaterialTheme.typography.labelSmall,
                color = flowColor
            )
        }
    }
}
