package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val isEnabled: Boolean = false,
    val minFare: Double = 60.0, // Default minimum fare in Rupees
    val minRatePerKm: Double = 12.0, // Default rate per kilometer in Rupees (₹12/km)
    val minRatePerMinute: Double = 2.0, // Default rate per minute in Rupees (₹2/min)
    val maxPickupDistance: Double = 3.5, // Default max pickup in kilometers
    val maxDropoffDistance: Double = 15.0, // Default max dropoff in kilometers
    val acceptSurgeOnly: Boolean = false,
    val minPassengerRating: Double = 4.6,
    
    // Uber India Toggles
    val acceptUberMoto: Boolean = true,
    val acceptUberAuto: Boolean = true,
    val acceptUberGo: Boolean = true,
    val acceptUberPremier: Boolean = true,
    
    // Ola India Toggles
    val acceptOlaBike: Boolean = true,
    val acceptOlaAuto: Boolean = true,
    val acceptOlaMini: Boolean = true,
    val acceptOlaPrime: Boolean = true,
    
    // Rapido India Toggles
    val acceptRapidoBike: Boolean = true,
    val acceptRapidoAuto: Boolean = true,
    val acceptRapidoCab: Boolean = true
)
