package com.example.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BikeProfile
import com.example.data.DutySession
import com.example.data.GigRepository
import com.example.data.MaintenanceRecord
import com.example.data.ReminderRecord
import com.example.data.TransactionRecord
import com.example.data.UserProfile
import com.example.ui.i18n.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GigRepository

    private val _currentLanguage = MutableStateFlow(AppLanguage.detectSystemLanguage())
    val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _currentLanguage.value = language
    }

    val activeDutySession: StateFlow<DutySession?>
    val allDutySessions: StateFlow<List<DutySession>>
    val todayRevenue: StateFlow<Double>
    val todayExpenses: StateFlow<Double>
    val todayFuelExpenses: StateFlow<Double>
    val todayDistanceKm: StateFlow<Double>
    val todayTripsCount: StateFlow<Int>
    val todayWorkingHours: StateFlow<Double>
    val lastOdometerKm: StateFlow<Double>
    val recentTransactions: StateFlow<List<TransactionRecord>>
    val allTransactions: StateFlow<List<TransactionRecord>>
    val userProfile: StateFlow<UserProfile>

    val allBikes: StateFlow<List<BikeProfile>>
    val defaultBike: StateFlow<BikeProfile?>
    val allMaintenance: StateFlow<List<MaintenanceRecord>>
    val totalMaintenanceCost: StateFlow<Double>
    val allReminders: StateFlow<List<ReminderRecord>>
    val upcomingReminders: StateFlow<List<ReminderRecord>>
    val isSetupCompleted: StateFlow<Boolean?>

    private val _isOnboardingSubmitting = MutableStateFlow(false)
    val isOnboardingSubmitting: StateFlow<Boolean> = _isOnboardingSubmitting.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Theme Mode: null = system theme, true = dark mode override, false = light mode override
    private val _isDarkThemeOverride = MutableStateFlow<Boolean?>(null)
    val isDarkThemeOverride: StateFlow<Boolean?> = _isDarkThemeOverride.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = GigRepository(
            dutyDao = db.dutyDao(),
            transactionDao = db.transactionDao(),
            userProfileDao = db.userProfileDao(),
            bikeDao = db.bikeDao(),
            maintenanceDao = db.maintenanceDao(),
            reminderDao = db.reminderDao(),
            db = db
        )

        activeDutySession = repository.activeDutySession
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        allDutySessions = repository.allDutySessions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        todayRevenue = repository.getTodayRevenue()
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        todayExpenses = repository.getTodayExpenses()
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        todayFuelExpenses = repository.getTodayFuelExpenses()
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        todayDistanceKm = repository.getTodayDistanceKm()
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        todayTripsCount = repository.getTodayTripsCount()
            .map { it ?: 0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

        todayWorkingHours = repository.allDutySessions
            .map { sessions ->
                val calendar = java.util.Calendar.getInstance()
                calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
                calendar.set(java.util.Calendar.MINUTE, 0)
                calendar.set(java.util.Calendar.SECOND, 0)
                calendar.set(java.util.Calendar.MILLISECOND, 0)
                val startOfDay = calendar.timeInMillis
                var totalMs = 0L
                val now = System.currentTimeMillis()
                sessions.filter { it.startTime >= startOfDay }.forEach { session ->
                    if (session.status == "ON_DUTY") {
                        totalMs += (now - session.startTime).coerceAtLeast(0L)
                    } else if (session.endTime != null && session.endTime > session.startTime) {
                        totalMs += (session.endTime - session.startTime)
                    }
                }
                totalMs / 3600000.0
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        lastOdometerKm = repository.lastOdometerKm
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        recentTransactions = repository.recentTransactions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allTransactions = repository.allTransactions
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        userProfile = repository.userProfile
            .map { it ?: UserProfile(name = "Rider", dailyGoal = 0.0) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                UserProfile(name = "Rider", dailyGoal = 0.0)
            )

        allBikes = repository.allBikes
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        defaultBike = repository.defaultBike
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        allMaintenance = repository.allMaintenance
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        totalMaintenanceCost = repository.totalMaintenanceCost
            .map { it ?: 0.0 }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        allReminders = repository.allReminders
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        upcomingReminders = repository.upcomingReminders
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        isSetupCompleted = kotlinx.coroutines.flow.combine(
            repository.allBikes,
            repository.userProfile
        ) { bikesList, profile ->
            val hasBikes = bikesList.isNotEmpty()
            val isProfileDone = profile?.isProfileCompleted == true || (hasBikes && !profile?.vehicleName.isNullOrBlank())
            hasBikes && isProfileDone
        }.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            null
        )
    }

    fun startDutySession(
        selectedBike: String,
        platforms: List<String>,
        startKm: Double,
        shiftType: String,
        targetEarning: Double,
        startTimeMs: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val platformString = platforms.ifEmpty { listOf("Uber", "Swiggy") }.joinToString(", ")
            repository.startDutySession(
                selectedBike = selectedBike,
                platforms = platformString,
                startKm = startKm,
                shiftType = shiftType,
                targetEarning = targetEarning,
                startTimeMs = startTimeMs
            )
            // If target earning was changed in bottom sheet, sync to profile goal too
            if (targetEarning > 0) {
                updateGoal(targetEarning)
            }
        }
    }

    fun endDutySession(endKm: Double, fuelCost: Double = 0.0, endTimeMs: Long = System.currentTimeMillis()) {
        viewModelScope.launch {
            val current = activeDutySession.value
            if (current != null) {
                repository.endDutySession(current, endKm, endTimeMs)
                if (fuelCost > 0.0) {
                    val dist = (endKm - current.startKm).coerceAtLeast(0.0)
                    val fuelRecord = TransactionRecord(
                        type = "FUEL",
                        amount = fuelCost,
                        category = "Fuel",
                        platform = current.selectedBike,
                        paymentMethod = "Cash",
                        notes = "Shift Fuel Expense (${String.format("%.1f", dist)} km)",
                        timestamp = endTimeMs,
                        odometer = endKm
                    )
                    repository.addTransaction(fuelRecord)
                }
            }
        }
    }

    fun toggleDuty() {
        viewModelScope.launch {
            val current = activeDutySession.value
            if (current?.status == "ON_DUTY") {
                repository.endDuty(current)
            } else {
                repository.startDuty()
            }
        }
    }

    fun addTransaction(record: TransactionRecord) {
        viewModelScope.launch {
            repository.addTransaction(record)
        }
    }

    fun updateTransaction(record: TransactionRecord) {
        viewModelScope.launch {
            repository.updateTransaction(record)
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
        }
    }

    // Registration / Onboarding Completion
    fun completeOnboarding(
        bike: BikeProfile,
        profile: UserProfile,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (_isOnboardingSubmitting.value) return@launch
            _isOnboardingSubmitting.value = true
            try {
                val result = repository.completeOnboarding(bike, profile)
                if (result.isSuccess) {
                    onSuccess()
                } else {
                    val err = result.exceptionOrNull()?.localizedMessage ?: "Failed to save registration. Please retry."
                    onError(err)
                }
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "An error occurred while saving setup.")
            } finally {
                _isOnboardingSubmitting.value = false
            }
        }
    }

    // Bike CRUD
    fun saveBike(bike: BikeProfile) {
        viewModelScope.launch {
            repository.saveBike(bike)
            if (bike.isDefault) {
                val current = userProfile.value
                repository.saveUserProfile(
                    current.copy(
                        vehicleName = bike.bikeName,
                        vehicleNumber = bike.registrationNumber,
                        isProfileCompleted = true
                    )
                )
            }
        }
    }

    fun updateBike(bike: BikeProfile) {
        viewModelScope.launch {
            repository.updateBike(bike)
            if (bike.isDefault) {
                val current = userProfile.value
                repository.saveUserProfile(
                    current.copy(
                        vehicleName = bike.bikeName,
                        vehicleNumber = bike.registrationNumber,
                        isProfileCompleted = true
                    )
                )
            }
        }
    }

    fun deleteBike(id: Long) {
        viewModelScope.launch {
            repository.deleteBike(id)
        }
    }

    fun setDefaultBike(id: Long) {
        viewModelScope.launch {
            repository.setDefaultBike(id)
            val selected = allBikes.value.find { it.id == id }
            if (selected != null) {
                val current = userProfile.value
                repository.saveUserProfile(
                    current.copy(
                        vehicleName = selected.bikeName,
                        vehicleNumber = selected.registrationNumber,
                        isProfileCompleted = true
                    )
                )
            }
        }
    }

    // Maintenance CRUD
    fun saveMaintenance(record: MaintenanceRecord) {
        viewModelScope.launch {
            repository.saveMaintenance(record)
        }
    }

    fun updateMaintenance(record: MaintenanceRecord) {
        viewModelScope.launch {
            repository.updateMaintenance(record)
        }
    }

    fun deleteMaintenance(id: Long) {
        viewModelScope.launch {
            repository.deleteMaintenance(id)
        }
    }

    // Reminder / Subscription CRUD
    fun saveReminder(reminder: ReminderRecord) {
        viewModelScope.launch {
            repository.saveReminder(reminder)
        }
    }

    fun updateReminder(reminder: ReminderRecord) {
        viewModelScope.launch {
            repository.updateReminder(reminder)
        }
    }

    fun deleteReminder(id: Long) {
        viewModelScope.launch {
            repository.deleteReminder(id)
        }
    }

    fun toggleReminderCompleted(id: Long, currentCompleted: Boolean) {
        viewModelScope.launch {
            repository.setReminderCompleted(id, !currentCompleted)
        }
    }

    fun updateGoal(newGoal: Double) {
        viewModelScope.launch {
            val current = userProfile.value
            repository.saveUserProfile(current.copy(dailyGoal = newGoal))
        }
    }

    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            repository.saveUserProfile(profile)
        }
    }

    fun saveUserProfile(name: String, vehicleName: String, vehicleNumber: String, dailyGoal: Double) {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(
                name = name,
                vehicleName = vehicleName,
                vehicleNumber = vehicleNumber,
                dailyGoal = dailyGoal,
                isProfileCompleted = true
            )
            repository.saveUserProfile(updated)
        }
    }

    fun updateRiderProfile(
        name: String,
        dateOfBirth: String,
        bloodGroup: String,
        contactNumber: String,
        vehicleName: String = "",
        vehicleNumber: String = "",
        dailyGoal: Double? = null
    ) {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(
                name = name,
                dateOfBirth = dateOfBirth,
                bloodGroup = bloodGroup,
                contactNumber = contactNumber,
                vehicleName = if (vehicleName.isNotBlank()) vehicleName else current.vehicleName,
                vehicleNumber = if (vehicleNumber.isNotBlank()) vehicleNumber else current.vehicleNumber,
                dailyGoal = dailyGoal ?: current.dailyGoal,
                isProfileCompleted = true
            )
            repository.saveUserProfile(updated)
        }
    }

    fun toggleTheme(currentSystemDark: Boolean = true) {
        val currentOverride = _isDarkThemeOverride.value
        val effectiveDark = currentOverride ?: currentSystemDark
        _isDarkThemeOverride.value = !effectiveDark
    }

    fun setTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }
}
