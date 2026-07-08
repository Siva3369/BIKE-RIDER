package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RideAccepterDao {
    // Settings (single row)
    @Query("SELECT * FROM settings WHERE id = 1")
    fun getSettingsFlow(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun getSettingsDirect(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: SettingsEntity)

    // Ride History
    @Query("SELECT * FROM ride_history ORDER BY timestamp DESC")
    fun getRideHistoryFlow(): Flow<List<RideHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRide(ride: RideHistoryEntity)

    @Query("DELETE FROM ride_history")
    suspend fun clearRideHistory()

    // System Logs
    @Query("SELECT * FROM system_logs ORDER BY timestamp DESC LIMIT 100")
    fun getLogsFlow(): Flow<List<LogEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: LogEntryEntity)

    @Query("DELETE FROM system_logs")
    suspend fun clearLogs()
}
