package com.example.ui.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.PocketDexUiState
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.components.Icon3DUsdcCoin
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
    onDisconnectWallet: () -> Unit,
    onRefreshBalance: () -> Unit,
    onRequestDevnetAirdrop: () -> Unit,
    onDepositPaperUsdc: () -> Unit,
    onSaveProxyUrl: (String) -> Unit,
    onResetPaperAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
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
            Column {
                Text(
                    text = "Wallet & Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Solana Devnet MWA / Seeker Connect & CoinGecko Proxy",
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
            // MWA / Seeker Wallet Card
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
                                text = if (uiState.walletState.isConnected) "Solana Devnet Connected" else "No Wallet Connected",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (uiState.walletState.isConnected) PositiveGreen else TextPrimary
                            )
                            Text(
                                text = uiState.walletState.publicKeyBase58 ?: "Connect Phantom, Solflare, or Seeker Seed Vault",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (uiState.walletState.isConnected) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceElevated)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Devnet SOL Balance", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(
                                text = String.format("%.4f SOL", uiState.walletState.devnetSolBalance),
                                style = MaterialTheme.typography.titleMedium,
                                color = SolanaTeal
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRefreshBalance,
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Refresh SOL", color = SolanaCyan)
                            }
                            Button(
                                onClick = onRequestDevnetAirdrop,
                                enabled = !uiState.walletState.isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("1 SOL Airdrop", color = DarkCanvas)
                            }
                        }

                        OutlinedButton(
                            onClick = onDisconnectWallet,
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("Disconnect MWA Session", color = NegativeRed)
                        }
                    } else {
                        Button(
                            onClick = onConnectWallet,
                            enabled = !uiState.walletState.isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("wallet_connect_mwa_button")
                        ) {
                            Text(
                                text = if (uiState.walletState.isBusy) "Opening Wallet…" else "Connect with MWA / Seeker",
                                color = DarkCanvas,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    uiState.walletState.statusMessage?.let { status ->
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            }

            // Paper USDC Faucet & Reset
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
                        Icon3DUsdcCoin(size = 28.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Paper Trading Vault",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    Button(
                        onClick = onDepositPaperUsdc,
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Deposit +2,500 Paper USDC", color = DarkCanvas)
                    }

                    OutlinedButton(
                        onClick = onResetPaperAccount,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Reset Paper Portfolio (10,000 USDC)", color = NegativeRed)
                    }
                }
            }

            // CoinGecko Proxy Configuration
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
                        text = "CoinGecko Market Proxy (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Leave blank to use live public CoinGecko & GeckoTerminal APIs directly, or enter your Express/Vercel proxy base URL (/api/categories, /api/prices, /api/pools).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    OutlinedTextField(
                        value = proxyInput,
                        onValueChange = { proxyInput = it },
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
                        onClick = { onSaveProxyUrl(proxyInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Save & Refresh Market Feed", color = DarkCanvas)
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
