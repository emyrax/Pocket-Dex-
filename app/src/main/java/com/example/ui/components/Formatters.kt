package com.example.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

object Formatters {
    private val usdcFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    private val compactUsdcFormat = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }

    fun formatUsdc(amount: Double, includeSymbol: Boolean = false): String {
        val formatted = usdcFormat.format(amount)
        return if (includeSymbol) "$formatted USDC" else "$$formatted"
    }

    fun formatUsdcWhole(amount: Double): String = compactUsdcFormat.format(amount)

    fun formatTokenPrice(price: Double): String = when {
        price <= 0.0 -> "$0.00"
        price < 0.0001 -> String.format(Locale.US, "$%.8f", price)
        price < 0.01 -> String.format(Locale.US, "$%.6f", price)
        price < 1.0 -> String.format(Locale.US, "$%.4f", price)
        price < 1000.0 -> String.format(Locale.US, "$%.2f", price)
        else -> "$${usdcFormat.format(price)}"
    }

    fun formatSignedUsdc(amount: Double): String {
        val sign = if (amount >= 0) "+" else "-"
        return "$sign$${usdcFormat.format(abs(amount))}"
    }

    fun formatSignedPct(pct: Double): String {
        val sign = if (pct >= 0) "+" else "-"
        return String.format(Locale.US, "%s%.2f%%", sign, abs(pct))
    }

    fun formatCompactUsd(amount: Double): String = when {
        amount >= 1_000_000_000 -> String.format(Locale.US, "$%.2fB", amount / 1_000_000_000.0)
        amount >= 1_000_000 -> String.format(Locale.US, "$%.2fM", amount / 1_000_000.0)
        amount >= 1_000 -> String.format(Locale.US, "$%.1fK", amount / 1_000.0)
        else -> String.format(Locale.US, "$%.0f", amount)
    }

    fun formatTokenAmount(amount: Double): String = when {
        amount >= 1_000_000 -> String.format(Locale.US, "%.2fM", amount / 1_000_000.0)
        amount >= 1_000 -> String.format(Locale.US, "%.1fK", amount / 1_000.0)
        amount >= 1.0 -> String.format(Locale.US, "%.2f", amount)
        else -> String.format(Locale.US, "%.4f", amount)
    }

    fun formatTime(millis: Long): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.US)
        return sdf.format(Date(millis))
    }
}
