package com.example.ui.alerts

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.domain.model.CategoryBasketPreset
import com.example.domain.model.MarketMoverItem
import com.example.domain.model.VolatilityAlertConfig
import com.example.ui.PocketDexUiState
import com.example.ui.components.CoinGeckoAttributionBadge
import com.example.ui.components.Formatters
import com.example.ui.components.Icon3DAlertBell
import com.example.ui.components.Icon3DBasketCube
import com.example.ui.components.Icon3DSolanaBadge
import com.example.ui.theme.DarkCanvas
import com.example.ui.theme.DarkCardBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NegativeRed
import com.example.ui.theme.PositiveGreen
import com.example.ui.theme.SolanaCyan
import com.example.ui.theme.SolanaGold
import com.example.ui.theme.SolanaPurple
import com.example.ui.theme.SolanaTeal
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.widget.LockscreenAlertNotifier
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun LockscreenAlertScreen(
    uiState: PocketDexUiState,
    onBack: () -> Unit,
    onUpdateAlertConfig: (VolatilityAlertConfig) -> Unit,
    onRefreshMovers: () -> Unit,
    onTriggerTestAlert: (MarketMoverItem?) -> Unit,
    onFastTradeMover: (MarketMoverItem) -> Unit,
    onExecuteCategoryBasket: (CategoryBasketPreset, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val alertConfig = uiState.snapshot.volatilityAlertConfig
    var activeTabIndex by remember { mutableIntStateOf(0) } // 0 = All, 1 = Widget Alerts, 2 = CategoryBasket
    var widgetPinMessage by remember { mutableStateOf<String?>(null) }
    var pendingNotificationTarget by remember { mutableStateOf<MarketMoverItem?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onTriggerTestAlert(pendingNotificationTarget)
        } else {
            widgetPinMessage = "Notification permission denied; Lockscreen Widget still updates on Home/Lockscreen."
        }
        pendingNotificationTarget = null
    }

    fun triggerAlertWithPermissionCheck(target: MarketMoverItem?) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !LockscreenAlertNotifier.hasNotificationPermission(context)
        ) {
            pendingNotificationTarget = target
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onTriggerTestAlert(target)
        }
    }

    val baskets = uiState.categoryBaskets
    var selectedBasketId by remember(baskets) {
        mutableStateOf(baskets.firstOrNull()?.categoryId ?: "solana-meme-coins")
    }
    val selectedBasket = baskets.firstOrNull { it.categoryId == selectedBasketId } ?: baskets.firstOrNull()
    var basketUsdcInput by remember { mutableStateOf("100") }
    val parsedBasketUsdc = (basketUsdcInput.toDoubleOrNull() ?: 100.0).coerceIn(5.0, 25_000.0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkCanvas)
            .windowInsetsPadding(WindowInsets.statusBars)
            .testTag("lockscreen_alert_screen")
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("lockscreen_alert_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Trading Deck",
                    tint = TextPrimary
                )
            }
            Icon3DAlertBell(size = 30.dp)
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LockscreenAlert & Baskets",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Widget Triggers + 1-Tap Sector Swaps • Solana Devnet",
                    style = MaterialTheme.typography.bodySmall,
                    color = SolanaTeal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Section Filter Tabs (All / Widget Alerts / CategoryBasket)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All Tools", "Widget Alerts", "CategoryBasket").forEachIndexed { idx, label ->
                val selected = activeTabIndex == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) NegativeRed else DarkSurface)
                        .border(
                            1.dp,
                            if (selected) Color(0xFFFCA5A5) else DarkCardBorder,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { activeTabIndex = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else TextSecondary,
                        maxLines = 1
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (activeTabIndex == 0 || activeTabIndex == 1) {
                // SECTION 1: Lockscreen Widget & Alert Trigger Engine
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(DarkSurface)
                            .border(1.5.dp, NegativeRed.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon3DAlertBell(size = 28.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "LockscreenAlert Widget Triggers",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "CoinGecko /coins/top_gainers_losers • Devnet MWA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolanaCyan
                                    )
                                }
                            }
                            Text(
                                text = if (alertConfig.enabled) "ARMED" else "PAUSED",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (alertConfig.enabled) NegativeRed else DarkSurfaceElevated)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "Custom Android home & lockscreen widget tracks sudden long-tail token volatility spikes and launches Seeker Connect / MWA directly on tap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceElevated)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lockscreen Volatility Alerts",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Push VISIBILITY_PUBLIC alert when 24h move >= ${alertConfig.thresholdPct.roundToInt()}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = alertConfig.enabled,
                                onCheckedChange = { checked ->
                                    onUpdateAlertConfig(alertConfig.copy(enabled = checked))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = NegativeRed
                                ),
                                modifier = Modifier.testTag("volatility_alert_switch")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkSurfaceElevated)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Auto-Launch Seeker MWA on Tap",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Jump straight from widget into Devnet MWA fast-trade",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = alertConfig.autoLaunchMwaFromWidget,
                                onCheckedChange = { checked ->
                                    onUpdateAlertConfig(alertConfig.copy(autoLaunchMwaFromWidget = checked))
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = DarkCanvas,
                                    checkedTrackColor = SolanaTeal
                                ),
                                modifier = Modifier.testTag("widget_auto_mwa_switch")
                            )
                        }

                        // Threshold selector chips
                        Text(
                            text = "24h Volatility Spike Threshold",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(10.0, 15.0, 25.0, 40.0).forEach { pct ->
                                val selected = alertConfig.thresholdPct.roundToInt() == pct.roundToInt()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) NegativeRed else DarkSurfaceElevated)
                                        .border(
                                            1.dp,
                                            if (selected) Color(0xFFFCA5A5) else DarkCardBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            onUpdateAlertConfig(alertConfig.copy(thresholdPct = pct))
                                        }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${pct.roundToInt()}%",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else TextPrimary
                                    )
                                }
                            }
                        }

                        // Pin Widget + Test Lockscreen Alert Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val (_, msg) = LockscreenAlertNotifier.requestPinWidget(context)
                                    widgetPinMessage = msg
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("pin_lockscreen_widget_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Widgets,
                                    contentDescription = "Pin Lockscreen Widget",
                                    tint = SolanaCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Pin Widget", color = SolanaCyan, maxLines = 1)
                            }
                            Button(
                                onClick = { triggerAlertWithPermissionCheck(null) },
                                colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("trigger_lockscreen_alert_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Trigger Lockscreen Alert",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Test Alert", color = Color.White, maxLines = 1)
                            }
                        }

                        widgetPinMessage?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = SolanaGold
                            )
                        }

                        CoinGeckoAttributionBadge(includeGeckoTerminal = false)
                    }
                }

                // Live Top Gainers & Losers Movers Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Live 24h Gainers & Losers (${uiState.gainersLosers.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap Fast Trade to jump directly to Devnet execution",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(
                            onClick = onRefreshMovers,
                            modifier = Modifier.testTag("refresh_movers_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refresh CoinGecko Gainers and Losers",
                                tint = SolanaCyan
                            )
                        }
                    }
                }

                if (uiState.gainersLosers.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(DarkSurface)
                                .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp))
                                .padding(16.dp)
                        ) {
                            Text(
                                text = if (uiState.isRefreshingMovers) {
                                    "Polling CoinGecko /coins/top_gainers_losers…"
                                } else {
                                    "Tap Refresh to pull live Solana volatility movers."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(uiState.gainersLosers.take(10), key = { it.tokenId }) { mover ->
                        MoverAlertRow(
                            mover = mover,
                            thresholdPct = alertConfig.thresholdPct,
                            onFastTrade = { onFastTradeMover(mover) },
                            onSendNotification = { triggerAlertWithPermissionCheck(mover) }
                        )
                    }
                }
            }

            if (activeTabIndex == 0 || activeTabIndex == 2) {
                // SECTION 2: CategoryBasket (One-Tap Thematic Sector Index Swaps)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(DarkSurface)
                            .border(1.5.dp, SolanaTeal.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon3DBasketCube(size = 30.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "CategoryBasket Sector Indexes",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "CoinGecko /coins/categories • 1-Tap Multi-Token MWA",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SolanaTeal
                                    )
                                }
                            }
                            Text(
                                text = "DEVNET",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = DarkCanvas,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SolanaCyan)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Text(
                            text = "Buy curated Solana sector baskets (Memes, DePIN, Solana AI, DeFi, Liquid Staking, Gaming) weighted by CoinGecko market cap in one Devnet MWA transaction.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        // Sector selector grid (using chunked rows — never FlowRow)
                        baskets.chunked(3).forEach { rowBaskets ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowBaskets.forEach { basket ->
                                    val selected = basket.categoryId == selectedBasket?.categoryId
                                    val sectorPositive = basket.marketCapChange24h >= 0.0
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) SolanaTeal.copy(alpha = 0.22f) else DarkSurfaceElevated)
                                            .border(
                                                1.5.dp,
                                                if (selected) SolanaTeal else DarkCardBorder,
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedBasketId = basket.categoryId }
                                            .padding(horizontal = 8.dp, vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = basket.categoryName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) SolanaTeal else TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = Formatters.formatSignedPct(basket.marketCapChange24h),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (sectorPositive) PositiveGreen else NegativeRed,
                                            maxLines = 1
                                        )
                                    }
                                }
                                repeat(3 - rowBaskets.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // USDC Basket Allocation Presets + Custom Input
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(50, 100, 250, 500).forEach { amt ->
                                val selected = parsedBasketUsdc.roundToInt() == amt
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) SolanaCyan else DarkSurfaceElevated)
                                        .border(
                                            1.dp,
                                            if (selected) SolanaCyan else DarkCardBorder,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { basketUsdcInput = amt.toString() }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$$amt",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) DarkCanvas else TextPrimary
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = basketUsdcInput,
                            onValueChange = { next ->
                                if (next.isEmpty() || next.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
                                    basketUsdcInput = next
                                }
                            },
                            label = { Text("Custom Basket USDC Allocation ($)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SolanaTeal,
                                unfocusedBorderColor = DarkCardBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (selectedBasket != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(DarkSurfaceElevated)
                                    .border(1.dp, DarkCardBorder, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedBasket.categoryName} Constituents",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "24h Basket ${Formatters.formatSignedPct(selectedBasket.weightedChange24hPct)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedBasket.weightedChange24hPct >= 0.0) PositiveGreen else NegativeRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = selectedBasket.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )

                                selectedBasket.constituents.forEachIndexed { idx, leg ->
                                    val legUsd = parsedBasketUsdc * (leg.weightPct / 100.0)
                                    val barColor = when (idx % 4) {
                                        0 -> SolanaTeal
                                        1 -> SolanaCyan
                                        2 -> SolanaGold
                                        else -> SolanaPurple
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                if (!leg.iconUrl.isNullOrBlank()) {
                                                    AsyncImage(
                                                        model = leg.iconUrl,
                                                        contentDescription = "${leg.symbol} icon",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .size(24.dp)
                                                            .clip(CircleShape)
                                                    )
                                                } else {
                                                    Icon3DSolanaBadge(size = 24.dp)
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "${leg.symbol} (${leg.weightPct}%)",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = TextPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = Formatters.formatUsdc(legUsd),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = SolanaGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = Formatters.formatSignedPct(leg.change24hPct),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (leg.change24hPct >= 0.0) PositiveGreen else NegativeRed
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(DarkCanvas)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth((leg.weightPct / 100f).coerceIn(0.08f, 1f))
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(barColor)
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = {
                                    onExecuteCategoryBasket(selectedBasket, parsedBasketUsdc)
                                },
                                enabled = !uiState.walletState.isBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = SolanaTeal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("buy_category_basket_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Buy Sector Basket on Devnet",
                                    tint = DarkCanvas,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Buy ${selectedBasket.categoryName} Basket ($${Formatters.formatUsdcWhole(parsedBasketUsdc)} Devnet MWA)",
                                    color = DarkCanvas,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        } else {
                            Text(
                                text = "Syncing CoinGecko sector constituents…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }

                        CoinGeckoAttributionBadge(includeGeckoTerminal = false)
                    }
                }
            }

            item {
                Spacer(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .height(36.dp)
                )
            }
        }
    }
}

@Composable
private fun MoverAlertRow(
    mover: MarketMoverItem,
    thresholdPct: Double,
    onFastTrade: () -> Unit,
    onSendNotification: () -> Unit
) {
    val isSpike = kotlin.math.abs(mover.change24hPct) >= thresholdPct
    val chColor = if (mover.change24hPct >= 0.0) PositiveGreen else NegativeRed

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DarkSurface)
            .border(
                1.dp,
                if (isSpike) NegativeRed.copy(alpha = 0.70f) else DarkCardBorder,
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            if (!mover.iconUrl.isNullOrBlank()) {
                AsyncImage(
                    model = mover.iconUrl,
                    contentDescription = "${mover.symbol} logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                )
            } else {
                Icon3DSolanaBadge(size = 34.dp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mover.symbol,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (isSpike) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SPIKE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(NegativeRed)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    text = "${Formatters.formatTokenPrice(mover.priceUsd)} • ${Formatters.formatSignedPct(mover.change24hPct)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = chColor,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onSendNotification,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Send lockscreen alert for ${mover.symbol}",
                    tint = SolanaGold
                )
            }
            Button(
                onClick = onFastTrade,
                colors = ButtonDefaults.buttonColors(containerColor = NegativeRed),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .height(42.dp)
                    .testTag("mover_fast_trade_${mover.symbol}")
            ) {
                Text(
                    text = "Fast Trade",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
