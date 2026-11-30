package com.dynamicbeta.app.data.repository

import com.dynamicbeta.app.domain.entity.IslandSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<IslandSettings>
    suspend fun update(transform: (IslandSettings) -> IslandSettings)
    suspend fun resetAppearanceDefaults()
    suspend fun resetAllSettings()
}
