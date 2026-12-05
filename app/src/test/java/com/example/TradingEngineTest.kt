package com.example

import com.example.domain.engine.SlippageCalculator
import com.example.domain.engine.TradeExecutionResult
import com.example.domain.engine.TradingEngine
import com.example.domain.model.LiquidityTier
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.TradeSide
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TradingEngineTest {

    private val sampleToken = TokenPairUsdc(
        id = "samo",
        symbol = "SAMO",
        name = "Samoyedcoin",
        mintAddress = "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU",
        poolAddress = "9vW2n2P1Q7FZQK3z",
        category = "Memes",
        priceUsdc = 0.05,
        change24hPct = 4.2,
        poolLiquidityUsd = 200_000.0,
        volume24hUsd = 800_000.0,
        liquidityTier = LiquidityTier.MEDIUM
    )

    @Test
    fun slippageIncreasesAsOrderSizeGrowsRelativeToLiquidity() {
        val smallSlip = SlippageCalculator.calculateSlippagePct(tradeUsdc = 100.0, poolLiquidityUsd = 200_000.0)
        val largeSlip = SlippageCalculator.calculateSlippagePct(tradeUsdc = 5_000.0, poolLiquidityUsd = 200_000.0)
        assertTrue(largeSlip > smallSlip)
        assertTrue(smallSlip >= 0.05)
        assertTrue(largeSlip <= 12.50)
    }

    @Test
    fun buyFillIsAboveSpotAndSellFillIsBelowSpot() {
        val buyQuote = SlippageCalculator.calculateFill(TradeSide.BUY, 1.00, 1_000.0, 150_000.0)
        val sellQuote = SlippageCalculator.calculateFill(TradeSide.SELL, 1.00, 1_000.0, 150_000.0)
        assertTrue(buyQuote.fillPriceUsdc > 1.00)
        assertTrue(sellQuote.fillPriceUsdc < 1.00)
    }

    @Test
    fun buyAndProfitableSellUpdateBalancesStreaksAndMilestones() {
        val initial = PaperAccountSnapshot(availableUsdc = 10_000.0, initialDepositUsdc = 10_000.0)
        val buyResult = TradingEngine.executeBuy(
            snapshot = initial,
            token = sampleToken,
            orderUsdc = 1_000.0,
            marketPricesByTokenId = mapOf(sampleToken.id to sampleToken.priceUsdc)
        )
        assertTrue(buyResult is TradeExecutionResult.Success)
        val afterBuy = (buyResult as TradeExecutionResult.Success).snapshot
        assertEquals(9_000.0, afterBuy.availableUsdc, 0.01)
        assertEquals(1, afterBuy.positions.size)

        // Price rises +25%
        val pumpedToken = sampleToken.copy(priceUsdc = 0.0625)
        val sellResult = TradingEngine.executeSell(
            snapshot = afterBuy,
            token = pumpedToken,
            targetUsdc = null,
            marketPricesByTokenId = mapOf(pumpedToken.id to pumpedToken.priceUsdc)
        )
        assertTrue(sellResult is TradeExecutionResult.Success)
        val successSell = sellResult as TradeExecutionResult.Success
        assertEquals(true, successSell.isProfitableClose)
        assertTrue(successSell.snapshot.availableUsdc > 10_000.0)
        assertEquals(1, successSell.snapshot.winStreak)
        assertTrue(successSell.snapshot.positions.isEmpty())

        val milestones = TradingEngine.evaluateMilestones(
            successSell.snapshot,
            mapOf(pumpedToken.id to pumpedToken.priceUsdc)
        )
        assertTrue(milestones.first { it.id == "first_fill" }.isUnlocked)
    }

    @Test
    fun buyRejectedWhenInsufficientAvailableUsdc() {
        val lowBalance = PaperAccountSnapshot(availableUsdc = 100.0)
        val result = TradingEngine.executeBuy(
            snapshot = lowBalance,
            token = sampleToken,
            orderUsdc = 500.0,
            marketPricesByTokenId = mapOf(sampleToken.id to sampleToken.priceUsdc)
        )
        assertTrue(result is TradeExecutionResult.Rejected)
    }
}
