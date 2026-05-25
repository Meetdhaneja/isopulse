package com.isopulse.app.domain.repository

import com.isopulse.app.domain.model.RecoveryResult
import com.isopulse.app.domain.model.UserSettings
import com.isopulse.app.domain.model.VitalReading

interface RecoveryRepository {
    suspend fun getRecentReadings(days: Int): List<VitalReading>
    suspend fun getLatestRecovery(): RecoveryResult?
    suspend fun saveRecovery(result: RecoveryResult)
}

interface UserSettingsRepository {
    suspend fun getSettings(): UserSettings
    suspend fun saveSettings(settings: UserSettings)
    suspend fun resetSettings()
}
