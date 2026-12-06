package com.example.ui.wallet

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.solana.SolanaDevnetManager
import com.example.domain.model.SolanaCluster
import com.example.ui.PocketDexUiState
import com.example.ui.components.CoinGeckoAttributionBadge
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.components.PocketDexMascotLogo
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
fun WalletScreen(
    uiState: PocketDexUiState,
    onBack: () -> Unit,
    onConnectWallet: () -> Unit,
    onConnectWatchWallet: (String) -> Unit,
    onDisconnectWallet: () -> Unit,
    onSwitchCluster: (SolanaCluster) -> Unit,
    onRefreshBalance: () -> Unit,
    onRequestDevnetAirdrop: () -> Unit,
    onSaveEndpoints: (rpcUrl: String, proxyUrl: String) -> Unit,
    onOpenConvertSolToUsdc: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wallet = uiState.walletState
    var watchAddressInput by remember { mutableStateOf("") }
    var rpcInput by remember(uiState.snapshot.customRpcUrl) {
        mutableStateOf(uiState.snapshot.customRpcUrl)
    }
    var proxyInput by remember(uiState.snapshot.proxyBaseUrl) {
        mutableStateOf(uiState.snapshot.proxyBaseUrl)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("wallet_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            PocketDexMascotLogo(size = 38.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "Smart Wallet & Contracts",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "MWA 2.1 / Seeker Connect, SNS & Solana Programs",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Solana Network Cluster Switcher (Mainnet-Beta / Devnet)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Solana Network Cluster",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = wallet.cluster.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = DarkCanvas,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (wallet.cluster == SolanaCluster.MAINNET_BETA) SolanaTeal else SolanaGold
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SolanaCluster.entries.forEach { targetCluster ->
                            val selected = wallet.cluster == targetCluster
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (selected) SolanaCyan.copy(alpha = 0.16f) else DarkSurfaceElevated
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) SolanaCyan else DarkCardBorder,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSwitchCluster(targetCluster) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = targetCluster.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) SolanaCyan else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (targetCluster == SolanaCluster.MAINNET_BETA) {
                                            "Real SOL & Jupiter"
                                        } else {
                                            "Faucet & Memo Test"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    uiState.crossClusterSolHint?.let { hint ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SolanaCyan.copy(alpha = 0.14f))
                                .border(1.dp, SolanaCyan, RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${String.format(java.util.Locale.US, "%.4f", hint.solBalance)} SOL found on ${hint.cluster.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SolanaCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onSwitchCluster(hint.cluster) },
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Switch", color = DarkCanvas, fontWeight = FontWeight.Black)
                            }
                        }
                    }

                    Text(
                        text = wallet.walletAvailabilityLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = SolanaTeal
                    )
                }
            }

            // Smart Wallet MWA / Seeker Connection Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon3DSolanaBadge(size = 34.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    wallet.canSignTransactions -> "${wallet.walletName ?: "Smart Wallet"} (${wallet.cluster.label})"
                                    wallet.isConnected -> "Watching ${wallet.walletName ?: "Address"}"
                                    else -> "No Smart Wallet Connected"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = if (wallet.isConnected) PositiveGreen else TextPrimary
                            )
                            Text(
                                text = wallet.publicKeyBase58
                                    ?: "Connect Phantom, Solflare, Backpack, or Seeker Seed Vault",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (wallet.isConnected) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceElevated)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${wallet.cluster.label} SOL", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text(
                                    text = String.format("%.4f SOL", wallet.devnetSolBalance),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SolanaTeal
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("SPL USDC", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                Text(
                                    text = Formatters.formatUsdc(wallet.usdcBalance),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SolanaGold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRefreshBalance,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Sync RPC", color = SolanaCyan)
                            }
                            if (wallet.cluster == SolanaCluster.DEVNET) {
                                Button(
                                    onClick = onRequestDevnetAirdrop,
                                    enabled = !wallet.isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("1 SOL Airdrop", color = DarkCanvas)
                                }
                            } else if (wallet.publicKeyBase58 != null) {
                                Button(
                                    onClick = {
                                        val url = SolanaDevnetManager.explorerAddressUrl(
                                            wallet.publicKeyBase58,
                                            wallet.cluster
                                        )
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Explorer ↗", color = DarkCanvas)
                                }
                            }
                        }

                        if (wallet.canSignTransactions && wallet.devnetSolBalance >= 0.005) {
                            Button(
                                onClick = onOpenConvertSolToUsdc,
                                colors = ButtonDefaults.buttonColors(containerColor = PositiveGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("wallet_convert_sol_to_usdc_button")
                            ) {
                                Text(
                                    text = "Convert SOL → USDC (Jupiter MWA)",
                                    color = DarkCanvas,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onDisconnectWallet,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Disconnect Wallet", color = NegativeRed)
                        }
                    }

                    if (!wallet.canSignTransactions) {
                        Button(
                            onClick = onConnectWallet,
                            enabled = !wallet.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("wallet_connect_mwa_button")
                        ) {
                            Text(
                                text = if (wallet.isBusy) "Opening MWA Wallet…" else "Authorize MWA / Seeker Wallet",
                                color = DarkCanvas,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    wallet.statusMessage?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Solana Seeker Hardware (SGT) & SKR Ecosystem Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("seeker_hardware_card")
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(
                            1.dp,
                            if (wallet.hasSeekerGenesisToken) SolanaTeal.copy(alpha = 0.65f) else DarkCardBorder,
                            RoundedCornerShape(18.dp)
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Solana Seeker & SKR Hardware",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = if (wallet.hasSeekerGenesisToken) "SGT VERIFIED" else if (wallet.isConnected) "STANDARD" else "UNCHECKED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (wallet.hasSeekerGenesisToken) SolanaTeal else TextMuted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkSurfaceElevated)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceElevated)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Seeker Genesis Token (Token-2022)",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = when {
                                    wallet.hasSeekerGenesisToken && wallet.seekerGenesisMint != null ->
                                        "Mint ${wallet.seekerGenesisMint.take(6)}…${wallet.seekerGenesisMint.takeLast(4)} • Verified"
                                    wallet.isConnected ->
                                        "No SGT member NFT in connected wallet"
                                    else ->
                                        "Connect wallet to verify Token-2022 Group"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (wallet.hasSeekerGenesisToken) PositiveGreen else TextMuted
                            )
                        }
                        Text(
                            text = "Group ↗",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolanaCyan,
                            modifier = Modifier
                                .clickable {
                                    val url = SolanaDevnetManager.explorerAddressUrl(
                                        SolanaDevnetManager.SEEKER_GENESIS_GROUP_ADDRESS,
                                        SolanaCluster.MAINNET_BETA
                                    )
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                }
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceElevated)
                            .clickable {
                                val url = SolanaDevnetManager.explorerAddressUrl(
                                    SolanaDevnetManager.SKR_MINT_ADDRESS,
                                    SolanaCluster.MAINNET_BETA
                                )
                                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                            }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SKR Ecosystem Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = if (wallet.isConnected) {
                                    "${Formatters.formatTokenAmount(wallet.skrBalance)} SKR"
                                } else {
                                    "Connect wallet to inspect SKR"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = SolanaGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "SKR Mint ↗",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolanaCyan
                        )
                    }

                    Text(
                        text = "dApp Store Ready: Hardware Seed Vault MWA 2.1.1 signing, zero bundled API secrets, and real-time SGT ownership attestation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Watch Any Solana Smart Wallet / .sol Domain (Bonfida SNS)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Inspect Smart Wallet or .sol Domain",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Resolve any Bonfida .sol name or Base58 Squads/Phantom public key to load real on-chain SOL, SPL USDC, token holdings, and transactions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = watchAddressInput,
                        onValueChange = { watchAddressInput = it },
                        placeholder = { Text("toly.sol or Solana public key", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceElevated,
                            unfocusedContainerColor = DarkSurfaceElevated,
                            focusedBorderColor = SolanaCyan,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onConnectWatchWallet(watchAddressInput) },
                        enabled = !wallet.isBusy,
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Load Live On-Chain Wallet", color = DarkCanvas)
                    }
                }
            }

            // Deployed Smart Contract Programs Registry
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Active Solana Smart Contract Programs",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    SolanaDevnetManager.DEPLOYED_SMART_CONTRACTS.forEach { prog ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceElevated)
                                .clickable {
                                    val url = SolanaDevnetManager.explorerAddressUrl(prog.programId, wallet.cluster)
                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prog.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = prog.role,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${prog.programId.take(8)}…${prog.programId.takeLast(6)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SolanaCyan
                                )
                            }
                            Text("Explorer ↗", style = MaterialTheme.typography.labelSmall, color = SolanaTeal)
                        }
                    }
                }
            }

            // RPC & CoinGecko Proxy Settings
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(DarkSurface)
                        .border(1.dp, DarkCardBorder, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Solana RPC & CoinGecko Proxy",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    OutlinedTextField(
                        value = rpcInput,
                        onValueChange = { rpcInput = it },
                        label = { Text("Custom Solana RPC URL (optional)") },
                        placeholder = { Text(wallet.cluster.defaultRpcUrl, color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceElevated,
                            unfocusedContainerColor = DarkSurfaceElevated,
                            focusedBorderColor = SolanaCyan,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = proxyInput,
                        onValueChange = { proxyInput = it },
                        label = { Text("CoinGecko Proxy URL (optional)") },
                        placeholder = { Text("https://your-proxy.vercel.app", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceElevated,
                            unfocusedContainerColor = DarkSurfaceElevated,
                            focusedBorderColor = SolanaCyan,
                            unfocusedBorderColor = DarkCardBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onSaveEndpoints(rpcInput, proxyInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Save & Sync Live Data", color = DarkCanvas)
                    }

                    CoinGeckoAttributionBadge(includeGeckoTerminal = true)
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
