package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.navigation.AppRoute
import com.example.navigation.ClassicBottomNavBar
import com.example.ui.PocketDexViewModel
import com.example.ui.alerts.LockscreenAlertScreen
import com.example.ui.audio.AudioScreen
import com.example.ui.components.ConvertSolToUsdcSheet
import com.example.ui.components.GamifiedInsufficientBalanceDialog
import com.example.ui.markets.MarketsScreen
import com.example.ui.portfolio.PortfolioScreen
import com.example.ui.ranks.RanksScreen
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.PocketDexTheme
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.TextPrimary
import com.example.ui.trading.TradingDeckScreen
import com.example.ui.wallet.WalletScreen
import com.example.widget.WidgetSnapshotStore
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender

data class WidgetLaunchAction(
    val tokenId: String?,
    val autoMwa: Boolean,
    val openLockscreenScreen: Boolean,
    val seq: Int
)

class MainActivity : ComponentActivity() {

    private lateinit var activityResultSender: ActivityResultSender
    private var deepLinkAction by mutableStateOf<WidgetLaunchAction?>(null)
    private var intentSeq = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activityResultSender = ActivityResultSender(this)
        parseLaunchIntent(intent)
        enableEdgeToEdge()
        setContent {
            PocketDexTheme {
                PocketDexAppRoot(
                    activityResultSender = activityResultSender,
                    widgetLaunchAction = deepLinkAction,
                    onConsumeWidgetLaunch = { deepLinkAction = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseLaunchIntent(intent)
    }

    private fun parseLaunchIntent(intent: Intent?) {
        if (intent == null) return
        val tokenId = intent.getStringExtra(WidgetSnapshotStore.EXTRA_ALERT_TOKEN_ID)
        val autoMwa = intent.getBooleanExtra(WidgetSnapshotStore.EXTRA_AUTO_MWA, false)
        val openAlert = intent.getBooleanExtra(WidgetSnapshotStore.EXTRA_OPEN_LOCKSCREEN_SCREEN, false)
        if (!tokenId.isNullOrBlank() || autoMwa || openAlert) {
            intentSeq += 1
            deepLinkAction = WidgetLaunchAction(
                tokenId = tokenId,
                autoMwa = autoMwa,
                openLockscreenScreen = openAlert,
                seq = intentSeq
            )
        }
    }
}

@Composable
fun PocketDexAppRoot(
    activityResultSender: ActivityResultSender,
    widgetLaunchAction: WidgetLaunchAction? = null,
    onConsumeWidgetLaunch: () -> Unit = {},
    viewModel: PocketDexViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val currentRoute: AppRoute = when {
        destination?.hasRoute<AppRoute.Markets>() == true -> AppRoute.Markets
        destination?.hasRoute<AppRoute.Portfolio>() == true -> AppRoute.Portfolio
        destination?.hasRoute<AppRoute.Ranks>() == true -> AppRoute.Ranks
        destination?.hasRoute<AppRoute.Audio>() == true -> AppRoute.Audio
        destination?.hasRoute<AppRoute.Wallet>() == true -> AppRoute.Wallet
        destination?.hasRoute<AppRoute.LockscreenAlert>() == true -> AppRoute.LockscreenAlert
        else -> AppRoute.TradingDeck
    }

    fun navigateTopLevel(route: AppRoute) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    LaunchedEffect(widgetLaunchAction?.seq) {
        val action = widgetLaunchAction ?: return@LaunchedEffect
        viewModel.handleWidgetDeepLink(
            tokenId = action.tokenId,
            autoMwa = action.autoMwa,
            sender = activityResultSender
        )
        if (action.openLockscreenScreen) {
            navController.navigate(AppRoute.LockscreenAlert) {
                launchSingleTop = true
            }
        } else {
            navigateTopLevel(AppRoute.TradingDeck)
        }
        onConsumeWidgetLaunch()
    }

    var isTradingBottomNavVisible by rememberSaveable { mutableStateOf(true) }
    val showFloatingBottomNav = currentRoute != AppRoute.Wallet &&
        currentRoute != AppRoute.LockscreenAlert &&
        (currentRoute != AppRoute.TradingDeck || isTradingBottomNavVisible)

    Scaffold(
        containerColor = DarkCanvas,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoute.TradingDeck,
                modifier = Modifier.fillMaxSize()
            ) {
                composable<AppRoute.TradingDeck> {
                    TradingDeckScreen(
                        uiState = uiState,
                        isBottomNavVisible = isTradingBottomNavVisible,
                        onToggleBottomNav = {
                            isTradingBottomNavVisible = !isTradingBottomNavVisible
                        },
                        onSelectToken = viewModel::selectToken,
                        onSelectTimeframe = viewModel::selectTimeframe,
                        onBuyClick = { viewModel.executeBuy(activityResultSender) },
                        onSellClick = { viewModel.executeSell(activityResultSender) },
                        onOrderSizeUp = viewModel::stepOrderSizeUp,
                        onOrderSizeDown = viewModel::stepOrderSizeDown,
                        onSetCustomOrderUsdc = viewModel::setCustomOrderUsdc,
                        onSetSellPercent = viewModel::setSellPercentOverride,
                        onToggleAudio = viewModel::toggleMasterAudio,
                        onUpdateRiskConfig = viewModel::updateRiskConfig,
                        onClearMarkers = viewModel::clearActiveTokenMarkers,
                        onConnectWallet = { viewModel.connectWallet(activityResultSender) },
                        onDisconnectWallet = viewModel::disconnectWallet,
                        onSwitchCluster = viewModel::switchCluster,
                        onRetryMarketFeed = { viewModel.refreshMarkets(silent = false) },
                        onOpenWalletSettings = { navController.navigate(AppRoute.Wallet) },
                        onOpenLockscreenAlerts = { navController.navigate(AppRoute.LockscreenAlert) },
                        onOpenConvertSolToUsdc = { viewModel.openConvertSolToUsdcSheet() }
                    )
                }

                composable<AppRoute.Markets> {
                    MarketsScreen(
                        uiState = uiState,
                        onSelectCategory = viewModel::setMarketCategory,
                        onSearchQueryChange = viewModel::setMarketSearchQuery,
                        onRefreshMarkets = { viewModel.refreshMarkets(silent = false) },
                        onTokenClick = { tokenId ->
                            viewModel.selectToken(tokenId)
                            navigateTopLevel(AppRoute.TradingDeck)
                        },
                        onOpenWallet = { navController.navigate(AppRoute.Wallet) }
                    )
                }

                composable<AppRoute.Portfolio> {
                    PortfolioScreen(
                        uiState = uiState,
                        onSwapHoldingToUsdc = { mint ->
                            viewModel.executeSell(
                                sender = activityResultSender,
                                targetMintAddress = mint,
                                closeEntireHolding = true
                            )
                        },
                        onRefreshWallet = viewModel::syncConnectedWalletPortfolio,
                        onConnectWallet = { viewModel.connectWallet(activityResultSender) },
                        onOpenWallet = { navController.navigate(AppRoute.Wallet) },
                        onOpenConvertSolToUsdc = { viewModel.openConvertSolToUsdcSheet() },
                        onSwitchCluster = viewModel::switchCluster
                    )
                }

                composable<AppRoute.Ranks> {
                    RanksScreen(
                        uiState = uiState,
                        onClaimMilestone = { milestone ->
                            viewModel.claimMilestoneReward(milestone, activityResultSender)
                        },
                        onSelectLeaderboardPeriod = viewModel::setLeaderboardPeriod,
                        onOpenWallet = { navController.navigate(AppRoute.Wallet) }
                    )
                }

                composable<AppRoute.Audio> {
                    AudioScreen(
                        uiState = uiState,
                        onUpdateAudioConfig = viewModel::updateAudioConfig,
                        onSelectSynthMode = viewModel::setSynthMode,
                        onPreviewCue = viewModel::previewAudioCue,
                        onOpenWallet = { navController.navigate(AppRoute.Wallet) }
                    )
                }

                composable<AppRoute.Wallet> {
                    WalletScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onConnectWallet = { viewModel.connectWallet(activityResultSender) },
                        onConnectWatchWallet = viewModel::connectWatchWallet,
                        onDisconnectWallet = viewModel::disconnectWallet,
                        onSwitchCluster = viewModel::switchCluster,
                        onRefreshBalance = viewModel::syncConnectedWalletPortfolio,
                        onRequestDevnetAirdrop = viewModel::requestDevnetSolAirdrop,
                        onSaveEndpoints = viewModel::saveRpcAndProxyConfig,
                        onOpenConvertSolToUsdc = { viewModel.openConvertSolToUsdcSheet() }
                    )
                }

                composable<AppRoute.LockscreenAlert> {
                    LockscreenAlertScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onUpdateAlertConfig = viewModel::updateVolatilityAlertConfig,
                        onRefreshMovers = { viewModel.refreshGainersLosers(postLockscreenNotification = false) },
                        onTriggerTestAlert = { mover -> viewModel.triggerTestLockscreenAlert(mover) },
                        onFastTradeMover = { mover ->
                            viewModel.selectToken(mover.tokenId)
                            if (!uiState.walletState.canSignTransactions &&
                                uiState.snapshot.volatilityAlertConfig.autoLaunchMwaFromWidget
                            ) {
                                viewModel.connectWallet(activityResultSender)
                            }
                            navigateTopLevel(AppRoute.TradingDeck)
                        },
                        onExecuteCategoryBasket = { basket, usdcAmount ->
                            viewModel.executeCategoryBasket(activityResultSender, basket, usdcAmount)
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = uiState.feedbackBanner != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkSurfaceElevated.copy(alpha = 0.96f))
                        .border(1.dp, SolanaCyan.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = uiState.feedbackBanner.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = showFloatingBottomNav,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                ClassicBottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route -> navigateTopLevel(route) }
                )
            }

            uiState.insufficientBalanceDialog?.let { dialogState ->
                GamifiedInsufficientBalanceDialog(
                    state = dialogState,
                    onDismiss = viewModel::dismissInsufficientBalanceDialog,
                    onConnectWallet = { viewModel.connectWallet(activityResultSender) },
                    onApplyMaxOrderUsdc = viewModel::setCustomOrderUsdc,
                    onApplyMaxSellPct = { viewModel.setSellPercentOverride(100.0) },
                    onConvertSolToUsdc = { needed -> viewModel.openConvertSolToUsdcSheet(needed) },
                    onSwitchCluster = viewModel::switchCluster,
                    onOpenWalletAndFaucet = { navController.navigate(AppRoute.Wallet) }
                )
            }

            if (uiState.solToUsdcSwapState.isOpen) {
                ConvertSolToUsdcSheet(
                    swapState = uiState.solToUsdcSwapState,
                    walletState = uiState.walletState,
                    solPriceUsdc = uiState.solPriceUsdc,
                    crossClusterSolHint = uiState.crossClusterSolHint,
                    onDismiss = viewModel::dismissConvertSolToUsdcSheet,
                    onSolAmountChange = viewModel::updateConvertSolAmount,
                    onExecuteSwap = { viewModel.executeConvertSolToUsdc(activityResultSender) },
                    onSwitchCluster = viewModel::switchCluster,
                    onConnectWallet = { viewModel.connectWallet(activityResultSender) }
                )
            }
        }
    }
}
