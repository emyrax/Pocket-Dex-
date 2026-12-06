package com.example.widget

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.model.MarketMoverItem
import com.example.ui.components.Formatters
import java.util.Locale

object LockscreenAlertNotifier {

    private const val CHANNEL_ID = "pocketdex_volatility_alerts"
    private const val CHANNEL_NAME = "Lockscreen Volatility Alerts"
    private const val NOTIFICATION_ID_BASE = 4100

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time CoinGecko long-tail Solana token volatility triggers with 1-tap Devnet MWA execution."
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
                enableVibration(true)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postVolatilityAlert(
        context: Context,
        mover: MarketMoverItem,
        autoLaunchMwa: Boolean
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val signedPct = String.format(
            Locale.US,
            "%s%.2f%%",
            if (mover.change24hPct >= 0.0) "+" else "",
            mover.change24hPct
        )
        val priceText = Formatters.formatTokenPrice(mover.priceUsd)

        val fastTradeIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WidgetSnapshotStore.EXTRA_ALERT_TOKEN_ID, mover.tokenId)
            putExtra(WidgetSnapshotStore.EXTRA_AUTO_MWA, autoLaunchMwa)
            putExtra(WidgetSnapshotStore.EXTRA_OPEN_LOCKSCREEN_SCREEN, false)
        }
        val fastTradePending = PendingIntent.getActivity(
            context,
            mover.tokenId.hashCode(),
            fastTradeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val viewAlertsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WidgetSnapshotStore.EXTRA_ALERT_TOKEN_ID, mover.tokenId)
            putExtra(WidgetSnapshotStore.EXTRA_AUTO_MWA, false)
            putExtra(WidgetSnapshotStore.EXTRA_OPEN_LOCKSCREEN_SCREEN, true)
        }
        val viewAlertsPending = PendingIntent.getActivity(
            context,
            mover.tokenId.hashCode() + 99,
            viewAlertsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val directionLabel = if (mover.isGainer) "SPIKE" else "DROP"
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${mover.symbol} $directionLabel $signedPct ($priceText)")
            .setContentText("CoinGecko 24h Alert • Tap Fast Trade to launch Seeker MWA on Devnet")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(fastTradePending)
            .addAction(
                0,
                "Fast Trade (MWA)",
                fastTradePending
            )
            .addAction(
                0,
                "Alert Deck",
                viewAlertsPending
            )
            .build()

        return runCatching {
            NotificationManagerCompat.from(context)
                .notify(NOTIFICATION_ID_BASE + (mover.symbol.hashCode() and 0xFF), notification)
            true
        }.getOrDefault(false)
    }

    fun requestPinWidget(context: Context): Pair<Boolean, String> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return false to "Long-press your Home or Lockscreen to add the PocketDEX Alert Widget."
        }
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) {
            return false to "Launcher does not support in-app pinning; add PocketDEX Widget from your Home/Lockscreen picker."
        }
        val provider = ComponentName(context, PocketDexAlertWidgetProvider::class.java)
        val launched = manager.requestPinAppWidget(provider, null, null)
        return if (launched) {
            true to "Widget pin prompt opened for Home & Lockscreen."
        } else {
            false to "Add PocketDEX Alert Widget via your Home or Lockscreen widget drawer."
        }
    }
}
