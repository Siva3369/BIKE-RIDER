package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SettingsEntity::class, RideHistoryEntity::class, LogEntryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RideAccepterDatabase : RoomDatabase() {
    abstract fun rideAccepterDao(): RideAccepterDao

    companion object {
        @Volatile
        private var INSTANCE: RideAccepterDatabase? = null

        fun getDatabase(context: Context): RideAccepterDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RideAccepterDatabase::class.java,
                    "ride_accepter_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
