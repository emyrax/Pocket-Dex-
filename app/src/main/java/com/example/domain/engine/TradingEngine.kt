package com.example.domain.engine

import com.example.domain.model.Milestone
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.Position
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.TradeRecord
import com.example.domain.model.TradeSide
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

sealed class TradeExecutionResult {
    data class Success(
        val snapshot: PaperAccountSnapshot,
        val record: TradeRecord,
        val isProfitableClose: Boolean? = null
    ) : TradeExecutionResult()

    data class Rejected(val reason: String) : TradeExecutionResult()
}

object TradingEngine {

    val TRADE_SIZE_STEPS_USDC = listOf(5.0, 10.0, 25.0, 50.0, 100.0, 250.0, 500.0, 1_000.0, 2_500.0, 5_000.0)

    fun calculatePortfolioEquityUsdc(
        snapshot: PaperAccountSnapshot,
        marketPricesByTokenId: Map<String, Double>
    ): Double {
        val openPositionsValue = snapshot.positions.sumOf { pos ->
            val markPrice = marketPricesByTokenId[pos.tokenId] ?: pos.entryPriceUsdc
            pos.currentValueUsdc(markPrice)
        }
        return snapshot.availableUsdc + openPositionsValue
    }

    fun calculateOverallPnlUsdc(
        snapshot: PaperAccountSnapshot,
        marketPricesByTokenId: Map<String, Double>
    ): Double {
        val equity = calculatePortfolioEquityUsdc(snapshot, marketPricesByTokenId)
        return equity - snapshot.initialDepositUsdc
    }

    fun calculateOverallPnlPct(
        snapshot: PaperAccountSnapshot,
        marketPricesByTokenId: Map<String, Double>
    ): Double {
        if (snapshot.initialDepositUsdc <= 0.0) return 0.0
        val pnl = calculateOverallPnlUsdc(snapshot, marketPricesByTokenId)
        return (pnl / snapshot.initialDepositUsdc) * 100.0
    }

    fun updateDrawdownMetrics(
        snapshot: PaperAccountSnapshot,
        marketPricesByTokenId: Map<String, Double>
    ): PaperAccountSnapshot {
        val equity = calculatePortfolioEquityUsdc(snapshot, marketPricesByTokenId)
        val newPeak = max(snapshot.peakEquityUsdc, equity)
        val currentDrawdownPct = if (newPeak > 0.0) {
            ((newPeak - equity) / newPeak) * 100.0
        } else {
            0.0
        }
        val newMaxDrawdown = max(snapshot.maxDrawdownPct, currentDrawdownPct)
        return snapshot.copy(
            peakEquityUsdc = newPeak,
            maxDrawdownPct = newMaxDrawdown
        )
    }

    fun executeBuy(
        snapshot: PaperAccountSnapshot,
        token: TokenPairUsdc,
        orderUsdc: Double,
        marketPricesByTokenId: Map<String, Double>,
        nowMillis: Long = System.currentTimeMillis()
    ): TradeExecutionResult {
        if (orderUsdc <= 0.0) return TradeExecutionResult.Rejected("Order size must be positive.")
        if (token.priceUsdc <= 0.0) return TradeExecutionResult.Rejected("Invalid live USDC price.")
        if (snapshot.availableUsdc < orderUsdc) {
            return TradeExecutionResult.Rejected("Insufficient available USDC balance.")
        }

        val quote = SlippageCalculator.calculateFill(
            side = TradeSide.BUY,
            spotPriceUsdc = token.priceUsdc,
            tradeUsdc = orderUsdc,
            poolLiquidityUsd = token.poolLiquidityUsd
        )

        val existing = snapshot.positions.firstOrNull { it.tokenId == token.id }
        val updatedPositions = if (existing != null) {
            val combinedTokens = existing.tokenAmount + quote.tokenAmount
            val combinedCost = existing.costBasisUsdc + orderUsdc
            val weightedEntry = if (combinedTokens > 0.0) combinedCost / combinedTokens else quote.fillPriceUsdc
            snapshot.positions.map {
                if (it.id == existing.id) {
                    it.copy(
                        entryPriceUsdc = weightedEntry,
                        tokenAmount = combinedTokens,
                        costBasisUsdc = combinedCost
                    )
                } else {
                    it
                }
            }
        } else {
            snapshot.positions + Position(
                id = UUID.randomUUID().toString(),
                tokenId = token.id,
                tokenSymbol = token.symbol,
                tokenName = token.name,
                poolAddress = token.poolAddress,
                entryPriceUsdc = quote.fillPriceUsdc,
                tokenAmount = quote.tokenAmount,
                costBasisUsdc = orderUsdc,
                openedAtMillis = nowMillis
            )
        }

        val record = TradeRecord(
            id = UUID.randomUUID().toString(),
            side = TradeSide.BUY,
            tokenSymbol = token.symbol,
            usdcAmount = orderUsdc,
            tokenAmount = quote.tokenAmount,
            spotPriceUsdc = token.priceUsdc,
            fillPriceUsdc = quote.fillPriceUsdc,
            slippagePct = quote.slippagePct,
            realizedPnlUsdc = null,
            timestampMillis = nowMillis
        )

        val nextSnapshot = snapshot.copy(
            availableUsdc = snapshot.availableUsdc - orderUsdc,
            positions = updatedPositions,
            tradeHistory = (listOf(record) + snapshot.tradeHistory).take(100)
        ).let { updateDrawdownMetrics(it, marketPricesByTokenId + (token.id to token.priceUsdc)) }

        return TradeExecutionResult.Success(nextSnapshot, record)
    }

    fun executeSell(
        snapshot: PaperAccountSnapshot,
        token: TokenPairUsdc,
        targetUsdc: Double?,
        marketPricesByTokenId: Map<String, Double>,
        nowMillis: Long = System.currentTimeMillis()
    ): TradeExecutionResult {
        val existing = snapshot.positions.firstOrNull { it.tokenId == token.id }
            ?: return TradeExecutionResult.Rejected("No open ${token.symbol} position to sell.")
        if (token.priceUsdc <= 0.0) return TradeExecutionResult.Rejected("Invalid live USDC price.")

        val markValue = existing.currentValueUsdc(token.priceUsdc)
        val requestedUsdc = targetUsdc?.let { min(it, markValue) } ?: markValue
        if (requestedUsdc <= 0.01) {
            return TradeExecutionResult.Rejected("Position value too small to execute sell.")
        }

        val quote = SlippageCalculator.calculateFill(
            side = TradeSide.SELL,
            spotPriceUsdc = token.priceUsdc,
            tradeUsdc = requestedUsdc,
            poolLiquidityUsd = token.poolLiquidityUsd
        )

        val closeAll = targetUsdc == null || requestedUsdc >= markValue * 0.98
        val tokensSold = if (closeAll) existing.tokenAmount else min(existing.tokenAmount, quote.tokenAmount)
        val usdcProceeds = tokensSold * quote.fillPriceUsdc
        val soldFraction = if (existing.tokenAmount > 0.0) (tokensSold / existing.tokenAmount).coerceIn(0.0, 1.0) else 1.0
        val costBasisSold = existing.costBasisUsdc * soldFraction
        val realizedPnl = usdcProceeds - costBasisSold

        val updatedPositions = if (closeAll) {
            snapshot.positions.filterNot { it.id == existing.id }
        } else {
            snapshot.positions.map {
                if (it.id == existing.id) {
                    it.copy(
                        tokenAmount = existing.tokenAmount - tokensSold,
                        costBasisUsdc = existing.costBasisUsdc - costBasisSold
                    )
                } else {
                    it
                }
            }
        }

        val isWin = realizedPnl > 0.0
        val nextStreak = if (isWin) snapshot.winStreak + 1 else 0
        val nextBestStreak = max(snapshot.bestWinStreak, nextStreak)

        val record = TradeRecord(
            id = UUID.randomUUID().toString(),
            side = TradeSide.SELL,
            tokenSymbol = token.symbol,
            usdcAmount = usdcProceeds,
            tokenAmount = tokensSold,
            spotPriceUsdc = token.priceUsdc,
            fillPriceUsdc = quote.fillPriceUsdc,
            slippagePct = quote.slippagePct,
            realizedPnlUsdc = realizedPnl,
            timestampMillis = nowMillis
        )

        val nextSnapshot = snapshot.copy(
            availableUsdc = snapshot.availableUsdc + usdcProceeds,
            positions = updatedPositions,
            tradeHistory = (listOf(record) + snapshot.tradeHistory).take(100),
            winStreak = nextStreak,
            bestWinStreak = nextBestStreak,
            totalClosedTrades = snapshot.totalClosedTrades + 1,
            winningClosedTrades = snapshot.winningClosedTrades + if (isWin) 1 else 0,
            realizedPnlUsdc = snapshot.realizedPnlUsdc + realizedPnl
        ).let { updateDrawdownMetrics(it, marketPricesByTokenId + (token.id to token.priceUsdc)) }

        return TradeExecutionResult.Success(nextSnapshot, record, isProfitableClose = isWin)
    }

    fun claimDevnetFaucetUsdc(
        snapshot: PaperAccountSnapshot,
        amountUsdc: Double = 2_500.0
    ): PaperAccountSnapshot {
        val nextBalance = snapshot.availableUsdc + amountUsdc
        val nextInitial = snapshot.initialDepositUsdc + amountUsdc
        return snapshot.copy(
            availableUsdc = nextBalance,
            initialDepositUsdc = nextInitial,
            peakEquityUsdc = max(snapshot.peakEquityUsdc, nextBalance)
        )
    }

    fun evaluateMilestones(
        snapshot: PaperAccountSnapshot,
        marketPricesByTokenId: Map<String, Double>
    ): List<Milestone> {
        val overallPct = calculateOverallPnlPct(snapshot, marketPricesByTokenId)
        val tradeCount = snapshot.tradeHistory.size.toDouble()
        val claimedMap = snapshot.claimedMilestoneSignatures

        return listOf(
            Milestone(
                id = "first_fill",
                title = "First Tape Print",
                description = "Execute at least 1 simulated USDC fill on the Trading Deck.",
                currentValue = tradeCount.coerceAtMost(1.0),
                targetValue = 1.0,
                unitLabel = "trades",
                rewardSol = 0.005,
                isUnlocked = tradeCount >= 1.0,
                isClaimed = claimedMap.containsKey("first_fill"),
                claimTxSignature = claimedMap["first_fill"]
            ),
            Milestone(
                id = "streak_three",
                title = "Hot Hand Streak",
                description = "Close 3 profitable USDC trades in a row without breaking discipline.",
                currentValue = snapshot.bestWinStreak.toDouble().coerceAtMost(3.0),
                targetValue = 3.0,
                unitLabel = "wins",
                rewardSol = 0.015,
                isUnlocked = snapshot.bestWinStreak >= 3,
                isClaimed = claimedMap.containsKey("streak_three"),
                claimTxSignature = claimedMap["streak_three"]
            ),
            Milestone(
                id = "alpha_five_pct",
                title = "+5% USDC Alpha",
                description = "Grow total paper portfolio value by at least +5.0% in USDC.",
                currentValue = overallPct.coerceIn(0.0, 5.0),
                targetValue = 5.0,
                unitLabel = "% return",
                rewardSol = 0.025,
                isUnlocked = overallPct >= 5.0,
                isClaimed = claimedMap.containsKey("alpha_five_pct"),
                claimTxSignature = claimedMap["alpha_five_pct"]
            ),
            Milestone(
                id = "risk_guardian",
                title = "Drawdown Discipline",
                description = "Complete 5+ closed trades while keeping max drawdown below 10%.",
                currentValue = if (snapshot.maxDrawdownPct < 10.0) {
                    snapshot.totalClosedTrades.toDouble().coerceAtMost(5.0)
                } else {
                    0.0
                },
                targetValue = 5.0,
                unitLabel = "closes",
                rewardSol = 0.02,
                isUnlocked = snapshot.totalClosedTrades >= 5 && snapshot.maxDrawdownPct < 10.0,
                isClaimed = claimedMap.containsKey("risk_guardian"),
                claimTxSignature = claimedMap["risk_guardian"]
            )
        )
    }

    fun evaluateOnChainMilestones(
        walletState: com.example.domain.model.WalletState,
        snapshot: PaperAccountSnapshot
    ): List<Milestone> {
        val claimedMap = snapshot.claimedMilestoneSignatures
        val confirmedTxCount = walletState.recentTxs.count { it.isSuccess }.toDouble()
        val executedSwapCount = snapshot.tradeHistory.count { !it.devnetTxSignature.isNullOrBlank() }.toDouble()
        val hasUsdc = walletState.usdcBalance >= 1.0

        return listOf(
            Milestone(
                id = "smart_wallet_connected",
                title = "Smart Wallet Linked",
                description = "Authorize a real Solana wallet via Mobile Wallet Adapter / Seeker Connect.",
                currentValue = if (walletState.canSignTransactions) 1.0 else 0.0,
                targetValue = 1.0,
                unitLabel = "wallet",
                rewardSol = 0.0,
                isUnlocked = walletState.canSignTransactions,
                isClaimed = claimedMap.containsKey("smart_wallet_connected"),
                claimTxSignature = claimedMap["smart_wallet_connected"]
            ),
            Milestone(
                id = "onchain_usdc_holder",
                title = "SPL USDC Liquidity",
                description = "Hold at least 1.00 real SPL USDC in your connected Solana wallet.",
                currentValue = walletState.usdcBalance.coerceIn(0.0, 1.0),
                targetValue = 1.0,
                unitLabel = "USDC",
                rewardSol = 0.0,
                isUnlocked = hasUsdc,
                isClaimed = claimedMap.containsKey("onchain_usdc_holder"),
                claimTxSignature = claimedMap["onchain_usdc_holder"]
            ),
            Milestone(
                id = "first_onchain_swap",
                title = "Live Program Execution",
                description = "Sign and confirm at least 1 real Solana swap or order transaction from PocketDEX.",
                currentValue = executedSwapCount.coerceAtMost(1.0),
                targetValue = 1.0,
                unitLabel = "txs",
                rewardSol = 0.0,
                isUnlocked = executedSwapCount >= 1.0,
                isClaimed = claimedMap.containsKey("first_onchain_swap"),
                claimTxSignature = claimedMap["first_onchain_swap"]
            ),
            Milestone(
                id = "onchain_explorer_veteran",
                title = "On-Chain Tape Veteran",
                description = "Maintain at least 5 confirmed transactions on your active Solana wallet.",
                currentValue = confirmedTxCount.coerceAtMost(5.0),
                targetValue = 5.0,
                unitLabel = "confirmed",
                rewardSol = 0.0,
                isUnlocked = confirmedTxCount >= 5.0,
                isClaimed = claimedMap.containsKey("onchain_explorer_veteran"),
                claimTxSignature = claimedMap["onchain_explorer_veteran"]
            )
        )
    }
}
