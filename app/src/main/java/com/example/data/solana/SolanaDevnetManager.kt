package com.example.data.solana

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Base64
import com.example.domain.model.OnChainTokenHolding
import com.example.domain.model.OnChainTxItem
import com.example.domain.model.SmartContractProgramInfo
import com.example.domain.model.SolanaCluster
import com.example.domain.model.SwapQuotePreview
import com.example.domain.model.TokenPairUsdc
import com.example.domain.model.WalletState
import com.funkatronics.encoders.Base58
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import com.solana.mobilewalletadapter.clientlib.ConnectionIdentity
import com.solana.mobilewalletadapter.clientlib.MobileWalletAdapter
import com.solana.mobilewalletadapter.clientlib.Solana
import com.solana.mobilewalletadapter.clientlib.TransactionResult
import com.solana.programs.AssociatedTokenProgram
import com.solana.programs.MemoProgram
import com.solana.programs.SystemProgram
import com.solana.programs.TokenProgram
import com.solana.publickey.SolanaPublicKey
import com.solana.transaction.AccountMeta
import com.solana.transaction.Message
import com.solana.transaction.Transaction
import com.solana.transaction.TransactionInstruction
import com.solanamobile.seekerconnect.DappIdentity
import com.solanamobile.seekerconnect.SeekerConnectConfig
import com.solanamobile.seekerconnect.WalletAvailability
import com.solanamobile.seekerconnect.android.MwaSeekerLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.TimeUnit
import kotlin.math.pow

sealed class WalletActionOutcome {
    data class Connected(val walletState: WalletState) : WalletActionOutcome()
    data class TxConfirmed(val signature: String, val explorerUrl: String) : WalletActionOutcome()
    data class NoWalletInstalled(val message: String) : WalletActionOutcome()
    data class Failure(val message: String) : WalletActionOutcome()
}

data class OnChainPortfolioSyncResult(
    val solBalance: Double,
    val usdcBalance: Double,
    val skrBalance: Double = 0.0,
    val hasSeekerGenesisToken: Boolean = false,
    val seekerGenesisMint: String? = null,
    val holdings: List<OnChainTokenHolding>,
    val recentTxs: List<OnChainTxItem>,
    val rpcSuccess: Boolean,
    val errorMessage: String? = null
)

class SolanaDevnetManager {

    companion object {
        const val DEVNET_RPC_URL = "https://api.devnet.solana.com"
        const val MAINNET_RPC_URL = "https://api.mainnet-beta.solana.com"

        const val SYSTEM_PROGRAM_ID = "11111111111111111111111111111111"
        const val TOKEN_PROGRAM_ID = "TokenkegQfeZyiNwAJbNbGKPFXCWuBvf9Ss623VQ5DA"
        const val TOKEN_2022_PROGRAM_ID = "TokenzQdBNbLqP5VEhdkAS6EPFLC1PHnBqCXEpPxuEb"
        const val ASSOCIATED_TOKEN_PROGRAM_ID = "ATokenGPvbdGVxr1b2hvZbsiqW5xWH25efTNsLJA8knL"
        const val MEMO_PROGRAM_ID = "MemoSq4gqABAXKb96qnH8TysNcWxMyWCqXgDLGmfcHr"
        const val COMPUTE_BUDGET_PROGRAM_ID = "ComputeBudget111111111111111111111111111111"
        const val JUPITER_V6_PROGRAM_ID = "JUP6LkbZbjS1jKKwapdHNy74zcZ3tLUZoi5QNyVTaV4"
        const val WRAPPED_SOL_MINT = "So11111111111111111111111111111111111111112"

        const val SEEKER_GENESIS_GROUP_ADDRESS = "GT22s89nU4iWFkNXj1Bw6uYhJJWDRPpShHt4Bk8f99Te"
        const val SKR_MINT_ADDRESS = "SKRbvo6Gf7GondiT3BbTfuRDPqLWei4j2Qy2NPGZhW3"

        val DEPLOYED_SMART_CONTRACTS = listOf(
            SmartContractProgramInfo(
                name = "Jupiter Aggregator v6",
                programId = JUPITER_V6_PROGRAM_ID,
                role = "Mainnet USDC / SPL DEX Swap Router"
            ),
            SmartContractProgramInfo(
                name = "Seeker Genesis Group (SGT)",
                programId = SEEKER_GENESIS_GROUP_ADDRESS,
                role = "Token-2022 Hardware Device Verification"
            ),
            SmartContractProgramInfo(
                name = "SKR Ecosystem Mint",
                programId = SKR_MINT_ADDRESS,
                role = "Solana Mobile Seeker Utility & Governance Token"
            ),
            SmartContractProgramInfo(
                name = "SPL Token Program",
                programId = TOKEN_PROGRAM_ID,
                role = "USDC & SPL Token Account Balances / Transfers"
            ),
            SmartContractProgramInfo(
                name = "SPL Token-2022 Program",
                programId = TOKEN_2022_PROGRAM_ID,
                role = "Token Extensions & SGT Metadata Resolution"
            ),
            SmartContractProgramInfo(
                name = "Associated Token Account",
                programId = ASSOCIATED_TOKEN_PROGRAM_ID,
                role = "Deterministic ATA Derivation & Creation"
            ),
            SmartContractProgramInfo(
                name = "SPL Memo Program",
                programId = MEMO_PROGRAM_ID,
                role = "On-Chain Order & Milestone Attestations"
            ),
            SmartContractProgramInfo(
                name = "Compute Budget Program",
                programId = COMPUTE_BUDGET_PROGRAM_ID,
                role = "Priority Fees & Compute Unit Allocation"
            ),
            SmartContractProgramInfo(
                name = "Solana System Program",
                programId = SYSTEM_PROGRAM_ID,
                role = "Native SOL Balances & Transfers"
            )
        )

        fun rpcUrlFor(cluster: SolanaCluster, customRpcUrl: String): String {
            val trimmed = customRpcUrl.trim()
            return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
                trimmed
            } else {
                cluster.defaultRpcUrl
            }
        }

        fun explorerTxUrl(signature: String, cluster: SolanaCluster = SolanaCluster.DEVNET): String =
            "https://explorer.solana.com/tx/$signature${cluster.explorerClusterParam}"

        fun explorerAddressUrl(address: String, cluster: SolanaCluster = SolanaCluster.DEVNET): String =
            "https://explorer.solana.com/address/$address${cluster.explorerClusterParam}"
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(18, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    private val walletAdapter = MobileWalletAdapter(
        connectionIdentity = ConnectionIdentity(
            identityUri = Uri.parse("https://pocketdex.app"),
            iconUri = Uri.parse("favicon.ico"),
            identityName = "PocketDEX"
        )
    )

    fun inspectDeviceWalletAvailability(context: Context, cluster: SolanaCluster): String {
        val linkAvailability = runCatching {
            val config = SeekerConnectConfig(
                identity = DappIdentity(
                    name = "PocketDEX",
                    uri = "https://pocketdex.app",
                    icon = "favicon.ico"
                ),
                chain = cluster.mwaChain
            )
            MwaSeekerLink(context).walletAvailability(config)
        }.getOrNull()

        val installedMwaHandlers = runCatching {
            val localIntent = Intent(Intent.ACTION_VIEW, Uri.parse("solana-wallet://v1/associate/local"))
            val genericIntent = Intent(Intent.ACTION_VIEW, Uri.parse("solana-wallet://"))
            val flags = PackageManager.MATCH_DEFAULT_ONLY
            (context.packageManager.queryIntentActivities(localIntent, flags) +
                context.packageManager.queryIntentActivities(genericIntent, flags))
                .mapNotNull { it.loadLabel(context.packageManager).toString() }
                .distinct()
        }.getOrDefault(emptyList())

        return when {
            linkAvailability == WalletAvailability.CERTIFIED ->
                "Seeker Seed Vault / Certified MWA Ready"
            installedMwaHandlers.isNotEmpty() ->
                "MWA Ready (${installedMwaHandlers.joinToString(", ")})"
            linkAvailability == WalletAvailability.OTHER ->
                "MWA Wallet Detected"
            else ->
                "Tap Connect to launch Seeker Seed Vault / MWA wallet (or use Watch Mode)"
        }
    }

    suspend fun connectWallet(
        sender: ActivityResultSender,
        cluster: SolanaCluster = SolanaCluster.MAINNET_BETA,
        existingAuthToken: String? = null
    ): WalletActionOutcome {
        walletAdapter.blockchain = if (cluster == SolanaCluster.MAINNET_BETA) Solana.Mainnet else Solana.Devnet
        walletAdapter.authToken = existingAuthToken

        val result = walletAdapter.transact(sender) { authResult ->
            val firstAccount = authResult.accounts.firstOrNull()
                ?: throw IllegalStateException("Wallet returned no authorized accounts.")
            val pubKeyBase58 = Base58.encodeToString(firstAccount.publicKey)
            val walletLabel = authResult.walletUriBase?.host
                ?: firstAccount.accountLabel
                ?: "Solana Smart Wallet"
            Triple(pubKeyBase58, walletLabel, authResult.authToken)
        }

        return when (result) {
            is TransactionResult.Success -> {
                val (pubKey, label, token) = result.payload
                WalletActionOutcome.Connected(
                    WalletState(
                        isConnected = true,
                        isReadOnly = false,
                        cluster = cluster,
                        publicKeyBase58 = pubKey,
                        walletName = label,
                        authToken = token,
                        isBusy = false,
                        statusMessage = "Authorized via MWA on Solana ${cluster.label}"
                    )
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled(
                    "No MWA / Seeker wallet app found. Install Phantom, Solflare, or Seed Vault, or connect any wallet in Watch Mode."
                )
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(
                    result.e.message ?: "Wallet authorization was cancelled."
                )
            }
        }
    }

    suspend fun resolveWalletAddressInput(rawInput: String): Result<String> = withContext(Dispatchers.IO) {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Enter a Solana address or .sol domain."))
        }
        if (trimmed.endsWith(".sol", ignoreCase = true)) {
            val domain = trimmed.lowercase().removeSuffix(".sol")
            val resolved = runCatching {
                val req = Request.Builder()
                    .url("https://sns-sdk-proxy.bonfida.workers.dev/resolve/$domain")
                    .header("Accept", "application/json")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string() ?: return@use null
                    val obj = json.parseToJsonElement(body).jsonObject
                    val status = obj["s"]?.jsonPrimitive?.content
                    val resultAddr = obj["result"]?.jsonPrimitive?.content
                    if (status == "ok" && !resultAddr.isNullOrBlank()) resultAddr else null
                }
            }.getOrNull()
            return@withContext if (resolved != null) {
                Result.success(resolved)
            } else {
                Result.failure(IllegalStateException("Could not resolve $trimmed via Bonfida SNS."))
            }
        }

        val validBytes = runCatching { Base58.decode(trimmed) }.getOrNull()
        if (validBytes == null || validBytes.size != 32) {
            Result.failure(IllegalArgumentException("Invalid Solana public key (must decode to 32 bytes)."))
        } else {
            Result.success(trimmed)
        }
    }

    suspend fun fetchOnChainPortfolio(
        publicKeyBase58: String,
        cluster: SolanaCluster,
        customRpcUrl: String,
        knownTokens: List<TokenPairUsdc>,
        tokenPriceFetcher: suspend (List<String>) -> Map<String, Pair<Double, Double>>
    ): OnChainPortfolioSyncResult = withContext(Dispatchers.IO) {
        val rpcUrl = rpcUrlFor(cluster, customRpcUrl)
        val solBalanceResult = fetchSolBalanceInternal(publicKeyBase58, rpcUrl)
        val tokenAccounts = fetchAllSplTokenAccounts(publicKeyBase58, rpcUrl)
        val recentTxs = fetchRecentTransactionsInternal(publicKeyBase58, rpcUrl, cluster)

        val usdcMint = cluster.usdcMint
        var usdcBal = 0.0
        var skrBal = 0.0
        val rawNonZeroAccounts = mutableListOf<ParsedSplAccount>()
        val candidateSgtMints = mutableListOf<String>()

        tokenAccounts.forEach { acc ->
            if (acc.mint == usdcMint) {
                usdcBal += acc.uiAmount
            } else {
                if (acc.mint == SKR_MINT_ADDRESS) {
                    skrBal += acc.uiAmount
                }
                if (acc.uiAmount > 0.0) {
                    rawNonZeroAccounts += acc
                    if (acc.programId == TOKEN_2022_PROGRAM_ID && acc.decimals == 0) {
                        candidateSgtMints += acc.mint
                    }
                }
            }
        }

        val verifiedSgtMint = candidateSgtMints
            .take(8)
            .firstOrNull { mint -> verifySeekerGenesisMint(mint, rpcUrl) }

        val knownByMint = knownTokens.associateBy { it.mintAddress }
        val unknownMints = rawNonZeroAccounts.map { it.mint }.filter { it !in knownByMint }
        val liveExtraPrices = if (unknownMints.isNotEmpty() && cluster == SolanaCluster.MAINNET_BETA) {
            tokenPriceFetcher(unknownMints)
        } else {
            emptyMap()
        }

        val holdings = rawNonZeroAccounts.map { acc ->
            val known = knownByMint[acc.mint]
            val extraPrice = liveExtraPrices[acc.mint]
            val unitPrice = known?.priceUsdc ?: extraPrice?.first ?: 0.0
            val ch24h = known?.change24hPct ?: extraPrice?.second ?: 0.0
            val symbol = when {
                acc.mint == SKR_MINT_ADDRESS -> "SKR"
                acc.mint == verifiedSgtMint -> "SGT"
                known != null -> known.symbol
                else -> "${acc.mint.take(4)}…${acc.mint.takeLast(3)}"
            }
            val name = when {
                acc.mint == SKR_MINT_ADDRESS -> "Solana Mobile SKR"
                acc.mint == verifiedSgtMint -> "Seeker Genesis Token"
                known != null -> known.name
                else -> "SPL Token"
            }
            OnChainTokenHolding(
                mintAddress = acc.mint,
                symbol = symbol,
                name = name,
                decimals = acc.decimals,
                uiAmount = acc.uiAmount,
                rawAmount = acc.rawAmount,
                tokenAccountAddress = acc.tokenAccountAddress,
                programId = acc.programId,
                usdcPrice = unitPrice,
                usdcValue = acc.uiAmount * unitPrice,
                change24hPct = ch24h,
                iconUrl = known?.iconUrl,
                tokenId = known?.id
            )
        }.sortedByDescending { it.usdcValue }

        OnChainPortfolioSyncResult(
            solBalance = solBalanceResult ?: 0.0,
            usdcBalance = usdcBal,
            skrBalance = skrBal,
            hasSeekerGenesisToken = verifiedSgtMint != null,
            seekerGenesisMint = verifiedSgtMint,
            holdings = holdings,
            recentTxs = recentTxs,
            rpcSuccess = solBalanceResult != null,
            errorMessage = if (solBalanceResult == null) {
                "RPC request failed on ${cluster.label}. Retry or configure custom RPC URL."
            } else {
                null
            }
        )
    }

    private fun verifySeekerGenesisMint(mintAddress: String, rpcUrl: String): Boolean {
        return runCatching {
            val payload = """
                {
                  "jsonrpc": "2.0",
                  "id": 1,
                  "method": "getAccountInfo",
                  "params": [
                    "$mintAddress",
                    {"encoding": "jsonParsed"}
                  ]
                }
            """.trimIndent()
            val responseText = postJsonRpc(rpcUrl, payload) ?: return@runCatching false
            val root = json.parseToJsonElement(responseText).jsonObject
            val info = root["result"]?.jsonObject
                ?.get("value")?.jsonObject
                ?.get("data")?.jsonObject
                ?.get("parsed")?.jsonObject
                ?.get("info")?.jsonObject ?: return@runCatching false

            val mintAuth = info["mintAuthority"]?.jsonPrimitive?.content
            if (mintAuth == SEEKER_GENESIS_GROUP_ADDRESS) return@runCatching true

            val extensions = info["extensions"]?.jsonArray ?: return@runCatching false
            extensions.any { extEl ->
                val extObj = extEl.jsonObject
                val extName = extObj["extension"]?.jsonPrimitive?.content
                val stateObj = extObj["state"]?.jsonObject
                when (extName) {
                    "tokenGroupMember" -> {
                        stateObj?.get("group")?.jsonPrimitive?.content == SEEKER_GENESIS_GROUP_ADDRESS
                    }
                    "groupMemberPointer", "metadataPointer" -> {
                        stateObj?.get("authority")?.jsonPrimitive?.content == SEEKER_GENESIS_GROUP_ADDRESS ||
                            stateObj?.get("metadataAddress")?.jsonPrimitive?.content == SEEKER_GENESIS_GROUP_ADDRESS
                    }
                    "tokenMetadata" -> {
                        stateObj?.get("updateAuthority")?.jsonPrimitive?.content == SEEKER_GENESIS_GROUP_ADDRESS
                    }
                    else -> false
                }
            }
        }.getOrDefault(false)
    }

    suspend fun fetchJupiterSwapQuote(
        inputMint: String,
        outputMint: String,
        amountAtomic: String,
        outputDecimals: Int,
        slippageBps: Int = 100
    ): SwapQuotePreview? = withContext(Dispatchers.IO) {
        if (inputMint.isBlank() || outputMint.isBlank() || amountAtomic == "0") return@withContext null
        runCatching {
            val url =
                "https://lite-api.jup.ag/swap/v1/quote?inputMint=$inputMint&outputMint=$outputMint&amount=$amountAtomic&slippageBps=$slippageBps"
            val req = Request.Builder()
                .url(url)
                .header("Accept", "application/json")
                .build()
            val body = httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return@withContext null

            val root = json.parseToJsonElement(body).jsonObject
            val outRaw = root["outAmount"]?.jsonPrimitive?.content ?: return@withContext null
            val outRawDouble = outRaw.toDoubleOrNull() ?: return@withContext null
            val outUi = outRawDouble / 10.0.pow(outputDecimals)
            val impactPct = (root["priceImpactPct"]?.jsonPrimitive?.content?.toDoubleOrNull() ?: 0.0) * 100.0
            val routeLabels = root["routePlan"]?.jsonArray
                ?.mapNotNull { step ->
                    step.jsonObject["swapInfo"]?.jsonObject?.get("label")?.jsonPrimitive?.content
                }
                ?.distinct()
                ?.joinToString(" → ")
                ?.takeIf { it.isNotBlank() }
                ?: "Jupiter v6"

            SwapQuotePreview(
                inputMint = inputMint,
                outputMint = outputMint,
                inAmountAtomic = amountAtomic,
                outAmountAtomic = outRaw,
                outUiAmount = outUi,
                priceImpactPct = kotlin.math.abs(impactPct),
                routeLabel = routeLabels,
                slippageBps = slippageBps,
                rawQuoteJson = body,
                isLiveJupiterQuote = true
            )
        }.getOrNull()
    }

    suspend fun executeJupiterSwapViaMwa(
        sender: ActivityResultSender,
        cluster: SolanaCluster,
        customRpcUrl: String,
        authToken: String?,
        userPublicKeyBase58: String,
        quoteResponseJson: String
    ): WalletActionOutcome {
        return executeMultiJupiterSwapsViaMwa(
            sender = sender,
            cluster = cluster,
            customRpcUrl = customRpcUrl,
            authToken = authToken,
            userPublicKeyBase58 = userPublicKeyBase58,
            quoteResponseJsons = listOf(quoteResponseJson)
        )
    }

    suspend fun executeMultiJupiterSwapsViaMwa(
        sender: ActivityResultSender,
        cluster: SolanaCluster,
        customRpcUrl: String,
        authToken: String?,
        userPublicKeyBase58: String,
        quoteResponseJsons: List<String>
    ): WalletActionOutcome {
        if (quoteResponseJsons.isEmpty()) {
            return WalletActionOutcome.Failure("No Jupiter swap route available.")
        }

        var buildError: String? = null
        val serializedTxs = withContext(Dispatchers.IO) {
            quoteResponseJsons.mapNotNull { quoteJson ->
                val result = buildJupiterSwapTransaction(userPublicKeyBase58, quoteJson)
                if (result.isFailure) {
                    buildError = result.exceptionOrNull()?.message
                    null
                } else {
                    result.getOrNull()
                }
            }
        }

        if (serializedTxs.size != quoteResponseJsons.size || serializedTxs.isEmpty()) {
            return WalletActionOutcome.Failure(
                buildError ?: "Jupiter Swap API failed to compile transaction. Check SOL fee reserve or liquidity."
            )
        }

        walletAdapter.blockchain = if (cluster == SolanaCluster.MAINNET_BETA) Solana.Mainnet else Solana.Devnet
        walletAdapter.authToken = authToken

        val mwaResult = walletAdapter.transact(sender) {
            val sendRes = signAndSendTransactions(serializedTxs.toTypedArray())
            val sigBytes = sendRes.signatures.firstOrNull()
                ?: throw IllegalStateException("Wallet did not return a swap signature.")
            Base58.encodeToString(sigBytes)
        }

        return when (mwaResult) {
            is TransactionResult.Success -> {
                val sig = mwaResult.payload
                confirmSignaturePolling(sig, rpcUrlFor(cluster, customRpcUrl))
                WalletActionOutcome.TxConfirmed(
                    signature = sig,
                    explorerUrl = explorerTxUrl(sig, cluster)
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled("No MWA / Seeker wallet installed to sign swap transaction.")
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(mwaResult.e.message ?: "Swap transaction signing rejected.")
            }
        }
    }

    private fun buildJupiterSwapTransaction(
        userPublicKeyBase58: String,
        quoteResponseJson: String
    ): Result<ByteArray> {
        return runCatching {
            val quoteObj = json.parseToJsonElement(quoteResponseJson).jsonObject
            val payload = buildJsonObject {
                put("userPublicKey", userPublicKeyBase58)
                put("quoteResponse", quoteObj)
                put("wrapAndUnwrapSol", true)
                put("dynamicComputeUnitLimit", true)
                putJsonObject("prioritizationFeeLamports") {
                    putJsonObject("priorityLevelWithMaxLamports") {
                        put("priorityLevel", "medium")
                        put("maxLamports", 500_000)
                    }
                }
            }.toString()

            val req = Request.Builder()
                .url("https://lite-api.jup.ag/swap/v1/swap")
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    val errMsg = runCatching {
                        val errObj = json.parseToJsonElement(body).jsonObject
                        errObj["error"]?.jsonPrimitive?.content
                            ?: errObj["message"]?.jsonPrimitive?.content
                    }.getOrNull()
                    throw IllegalStateException(errMsg ?: "Jupiter Swap HTTP ${resp.code}")
                }
                val swapTxBase64 = json.parseToJsonElement(body).jsonObject["swapTransaction"]
                    ?.jsonPrimitive?.content
                    ?: throw IllegalStateException("Missing swapTransaction from Jupiter.")
                Base64.decode(swapTxBase64, Base64.DEFAULT)
            }
        }
    }

    suspend fun signAndSendOnChainOrderMemo(
        sender: ActivityResultSender,
        cluster: SolanaCluster,
        customRpcUrl: String,
        authToken: String?,
        sideLabel: String,
        tokenSymbol: String,
        tokenMint: String,
        usdcAmount: Double,
        spotPrice: Double,
        riskSummary: String? = null
    ): WalletActionOutcome {
        val rpcUrl = rpcUrlFor(cluster, customRpcUrl)
        val blockhash = fetchLatestBlockhash(rpcUrl)
            ?: return WalletActionOutcome.Failure("Unable to fetch recent blockhash from ${cluster.label} RPC.")

        walletAdapter.blockchain = if (cluster == SolanaCluster.MAINNET_BETA) Solana.Mainnet else Solana.Devnet
        walletAdapter.authToken = authToken

        val result = walletAdapter.transact(sender) { authResult ->
            val accountBytes = authResult.accounts.firstOrNull()?.publicKey
                ?: throw IllegalStateException("No wallet account authorized.")
            val signerPubKey = SolanaPublicKey(accountBytes)

            val computeLimitIx = buildSetComputeUnitLimitInstruction(units = 100_000)
            val riskPart = if (!riskSummary.isNullOrBlank()) ":$riskSummary" else ""
            val memoText = "PocketDEX:$sideLabel:$tokenSymbol:mint=${tokenMint.take(8)}:usdc=${
                String.format("%.2f", usdcAmount)
            }:px=${String.format("%.6f", spotPrice)}$riskPart"
            val memoIx = MemoProgram.publishMemo(signerPubKey, memoText)

            val message = Message.Builder()
                .addInstruction(computeLimitIx)
                .addInstruction(memoIx)
                .setRecentBlockhash(blockhash)
                .build()

            val unsignedTx = Transaction(message)
            val signResult = signAndSendTransactions(arrayOf(unsignedTx.serialize()))
            val sigBytes = signResult.signatures.firstOrNull()
                ?: throw IllegalStateException("Wallet did not return a signature.")
            Base58.encodeToString(sigBytes)
        }

        return when (result) {
            is TransactionResult.Success -> {
                val sig = result.payload
                confirmSignaturePolling(sig, rpcUrl)
                WalletActionOutcome.TxConfirmed(
                    signature = sig,
                    explorerUrl = explorerTxUrl(sig, cluster)
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled("No MWA / Seeker wallet app installed to sign.")
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(result.e.message ?: "Transaction signing cancelled.")
            }
        }
    }

    suspend fun signAndSendCategoryBasketOrder(
        sender: ActivityResultSender,
        customRpcUrl: String,
        authToken: String?,
        categoryName: String,
        totalUsdc: Double,
        legsSummary: String,
        riskSummary: String? = null
    ): WalletActionOutcome {
        val activeCluster = SolanaCluster.DEVNET
        val rpcUrl = rpcUrlFor(activeCluster, customRpcUrl)
        val blockhash = fetchLatestBlockhash(rpcUrl)
            ?: return WalletActionOutcome.Failure("Unable to fetch recent blockhash from Devnet RPC.")

        walletAdapter.blockchain = Solana.Devnet
        walletAdapter.authToken = authToken

        val result = walletAdapter.transact(sender) { authResult ->
            val accountBytes = authResult.accounts.firstOrNull()?.publicKey
                ?: throw IllegalStateException("No wallet account authorized.")
            val signerPubKey = SolanaPublicKey(accountBytes)

            val computeLimitIx = buildSetComputeUnitLimitInstruction(units = 140_000)
            val riskPart = if (!riskSummary.isNullOrBlank()) "|$riskSummary" else ""
            val memoText = "PocketDEX:BASKET:$categoryName:usdc=${String.format("%.2f", totalUsdc)}|$legsSummary$riskPart"
            val memoIx = MemoProgram.publishMemo(signerPubKey, memoText.take(240))

            val message = Message.Builder()
                .addInstruction(computeLimitIx)
                .addInstruction(memoIx)
                .setRecentBlockhash(blockhash)
                .build()

            val unsignedTx = Transaction(message)
            val signResult = signAndSendTransactions(arrayOf(unsignedTx.serialize()))
            val sigBytes = signResult.signatures.firstOrNull()
                ?: throw IllegalStateException("Wallet did not return a signature.")
            Base58.encodeToString(sigBytes)
        }

        return when (result) {
            is TransactionResult.Success -> {
                val sig = result.payload
                confirmSignaturePolling(sig, rpcUrl)
                WalletActionOutcome.TxConfirmed(
                    signature = sig,
                    explorerUrl = explorerTxUrl(sig, activeCluster)
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled("No MWA / Seeker wallet app installed to sign.")
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(result.e.message ?: "Basket signing cancelled.")
            }
        }
    }

    suspend fun signAndSendMilestoneClaim(
        sender: ActivityResultSender,
        cluster: SolanaCluster,
        customRpcUrl: String,
        authToken: String?,
        milestoneId: String,
        milestoneTitle: String
    ): WalletActionOutcome {
        val rpcUrl = rpcUrlFor(cluster, customRpcUrl)
        val blockhash = fetchLatestBlockhash(rpcUrl)
            ?: return WalletActionOutcome.Failure("Unable to reach Solana ${cluster.label} RPC for recent blockhash.")

        walletAdapter.blockchain = if (cluster == SolanaCluster.MAINNET_BETA) Solana.Mainnet else Solana.Devnet
        walletAdapter.authToken = authToken

        val result = walletAdapter.transact(sender) { authResult ->
            val accountBytes = authResult.accounts.firstOrNull()?.publicKey
                ?: throw IllegalStateException("No wallet account authorized.")
            val signerPubKey = SolanaPublicKey(accountBytes)
            val memoIx = MemoProgram.publishMemo(
                signerPubKey,
                "PocketDEX:MilestoneVerified:$milestoneId:$milestoneTitle"
            )

            val message = Message.Builder()
                .addInstruction(buildSetComputeUnitLimitInstruction(units = 80_000))
                .addInstruction(memoIx)
                .setRecentBlockhash(blockhash)
                .build()

            val unsignedTx = Transaction(message)
            val signResult = signAndSendTransactions(arrayOf(unsignedTx.serialize()))
            val sigBytes = signResult.signatures.firstOrNull()
                ?: throw IllegalStateException("Wallet did not return a transaction signature.")
            Base58.encodeToString(sigBytes)
        }

        return when (result) {
            is TransactionResult.Success -> {
                val signature = result.payload
                confirmSignaturePolling(signature, rpcUrl)
                WalletActionOutcome.TxConfirmed(
                    signature = signature,
                    explorerUrl = explorerTxUrl(signature, cluster)
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled(
                    "No MWA / Seeker wallet app installed to sign the on-chain attestation."
                )
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(
                    result.e.message ?: "Transaction signing failed."
                )
            }
        }
    }

    suspend fun fetchSolBalanceForCluster(
        publicKeyBase58: String,
        cluster: SolanaCluster,
        customRpcUrl: String = ""
    ): Double? = withContext(Dispatchers.IO) {
        val rpcUrl = if (customRpcUrl.isNotBlank() && cluster == SolanaCluster.MAINNET_BETA) {
            rpcUrlFor(cluster, customRpcUrl)
        } else {
            cluster.defaultRpcUrl
        }
        fetchSolBalanceInternal(publicKeyBase58, rpcUrl)
    }

    suspend fun fetchDevnetSolBalance(publicKeyBase58: String, rpcUrl: String = DEVNET_RPC_URL): Double =
        withContext(Dispatchers.IO) {
            fetchSolBalanceInternal(publicKeyBase58, rpcUrl) ?: 0.0
        }

    suspend fun requestDevnetAirdrop(publicKeyBase58: String, customRpcUrl: String = ""): String? =
        withContext(Dispatchers.IO) {
            val rpcUrl = rpcUrlFor(SolanaCluster.DEVNET, customRpcUrl)
            runCatching {
                val payload = """
                    {"jsonrpc":"2.0","id":1,"method":"requestAirdrop","params":["$publicKeyBase58",1000000000]}
                """.trimIndent()
                val responseText = postJsonRpc(rpcUrl, payload) ?: return@runCatching null
                val root = json.parseToJsonElement(responseText).jsonObject
                root["result"]?.jsonPrimitive?.content
            }.getOrNull()
        }

    private fun buildSetComputeUnitLimitInstruction(units: Int): TransactionInstruction {
        // ComputeBudget instruction #2 = SetComputeUnitLimit(u32 little-endian)
        val data = ByteBuffer.allocate(5)
            .order(ByteOrder.LITTLE_ENDIAN)
            .put(2.toByte())
            .putInt(units)
            .array()
        return TransactionInstruction(
            programId = SolanaPublicKey.from(COMPUTE_BUDGET_PROGRAM_ID),
            accounts = emptyList(),
            data = data
        )
    }

    // Keep reference to SystemProgram, TokenProgram, AssociatedTokenProgram so smart contract classes stay linked
    @Suppress("unused")
    private fun linkedProgramReferences(): List<String> = listOf(
        SystemProgram.PROGRAM_ID.base58(),
        TokenProgram.PROGRAM_ID.base58(),
        AssociatedTokenProgram.PROGRAM_ID.base58(),
        MemoProgram.PROGRAM_ID.base58()
    )

    private fun fetchSolBalanceInternal(publicKeyBase58: String, rpcUrl: String): Double? {
        return runCatching {
            val payload = """
                {"jsonrpc":"2.0","id":1,"method":"getBalance","params":["$publicKeyBase58",{"commitment":"confirmed"}]}
            """.trimIndent()
            val responseText = postJsonRpc(rpcUrl, payload) ?: return@runCatching null
            val root = json.parseToJsonElement(responseText).jsonObject
            if (root.containsKey("error")) return@runCatching null
            val lamports = root["result"]?.jsonObject
                ?.get("value")?.jsonPrimitive?.longOrNull ?: return@runCatching null
            lamports / 1_000_000_000.0
        }.getOrNull()
    }

    private data class ParsedSplAccount(
        val tokenAccountAddress: String,
        val mint: String,
        val rawAmount: String,
        val decimals: Int,
        val uiAmount: Double,
        val programId: String
    )

    private fun fetchAllSplTokenAccounts(publicKeyBase58: String, rpcUrl: String): List<ParsedSplAccount> {
        val out = mutableListOf<ParsedSplAccount>()
        listOf(TOKEN_PROGRAM_ID, TOKEN_2022_PROGRAM_ID).forEach { programId ->
            runCatching {
                val payload = """
                    {
                      "jsonrpc": "2.0",
                      "id": 1,
                      "method": "getTokenAccountsByOwner",
                      "params": [
                        "$publicKeyBase58",
                        {"programId": "$programId"},
                        {"encoding": "jsonParsed"}
                      ]
                    }
                """.trimIndent()
                val responseText = postJsonRpc(rpcUrl, payload) ?: return@runCatching
                val root = json.parseToJsonElement(responseText).jsonObject
                val arr = root["result"]?.jsonObject?.get("value")?.jsonArray ?: JsonArray(emptyList())
                for (el in arr) {
                    val obj = el.jsonObject
                    val pubkey = obj["pubkey"]?.jsonPrimitive?.content ?: continue
                    val info = obj["account"]?.jsonObject
                        ?.get("data")?.jsonObject
                        ?.get("parsed")?.jsonObject
                        ?.get("info")?.jsonObject ?: continue
                    val mint = info["mint"]?.jsonPrimitive?.content ?: continue
                    val tokenAmt = info["tokenAmount"]?.jsonObject ?: continue
                    val raw = tokenAmt["amount"]?.jsonPrimitive?.content ?: "0"
                    val dec = tokenAmt["decimals"]?.jsonPrimitive?.content?.toIntOrNull() ?: 6
                    val ui = tokenAmt["uiAmount"]?.jsonPrimitive?.doubleOrNull
                        ?: tokenAmt["uiAmountString"]?.jsonPrimitive?.content?.toDoubleOrNull()
                        ?: 0.0
                    out += ParsedSplAccount(
                        tokenAccountAddress = pubkey,
                        mint = mint,
                        rawAmount = raw,
                        decimals = dec,
                        uiAmount = ui,
                        programId = programId
                    )
                }
            }
        }
        return out
    }

    private fun fetchRecentTransactionsInternal(
        publicKeyBase58: String,
        rpcUrl: String,
        cluster: SolanaCluster
    ): List<OnChainTxItem> {
        return runCatching {
            val payload = """
                {"jsonrpc":"2.0","id":1,"method":"getSignaturesForAddress","params":["$publicKeyBase58",{"limit":20}]}
            """.trimIndent()
            val responseText = postJsonRpc(rpcUrl, payload) ?: return@runCatching emptyList<OnChainTxItem>()
            val root = json.parseToJsonElement(responseText).jsonObject
            val arr = root["result"]?.jsonArray ?: return@runCatching emptyList<OnChainTxItem>()
            arr.mapNotNull { el ->
                val obj = el.jsonObject
                val sig = obj["signature"]?.jsonPrimitive?.content ?: return@mapNotNull null
                val slot = obj["slot"]?.jsonPrimitive?.longOrNull ?: 0L
                val blockTime = obj["blockTime"]?.jsonPrimitive?.longOrNull
                val errEl = obj["err"]
                val isSuccess = errEl == null || errEl.toString() == "null"
                val memo = obj["memo"]?.jsonPrimitive?.content
                OnChainTxItem(
                    signature = sig,
                    blockTimeSec = blockTime,
                    slot = slot,
                    isSuccess = isSuccess,
                    memo = memo,
                    explorerUrl = explorerTxUrl(sig, cluster)
                )
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun confirmSignaturePolling(signature: String, rpcUrl: String) {
        withContext(Dispatchers.IO) {
            repeat(5) {
                delay(1_200L)
                val confirmed = runCatching {
                    val payload = """
                        {"jsonrpc":"2.0","id":1,"method":"getSignatureStatuses","params":[["$signature"],{"searchTransactionHistory":true}]}
                    """.trimIndent()
                    val resp = postJsonRpc(rpcUrl, payload) ?: return@runCatching false
                    val statusObj = json.parseToJsonElement(resp).jsonObject["result"]
                        ?.jsonObject?.get("value")?.jsonArray?.firstOrNull()
                    if (statusObj != null && statusObj.toString() != "null") {
                        val conf = statusObj.jsonObject["confirmationStatus"]?.jsonPrimitive?.content
                        conf == "confirmed" || conf == "finalized"
                    } else {
                        false
                    }
                }.getOrDefault(false)
                if (confirmed) return@withContext
            }
        }
    }

    private suspend fun fetchLatestBlockhash(rpcUrl: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val payload = """
                {"jsonrpc":"2.0","id":1,"method":"getLatestBlockhash","params":[{"commitment":"confirmed"}]}
            """.trimIndent()
            val responseText = postJsonRpc(rpcUrl, payload) ?: return@runCatching null
            val root = json.parseToJsonElement(responseText).jsonObject
            root["result"]?.jsonObject
                ?.get("value")?.jsonObject
                ?.get("blockhash")?.jsonPrimitive?.content
        }.getOrNull()
    }

    private fun postJsonRpc(rpcUrl: String, bodyJson: String): String? {
        val request = Request.Builder()
            .url(rpcUrl)
            .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        return httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return null
            resp.body?.string()
        }
    }
}
