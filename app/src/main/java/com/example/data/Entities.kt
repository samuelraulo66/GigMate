package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "duty_sessions")
data class DutySession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startTime: Long,
    val endTime: Long? = null,
    val status: String, // "ON_DUTY" or "OFF_DUTY"
    val startKm: Double = 0.0,
    val endKm: Double? = null,
    val distanceKm: Double = 0.0,
    val selectedBike: String = "",
    val platforms: String = "Uber, Swiggy, Rapido", // Comma-separated
    val shiftName: String = "Morning Shift", // Morning, Afternoon, Evening, Night
    val targetEarning: Double = 0.0,
    val tripsCount: Int = 0
)

@Entity(tableName = "transactions")
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "EARNING", "EXPENSE", "FUEL"
    val amount: Double,
    val category: String,
    val platform: String = "Custom", // Uber, Swiggy, Zomato, Rapido, Ola, Blinkit, Porter, Amazon, Flipkart, Offline Ride, Tips, Bonus, Other
    val paymentMethod: String = "Cash", // Cash, UPI, Wallet, Card, Other
    val rideId: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val tripCount: Int = 1,
    val fuelType: String = "Petrol", // Petrol, CNG, Electric Charging
    val fuelStation: String = "Petrol Pump",
    val litres: Double = 0.0,
    val pricePerLitre: Double = 0.0,
    val odometer: Double = 0.0
)

@Entity(tableName = "bike_profiles")
data class BikeProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bikeName: String = "",
    val brand: String = "",
    val model: String = "",
    val registrationNumber: String = "",
    val year: Int = 2024,
    val fuelType: String = "Petrol",
    val averageMileage: Double = 0.0,
    val fuelTankCapacity: Double = 10.0,
    val currentOdometer: Double = 0.0,
    val currentFuelPrice: Double = 0.0,
    val isDefault: Boolean = true,
    val vehicleType: String = "Bike",
    val photoUri: String? = null
)

@Entity(tableName = "maintenance_records")
data class MaintenanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bikeName: String = "",
    val serviceType: String = "🛢 Engine Oil",
    val dateTimestamp: Long = System.currentTimeMillis(),
    val cost: Double = 0.0,
    val odometerKm: Double = 0.0,
    val workshopName: String = "",
    val notes: String = ""
)

@Entity(tableName = "reminders")
data class ReminderRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "📄 PUC Renewal",
    val amount: Double = 0.0,
    val dueDateTimestamp: Long = System.currentTimeMillis(),
    val frequency: String = "Monthly", // Weekly, Monthly, Every 3 Months, Every 6 Months, Yearly, Custom
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Rider",
    val vehicleName: String = "",
    val vehicleNumber: String = "",
    val dailyGoal: Double = 0.0,
    val photoUri: String? = null,
    val dateOfBirth: String = "",
    val bloodGroup: String = "Unknown / Not tested",
    val contactNumber: String = "",
    val isProfileCompleted: Boolean = false
)

