package com.example.ui.trading

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.RiskConfig
import com.example.domain.model.WalletState
import com.example.ui.components.Formatters
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroDialBody
import com.example.ui.theme.RetroDialRim
import com.example.ui.theme.RetroHardwareButtonBevel
import com.example.ui.theme.RetroHardwareButtonFace
import com.example.ui.theme.RetroHardwareButtonTop
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import kotlin.math.roundToInt

/**
 * Compact lower tactile console deck sized to fit cleanly below the 70%+ graph display
 * with minimal wasted vertical padding beneath CONNECT WALLET.
 */
@Composable
fun ArcadeActionDeck(
    selectedTimeframe: ChartTimeframe,
    selectedOrderUsdc: Double,
    sellPercentOverride: Double? = null,
    audioEnabled: Boolean,
    isBottomNavVisible: Boolean,
    walletState: WalletState,
    riskConfig: RiskConfig = RiskConfig(),
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit,
    onOrderSizeUp: () -> Unit,
    onOrderSizeDown: () -> Unit,
    onOpenSizeSheet: () -> Unit = {},
    onToggleAudio: () -> Unit,
    onOpenRiskSheet: () -> Unit = {},
    onWalletButtonClick: () -> Unit,
    onToggleBottomNav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper hardware row: Rotary Dial (Left) | Buy, Sell, Visual SL/TP & Trade Size (Center) | Up/Down Steppers (Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            RotaryTimeframeDial(
                selectedTimeframe = selectedTimeframe,
                onTimeframeSelected = onSelectTimeframe,
                dialSize = 68.dp
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally)
                ) {
                    HardwareActionButton(
                        label = "Buy",
                        accentColor = PositiveGreen,
                        testTag = "buy_button",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onBuyClick()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    HardwareActionButton(
                        label = "Sell",
                        accentColor = NegativeRed,
                        testTag = "sell_button",
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSellClick()
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Prominent Visual Row: Tappable Trade Size / Sell % + Larger Visual SL / TP Risk Switch + Audio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tappable Trade Size & Sell % Hardware Button
                    val sizeInteraction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(0.88f)
                            .testTag("order_size_button")
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                                )
                            )
                            .border(2.dp, RetroConsoleInk, RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = sizeInteraction,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenSizeSheet()
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$${Formatters.formatUsdcWhole(selectedOrderUsdc)}",
                            style = RetroTypography.dialTickLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = RetroConsoleInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = sellPercentOverride?.let { "SELL ${it.roundToInt()}%" } ?: "SIZE / %",
                            style = RetroTypography.lcdMeta,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (sellPercentOverride != null) NegativeRed else Color(0xFF334155),
                            maxLines = 1
                        )
                    }

                    // Enlarged, High-Visibility Visual SL / TP Risk Management Button
                    val riskInteraction = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1.38f)
                            .testTag("risk_management_button")
                            .minimumInteractiveComponentSize()
                            .height(42.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (riskConfig.enabled) RetroConsoleInk else Color(0xFF1A1E28)
                            )
                            .border(
                                width = 2.dp,
                                color = if (riskConfig.enabled) SolanaGold else RetroConsoleInk,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable(
                                interactionSource = riskInteraction,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenRiskSheet()
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Configure Stop Loss and Take Profit",
                                tint = if (riskConfig.enabled) SolanaGold else Color(0xFFFBBF24),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (riskConfig.enabled) "RISK ARMED" else "SET SL / TP",
                                style = RetroTypography.dialTickLabel,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (riskConfig.enabled) SolanaGold else Color.White,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        // Visual SL (Red) vs TP (Green) distance bar inside button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(NegativeRed.copy(alpha = if (riskConfig.enabled) 0.90f else 0.35f))
                                    .padding(horizontal = 2.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "SL-${riskConfig.stopLossPct.roundToInt()}%",
                                    style = RetroTypography.lcdMeta,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(PositiveGreen.copy(alpha = if (riskConfig.enabled) 0.90f else 0.35f))
                                    .padding(horizontal = 2.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "TP+${riskConfig.takeProfitPct.roundToInt()}%",
                                    style = RetroTypography.lcdMeta,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = RetroConsoleInk,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    val audioInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .testTag("deck_audio_toggle")
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = if (audioEnabled) {
                                        listOf(RetroDialRim, RetroDialBody)
                                    } else {
                                        listOf(Color(0xFF4B5563), Color(0xFF1F2937))
                                    }
                                )
                            )
                            .border(1.5.dp, RetroConsoleInk, CircleShape)
                            .clickable(
                                interactionSource = audioInteraction,
                                indication = null
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onToggleAudio()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (audioEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = if (audioEnabled) "Mute deck audio" else "Unmute deck audio",
                            tint = if (audioEnabled) SolanaTeal else Color(0xFF9CA3AF),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Right: Two compact stacked circular ↑ and ↓ trade-size step buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                CircularDirectionButton(
                    icon = Icons.Default.ArrowUpward,
                    contentDescription = "Increase USDC trade size",
                    testTag = "size_up_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOrderSizeUp()
                    }
                )
                CircularDirectionButton(
                    icon = Icons.Default.ArrowDownward,
                    contentDescription = "Decrease USDC trade size",
                    testTag = "size_down_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOrderSizeDown()
                    }
                )
            }
        }

        // Bottom row: Hide/Show Bottom Nav button + wide Connect / Connected Wallet button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 1.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isBottomNavVisible) {
                NavVisibilityHardwareButton(
                    isNavVisible = true,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleBottomNav()
                    }
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                WalletHardwareButton(
                    walletState = walletState,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onWalletButtonClick()
                    }
                )
            }
        }
    }
}

@Composable
private fun HardwareActionButton(
    label: String,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "btn_press")

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label.uppercase(),
            style = RetroTypography.hardwareButtonLabel,
            fontSize = 11.sp,
            color = RetroConsoleInk
        )
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .testTag(testTag)
                .minimumInteractiveComponentSize()
                .fillMaxWidth()
                .height(38.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 2.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(RetroHardwareButtonBevel)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = pressOffset)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                        )
                    )
                    .border(2.dp, RetroConsoleInk, RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}

@Composable
private fun CircularDirectionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "dir_press")

    Box(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .size(38.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().offset(y = 2.dp)) {
            drawCircle(color = RetroHardwareButtonBevel)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                    )
                )
                .border(2.dp, RetroConsoleInk, CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = RetroConsoleInk,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun WalletHardwareButton(
    walletState: WalletState,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "wallet_press")

    val buttonText = when {
        walletState.isBusy -> "CONNECTING…"
        walletState.isConnected && walletState.isReadOnly -> "WATCHING • ${walletState.shortAddress}"
        walletState.isConnected -> "CONNECTED • ${walletState.shortAddress}"
        else -> "CONNECT WALLET"
    }

    Box(
        modifier = Modifier
            .testTag("deck_connect_wallet_button")
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .height(38.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(RetroHardwareButtonBevel)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                    )
                )
                .border(2.dp, RetroConsoleInk, RoundedCornerShape(8.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            ) {
                Canvas(modifier = Modifier.size(9.dp)) {
                    drawCircle(
                        color = if (walletState.isConnected) PositiveGreen else RetroConsoleInk
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonText,
                    style = RetroTypography.hardwareButtonLabel,
                    fontSize = 11.5.sp,
                    color = RetroConsoleInk,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NavVisibilityHardwareButton(
    isNavVisible: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "nav_vis_press")

    Box(
        modifier = Modifier
            .testTag(if (isNavVisible) "hide_bottom_nav_button" else "show_bottom_nav_inline_button")
            .minimumInteractiveComponentSize()
            .width(76.dp)
            .height(38.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 2.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(RetroHardwareButtonBevel)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(8.dp))
                .background(RetroConsoleInk)
                .border(2.dp, RetroConsoleInk, RoundedCornerShape(8.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Icon(
                    imageVector = if (isNavVisible) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = if (isNavVisible) "Hide bottom navigation" else "Show bottom navigation",
                    tint = RetroHardwareButtonTop,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = if (isNavVisible) "HIDE" else "NAV",
                    style = RetroTypography.dialTickLabel,
                    color = RetroHardwareButtonTop
                )
            }
        }
    }
}
