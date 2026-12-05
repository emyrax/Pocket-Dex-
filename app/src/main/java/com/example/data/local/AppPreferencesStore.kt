package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.PaperAccountSnapshot
import com.example.domain.model.WalletState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pocketdex_prefs")

class AppPreferencesStore(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val accountSnapshotKey = stringPreferencesKey("paper_account_snapshot")
    private val walletStateKey = stringPreferencesKey("wallet_state")

    val accountSnapshotFlow: Flow<PaperAccountSnapshot> =
        appContext.dataStore.data.map { prefs ->
            val raw = prefs[accountSnapshotKey]
            if (raw.isNullOrBlank()) {
                PaperAccountSnapshot()
            } else {
                runCatching { json.decodeFromString<PaperAccountSnapshot>(raw) }
                    .getOrElse { PaperAccountSnapshot() }
            }
        }

    val walletStateFlow: Flow<WalletState> =
        appContext.dataStore.data.map { prefs ->
            val raw = prefs[walletStateKey]
            if (raw.isNullOrBlank()) {
                WalletState()
            } else {
                runCatching { json.decodeFromString<WalletState>(raw) }
                    .getOrElse { WalletState() }
            }
        }

    suspend fun saveAccountSnapshot(snapshot: PaperAccountSnapshot) {
        val encoded = json.encodeToString(snapshot)
        appContext.dataStore.edit { prefs ->
            prefs[accountSnapshotKey] = encoded
        }
    }

    suspend fun saveWalletState(walletState: WalletState) {
        val encoded = json.encodeToString(walletState)
        appContext.dataStore.edit { prefs ->
            prefs[walletStateKey] = encoded
        }
    }

    suspend fun resetPaperAccount(preserveConfig: PaperAccountSnapshot) {
        val fresh = PaperAccountSnapshot(
            proxyBaseUrl = preserveConfig.proxyBaseUrl,
            audioConfig = preserveConfig.audioConfig
        )
        saveAccountSnapshot(fresh)
    }
}
