package com.example.domain.engine

import com.example.domain.model.LiquidityTier
import com.example.domain.model.TradeSide
import kotlin.math.max

data class FillQuote(
    val spotPriceUsdc: Double,
    val fillPriceUsdc: Double,
    val slippagePct: Double,
    val tokenAmount: Double,
    val usdcValue: Double,
    val priceImpactBps: Int
)

object SlippageCalculator {

    private const val MIN_SLIPPAGE_PCT = 0.05
    private const val MAX_SLIPPAGE_PCT = 12.50
    private const val BASE_FEE_SLIPPAGE_PCT = 0.05

    fun calculateSlippagePct(
        tradeUsdc: Double,
        poolLiquidityUsd: Double
    ): Double {
        if (tradeUsdc <= 0.0) return MIN_SLIPPAGE_PCT
        val safeLiquidity = max(poolLiquidityUsd, 1_500.0)
        // Constant-product style impact approximation scaled for long-tail pools
        val impactPct = (tradeUsdc / safeLiquidity) * 115.0
        return (BASE_FEE_SLIPPAGE_PCT + impactPct).coerceIn(MIN_SLIPPAGE_PCT, MAX_SLIPPAGE_PCT)
    }

    fun calculateFill(
        side: TradeSide,
        spotPriceUsdc: Double,
        tradeUsdc: Double,
        poolLiquidityUsd: Double
    ): FillQuote {
        require(spotPriceUsdc > 0.0) { "Spot price must be positive" }
        require(tradeUsdc > 0.0) { "Trade size must be positive" }

        val slippagePct = calculateSlippagePct(tradeUsdc, poolLiquidityUsd)
        val slippageRatio = slippagePct / 100.0
        val fillPrice = when (side) {
            TradeSide.BUY -> spotPriceUsdc * (1.0 + slippageRatio)
            TradeSide.SELL -> max(spotPriceUsdc * (1.0 - slippageRatio), spotPriceUsdc * 0.5)
        }
        val tokenAmount = tradeUsdc / fillPrice
        return FillQuote(
            spotPriceUsdc = spotPriceUsdc,
            fillPriceUsdc = fillPrice,
            slippagePct = slippagePct,
            tokenAmount = tokenAmount,
            usdcValue = tradeUsdc,
            priceImpactBps = (slippagePct * 100.0).toInt()
        )
    }

    fun classifyLiquidityTier(liquidityUsd: Double): LiquidityTier = when {
        liquidityUsd >= 750_000.0 -> LiquidityTier.HIGH
        liquidityUsd >= 120_000.0 -> LiquidityTier.MEDIUM
        else -> LiquidityTier.LOW
    }
}
