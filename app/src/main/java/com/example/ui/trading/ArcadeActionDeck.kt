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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.ChartTimeframe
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
import com.example.ui.theme.SolanaTeal

/**
 * Lower tactile console deck strictly matching the blue-pen diagram:
 * - Left: Spoked Rotary Timeframe Dial (15s - 1d)
 * - Middle-upper: Buy & Sell hardware buttons with check glyphs
 * - Middle-lower: Small circular Audio toggle + wide Connect/Connected wallet button
 * - Right: Vertical stacked circular Up (↑) and Down (↓) USDC trade-size buttons
 */
@Composable
fun ArcadeActionDeck(
    selectedTimeframe: ChartTimeframe,
    selectedOrderUsdc: Double,
    audioEnabled: Boolean,
    isBottomNavVisible: Boolean,
    walletState: WalletState,
    onSelectTimeframe: (ChartTimeframe) -> Unit,
    onBuyClick: () -> Unit,
    onSellClick: () -> Unit,
    onOrderSizeUp: () -> Unit,
    onOrderSizeDown: () -> Unit,
    onToggleAudio: () -> Unit,
    onWalletButtonClick: () -> Unit,
    onToggleBottomNav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Main upper console row: Rotary Dial (Left) | Buy & Sell (Center) | Up & Down Circles (Right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Rotary Timeframe Dial
            RotaryTimeframeDial(
                selectedTimeframe = selectedTimeframe,
                onTimeframeSelected = onSelectTimeframe,
                dialSize = 104.dp
            )

            // Middle: Buy & Sell side-by-side + small circular Audio toggle tucked below Sell
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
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

                Spacer(modifier = Modifier.height(6.dp))

                // Small circular toggle below Sell (from blue-pen sketch) + active size pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$${Formatters.formatUsdcWhole(selectedOrderUsdc)} USDC",
                        style = RetroTypography.dialTickLabel,
                        color = RetroConsoleInk,
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    val audioInteraction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .testTag("deck_audio_toggle")
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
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
                            .border(2.dp, RetroConsoleInk, CircleShape)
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
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Right: Two stacked circular ↑ and ↓ trade-size step buttons
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
            color = RetroConsoleInk
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .testTag(testTag)
                .fillMaxWidth()
                .height(48.dp)
        ) {
            // Bevel shadow base
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(RetroHardwareButtonBevel)
            )
            // Tactile button top
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset(y = pressOffset)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                        )
                    )
                    .border(2.dp, RetroConsoleInk, RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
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
            .size(50.dp)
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
                modifier = Modifier.size(24.dp)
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
        walletState.isConnected -> "CONNECTED • ${walletState.shortAddress}"
        else -> "CONNECT WALLET"
    }

    Box(
        modifier = Modifier
            .testTag("deck_connect_wallet_button")
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 3.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(RetroHardwareButtonBevel)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                    )
                )
                .border(2.dp, RetroConsoleInk, RoundedCornerShape(10.dp))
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
                modifier = Modifier.padding(horizontal = 12.dp)
            ) {
                Canvas(modifier = Modifier.size(10.dp)) {
                    drawCircle(
                        color = if (walletState.isConnected) PositiveGreen else RetroConsoleInk
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = buttonText,
                    style = RetroTypography.hardwareButtonLabel,
                    color = RetroConsoleInk,
                    textAlign = TextAlign.Center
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
            .width(86.dp)
            .height(48.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 3.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(RetroHardwareButtonBevel)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(10.dp))
                .background(RetroConsoleInk)
                .border(2.dp, RetroConsoleInk, RoundedCornerShape(10.dp))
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
                modifier = Modifier.padding(horizontal = 6.dp)
            ) {
                Icon(
                    imageVector = if (isNavVisible) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                    contentDescription = if (isNavVisible) "Hide bottom navigation" else "Show bottom navigation",
                    tint = RetroHardwareButtonTop,
                    modifier = Modifier.size(18.dp)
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
