package com.example.data

import kotlin.random.Random

data class RideRequest(
    val id: String,
    val platform: String, // "Uber", "Ola", "Rapido"
    val category: String, // "Uber Moto", "Uber Auto", "UberGo", "Ola Bike", "Ola Auto", "Rapido Bike", etc.
    val fare: Double, // in INR
    val pickupDistance: Double, // in km
    val dropoffDistance: Double, // in km
    val durationMinutes: Int,
    val passengerRating: Double,
    val isSurge: Boolean,
    val surgeMultiplier: Double
) {
    val totalDistance: Double get() = pickupDistance + dropoffDistance
    val ratePerKm: Double get() = if (totalDistance > 0) fare / totalDistance else 0.0
    val ratePerMinute: Double get() = if (durationMinutes > 0) fare / durationMinutes else 0.0

    companion object {
        private val STREETS = listOf(
            "Indiranagar 100 Feet Rd", "MG Road Metro Station", "Koramangala 80 Feet Rd", "HSR Layout Sector 3",
            "Bandra-Worli Sea Link", "Connaught Place Block B", "Gachibowli IT Corridor", "Park Street, Kolkata",
            "Nungambakkam High Rd", "Viman Nagar Pune", "Salt Lake Sector V", "Whitefield ITPL Main Rd",
            "Jayanagar 4th Block", "DLF CyberCity, Gurugram", "Powai Galleria, Mumbai", "T-Hub Hyderabad"
        )

        fun generateRandom(): RideRequest {
            val idNum = Random.nextInt(1000, 9999)
            val platforms = listOf("Uber", "Ola", "Rapido")
            val platform = platforms.random()
            
            val categories = when (platform) {
                "Uber" -> listOf("Uber Moto", "Uber Auto", "UberGo", "Uber Premier")
                "Ola" -> listOf("Ola Bike", "Ola Auto", "Ola Mini", "Ola Prime Sedan")
                else -> listOf("Rapido Bike", "Rapido Auto", "Rapido Cab")
            }
            val category = categories.random()

            // Calculate Indian pricing structure in Rupees
            val (baseFee, perKmRate) = when {
                category.contains("Moto") || category.contains("Bike") -> Pair(20.0, 9.0)
                category.contains("Auto") -> Pair(35.0, 14.0)
                category.contains("Go") || category.contains("Mini") || category.contains("Cab") -> Pair(60.0, 18.0)
                else -> Pair(90.0, 24.0) // Premier / Prime Sedan
            }

            // Distances in km
            val pickupDistance = Random.nextDouble(0.2, 4.5)
            val dropoffDistance = Random.nextDouble(1.0, 18.0)
            val totalDistance = pickupDistance + dropoffDistance
            
            // Heavy Indian traffic multiplier: roughly 3 minutes per km + random delay
            val durationMinutes = (totalDistance * 3.0 + Random.nextInt(3, 12)).toInt().coerceAtLeast(3)
            
            val baseFare = baseFee + totalDistance * perKmRate
            
            val isSurge = Random.nextDouble() < 0.28 // 28% chance of surge in high-traffic Indian metro areas
            val surgeMultiplier = if (isSurge) Random.nextDouble(1.15, 2.2) else 1.0
            
            // Round fare to nearest Indian Rupee
            val fare = (baseFare * surgeMultiplier).roundTo(0)

            val passengerRating = (Random.nextDouble(4.3, 5.0)).roundTo(1)

            return RideRequest(
                id = "${platform.first()}-$idNum",
                platform = platform,
                category = category,
                fare = fare,
                pickupDistance = pickupDistance.roundTo(1),
                dropoffDistance = dropoffDistance.roundTo(1),
                durationMinutes = durationMinutes,
                passengerRating = passengerRating,
                isSurge = isSurge,
                surgeMultiplier = surgeMultiplier.roundTo(2)
            )
        }

        private fun Double.roundTo(decimals: Int): Double {
            var multiplier = 1.0
            repeat(decimals) { multiplier *= 10 }
            return kotlin.math.round(this * multiplier) / multiplier
        }
    }
}
