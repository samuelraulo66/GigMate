package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

import androidx.room.migration.Migration

@Database(
    entities = [
        DutySession::class,
        TransactionRecord::class,
        UserProfile::class,
        BikeProfile::class,
        MaintenanceRecord::class,
        ReminderRecord::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dutyDao(): DutyDao
    abstract fun transactionDao(): TransactionDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun bikeDao(): BikeDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_profile ADD COLUMN dateOfBirth TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN bloodGroup TEXT NOT NULL DEFAULT 'Unknown / Not tested'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN contactNumber TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN isProfileCompleted INTEGER NOT NULL DEFAULT 0")
                // If user already had a registered vehicle or bikes, mark profile as completed so they are not kicked back to onboarding
                db.execSQL("UPDATE user_profile SET isProfileCompleted = 1 WHERE (SELECT COUNT(*) FROM bike_profiles) > 0")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gigmate_database"
                )
                    .addMigrations(MIGRATION_4_5)
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Initial User Profile with clean defaults
                db.execSQL(
                    "INSERT OR IGNORE INTO user_profile (id, name, vehicleName, vehicleNumber, dailyGoal, dateOfBirth, bloodGroup, contactNumber, isProfileCompleted) " +
                    "VALUES (1, 'Rider', '', '', 0.0, '', 'Unknown / Not tested', '', 0);"
                )
            }
        }
    }
}
