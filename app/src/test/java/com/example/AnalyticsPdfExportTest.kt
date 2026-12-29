package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.BikeProfile
import com.example.data.DutySession
import com.example.data.MaintenanceRecord
import com.example.data.TransactionRecord
import com.example.data.UserProfile
import com.example.ui.analytics.AnalyticsExportUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AnalyticsPdfExportTest {

    @Test
    fun testAogwuHeaderBrandingConstants() {
        assertEquals("GigMate Business Analytics & Reports", AnalyticsExportUtils.REPORT_TITLE)
        assertEquals("Powered by – ALL ODISHA GIG WORKERS UNION", AnalyticsExportUtils.POWERED_BY_AOGWU)
        assertEquals("Developed by – Er.Samuel ❤️", AnalyticsExportUtils.DEVELOPED_BY)
    }

    @Test
    fun testChairmanVerificationFooterConstants() {
        assertEquals("REPORT VERIFICATION", AnalyticsExportUtils.VERIFICATION_HEADING)
        assertEquals("Digitally Verified by", AnalyticsExportUtils.VERIFICATION_SUBTITLE)
        assertEquals("BIJAY KUMAR MAHAPATRA", AnalyticsExportUtils.CHAIRMAN_NAME)
        assertEquals("Chairman – ALL ODISHA GIG WORKERS UNION", AnalyticsExportUtils.CHAIRMAN_DESIGNATION)
        assertTrue(AnalyticsExportUtils.SIGNATURE_PLACEHOLDER.contains("Authorized Signature / Digital Seal Placeholder"))
    }

    @Test
    fun testRiderDetailsConstantsAndResolution() {
        assertEquals("RIDER & VEHICLE DETAILS", AnalyticsExportUtils.SECTION_RIDER_DETAILS)

        val profile = UserProfile(
            name = "Er. Samuel",
            vehicleName = "Hero Splendor Plus",
            vehicleNumber = "OD-02-AA-9999",
            contactNumber = "9876543210",
            bloodGroup = "O+"
        )
        val bike = BikeProfile(
            bikeName = "Hero Splendor Plus",
            brand = "Hero",
            model = "Splendor Plus",
            registrationNumber = "OD-02-AA-9999",
            vehicleType = "Bike"
        )

        val info = AnalyticsExportUtils.resolveRiderReportInfo(
            userProfile = profile,
            bikeProfile = bike,
            filterName = "This Month"
        )

        assertEquals("Er. Samuel", info.riderName)
        assertEquals("Bike", info.vehicleType)
        assertEquals("OD-02-AA-9999", info.registrationNumber)
        assertEquals("Hero Splendor Plus", info.makeModel)
        assertEquals("+91 9876543210", info.contactNumber)
        assertEquals("O+", info.bloodGroup)
        assertEquals("This Month", info.reportPeriod)
        assertNotNull(info.generatedDateTime)

        // Test fallback when profiles are null
        val fallbackInfo = AnalyticsExportUtils.resolveRiderReportInfo(
            userProfile = null,
            bikeProfile = null,
            filterName = "Today"
        )
        assertEquals("Rider", fallbackInfo.riderName)
        assertEquals("Bike", fallbackInfo.vehicleType)
        assertEquals("Not provided", fallbackInfo.registrationNumber)
        assertEquals("Not provided", fallbackInfo.makeModel)
        assertEquals("Not provided", fallbackInfo.contactNumber)
        assertEquals("Not provided", fallbackInfo.bloodGroup)
        assertEquals("Today", fallbackInfo.reportPeriod)
    }

    @Test
    fun testCsvReportExport() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val transactions = listOf(
            TransactionRecord(
                id = 1,
                type = "EARNING",
                amount = 450.0,
                category = "Ride",
                platform = "Zomato",
                paymentMethod = "Cash",
                rideId = "Z101",
                timestamp = System.currentTimeMillis(),
                notes = "Lunch peak",
                odometer = 12000.0
            )
        )
        val dutySessions = listOf(
            DutySession(
                id = 1,
                shiftName = "Morning",
                selectedBike = "Honda Activa",
                startKm = 12000.0,
                endKm = 12035.0,
                distanceKm = 35.0,
                startTime = System.currentTimeMillis() - 3600000,
                endTime = System.currentTimeMillis(),
                status = "COMPLETED"
            )
        )

        AnalyticsExportUtils.exportCsvReport(context, transactions, dutySessions)

        val csvFiles = context.cacheDir.listFiles { file ->
            file.name.startsWith("GigMate_Ledger_") && file.name.endsWith(".csv")
        }
        assertNotNull(csvFiles)
        assertTrue(csvFiles!!.isNotEmpty())
        val content = csvFiles[0].readText()
        assertTrue(content.contains("=== TRANSACTIONS LEDGER ==="))
        assertTrue(content.contains("Zomato"))
    }

    @Test
    fun testJsonBackupExport() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val userProfile = UserProfile(
            name = "Test Driver",
            vehicleName = "Hero Splendor",
            vehicleNumber = "OD-02-AB-1234",
            dailyGoal = 1000.0
        )
        val bikes = listOf(
            BikeProfile(
                id = 1,
                bikeName = "Hero Splendor",
                brand = "Hero",
                registrationNumber = "OD-02-AB-1234",
                fuelType = "PETROL",
                averageMileage = 55.0,
                currentFuelPrice = 103.5,
                isDefault = true
            )
        )

        AnalyticsExportUtils.exportJsonBackup(
            context = context,
            transactions = emptyList(),
            dutySessions = emptyList(),
            bikes = bikes,
            maintenance = emptyList(),
            userProfile = userProfile
        )

        val jsonFiles = context.cacheDir.listFiles { file ->
            file.name.startsWith("GigMate_SQLite_Backup_") && file.name.endsWith(".json")
        }
        assertNotNull(jsonFiles)
        assertTrue(jsonFiles!!.isNotEmpty())
        val content = jsonFiles[0].readText()
        assertTrue(content.contains("\"app\": \"GigMate\""))
        assertTrue(content.contains("Hero Splendor"))
    }
}
