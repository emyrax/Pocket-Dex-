package com.example.widget

import android.content.Context

data class WidgetAlertSnapshot(
    val tokenId: String,
    val symbol: String,
    val name: String,
    val priceUsd: Double,
    val change24hPct: Double,
    val thresholdPct: Double,
    val devnetEquityUsdc: Double,
    val walletConnected: Boolean,
    val updatedAtMillis: Long
)

object WidgetSnapshotStore {
    const val EXTRA_ALERT_TOKEN_ID = "extra_alert_token_id"
    const val EXTRA_AUTO_MWA = "extra_auto_mwa"
    const val EXTRA_OPEN_LOCKSCREEN_SCREEN = "extra_open_lockscreen_screen"

    private const val PREFS_NAME = "pocketdex_widget_snapshot"
    private const val KEY_TOKEN_ID = "token_id"
    private const val KEY_SYMBOL = "symbol"
    private const val KEY_NAME = "name"
    private const val KEY_PRICE_USD = "price_usd"
    private const val KEY_CHANGE_24H = "change_24h"
    private const val KEY_THRESHOLD_PCT = "threshold_pct"
    private const val KEY_EQUITY_USDC = "equity_usdc"
    private const val KEY_WALLET_CONNECTED = "wallet_connected"
    private const val KEY_UPDATED_AT = "updated_at"

    fun saveTopMover(
        context: Context,
        tokenId: String,
        symbol: String,
        name: String,
        priceUsd: Double,
        change24hPct: Double,
        thresholdPct: Double
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TOKEN_ID, tokenId)
            .putString(KEY_SYMBOL, symbol)
            .putString(KEY_NAME, name)
            .putString(KEY_PRICE_USD, priceUsd.toString())
            .putString(KEY_CHANGE_24H, change24hPct.toString())
            .putString(KEY_THRESHOLD_PCT, thresholdPct.toString())
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun savePortfolioSummary(
        context: Context,
        devnetEquityUsdc: Double,
        walletConnected: Boolean
    ) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_EQUITY_USDC, devnetEquityUsdc.toString())
            .putBoolean(KEY_WALLET_CONNECTED, walletConnected)
            .putLong(KEY_UPDATED_AT, System.currentTimeMillis())
            .apply()
    }

    fun load(context: Context): WidgetAlertSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WidgetAlertSnapshot(
            tokenId = prefs.getString(KEY_TOKEN_ID, "solana").orEmpty().ifBlank { "solana" },
            symbol = prefs.getString(KEY_SYMBOL, "SOL").orEmpty().ifBlank { "SOL" },
            name = prefs.getString(KEY_NAME, "Solana").orEmpty().ifBlank { "Solana" },
            priceUsd = prefs.getString(KEY_PRICE_USD, "0.0")?.toDoubleOrNull() ?: 0.0,
            change24hPct = prefs.getString(KEY_CHANGE_24H, "0.0")?.toDoubleOrNull() ?: 0.0,
            thresholdPct = prefs.getString(KEY_THRESHOLD_PCT, "15.0")?.toDoubleOrNull() ?: 15.0,
            devnetEquityUsdc = prefs.getString(KEY_EQUITY_USDC, "0.0")?.toDoubleOrNull() ?: 0.0,
            walletConnected = prefs.getBoolean(KEY_WALLET_CONNECTED, false),
            updatedAtMillis = prefs.getLong(KEY_UPDATED_AT, 0L)
        )
    }
}
