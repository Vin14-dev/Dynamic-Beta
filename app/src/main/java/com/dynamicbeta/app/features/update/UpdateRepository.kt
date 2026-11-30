package com.dynamicbeta.app.features.update

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.dynamicBetaUpdatePrefs: DataStore<Preferences> by preferencesDataStore(
    name = "dynamic_beta_update_prefs"
)

interface UpdatePreferencesStore {
    suspend fun getLastNotifiedVersion(): String?
    suspend fun setLastNotifiedVersion(version: String)
    suspend fun getLastCheckEpochMs(): Long
    suspend fun setLastCheckEpochMs(epochMs: Long)
}

class UpdateRepository(
    private val context: Context,
    private val releaseService: GitHubReleaseService = GitHubReleaseService()
) : UpdatePreferencesStore {

    private val keyLastNotified = stringPreferencesKey("last_notified_version")
    private val keyLastCheckMs = longPreferencesKey("last_check_epoch_ms")

    suspend fun fetchLatestStableRelease(): GitHubReleaseFetchResult {
        return releaseService.fetchLatestStableRelease()
    }

    override suspend fun getLastNotifiedVersion(): String? {
        return runCatching {
            context.dynamicBetaUpdatePrefs.data.first()[keyLastNotified]
        }.getOrNull()
    }

    override suspend fun setLastNotifiedVersion(version: String) {
        runCatching {
            context.dynamicBetaUpdatePrefs.edit { prefs ->
                prefs[keyLastNotified] = version
            }
        }
    }

    override suspend fun getLastCheckEpochMs(): Long {
        return runCatching {
            context.dynamicBetaUpdatePrefs.data.first()[keyLastCheckMs] ?: 0L
        }.getOrDefault(0L)
    }

    override suspend fun setLastCheckEpochMs(epochMs: Long) {
        runCatching {
            context.dynamicBetaUpdatePrefs.edit { prefs ->
                prefs[keyLastCheckMs] = epochMs
            }
        }
    }
}
