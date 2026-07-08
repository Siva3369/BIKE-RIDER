package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ride_history")
data class RideHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val platform: String, // "Uber", "Lyft", etc.
    val category: String, // "UberX", "Comfort", "XL", "Black", etc.
    val fare: Double,
    val pickupDistance: Double, // miles
    val dropoffDistance: Double, // miles
    val durationMinutes: Int,
    val passengerRating: Double,
    val isSurge: Boolean,
    val surgeMultiplier: Double,
    val status: String, // "ACCEPTED", "REJECTED"
    val rejectionReason: String = ""
)
