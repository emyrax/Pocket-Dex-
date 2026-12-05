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
import com.example.domain.engine.TradeExecutionResult
import com.example.domain.engine.TradingEngine
import com.example.domain.model.AudioConfig
import com.example.domain.model.CandlePoint
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.LeaderboardEntry
import com.example.domain.model.LeaderboardPeriod
import com.example.domain.model.MarketCategory
import com.example.domain.model.Milestone
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.SynthMode
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.TradeSide
import com.example.domain.model.WalletState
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

data class PocketDexUiState(
    val snapshot: PaperAccountSnapshot = PaperAccountSnapshot(),
    val walletState: WalletState = WalletState(),
    val tokens: List<TokenPairUsdc> = emptyList(),
    val categories: List<MarketCategory> = emptyList(),
    val selectedTokenId: String = "bonk",
    val selectedTimeframe: ChartTimeframe = ChartTimeframe.T15S,
    val selectedOrderSizeIndex: Int = 3, // $500 USDC default
    val activeCandles: List<CandlePoint> = emptyList(),
    val marketFeedSource: String = "Connecting…",
    val isRefreshingMarkets: Boolean = false,
    val selectedMarketCategory: String = "All",
    val marketSearchQuery: String = "",
    val leaderboardPeriod: LeaderboardPeriod = LeaderboardPeriod.DAILY,
    val feedbackBanner: String? = null
) {
    val activeToken: TokenPairUsdc?
        get() = tokens.firstOrNull { it.id == selectedTokenId } ?: tokens.firstOrNull()

    val selectedOrderUsdc: Double
        get() = TradingEngine.TRADE_SIZE_STEPS_USDC
            .getOrElse(selectedOrderSizeIndex) { 500.0 }

    val marketPricesMap: Map<String, Double>
        get() = tokens.associate { it.id to it.priceUsdc }

    val totalPortfolioUsdc: Double
        get() = TradingEngine.calculatePortfolioEquityUsdc(snapshot, marketPricesMap)

    val overallPnlUsdc: Double
        get() = TradingEngine.calculateOverallPnlUsdc(snapshot, marketPricesMap)

    val overallPnlPct: Double
        get() = TradingEngine.calculateOverallPnlPct(snapshot, marketPricesMap)

    val estimatedSlippagePct: Double
        get() = activeToken?.let {
            SlippageCalculator.calculateSlippagePct(selectedOrderUsdc, it.poolLiquidityUsd)
        } ?: 0.05

    val milestones: List<Milestone>
        get() = TradingEngine.evaluateMilestones(snapshot, marketPricesMap)

    val leaderboardEntries: List<LeaderboardEntry>
        get() {
            val userWinRate = if (snapshot.totalClosedTrades > 0) {
                (snapshot.winningClosedTrades.toDouble() / snapshot.totalClosedTrades) * 100.0
            } else {
                0.0
            }
            val userHandle = if (walletState.isConnected) "You (${walletState.shortAddress})" else "You (Paper Deck)"
            val userEntry = LeaderboardEntry(
                rank = 0,
                handle = userHandle,
                walletShort = walletState.shortAddress,
                period = leaderboardPeriod,
                returnPct = overallPnlPct,
                netPnlUsdc = overallPnlUsdc,
                maxDrawdownPct = snapshot.maxDrawdownPct,
                winRatePct = userWinRate,
                isCurrentUser = true
            )
            val peers = if (leaderboardPeriod == LeaderboardPeriod.DAILY) {
                listOf(
                    LeaderboardEntry(1, "SeekerAlpha.sol", "7xKP…9vQw", LeaderboardPeriod.DAILY, 18.42, 1842.0, 2.1, 78.0),
                    LeaderboardEntry(2, "OrcaWhale", "4mRT…2aZn", LeaderboardPeriod.DAILY, 11.85, 1185.0, 3.4, 71.0),
                    LeaderboardEntry(3, "DePIN_Runner", "9qLM…5bVx", LeaderboardPeriod.DAILY, 6.40, 640.0, 4.8, 64.0),
                    LeaderboardEntry(4, "BonkSniper", "2wGH…8kYp", LeaderboardPeriod.DAILY, -1.95, -195.0, 7.2, 48.0)
                )
            } else {
                listOf(
                    LeaderboardEntry(1, "SolanaSage.sol", "3nTV…4cJm", LeaderboardPeriod.WEEKLY, 42.10, 4210.0, 4.3, 81.0),
                    LeaderboardEntry(2, "SeekerAlpha.sol", "7xKP…9vQw", LeaderboardPeriod.WEEKLY, 29.75, 2975.0, 3.9, 76.0),
                    LeaderboardEntry(3, "RaydiumQuant", "6pYX…1dKr", LeaderboardPeriod.WEEKLY, 14.30, 1430.0, 5.1, 67.0),
                    LeaderboardEntry(4, "MicroCapFox", "5zNB…7hWt", LeaderboardPeriod.WEEKLY, 3.15, 315.0, 6.4, 55.0)
                )
            }
            return (peers + userEntry)
                .sortedByDescending { it.returnPct }
                .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
        }
}

class PocketDexViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsStore = AppPreferencesStore(application)
    private val marketRepository = MarketRepository()
    private val solanaManager = SolanaDevnetManager()
    val soundCueManager = SoundCueManager(application)

    private val tokensFlow = MutableStateFlow<List<TokenPairUsdc>>(emptyList())
    private val categoriesFlow = MutableStateFlow<List<MarketCategory>>(emptyList())
    private val selectedTokenIdFlow = MutableStateFlow("bonk")
    private val selectedTimeframeFlow = MutableStateFlow(ChartTimeframe.T15S)
    private val selectedOrderSizeIndexFlow = MutableStateFlow(3)
    private val activeCandlesFlow = MutableStateFlow<List<CandlePoint>>(emptyList())
    private val feedSourceFlow = MutableStateFlow("Syncing CoinGecko…")
    private val isRefreshingFlow = MutableStateFlow(false)
    private val selectedCategoryFlow = MutableStateFlow("All")
    private val searchQueryFlow = MutableStateFlow("")
    private val leaderboardPeriodFlow = MutableStateFlow(LeaderboardPeriod.DAILY)
    private val feedbackBannerFlow = MutableStateFlow<String?>(null)

    private val marketFlow = combine(
        tokensFlow,
        categoriesFlow,
        selectedTokenIdFlow,
        selectedTimeframeFlow,
        activeCandlesFlow
    ) { tokens, cats, tokenId, tf, candles ->
        MarketSelectionBundle(tokens, cats, tokenId, tf, candles)
    }

    private val filterFlow = combine(
        selectedOrderSizeIndexFlow,
        feedSourceFlow,
        isRefreshingFlow,
        selectedCategoryFlow,
        searchQueryFlow
    ) { sizeIdx, source, refreshing, cat, query ->
        FilterBundle(sizeIdx, source, refreshing, cat, query)
    }

    val uiState: StateFlow<PocketDexUiState> = combine(
        prefsStore.accountSnapshotFlow,
        prefsStore.walletStateFlow,
        marketFlow,
        filterFlow,
        combine(leaderboardPeriodFlow, feedbackBannerFlow) { period, banner -> period to banner }
    ) { snapshot, wallet, market, filter, extras ->
        soundCueManager.updateConfig(snapshot.audioConfig)
        PocketDexUiState(
            snapshot = snapshot,
            walletState = wallet,
            tokens = market.tokens,
            categories = market.categories,
            selectedTokenId = market.tokenId,
            selectedTimeframe = market.timeframe,
            selectedOrderSizeIndex = filter.sizeIndex,
            activeCandles = market.candles,
            marketFeedSource = filter.feedSource,
            isRefreshingMarkets = filter.isRefreshing,
            selectedMarketCategory = filter.category,
            marketSearchQuery = filter.query,
            leaderboardPeriod = extras.first,
            feedbackBanner = extras.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PocketDexUiState()
    )

    init {
        refreshMarkets()
        startLivePollLoop()
    }

    private fun startLivePollLoop() {
        viewModelScope.launch {
            while (isActive) {
                delay(25_000L)
                refreshMarkets(silent = true)
            }
        }
    }

    fun refreshMarkets(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) isRefreshingFlow.value = true
            val proxyUrl = prefsStore.accountSnapshotFlow.first().proxyBaseUrl
            val feed = marketRepository.fetchMarkets(proxyUrl)
            tokensFlow.value = feed.tokens
            categoriesFlow.value = feed.categories
            feedSourceFlow.value = feed.sourceLabel

            val currentToken = feed.tokens.firstOrNull { it.id == selectedTokenIdFlow.value }
                ?: feed.tokens.firstOrNull()
            if (currentToken != null) {
                if (selectedTokenIdFlow.value != currentToken.id) {
                    selectedTokenIdFlow.value = currentToken.id
                }
                loadCandlesFor(currentToken, selectedTimeframeFlow.value, proxyUrl)
            }
            isRefreshingFlow.value = false
        }
    }

    fun selectToken(tokenId: String) {
        val token = tokensFlow.value.firstOrNull { it.id == tokenId } ?: return
        selectedTokenIdFlow.value = token.id
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        viewModelScope.launch {
            val proxyUrl = uiState.value.snapshot.proxyBaseUrl
            loadCandlesFor(token, selectedTimeframeFlow.value, proxyUrl)
        }
    }

    fun selectTimeframe(timeframe: ChartTimeframe) {
        if (selectedTimeframeFlow.value == timeframe) return
        selectedTimeframeFlow.value = timeframe
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
        val token = uiState.value.activeToken ?: return
        viewModelScope.launch {
            loadCandlesFor(token, timeframe, uiState.value.snapshot.proxyBaseUrl)
        }
    }

    private suspend fun loadCandlesFor(
        token: TokenPairUsdc,
        timeframe: ChartTimeframe,
        proxyUrl: String
    ) {
        val candles = marketRepository.fetchCandles(token, timeframe, proxyUrl)
        activeCandlesFlow.value = candles
    }

    fun stepOrderSizeUp() {
        val maxIdx = TradingEngine.TRADE_SIZE_STEPS_USDC.lastIndex
        val next = (selectedOrderSizeIndexFlow.value + 1).coerceAtMost(maxIdx)
        if (next != selectedOrderSizeIndexFlow.value) {
            selectedOrderSizeIndexFlow.value = next
            soundCueManager.playCue(SoundCueType.SIZE_STEP)
        } else {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
        }
    }

    fun stepOrderSizeDown() {
        val next = (selectedOrderSizeIndexFlow.value - 1).coerceAtLeast(0)
        if (next != selectedOrderSizeIndexFlow.value) {
            selectedOrderSizeIndexFlow.value = next
            soundCueManager.playCue(SoundCueType.SIZE_STEP)
        } else {
            soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
        }
    }

    fun executeBuy() {
        val state = uiState.value
        val token = state.activeToken ?: return
        viewModelScope.launch {
            when (val res = TradingEngine.executeBuy(
                snapshot = state.snapshot,
                token = token,
                orderUsdc = state.selectedOrderUsdc,
                marketPricesByTokenId = state.marketPricesMap
            )) {
                is TradeExecutionResult.Success -> {
                    prefsStore.saveAccountSnapshot(res.snapshot)
                    soundCueManager.playCue(SoundCueType.BUY_BLIP)
                    postBanner(
                        "Bought ${token.symbol} • Slippage ${String.format("%.2f", res.record.slippagePct)}%"
                    )
                }
                is TradeExecutionResult.Rejected -> {
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(res.reason)
                }
            }
        }
    }

    fun executeSell(targetTokenId: String? = null, closeEntirePosition: Boolean = false) {
        val state = uiState.value
        val token = if (targetTokenId != null) {
            state.tokens.firstOrNull { it.id == targetTokenId } ?: state.activeToken
        } else {
            state.activeToken
        } ?: return

        val targetUsdc = if (closeEntirePosition) null else state.selectedOrderUsdc

        viewModelScope.launch {
            when (val res = TradingEngine.executeSell(
                snapshot = state.snapshot,
                token = token,
                targetUsdc = targetUsdc,
                marketPricesByTokenId = state.marketPricesMap
            )) {
                is TradeExecutionResult.Success -> {
                    prefsStore.saveAccountSnapshot(res.snapshot)
                    if (res.isProfitableClose == true) {
                        soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    } else {
                        soundCueManager.playCue(SoundCueType.SELL_CHIME)
                    }
                    val pnl = res.record.realizedPnlUsdc ?: 0.0
                    val pnlPrefix = if (pnl >= 0) "+" else "-"
                    postBanner(
                        "Sold ${token.symbol} • PnL $pnlPrefix$${String.format("%.2f", kotlin.math.abs(pnl))}"
                    )
                }
                is TradeExecutionResult.Rejected -> {
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(res.reason)
                }
            }
        }
    }

    fun claimPaperUsdcFaucet() {
        viewModelScope.launch {
            val next = TradingEngine.claimDevnetFaucetUsdc(uiState.value.snapshot, 2_500.0)
            prefsStore.saveAccountSnapshot(next)
            soundCueManager.playCue(SoundCueType.WIN_FANFARE)
            postBanner("+2,500.00 Paper USDC deposited to Deck")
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
        selectedCategoryFlow.value = category
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
    }

    fun setMarketSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun setLeaderboardPeriod(period: LeaderboardPeriod) {
        leaderboardPeriodFlow.value = period
        soundCueManager.playCue(SoundCueType.DIAL_TICK)
    }

    fun saveProxyBaseUrl(url: String) {
        viewModelScope.launch {
            val trimmed = url.trim()
            prefsStore.saveAccountSnapshot(
                uiState.value.snapshot.copy(proxyBaseUrl = trimmed)
            )
            postBanner(if (trimmed.isEmpty()) "Using live public CoinGecko API" else "Proxy URL saved")
            refreshMarkets()
        }
    }

    fun resetPaperAccount() {
        viewModelScope.launch {
            prefsStore.resetPaperAccount(uiState.value.snapshot)
            soundCueManager.playCue(SoundCueType.SELL_CHIME)
            postBanner("Paper trading account reset to 10,000 USDC")
        }
    }

    fun connectWallet(sender: ActivityResultSender?) {
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA connection.")
            return
        }
        viewModelScope.launch {
            prefsStore.saveWalletState(uiState.value.walletState.copy(isBusy = true))
            when (val outcome = solanaManager.connectWallet(sender)) {
                is WalletActionOutcome.Connected -> {
                    prefsStore.saveWalletState(outcome.walletState)
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("Connected: ${outcome.walletState.shortAddress}")
                }
                is WalletActionOutcome.NoWalletInstalled -> {
                    prefsStore.saveWalletState(
                        uiState.value.walletState.copy(
                            isBusy = false,
                            statusMessage = outcome.message
                        )
                    )
                    soundCueManager.playCue(SoundCueType.ALERT_BUZZ)
                    postBanner(outcome.message)
                }
                is WalletActionOutcome.Failure -> {
                    prefsStore.saveWalletState(
                        uiState.value.walletState.copy(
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

    fun disconnectWallet() {
        viewModelScope.launch {
            prefsStore.saveWalletState(WalletState())
            soundCueManager.playCue(SoundCueType.SELL_CHIME)
            postBanner("Solana wallet disconnected")
        }
    }

    fun refreshDevnetSolBalance() {
        val pubKey = uiState.value.walletState.publicKeyBase58 ?: return
        viewModelScope.launch {
            val bal = solanaManager.fetchDevnetSolBalance(pubKey)
            prefsStore.saveWalletState(
                uiState.value.walletState.copy(devnetSolBalance = bal)
            )
        }
    }

    fun requestDevnetSolAirdrop() {
        val pubKey = uiState.value.walletState.publicKeyBase58
        if (pubKey == null) {
            postBanner("Connect an MWA wallet first to request Devnet SOL.")
            return
        }
        viewModelScope.launch {
            prefsStore.saveWalletState(uiState.value.walletState.copy(isBusy = true))
            val sig = solanaManager.requestDevnetAirdrop(pubKey)
            val bal = solanaManager.fetchDevnetSolBalance(pubKey)
            prefsStore.saveWalletState(
                uiState.value.walletState.copy(
                    isBusy = false,
                    devnetSolBalance = bal,
                    lastTxSignature = sig ?: uiState.value.walletState.lastTxSignature,
                    statusMessage = if (sig != null) "Devnet 1 SOL airdrop submitted" else "Devnet faucet rate-limited; retry shortly"
                )
            )
            postBanner(if (sig != null) "Devnet 1 SOL airdrop submitted" else "Devnet faucet rate-limited; retry shortly")
        }
    }

    fun claimMilestoneReward(milestone: Milestone, sender: ActivityResultSender?) {
        if (!milestone.isUnlocked || milestone.isClaimed) return
        if (sender == null) {
            postBanner("Activity sender unavailable for MWA signing.")
            return
        }
        viewModelScope.launch {
            prefsStore.saveWalletState(uiState.value.walletState.copy(isBusy = true))
            when (val outcome = solanaManager.signAndSendMilestoneClaim(sender, milestone.id, milestone.title)) {
                is WalletActionOutcome.TxConfirmed -> {
                    val updatedMap = uiState.value.snapshot.claimedMilestoneSignatures + (milestone.id to outcome.signature)
                    prefsStore.saveAccountSnapshot(
                        uiState.value.snapshot.copy(claimedMilestoneSignatures = updatedMap)
                    )
                    prefsStore.saveWalletState(
                        uiState.value.walletState.copy(
                            isBusy = false,
                            lastTxSignature = outcome.signature,
                            statusMessage = "Milestone claimed on Solana Devnet"
                        )
                    )
                    soundCueManager.playCue(SoundCueType.WIN_FANFARE)
                    postBanner("Devnet claim confirmed: ${outcome.signature.take(8)}…")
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

    fun clearBanner() {
        feedbackBannerFlow.value = null
    }

    private fun postBanner(message: String) {
        feedbackBannerFlow.value = message
        viewModelScope.launch {
            delay(3_200L)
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
        val feedSource: String,
        val isRefreshing: Boolean,
        val category: String,
        val query: String
    )
}
