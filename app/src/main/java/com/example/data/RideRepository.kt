package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RideRepository(private val dao: RideAccepterDao) {

    val settingsFlow: Flow<SettingsEntity> = dao.getSettingsFlow().map { it ?: SettingsEntity() }

    val rideHistoryFlow: Flow<List<RideHistoryEntity>> = dao.getRideHistoryFlow()

    val logsFlow: Flow<List<LogEntryEntity>> = dao.getLogsFlow()

    suspend fun getSettingsDirect(): SettingsEntity {
        return dao.getSettingsDirect() ?: SettingsEntity()
    }

    suspend fun saveSettings(settings: SettingsEntity) {
        dao.saveSettings(settings)
    }

    suspend fun insertRide(ride: RideHistoryEntity) {
        dao.insertRide(ride)
    }

    suspend fun clearRideHistory() {
        dao.clearRideHistory()
    }

    suspend fun insertLog(message: String, type: String = "INFO") {
        dao.insertLog(LogEntryEntity(message = message, type = type))
    }

    suspend fun clearLogs() {
        dao.clearLogs()
    }
}
