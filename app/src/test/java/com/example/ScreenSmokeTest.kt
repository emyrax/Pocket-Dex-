package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.LeaderboardPeriod
import com.example.domain.model.LiquidityTier
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.TokenPairUsdc
import com.example.ui.PocketDexUiState
import com.example.ui.audio.AudioScreen
import com.example.ui.markets.MarketsScreen
import com.example.ui.portfolio.PortfolioScreen
import com.example.ui.ranks.RanksScreen
import com.example.ui.theme.PocketDexTheme
import com.example.ui.trading.TradingDeckScreen
import com.example.ui.wallet.WalletScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ScreenSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val sampleUiState = PocketDexUiState(
        snapshot = PaperAccountSnapshot(),
        tokens = listOf(
            TokenPairUsdc(
                id = "bonk",
                symbol = "BONK",
                name = "Bonk",
                mintAddress = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
                poolAddress = "8QaXeHBrShJTdtN1rWCccBxpSVvKksQ2PCu5nufb2zbk",
                category = "Memes",
                priceUsdc = 0.0000248,
                change24hPct = 12.5,
                poolLiquidityUsd = 2_450_000.0,
                volume24hUsd = 8_920_000.0,
                liquidityTier = LiquidityTier.HIGH
            )
        ),
        selectedTokenId = "bonk",
        selectedTimeframe = ChartTimeframe.T15S
    )

    @Test
    fun allScreensComposeWithoutRuntimeErrors() {
        composeRule.setContent {
            PocketDexTheme {
                TradingDeckScreen(
                    uiState = sampleUiState,
                    isBottomNavVisible = true,
                    onToggleBottomNav = {},
                    onSelectToken = {},
                    onSelectTimeframe = {},
                    onBuyClick = {},
                    onSellClick = {},
                    onOrderSizeUp = {},
                    onOrderSizeDown = {},
                    onToggleAudio = {},
                    onConnectWallet = {},
                    onDisconnectWallet = {},
                    onClaimPaperUsdc = {},
                    onOpenWalletSettings = {}
                )
                TradingDeckScreen(
                    uiState = sampleUiState,
                    isBottomNavVisible = false,
                    onToggleBottomNav = {},
                    onSelectToken = {},
                    onSelectTimeframe = {},
                    onBuyClick = {},
                    onSellClick = {},
                    onOrderSizeUp = {},
                    onOrderSizeDown = {},
                    onToggleAudio = {},
                    onConnectWallet = {},
                    onDisconnectWallet = {},
                    onClaimPaperUsdc = {},
                    onOpenWalletSettings = {}
                )
                com.example.navigation.ClassicBottomNavBar(
                    currentRoute = com.example.navigation.AppRoute.TradingDeck,
                    onNavigate = {}
                )
                MarketsScreen(
                    uiState = sampleUiState,
                    onSelectCategory = {},
                    onSearchQueryChange = {},
                    onRefreshMarkets = {},
                    onTokenClick = {},
                    onOpenWallet = {}
                )
                PortfolioScreen(
                    uiState = sampleUiState,
                    onClosePosition = {},
                    onOpenWallet = {}
                )
                RanksScreen(
                    uiState = sampleUiState,
                    onClaimMilestone = {},
                    onSelectLeaderboardPeriod = { _: LeaderboardPeriod -> },
                    onOpenWallet = {}
                )
                AudioScreen(
                    uiState = sampleUiState,
                    onUpdateAudioConfig = {},
                    onSelectSynthMode = {},
                    onPreviewCue = {},
                    onOpenWallet = {}
                )
                WalletScreen(
                    uiState = sampleUiState,
                    onBack = {},
                    onConnectWallet = {},
                    onDisconnectWallet = {},
                    onRefreshBalance = {},
                    onRequestDevnetAirdrop = {},
                    onDepositPaperUsdc = {},
                    onSaveProxyUrl = {},
                    onResetPaperAccount = {}
                )
            }
        }
        composeRule.waitForIdle()
    }
}
