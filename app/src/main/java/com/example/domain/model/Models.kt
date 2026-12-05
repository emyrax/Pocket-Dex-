package com.example.domain.model

import kotlinx.serialization.Serializable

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
    val rewardSol: Double,
    val isUnlocked: Boolean,
    val isClaimed: Boolean,
    val claimTxSignature: String? = null
) {
    val progressFraction: Float
        get() = if (targetValue <= 0.0) 0f else (currentValue / targetValue).toFloat().coerceIn(0f, 1f)
}

@Serializable
enum class LeaderboardPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly")
}

@Serializable
data class LeaderboardEntry(
    val rank: Int,
    val handle: String,
    val walletShort: String,
    val period: LeaderboardPeriod,
    val returnPct: Double,
    val netPnlUsdc: Double,
    val maxDrawdownPct: Double,
    val winRatePct: Double,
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
    val publicKeyBase58: String? = null,
    val walletName: String? = null,
    val authToken: String? = null,
    val devnetSolBalance: Double = 0.0,
    val isBusy: Boolean = false,
    val statusMessage: String? = null,
    val lastTxSignature: String? = null
) {
    val shortAddress: String
        get() = publicKeyBase58?.let {
            if (it.length > 10) "${it.take(4)}…${it.takeLast(4)}" else it
        } ?: "Not Connected"
}

@Serializable
data class PaperAccountSnapshot(
    val availableUsdc: Double = 10_000.0,
    val initialDepositUsdc: Double = 10_000.0,
    val positions: List<Position> = emptyList(),
    val tradeHistory: List<TradeRecord> = emptyList(),
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val totalClosedTrades: Int = 0,
    val winningClosedTrades: Int = 0,
    val realizedPnlUsdc: Double = 0.0,
    val peakEquityUsdc: Double = 10_000.0,
    val maxDrawdownPct: Double = 0.0,
    val claimedMilestoneSignatures: Map<String, String> = emptyMap(),
    val proxyBaseUrl: String = "",
    val audioConfig: AudioConfig = AudioConfig()
)
