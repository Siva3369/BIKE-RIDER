package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

data class FilterReport(
    val isAccepted: Boolean,
    val reasons: List<String>,
    val passedFare: Boolean,
    val passedRatePerKm: Boolean,
    val passedRatePerMinute: Boolean,
    val passedPickupDistance: Boolean,
    val passedDropoffDistance: Boolean,
    val passedSurge: Boolean,
    val passedRating: Boolean,
    val passedCategory: Boolean
)

class RideAccepterViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RideAccepterDatabase.getDatabase(application)
    private val repository = RideRepository(database.rideAccepterDao())

    // Flow collections
    val settingsState: StateFlow<SettingsEntity> = repository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsEntity())

    val rideHistory: StateFlow<List<RideHistoryEntity>> = repository.rideHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<LogEntryEntity>> = repository.logsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Simulation & Accepter states
    private val _currentRide = MutableStateFlow<RideRequest?>(null)
    val currentRide: StateFlow<RideRequest?> = _currentRide.asStateFlow()

    private val _currentReport = MutableStateFlow<FilterReport?>(null)
    val currentReport: StateFlow<FilterReport?> = _currentReport.asStateFlow()

    private val _isSimulatingAutomatically = MutableStateFlow(true)
    val isSimulatingAutomatically: StateFlow<Boolean> = _isSimulatingAutomatically.asStateFlow()

    private val _acceptingCountdown = MutableStateFlow<Int?>(null) // in tenths of seconds (e.g. 10 = 1.0s)
    val acceptingCountdown: StateFlow<Int?> = _acceptingCountdown.asStateFlow()

    // Simulation job
    private var simulationJob: Job? = null
    private var countdownJob: Job? = null

    // Calculated Statistics
    val stats = rideHistory.map { history ->
        val accepted = history.filter { it.status == "ACCEPTED" }
        val rejected = history.filter { it.status == "REJECTED" }
        val totalEarnings = accepted.sumOf { it.fare }
        val totalKm = accepted.sumOf { it.pickupDistance + it.dropoffDistance }
        val avgRatePerKm = if (totalKm > 0) totalEarnings / totalKm else 0.0
        val timeSavedMinutes = accepted.size * 2 // assume 2 minutes saved per auto-accept

        DashboardStats(
            totalAccepted = accepted.size,
            totalRejected = rejected.size,
            totalEarnings = totalEarnings,
            avgRatePerKm = avgRatePerKm,
            timeSavedMinutes = timeSavedMinutes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    init {
        // Log initialization
        viewModelScope.launch {
            if (repository.getSettingsDirect().id != 1) {
                repository.saveSettings(SettingsEntity())
            }
            repository.insertLog("Indian Ride Accepter Engine initialized. Monitoring Ola, Rapido & Uber feeds.", "INFO")
        }

        // Start checking for automatic simulations
        startSimulationLoop()
    }

    fun toggleMasterSwitch(enabled: Boolean) {
        viewModelScope.launch {
            val current = settingsState.value
            val updated = current.copy(isEnabled = enabled)
            repository.saveSettings(updated)

            if (enabled) {
                repository.insertLog("Auto-Accepter Service ACTIVATED. Scanning screen buffer for Indian ride dispatches.", "SUCCESS")
                // Clear any outstanding ride when activating
                _currentRide.value = null
                _currentReport.value = null
            } else {
                repository.insertLog("Auto-Accepter Service DEACTIVATED. Passive background scanning paused.", "WARNING")
                cancelCountdown()
                _currentRide.value = null
                _currentReport.value = null
            }
        }
    }

    fun toggleAutoSimulation(enabled: Boolean) {
        _isSimulatingAutomatically.value = enabled
        viewModelScope.launch {
            if (enabled) {
                repository.insertLog("Automatic Indian ride generator active. Spawning random Ola, Rapido, and Uber India dispatches.", "INFO")
            } else {
                repository.insertLog("Automatic ride generator inactive. Manual simulation mode.", "INFO")
            }
        }
        startSimulationLoop()
    }

    fun saveSettings(settings: SettingsEntity) {
        viewModelScope.launch {
            repository.saveSettings(settings)
            repository.insertLog("Auto-accept rules and thresholds updated in database.", "INFO")
            
            // Re-evaluate current ride against new rules if there is an active ride that hasn't been accepted yet
            _currentRide.value?.let { ride ->
                if (_acceptingCountdown.value == null) {
                    evaluateRide(ride, settings)
                }
            }
        }
    }

    fun triggerManualSimulation() {
        viewModelScope.launch {
            _currentRide.value = null
            _currentReport.value = null
            cancelCountdown()
            
            delay(100) // slight delay for visual reset
            val newRide = RideRequest.generateRandom()
            repository.insertLog("Simulator dispatched incoming ${newRide.platform} request #${newRide.id}.", "INFO")
            _currentRide.value = newRide
            evaluateRide(newRide, settingsState.value)
        }
    }

    private fun evaluateRide(ride: RideRequest, settings: SettingsEntity) {
        val reasons = mutableListOf<String>()
        var passedFare = true
        var passedRatePerKm = true
        var passedRatePerMinute = true
        var passedPickupDistance = true
        var passedDropoffDistance = true
        var passedSurge = true
        var passedRating = true
        var passedCategory = true

        // Category filter
        val categoryAllowed = when (ride.category) {
            "Uber Moto" -> settings.acceptUberMoto
            "Uber Auto" -> settings.acceptUberAuto
            "UberGo" -> settings.acceptUberGo
            "Uber Premier" -> settings.acceptUberPremier
            "Ola Bike" -> settings.acceptOlaBike
            "Ola Auto" -> settings.acceptOlaAuto
            "Ola Mini" -> settings.acceptOlaMini
            "Ola Prime Sedan" -> settings.acceptOlaPrime
            "Rapido Bike" -> settings.acceptRapidoBike
            "Rapido Auto" -> settings.acceptRapidoAuto
            "Rapido Cab" -> settings.acceptRapidoCab
            else -> true
        }
        if (!categoryAllowed) {
            passedCategory = false
            reasons.add("Ride category [${ride.category}] is turned off in filters")
        }

        // Fare filter
        if (ride.fare < settings.minFare) {
            passedFare = false
            reasons.add("Fare ₹${ride.fare.toInt()} is below minimum ₹${settings.minFare.toInt()}")
        }

        // Rate per km filter
        if (ride.ratePerKm < settings.minRatePerKm) {
            passedRatePerKm = false
            reasons.add("Rate ₹${String.format("%.1f", ride.ratePerKm)}/km is below minimum ₹${String.format("%.1f", settings.minRatePerKm)}/km")
        }

        // Rate per minute filter
        if (ride.ratePerMinute < settings.minRatePerMinute) {
            passedRatePerMinute = false
            reasons.add("Rate ₹${String.format("%.1f", ride.ratePerMinute)}/min is below minimum ₹${String.format("%.1f", settings.minRatePerMinute)}/min")
        }

        // Pickup distance filter
        if (ride.pickupDistance > settings.maxPickupDistance) {
            passedPickupDistance = false
            reasons.add("Pickup distance ${ride.pickupDistance} km exceeds maximum ${settings.maxPickupDistance} km")
        }

        // Dropoff distance filter
        if (ride.dropoffDistance > settings.maxDropoffDistance) {
            passedDropoffDistance = false
            reasons.add("Dropoff distance ${ride.dropoffDistance} km exceeds maximum ${settings.maxDropoffDistance} km")
        }

        // Surge filter
        if (settings.acceptSurgeOnly && !ride.isSurge) {
            passedSurge = false
            reasons.add("Ride is not surge priced")
        }

        // Passenger rating filter
        if (ride.passengerRating < settings.minPassengerRating) {
            passedRating = false
            reasons.add("Rating ${ride.passengerRating} is below minimum ${settings.minPassengerRating}")
        }

        val isAccepted = passedCategory && passedFare && passedRatePerKm && passedRatePerMinute && 
                         passedPickupDistance && passedDropoffDistance && passedSurge && passedRating

        val report = FilterReport(
            isAccepted = isAccepted,
            reasons = reasons,
            passedFare = passedFare,
            passedRatePerKm = passedRatePerKm,
            passedRatePerMinute = passedRatePerMinute,
            passedPickupDistance = passedPickupDistance,
            passedDropoffDistance = passedDropoffDistance,
            passedSurge = passedSurge,
            passedRating = passedRating,
            passedCategory = passedCategory
        )

        _currentReport.value = report

        if (settings.isEnabled) {
            if (isAccepted) {
                // Instantly auto-accept! We run a super-fast countdown to simulate screen reading + auto-tap latency (e.g. 0.4s)
                startAutoAcceptCountdown(ride)
            } else {
                // Automatically log rejection in history and logs
                logRejection(ride, reasons.firstOrNull() ?: "Filters failed")
            }
        }
    }

    private fun startAutoAcceptCountdown(ride: RideRequest) {
        cancelCountdown()
        countdownJob = viewModelScope.launch {
            // Highly optimized auto-accepter: 0.4 seconds countdown to simulate rapid auto-clicking
            var ticks = 4
            _acceptingCountdown.value = ticks
            while (ticks > 0) {
                delay(100)
                ticks--
                _acceptingCountdown.value = ticks
            }
            // Accept the ride!
            acceptRide(ride, wasAutoAccepted = true)
        }
    }

    fun acceptRide(ride: RideRequest, wasAutoAccepted: Boolean) {
        cancelCountdown()
        viewModelScope.launch {
            val historyEntity = RideHistoryEntity(
                platform = ride.platform,
                category = ride.category,
                fare = ride.fare,
                pickupDistance = ride.pickupDistance,
                dropoffDistance = ride.dropoffDistance,
                durationMinutes = ride.durationMinutes,
                passengerRating = ride.passengerRating,
                isSurge = ride.isSurge,
                surgeMultiplier = ride.surgeMultiplier,
                status = "ACCEPTED"
            )
            repository.insertRide(historyEntity)
            
            val typeStr = if (wasAutoAccepted) "INSTANT AUTO-ACCEPT" else "MANUAL ACCEPT"
            val latency = if (wasAutoAccepted) "${Random.nextDouble(0.08, 0.17).roundTo(2)}s" else "Manual"
            val logMsg = "[$typeStr] Accepted ${ride.platform} ${ride.category} (#${ride.id}) | Fare: ₹${ride.fare.toInt()} | Rate: ₹${String.format("%.1f", ride.ratePerKm)}/km | Latency: $latency"
            
            repository.insertLog(logMsg, "SUCCESS")
            
            _currentRide.value = null
            _currentReport.value = null
        }
    }

    fun declineRide(ride: RideRequest) {
        cancelCountdown()
        viewModelScope.launch {
            logRejection(ride, "Declined manually by driver")
            _currentRide.value = null
            _currentReport.value = null
        }
    }

    private fun logRejection(ride: RideRequest, reason: String) {
        viewModelScope.launch {
            val historyEntity = RideHistoryEntity(
                platform = ride.platform,
                category = ride.category,
                fare = ride.fare,
                pickupDistance = ride.pickupDistance,
                dropoffDistance = ride.dropoffDistance,
                durationMinutes = ride.durationMinutes,
                passengerRating = ride.passengerRating,
                isSurge = ride.isSurge,
                surgeMultiplier = ride.surgeMultiplier,
                status = "REJECTED",
                rejectionReason = reason
            )
            repository.insertRide(historyEntity)
            repository.insertLog("Blocked dispatch #${ride.id} (${ride.platform} ${ride.category}): $reason", "WARNING")
        }
    }

    private fun startSimulationLoop() {
        simulationJob?.cancel()
        if (!_isSimulatingAutomatically.value) return

        simulationJob = viewModelScope.launch {
            while (true) {
                // Generate a request every 12 to 20 seconds
                val sleepTime = Random.nextLong(12000, 20000)
                delay(sleepTime)

                // Only dispatch if no current ride is active and being reviewed
                if (_currentRide.value == null) {
                    val newRide = RideRequest.generateRandom()
                    repository.insertLog("Simulator matched incoming ${newRide.platform} request #${newRide.id}.", "INFO")
                    _currentRide.value = newRide
                    evaluateRide(newRide, settingsState.value)
                }
            }
        }
    }

    private fun cancelCountdown() {
        countdownJob?.cancel()
        _acceptingCountdown.value = null
    }

    fun clearStatsAndHistory() {
        viewModelScope.launch {
            repository.clearRideHistory()
            repository.insertLog("Statistics and ride history cleared.", "INFO")
        }
    }

    fun clearAllLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            repository.insertLog("Operational system logs cleared.", "INFO")
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
        countdownJob?.cancel()
    }

    private fun Double.roundTo(decimals: Int): Double {
        var multiplier = 1.0
        repeat(decimals) { multiplier *= 10 }
        return kotlin.math.round(this * multiplier) / multiplier
    }
}

data class DashboardStats(
    val totalAccepted: Int = 0,
    val totalRejected: Int = 0,
    val totalEarnings: Double = 0.0,
    val avgRatePerKm: Double = 0.0,
    val timeSavedMinutes: Int = 0
)
