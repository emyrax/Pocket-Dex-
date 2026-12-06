package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.SolanaCluster
import com.example.domain.model.WalletState
import com.example.ui.CrossClusterSolHint
import com.example.ui.SolToUsdcSwapState
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private const val SOL_GAS_RESERVE = 0.005

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConvertSolToUsdcSheet(
    swapState: SolToUsdcSwapState,
    walletState: WalletState,
    solPriceUsdc: Double,
    crossClusterSolHint: CrossClusterSolHint?,
    onDismiss: () -> Unit,
    onSolAmountChange: (Double) -> Unit,
    onExecuteSwap: () -> Unit,
    onSwitchCluster: (SolanaCluster) -> Unit,
    onConnectWallet: () -> Unit
) {
    val totalSol = walletState.devnetSolBalance
    val reserve = if (totalSol > 0.015) SOL_GAS_RESERVE else if (totalSol > 0.003) 0.002 else 0.0
    val maxSwappableSol = (totalSol - reserve).coerceAtLeast(0.0)

    var solInputText by remember(swapState.isOpen) {
        mutableStateOf(
            if (swapState.solAmount > 0.0) {
                String.format(Locale.US, "%.4f", swapState.solAmount).trimEnd('0').trimEnd('.')
            } else {
                ""
            }
        )
    }

    LaunchedEffect(swapState.solAmount) {
        val currentParsed = solInputText.toDoubleOrNull() ?: 0.0
        if (kotlin.math.abs(currentParsed - swapState.solAmount) > 0.00015 && swapState.solAmount > 0.0) {
            solInputText = String.format(Locale.US, "%.4f", swapState.solAmount).trimEnd('0').trimEnd('.')
        }
    }

    val parsedSol = solInputText.toDoubleOrNull() ?: swapState.solAmount
    val spotEstUsdc = parsedSol * solPriceUsdc
    val quotedUsdc = swapState.quote?.outUiAmount ?: spotEstUsdc

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("convert_sol_to_usdc_sheet")
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon3DSolanaBadge(size = 28.dp)
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "to",
                        tint = SolanaCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Icon3DUsdcCoin(size = 28.dp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Convert SOL → USDC",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = TextPrimary
                        )
                        Text(
                            text = "Jupiter v6 • Seeker Seed Vault / MWA",
                            style = MaterialTheme.typography.labelSmall,
                            color = SolanaTeal
                        )
                    }
                }
                Text(
                    text = walletState.cluster.label.uppercase(),
                    style = RetroTypography.lcdMeta,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = DarkCanvas,
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            if (walletState.cluster == SolanaCluster.MAINNET_BETA) SolanaTeal else SolanaGold
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Wallet SOL & USDC Balance Summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("WALLET SOL", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = "${String.format(Locale.US, "%.4f", totalSol)} SOL",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = SolanaTeal
                    )
                    if (solPriceUsdc > 0.0) {
                        Text(
                            text = "≈ ${Formatters.formatUsdc(totalSol * solPriceUsdc)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("CURRENT USDC", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        text = Formatters.formatUsdc(walletState.usdcBalance),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = SolanaGold
                    )
                    Text(
                        text = walletState.shortAddress,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            // Cross-cluster hint if user's SOL is on the other network
            if (crossClusterSolHint != null && crossClusterSolHint.solBalance > 0.001) {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${String.format(Locale.US, "%.4f", crossClusterSolHint.solBalance)} SOL found on ${crossClusterSolHint.cluster.label}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SolanaCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Switch network to use your ${crossClusterSolHint.cluster.label} balance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSwitchCluster(crossClusterSolHint.cluster) },
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = "Switch",
                            color = DarkCanvas,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Devnet notice: Jupiter live SOL->USDC swaps require Mainnet-Beta
            if (walletState.cluster == SolanaCluster.DEVNET) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SolanaGold.copy(alpha = 0.12f))
                        .border(1.dp, SolanaGold.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Mainnet Required for Live SOL → USDC Swaps",
                        style = MaterialTheme.typography.labelLarge,
                        color = SolanaGold,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Jupiter DEX liquidity pools settle on Solana Mainnet-Beta. Switch to Mainnet to convert your mobile SOL into real USDC via your Seeker wallet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary
                    )
                    Button(
                        onClick = { onSwitchCluster(SolanaCluster.MAINNET_BETA) },
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("switch_to_mainnet_for_swap_button")
                    ) {
                        Text(
                            text = "SWITCH TO SOLANA MAINNET",
                            color = DarkCanvas,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Quick SOL % chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(25 to "25%", 50 to "50%", 75 to "75%", 100 to "MAX").forEach { (pct, label) ->
                    val targetSol = (maxSwappableSol * (pct / 100.0))
                    val selected = parsedSol > 0.0 && kotlin.math.abs(parsedSol - targetSol) < 0.0005
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) SolanaTeal else DarkSurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) SolanaTeal else DarkCardBorder,
                                RoundedCornerShape(9.dp)
                            )
                            .clickable(enabled = maxSwappableSol > 0.0005) {
                                val rounded = (targetSol * 10_000.0).toLong() / 10_000.0
                                solInputText = String.format(Locale.US, "%.4f", rounded).trimEnd('0').trimEnd('.')
                                onSolAmountChange(rounded)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = if (selected) DarkCanvas else TextPrimary
                        )
                    }
                }
            }

            // Custom SOL input
            OutlinedTextField(
                value = solInputText,
                onValueChange = { next ->
                    if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d{0,4}$"))) {
                        solInputText = next
                        next.toDoubleOrNull()?.let { amt ->
                            if (amt > 0.0) onSolAmountChange(amt)
                        }
                    }
                },
                label = { Text("SOL Amount to Convert (keeps $reserve SOL for fees)") },
                placeholder = { Text("0.10", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SolanaTeal,
                    unfocusedBorderColor = DarkCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("convert_sol_amount_input")
            )

            // Live Jupiter Quote Output Preview Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0A1D2B), Color(0xFF10241A))
                        )
                    )
                    .border(1.5.dp, SolanaCyan.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ESTIMATED USDC OUTPUT",
                        style = RetroTypography.lcdMeta,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                    if (swapState.isQuoting) {
                        CircularProgressIndicator(
                            color = SolanaCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (quotedUsdc > 0.0) Formatters.formatUsdc(quotedUsdc) else "$0.00",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = PositiveGreen
                    )
                    Text(
                        text = swapState.quote?.routeLabel ?: if (solPriceUsdc > 0.0) "Spot Estimate" else "Enter SOL amount",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolanaCyan,
                        fontWeight = FontWeight.Bold
                    )
                }

                swapState.quote?.let { q ->
                    Text(
                        text = "Jupiter Quote • Slippage ${(q.slippageBps / 100.0)}% • Impact ${String.format(Locale.US, "%.2f", q.priceImpactPct)}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            swapState.errorMessage?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = NegativeRed
                )
            }

            // Primary Action CTA
            when {
                !walletState.canSignTransactions -> {
                    Button(
                        onClick = onConnectWallet,
                        colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("convert_connect_wallet_button")
                    ) {
                        Text(
                            text = "CONNECT SEEKER / MWA WALLET",
                            color = RetroConsoleInk,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                walletState.cluster == SolanaCluster.DEVNET -> {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Close", color = TextPrimary)
                    }
                }

                else -> {
                    val canExecute = !swapState.isExecuting &&
                        !walletState.isBusy &&
                        parsedSol > 0.0005 &&
                        parsedSol <= (totalSol - 0.001)
                    Button(
                        onClick = onExecuteSwap,
                        enabled = canExecute,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PositiveGreen,
                            disabledContainerColor = DarkSurfaceElevated
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("execute_sol_to_usdc_button")
                    ) {
                        if (swapState.isExecuting || walletState.isBusy) {
                            CircularProgressIndicator(
                                color = RetroConsoleInk,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OPENING SEEKER WALLET…",
                                color = RetroConsoleInk,
                                fontWeight = FontWeight.Black
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Swap SOL to USDC",
                                tint = RetroConsoleInk,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (totalSol <= 0.002) {
                                    "INSUFFICIENT SOL ON MAINNET"
                                } else {
                                    "CONVERT ${String.format(Locale.US, "%.3f", parsedSol)} SOL → USDC"
                                },
                                color = if (canExecute) RetroConsoleInk else TextMuted,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
