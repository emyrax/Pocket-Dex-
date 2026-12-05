package com.example.navigation

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RetroConsoleInk
import com.example.ui.theme.RetroShellYellow

data class BottomNavDestination(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

val primaryBottomNavDestinations = listOf(
    BottomNavDestination(AppRoute.TradingDeck, "Trade", Icons.Default.SportsEsports, "nav_trade"),
    BottomNavDestination(AppRoute.Markets, "Markets", Icons.AutoMirrored.Filled.ShowChart, "nav_markets"),
    BottomNavDestination(AppRoute.Portfolio, "Portfolio", Icons.Default.AccountBalanceWallet, "nav_portfolio"),
    BottomNavDestination(AppRoute.Ranks, "Ranks", Icons.Default.EmojiEvents, "nav_ranks"),
    BottomNavDestination(AppRoute.Audio, "Audio", Icons.Default.GraphicEq, "nav_audio")
)

private val CapsuleBlack = Color(0xFF0A0A0D)
private val CapsuleBorder = Color(0xFF27272A)
private val InactiveCircleWhite = Color(0xFFFFFFFF)

/**
 * Floating pill-shaped black bottom navigation bar:
 * - Outer black capsule with rounded ends and subtle border/shadow
 * - Active tab expands into a yellow pill containing icon + label in black
 * - Inactive tabs sit as crisp white circular icon buttons inside the black capsule
 */
@Composable
fun ClassicBottomNavBar(
    currentRoute: AppRoute,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = CapsuleBlack,
            shape = RoundedCornerShape(50),
            shadowElevation = 14.dp,
            tonalElevation = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CapsuleBorder, RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                primaryBottomNavDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    val interaction = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .testTag(dest.testTag)
                            .minimumInteractiveComponentSize()
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            .clip(if (selected) RoundedCornerShape(50) else CircleShape)
                            .background(if (selected) RetroShellYellow else InactiveCircleWhite)
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                onClick = { onNavigate(dest.route) }
                            )
                            .then(
                                if (selected) {
                                    Modifier
                                        .height(44.dp)
                                        .padding(horizontal = 16.dp)
                                } else {
                                    Modifier.size(44.dp)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = dest.label,
                                    tint = RetroConsoleInk,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = RetroConsoleInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = dest.label,
                                tint = RetroConsoleInk,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
