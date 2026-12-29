package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class GigRepository(
    private val dutyDao: DutyDao,
    private val transactionDao: TransactionDao,
    private val userProfileDao: UserProfileDao,
    private val bikeDao: BikeDao,
    private val maintenanceDao: MaintenanceDao,
    private val reminderDao: ReminderDao,
    private val db: AppDatabase? = null
) {
    val activeDutySession: Flow<DutySession?> = dutyDao.getActiveDutySession()
    val allDutySessions: Flow<List<DutySession>> = dutyDao.getAllDutySessions()
    val allTransactions: Flow<List<TransactionRecord>> = transactionDao.getAllTransactions()
    val recentTransactions: Flow<List<TransactionRecord>> = transactionDao.getRecentTransactions()
    val userProfile: Flow<UserProfile?> = userProfileDao.getUserProfile()
    val lastOdometerKm: Flow<Double?> = dutyDao.getLastOdometerKm()

    // Bike Profiles
    val allBikes: Flow<List<BikeProfile>> = bikeDao.getAllBikes()
    val defaultBike: Flow<BikeProfile?> = bikeDao.getDefaultBike()

    suspend fun completeOnboarding(bike: BikeProfile, profile: UserProfile): Result<Unit> {
        return try {
            val database = db
            if (database != null) {
                database.withTransaction {
                    bikeDao.clearDefaultBikes()
                    bikeDao.insertBike(bike.copy(isDefault = true))
                    val fullProfile = profile.copy(
                        id = 1,
                        vehicleName = bike.bikeName.trim(),
                        vehicleNumber = bike.registrationNumber.trim(),
                        isProfileCompleted = true
                    )
                    userProfileDao.saveProfile(fullProfile)
                }
            } else {
                bikeDao.clearDefaultBikes()
                bikeDao.insertBike(bike.copy(isDefault = true))
                val fullProfile = profile.copy(
                    id = 1,
                    vehicleName = bike.bikeName.trim(),
                    vehicleNumber = bike.registrationNumber.trim(),
                    isProfileCompleted = true
                )
                userProfileDao.saveProfile(fullProfile)
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBike(bike: BikeProfile): Long {
        if (bike.isDefault) {
            bikeDao.clearDefaultBikes()
        }
        return bikeDao.insertBike(bike)
    }

    suspend fun updateBike(bike: BikeProfile) {
        if (bike.isDefault) {
            bikeDao.clearDefaultBikes()
        }
        bikeDao.updateBike(bike)
    }

    suspend fun deleteBike(id: Long) {
        bikeDao.deleteBike(id)
    }

    suspend fun setDefaultBike(id: Long) {
        bikeDao.clearDefaultBikes()
        bikeDao.setDefaultBike(id)
    }

    // Maintenance Records
    val allMaintenance: Flow<List<MaintenanceRecord>> = maintenanceDao.getAllMaintenance()
    val totalMaintenanceCost: Flow<Double?> = maintenanceDao.getTotalMaintenanceCost()

    suspend fun saveMaintenance(record: MaintenanceRecord): Long {
        return maintenanceDao.insertMaintenance(record)
    }

    suspend fun updateMaintenance(record: MaintenanceRecord) {
        maintenanceDao.updateMaintenance(record)
    }

    suspend fun deleteMaintenance(id: Long) {
        maintenanceDao.deleteMaintenance(id)
    }

    // Reminders / Subscriptions
    val allReminders: Flow<List<ReminderRecord>> = reminderDao.getAllReminders()
    val upcomingReminders: Flow<List<ReminderRecord>> = reminderDao.getUpcomingReminders()

    suspend fun saveReminder(reminder: ReminderRecord): Long {
        return reminderDao.insertReminder(reminder)
    }

    suspend fun updateReminder(reminder: ReminderRecord) {
        reminderDao.updateReminder(reminder)
    }

    suspend fun deleteReminder(id: Long) {
        reminderDao.deleteReminder(id)
    }

    suspend fun setReminderCompleted(id: Long, isCompleted: Boolean) {
        reminderDao.setCompleted(id, isCompleted)
    }

    private fun getStartOfDayTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun getTodayRevenue(): Flow<Double?> = transactionDao.getTodayRevenue(getStartOfDayTimestamp())
    fun getTodayExpenses(): Flow<Double?> = transactionDao.getTodayExpenses(getStartOfDayTimestamp())
    fun getTodayFuelExpenses(): Flow<Double?> = transactionDao.getTodayFuelExpenses(getStartOfDayTimestamp())
    fun getTodayDistanceKm(): Flow<Double?> = dutyDao.getTodayDistanceKm(getStartOfDayTimestamp())
    fun getTodayTripsCount(): Flow<Int?> = dutyDao.getTodayTripsCount(getStartOfDayTimestamp())

    suspend fun startDutySession(
        selectedBike: String,
        platforms: String,
        startKm: Double,
        shiftType: String,
        targetEarning: Double,
        startTimeMs: Long = System.currentTimeMillis()
    ): Long {
        val session = DutySession(
            startTime = startTimeMs,
            endTime = null,
            status = "ON_DUTY",
            startKm = startKm,
            selectedBike = selectedBike,
            platforms = platforms,
            shiftName = shiftType,
            targetEarning = targetEarning,
            distanceKm = 0.0
        )
        return dutyDao.insertDuty(session)
    }

    suspend fun endDutySession(currentSession: DutySession, endKm: Double, endTimeMs: Long = System.currentTimeMillis()) {
        val calculatedDist = (endKm - currentSession.startKm).coerceAtLeast(0.0)
        val updated = currentSession.copy(
            endTime = endTimeMs,
            endKm = endKm,
            status = "OFF_DUTY",
            distanceKm = calculatedDist
        )
        dutyDao.updateDuty(updated)
    }

    suspend fun startDuty(): Long {
        return startDutySession(
            selectedBike = "",
            platforms = "Uber, Swiggy, Rapido",
            startKm = 0.0,
            shiftType = "Morning Shift",
            targetEarning = 0.0
        )
    }

    suspend fun endDuty(currentSession: DutySession, additionalDistanceKm: Double = 0.0, additionalTrips: Int = 0) {
        val currentEndKm = currentSession.startKm + currentSession.distanceKm + additionalDistanceKm
        endDutySession(currentSession, currentEndKm)
    }

    suspend fun updateActiveDutyDistanceAndTrips(currentSession: DutySession, distanceKm: Double, trips: Int) {
        val updated = currentSession.copy(
            distanceKm = distanceKm,
            tripsCount = trips
        )
        dutyDao.updateDuty(updated)
    }

    suspend fun addTransaction(transaction: TransactionRecord): Long {
        return transactionDao.insertTransaction(transaction)
    }

    suspend fun updateTransaction(transaction: TransactionRecord) {
        transactionDao.updateTransaction(transaction)
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.saveProfile(profile)
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteTransaction(id)
    }
}
