package com.example.ui.markets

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.LiquidityTier
import com.example.domain.model.TokenPairUsdc
import com.example.ui.PocketDexUiState
import com.example.ui.components.CoinGeckoAttributionBadge
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DLiquidityGauge
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.components.ModernTopBar
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningAmber

@Composable
fun MarketsScreen(
    uiState: PocketDexUiState,
    onSelectCategory: (String) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefreshMarkets: () -> Unit,
    onTokenClick: (String) -> Unit,
    onOpenWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryNames = if (uiState.categories.isNotEmpty()) {
        uiState.categories.map { it.name }
    } else {
        listOf("All", "Memes", "DePIN", "Solana AI", "DeFi", "Liquid Staking", "Gaming")
    }

    val filteredTokens = uiState.tokens.filter { token ->
        val matchesCategory = uiState.selectedMarketCategory.equals("All", ignoreCase = true) ||
            token.category.equals(uiState.selectedMarketCategory, ignoreCase = true)
        val q = uiState.marketSearchQuery.trim()
        val matchesQuery = q.isEmpty() ||
            token.symbol.contains(q, ignoreCase = true) ||
            token.name.contains(q, ignoreCase = true) ||
            token.mintAddress.contains(q, ignoreCase = true)
        matchesCategory && matchesQuery
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .testTag("markets_screen")
    ) {
        ModernTopBar(
            title = "Markets",
            subtitle = "${uiState.marketFeedSource} • Tap pair to trade",
            walletState = uiState.walletState,
            onWalletClick = onOpenWallet
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.marketSearchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search Solana symbol or mint…", color = TextMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search tokens",
                        tint = TextMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedBorderColor = SolanaCyan,
                    unfocusedBorderColor = DarkCardBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("markets_search_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = onRefreshMarkets,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DarkSurfaceElevated)
                    .border(1.dp, DarkCardBorder, RoundedCornerShape(12.dp))
                    .testTag("markets_refresh_button")
            ) {
                if (uiState.isRefreshingMarkets) {
                    CircularProgressIndicator(
                        color = SolanaCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh live CoinGecko prices",
                        tint = SolanaCyan
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categoryNames, key = { it }) { cat ->
                val selected = uiState.selectedMarketCategory.equals(cat, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (selected) SolanaCyan else DarkSurfaceElevated)
                        .border(
                            1.dp,
                            if (selected) SolanaCyan else DarkCardBorder,
                            RoundedCornerShape(99.dp)
                        )
                        .clickable { onSelectCategory(cat) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = cat,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) DarkCanvas else TextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CoinGeckoAttributionBadge(includeGeckoTerminal = true)
            Text(
                text = "${filteredTokens.size} pairs",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.marketErrorMessage != null && filteredTokens.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(DarkSurface)
                            .border(1.dp, NegativeRed.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = uiState.marketErrorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onRefreshMarkets,
                            colors = ButtonDefaults.buttonColors(containerColor = SolanaCyan)
                        ) {
                            Text("Retry Live CoinGecko Feed", color = DarkCanvas)
                        }
                    }
                }
            } else if (filteredTokens.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (uiState.isRefreshingMarkets) {
                                "Fetching live CoinGecko & GeckoTerminal pools…"
                            } else {
                                "No live Solana pairs match your filter."
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(filteredTokens, key = { it.id }) { token ->
                    MarketTokenCard(
                        token = token,
                        isActiveOnDeck = token.id == uiState.selectedTokenId,
                        onClick = { onTokenClick(token.id) }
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
}

@Composable
private fun MarketTokenCard(
    token: TokenPairUsdc,
    isActiveOnDeck: Boolean,
    onClick: () -> Unit
) {
    val tierColor = when (token.liquidityTier) {
        LiquidityTier.HIGH -> PositiveGreen
        LiquidityTier.MEDIUM -> WarningAmber
        LiquidityTier.LOW -> NegativeRed
    }
    val deltaColor = if (token.change24hPct >= 0) PositiveGreen else NegativeRed

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("market_card_${token.symbol}")
            .clip(RoundedCornerShape(16.dp))
            .background(DarkSurface)
            .border(
                width = if (isActiveOnDeck) 1.5.dp else 1.dp,
                color = if (isActiveOnDeck) SolanaTeal else DarkCardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (!token.iconUrl.isNullOrBlank()) {
                AsyncImage(
                    model = token.iconUrl,
                    contentDescription = "${token.symbol} icon",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon3DSolanaBadge(size = 38.dp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${token.symbol} / USDC",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = token.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = SolanaCyan,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(DarkSurfaceElevated)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${token.name} • Liq ${Formatters.formatCompactUsd(token.poolLiquidityUsd)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = Formatters.formatTokenPrice(token.priceUsdc),
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = Formatters.formatSignedPct(token.change24hPct),
                    style = MaterialTheme.typography.labelMedium,
                    color = deltaColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon3DLiquidityGauge(tier = token.liquidityTier, size = 34.dp)
                Text(
                    text = token.liquidityTier.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tierColor
                )
            }
        }
    }
}
