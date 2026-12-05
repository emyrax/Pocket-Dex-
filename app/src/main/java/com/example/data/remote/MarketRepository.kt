package com.example.data.remote

import com.example.domain.engine.SlippageCalculator
import com.example.domain.model.CandlePoint
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.LiquidityTier
import com.example.domain.model.MarketCategory
import com.example.domain.model.TokenPairUsdc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

data class MarketFeedResult(
    val tokens: List<TokenPairUsdc>,
    val categories: List<MarketCategory>,
    val sourceLabel: String,
    val lastUpdatedMillis: Long
)

class MarketRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    private val defaultCategories = listOf(
        MarketCategory("all", "All"),
        MarketCategory("memes", "Memes"),
        MarketCategory("depin", "DePIN"),
        MarketCategory("solana-ai", "Solana AI"),
        MarketCategory("defi", "DeFi"),
        MarketCategory("liquid-staking", "Liquid Staking"),
        MarketCategory("gaming", "Gaming")
    )

    private val baselineTokens: List<TokenPairUsdc> = listOf(
        TokenPairUsdc(
            id = "bonk",
            symbol = "BONK",
            name = "Bonk",
            mintAddress = "DezXAZ8z7PnrnRJjz3wXBoRgixCa6xjnB7YaB1pPB263",
            poolAddress = "8QaXeHBrShJTdtN1rWCccBxpSVvKksQ2PCu5nufb2zbk",
            category = "Memes",
            priceUsdc = 0.0000248,
            change24hPct = 12.50,
            poolLiquidityUsd = 2_450_000.0,
            volume24hUsd = 8_920_000.0,
            liquidityTier = LiquidityTier.HIGH
        ),
        TokenPairUsdc(
            id = "samoyedcoin",
            symbol = "SAMO",
            name = "Samoyedcoin",
            mintAddress = "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU",
            poolAddress = "9vW2n2P1Q7FZQK3zV3eJ3rZ8h3uR6sW7m1X3bN4qP2kM",
            category = "Memes",
            priceUsdc = 0.0352,
            change24hPct = -3.20,
            poolLiquidityUsd = 385_000.0,
            volume24hUsd = 1_120_000.0,
            liquidityTier = LiquidityTier.MEDIUM
        ),
        TokenPairUsdc(
            id = "orca",
            symbol = "ORCA",
            name = "Orca",
            mintAddress = "orcaEKTdK7LKz57vaAYr9QeNsVEPfiu6QeMU1kektZE",
            poolAddress = "Czfq3xZZDmsdGdUyrNLtRhGc47cXcZtLG4crryfu44zE",
            category = "DeFi",
            priceUsdc = 3.42,
            change24hPct = 5.14,
            poolLiquidityUsd = 3_120_000.0,
            volume24hUsd = 6_480_000.0,
            liquidityTier = LiquidityTier.HIGH
        ),
        TokenPairUsdc(
            id = "nosana",
            symbol = "NOS",
            name = "Nosana",
            mintAddress = "nosXBVoaCTtYdLvKY6Csb4AC8JCdQKKAaWYtx2ZMoo7",
            poolAddress = "6p6xgHyF7AeE6TZkSmFsko444wqoP15icUSqi2jfGiPN",
            category = "Solana AI",
            priceUsdc = 2.84,
            change24hPct = 15.32,
            poolLiquidityUsd = 540_000.0,
            volume24hUsd = 2_190_000.0,
            liquidityTier = LiquidityTier.MEDIUM
        ),
        TokenPairUsdc(
            id = "solend",
            symbol = "SLND",
            name = "Save (Solend)",
            mintAddress = "SLNDpmoWTVADgEdndyvWzroNL7zSi1dF9PC3xHGtPwp",
            poolAddress = "2QdhepnKRTLjjSqPL1PtKNwqrUkoLee5Gqs8bvZhRdMv",
            category = "DeFi",
            priceUsdc = 0.684,
            change24hPct = 1.85,
            poolLiquidityUsd = 210_000.0,
            volume24hUsd = 490_000.0,
            liquidityTier = LiquidityTier.MEDIUM
        ),
        TokenPairUsdc(
            id = "helium",
            symbol = "HNT",
            name = "Helium",
            mintAddress = "hntyVP6YFm1Hg25TN9WGLqM12b8TQmcknKrdu1oxWux",
            poolAddress = "HNT3z7R9oU1d2nC5w7B5tK3p4N8Q1e5wL7gM9zR6x2V",
            category = "DePIN",
            priceUsdc = 6.18,
            change24hPct = 8.80,
            poolLiquidityUsd = 1_180_000.0,
            volume24hUsd = 3_750_000.0,
            liquidityTier = LiquidityTier.HIGH
        ),
        TokenPairUsdc(
            id = "dogwifcoin",
            symbol = "WIF",
            name = "dogwifhat",
            mintAddress = "EKpQGSJtjMFqKZ9KQanSqYXRcF8fBopzLHYxdM65zcjm",
            poolAddress = "EP2ib6dYdEeqD8MfE2ezHCxX3kP3K2eLKbdjy4br3x5w",
            category = "Memes",
            priceUsdc = 1.96,
            change24hPct = -4.65,
            poolLiquidityUsd = 4_920_000.0,
            volume24hUsd = 21_500_000.0,
            liquidityTier = LiquidityTier.HIGH
        ),
        TokenPairUsdc(
            id = "jito-staked-sol",
            symbol = "JITOSOL",
            name = "Jito Staked SOL",
            mintAddress = "J1toso1uCk3RLmjorhTtrVwY9HJ7X8V9yYac6Y7kGCPn",
            poolAddress = "7qbRF6YsyGuLUVs6Y1q64bdVrfe4ZcUUz1JRdoVNUJnm",
            category = "Liquid Staking",
            priceUsdc = 218.40,
            change24hPct = 3.42,
            poolLiquidityUsd = 8_750_000.0,
            volume24hUsd = 14_200_000.0,
            liquidityTier = LiquidityTier.HIGH
        ),
        TokenPairUsdc(
            id = "star-atlas",
            symbol = "ATLAS",
            name = "Star Atlas",
            mintAddress = "ATLASXmbPQxBUYbxPsV97usA3fPQYEqzQBUHgiFCUsXx",
            poolAddress = "ATLAS9p3n7U8wQ6m5T2xV9cK1rP4yJ8hN3zB6eL5sW2f",
            category = "Gaming",
            priceUsdc = 0.00412,
            change24hPct = -5.10,
            poolLiquidityUsd = 74_500.0,
            volume24hUsd = 195_000.0,
            liquidityTier = LiquidityTier.LOW
        ),
        TokenPairUsdc(
            id = "render-token",
            symbol = "RENDER",
            name = "Render",
            mintAddress = "rndrizKT3MK1iimdxRdWabcF7Zg7AR5T4nud4EkHBof",
            poolAddress = "RENDER8v5k2Q1xP6wM4rT9sC3zL7yJ2bN6hF5eW1aV",
            category = "DePIN",
            priceUsdc = 7.45,
            change24hPct = 6.24,
            poolLiquidityUsd = 1_650_000.0,
            volume24hUsd = 5_100_000.0,
            liquidityTier = LiquidityTier.HIGH
        ),
        TokenPairUsdc(
            id = "ai16z",
            symbol = "AI16Z",
            name = "ai16z",
            mintAddress = "HeLp6NuQkmYB4pYWo2zYs22mESHXPQYzXbB8n4V98jwC",
            poolAddress = "Ai16zPool4xK7mP2qR9vN3tW8yB5cH6jL1sZ9eU4fD",
            category = "Solana AI",
            priceUsdc = 0.892,
            change24hPct = 18.40,
            poolLiquidityUsd = 420_000.0,
            volume24hUsd = 3_900_000.0,
            liquidityTier = LiquidityTier.MEDIUM
        ),
        TokenPairUsdc(
            id = "raydium",
            symbol = "RAY",
            name = "Raydium",
            mintAddress = "4k3Dyjzvzp8eMZWUXbBCjEvwSkkk59S5iCNLY3QrkX6R",
            poolAddress = "58oQChx4yWmvKdwLLZzBi4ChoCc2fqCUWBkwMihLYQo2",
            category = "DeFi",
            priceUsdc = 4.68,
            change24hPct = 4.12,
            poolLiquidityUsd = 5_800_000.0,
            volume24hUsd = 19_400_000.0,
            liquidityTier = LiquidityTier.HIGH
        )
    )

    suspend fun fetchMarkets(proxyBaseUrl: String): MarketFeedResult = withContext(Dispatchers.IO) {
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        if (trimmedProxy.isNotEmpty()) {
            val proxied = fetchFromCustomProxy(trimmedProxy)
            if (proxied != null) return@withContext proxied
        }

        val liveMerged = fetchFromPublicApis()
        if (liveMerged != null) {
            return@withContext liveMerged
        }

        MarketFeedResult(
            tokens = baselineTokens.map { it.copy(candles = generateCandles(it.priceUsdc, it.change24hPct, ChartTimeframe.T15S, it.id)) },
            categories = defaultCategories,
            sourceLabel = "Cached Solana Feed",
            lastUpdatedMillis = System.currentTimeMillis()
        )
    }

    suspend fun fetchCandles(
        token: TokenPairUsdc,
        timeframe: ChartTimeframe,
        proxyBaseUrl: String
    ): List<CandlePoint> = withContext(Dispatchers.IO) {
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        if (trimmedProxy.isNotEmpty()) {
            val proxyCandles = fetchProxyPoolCandles(trimmedProxy, token.poolAddress, timeframe)
            if (proxyCandles.isNotEmpty()) return@withContext proxyCandles
        }

        val geckoCandles = fetchGeckoTerminalOhlcv(token.poolAddress, timeframe)
        if (geckoCandles.isNotEmpty()) {
            return@withContext if (timeframe == ChartTimeframe.T15S) {
                expandMinuteTo15s(geckoCandles, token.priceUsdc)
            } else {
                geckoCandles
            }
        }

        generateCandles(token.priceUsdc, token.change24hPct, timeframe, token.id)
    }

    private fun fetchFromCustomProxy(proxyBase: String): MarketFeedResult? {
        return runCatching {
            val ids = baselineTokens.joinToString(",") { it.id }
            val priceBody = getJson("$proxyBase/api/prices?ids=$ids") ?: return null
            val priceRoot = json.parseToJsonElement(priceBody).jsonObject

            val updatedTokens = baselineTokens.map { base ->
                val obj = priceRoot[base.id]?.jsonObject
                val livePrice = obj?.get("usd")?.jsonPrimitive?.doubleOrNull
                    ?: obj?.get("usdc")?.jsonPrimitive?.doubleOrNull
                    ?: base.priceUsdc
                val liveChange = obj?.get("usd_24h_change")?.jsonPrimitive?.doubleOrNull
                    ?: base.change24hPct
                base.copy(
                    priceUsdc = livePrice,
                    change24hPct = liveChange,
                    candles = generateCandles(livePrice, liveChange, ChartTimeframe.T15S, base.id)
                )
            }

            val categories = fetchProxyCategories(proxyBase) ?: defaultCategories
            MarketFeedResult(
                tokens = updatedTokens,
                categories = categories,
                sourceLabel = "Proxy Connected",
                lastUpdatedMillis = System.currentTimeMillis()
            )
        }.getOrNull()
    }

    private fun fetchProxyCategories(proxyBase: String): List<MarketCategory>? {
        return runCatching {
            val raw = getJson("$proxyBase/api/categories") ?: return null
            val arr = json.parseToJsonElement(raw).jsonArray
            val parsed = arr.take(8).mapNotNull { el ->
                val obj = el.jsonObject
                val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val name = obj["name"]?.jsonPrimitive?.content ?: return@mapNotNull null
                MarketCategory(id = id, name = name)
            }
            if (parsed.isEmpty()) null else listOf(MarketCategory("all", "All")) + parsed
        }.getOrNull()
    }

    private fun fetchProxyPoolCandles(
        proxyBase: String,
        poolAddress: String,
        timeframe: ChartTimeframe
    ): List<CandlePoint> {
        return runCatching {
            val raw = getJson("$proxyBase/api/pools/$poolAddress?tf=${timeframe.label}") ?: return emptyList()
            val obj = json.parseToJsonElement(raw).jsonObject
            val arr = obj["ohlcv"]?.jsonArray ?: return emptyList()
            parseOhlcvArray(arr)
        }.getOrDefault(emptyList())
    }

    private fun fetchFromPublicApis(): MarketFeedResult? {
        val coinGeckoMap = mutableMapOf<String, Pair<Double, Double>>()
        val iconMap = mutableMapOf<String, String>()
        var anyLiveSuccess = false

        runCatching {
            val cgUrl =
                "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&category=solana-ecosystem&order=market_cap_desc&per_page=35&page=1&sparkline=false"
            val body = getJson(cgUrl)
            if (body != null) {
                val arr = json.parseToJsonElement(body).jsonArray
                for (item in arr) {
                    val obj = item.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content ?: continue
                    val price = obj["current_price"]?.jsonPrimitive?.doubleOrNull ?: continue
                    val change = obj["price_change_percentage_24h"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val image = obj["image"]?.jsonPrimitive?.content
                    coinGeckoMap[id] = price to change
                    if (!image.isNullOrBlank()) iconMap[id] = image
                }
                if (coinGeckoMap.isNotEmpty()) anyLiveSuccess = true
            }
        }

        val geckoPools = mutableListOf<TokenPairUsdc>()
        runCatching {
            val gtUrl = "https://api.geckoterminal.com/api/v2/networks/solana/pools?page=1"
            val body = getJson(gtUrl)
            if (body != null) {
                val root = json.parseToJsonElement(body).jsonObject
                val dataArr = root["data"]?.jsonArray ?: JsonArray(emptyList())
                for (poolEl in dataArr.take(10)) {
                    val poolObj = poolEl.jsonObject
                    val attrs = poolObj["attributes"]?.jsonObject ?: continue
                    val address = attrs["address"]?.jsonPrimitive?.content ?: continue
                    val name = attrs["name"]?.jsonPrimitive?.content ?: continue
                    val basePrice = attrs["base_token_price_usd"]?.jsonPrimitive?.doubleOrNull ?: continue
                    val reserveUsd = attrs["reserve_in_usd"]?.jsonPrimitive?.doubleOrNull ?: 150_000.0
                    val change24h = attrs["price_change_percentage"]?.jsonObject
                        ?.get("h24")?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val vol24h = attrs["volume_usd"]?.jsonObject
                        ?.get("h24")?.jsonPrimitive?.doubleOrNull ?: 250_000.0
                    val symbol = name.substringBefore("/").trim().uppercase().take(10)
                    if (symbol.isBlank() || symbol == "SOL" || symbol == "USDC") continue
                    geckoPools += TokenPairUsdc(
                        id = "gt_${address.take(10)}",
                        symbol = symbol,
                        name = "$symbol Pool",
                        mintAddress = address,
                        poolAddress = address,
                        category = if (reserveUsd < 300_000.0) "Memes" else "DeFi",
                        priceUsdc = basePrice,
                        change24hPct = change24h,
                        poolLiquidityUsd = reserveUsd,
                        volume24hUsd = vol24h,
                        liquidityTier = SlippageCalculator.classifyLiquidityTier(reserveUsd)
                    )
                }
                if (geckoPools.isNotEmpty()) anyLiveSuccess = true
            }
        }

        if (!anyLiveSuccess) return null

        val mergedBaseline = baselineTokens.map { base ->
            val live = coinGeckoMap[base.id]
            val price = live?.first ?: base.priceUsdc
            val change = live?.second ?: base.change24hPct
            base.copy(
                priceUsdc = price,
                change24hPct = change,
                iconUrl = iconMap[base.id] ?: base.iconUrl,
                candles = generateCandles(price, change, ChartTimeframe.T15S, base.id)
            )
        }

        val existingSymbols = mergedBaseline.map { it.symbol.uppercase() }.toSet()
        val extraPools = geckoPools.filter { it.symbol.uppercase() !in existingSymbols }.take(6).map { pool ->
            pool.copy(candles = generateCandles(pool.priceUsdc, pool.change24hPct, ChartTimeframe.T15S, pool.id))
        }

        return MarketFeedResult(
            tokens = mergedBaseline + extraPools,
            categories = defaultCategories,
            sourceLabel = "Live CoinGecko + GeckoTerminal",
            lastUpdatedMillis = System.currentTimeMillis()
        )
    }

    private fun fetchGeckoTerminalOhlcv(
        poolAddress: String,
        timeframe: ChartTimeframe
    ): List<CandlePoint> {
        val (endpointTf, aggregate) = when (timeframe) {
            ChartTimeframe.T15S -> "minute" to 1
            ChartTimeframe.T1M -> "minute" to 1
            ChartTimeframe.T5M -> "minute" to 5
            ChartTimeframe.T15M -> "minute" to 15
            ChartTimeframe.T1H -> "hour" to 1
            ChartTimeframe.T4H -> "hour" to 4
            ChartTimeframe.T1D -> "day" to 1
        }
        return runCatching {
            val url =
                "https://api.geckoterminal.com/api/v2/networks/solana/pools/$poolAddress/ohlcv/$endpointTf?aggregate=$aggregate&limit=42"
            val body = getJson(url) ?: return emptyList()
            val root = json.parseToJsonElement(body).jsonObject
            val list = root["data"]?.jsonObject
                ?.get("attributes")?.jsonObject
                ?.get("ohlcv_list")?.jsonArray ?: return emptyList()
            parseOhlcvArray(list).sortedBy { it.timestampSec }
        }.getOrDefault(emptyList())
    }

    private fun parseOhlcvArray(arr: JsonArray): List<CandlePoint> {
        return arr.mapNotNull { row ->
            val items = row.jsonArray
            if (items.size < 6) return@mapNotNull null
            val ts = items[0].jsonPrimitive.longOrNull ?: return@mapNotNull null
            val o = items[1].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
            val h = items[2].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
            val l = items[3].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
            val c = items[4].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
            val v = items[5].jsonPrimitive.doubleOrNull ?: 0.0
            CandlePoint(ts, o, h, l, c, v)
        }
    }

    private fun expandMinuteTo15s(minuteCandles: List<CandlePoint>, spotPrice: Double): List<CandlePoint> {
        val recent = minuteCandles.takeLast(12)
        if (recent.isEmpty()) return emptyList()
        val expanded = mutableListOf<CandlePoint>()
        for (candle in recent) {
            val step = (candle.close - candle.open) / 4.0
            for (q in 0 until 4) {
                val o = candle.open + step * q
                val c = if (q == 3) candle.close else candle.open + step * (q + 1)
                val wiggle = abs(candle.high - candle.low) * 0.18
                expanded += CandlePoint(
                    timestampSec = candle.timestampSec + q * 15L,
                    open = o,
                    high = maxOf(o, c) + wiggle,
                    low = max(minOf(o, c) - wiggle, 1e-12),
                    close = c,
                    volume = candle.volume / 4.0
                )
            }
        }
        if (expanded.isNotEmpty() && spotPrice > 0.0) {
            val last = expanded.last()
            expanded[expanded.lastIndex] = last.copy(
                close = spotPrice,
                high = maxOf(last.high, spotPrice),
                low = minOf(last.low, spotPrice)
            )
        }
        return expanded.takeLast(40)
    }

    fun generateCandles(
        spotPrice: Double,
        change24hPct: Double,
        timeframe: ChartTimeframe,
        seedKey: String
    ): List<CandlePoint> {
        val safeSpot = max(spotPrice, 1e-8)
        val count = 38
        val nowSec = System.currentTimeMillis() / 1000L
        val seed = abs(seedKey.hashCode()) + timeframe.seconds
        val volatility = when (timeframe) {
            ChartTimeframe.T15S -> 0.0045
            ChartTimeframe.T1M -> 0.008
            ChartTimeframe.T5M -> 0.014
            ChartTimeframe.T15M -> 0.022
            ChartTimeframe.T1H -> 0.036
            ChartTimeframe.T4H -> 0.055
            ChartTimeframe.T1D -> 0.085
        }
        val trendBias = (change24hPct / 100.0).coerceIn(-0.25, 0.25) / count
        val prices = MutableList(count + 1) { safeSpot }
        for (i in count - 1 downTo 0) {
            val wave = sin((i + seed % 17) * 0.63) * 0.55 + sin((i * 1.47) + (seed % 11)) * 0.45
            val stepPct = wave * volatility + trendBias
            prices[i] = max(prices[i + 1] / (1.0 + stepPct), 1e-9)
        }
        return (0 until count).map { idx ->
            val o = prices[idx]
            val c = if (idx == count - 1) safeSpot else prices[idx + 1]
            val wickSpan = max(abs(c - o) * 0.85, o * volatility * 0.42)
            val h = maxOf(o, c) + wickSpan * (0.4 + 0.6 * abs(sin((idx + seed) * 0.9)))
            val l = max(minOf(o, c) - wickSpan * (0.4 + 0.6 * abs(sin((idx + seed) * 1.3))), 1e-9)
            val vol = (1000.0 + abs(c - o) / safeSpot * 180_000.0) * (0.6 + abs(sin(idx * 0.7)))
            CandlePoint(
                timestampSec = nowSec - (count - idx) * timeframe.seconds.toLong(),
                open = o,
                high = h,
                low = l,
                close = c,
                volume = vol
            )
        }
    }

    private fun getJson(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "PocketDEX-Android/1.0")
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            response.body?.string()
        }
    }
}
