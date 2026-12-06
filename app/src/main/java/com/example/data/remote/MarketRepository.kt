package com.example.data.remote

import com.example.domain.engine.SlippageCalculator
import com.example.domain.model.BasketConstituent
import com.example.domain.model.CandlePoint
import com.example.domain.model.CategoryBasketPreset
import com.example.domain.model.ChartTimeframe
import com.example.domain.model.MarketCategory
import com.example.domain.model.MarketMoverItem
import com.example.domain.model.PoolTradeEntry
import com.example.domain.model.SolanaCluster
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
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.max

data class MarketFeedResult(
    val tokens: List<TokenPairUsdc>,
    val categories: List<MarketCategory>,
    val sourceLabel: String,
    val lastUpdatedMillis: Long,
    val errorMessage: String? = null
)

class MarketRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    // Real SPL mint lookup populated from CoinGecko /coins/list?include_platform=true
    private val coinGeckoMintCache = ConcurrentHashMap<String, String>()
    private val symbolToCoinGeckoMintCache = ConcurrentHashMap<String, Pair<String, String>>() // symbol -> (id, mint)
    private val resolvedPoolCache = ConcurrentHashMap<String, ResolvedPoolInfo>()
    private val liveTickCandles = ConcurrentHashMap<String, MutableList<CandlePoint>>()
    @Volatile
    private var mintCatalogLoaded = false

    private data class ResolvedPoolInfo(
        val poolAddress: String,
        val reserveUsd: Double,
        val volume24hUsd: Double,
        val dexName: String,
        val priceUsd: Double?,
        val change24hPct: Double?
    )

    private val categoryMapping = listOf(
        MarketCategory("solana-ecosystem", "All"),
        MarketCategory("solana-meme-coins", "Memes"),
        MarketCategory("depin", "DePIN"),
        MarketCategory("artificial-intelligence", "Solana AI"),
        MarketCategory("decentralized-finance-defi", "DeFi"),
        MarketCategory("liquid-staking-tokens", "Liquid Staking"),
        MarketCategory("gaming", "Gaming")
    )

    suspend fun fetchMarkets(
        proxyBaseUrl: String,
        selectedCategoryName: String = "All"
    ): MarketFeedResult = withContext(Dispatchers.IO) {
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        if (trimmedProxy.isNotEmpty()) {
            val proxied = fetchFromCustomProxy(trimmedProxy)
            if (proxied != null) return@withContext proxied
        }

        fetchFromLiveCoinGeckoAndGeckoTerminal(selectedCategoryName)
    }

    suspend fun fetchCandles(
        token: TokenPairUsdc,
        timeframe: ChartTimeframe,
        proxyBaseUrl: String
    ): List<CandlePoint> = withContext(Dispatchers.IO) {
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        val activePool = ensureResolvedPoolAddress(token)

        if (trimmedProxy.isNotEmpty() && activePool.isNotBlank()) {
            val proxyCandles = fetchProxyPoolCandles(trimmedProxy, activePool, timeframe)
            if (proxyCandles.isNotEmpty()) return@withContext proxyCandles
        }

        if (activePool.isNotBlank()) {
            val gtCandles = fetchGeckoTerminalOhlcv(activePool, timeframe)
            if (gtCandles.isNotEmpty()) {
                return@withContext if (timeframe == ChartTimeframe.T15S) {
                    mergeWithLiveTicks(token.id, gtCandles, token.priceUsdc)
                } else {
                    gtCandles
                }
            }
        }

        // Fallback to genuine CoinGecko OHLC endpoint for CoinGecko-listed coins
        if (!token.id.startsWith("gt_")) {
            val cgOhlc = fetchCoinGeckoOhlc(token.id, timeframe)
            if (cgOhlc.isNotEmpty()) {
                return@withContext if (timeframe == ChartTimeframe.T15S) {
                    mergeWithLiveTicks(token.id, cgOhlc, token.priceUsdc)
                } else {
                    cgOhlc
                }
            }
        }

        // Return any accumulated real live ticks if historical OHLCV isn't available yet
        liveTickCandles[token.id]?.toList().orEmpty()
    }

    suspend fun fetchLiveSpotPrice(token: TokenPairUsdc, proxyBaseUrl: String): Double? = withContext(Dispatchers.IO) {
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        if (trimmedProxy.isNotEmpty() && !token.id.startsWith("gt_")) {
            runCatching {
                val raw = getJson("$trimmedProxy/api/prices?ids=${token.id}") ?: return@runCatching null
                val root = json.parseToJsonElement(raw).jsonObject
                val p = root[token.id]?.jsonObject?.get("usd")?.jsonPrimitive?.doubleOrNull
                    ?: root[token.id]?.jsonObject?.get("usdc")?.jsonPrimitive?.doubleOrNull
                if (p != null && p > 0.0) {
                    recordLiveTick(token.id, p)
                    return@withContext p
                }
            }
        }

        // Try Jupiter Price API v2 by mint address (fast, real-time DEX price)
        if (token.mintAddress.isNotBlank()) {
            runCatching {
                val jupUrl = "https://lite-api.jup.ag/price/v2?ids=${token.mintAddress}"
                val raw = getJson(jupUrl)
                if (raw != null) {
                    val root = json.parseToJsonElement(raw).jsonObject
                    val priceStr = root["data"]?.jsonObject
                        ?.get(token.mintAddress)?.jsonObject
                        ?.get("price")?.jsonPrimitive?.content
                    val p = priceStr?.toDoubleOrNull()
                    if (p != null && p > 0.0) {
                        recordLiveTick(token.id, p)
                        return@withContext p
                    }
                }
            }
        }

        // Fallback to CoinGecko /simple/price
        if (!token.id.startsWith("gt_")) {
            runCatching {
                val cgUrl = "https://api.coingecko.com/api/v3/simple/price?ids=${token.id}&vs_currencies=usd"
                val raw = getJson(cgUrl)
                if (raw != null) {
                    val root = json.parseToJsonElement(raw).jsonObject
                    val p = root[token.id]?.jsonObject?.get("usd")?.jsonPrimitive?.doubleOrNull
                    if (p != null && p > 0.0) {
                        recordLiveTick(token.id, p)
                        return@withContext p
                    }
                }
            }
        }
        null
    }

    suspend fun fetchLiveTokenPricesByMints(mints: List<String>): Map<String, Pair<Double, Double>> =
        withContext(Dispatchers.IO) {
            if (mints.isEmpty()) return@withContext emptyMap()
            val result = mutableMapOf<String, Pair<Double, Double>>()
            val distinct = mints.distinct().take(40)

            // 1. CoinGecko /simple/token_price/solana (gives USD price + real 24h change)
            runCatching {
                val joined = distinct.joinToString(",")
                val cgUrl =
                    "https://api.coingecko.com/api/v3/simple/token_price/solana?contract_addresses=$joined&vs_currencies=usd&include_24hr_change=true"
                val body = getJson(cgUrl)
                if (body != null) {
                    val root = json.parseToJsonElement(body).jsonObject
                    root.entries.forEach { (mintKey, valEl) ->
                        val obj = valEl.jsonObject
                        val usd = obj["usd"]?.jsonPrimitive?.doubleOrNull ?: return@forEach
                        val ch24 = obj["usd_24h_change"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                        result[mintKey] = usd to ch24
                    }
                }
            }

            // 2. Fill remaining mints via Jupiter Price API v2
            val missing = distinct.filterNot { it in result.keys }
            if (missing.isNotEmpty()) {
                runCatching {
                    val joined = missing.joinToString(",")
                    val jupUrl = "https://lite-api.jup.ag/price/v2?ids=$joined"
                    val body = getJson(jupUrl)
                    if (body != null) {
                        val dataObj = json.parseToJsonElement(body).jsonObject["data"]?.jsonObject
                        dataObj?.entries?.forEach { (mintKey, valEl) ->
                            val price = valEl.jsonObject["price"]?.jsonPrimitive?.content?.toDoubleOrNull()
                            if (price != null && price > 0.0) {
                                result[mintKey] = price to 0.0
                            }
                        }
                    }
                }
            }
            result
        }

    suspend fun fetchPoolLiveTrades(
        poolAddress: String,
        cluster: SolanaCluster = SolanaCluster.DEVNET,
        proxyBaseUrl: String = ""
    ): List<PoolTradeEntry> = withContext(Dispatchers.IO) {
        if (poolAddress.isBlank()) return@withContext emptyList()
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        runCatching {
            val url = if (trimmedProxy.isNotEmpty()) {
                "$trimmedProxy/api/trades/$poolAddress"
            } else {
                "https://api.geckoterminal.com/api/v2/networks/solana/pools/$poolAddress/trades"
            }
            val body = getJson(url)
                ?: if (trimmedProxy.isNotEmpty()) {
                    getJson("https://api.geckoterminal.com/api/v2/networks/solana/pools/$poolAddress/trades")
                } else {
                    null
                }
                ?: return@withContext emptyList()
            val dataArr = json.parseToJsonElement(body).jsonObject["data"]?.jsonArray ?: return@withContext emptyList()
            dataArr.mapNotNull { el ->
                val attrs = el.jsonObject["attributes"]?.jsonObject ?: return@mapNotNull null
                val txHash = attrs["tx_hash"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val trader = attrs["tx_from_address"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val kind = attrs["kind"]?.jsonPrimitive?.content ?: "buy"
                val volUsd = attrs["volume_in_usd"]?.jsonPrimitive?.content?.toDoubleOrNull()
                    ?: attrs["volume_in_usd"]?.jsonPrimitive?.doubleOrNull
                    ?: 0.0
                val tsIso = attrs["block_timestamp"]?.jsonPrimitive?.content ?: ""
                PoolTradeEntry(
                    txHash = txHash,
                    traderAddress = trader,
                    kind = kind,
                    volumeUsd = volUsd,
                    timestampIso = tsIso,
                    explorerUrl = "https://explorer.solana.com/tx/$txHash${cluster.explorerClusterParam}"
                )
            }
        }.getOrDefault(emptyList())
    }

    suspend fun fetchTopGainersLosers(
        tokens: List<TokenPairUsdc>,
        proxyBaseUrl: String
    ): List<MarketMoverItem> = withContext(Dispatchers.IO) {
        val trimmedProxy = proxyBaseUrl.trim().trimEnd('/')
        if (trimmedProxy.isNotEmpty()) {
            val proxied = runCatching {
                val raw = getJson("$trimmedProxy/api/gainers-losers") ?: return@runCatching emptyList<MarketMoverItem>()
                val arr = json.parseToJsonElement(raw).jsonArray
                arr.mapNotNull { el ->
                    val obj = el.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val sym = obj["symbol"]?.jsonPrimitive?.content?.uppercase() ?: return@mapNotNull null
                    val name = obj["name"]?.jsonPrimitive?.content ?: sym
                    val price = obj["priceUsd"]?.jsonPrimitive?.doubleOrNull
                        ?: obj["usd"]?.jsonPrimitive?.doubleOrNull
                        ?: return@mapNotNull null
                    val ch24 = obj["change24hPct"]?.jsonPrimitive?.doubleOrNull
                        ?: obj["usd_24h_change"]?.jsonPrimitive?.doubleOrNull
                        ?: 0.0
                    val vol = obj["volume24hUsd"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val mint = obj["mintAddress"]?.jsonPrimitive?.content ?: ""
                    val img = obj["image"]?.jsonPrimitive?.content
                    MarketMoverItem(
                        tokenId = id,
                        symbol = sym,
                        name = name,
                        priceUsd = price,
                        change24hPct = ch24,
                        volume24hUsd = vol,
                        mintAddress = mint,
                        iconUrl = img,
                        isGainer = ch24 >= 0.0
                    )
                }
            }.getOrDefault(emptyList())
            if (proxied.isNotEmpty()) return@withContext proxied
        }

        // Fallback using live CoinGecko + GeckoTerminal market data already synced
        val sourceTokens = if (tokens.isNotEmpty()) {
            tokens
        } else {
            fetchMarkets(proxyBaseUrl = "", selectedCategoryName = "All").tokens
        }

        val topGainers = sourceTokens
            .filter { it.change24hPct > 0.0 }
            .sortedByDescending { it.change24hPct }
            .take(8)
        val topLosers = sourceTokens
            .filter { it.change24hPct < 0.0 }
            .sortedBy { it.change24hPct }
            .take(6)

        (topGainers + topLosers)
            .distinctBy { it.id }
            .sortedByDescending { kotlin.math.abs(it.change24hPct) }
            .map { tok ->
                MarketMoverItem(
                    tokenId = tok.id,
                    symbol = tok.symbol,
                    name = tok.name,
                    priceUsd = tok.priceUsdc,
                    change24hPct = tok.change24hPct,
                    volume24hUsd = tok.volume24hUsd,
                    mintAddress = tok.mintAddress,
                    iconUrl = tok.iconUrl,
                    isGainer = tok.change24hPct >= 0.0
                )
            }
    }

    fun buildCategoryBaskets(
        tokens: List<TokenPairUsdc>,
        categories: List<MarketCategory>
    ): List<CategoryBasketPreset> {
        if (tokens.isEmpty()) return emptyList()
        val themeMeta = listOf(
            Triple("solana-meme-coins", "Memes", "High-beta Solana meme momentum basket"),
            Triple("depin", "DePIN", "Decentralized physical infrastructure & IoT tokens"),
            Triple("artificial-intelligence", "Solana AI", "Autonomous agents & compute networks on Solana"),
            Triple("decentralized-finance-defi", "DeFi", "Core Solana DEXs, lending, and aggregator rails"),
            Triple("liquid-staking-tokens", "Liquid Staking", "SOL yield-bearing LST ecosystem index"),
            Triple("gaming", "Gaming", "Solana Web3 gaming & metaverse ecosystems")
        )
        val catChangeByName = categories.associate { it.name.lowercase() to it.marketCapChange24h }

        return themeMeta.mapNotNull { (catId, displayName, tagline) ->
            val matching = tokens.filter { it.category.equals(displayName, ignoreCase = true) }
                .sortedByDescending { it.marketCapUsd.takeIf { mc -> mc > 0.0 } ?: it.volume24hUsd }
                .take(4)
            val fallbackBasket = if (matching.size >= 2) {
                matching
            } else {
                tokens.sortedByDescending { it.volume24hUsd }.take(4)
            }
            if (fallbackBasket.isEmpty()) return@mapNotNull null

            val weightsRaw = fallbackBasket.map { max(it.marketCapUsd.takeIf { mc -> mc > 0.0 } ?: it.volume24hUsd, 1.0) }
            val sumWeights = weightsRaw.sum().coerceAtLeast(1.0)
            val intWeights = weightsRaw.map { ((it / sumWeights) * 100.0).toInt().coerceAtLeast(10) }.toMutableList()
            val diff = 100 - intWeights.sum()
            if (intWeights.isNotEmpty()) {
                intWeights[0] = (intWeights[0] + diff).coerceAtLeast(10)
            }

            val constituents = fallbackBasket.mapIndexed { idx, tok ->
                BasketConstituent(
                    tokenId = tok.id,
                    symbol = tok.symbol,
                    name = tok.name,
                    mintAddress = tok.mintAddress,
                    priceUsdc = tok.priceUsdc,
                    change24hPct = tok.change24hPct,
                    weightPct = intWeights[idx],
                    iconUrl = tok.iconUrl
                )
            }
            CategoryBasketPreset(
                categoryId = catId,
                categoryName = displayName,
                tagline = tagline,
                marketCapChange24h = catChangeByName[displayName.lowercase()]
                    ?: constituents.sumOf { it.change24hPct * (it.weightPct / 100.0) },
                constituents = constituents
            )
        }
    }

    suspend fun resolveBestPoolAddress(token: TokenPairUsdc): String = withContext(Dispatchers.IO) {
        ensureResolvedPoolAddress(token)
    }

    private fun ensureResolvedPoolAddress(token: TokenPairUsdc): String {
        if (token.poolAddress.isNotBlank()) return token.poolAddress
        if (token.mintAddress.isBlank()) return ""
        resolvedPoolCache[token.mintAddress]?.let { return it.poolAddress }

        val fetched = fetchTopPoolForMint(token.mintAddress)
        if (fetched != null) {
            resolvedPoolCache[token.mintAddress] = fetched
            return fetched.poolAddress
        }
        return ""
    }

    private fun fetchTopPoolForMint(mintAddress: String): ResolvedPoolInfo? {
        return runCatching {
            val url = "https://api.geckoterminal.com/api/v2/networks/solana/tokens/$mintAddress/pools?page=1"
            val body = getJson(url) ?: return@runCatching null
            val dataArr = json.parseToJsonElement(body).jsonObject["data"]?.jsonArray ?: return@runCatching null
            val first = dataArr.firstOrNull()?.jsonObject ?: return@runCatching null
            val attrs = first["attributes"]?.jsonObject ?: return@runCatching null
            val poolAddr = attrs["address"]?.jsonPrimitive?.content ?: return@runCatching null
            val reserveUsd = attrs["reserve_in_usd"]?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["reserve_in_usd"]?.jsonPrimitive?.doubleOrNull ?: 0.0
            val vol24h = attrs["volume_usd"]?.jsonObject?.get("h24")?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["volume_usd"]?.jsonObject?.get("h24")?.jsonPrimitive?.doubleOrNull ?: 0.0
            val dexName = first["relationships"]?.jsonObject
                ?.get("dex")?.jsonObject
                ?.get("data")?.jsonObject
                ?.get("id")?.jsonPrimitive?.content ?: "Solana DEX"
            val priceUsd = attrs["base_token_price_usd"]?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["base_token_price_usd"]?.jsonPrimitive?.doubleOrNull
            val ch24h = attrs["price_change_percentage"]?.jsonObject
                ?.get("h24")?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["price_change_percentage"]?.jsonObject
                    ?.get("h24")?.jsonPrimitive?.doubleOrNull
            ResolvedPoolInfo(poolAddr, reserveUsd, vol24h, dexName, priceUsd, ch24h)
        }.getOrNull()
    }

    private fun fetchFromLiveCoinGeckoAndGeckoTerminal(selectedCategoryName: String): MarketFeedResult {
        ensureCoinGeckoSolanaMintCatalogLoaded()

        val categories = fetchLiveCategories()
        val selectedCgCatId = categories.firstOrNull {
            it.name.equals(selectedCategoryName, ignoreCase = true)
        }?.id ?: "solana-ecosystem"

        // 1. Live GeckoTerminal trending + top Solana pools (real pools, reserves, mints, logos)
        val gtPoolsByMint = linkedMapOf<String, TokenPairUsdc>()
        val gtPoolsBySymbol = linkedMapOf<String, TokenPairUsdc>()
        var gtSuccess = false

        listOf(
            "https://api.geckoterminal.com/api/v2/networks/solana/trending_pools?include=base_token,quote_token&page=1",
            "https://api.geckoterminal.com/api/v2/networks/solana/pools?include=base_token,quote_token&page=1"
        ).forEach { endpoint ->
            runCatching {
                val body = getJson(endpoint) ?: return@runCatching
                val parsed = parseGeckoTerminalPoolsResponse(body)
                if (parsed.isNotEmpty()) gtSuccess = true
                parsed.forEach { pool ->
                    val existing = gtPoolsByMint[pool.mintAddress]
                    if (existing == null || pool.poolLiquidityUsd > existing.poolLiquidityUsd) {
                        gtPoolsByMint[pool.mintAddress] = pool
                        gtPoolsBySymbol[pool.symbol.uppercase()] = pool
                    }
                    resolvedPoolCache[pool.mintAddress] = ResolvedPoolInfo(
                        poolAddress = pool.poolAddress,
                        reserveUsd = pool.poolLiquidityUsd,
                        volume24hUsd = pool.volume24hUsd,
                        dexName = pool.dexName,
                        priceUsd = pool.priceUsdc,
                        change24hPct = pool.change24hPct
                    )
                }
            }
        }

        // 2. Live CoinGecko Solana Ecosystem Markets (plus active category if different)
        val cgTokens = mutableListOf<TokenPairUsdc>()
        var cgSuccess = false

        val cgCategoriesToQuery = if (selectedCgCatId == "solana-ecosystem") {
            listOf("solana-ecosystem" to "All")
        } else {
            listOf("solana-ecosystem" to "All", selectedCgCatId to selectedCategoryName)
        }

        val seenCgIds = mutableSetOf<String>()
        cgCategoriesToQuery.forEach { (cgCatId, displayCatName) ->
            runCatching {
                val cgUrl =
                    "https://api.coingecko.com/api/v3/coins/markets?vs_currency=usd&category=$cgCatId&order=volume_desc&per_page=40&page=1&sparkline=false&price_change_percentage=24h"
                val body = getJson(cgUrl) ?: return@runCatching
                val arr = json.parseToJsonElement(body).jsonArray
                if (arr.isNotEmpty()) cgSuccess = true
                for (item in arr) {
                    val obj = item.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content ?: continue
                    val symbol = obj["symbol"]?.jsonPrimitive?.content?.uppercase() ?: continue
                    if (symbol == "USDC" || symbol == "USDT" || symbol == "USDS") continue
                    val name = obj["name"]?.jsonPrimitive?.content ?: symbol
                    val price = obj["current_price"]?.jsonPrimitive?.doubleOrNull ?: continue
                    if (price <= 0.0) continue
                    val change24h = obj["price_change_percentage_24h"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val volume24h = obj["total_volume"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val marketCap = obj["market_cap"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val iconUrl = obj["image"]?.jsonPrimitive?.content

                    val resolvedMint = coinGeckoMintCache[id]
                        ?: symbolToCoinGeckoMintCache[symbol]?.takeIf { it.first == id }?.second
                        ?: gtPoolsBySymbol[symbol]?.mintAddress
                        ?: if (symbol == "SOL") "So11111111111111111111111111111111111111112" else ""

                    // Skip CoinGecko entries that don't have a real Solana SPL mint address
                    if (resolvedMint.isBlank()) continue

                    val gtMatch = gtPoolsByMint[resolvedMint] ?: gtPoolsBySymbol[symbol]
                    val realPoolAddr = gtMatch?.poolAddress ?: resolvedPoolCache[resolvedMint]?.poolAddress ?: ""
                    val realLiquidity = gtMatch?.poolLiquidityUsd
                        ?: resolvedPoolCache[resolvedMint]?.reserveUsd
                        ?: max(volume24h * 0.25, 0.0)

                    recordLiveTick(id, price)

                    val categoryLabel = if (displayCatName != "All") {
                        displayCatName
                    } else {
                        inferSolanaCategoryLabel(id, symbol, name)
                    }

                    if (!seenCgIds.add(id)) {
                        // Update category label if fetched under a specific CoinGecko category
                        if (displayCatName != "All") {
                            val idx = cgTokens.indexOfFirst { it.id == id }
                            if (idx >= 0) cgTokens[idx] = cgTokens[idx].copy(category = displayCatName)
                        }
                        continue
                    }

                    cgTokens += TokenPairUsdc(
                        id = id,
                        symbol = symbol,
                        name = name,
                        mintAddress = resolvedMint,
                        poolAddress = realPoolAddr,
                        category = categoryLabel,
                        priceUsdc = price,
                        change24hPct = change24h,
                        poolLiquidityUsd = realLiquidity,
                        volume24hUsd = gtMatch?.volume24hUsd ?: volume24h,
                        liquidityTier = SlippageCalculator.classifyLiquidityTier(realLiquidity),
                        decimals = if (symbol == "SOL") 9 else 6,
                        dexName = gtMatch?.dexName ?: "Solana DEX",
                        marketCapUsd = marketCap,
                        iconUrl = iconUrl ?: gtMatch?.iconUrl
                    )
                }
            }
        }

        if (!cgSuccess && !gtSuccess) {
            return MarketFeedResult(
                tokens = emptyList(),
                categories = categories,
                sourceLabel = "Offline • CoinGecko Unreachable",
                lastUpdatedMillis = System.currentTimeMillis(),
                errorMessage = "Unable to load live Solana prices from CoinGecko or GeckoTerminal. Check your connection and tap Refresh."
            )
        }

        // Merge CoinGecko primary tokens with pure GeckoTerminal Solana DEX pools not yet in list
        val presentMints = cgTokens.map { it.mintAddress }.toSet()
        val extraGtPools = gtPoolsByMint.values
            .filter { it.mintAddress !in presentMints && it.symbol != "SOL" && it.symbol != "USDC" }
            .take(15)
        extraGtPools.forEach { recordLiveTick(it.id, it.priceUsdc) }

        val combined = (cgTokens + extraGtPools)
            .sortedByDescending { it.volume24hUsd }

        val source = when {
            cgSuccess && gtSuccess -> "Live CoinGecko + GeckoTerminal"
            cgSuccess -> "Live CoinGecko API"
            else -> "Live GeckoTerminal Pools"
        }

        return MarketFeedResult(
            tokens = combined,
            categories = categories,
            sourceLabel = source,
            lastUpdatedMillis = System.currentTimeMillis(),
            errorMessage = if (combined.isEmpty()) "No live Solana/USDC markets returned." else null
        )
    }

    private fun parseGeckoTerminalPoolsResponse(body: String): List<TokenPairUsdc> {
        val root = json.parseToJsonElement(body).jsonObject
        val tokenMetaById = mutableMapOf<String, Pair<String, String?>>() // "solana_<mint>" -> (symbol, imageUrl)
        val includedArr = root["included"]?.jsonArray ?: JsonArray(emptyList())
        for (inc in includedArr) {
            val incObj = inc.jsonObject
            val incId = incObj["id"]?.jsonPrimitive?.content ?: continue
            val attrs = incObj["attributes"]?.jsonObject ?: continue
            val sym = attrs["symbol"]?.jsonPrimitive?.content?.uppercase() ?: ""
            val img = attrs["image_url"]?.jsonPrimitive?.content
            tokenMetaById[incId] = sym to img
        }

        val dataArr = root["data"]?.jsonArray ?: JsonArray(emptyList())
        val out = mutableListOf<TokenPairUsdc>()
        for (poolEl in dataArr) {
            val poolObj = poolEl.jsonObject
            val attrs = poolObj["attributes"]?.jsonObject ?: continue
            val poolAddress = attrs["address"]?.jsonPrimitive?.content ?: continue
            val poolName = attrs["name"]?.jsonPrimitive?.content ?: continue
            val basePrice = attrs["base_token_price_usd"]?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["base_token_price_usd"]?.jsonPrimitive?.doubleOrNull
                ?: continue
            if (basePrice <= 0.0) continue

            val reserveUsd = attrs["reserve_in_usd"]?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["reserve_in_usd"]?.jsonPrimitive?.doubleOrNull
                ?: 0.0
            val change24h = attrs["price_change_percentage"]?.jsonObject
                ?.get("h24")?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["price_change_percentage"]?.jsonObject
                    ?.get("h24")?.jsonPrimitive?.doubleOrNull
                ?: 0.0
            val vol24h = attrs["volume_usd"]?.jsonObject
                ?.get("h24")?.jsonPrimitive?.content?.toDoubleOrNull()
                ?: attrs["volume_usd"]?.jsonObject
                    ?.get("h24")?.jsonPrimitive?.doubleOrNull
                ?: 0.0

            val rels = poolObj["relationships"]?.jsonObject
            val baseTokenId = rels?.get("base_token")?.jsonObject
                ?.get("data")?.jsonObject
                ?.get("id")?.jsonPrimitive?.content ?: ""
            val mintAddress = baseTokenId.removePrefix("solana_")
            if (mintAddress.isBlank()) continue

            val dexId = rels?.get("dex")?.jsonObject
                ?.get("data")?.jsonObject
                ?.get("id")?.jsonPrimitive?.content ?: "Solana DEX"

            val meta = tokenMetaById[baseTokenId]
            val symbol = (meta?.first?.takeIf { it.isNotBlank() }
                ?: poolName.substringBefore("/").trim().uppercase()).take(12)
            if (symbol.isBlank() || symbol == "USDC" || symbol == "USDT") continue

            val catLabel = inferSolanaCategoryLabel(symbol.lowercase(), symbol, poolName)
            out += TokenPairUsdc(
                id = "gt_${mintAddress.take(12)}",
                symbol = symbol,
                name = poolName.substringBefore("/").trim(),
                mintAddress = mintAddress,
                poolAddress = poolAddress,
                category = catLabel,
                priceUsdc = basePrice,
                change24hPct = change24h,
                poolLiquidityUsd = reserveUsd,
                volume24hUsd = vol24h,
                liquidityTier = SlippageCalculator.classifyLiquidityTier(reserveUsd),
                decimals = 6,
                dexName = dexId.replace("-", " ").replaceFirstChar { it.uppercase() },
                iconUrl = meta?.second
            )
        }
        return out
    }

    private fun ensureCoinGeckoSolanaMintCatalogLoaded() {
        if (mintCatalogLoaded && coinGeckoMintCache.isNotEmpty()) return
        runCatching {
            val url = "https://api.coingecko.com/api/v3/coins/list?include_platform=true"
            val body = getJson(url) ?: return
            val arr = json.parseToJsonElement(body).jsonArray
            for (el in arr) {
                val obj = el.jsonObject
                val id = obj["id"]?.jsonPrimitive?.content ?: continue
                val symbol = obj["symbol"]?.jsonPrimitive?.content?.uppercase() ?: ""
                val platforms = obj["platforms"]?.jsonObject ?: continue
                val solMint = platforms["solana"]?.jsonPrimitive?.content?.trim()
                if (!solMint.isNullOrBlank()) {
                    coinGeckoMintCache[id] = solMint
                    if (symbol.isNotBlank()) {
                        symbolToCoinGeckoMintCache.putIfAbsent(symbol, id to solMint)
                    }
                }
            }
            if (coinGeckoMintCache.isNotEmpty()) {
                mintCatalogLoaded = true
            }
        }
    }

    private fun fetchLiveCategories(): List<MarketCategory> {
        val fetched = runCatching {
            val url = "https://api.coingecko.com/api/v3/coins/categories?order=market_cap_desc"
            val body = getJson(url) ?: return@runCatching emptyList<MarketCategory>()
            val arr = json.parseToJsonElement(body).jsonArray
            val changeById = mutableMapOf<String, Double>()
            for (item in arr) {
                val obj = item.jsonObject
                val id = obj["id"]?.jsonPrimitive?.content ?: continue
                val ch = obj["market_cap_change_24h"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                changeById[id] = ch
            }
            categoryMapping.map { cat ->
                cat.copy(marketCapChange24h = changeById[cat.id] ?: 0.0)
            }
        }.getOrDefault(emptyList())
        return fetched.ifEmpty { categoryMapping }
    }

    private fun fetchFromCustomProxy(proxyBase: String): MarketFeedResult? {
        return runCatching {
            val categories = fetchProxyCategories(proxyBase) ?: categoryMapping
            val raw = getJson("$proxyBase/api/markets?network=solana")
                ?: getJson("$proxyBase/api/prices")
                ?: return null
            val root = json.parseToJsonElement(raw)
            val parsedTokens = if (root is JsonArray) {
                root.mapNotNull { el ->
                    val obj = el.jsonObject
                    val id = obj["id"]?.jsonPrimitive?.content ?: return@mapNotNull null
                    val symbol = obj["symbol"]?.jsonPrimitive?.content?.uppercase() ?: return@mapNotNull null
                    val name = obj["name"]?.jsonPrimitive?.content ?: symbol
                    val mint = obj["mintAddress"]?.jsonPrimitive?.content ?: obj["mint"]?.jsonPrimitive?.content ?: ""
                    val pool = obj["poolAddress"]?.jsonPrimitive?.content ?: obj["pool"]?.jsonPrimitive?.content ?: ""
                    val price = obj["priceUsdc"]?.jsonPrimitive?.doubleOrNull
                        ?: obj["current_price"]?.jsonPrimitive?.doubleOrNull
                        ?: obj["usd"]?.jsonPrimitive?.doubleOrNull
                        ?: return@mapNotNull null
                    val ch24 = obj["change24hPct"]?.jsonPrimitive?.doubleOrNull
                        ?: obj["price_change_percentage_24h"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val liq = obj["poolLiquidityUsd"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val vol = obj["volume24hUsd"]?.jsonPrimitive?.doubleOrNull
                        ?: obj["total_volume"]?.jsonPrimitive?.doubleOrNull ?: 0.0
                    val cat = obj["category"]?.jsonPrimitive?.content ?: "DeFi"
                    TokenPairUsdc(
                        id = id,
                        symbol = symbol,
                        name = name,
                        mintAddress = mint,
                        poolAddress = pool,
                        category = cat,
                        priceUsdc = price,
                        change24hPct = ch24,
                        poolLiquidityUsd = liq,
                        volume24hUsd = vol,
                        liquidityTier = SlippageCalculator.classifyLiquidityTier(liq),
                        iconUrl = obj["image"]?.jsonPrimitive?.content
                    )
                }
            } else {
                emptyList()
            }
            if (parsedTokens.isEmpty()) return null
            MarketFeedResult(
                tokens = parsedTokens,
                categories = categories,
                sourceLabel = "Live Proxy Connected",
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
            if (parsed.isEmpty()) null else listOf(MarketCategory("solana-ecosystem", "All")) + parsed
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

    private fun fetchCoinGeckoOhlc(coinId: String, timeframe: ChartTimeframe): List<CandlePoint> {
        val days = when (timeframe) {
            ChartTimeframe.T15S, ChartTimeframe.T1M, ChartTimeframe.T5M, ChartTimeframe.T15M -> 1
            ChartTimeframe.T1H, ChartTimeframe.T4H -> 7
            ChartTimeframe.T1D -> 30
        }
        return runCatching {
            val url = "https://api.coingecko.com/api/v3/coins/$coinId/ohlc?vs_currency=usd&days=$days"
            val body = getJson(url) ?: return emptyList()
            val arr = json.parseToJsonElement(body).jsonArray
            arr.mapNotNull { row ->
                val items = row.jsonArray
                if (items.size < 5) return@mapNotNull null
                val tsMs = items[0].jsonPrimitive.longOrNull ?: return@mapNotNull null
                val o = items[1].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
                val h = items[2].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
                val l = items[3].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
                val c = items[4].jsonPrimitive.doubleOrNull ?: return@mapNotNull null
                CandlePoint(tsMs / 1000L, o, h, l, c, 0.0)
            }.sortedBy { it.timestampSec }.takeLast(42)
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

    private fun recordLiveTick(tokenId: String, spotPrice: Double) {
        if (spotPrice <= 0.0) return
        val nowBucket = (System.currentTimeMillis() / 1000L / 15L) * 15L
        val buffer = liveTickCandles.getOrPut(tokenId) { mutableListOf() }
        synchronized(buffer) {
            val last = buffer.lastOrNull()
            if (last != null && last.timestampSec == nowBucket) {
                buffer[buffer.lastIndex] = last.copy(
                    high = maxOf(last.high, spotPrice),
                    low = minOf(last.low, spotPrice),
                    close = spotPrice
                )
            } else {
                val open = last?.close ?: spotPrice
                buffer += CandlePoint(
                    timestampSec = nowBucket,
                    open = open,
                    high = maxOf(open, spotPrice),
                    low = minOf(open, spotPrice),
                    close = spotPrice,
                    volume = 0.0
                )
                if (buffer.size > 40) buffer.removeAt(0)
            }
        }
    }

    private fun mergeWithLiveTicks(
        tokenId: String,
        baseCandles: List<CandlePoint>,
        spotPrice: Double
    ): List<CandlePoint> {
        val ticks = liveTickCandles[tokenId]?.toList().orEmpty()
        if (ticks.isEmpty()) {
            if (baseCandles.isNotEmpty() && spotPrice > 0.0) {
                val last = baseCandles.last()
                return baseCandles.dropLast(1) + last.copy(
                    high = maxOf(last.high, spotPrice),
                    low = minOf(last.low, spotPrice),
                    close = spotPrice
                )
            }
            return baseCandles
        }
        val firstTickTs = ticks.first().timestampSec
        val historical = baseCandles.filter { it.timestampSec < firstTickTs }
        return (historical + ticks).takeLast(42)
    }

    private fun inferSolanaCategoryLabel(id: String, symbol: String, name: String): String {
        val hay = "$id $symbol $name".lowercase()
        return when {
            hay.contains("bonk") || hay.contains("wif") || hay.contains("popcat") ||
                hay.contains("samo") || hay.contains("fart") || hay.contains("pnut") ||
                hay.contains("pengu") || hay.contains("meme") -> "Memes"
            hay.contains("jito") || hay.contains("msol") || hay.contains("bsol") ||
                hay.contains("staked") -> "Liquid Staking"
            hay.contains("render") || hay.contains("helium") || hay.contains("hnt") ||
                hay.contains("hivemapper") || hay.contains("io.net") -> "DePIN"
            hay.contains("nosana") || hay.contains("ai16z") || hay.contains("griffain") ||
                hay.contains("virtual") || hay.contains("ai") -> "Solana AI"
            hay.contains("atlas") || hay.contains("gmt") || hay.contains("aurory") -> "Gaming"
            else -> "DeFi"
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
