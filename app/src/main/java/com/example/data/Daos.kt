package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DutyDao {
    @Query("SELECT * FROM duty_sessions ORDER BY startTime DESC LIMIT 1")
    fun getActiveDutySession(): Flow<DutySession?>

    @Query("SELECT * FROM duty_sessions ORDER BY startTime DESC")
    fun getAllDutySessions(): Flow<List<DutySession>>

    @Query("SELECT MAX(COALESCE(endKm, startKm)) FROM duty_sessions")
    fun getLastOdometerKm(): Flow<Double?>

    @Query("SELECT SUM(distanceKm) FROM duty_sessions WHERE startTime >= :startOfDayTimestamp")
    fun getTodayDistanceKm(startOfDayTimestamp: Long): Flow<Double?>

    @Query("SELECT SUM(tripsCount) FROM duty_sessions WHERE startTime >= :startOfDayTimestamp")
    fun getTodayTripsCount(startOfDayTimestamp: Long): Flow<Int?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDuty(session: DutySession): Long

    @Update
    suspend fun updateDuty(session: DutySession)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionRecord>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 5")
    fun getRecentTransactions(): Flow<List<TransactionRecord>>

    @Query("SELECT * FROM transactions WHERE timestamp >= :startOfDayTimestamp ORDER BY timestamp DESC")
    fun getTodayTransactions(startOfDayTimestamp: Long): Flow<List<TransactionRecord>>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'EARNING' AND timestamp >= :startOfDayTimestamp")
    fun getTodayRevenue(startOfDayTimestamp: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type IN ('EXPENSE', 'FUEL') AND timestamp >= :startOfDayTimestamp")
    fun getTodayExpenses(startOfDayTimestamp: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'FUEL' AND timestamp >= :startOfDayTimestamp")
    fun getTodayFuelExpenses(startOfDayTimestamp: Long): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionRecord): Long

    @Update
    suspend fun updateTransaction(transaction: TransactionRecord)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)
}

@Dao
interface BikeDao {
    @Query("SELECT * FROM bike_profiles ORDER BY isDefault DESC, id ASC")
    fun getAllBikes(): Flow<List<BikeProfile>>

    @Query("SELECT * FROM bike_profiles WHERE isDefault = 1 LIMIT 1")
    fun getDefaultBike(): Flow<BikeProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBike(bike: BikeProfile): Long

    @Update
    suspend fun updateBike(bike: BikeProfile)

    @Query("DELETE FROM bike_profiles WHERE id = :id")
    suspend fun deleteBike(id: Long)

    @Query("UPDATE bike_profiles SET isDefault = 0")
    suspend fun clearDefaultBikes()

    @Query("UPDATE bike_profiles SET isDefault = 1 WHERE id = :id")
    suspend fun setDefaultBike(id: Long)

    @Query("SELECT COUNT(*) FROM bike_profiles")
    suspend fun getBikeCountDirect(): Int
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_records ORDER BY dateTimestamp DESC")
    fun getAllMaintenance(): Flow<List<MaintenanceRecord>>

    @Query("SELECT SUM(cost) FROM maintenance_records")
    fun getTotalMaintenanceCost(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMaintenance(record: MaintenanceRecord): Long

    @Update
    suspend fun updateMaintenance(record: MaintenanceRecord)

    @Query("DELETE FROM maintenance_records WHERE id = :id")
    suspend fun deleteMaintenance(id: Long)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, dueDateTimestamp ASC")
    fun getAllReminders(): Flow<List<ReminderRecord>>

    @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY dueDateTimestamp ASC")
    fun getUpcomingReminders(): Flow<List<ReminderRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderRecord): Long

    @Update
    suspend fun updateReminder(reminder: ReminderRecord)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)

    @Query("UPDATE reminders SET isCompleted = :isCompleted WHERE id = :id")
    suspend fun setCompleted(id: Long, isCompleted: Boolean)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: UserProfile)
}
