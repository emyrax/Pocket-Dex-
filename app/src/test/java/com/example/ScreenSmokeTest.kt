package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import com.example.domain.model.BasketConstituent
import com.example.domain.model.CategoryBasketPreset
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.LeaderboardPeriod
import com.example.domain.model.LiquidityTier
import com.example.domain.model.MarketMoverItem
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.SolanaCluster
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.TradeSide
import com.example.ui.InsufficientBalanceDialogState
import com.example.ui.PocketDexUiState
import com.example.ui.SolToUsdcSwapState
import com.example.ui.alerts.LockscreenAlertScreen
import com.example.ui.audio.AudioScreen
import com.example.ui.components.ConvertSolToUsdcSheet
import com.example.ui.components.GamifiedInsufficientBalanceDialog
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
        snapshot = PaperAccountSnapshot(
            riskConfig = com.example.domain.model.RiskConfig(
                enabled = true,
                stopLossPct = 50.0,
                takeProfitPct = 100.0
            ),
            tradeMarkers = listOf(
                com.example.domain.model.EnteredTradeMarker(
                    id = "m1",
                    tokenId = "bonk",
                    tokenSymbol = "BONK",
                    side = com.example.domain.model.TradeSide.BUY,
                    entryPriceUsdc = 0.0000235,
                    stopLossPriceUsdc = 0.0000223,
                    takeProfitPriceUsdc = 0.0000270,
                    usdcAmount = 100.0,
                    timestampSec = 1_760_000_000L
                ),
                com.example.domain.model.EnteredTradeMarker(
                    id = "m2",
                    tokenId = "bonk",
                    tokenSymbol = "BONK",
                    side = com.example.domain.model.TradeSide.SELL,
                    entryPriceUsdc = 0.0000255,
                    usdcAmount = 100.0,
                    timestampSec = 1_760_000_060L
                )
            )
        ),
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
        activeCandles = listOf(
            com.example.domain.model.CandlePoint(1_760_000_000L, 0.0000230, 0.0000242, 0.0000226, 0.0000238, 12000.0),
            com.example.domain.model.CandlePoint(1_760_000_030L, 0.0000238, 0.0000252, 0.0000234, 0.0000246, 15000.0),
            com.example.domain.model.CandlePoint(1_760_000_060L, 0.0000246, 0.0000260, 0.0000240, 0.0000248, 18000.0)
        ),
        gainersLosers = listOf(
            MarketMoverItem(
                tokenId = "bonk",
                symbol = "BONK",
                name = "Bonk",
                priceUsd = 0.0000248,
                change24hPct = 24.5,
                volume24hUsd = 8_920_000.0,
                mintAddress = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
                isGainer = true
            )
        ),
        categoryBaskets = listOf(
            CategoryBasketPreset(
                categoryId = "solana-meme-coins",
                categoryName = "Memes",
                tagline = "High-beta Solana meme momentum basket",
                marketCapChange24h = 8.4,
                constituents = listOf(
                    BasketConstituent(
                        tokenId = "bonk",
                        symbol = "BONK",
                        name = "Bonk",
                        mintAddress = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
                        priceUsdc = 0.0000248,
                        change24hPct = 24.5,
                        weightPct = 60
                    ),
                    BasketConstituent(
                        tokenId = "wif",
                        symbol = "WIF",
                        name = "dogwifhat",
                        mintAddress = "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
                        priceUsdc = 2.15,
                        change24hPct = 11.2,
                        weightPct = 40
                    )
                )
            )
        ),
        selectedTokenId = "bonk",
        selectedTimeframe = ChartTimeframe.T15S,
        customOrderUsdc = 150.0,
        sellPercentOverride = 50.0,
        leaderboardPeriod = LeaderboardPeriod.VOLUME,
        walletState = com.example.domain.model.WalletState(
            isConnected = true,
            isReadOnly = false,
            cluster = SolanaCluster.DEVNET,
            publicKeyBase58 = "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU",
            walletName = "Seeker Seed Vault",
            devnetSolBalance = 4.25,
            usdcBalance = 512.40,
            skrBalance = 250.0,
            hasSeekerGenesisToken = true,
            seekerGenesisMint = "SGT1111111111111111111111111111111111111111"
        )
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
                    onUpdateRiskConfig = {},
                    onClearMarkers = {},
                    onConnectWallet = {},
                    onDisconnectWallet = {},
                    onSwitchCluster = { _: SolanaCluster -> },
                    onRetryMarketFeed = {},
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
                    onUpdateRiskConfig = {},
                    onClearMarkers = {},
                    onConnectWallet = {},
                    onDisconnectWallet = {},
                    onSwitchCluster = { _: SolanaCluster -> },
                    onRetryMarketFeed = {},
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
                    onSwapHoldingToUsdc = {},
                    onRefreshWallet = {},
                    onConnectWallet = {},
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
                    onConnectWatchWallet = {},
                    onDisconnectWallet = {},
                    onSwitchCluster = { _: SolanaCluster -> },
                    onRefreshBalance = {},
                    onRequestDevnetAirdrop = {},
                    onSaveEndpoints = { _, _ -> }
                )
                LockscreenAlertScreen(
                    uiState = sampleUiState,
                    onBack = {},
                    onUpdateAlertConfig = {},
                    onRefreshMovers = {},
                    onTriggerTestAlert = {},
                    onFastTradeMover = {},
                    onExecuteCategoryBasket = { _, _ -> }
                )
                GamifiedInsufficientBalanceDialog(
                    state = InsufficientBalanceDialogState(
                        side = TradeSide.BUY,
                        tokenSymbol = "BONK",
                        assetLabel = "USDC",
                        requiredAmountUsdc = 100.0,
                        availableAmountUsdc = 0.0,
                        availableSolBalance = 1.5,
                        solPriceUsdc = 180.0,
                        activeCluster = SolanaCluster.MAINNET_BETA,
                        isWalletConnected = true
                    ),
                    onDismiss = {},
                    onConnectWallet = {},
                    onApplyMaxOrderUsdc = {},
                    onApplyMaxSellPct = {},
                    onConvertSolToUsdc = {},
                    onSwitchCluster = {},
                    onOpenWalletAndFaucet = {}
                )
                ConvertSolToUsdcSheet(
                    swapState = SolToUsdcSwapState(isOpen = true, solAmount = 0.5),
                    walletState = sampleUiState.walletState,
                    solPriceUsdc = 180.0,
                    crossClusterSolHint = null,
                    onDismiss = {},
                    onSolAmountChange = {},
                    onExecuteSwap = {},
                    onSwitchCluster = {},
                    onConnectWallet = {}
                )
            }
        }
        composeRule.waitForIdle()
    }
}
