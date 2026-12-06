package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class SolanaCluster(
    val label: String,
    val mwaChain: String,
    val defaultRpcUrl: String,
    val usdcMint: String,
    val explorerClusterParam: String
) {
    MAINNET_BETA(
        label = "Mainnet",
        mwaChain = "solana:mainnet",
        defaultRpcUrl = "https://api.mainnet-beta.solana.com",
        usdcMint = "EPjFWdd5AufqSSqeM2qN1xzybapC8G4wEGGkZwyTDt1v",
        explorerClusterParam = ""
    ),
    DEVNET(
        label = "Devnet",
        mwaChain = "solana:devnet",
        defaultRpcUrl = "https://api.devnet.solana.com",
        usdcMint = "4zMMC9srt5Ri5X14GAgXhaHii3GnPAEERYPJgZJDncDU",
        explorerClusterParam = "?cluster=devnet"
    )
}

@Serializable
enum class ChartTimeframe(val label: String, val seconds: Int) {
    T15S("15s", 15),
    T1M("1m", 60),
    T5M("5m", 300),
    T15M("15m", 900),
    T1H("1h", 3600),
    T4H("4h", 14400),
    T1D("1d", 86400)
}

@Serializable
enum class LiquidityTier(val label: String) {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low")
}

@Serializable
data class CandlePoint(
    val timestampSec: Long,
    val open: Double,
    val high: Double,
    val low: Double,
    val close: Double,
    val volume: Double
)

@Serializable
data class TokenPairUsdc(
    val id: String,
    val symbol: String,
    val name: String,
    val mintAddress: String,
    val poolAddress: String,
    val category: String,
    val priceUsdc: Double,
    val change24hPct: Double,
    val poolLiquidityUsd: Double,
    val volume24hUsd: Double,
    val liquidityTier: LiquidityTier,
    val decimals: Int = 6,
    val dexName: String = "",
    val marketCapUsd: Double = 0.0,
    val iconUrl: String? = null,
    val candles: List<CandlePoint> = emptyList()
)

@Serializable
data class MarketCategory(
    val id: String,
    val name: String,
    val marketCapChange24h: Double = 0.0
)

@Serializable
data class SwapQuotePreview(
    val inputMint: String,
    val outputMint: String,
    val inAmountAtomic: String,
    val outAmountAtomic: String,
    val outUiAmount: Double,
    val priceImpactPct: Double,
    val routeLabel: String,
    val slippageBps: Int = 100,
    val rawQuoteJson: String? = null,
    val isLiveJupiterQuote: Boolean = false
)

@Serializable
data class OnChainTokenHolding(
    val mintAddress: String,
    val symbol: String,
    val name: String,
    val decimals: Int,
    val uiAmount: Double,
    val rawAmount: String,
    val tokenAccountAddress: String,
    val programId: String,
    val usdcPrice: Double,
    val usdcValue: Double,
    val change24hPct: Double = 0.0,
    val iconUrl: String? = null,
    val tokenId: String? = null
)

@Serializable
data class OnChainTxItem(
    val signature: String,
    val blockTimeSec: Long?,
    val slot: Long,
    val isSuccess: Boolean,
    val memo: String? = null,
    val explorerUrl: String
)

@Serializable
data class PoolTradeEntry(
    val txHash: String,
    val traderAddress: String,
    val kind: String,
    val volumeUsd: Double,
    val timestampIso: String,
    val explorerUrl: String
)

@Serializable
data class SmartContractProgramInfo(
    val name: String,
    val programId: String,
    val role: String
)

@Serializable
data class Position(
    val id: String,
    val tokenId: String,
    val tokenSymbol: String,
    val tokenName: String,
    val poolAddress: String,
    val entryPriceUsdc: Double,
    val tokenAmount: Double,
    val costBasisUsdc: Double,
    val openedAtMillis: Long
) {
    fun currentValueUsdc(currentPrice: Double): Double = tokenAmount * currentPrice
    fun unrealizedPnlUsdc(currentPrice: Double): Double = currentValueUsdc(currentPrice) - costBasisUsdc
    fun unrealizedPnlPct(currentPrice: Double): Double =
        if (costBasisUsdc > 0.0) (unrealizedPnlUsdc(currentPrice) / costBasisUsdc) * 100.0 else 0.0
}

@Serializable
enum class TradeSide {
    BUY,
    SELL
}

@Serializable
data class TradeRecord(
    val id: String,
    val side: TradeSide,
    val tokenSymbol: String,
    val usdcAmount: Double,
    val tokenAmount: Double,
    val spotPriceUsdc: Double,
    val fillPriceUsdc: Double,
    val slippagePct: Double,
    val realizedPnlUsdc: Double? = null,
    val timestampMillis: Long,
    val devnetTxSignature: String? = null
)

@Serializable
data class Milestone(
    val id: String,
    val title: String,
    val description: String,
    val currentValue: Double,
    val targetValue: Double,
    val unitLabel: String,
    val rewardSol: Double = 0.0,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val claimTxSignature: String? = null
) {
    val progressFraction: Float
        get() = if (targetValue <= 0.0) 0f else (currentValue / targetValue).toFloat().coerceIn(0f, 1f)
}

@Serializable
enum class LeaderboardPeriod(val label: String) {
    VOLUME("Top Volume"),
    RECENT("Live Swaps")
}

@Serializable
data class LeaderboardEntry(
    val rank: Int,
    val handle: String,
    val walletFull: String,
    val walletShort: String,
    val tradeCount: Int,
    val netFlowUsd: Double,
    val volumeUsd: Double,
    val buyCount: Int,
    val sellCount: Int,
    val lastTxHash: String = "",
    val lastTxExplorerUrl: String = "",
    val isCurrentUser: Boolean = false
)

@Serializable
enum class SynthMode(val label: String) {
    RETRO_8BIT("Retro 8-Bit"),
    MODERN_CHIME("Modern Chime")
}

@Serializable
data class AudioConfig(
    val masterEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val synthMode: SynthMode = SynthMode.RETRO_8BIT,
    val tradeSfxVolume: Float = 0.85f,
    val dialTickVolume: Float = 0.70f,
    val alertVolume: Float = 0.90f
)

@Serializable
data class WalletState(
    val isConnected: Boolean = false,
    val isReadOnly: Boolean = false,
    val cluster: SolanaCluster = SolanaCluster.MAINNET_BETA,
    val publicKeyBase58: String? = null,
    val walletName: String? = null,
    val authToken: String? = null,
    val devnetSolBalance: Double = 0.0,
    val usdcBalance: Double = 0.0,
    val skrBalance: Double = 0.0,
    val hasSeekerGenesisToken: Boolean = false,
    val seekerGenesisMint: String? = null,
    val holdings: List<OnChainTokenHolding> = emptyList(),
    val recentTxs: List<OnChainTxItem> = emptyList(),
    val walletAvailabilityLabel: String = "Checking device wallets…",
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val lastTxSignature: String? = null
) {
    val shortAddress: String
        get() = publicKeyBase58?.let {
            if (it.length > 10) "${it.take(4)}…${it.takeLast(4)}" else it
        } ?: "Not Connected"

    val canSignTransactions: Boolean
        get() = isConnected && !isReadOnly && !publicKeyBase58.isNullOrBlank()
}

@Serializable
data class RiskConfig(
    val enabled: Boolean = true,
    val stopLossPct: Double = 50.0,
    val takeProfitPct: Double = 100.0
) {
    fun stopLossPriceFor(entryPrice: Double, side: TradeSide): Double? {
        if (!enabled || entryPrice <= 0.0 || stopLossPct <= 0.0) return null
        return if (side == TradeSide.BUY) {
            entryPrice * (1.0 - stopLossPct / 100.0)
        } else {
            entryPrice * (1.0 + stopLossPct / 100.0)
        }
    }

    fun takeProfitPriceFor(entryPrice: Double, side: TradeSide): Double? {
        if (!enabled || entryPrice <= 0.0 || takeProfitPct <= 0.0) return null
        return if (side == TradeSide.BUY) {
            entryPrice * (1.0 + takeProfitPct / 100.0)
        } else {
            (entryPrice * (1.0 - takeProfitPct / 100.0)).coerceAtLeast(1e-12)
        }
    }
}

@Serializable
data class EnteredTradeMarker(
    val id: String,
    val tokenId: String,
    val tokenSymbol: String,
    val side: TradeSide,
    val entryPriceUsdc: Double,
    val stopLossPriceUsdc: Double? = null,
    val takeProfitPriceUsdc: Double? = null,
    val usdcAmount: Double = 0.0,
    val timestampSec: Long,
    val txSignature: String? = null
)

@Serializable
data class VolatilityAlertConfig(
    val enabled: Boolean = true,
    val thresholdPct: Double = 15.0,
    val autoLaunchMwaFromWidget: Boolean = true,
    val lastTriggeredSymbol: String? = null,
    val lastTriggeredTokenId: String? = null
)

@Serializable
data class MarketMoverItem(
    val tokenId: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val change24hPct: Double,
    val volume24hUsd: Double = 0.0,
    val mintAddress: String = "",
    val iconUrl: String? = null,
    val isGainer: Boolean = change24hPct >= 0.0
)

@Serializable
data class BasketConstituent(
    val tokenId: String,
    val symbol: String,
    val name: String,
    val mintAddress: String,
    val priceUsdc: Double,
    val change24hPct: Double,
    val weightPct: Int,
    val iconUrl: String? = null
)

@Serializable
data class CategoryBasketPreset(
    val categoryId: String,
    val categoryName: String,
    val tagline: String,
    val marketCapChange24h: Double,
    val constituents: List<BasketConstituent>
) {
    val weightedChange24hPct: Double
        get() = constituents.sumOf { it.change24hPct * (it.weightPct / 100.0) }
}

@Serializable
data class PaperAccountSnapshot(
    val availableUsdc: Double = 0.0,
    val initialDepositUsdc: Double = 0.0,
    val positions: List<Position> = emptyList(),
    val tradeHistory: List<TradeRecord> = emptyList(),
    val tradeMarkers: List<EnteredTradeMarker> = emptyList(),
    val riskConfig: RiskConfig = RiskConfig(),
    val volatilityAlertConfig: VolatilityAlertConfig = VolatilityAlertConfig(),
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val totalClosedTrades: Int = 0,
    val winningClosedTrades: Int = 0,
    val realizedPnlUsdc: Double = 0.0,
    val peakEquityUsdc: Double = 0.0,
    val maxDrawdownPct: Double = 0.0,
    val claimedMilestoneSignatures: Map<String, String> = emptyMap(),
    val proxyBaseUrl: String = "",
    val customRpcUrl: String = "",
    val preferredCluster: SolanaCluster = SolanaCluster.MAINNET_BETA,
    val audioConfig: AudioConfig = AudioConfig()
)
