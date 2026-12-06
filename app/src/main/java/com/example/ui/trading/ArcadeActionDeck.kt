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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.RiskConfig
import com.example.domain.model.WalletState
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DGameBuyBoost
import com.example.ui.components.Icon3DGameMagicSpark
import com.example.ui.components.Icon3DGameSellDebuff
import com.example.ui.components.Icon3DGameWarningTriangle
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroDialBody
import com.example.ui.theme.RetroDialRim
import com.example.ui.theme.RetroHardwareButtonBevel
import com.example.ui.theme.RetroHardwareButtonFace
import com.example.ui.theme.RetroHardwareButtonTop
import com.example.ui.theme.RetroTypography
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaTeal
import kotlin.math.roundToInt

/**
 * Tactile Real-Game Handheld Console Deck below the 70%+ graph display:
 * - Left: Larger 3D Arcade Joystick (15s - 1d)
 * - Center: 2x2 Real-Game 4-Button Quad Pad (BUY, SELL, LOCK ALERT, SL / TP) with 3D pixel-game icons
 * - Right: Lot Size Steppers (▲ / LOT / ▼) + Audio SFX toggle
 * - Bottom: HIDE NAV + CONNECT DEVNET WALLET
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
    onOpenLockscreenAlerts: () -> Unit = {},
    onWalletButtonClick: () -> Unit,
    onToggleBottomNav: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper Hardware Row: 3D Joystick | 2x2 Real-Game 4-Button Grid | Lot & Audio Strip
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
                dialSize = 80.dp
            )

            // Recessed Pixel-Game Controller Tray holding the 4 primary game action buttons in a 2x2 grid
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 5.dp)
            ) {
                // Dark pixel drop-shadow offset behind the 4-button game frame
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 2.dp, y = 3.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(RetroConsoleInk)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF0F172A))
                        .border(2.5.dp, RetroConsoleInk, RoundedCornerShape(12.dp))
                        .padding(5.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Row 1: BUY UP (Green 3D Pixel Boost) | SELL DOWN (Red 3D Pixel Debuff)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        RealGameTileButton(
                            label = "BUY UP",
                            topColor = Color(0xFF22C55E),
                            bottomColor = Color(0xFF15803D),
                            bevelColor = Color(0xFF052E16),
                            rimColor = Color(0xFF86EFAC),
                            labelColor = Color.White,
                            testTag = "buy_button",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onBuyClick()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon3DGameBuyBoost(size = 21.dp)
                        }

                        RealGameTileButton(
                            label = "SELL DOWN",
                            topColor = Color(0xFFEF4444),
                            bottomColor = Color(0xFFB91C1C),
                            bevelColor = Color(0xFF450A0A),
                            rimColor = Color(0xFFFCA5A5),
                            labelColor = Color.White,
                            testTag = "sell_button",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSellClick()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon3DGameSellDebuff(size = 21.dp)
                        }
                    }

                    // Row 2: PRICE ALERTS (Red Warning Triangle !) | RISK SL/TP (Gold Magic Spark)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        RealGameTileButton(
                            label = "PRICE ALERTS",
                            topColor = Color(0xFFDC2626),
                            bottomColor = Color(0xFF7F1D1D),
                            bevelColor = Color(0xFF450A0A),
                            rimColor = Color(0xFFFBBF24),
                            labelColor = Color.White,
                            testTag = "lockscreen_alert_button",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onOpenLockscreenAlerts()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon3DGameWarningTriangle(size = 21.dp)
                        }

                        RealGameTileButton(
                            label = if (riskConfig.enabled) "RISK SL/TP" else "SET RISK",
                            topColor = Color(0xFF1E293B),
                            bottomColor = Color(0xFF0F172A),
                            bevelColor = RetroConsoleInk,
                            rimColor = if (riskConfig.enabled) SolanaGold else SolanaCyan,
                            labelColor = if (riskConfig.enabled) SolanaGold else Color.White,
                            testTag = "risk_management_button",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenRiskSheet()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon3DGameMagicSpark(size = 21.dp)
                        }
                    }
                }
            }

            // Right: Tactile Trade Size Steppers (▲ / SIZE / ▼) + Audio SFX toggle
            Column(
                modifier = Modifier.width(52.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CircularDirectionButton(
                    icon = Icons.Default.ArrowUpward,
                    contentDescription = "Increase USDC lot size",
                    testTag = "size_up_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOrderSizeUp()
                    }
                )

                val sizeInteraction = remember { MutableInteractionSource() }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("order_size_button")
                        .minimumInteractiveComponentSize()
                        .height(30.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(RetroHardwareButtonTop, RetroHardwareButtonFace)
                            )
                        )
                        .border(2.dp, RetroConsoleInk, RoundedCornerShape(7.dp))
                        .clickable(
                            interactionSource = sizeInteraction,
                            indication = null
                        ) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenSizeSheet()
                        }
                        .padding(horizontal = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$${Formatters.formatUsdcWhole(selectedOrderUsdc)}",
                        style = RetroTypography.dialTickLabel,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = RetroConsoleInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sellPercentOverride?.let { "SELL ${it.roundToInt()}%" } ?: "SIZE",
                        style = RetroTypography.lcdMeta,
                        fontSize = 6.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (sellPercentOverride != null) NegativeRed else Color(0xFF1E293B),
                        maxLines = 1
                    )
                }

                CircularDirectionButton(
                    icon = Icons.Default.ArrowDownward,
                    contentDescription = "Decrease USDC lot size",
                    testTag = "size_down_button",
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOrderSizeDown()
                    }
                )

                val audioInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .testTag("deck_audio_toggle")
                        .minimumInteractiveComponentSize()
                        .size(24.dp)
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
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        // Bottom row: Compact Navigation Toggle on left + Upgraded Connect Wallet card on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavVisibilityHardwareButton(
                isNavVisible = isBottomNavVisible,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleBottomNav()
                }
            )
            WalletHardwareButton(
                walletState = walletState,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onWalletButtonClick()
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun RealGameTileButton(
    label: String,
    topColor: Color,
    bottomColor: Color,
    bevelColor: Color,
    rimColor: Color,
    labelColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconContent: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "game_tile_press")

    Box(
        modifier = modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .height(45.dp)
    ) {
        // 3D hardware bevel base
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 2.5.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bevelColor)
        )
        // Tactile game tile face with 3D pixel icon on top & bold uppercase label below
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(topColor, bottomColor)
                    )
                )
                .border(2.dp, rimColor, RoundedCornerShape(8.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            iconContent()
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = label,
                style = RetroTypography.hardwareButtonLabel,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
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
            .size(28.dp)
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
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun WalletHardwareButton(
    walletState: WalletState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "wallet_press")

    val descriptionText = when {
        walletState.isConnected && walletState.isReadOnly -> "Watch (${walletState.cluster.label}) • ${walletState.shortAddress}"
        walletState.isConnected -> "${walletState.cluster.label} Ready • ${walletState.shortAddress}"
        else -> "Solana ${walletState.cluster.label} • Seeker Seed Vault / MWA"
    }
    val ctaText = when {
        walletState.isBusy -> "CONNECTING…"
        walletState.isConnected && walletState.isReadOnly -> "CONNECT SEEKER / MWA"
        walletState.isConnected -> "MANAGE WALLET"
        else -> "CONNECT WALLET"
    }

    Box(
        modifier = modifier
            .testTag("deck_connect_wallet_button")
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 2.5.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(RetroConsoleInk)
        )
        Row(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1A253B))
                    )
                )
                .border(
                    width = 2.dp,
                    color = if (walletState.isConnected) PositiveGreen else SolanaTeal,
                    shape = RoundedCornerShape(11.dp)
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon3DSolanaBadge(size = 24.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = descriptionText,
                    style = RetroTypography.lcdMeta,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (walletState.isConnected) SolanaGold else SolanaCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = if (walletState.isConnected) {
                                    listOf(Color(0xFF22C55E), Color(0xFF16A34A))
                                } else {
                                    listOf(SolanaTeal, SolanaCyan)
                                }
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ctaText,
                        style = RetroTypography.hardwareButtonLabel,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Black,
                        color = RetroConsoleInk,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun NavVisibilityHardwareButton(
    isNavVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(if (pressed) 2.dp else 0.dp, label = "nav_vis_press")

    Box(
        modifier = modifier
            .testTag(if (isNavVisible) "hide_bottom_nav_button" else "show_bottom_nav_button")
            .minimumInteractiveComponentSize()
            .width(62.dp)
            .height(42.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 2.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(Color.Black)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = pressOffset)
                .clip(RoundedCornerShape(9.dp))
                .background(RetroConsoleInk)
                .border(1.5.dp, RetroHardwareButtonTop, RoundedCornerShape(9.dp))
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (isNavVisible) Icons.Default.KeyboardArrowDown else Icons.Default.KeyboardArrowUp,
                contentDescription = if (isNavVisible) "Hide bottom navigation" else "Show bottom navigation",
                tint = RetroHardwareButtonTop,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isNavVisible) "HIDE" else "MENU",
                style = RetroTypography.dialTickLabel,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Black,
                color = RetroHardwareButtonTop,
                maxLines = 1
            )
        }
    }
}
