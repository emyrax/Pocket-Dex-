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

data class InsufficientBalanceDialogState(
    val side: TradeSide,
    val tokenSymbol: String,
    val assetLabel: String,
    val requiredAmountUsdc: Double,
    val availableAmountUsdc: Double,
    val availableTokenAmount: Double = 0.0,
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
    val selectedOrderSizeIndex: Int = 1, // $100 USDC default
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
    val insufficientBalanceDialog: InsufficientBalanceDialogState? = null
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
        insufficientBalanceDialogFlow
    ) { banner, dialog ->
        banner to dialog
    }

    private val liveOnChainDataFlow = combine(
        activeSwapQuoteFlow,
        poolLiveTradesFlow,
        marketErrorFlow,
        leaderboardPeriodFlow,
        bannerAndDialogFlow
    ) { quote, trades, err, period, bannerDialog ->
        LiveDataBundle(quote, trades, err, period, bannerDialog.first, bannerDialog.second)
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
            snapshot = snapshot.copy(preferredCluster = SolanaCluster.DEVNET),
            walletState = wallet.copy(cluster = SolanaCluster.DEVNET),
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
            insufficientBalanceDialog = live.insufficientBalanceDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PocketDexUiState()
    )

    init {
        LockscreenAlertNotifier.ensureChannel(application)
        viewModelScope.launch {
            val wallet = prefsStore.walletStateFlow.first().copy(cluster = SolanaCluster.DEVNET)
            val availability = solanaManager.inspectDeviceWalletAvailability(
                getApplication(),
                SolanaCluster.DEVNET
            )
            prefsStore.saveWalletState(wallet.copy(walletAvailabilityLabel = availability))
            refreshMarkets()
            if (wallet.isConnected && !wallet.publicKeyBase58.isNullOrBlank()) {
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
            val cluster = SolanaCluster.DEVNET
            val customRpc = state.snapshot.customRpcUrl

            // Strict Solana Devnet on-chain Memo + ComputeBudget order transaction signed via MWA
            val riskSummary = if (state.snapshot.riskConfig.enabled) {
                "SL=${state.snapshot.riskConfig.stopLossPct.toInt()}%:TP=${state.snapshot.riskConfig.takeProfitPct.toInt()}%"
            } else {
                null
            }
            when (val outcome = solanaManager.signAndSendOnChainOrderMemo(
                sender = sender,
                cluster = cluster,
                customRpcUrl = customRpc,
                authToken = wallet.authToken,
                sideLabel = "BUY",
                tokenSymbol = token.symbol,
                tokenMint = token.mintAddress,
                usdcAmount = state.selectedOrderUsdc,
                spotPrice = token.priceUsdc,
                riskSummary = riskSummary
            )) {
                is WalletActionOutcome.TxConfirmed -> {
                    val estTokens = if (token.priceUsdc > 0) state.selectedOrderUsdc / token.priceUsdc else 0.0
                    val record = TradeRecord(
                        id = UUID.randomUUID().toString(),
                        side = TradeSide.BUY,
                        tokenSymbol = token.symbol,
                        usdcAmount = state.selectedOrderUsdc,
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
                        usdcAmount = state.selectedOrderUsdc,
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
                            cluster = SolanaCluster.DEVNET,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "Devnet Order Confirmed: ${outcome.signature.take(8)}…"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.BUY_BLIP)
                    postBanner("Devnet BUY signed: ${outcome.signature.take(8)}…")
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
            val cluster = SolanaCluster.DEVNET
            val customRpc = state.snapshot.customRpcUrl

            val riskSummary = if (state.snapshot.riskConfig.enabled) {
                val pctSuffix = sellPct?.let { ":SELL=${it.toInt()}%" } ?: ""
                "SL=${state.snapshot.riskConfig.stopLossPct.toInt()}%:TP=${state.snapshot.riskConfig.takeProfitPct.toInt()}%$pctSuffix"
            } else {
                sellPct?.let { "SELL=${it.toInt()}%" }
            }
            when (val outcome = solanaManager.signAndSendOnChainOrderMemo(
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
            )) {
                is WalletActionOutcome.TxConfirmed -> {
                    val estTokens = if (spotPrice > 0) effectiveSellUsdc / spotPrice else 0.0
                    val record = TradeRecord(
                        id = UUID.randomUUID().toString(),
                        side = TradeSide.SELL,
                        tokenSymbol = targetSymbol,
                        usdcAmount = effectiveSellUsdc,
                        tokenAmount = estTokens,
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
                        usdcAmount = effectiveSellUsdc,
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
                            cluster = SolanaCluster.DEVNET,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "Devnet Sell Confirmed: ${outcome.signature.take(8)}…"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.SELL_CHIME)
                    postBanner("Devnet SELL signed: ${outcome.signature.take(8)}…")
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

    fun switchCluster(@Suppress("UNUSED_PARAMETER") cluster: SolanaCluster) {
        viewModelScope.launch {
            val locked = SolanaCluster.DEVNET
            val snap = uiState.value.snapshot
            prefsStore.saveAccountSnapshot(snap.copy(preferredCluster = locked))
            val avail = solanaManager.inspectDeviceWalletAvailability(getApplication(), locked)
            val updatedWallet = uiState.value.walletState.copy(
                cluster = locked,
                walletAvailabilityLabel = avail,
                statusMessage = "Locked to Solana Devnet"
            )
            prefsStore.saveWalletState(updatedWallet)
            soundCueManager.playCue(SoundCueType.DIAL_TICK)
            postBanner("Locked on Solana Devnet")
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
            val customRpc = uiState.value.snapshot.customRpcUrl
            val sync = solanaManager.fetchOnChainPortfolio(
                publicKeyBase58 = pubKey,
                cluster = SolanaCluster.DEVNET,
                customRpcUrl = customRpc,
                knownTokens = tokensFlow.value,
                tokenPriceFetcher = marketRepository::fetchLiveTokenPricesByMints
            )
            val latestWallet = uiState.value.walletState.copy(
                cluster = SolanaCluster.DEVNET,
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
        }
    }

    fun disconnectWallet() {
        viewModelScope.launch {
            val cluster = uiState.value.walletState.cluster
            val avail = solanaManager.inspectDeviceWalletAvailability(getApplication(), cluster)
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
            when (val outcome = solanaManager.signAndSendCategoryBasketOrder(
                sender = sender,
                customRpcUrl = state.snapshot.customRpcUrl,
                authToken = wallet.authToken,
                categoryName = basket.categoryName,
                totalUsdc = sanitizedUsdc,
                legsSummary = legsSummary,
                riskSummary = riskSummary
            )) {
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
                            cluster = SolanaCluster.DEVNET,
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "CategoryBasket ${basket.categoryName} Signed on Devnet"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("${basket.categoryName} Basket Signed on Devnet (${outcome.signature.take(8)}…)")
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

    private data class LiveDataBundle(
        val quote: SwapQuotePreview?,
        val poolTrades: List<PoolTradeEntry>,
        val marketError: String?,
        val leaderboardPeriod: LeaderboardPeriod,
        val feedbackBanner: String?,
        val insufficientBalanceDialog: InsufficientBalanceDialogState?
    )
}
