package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.ui.components.Formatters
import java.util.Locale

class PocketDexAlertWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        appWidgetIds.forEach { appWidgetId ->
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, PocketDexAlertWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(componentName)
            ids.forEach { id ->
                updateAppWidget(context, manager, id)
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val snap = WidgetSnapshotStore.load(context)
            val views = RemoteViews(context.packageName, R.layout.widget_pocketdex_alert)

            val equityText = if (snap.walletConnected) {
                "Eq ${Formatters.formatUsdc(snap.devnetEquityUsdc)}"
            } else {
                "Seeker Ready"
            }
            views.setTextViewText(R.id.widget_badge, "POCKETDEX • DEVNET")
            views.setTextViewText(R.id.widget_equity, equityText)
            views.setTextViewText(R.id.widget_mover_symbol, "${snap.symbol} / USDC")

            val signedPct = String.format(
                Locale.US,
                "%s%.2f%%",
                if (snap.change24hPct >= 0.0) "+" else "",
                snap.change24hPct
            )
            views.setTextViewText(R.id.widget_mover_change, signedPct)
            views.setTextColor(
                R.id.widget_mover_change,
                if (snap.change24hPct >= 0.0) Color.parseColor("#22C55E") else Color.parseColor("#EF4444")
            )

            val priceLabel = if (snap.priceUsd > 0.0) {
                "${Formatters.formatTokenPrice(snap.priceUsd)} • Trigger >=${snap.thresholdPct.toInt()}% • CoinGecko"
            } else {
                "CoinGecko Gainers/Losers • Tap to sync"
            }
            views.setTextViewText(R.id.widget_mover_price, priceLabel)
            views.setTextViewText(R.id.widget_fast_trade_btn, "FAST TRADE ${snap.symbol} (MWA)")

            val openConsoleIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(WidgetSnapshotStore.EXTRA_ALERT_TOKEN_ID, snap.tokenId)
                putExtra(WidgetSnapshotStore.EXTRA_OPEN_LOCKSCREEN_SCREEN, true)
                putExtra(WidgetSnapshotStore.EXTRA_AUTO_MWA, false)
            }
            val openConsolePending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 1,
                openConsoleIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, openConsolePending)

            val fastTradeIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(WidgetSnapshotStore.EXTRA_ALERT_TOKEN_ID, snap.tokenId)
                putExtra(WidgetSnapshotStore.EXTRA_AUTO_MWA, true)
                putExtra(WidgetSnapshotStore.EXTRA_OPEN_LOCKSCREEN_SCREEN, false)
            }
            val fastTradePending = PendingIntent.getActivity(
                context,
                appWidgetId * 10 + 2,
                fastTradeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_fast_trade_btn, fastTradePending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
