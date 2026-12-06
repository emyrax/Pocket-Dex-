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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.domain.model.TradeSide
import com.example.ui.InsufficientBalanceDialogState
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroShellYellow
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Retro pixel-game styled Quest Guard dialog shown when a user attempts to Buy or Sell
 * more than their connected Devnet account balance allows.
 */
@Composable
fun GamifiedInsufficientBalanceDialog(
    state: InsufficientBalanceDialogState,
    onDismiss: () -> Unit,
    onConnectWallet: () -> Unit,
    onApplyMaxOrderUsdc: (Double) -> Unit,
    onApplyMaxSellPct: () -> Unit,
    onOpenWalletAndFaucet: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("insufficient_balance_dialog")
        ) {
            // Hard retro pixel drop shadow
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 4.dp, y = 5.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(RetroConsoleInk)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF121826))
                    .border(2.5.dp, RetroShellYellow, RoundedCornerShape(14.dp))
            ) {
                // Retro Pixel Browser / Console Window Title Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1F2A44), Color(0xFF2B1B2E))
                            )
                        )
                        .border(1.dp, RetroConsoleInk)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(NegativeRed)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "QUEST GUARD // TRADE BLOCKED",
                            style = RetroTypography.lcdMeta,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = RetroShellYellow
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFB7185))
                            .border(1.5.dp, RetroConsoleInk, RoundedCornerShape(6.dp))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close dialog",
                            tint = RetroConsoleInk,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Paired Gamified 3D Pixel Assets
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon3DGameWarningTriangle(size = 44.dp)
                        Icon3DGameLootBag(size = 44.dp)
                    }

                    val titleText = when {
                        !state.isWalletConnected -> "WALLET OFFLINE • 0.00 BALANCE"
                        state.side == TradeSide.BUY -> "NOT ENOUGH USDC TO BUY"
                        else -> "NOT ENOUGH ${state.tokenSymbol} TO SELL"
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (!state.isWalletConnected) {
                            "Your account currently shows $0.00. Connect a funded Devnet wallet before placing a ${state.tokenSymbol} ${state.side.name} trade."
                        } else {
                            "You cannot trade more than what is in your account. Adjust your lot size or fund your Devnet wallet."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    // High-contrast Game Stat Breakdown Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF0B101B))
                            .border(1.5.dp, SolanaCyan.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatRow(
                            label = "ORDER SIZE (${state.side.name})",
                            value = Formatters.formatUsdc(state.requiredAmountUsdc),
                            valueColor = Color.White
                        )
                        StatRow(
                            label = "ACCOUNT ${state.assetLabel}",
                            value = if (state.side == TradeSide.SELL && state.availableTokenAmount > 0.0) {
                                "${Formatters.formatTokenAmount(state.availableTokenAmount)} (${Formatters.formatUsdc(state.availableAmountUsdc)})"
                            } else {
                                Formatters.formatUsdc(state.availableAmountUsdc)
                            },
                            valueColor = if (state.availableAmountUsdc > 0.0) SolanaGold else NegativeRed
                        )
                        StatRow(
                            label = "SHORTFALL",
                            value = Formatters.formatUsdc(state.shortfallUsdc),
                            valueColor = Color(0xFFFF6B6B)
                        )
                    }

                    // Primary Quick-Fix Action Button
                    when {
                        !state.isWalletConnected -> {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onConnectWallet()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dialog_connect_wallet_button")
                            ) {
                                Text(
                                    text = "CONNECT DEVNET WALLET",
                                    color = DarkCanvas,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        state.side == TradeSide.BUY && !state.isBasket && state.availableAmountUsdc >= 1.0 -> {
                            Button(
                                onClick = {
                                    val capped = state.availableAmountUsdc
                                    onDismiss()
                                    onApplyMaxOrderUsdc(capped)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PositiveGreen),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dialog_set_max_lot_button")
                            ) {
                                Text(
                                    text = "SET MAX LOT (${Formatters.formatUsdc(state.availableAmountUsdc)})",
                                    color = DarkCanvas,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        state.side == TradeSide.SELL && state.availableAmountUsdc >= 1.0 -> {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onApplyMaxSellPct()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dialog_set_max_sell_button")
                            ) {
                                Text(
                                    text = "SET SELL 100% HELD",
                                    color = DarkCanvas,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }

                        else -> {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenWalletAndFaucet()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaGold),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("dialog_open_wallet_button")
                            ) {
                                Text(
                                    text = "FUND WALLET / DEVNET FAUCET",
                                    color = DarkCanvas,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("dialog_dismiss_button")
                    ) {
                        Text(
                            text = "BACK TO DECK",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = RetroTypography.lcdMeta,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )
        Text(
            text = value,
            style = RetroTypography.lcdMeta,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Black,
            color = valueColor
        )
    }
}
