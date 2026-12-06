package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferencesStore
import com.example.data.remote.MarketRepository
import com.example.data.solana.SolanaDevnetManager
import com.example.data.solana.WalletActionOutcome
import com.example.domain.audio.SoundCueManager
import com.example.domain.audio.SoundCueType
import com.example.domain.engine.SlippageCalculator
import com.example.domain.engine.TradingEngine
import com.example.domain.model.AudioConfig
import com.example.domain.model.BasketConstituent
import com.example.domain.model.CandlePoint
import com.example.domain.model.CategoryBasketPreset
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.EnteredTradeMarker
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.LeaderboardPeriod
import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketMoverItem
import com.example.domain.model.Milestone
import com.example.domain.model.OnChainTokenHolding
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.PoolTradeEntry
import com.example.domain.model.RiskConfig
import com.example.domain.model.SolanaCluster
import com.example.domain.model.SwapQuotePreview
import com.example.domain.model.SynthMode
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.TradeRecord
import com.example.domain.model.TradeSide
import com.example.domain.model.VolatilityAlertConfig
import com.example.domain.model.WalletState
import com.example.widget.LockscreenAlertNotifier
import com.example.widget.PocketDexAlertWidgetProvider
import com.example.widget.WidgetSnapshotStore
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToLong

data class CrossClusterSolHint(
    val cluster: SolanaCluster,
    val solBalance: Double
)

data class SolToUsdcSwapState(
    val isOpen: Boolean = false,
    val solAmount: Double = 0.0,
    val quote: SwapQuotePreview? = null,
    val isQuoting: Boolean = false,
    val isExecuting: Boolean = false,
    val errorMessage: String? = null
)

data class InsufficientBalanceDialogState(
    val side: TradeSide,
    val tokenSymbol: String,
    val assetLabel: String,
    val requiredAmountUsdc: Double,
    val availableAmountUsdc: Double,
    val availableTokenAmount: Double = 0.0,
    val availableSolBalance: Double = 0.0,
    val solPriceUsdc: Double = 0.0,
    val activeCluster: SolanaCluster = SolanaCluster.MAINNET_BETA,
    val crossClusterSolHint: CrossClusterSolHint? = null,
    val isWalletConnected: Boolean = false,
    val isBasket: Boolean = false
) {
    val shortfallUsdc: Double
        get() = (requiredAmountUsdc - availableAmountUsdc).coerceAtLeast(0.0)
}

data class PocketDexUiState(
    val snapshot: PaperAccountSnapshot = PaperAccountSnapshot(),
    val walletState: WalletState = WalletState(),
    val tokens: List<TokenPairUsdc> = emptyList(),
    val categories: List<MarketCategory> = emptyList(),
    val gainersLosers: List<MarketMoverItem> = emptyList(),
    val categoryBaskets: List<CategoryBasketPreset> = emptyList(),
    val selectedTokenId: String = "",
    val selectedTimeframe: ChartTimeframe = ChartTimeframe.T15S,
    val selectedOrderSizeIndex: Int = 1, // $10 USDC default
    val customOrderUsdc: Double? = null,
    val sellPercentOverride: Double? = null,
    val activeCandles: List<CandlePoint> = emptyList(),
    val activeSwapQuote: SwapQuotePreview? = null,
    val poolLiveTrades: List<PoolTradeEntry> = emptyList(),
    val marketFeedSource: String = "Connecting CoinGecko…",
    val marketErrorMessage: String? = null,
    val isRefreshingMarkets: Boolean = false,
    val isRefreshingMovers: Boolean = false,
    val selectedMarketCategory: String = "All",
    val marketSearchQuery: String = "",
    val leaderboardPeriod: LeaderboardPeriod = LeaderboardPeriod.VOLUME,
    val feedbackBanner: String? = null,
    val insufficientBalanceDialog: InsufficientBalanceDialogState? = null,
    val solToUsdcSwapState: SolToUsdcSwapState = SolToUsdcSwapState(),
    val crossClusterSolHint: CrossClusterSolHint? = null
) {
    val activeToken: TokenPairUsdc?
        get() = tokens.firstOrNull { it.id == selectedTokenId } ?: tokens.firstOrNull()

    val selectedOrderUsdc: Double
        get() = customOrderUsdc?.takeIf { it > 0.0 } ?: TradingEngine.TRADE_SIZE_STEPS_USDC
            .getOrElse(selectedOrderSizeIndex) { 100.0 }

    val marketPricesMap: Map<String, Double>
        get() = tokens.associate { it.id to it.priceUsdc }

    val solPriceUsdc: Double
        get() = tokens.firstOrNull { it.symbol.equals("SOL", ignoreCase = true) }?.priceUsdc ?: 0.0

    val totalPortfolioUsdc: Double
        get() {
            if (!walletState.isConnected) return 0.0
            val solUsd = walletState.devnetSolBalance * solPriceUsdc
            val splUsd = walletState.holdings.sumOf { it.usdcValue }
            return walletState.usdcBalance + solUsd + splUsd
        }

    val availableUsdc: Double
        get() = if (walletState.isConnected) walletState.usdcBalance else 0.0

    val activeTokenHolding: OnChainTokenHolding?
        get() {
            val tok = activeToken ?: return null
            return walletState.holdings.firstOrNull {
                it.mintAddress.equals(tok.mintAddress, ignoreCase = true)
            }
        }

    val estimatedSlippagePct: Double
        get() = activeSwapQuote?.priceImpactPct ?: activeToken?.let {
            SlippageCalculator.calculateSlippagePct(selectedOrderUsdc, it.poolLiquidityUsd)
        } ?: 0.0

    val activeTokenMarkers: List<EnteredTradeMarker>
        get() {
            val tok = activeToken ?: return emptyList()
            return snapshot.tradeMarkers.filter {
                it.tokenId == tok.id || it.tokenSymbol.equals(tok.symbol, ignoreCase = true)
            }
        }

    val milestones: List<Milestone>
        get() = TradingEngine.evaluateOnChainMilestones(walletState, snapshot)

    val leaderboardEntries: List<LeaderboardEntry>
        get() {
            if (poolLiveTrades.isEmpty()) return emptyList()
            val cluster = walletState.cluster
            return if (leaderboardPeriod == LeaderboardPeriod.VOLUME) {
                val grouped = poolLiveTrades.groupBy { it.traderAddress }
                grouped.entries
                    .map { (addr, trades) ->
                        val totalVol = trades.sumOf { it.volumeUsd }
                        val buys = trades.count { it.kind.equals("buy", ignoreCase = true) }
                        val sells = trades.size - buys
                        val buyVol = trades.filter { it.kind.equals("buy", ignoreCase = true) }.sumOf { it.volumeUsd }
                        val sellVol = trades.filter { !it.kind.equals("buy", ignoreCase = true) }.sumOf { it.volumeUsd }
                        val latest = trades.first()
                        val shortAddr = if (addr.length > 10) "${addr.take(4)}…${addr.takeLast(4)}" else addr
                        LeaderboardEntry(
                            rank = 0,
                            handle = shortAddr,
                            walletFull = addr,
                            walletShort = shortAddr,
                            tradeCount = trades.size,
                            netFlowUsd = buyVol - sellVol,
                            volumeUsd = totalVol,
                            buyCount = buys,
                            sellCount = sells,
                            lastTxHash = latest.txHash,
                            lastTxExplorerUrl = latest.explorerUrl,
                            isCurrentUser = addr == walletState.publicKeyBase58
                        )
                    }
                    .sortedByDescending { it.volumeUsd }
                    .take(25)
                    .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
            } else {
                poolLiveTrades.take(30).mapIndexed { idx, t ->
                    val shortAddr = if (t.traderAddress.length > 10) {
                        "${t.traderAddress.take(4)}…${t.traderAddress.takeLast(4)}"
                    } else {
                        t.traderAddress
                    }
                    val isBuy = t.kind.equals("buy", ignoreCase = true)
                    LeaderboardEntry(
                        rank = idx + 1,
                        handle = "${t.kind.uppercase()} • $shortAddr",
                        walletFull = t.traderAddress,
                        walletShort = shortAddr,
                        tradeCount = 1,
                        netFlowUsd = if (isBuy) t.volumeUsd else -t.volumeUsd,
                        volumeUsd = t.volumeUsd,
                        buyCount = if (isBuy) 1 else 0,
                        sellCount = if (isBuy) 0 else 1,
                        lastTxHash = t.txHash,
                        lastTxExplorerUrl = SolanaDevnetManager.explorerTxUrl(t.txHash, cluster),
                        isCurrentUser = t.traderAddress == walletState.publicKeyBase58
                    )
                }
            }
        }
}

class PocketDexViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = AppPreferencesStore(application)
    private val marketRepository = MarketRepository()
    private val solanaManager = SolanaDevnetManager()
    val soundCueManager = SoundCueManager(application)
    private val triggeredRiskAlerts = mutableSetOf<String>()

    private val tokensFlow = MutableStateFlow<List<TokenPairUsdc>>(emptyList())
    private val categoriesFlow = MutableStateFlow<List<MarketCategory>>(emptyList())
    private val gainersLosersFlow = MutableStateFlow<List<MarketMoverItem>>(emptyList())
    private val categoryBasketsFlow = MutableStateFlow<List<CategoryBasketPreset>>(emptyList())
    private val selectedTokenIdFlow = MutableStateFlow("")
    private val selectedTimeframeFlow = MutableStateFlow(ChartTimeframe.T15S)
    private val selectedOrderSizeIndexFlow = MutableStateFlow(1)
    private val customOrderUsdcFlow = MutableStateFlow<Double?>(null)
    private val sellPercentOverrideFlow = MutableStateFlow<Double?>(null)
    private val activeCandlesFlow = MutableStateFlow<List<CandlePoint>>(emptyList())
    private val activeSwapQuoteFlow = MutableStateFlow<SwapQuotePreview?>(null)
    private val poolLiveTradesFlow = MutableStateFlow<List<PoolTradeEntry>>(emptyList())
    private val feedSourceFlow = MutableStateFlow("Syncing CoinGecko…")
    private val marketErrorFlow = MutableStateFlow<String?>(null)
    private val isRefreshingFlow = MutableStateFlow(false)
    private val isRefreshingMoversFlow = MutableStateFlow(false)
    private val selectedCategoryFlow = MutableStateFlow("All")
    private val searchQueryFlow = MutableStateFlow("")
    private val leaderboardPeriodFlow = MutableStateFlow(LeaderboardPeriod.VOLUME)
    private val feedbackBannerFlow = MutableStateFlow<String?>(null)
    private val insufficientBalanceDialogFlow = MutableStateFlow<InsufficientBalanceDialogState?>(null)
    private val solToUsdcSwapStateFlow = MutableStateFlow(SolToUsdcSwapState())
    private val crossClusterSolHintFlow = MutableStateFlow<CrossClusterSolHint?>(null)
    private var solToUsdcQuoteJob: kotlinx.coroutines.Job? = null
    private val triggeredVolatilitySymbols = mutableSetOf<String>()

    private val marketFlow = combine(
        tokensFlow,
        categoriesFlow,
        selectedTokenIdFlow,
        selectedTimeframeFlow,
        activeCandlesFlow
    ) { tokens, cats, tokenId, tf, candles ->
        MarketSelectionBundle(tokens, cats, tokenId, tf, candles)
    }

    private val alertBasketFlow = combine(
        gainersLosersFlow,
        categoryBasketsFlow,
        isRefreshingMoversFlow
    ) { movers, baskets, refreshingMovers ->
        Triple(movers, baskets, refreshingMovers)
    }

    private val orderConfigFlow = combine(
        selectedOrderSizeIndexFlow,
        customOrderUsdcFlow,
        sellPercentOverrideFlow
    ) { idx, customUsdc, sellPct ->
        Triple(idx, customUsdc, sellPct)
    }

    private val filterFlow = combine(
        orderConfigFlow,
        feedSourceFlow,
        isRefreshingFlow,
        selectedCategoryFlow,
        searchQueryFlow
    ) { orderCfg, source, refreshing, cat, query ->
        FilterBundle(orderCfg.first, orderCfg.second, orderCfg.third, source, refreshing, cat, query)
    }

    private val bannerAndDialogFlow = combine(
        feedbackBannerFlow,
        insufficientBalanceDialogFlow,
        solToUsdcSwapStateFlow,
        crossClusterSolHintFlow
    ) { banner, dialog, swapState, crossHint ->
        BannerDialogBundle(banner, dialog, swapState, crossHint)
    }

    private val liveOnChainDataFlow = combine(
        activeSwapQuoteFlow,
        poolLiveTradesFlow,
        marketErrorFlow,
        leaderboardPeriodFlow,
        bannerAndDialogFlow
    ) { quote, trades, err, period, bannerDialog ->
        LiveDataBundle(
            quote = quote,
            poolTrades = trades,
            marketError = err,
            leaderboardPeriod = period,
            feedbackBanner = bannerDialog.feedbackBanner,
            insufficientBalanceDialog = bannerDialog.insufficientBalanceDialog,
            solToUsdcSwapState = bannerDialog.solToUsdcSwapState,
            crossClusterSolHint = bannerDialog.crossClusterSolHint
        )
    }

    private val fullMarketBundleFlow = combine(marketFlow, alertBasketFlow) { market, alertBasket ->
        market to alertBasket
    }

    val uiState: StateFlow<PocketDexUiState> = combine(
        prefsStore.accountSnapshotFlow,
        prefsStore.walletStateFlow,
        fullMarketBundleFlow,
        filterFlow,
        liveOnChainDataFlow
    ) { snapshot, wallet, marketPair, filter, live ->
        val market = marketPair.first
        val alertBasket = marketPair.second
        soundCueManager.updateConfig(snapshot.audioConfig)
        PocketDexUiState(
            snapshot = snapshot,
            walletState = wallet,
            tokens = market.tokens,
            categories = market.categories,
            gainersLosers = alertBasket.first,
            categoryBaskets = alertBasket.second,
            selectedTokenId = market.tokenId,
            selectedTimeframe = market.timeframe,
            selectedOrderSizeIndex = filter.sizeIndex,
            customOrderUsdc = filter.customOrderUsdc,
            sellPercentOverride = filter.sellPercentOverride,
            activeCandles = market.candles,
            activeSwapQuote = live.quote,
            poolLiveTrades = live.poolTrades,
            marketFeedSource = filter.feedSource,
            marketErrorMessage = live.marketError,
            isRefreshingMarkets = filter.isRefreshing,
            isRefreshingMovers = alertBasket.third,
            selectedMarketCategory = filter.category,
            marketSearchQuery = filter.query,
            leaderboardPeriod = live.leaderboardPeriod,
            feedbackBanner = live.feedbackBanner,
            insufficientBalanceDialog = live.insufficientBalanceDialog,
            solToUsdcSwapState = live.solToUsdcSwapState,
            crossClusterSolHint = live.crossClusterSolHint
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PocketDexUiState()
    )

    init {
        LockscreenAlertNotifier.ensureChannel(application)
        viewModelScope.launch {
            val snapshot = prefsStore.accountSnapshotFlow.first()
            val savedWallet = prefsStore.walletStateFlow.first()
            val activeCluster = if (savedWallet.isConnected) savedWallet.cluster else snapshot.preferredCluster
            val availability = solanaManager.inspectDeviceWalletAvailability(
                getApplication(),
                activeCluster
            )
            prefsStore.saveWalletState(
                savedWallet.copy(
                    cluster = activeCluster,
                    walletAvailabilityLabel = availability
                )
            )
            refreshMarkets()
            if (savedWallet.isConnected && !savedWallet.publicKeyBase58.isNullOrBlank()) {
                syncConnectedWalletPortfolio()
            }
        }
        startLivePollLoop()
    }

    private fun startLivePollLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(18_000L)
                val state = uiState.value
                val token = state.activeToken
                if (token != null) {
                    val livePrice = marketRepository.fetchLiveSpotPrice(token, state.snapshot.proxyBaseUrl)
                    if (livePrice != null && livePrice > 0.0) {
                        tokensFlow.value = tokensFlow.value.map {
                            if (it.id == token.id) it.copy(priceUsdc = livePrice) else it
                        }
                        evaluateRiskAlerts(token.id, token.symbol, livePrice, state.snapshot.tradeMarkers)
                    }
                    loadCandlesAndPoolTape(token, selectedTimeframeFlow.value, state.snapshot.proxyBaseUrl)
                    refreshJupiterQuotePreview()
                } else {
                    refreshMarkets(silent = true)
                }
                if (state.walletState.isConnected) {
                    syncConnectedWalletPortfolio()
                }
            }
        }
    }

    private fun evaluateRiskAlerts(
        tokenId: String,
        symbol: String,
        livePrice: Double,
        markers: List<EnteredTradeMarker>
    ) {
        markers.filter { it.tokenId == tokenId || it.tokenSymbol.equals(symbol, ignoreCase = true) }
            .forEach { marker ->
                val tp = marker.takeProfitPriceUsdc
                val sl = marker.stopLossPriceUsdc
                if (tp != null) {
                    val tpHit = if (marker.side == TradeSide.BUY) livePrice >= tp else livePrice <= tp
                    if (tpHit && triggeredRiskAlerts.add("${marker.id}:TP")) {
                        soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                        postBanner("Take Profit reached on ${marker.tokenSymbol} (${marker.side.name})")
                    }
                }
                if (sl != null) {
                    val slHit = if (marker.side == TradeSide.BUY) livePrice <= sl else livePrice >= sl
                    if (slHit && triggeredRiskAlerts.add("${marker.id}:SL")) {
                        soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                        postBanner("Stop Loss triggered on ${marker.tokenSymbol} (${marker.side.name})")
                    }
                }
            }
    }

    fun refreshMarkets(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) isRefreshingFlow.value = true
            val snapshot = prefsStore.accountSnapshotFlow.first()
            val proxyUrl = snapshot.proxyBaseUrl
            val feed = marketRepository.fetchMarkets(proxyUrl, selectedCategoryFlow.value)
            if (feed.tokens.isNotEmpty()) {
                tokensFlow.value = feed.tokens
            }
            if (feed.categories.isNotEmpty()) {
                categoriesFlow.value = feed.categories
            }
            categoryBasketsFlow.value = marketRepository.buildCategoryBaskets(
                tokens = if (feed.tokens.isNotEmpty()) feed.tokens else tokensFlow.value,
                categories = if (feed.categories.isNotEmpty()) feed.categories else categoriesFlow.value
            )
            feedSourceFlow.value = feed.sourceLabel
            marketErrorFlow.value = feed.errorMessage

            val currentToken = feed.tokens.firstOrNull { it.id == selectedTokenIdFlow.value }
                ?: feed.tokens.firstOrNull()
            if (currentToken != null) {
                if (selectedTokenIdFlow.value != currentToken.id) {
                    selectedTokenIdFlow.value = currentToken.id
                }
                loadCandlesAndPoolTape(currentToken, selectedTimeframeFlow.value, proxyUrl)
                refreshJupiterQuotePreview()
            }
            refreshGainersLosersInternal(snapshot.proxyBaseUrl, snapshot.volatilityAlertConfig, postLockscreenNotification = false)
            if (uiState.value.walletState.isConnected) {
                syncConnectedWalletPortfolio()
            }
            isRefreshingFlow.value = false
        }
    }

    fun refreshGainersLosers(postLockscreenNotification: Boolean = false) {
        viewModelScope.launch {
            val snapshot = uiState.value.snapshot
            refreshGainersLosersInternal(
                proxyUrl = snapshot.proxyBaseUrl,
                alertConfig = snapshot.volatilityAlertConfig,
                postLockscreenNotification = postLockscreenNotification
            )
        }
    }

    private suspend fun refreshGainersLosersInternal(
        proxyUrl: String,
        alertConfig: VolatilityAlertConfig,
        postLockscreenNotification: Boolean
    ) {
        isRefreshingMoversFlow.value = true
        val movers = marketRepository.fetchTopGainersLosers(tokensFlow.value, proxyUrl)
        if (movers.isNotEmpty()) {
            gainersLosersFlow.value = movers
            val topSpike = movers.maxByOrNull { kotlin.math.abs(it.change24hPct) }
            if (topSpike != null) {
                WidgetSnapshotStore.saveTopMover(
                    context = getApplication(),
                    tokenId = topSpike.tokenId,
                    symbol = topSpike.symbol,
                    name = topSpike.name,
                    priceUsd = topSpike.priceUsd,
                    change24hPct = topSpike.change24hPct,
                    thresholdPct = alertConfig.thresholdPct
                )
                PocketDexAlertWidgetProvider.refreshAllWidgets(getApplication())

                val exceedsThreshold = kotlin.math.abs(topSpike.change24hPct) >= alertConfig.thresholdPct
                if (alertConfig.enabled && exceedsThreshold &&
                    (postLockscreenNotification || triggeredVolatilitySymbols.add(topSpike.symbol))
                ) {
                    LockscreenAlertNotifier.postVolatilityAlert(
                        context = getApplication(),
                        mover = topSpike,
                        autoLaunchMwa = alertConfig.autoLaunchMwaFromWidget
                    )
                }
            }
        }
        isRefreshingMoversFlow.value = false
    }

    fun selectToken(tokenId: String) {
        val token = tokensFlow.value.firstOrNull { it.id == tokenId } ?: return
        selectedTokenIdFlow.value = token.id
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        viewModelScope.launch {
            val proxyUrl = uiState.value.snapshot.proxyBaseUrl
            loadCandlesAndPoolTape(token, selectedTimeframeFlow.value, proxyUrl)
            refreshJupiterQuotePreview()
        }
    }

    fun selectTimeframe(timeframe: ChartTimeframe) {
        if (selectedTimeframeFlow.value == timeframe) return
        selectedTimeframeFlow.value = timeframe
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        val token = uiState.value.activeToken ?: return
        viewModelScope.launch {
            loadCandlesAndPoolTape(token, timeframe, uiState.value.snapshot.proxyBaseUrl)
        }
    }

    private suspend fun loadCandlesAndPoolTape(
        token: TokenPairUsdc,
        timeframe: ChartTimeframe,
        proxyUrl: String
    ) {
        val resolvedPool = if (token.poolAddress.isBlank()) {
            marketRepository.resolveBestPoolAddress(token)
        } else {
            token.poolAddress
        }
        val effectiveToken = if (resolvedPool != token.poolAddress && resolvedPool.isNotBlank()) {
            tokensFlow.value = tokensFlow.value.map {
                if (it.id == token.id) it.copy(poolAddress = resolvedPool) else it
            }
            token.copy(poolAddress = resolvedPool)
        } else {
            token
        }

        val candles = marketRepository.fetchCandles(effectiveToken, timeframe, proxyUrl)
        activeCandlesFlow.value = candles

        if (effectiveToken.poolAddress.isNotBlank()) {
            val trades = marketRepository.fetchPoolLiveTrades(
                poolAddress = effectiveToken.poolAddress,
                cluster = uiState.value.walletState.cluster,
                proxyBaseUrl = proxyUrl
            )
            if (trades.isNotEmpty()) {
                poolLiveTradesFlow.value = trades
            }
        }
    }

    private suspend fun refreshJupiterQuotePreview() {
        val state = uiState.value
        val token = state.activeToken
        if (token == null || token.mintAddress.isBlank()) {
            activeSwapQuoteFlow.value = null
            return
        }
        val atomicUsdc = (state.selectedOrderUsdc * 1_000_000.0).roundToLong().coerceAtLeast(1L).toString()
        val quote = solanaManager.fetchJupiterSwapQuote(
            inputMint = SolanaCluster.MAINNET_BETA.usdcMint,
            outputMint = token.mintAddress,
            amountAtomic = atomicUsdc,
            outputDecimals = token.decimals,
            slippageBps = 100
        )
        activeSwapQuoteFlow.value = quote
    }

    fun stepOrderSizeUp() {
        val currentUsdc = uiState.value.selectedOrderUsdc
        val nextIdx = TradingEngine.TRADE_SIZE_STEPS_USDC.indexOfFirst { it > currentUsdc + 0.01 }
        customOrderUsdcFlow.value = null
        if (nextIdx >= 0) {
            selectedOrderSizeIndexFlow.value = nextIdx
            soundCueManager.playCue(SoundCueType.SIZE_STEP)
            viewModelScope.launch { refreshJupiterQuotePreview() }
        } else if (selectedOrderSizeIndexFlow.value != TradingEngine.TRADE_SIZE_STEPS_USDC.lastIndex) {
            selectedOrderSizeIndexFlow.value = TradingEngine.TRADE_SIZE_STEPS_USDC.lastIndex
            soundCueManager.playCue(SoundCueType.SIZE_STEP)
            viewModelScope.launch { refreshJupiterQuotePreview() }
        } else {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
        }
    }

    fun stepOrderSizeDown() {
        val currentUsdc = uiState.value.selectedOrderUsdc
        val prevIdx = TradingEngine.TRADE_SIZE_STEPS_USDC.indexOfLast { it < currentUsdc - 0.01 }
        customOrderUsdcFlow.value = null
        if (prevIdx >= 0) {
            selectedOrderSizeIndexFlow.value = prevIdx
            soundCueManager.playCue(SoundCueType.SIZE_STEP)
            viewModelScope.launch { refreshJupiterQuotePreview() }
        } else if (selectedOrderSizeIndexFlow.value != 0) {
            selectedOrderSizeIndexFlow.value = 0
            soundCueManager.playCue(SoundCueType.SIZE_STEP)
            viewModelScope.launch { refreshJupiterQuotePreview() }
        } else {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
        }
    }

    fun setCustomOrderUsdc(amountUsdc: Double) {
        val sanitized = amountUsdc.coerceIn(1.0, 250_000.0)
        val matchedPreset = TradingEngine.TRADE_SIZE_STEPS_USDC.indexOfFirst { kotlin.math.abs(it - sanitized) < 0.01 }
        if (matchedPreset >= 0) {
            customOrderUsdcFlow.value = null
            selectedOrderSizeIndexFlow.value = matchedPreset
        } else {
            customOrderUsdcFlow.value = sanitized
        }
        soundCueManager.playCue(SoundCueType.SIZE_STEP)
        viewModelScope.launch { refreshJupiterQuotePreview() }
    }

    fun setSellPercentOverride(percent: Double?) {
        sellPercentOverrideFlow.value = percent?.coerceIn(1.0, 100.0)
        soundCueManager.playCue(SoundCueType.SIZE_STEP)
    }

    fun dismissInsufficientBalanceDialog() {
        insufficientBalanceDialogFlow.value = null
    }

    fun openConvertSolToUsdcSheet(suggestedUsdcTarget: Double? = null) {
        val state = uiState.value
        val totalSol = state.walletState.devnetSolBalance
        val reserve = if (totalSol > 0.015) 0.005 else if (totalSol > 0.003) 0.002 else 0.0
        val maxSwappableSol = (totalSol - reserve).coerceAtLeast(0.0)
        val solPx = state.solPriceUsdc
        val defaultSol = when {
            maxSwappableSol <= 0.0 -> 0.0
            suggestedUsdcTarget != null && solPx > 0.0 ->
                ((suggestedUsdcTarget * 1.02) / solPx).coerceIn(0.001, maxSwappableSol)
            else -> (maxSwappableSol * 0.5).coerceAtLeast(minOf(0.01, maxSwappableSol))
        }
        val roundedSol = (defaultSol * 10_000.0).roundToLong() / 10_000.0
        solToUsdcSwapStateFlow.value = SolToUsdcSwapState(
            isOpen = true,
            solAmount = roundedSol,
            quote = null,
            isQuoting = roundedSol > 0.0005,
            isExecuting = false,
            errorMessage = null
        )
        if (roundedSol > 0.0005) {
            fetchSolToUsdcQuote(roundedSol)
        }
    }

    fun dismissConvertSolToUsdcSheet() {
        solToUsdcQuoteJob?.cancel()
        solToUsdcSwapStateFlow.value = SolToUsdcSwapState()
    }

    fun updateConvertSolAmount(solAmount: Double) {
        val sanitized = solAmount.coerceAtLeast(0.0)
        solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(
            solAmount = sanitized,
            isQuoting = sanitized > 0.0005,
            errorMessage = null
        )
        if (sanitized > 0.0005) {
            fetchSolToUsdcQuote(sanitized)
        } else {
            solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(quote = null, isQuoting = false)
        }
    }

    private fun fetchSolToUsdcQuote(solAmount: Double) {
        solToUsdcQuoteJob?.cancel()
        solToUsdcQuoteJob = viewModelScope.launch {
            delay(250L)
            val lamports = (solAmount * 1_000_000_000.0).roundToLong().coerceAtLeast(1L).toString()
            val quote = solanaManager.fetchJupiterSwapQuote(
                inputMint = SolanaDevnetManager.WRAPPED_SOL_MINT,
                outputMint = SolanaCluster.MAINNET_BETA.usdcMint,
                amountAtomic = lamports,
                outputDecimals = 6,
                slippageBps = 100
            )
            if (solToUsdcSwapStateFlow.value.isOpen) {
                solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(
                    quote = quote,
                    isQuoting = false,
                    errorMessage = if (quote == null) "Unable to reach Jupiter quote API. Check connection." else null
                )
            }
        }
    }

    fun executeConvertSolToUsdc(sender: ActivityResultSender?) {
        val state = uiState.value
        val wallet = state.walletState
        val swapState = solToUsdcSwapStateFlow.value
        val solAmount = swapState.solAmount
        if (!wallet.canSignTransactions || wallet.publicKeyBase58.isNullOrBlank()) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            postBanner("Connect your Seeker / MWA wallet first.")
            return
        }
        if (wallet.cluster != SolanaCluster.MAINNET_BETA) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            solToUsdcSwapStateFlow.value = swapState.copy(
                errorMessage = "Switch to Solana Mainnet above to execute a live Jupiter SOL → USDC swap."
            )
            return
        }
        if (solAmount <= 0.0005 || solAmount > (wallet.devnetSolBalance - 0.001).coerceAtLeast(0.0)) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            solToUsdcSwapStateFlow.value = swapState.copy(
                errorMessage = "Enter a valid SOL amount leaving at least 0.002 SOL for network fees."
            )
            return
        }
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA signing.")
            return
        }

        viewModelScope.launch {
            solToUsdcSwapStateFlow.value = swapState.copy(isExecuting = true, errorMessage = null)
            prefsStore.saveWalletState(wallet.copy(isBusy = true))

            val lamports = (solAmount * 1_000_000_000.0).roundToLong().coerceAtLeast(1L).toString()
            val freshQuote = solanaManager.fetchJupiterSwapQuote(
                inputMint = SolanaDevnetManager.WRAPPED_SOL_MINT,
                outputMint = SolanaCluster.MAINNET_BETA.usdcMint,
                amountAtomic = lamports,
                outputDecimals = 6,
                slippageBps = 100
            ) ?: swapState.quote

            val rawQuote = freshQuote?.rawQuoteJson
            if (rawQuote.isNullOrBlank()) {
                prefsStore.saveWalletState(wallet.copy(isBusy = false))
                solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(
                    isExecuting = false,
                    errorMessage = "Failed to fetch live Jupiter SOL → USDC quote. Try again."
                )
                soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                return@launch
            }

            when (val outcome = solanaManager.executeJupiterSwapViaMwa(
                sender = sender,
                cluster = SolanaCluster.MAINNET_BETA,
                customRpcUrl = state.snapshot.customRpcUrl,
                authToken = wallet.authToken,
                userPublicKeyBase58 = wallet.publicKeyBase58,
                quoteResponseJson = rawQuote
            )) {
                is WalletActionOutcome.TxConfirmed -> {
                    val estUsdc = freshQuote.outUiAmount
                    val spot = if (solAmount > 0.0 && estUsdc > 0.0) estUsdc / solAmount else state.solPriceUsdc
                    val record = TradeRecord(
                        id = UUID.randomUUID().toString(),
                        side = TradeSide.SELL,
                        tokenSymbol = "SOL→USDC",
                        usdcAmount = estUsdc,
                        tokenAmount = solAmount,
                        spotPriceUsdc = spot,
                        fillPriceUsdc = spot,
                        slippagePct = freshQuote.priceImpactPct,
                        timestampMillis = System.currentTimeMillis(),
                        devnetTxSignature = outcome.signature
                    )
                    prefsStore.saveAccountSnapshot(
                        state.snapshot.copy(
                            tradeHistory = (listOf(record) + state.snapshot.tradeHistory).take(100)
                        )
                    )
                    prefsStore.saveWalletState(
                        wallet.copy(
                            cluster = SolanaCluster.MAINNET_BETA,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "Converted ${String.format(Locale.US, "%.4f", solAmount)} SOL → ~${com.example.ui.components.Formatters.formatUsdc(estUsdc)}"
                        )
                    )
                    solToUsdcSwapStateFlow.value = SolToUsdcSwapState()
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("Converted SOL → ~${com.example.ui.components.Formatters.formatUsdc(estUsdc)}! Updating balance…")
                    syncConnectedWalletPortfolio()
                    delay(2_500L)
                    syncConnectedWalletPortfolio()
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(
                        isExecuting = false,
                        errorMessage = outcome.message
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(
                        isExecuting = false,
                        errorMessage = outcome.message
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                else -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false))
                    solToUsdcSwapStateFlow.value = solToUsdcSwapStateFlow.value.copy(isExecuting = false)
                }
            }
        }
    }

    fun executeBuy(sender: ActivityResultSender?) {
        val state = uiState.value
        val token = state.activeToken
        if (token == null) {
            postBanner("Waiting for live CoinGecko token data.")
            return
        }
        val wallet = state.walletState
        val requestedUsdc = state.selectedOrderUsdc
        if (!wallet.isConnected) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            insufficientBalanceDialogFlow.value = InsufficientBalanceDialogState(
                side = TradeSide.BUY,
                tokenSymbol = token.symbol,
                assetLabel = "USDC",
                requiredAmountUsdc = requestedUsdc,
                availableAmountUsdc = 0.0,
                availableSolBalance = 0.0,
                solPriceUsdc = state.solPriceUsdc,
                activeCluster = wallet.cluster,
                crossClusterSolHint = state.crossClusterSolHint,
                isWalletConnected = false
            )
            return
        }
        if (wallet.isReadOnly || wallet.publicKeyBase58.isNullOrBlank()) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            postBanner("Watch-only wallet cannot sign. Connect MWA / Seeker wallet to swap.")
            return
        }
        if (state.availableUsdc + 0.0001 < requestedUsdc) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            insufficientBalanceDialogFlow.value = InsufficientBalanceDialogState(
                side = TradeSide.BUY,
                tokenSymbol = token.symbol,
                assetLabel = "USDC",
                requiredAmountUsdc = requestedUsdc,
                availableAmountUsdc = state.availableUsdc,
                availableSolBalance = wallet.devnetSolBalance,
                solPriceUsdc = state.solPriceUsdc,
                activeCluster = wallet.cluster,
                crossClusterSolHint = state.crossClusterSolHint,
                isWalletConnected = true
            )
            return
        }
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA signing.")
            return
        }

        viewModelScope.launch {
            prefsStore.saveWalletState(wallet.copy(isBusy = true))
            val cluster = wallet.cluster
            val customRpc = state.snapshot.customRpcUrl

            val outcome: WalletActionOutcome
            val outTokensFromQuote: Double?
            if (cluster == SolanaCluster.MAINNET_BETA) {
                val atomicUsdc = (requestedUsdc * 1_000_000.0).roundToLong().coerceAtLeast(1L).toString()
                val quote = solanaManager.fetchJupiterSwapQuote(
                    inputMint = SolanaCluster.MAINNET_BETA.usdcMint,
                    outputMint = token.mintAddress,
                    amountAtomic = atomicUsdc,
                    outputDecimals = token.decimals,
                    slippageBps = 100
                )
                val rawQuote = quote?.rawQuoteJson
                if (rawQuote.isNullOrBlank()) {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner("No Jupiter USDC → ${token.symbol} route available right now.")
                    return@launch
                }
                outTokensFromQuote = quote.outUiAmount
                outcome = solanaManager.executeJupiterSwapViaMwa(
                    sender = sender,
                    cluster = cluster,
                    customRpcUrl = customRpc,
                    authToken = wallet.authToken,
                    userPublicKeyBase58 = wallet.publicKeyBase58,
                    quoteResponseJson = rawQuote
                )
            } else {
                outTokensFromQuote = null
                val riskSummary = if (state.snapshot.riskConfig.enabled) {
                    "SL=${state.snapshot.riskConfig.stopLossPct.toInt()}%:TP=${state.snapshot.riskConfig.takeProfitPct.toInt()}%"
                } else {
                    null
                }
                outcome = solanaManager.signAndSendOnChainOrderMemo(
                    sender = sender,
                    cluster = cluster,
                    customRpcUrl = customRpc,
                    authToken = wallet.authToken,
                    sideLabel = "BUY",
                    tokenSymbol = token.symbol,
                    tokenMint = token.mintAddress,
                    usdcAmount = requestedUsdc,
                    spotPrice = token.priceUsdc,
                    riskSummary = riskSummary
                )
            }

            when (outcome) {
                is WalletActionOutcome.TxConfirmed -> {
                    val estTokens = outTokensFromQuote ?: if (token.priceUsdc > 0) requestedUsdc / token.priceUsdc else 0.0
                    val record = TradeRecord(
                        id = UUID.randomUUID().toString(),
                        side = TradeSide.BUY,
                        tokenSymbol = token.symbol,
                        usdcAmount = requestedUsdc,
                        tokenAmount = estTokens,
                        spotPriceUsdc = token.priceUsdc,
                        fillPriceUsdc = token.priceUsdc,
                        slippagePct = state.estimatedSlippagePct,
                        timestampMillis = System.currentTimeMillis(),
                        devnetTxSignature = outcome.signature
                    )
                    val marker = buildEnteredMarker(
                        tokenId = token.id,
                        tokenSymbol = token.symbol,
                        side = TradeSide.BUY,
                        entryPrice = token.priceUsdc,
                        usdcAmount = requestedUsdc,
                        riskConfig = state.snapshot.riskConfig,
                        txSignature = outcome.signature
                    )
                    prefsStore.saveAccountSnapshot(
                        state.snapshot.copy(
                            tradeHistory = (listOf(record) + state.snapshot.tradeHistory).take(100),
                            tradeMarkers = (listOf(marker) + state.snapshot.tradeMarkers).take(40)
                        )
                    )
                    prefsStore.saveWalletState(
                        wallet.copy(
                            cluster = cluster,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "${cluster.label} Buy Confirmed: ${outcome.signature.take(8)}…"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.BUY_BLIP)
                    postBanner("${cluster.label} BUY signed: ${outcome.signature.take(8)}…")
                    syncConnectedWalletPortfolio()
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                else -> prefsStore.saveWalletState(wallet.copy(isBusy = false))
            }
        }
    }

    fun executeSell(
        sender: ActivityResultSender?,
        targetMintAddress: String? = null,
        closeEntireHolding: Boolean = false
    ) {
        val state = uiState.value
        val wallet = state.walletState
        val token = if (targetMintAddress != null) {
            state.tokens.firstOrNull { it.mintAddress.equals(targetMintAddress, ignoreCase = true) }
        } else {
            state.activeToken
        }

        val holding = if (targetMintAddress != null) {
            wallet.holdings.firstOrNull { it.mintAddress.equals(targetMintAddress, ignoreCase = true) }
        } else {
            token?.let { tok ->
                wallet.holdings.firstOrNull { it.mintAddress.equals(tok.mintAddress, ignoreCase = true) }
            }
        }

        val targetSymbol = holding?.symbol ?: token?.symbol ?: "SPL"
        val targetMint = holding?.mintAddress ?: token?.mintAddress ?: ""
        val targetDecimals = holding?.decimals ?: token?.decimals ?: 6
        val spotPrice = holding?.usdcPrice ?: token?.priceUsdc ?: 0.0
        val sellPct = if (closeEntireHolding) 100.0 else state.sellPercentOverride
        val isNativeSolTarget = targetSymbol.equals("SOL", ignoreCase = true) && (holding == null || holding.uiAmount <= 0.0)
        val heldTokens = if (isNativeSolTarget) wallet.devnetSolBalance else (holding?.uiAmount ?: 0.0)
        val heldValueUsdc = if (isNativeSolTarget) wallet.devnetSolBalance * spotPrice else (holding?.usdcValue ?: 0.0)

        val effectiveSellUsdc = when {
            sellPct != null && heldValueUsdc > 0.0 ->
                (heldValueUsdc * (sellPct / 100.0)).coerceAtLeast(1.0)
            sellPct != null ->
                (state.selectedOrderUsdc * (sellPct / 100.0)).coerceAtLeast(1.0)
            else -> state.selectedOrderUsdc
        }

        if (!wallet.isConnected) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            insufficientBalanceDialogFlow.value = InsufficientBalanceDialogState(
                side = TradeSide.SELL,
                tokenSymbol = targetSymbol,
                assetLabel = targetSymbol,
                requiredAmountUsdc = effectiveSellUsdc,
                availableAmountUsdc = 0.0,
                availableTokenAmount = 0.0,
                availableSolBalance = 0.0,
                solPriceUsdc = state.solPriceUsdc,
                activeCluster = wallet.cluster,
                crossClusterSolHint = state.crossClusterSolHint,
                isWalletConnected = false
            )
            return
        }
        if (wallet.isReadOnly || wallet.publicKeyBase58.isNullOrBlank()) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            postBanner("Watch-only wallet cannot sign. Connect MWA / Seeker wallet to swap.")
            return
        }
        if (heldTokens <= 0.0 || heldValueUsdc <= 0.01 || (!closeEntireHolding && effectiveSellUsdc > heldValueUsdc + 0.01)) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            insufficientBalanceDialogFlow.value = InsufficientBalanceDialogState(
                side = TradeSide.SELL,
                tokenSymbol = targetSymbol,
                assetLabel = targetSymbol,
                requiredAmountUsdc = effectiveSellUsdc,
                availableAmountUsdc = heldValueUsdc,
                availableTokenAmount = heldTokens,
                availableSolBalance = wallet.devnetSolBalance,
                solPriceUsdc = state.solPriceUsdc,
                activeCluster = wallet.cluster,
                crossClusterSolHint = state.crossClusterSolHint,
                isWalletConnected = true
            )
            return
        }
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA signing.")
            return
        }

        viewModelScope.launch {
            prefsStore.saveWalletState(wallet.copy(isBusy = true))
            val cluster = wallet.cluster
            val customRpc = state.snapshot.customRpcUrl

            val sellTokenAmount = when {
                closeEntireHolding -> heldTokens
                sellPct != null -> heldTokens * (sellPct / 100.0)
                spotPrice > 0.0 -> (effectiveSellUsdc / spotPrice).coerceAtMost(heldTokens)
                else -> 0.0
            }.let { raw ->
                if (isNativeSolTarget) (raw).coerceAtMost((heldTokens - 0.005).coerceAtLeast(0.0)) else raw
            }

            val outcome: WalletActionOutcome
            val outUsdcFromQuote: Double?
            if (cluster == SolanaCluster.MAINNET_BETA) {
                val effectiveMint = if (isNativeSolTarget) SolanaDevnetManager.WRAPPED_SOL_MINT else targetMint
                val effectiveDecimals = if (isNativeSolTarget) 9 else targetDecimals
                val atomicIn = (sellTokenAmount * 10.0.pow(effectiveDecimals)).roundToLong().coerceAtLeast(1L).toString()
                val quote = solanaManager.fetchJupiterSwapQuote(
                    inputMint = effectiveMint,
                    outputMint = SolanaCluster.MAINNET_BETA.usdcMint,
                    amountAtomic = atomicIn,
                    outputDecimals = 6,
                    slippageBps = 100
                )
                val rawQuote = quote?.rawQuoteJson
                if (rawQuote.isNullOrBlank()) {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner("No Jupiter $targetSymbol → USDC route available right now.")
                    return@launch
                }
                outUsdcFromQuote = quote.outUiAmount
                outcome = solanaManager.executeJupiterSwapViaMwa(
                    sender = sender,
                    cluster = cluster,
                    customRpcUrl = customRpc,
                    authToken = wallet.authToken,
                    userPublicKeyBase58 = wallet.publicKeyBase58,
                    quoteResponseJson = rawQuote
                )
            } else {
                outUsdcFromQuote = null
                val riskSummary = if (state.snapshot.riskConfig.enabled) {
                    val pctSuffix = sellPct?.let { ":SELL=${it.toInt()}%" } ?: ""
                    "SL=${state.snapshot.riskConfig.stopLossPct.toInt()}%:TP=${state.snapshot.riskConfig.takeProfitPct.toInt()}%$pctSuffix"
                } else {
                    sellPct?.let { "SELL=${it.toInt()}%" }
                }
                outcome = solanaManager.signAndSendOnChainOrderMemo(
                    sender = sender,
                    cluster = cluster,
                    customRpcUrl = customRpc,
                    authToken = wallet.authToken,
                    sideLabel = "SELL",
                    tokenSymbol = targetSymbol,
                    tokenMint = targetMint,
                    usdcAmount = effectiveSellUsdc,
                    spotPrice = spotPrice,
                    riskSummary = riskSummary
                )
            }

            when (outcome) {
                is WalletActionOutcome.TxConfirmed -> {
                    val finalUsdc = outUsdcFromQuote ?: effectiveSellUsdc
                    val record = TradeRecord(
                        id = UUID.randomUUID().toString(),
                        side = TradeSide.SELL,
                        tokenSymbol = targetSymbol,
                        usdcAmount = finalUsdc,
                        tokenAmount = sellTokenAmount,
                        spotPriceUsdc = spotPrice,
                        fillPriceUsdc = spotPrice,
                        slippagePct = state.estimatedSlippagePct,
                        timestampMillis = System.currentTimeMillis(),
                        devnetTxSignature = outcome.signature
                    )
                    val marker = buildEnteredMarker(
                        tokenId = holding?.tokenId ?: token?.id ?: targetMint,
                        tokenSymbol = targetSymbol,
                        side = TradeSide.SELL,
                        entryPrice = spotPrice,
                        usdcAmount = finalUsdc,
                        riskConfig = state.snapshot.riskConfig,
                        txSignature = outcome.signature
                    )
                    prefsStore.saveAccountSnapshot(
                        state.snapshot.copy(
                            tradeHistory = (listOf(record) + state.snapshot.tradeHistory).take(100),
                            tradeMarkers = (listOf(marker) + state.snapshot.tradeMarkers).take(40)
                        )
                    )
                    prefsStore.saveWalletState(
                        wallet.copy(
                            cluster = cluster,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "${cluster.label} Sell Confirmed: ${outcome.signature.take(8)}…"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.SELL_CHIME)
                    postBanner("${cluster.label} SELL signed: ${outcome.signature.take(8)}…")
                    syncConnectedWalletPortfolio()
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                else -> prefsStore.saveWalletState(wallet.copy(isBusy = false))
            }
        }
    }

    fun connectWallet(sender: ActivityResultSender?) {
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA connection.")
            return
        }
        viewModelScope.launch {
            val current = uiState.value.walletState
            prefsStore.saveWalletState(current.copy(isBusy = true))
            when (val outcome = solanaManager.connectWallet(sender, current.cluster, current.authToken)) {
                is WalletActionOutcome.Connected -> {
                    val avail = solanaManager.inspectDeviceWalletAvailability(getApplication(), current.cluster)
                    prefsStore.saveWalletState(outcome.walletState.copy(walletAvailabilityLabel = avail))
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("Connected: ${outcome.walletState.shortAddress}")
                    syncConnectedWalletPortfolio()
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(
                        current.copy(
                            isBusy = false,
                            statusMessage = outcome.message
                        )
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(
                        current.copy(
                            isBusy = false,
                            statusMessage = outcome.message
                        )
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                else -> Unit
            }
        }
    }

    fun connectWatchWallet(rawAddressOrDomain: String) {
        viewModelScope.launch {
            val current = uiState.value.walletState
            prefsStore.saveWalletState(current.copy(isBusy = true))
            val res = solanaManager.resolveWalletAddressInput(rawAddressOrDomain)
            if (res.isFailure) {
                val msg = res.exceptionOrNull()?.message ?: "Invalid Solana address."
                prefsStore.saveWalletState(current.copy(isBusy = false, statusMessage = msg))
                soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                postBanner(msg)
                return@launch
            }
            val pubKey = res.getOrThrow()
            val label = if (rawAddressOrDomain.trim().endsWith(".sol", ignoreCase = true)) {
                rawAddressOrDomain.trim()
            } else {
                "Watched Wallet"
            }
            prefsStore.saveWalletState(
                current.copy(
                    isConnected = true,
                    isReadOnly = true,
                    publicKeyBase58 = pubKey,
                    walletName = label,
                    authToken = null,
                    isBusy = false,
                    statusMessage = "Watching $label on ${current.cluster.label}"
                )
            )
            soundCueManager.playCue(SoundCueType.WIN_FANFARE)
            postBanner("Synced live wallet: ${pubKey.take(4)}…${pubKey.takeLast(4)}")
            syncConnectedWalletPortfolio()
        }
    }

    fun switchCluster(cluster: SolanaCluster) {
        viewModelScope.launch {
            val snap = uiState.value.snapshot
            prefsStore.saveAccountSnapshot(snap.copy(preferredCluster = cluster))
            val avail = solanaManager.inspectDeviceWalletAvailability(getApplication(), cluster)
            val prevWallet = uiState.value.walletState
            val clusterChanged = prevWallet.cluster != cluster
            val updatedWallet = prevWallet.copy(
                cluster = cluster,
                authToken = if (clusterChanged) null else prevWallet.authToken,
                walletAvailabilityLabel = avail,
                statusMessage = "Active Network: Solana ${cluster.label}"
            )
            prefsStore.saveWalletState(updatedWallet)
            crossClusterSolHintFlow.value = null
            soundCueManager.playCue(SoundCueType.DIAL_TICK)
            postBanner("Switched to Solana ${cluster.label}")
            refreshJupiterQuotePreview()
            if (updatedWallet.isConnected) {
                syncConnectedWalletPortfolio()
            }
        }
    }

    fun syncConnectedWalletPortfolio() {
        val wallet = uiState.value.walletState
        val pubKey = wallet.publicKeyBase58
        if (!wallet.isConnected || pubKey.isNullOrBlank()) return

        viewModelScope.launch {
            val activeCluster = wallet.cluster
            val customRpc = uiState.value.snapshot.customRpcUrl
            val sync = solanaManager.fetchOnChainPortfolio(
                publicKeyBase58 = pubKey,
                cluster = activeCluster,
                customRpcUrl = customRpc,
                knownTokens = tokensFlow.value,
                tokenPriceFetcher = marketRepository::fetchLiveTokenPricesByMints
            )
            val latestWallet = uiState.value.walletState.copy(
                cluster = activeCluster,
                isBusy = false,
                devnetSolBalance = sync.solBalance,
                usdcBalance = sync.usdcBalance,
                skrBalance = sync.skrBalance,
                hasSeekerGenesisToken = sync.hasSeekerGenesisToken,
                seekerGenesisMint = sync.seekerGenesisMint,
                holdings = sync.holdings,
                recentTxs = sync.recentTxs,
                statusMessage = sync.errorMessage ?: uiState.value.walletState.statusMessage
            )
            prefsStore.saveWalletState(latestWallet)
            val totalEquity = sync.usdcBalance + (sync.solBalance * uiState.value.solPriceUsdc) + sync.holdings.sumOf { it.usdcValue }
            WidgetSnapshotStore.savePortfolioSummary(
                context = getApplication(),
                devnetEquityUsdc = totalEquity,
                walletConnected = true
            )
            PocketDexAlertWidgetProvider.refreshAllWidgets(getApplication())

            // Detect SOL on the opposite cluster if active cluster has no SOL
            if (sync.solBalance <= 0.0005 && sync.usdcBalance <= 0.01) {
                val otherCluster = if (activeCluster == SolanaCluster.MAINNET_BETA) {
                    SolanaCluster.DEVNET
                } else {
                    SolanaCluster.MAINNET_BETA
                }
                val otherSol = solanaManager.fetchSolBalanceForCluster(pubKey, otherCluster, customRpc)
                if (otherSol != null && otherSol > 0.001) {
                    crossClusterSolHintFlow.value = CrossClusterSolHint(otherCluster, otherSol)
                } else {
                    crossClusterSolHintFlow.value = null
                }
            } else {
                crossClusterSolHintFlow.value = null
            }
        }
    }

    fun disconnectWallet() {
        viewModelScope.launch {
            val cluster = uiState.value.walletState.cluster
            val avail = solanaManager.inspectDeviceWalletAvailability(getApplication(), cluster)
            crossClusterSolHintFlow.value = null
            prefsStore.saveWalletState(
                WalletState(
                    cluster = cluster,
                    walletAvailabilityLabel = avail
                )
            )
            soundCueManager.playCue(SoundCueType.SELL_CHIME)
            postBanner("Solana wallet disconnected")
        }
    }

    fun requestDevnetSolAirdrop() {
        val wallet = uiState.value.walletState
        val pubKey = wallet.publicKeyBase58
        if (pubKey == null) {
            postBanner("Connect a Solana wallet first to request Devnet SOL.")
            return
        }
        viewModelScope.launch {
            prefsStore.saveWalletState(wallet.copy(isBusy = true))
            val customRpc = uiState.value.snapshot.customRpcUrl
            val sig = solanaManager.requestDevnetAirdrop(pubKey, customRpc)
            if (sig != null) {
                delay(2_000L)
                syncConnectedWalletPortfolio()
                prefsStore.saveWalletState(
                    uiState.value.walletState.copy(
                        isBusy = false,
                        lastTxSignature = sig,
                        statusMessage = "Devnet 1 SOL airdrop confirmed: ${sig.take(8)}…"
                    )
                )
                soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                postBanner("Devnet 1 SOL airdrop submitted")
            } else {
                prefsStore.saveWalletState(
                    uiState.value.walletState.copy(
                        isBusy = false,
                        statusMessage = "Devnet faucet rate-limited; retry shortly"
                    )
                )
                soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                postBanner("Devnet faucet rate-limited; retry shortly")
            }
        }
    }

    fun claimMilestoneReward(milestone: Milestone, sender: ActivityResultSender?) {
        if (!milestone.isUnlocked || milestone.isClaimed) return
        val wallet = uiState.value.walletState
        if (!wallet.canSignTransactions) {
            postBanner("Connect an MWA / Seeker signing wallet to attest this milestone on-chain.")
            return
        }
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA signing.")
            return
        }
        viewModelScope.launch {
            prefsStore.saveWalletState(wallet.copy(isBusy = true))
            when (val outcome = solanaManager.signAndSendMilestoneClaim(
                sender = sender,
                cluster = wallet.cluster,
                customRpcUrl = uiState.value.snapshot.customRpcUrl,
                authToken = wallet.authToken,
                milestoneId = milestone.id,
                milestoneTitle = milestone.title
            )) {
                is WalletActionOutcome.TxConfirmed -> {
                    val updatedMap = uiState.value.snapshot.claimedMilestoneSignatures + (milestone.id to outcome.signature)
                    prefsStore.saveAccountSnapshot(
                        uiState.value.snapshot.copy(claimedMilestoneSignatures = updatedMap)
                    )
                    prefsStore.saveWalletState(
                        uiState.value.walletState.copy(
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "Milestone attested on Solana ${wallet.cluster.label}"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("On-chain attestation confirmed: ${outcome.signature.take(8)}…")
                    syncConnectedWalletPortfolio()
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(
                        uiState.value.walletState.copy(isBusy = false, statusMessage = outcome.message)
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(
                        uiState.value.walletState.copy(isBusy = false, statusMessage = outcome.message)
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                else -> Unit
            }
        }
    }

    fun toggleMasterAudio() {
        val current = uiState.value.snapshot.audioConfig
        val updated = current.copy(masterEnabled = !current.masterEnabled)
        updateAudioConfig(updated)
        if (updated.masterEnabled) {
            soundCueManager.playCue(SoundCueType.DIAL_TICK, updated)
        }
    }

    fun updateAudioConfig(newConfig: AudioConfig) {
        soundCueManager.updateConfig(newConfig)
        viewModelScope.launch {
            prefsStore.saveAccountSnapshot(
                uiState.value.snapshot.copy(audioConfig = newConfig)
            )
        }
    }

    fun previewAudioCue(cue: SoundCueType) {
        soundCueManager.playCue(cue, uiState.value.snapshot.audioConfig)
    }

    fun setSynthMode(mode: SynthMode) {
        val updated = uiState.value.snapshot.audioConfig.copy(synthMode = mode)
        updateAudioConfig(updated)
        soundCueManager.playCue(SoundCueType.BUY_BLIP, updated)
    }

    fun setMarketCategory(category: String) {
        if (selectedCategoryFlow.value == category) return
        selectedCategoryFlow.value = category
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        refreshMarkets(silent = false)
    }

    fun setMarketSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setLeaderboardPeriod(period: LeaderboardPeriod) {
        leaderboardPeriodFlow.value = period
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
    }

    fun saveRpcAndProxyConfig(customRpcUrl: String, proxyBaseUrl: String) {
        viewModelScope.launch {
            val trimmedRpc = customRpcUrl.trim()
            val trimmedProxy = proxyBaseUrl.trim()
            prefsStore.saveAccountSnapshot(
                uiState.value.snapshot.copy(
                    customRpcUrl = trimmedRpc,
                    proxyBaseUrl = trimmedProxy
                )
            )
            postBanner("Network endpoints saved — refreshing live data")
            refreshMarkets()
            if (uiState.value.walletState.isConnected) {
                syncConnectedWalletPortfolio()
            }
        }
    }

    fun updateRiskConfig(newRisk: RiskConfig) {
        val sanitized = RiskConfig(
            enabled = newRisk.enabled,
            stopLossPct = newRisk.stopLossPct.coerceIn(0.5, 90.0),
            takeProfitPct = newRisk.takeProfitPct.coerceIn(0.5, 500.0)
        )
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        viewModelScope.launch {
            prefsStore.saveAccountSnapshot(
                uiState.value.snapshot.copy(riskConfig = sanitized)
            )
        }
    }

    fun updateVolatilityAlertConfig(config: VolatilityAlertConfig) {
        val sanitized = config.copy(
            thresholdPct = config.thresholdPct.coerceIn(3.0, 200.0)
        )
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        viewModelScope.launch {
            prefsStore.saveAccountSnapshot(
                uiState.value.snapshot.copy(volatilityAlertConfig = sanitized)
            )
            val topMover = gainersLosersFlow.value.maxByOrNull { kotlin.math.abs(it.change24hPct) }
            if (topMover != null) {
                WidgetSnapshotStore.saveTopMover(
                    context = getApplication(),
                    tokenId = topMover.tokenId,
                    symbol = topMover.symbol,
                    name = topMover.name,
                    priceUsd = topMover.priceUsd,
                    change24hPct = topMover.change24hPct,
                    thresholdPct = sanitized.thresholdPct
                )
                PocketDexAlertWidgetProvider.refreshAllWidgets(getApplication())
            }
        }
    }

    fun triggerTestLockscreenAlert(mover: MarketMoverItem? = null) {
        val target = mover ?: gainersLosersFlow.value.firstOrNull() ?: uiState.value.activeToken?.let {
            MarketMoverItem(
                tokenId = it.id,
                symbol = it.symbol,
                name = it.name,
                priceUsd = it.priceUsdc,
                change24hPct = it.change24hPct,
                volume24hUsd = it.volume24hUsd,
                mintAddress = it.mintAddress,
                iconUrl = it.iconUrl
            )
        }
        if (target == null) {
            postBanner("Syncing live CoinGecko movers first…")
            refreshGainersLosers(postLockscreenNotification = true)
            return
        }
        val config = uiState.value.snapshot.volatilityAlertConfig
        WidgetSnapshotStore.saveTopMover(
            context = getApplication(),
            tokenId = target.tokenId,
            symbol = target.symbol,
            name = target.name,
            priceUsd = target.priceUsd,
            change24hPct = target.change24hPct,
            thresholdPct = config.thresholdPct
        )
        PocketDexAlertWidgetProvider.refreshAllWidgets(getApplication())
        val posted = LockscreenAlertNotifier.postVolatilityAlert(
            context = getApplication(),
            mover = target,
            autoLaunchMwa = config.autoLaunchMwaFromWidget
        )
        if (posted) {
            soundCueManager.playCue(SoundCueType.WIN_FANFARE)
            postBanner("Lockscreen Alert triggered for ${target.symbol} (${String.format(Locale.US, "%+.1f%%", target.change24hPct)})")
        } else {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            postBanner("Enable Notifications permission to preview Lockscreen Alert banner.")
        }
    }

    fun executeCategoryBasket(
        sender: ActivityResultSender?,
        basket: CategoryBasketPreset,
        totalUsdc: Double
    ) {
        val state = uiState.value
        val wallet = state.walletState
        val sanitizedUsdc = totalUsdc.coerceIn(5.0, 25_000.0)
        if (!wallet.isConnected) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            insufficientBalanceDialogFlow.value = InsufficientBalanceDialogState(
                side = TradeSide.BUY,
                tokenSymbol = "${basket.categoryName} Basket",
                assetLabel = "USDC",
                requiredAmountUsdc = sanitizedUsdc,
                availableAmountUsdc = 0.0,
                availableSolBalance = 0.0,
                solPriceUsdc = state.solPriceUsdc,
                activeCluster = wallet.cluster,
                crossClusterSolHint = state.crossClusterSolHint,
                isWalletConnected = false,
                isBasket = true
            )
            return
        }
        if (wallet.isReadOnly || wallet.publicKeyBase58.isNullOrBlank()) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            postBanner("Watch-only wallet cannot sign. Connect MWA / Seeker wallet to execute basket.")
            return
        }
        if (state.availableUsdc + 0.0001 < sanitizedUsdc) {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
            insufficientBalanceDialogFlow.value = InsufficientBalanceDialogState(
                side = TradeSide.BUY,
                tokenSymbol = "${basket.categoryName} Basket",
                assetLabel = "USDC",
                requiredAmountUsdc = sanitizedUsdc,
                availableAmountUsdc = state.availableUsdc,
                availableSolBalance = wallet.devnetSolBalance,
                solPriceUsdc = state.solPriceUsdc,
                activeCluster = wallet.cluster,
                crossClusterSolHint = state.crossClusterSolHint,
                isWalletConnected = true,
                isBasket = true
            )
            return
        }
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA signing.")
            return
        }
        val legsSummary = basket.constituents.joinToString(",") { "${it.symbol}:${it.weightPct}%" }
        val riskSummary = if (state.snapshot.riskConfig.enabled) {
            "SL=${state.snapshot.riskConfig.stopLossPct.toInt()}%:TP=${state.snapshot.riskConfig.takeProfitPct.toInt()}%"
        } else {
            null
        }

        viewModelScope.launch {
            prefsStore.saveWalletState(wallet.copy(isBusy = true))
            val cluster = wallet.cluster
            val outcome: WalletActionOutcome
            if (cluster == SolanaCluster.MAINNET_BETA) {
                val legQuotes = basket.constituents.mapNotNull { leg ->
                    val legUsdc = sanitizedUsdc * (leg.weightPct / 100.0)
                    if (leg.mintAddress.isBlank() || legUsdc < 0.5) return@mapNotNull null
                    val atomicUsdc = (legUsdc * 1_000_000.0).roundToLong().coerceAtLeast(1L).toString()
                    solanaManager.fetchJupiterSwapQuote(
                        inputMint = SolanaCluster.MAINNET_BETA.usdcMint,
                        outputMint = leg.mintAddress,
                        amountAtomic = atomicUsdc,
                        outputDecimals = 6,
                        slippageBps = 150
                    )?.rawQuoteJson
                }
                if (legQuotes.isEmpty()) {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner("Unable to build Jupiter routes for ${basket.categoryName} Basket.")
                    return@launch
                }
                outcome = solanaManager.executeMultiJupiterSwapsViaMwa(
                    sender = sender,
                    cluster = cluster,
                    customRpcUrl = state.snapshot.customRpcUrl,
                    authToken = wallet.authToken,
                    userPublicKeyBase58 = wallet.publicKeyBase58,
                    quoteResponseJsons = legQuotes
                )
            } else {
                outcome = solanaManager.signAndSendCategoryBasketOrder(
                    sender = sender,
                    customRpcUrl = state.snapshot.customRpcUrl,
                    authToken = wallet.authToken,
                    categoryName = basket.categoryName,
                    totalUsdc = sanitizedUsdc,
                    legsSummary = legsSummary,
                    riskSummary = riskSummary
                )
            }

            when (outcome) {
                is WalletActionOutcome.TxConfirmed -> {
                    val basketRecords = basket.constituents.map { leg ->
                        val legUsdc = sanitizedUsdc * (leg.weightPct / 100.0)
                        val legTokens = if (leg.priceUsdc > 0.0) legUsdc / leg.priceUsdc else 0.0
                        TradeRecord(
                            id = UUID.randomUUID().toString(),
                            side = TradeSide.BUY,
                            tokenSymbol = "${leg.symbol} (${basket.categoryName})",
                            usdcAmount = legUsdc,
                            tokenAmount = legTokens,
                            spotPriceUsdc = leg.priceUsdc,
                            fillPriceUsdc = leg.priceUsdc,
                            slippagePct = 0.35,
                            timestampMillis = System.currentTimeMillis(),
                            devnetTxSignature = outcome.signature
                        )
                    }
                    prefsStore.saveAccountSnapshot(
                        state.snapshot.copy(
                            tradeHistory = (basketRecords + state.snapshot.tradeHistory).take(100)
                        )
                    )
                    prefsStore.saveWalletState(
                        wallet.copy(
                            cluster = cluster,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "CategoryBasket ${basket.categoryName} Signed on ${cluster.label}"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("${basket.categoryName} Basket Signed on ${cluster.label} (${outcome.signature.take(8)}…)")
                    syncConnectedWalletPortfolio()
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(wallet.copy(isBusy = false, statusMessage = outcome.message))
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                else -> prefsStore.saveWalletState(wallet.copy(isBusy = false))
            }
        }
    }

    fun handleWidgetDeepLink(
        tokenId: String?,
        autoMwa: Boolean,
        sender: ActivityResultSender?
    ) {
        viewModelScope.launch {
            if (!tokenId.isNullOrBlank()) {
                val match = tokensFlow.value.firstOrNull {
                    it.id.equals(tokenId, ignoreCase = true) || it.symbol.equals(tokenId, ignoreCase = true)
                }
                if (match != null) {
                    selectToken(match.id)
                } else {
                    selectedTokenIdFlow.value = tokenId
                }
            }
            if (autoMwa) {
                val wallet = uiState.value.walletState
                if (!wallet.canSignTransactions && sender != null) {
                    connectWallet(sender)
                } else {
                    val activeSym = uiState.value.activeToken?.symbol ?: tokenId ?: "Token"
                    postBanner("Widget Fast-Trade Ready: $activeSym on Solana Devnet")
                }
            }
        }
    }

    fun clearActiveTokenMarkers() {
        val tok = uiState.value.activeToken ?: return
        viewModelScope.launch {
            val remaining = uiState.value.snapshot.tradeMarkers.filterNot {
                it.tokenId == tok.id || it.tokenSymbol.equals(tok.symbol, ignoreCase = true)
            }
            prefsStore.saveAccountSnapshot(
                uiState.value.snapshot.copy(tradeMarkers = remaining)
            )
            postBanner("Cleared ${tok.symbol} trade markers")
        }
    }

    private fun buildEnteredMarker(
        tokenId: String,
        tokenSymbol: String,
        side: TradeSide,
        entryPrice: Double,
        usdcAmount: Double,
        riskConfig: RiskConfig,
        txSignature: String?
    ): EnteredTradeMarker {
        return EnteredTradeMarker(
            id = UUID.randomUUID().toString(),
            tokenId = tokenId,
            tokenSymbol = tokenSymbol,
            side = side,
            entryPriceUsdc = entryPrice,
            stopLossPriceUsdc = riskConfig.stopLossPriceFor(entryPrice, side),
            takeProfitPriceUsdc = riskConfig.takeProfitPriceFor(entryPrice, side),
            usdcAmount = usdcAmount,
            timestampSec = System.currentTimeMillis() / 1000L,
            txSignature = txSignature
        )
    }

    private fun postBanner(message: String) {
        feedbackBannerFlow.value = message
        viewModelScope.launch {
            delay(3_600L)
            if (feedbackBannerFlow.value == message) {
                feedbackBannerFlow.value = null
            }
        }
    }

    private data class MarketSelectionBundle(
        val tokens: List<TokenPairUsdc>,
        val categories: List<MarketCategory>,
        val tokenId: String,
        val timeframe: ChartTimeframe,
        val candles: List<CandlePoint>
    )

    private data class FilterBundle(
        val sizeIndex: Int,
        val customOrderUsdc: Double?,
        val sellPercentOverride: Double?,
        val feedSource: String,
        val isRefreshing: Boolean,
        val category: String,
        val query: String
    )

    private data class BannerDialogBundle(
        val feedbackBanner: String?,
        val insufficientBalanceDialog: InsufficientBalanceDialogState?,
        val solToUsdcSwapState: SolToUsdcSwapState,
        val crossClusterSolHint: CrossClusterSolHint?
    )

    private data class LiveDataBundle(
        val quote: SwapQuotePreview?,
        val poolTrades: List<PoolTradeEntry>,
        val marketError: String?,
        val leaderboardPeriod: LeaderboardPeriod,
        val feedbackBanner: String?,
        val insufficientBalanceDialog: InsufficientBalanceDialogState?,
        val solToUsdcSwapState: SolToUsdcSwapState,
        val crossClusterSolHint: CrossClusterSolHint?
    )
}
