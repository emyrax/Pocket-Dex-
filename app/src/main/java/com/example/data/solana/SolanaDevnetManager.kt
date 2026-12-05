package com.example.data.solana

import android.net.Uri
import com.example.domain.model.WalletState
import com.funkatronics.encoders.Base58
import com.solana.mobilewalletadapter.clientlib.ActivityResultSender
import com.solana.mobilewalletadapter.clientlib.ConnectionIdentity
import com.solana.mobilewalletadapter.clientlib.MobileWalletAdapter
import com.solana.mobilewalletadapter.clientlib.TransactionResult
import com.solana.publickey.SolanaPublicKey
import com.solana.transaction.AccountMeta
import com.solana.transaction.Message
import com.solana.transaction.Transaction
import com.solana.transaction.TransactionInstruction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

sealed class WalletActionOutcome {
    data class Connected(val walletState: WalletState) : WalletActionOutcome()
    data class TxConfirmed(val signature: String, val explorerUrl: String) : WalletActionOutcome()
    data class NoWalletInstalled(val message: String) : WalletActionOutcome()
    data class Failure(val message: String) : WalletActionOutcome()
}

class SolanaDevnetManager {

    companion object {
        const val DEVNET_RPC_URL = "https://api.devnet.solana.com"
        private const val MEMO_PROGRAM_ID = "MemoSq4gqABAXKb96qnH8TysNcWxMyWCqXgDLGmfcHr"

        fun explorerTxUrl(signature: String): String =
            "https://explorer.solana.com/tx/$signature?cluster=devnet"

        fun explorerAddressUrl(address: String): String =
            "https://explorer.solana.com/address/$address?cluster=devnet"
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    private val walletAdapter = MobileWalletAdapter(
        connectionIdentity = ConnectionIdentity(
            identityUri = Uri.parse("https://pocketdex.app"),
            iconUri = Uri.parse("favicon.ico"),
            identityName = "PocketDEX"
        )
    )

    suspend fun connectWallet(sender: ActivityResultSender): WalletActionOutcome {
        val result = walletAdapter.transact(sender) { authResult ->
            val firstAccount = authResult.accounts.firstOrNull()
                ?: throw IllegalStateException("Wallet returned no authorized accounts.")
            val pubKeyBase58 = Base58.encodeToString(firstAccount.publicKey)
            val walletLabel = authResult.walletUriBase?.host ?: "Solana Mobile Wallet"
            Triple(pubKeyBase58, walletLabel, authResult.authToken)
        }

        return when (result) {
            is TransactionResult.Success -> {
                val (pubKey, label, token) = result.payload
                val solBalance = fetchDevnetSolBalance(pubKey)
                WalletActionOutcome.Connected(
                    WalletState(
                        isConnected = true,
                        publicKeyBase58 = pubKey,
                        walletName = label,
                        authToken = token,
                        devnetSolBalance = solBalance,
                        isBusy = false,
                        statusMessage = "Connected to Solana Devnet"
                    )
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled(
                    "No MWA / Seeker wallet found on this device. Install Phantom, Solflare, or Seed Vault to sign Devnet transactions."
                )
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(
                    result.e.message ?: "Wallet authorization cancelled."
                )
            }
        }
    }

    suspend fun signAndSendMilestoneClaim(
        sender: ActivityResultSender,
        milestoneId: String,
        milestoneTitle: String
    ): WalletActionOutcome {
        val blockhash = fetchLatestDevnetBlockhash()
            ?: return WalletActionOutcome.Failure("Unable to reach Solana Devnet RPC for recent blockhash.")

        val result = walletAdapter.transact(sender) { authResult ->
            val accountBytes = authResult.accounts.firstOrNull()?.publicKey
                ?: throw IllegalStateException("No wallet account authorized.")
            val signerPubKey = SolanaPublicKey(accountBytes)
            val memoProgram = SolanaPublicKey.from(MEMO_PROGRAM_ID)
            val memoPayload = "PocketDEX:MilestoneClaim:$milestoneId:$milestoneTitle".encodeToByteArray()

            val instruction = TransactionInstruction(
                programId = memoProgram,
                accounts = listOf(AccountMeta(signerPubKey, isSigner = true, isWritable = true)),
                data = memoPayload
            )

            val message = Message.Builder()
                .addInstruction(instruction)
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
                WalletActionOutcome.TxConfirmed(
                    signature = signature,
                    explorerUrl = explorerTxUrl(signature)
                )
            }
            is TransactionResult.NoWalletFound -> {
                WalletActionOutcome.NoWalletInstalled(
                    "No MWA / Seeker wallet app installed to sign the Devnet claim."
                )
            }
            is TransactionResult.Failure -> {
                WalletActionOutcome.Failure(
                    result.e.message ?: "Devnet transaction signing failed."
                )
            }
        }
    }

    suspend fun fetchDevnetSolBalance(publicKeyBase58: String): Double = withContext(Dispatchers.IO) {
        runCatching {
            val payload = """
                {"jsonrpc":"2.0","id":1,"method":"getBalance","params":["$publicKeyBase58"]}
            """.trimIndent()
            val responseText = postJsonRpc(payload) ?: return@runCatching 0.0
            val root = json.parseToJsonElement(responseText).jsonObject
            val lamports = root["result"]?.jsonObject
                ?.get("value")?.jsonPrimitive?.longOrNull ?: 0L
            lamports / 1_000_000_000.0
        }.getOrDefault(0.0)
    }

    suspend fun requestDevnetAirdrop(publicKeyBase58: String): String? = withContext(Dispatchers.IO) {
        runCatching {
            val payload = """
                {"jsonrpc":"2.0","id":1,"method":"requestAirdrop","params":["$publicKeyBase58",1000000000]}
            """.trimIndent()
            val responseText = postJsonRpc(payload) ?: return@runCatching null
            val root = json.parseToJsonElement(responseText).jsonObject
            root["result"]?.jsonPrimitive?.content
        }.getOrNull()
    }

    private suspend fun fetchLatestDevnetBlockhash(): String? = withContext(Dispatchers.IO) {
        runCatching {
            val payload = """
                {"jsonrpc":"2.0","id":1,"method":"getLatestBlockhash","params":[{"commitment":"confirmed"}]}
            """.trimIndent()
            val responseText = postJsonRpc(payload) ?: return@runCatching null
            val root = json.parseToJsonElement(responseText).jsonObject
            root["result"]?.jsonObject
                ?.get("value")?.jsonObject
                ?.get("blockhash")?.jsonPrimitive?.content
        }.getOrNull()
    }

    private fun postJsonRpc(bodyJson: String): String? {
        val request = Request.Builder()
            .url(DEVNET_RPC_URL)
            .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()
        return httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) return null
            resp.body?.string()
        }
    }
}
