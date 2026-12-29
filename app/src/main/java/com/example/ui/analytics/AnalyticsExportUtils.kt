package com.example.ui.analytics

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.BikeProfile
import com.example.data.DutySession
import com.example.data.MaintenanceRecord
import com.example.data.TransactionRecord
import com.example.data.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AnalyticsExportUtils {

    const val REPORT_TITLE = "GigMate Business Analytics & Reports"
    const val POWERED_BY_AOGWU = "Powered by – ALL ODISHA GIG WORKERS UNION"
    const val DEVELOPED_BY = "Developed by – Er.Samuel ❤️"
    const val SECTION_RIDER_DETAILS = "RIDER & VEHICLE DETAILS"
    const val VERIFICATION_HEADING = "REPORT VERIFICATION"
    const val VERIFICATION_SUBTITLE = "Digitally Verified by"
    const val CHAIRMAN_NAME = "BIJAY KUMAR MAHAPATRA"
    const val CHAIRMAN_DESIGNATION = "Chairman – ALL ODISHA GIG WORKERS UNION"
    const val SIGNATURE_PLACEHOLDER = "[ Authorized Signature / Digital Seal Placeholder ]"
    const val VERIFICATION_NOTE = "Official Union Verification attribution • Requires authorized signature or seal for statutory endorsement"

    data class RiderReportInfo(
        val riderName: String,
        val vehicleType: String,
        val registrationNumber: String,
        val makeModel: String,
        val reportPeriod: String,
        val generatedDateTime: String,
        val contactNumber: String = "Not provided",
        val bloodGroup: String = "Unknown / Not tested"
    )

    fun resolveRiderReportInfo(
        userProfile: UserProfile?,
        bikeProfile: BikeProfile?,
        filterName: String,
        generationTime: Date = Date()
    ): RiderReportInfo {
        val riderName = userProfile?.name?.trim()?.ifBlank { "Rider" } ?: "Rider"

        val vehicleType = when {
            bikeProfile != null && bikeProfile.vehicleType.isNotBlank() -> bikeProfile.vehicleType.trim()
            else -> "Bike"
        }

        val registrationNumber = when {
            bikeProfile != null && bikeProfile.registrationNumber.isNotBlank() -> bikeProfile.registrationNumber.trim()
            userProfile != null && userProfile.vehicleNumber.isNotBlank() -> userProfile.vehicleNumber.trim()
            else -> "Not provided"
        }

        val makeModel = when {
            bikeProfile != null -> {
                val parts = listOf(bikeProfile.brand.trim(), bikeProfile.model.trim()).filter { it.isNotBlank() }
                when {
                    parts.isNotEmpty() -> parts.joinToString(" ")
                    bikeProfile.bikeName.isNotBlank() -> bikeProfile.bikeName.trim()
                    userProfile != null && userProfile.vehicleName.isNotBlank() -> userProfile.vehicleName.trim()
                    else -> "Not provided"
                }
            }
            userProfile != null && userProfile.vehicleName.isNotBlank() -> userProfile.vehicleName.trim()
            else -> "Not provided"
        }

        val contactNumber = when {
            userProfile != null && userProfile.contactNumber.isNotBlank() -> "+91 ${userProfile.contactNumber.trim()}"
            else -> "Not provided"
        }

        val bloodGroup = when {
            userProfile != null && userProfile.bloodGroup.isNotBlank() && userProfile.bloodGroup != "Unknown / Not tested" ->
                userProfile.bloodGroup.trim()
            else -> "Not provided"
        }

        val sdf = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault())
        val generatedDateTime = sdf.format(generationTime)

        return RiderReportInfo(
            riderName = riderName,
            vehicleType = vehicleType,
            registrationNumber = registrationNumber,
            makeModel = makeModel,
            reportPeriod = filterName,
            generatedDateTime = generatedDateTime,
            contactNumber = contactNumber,
            bloodGroup = bloodGroup
        )
    }

    // 1. GENERATE & SHARE PDF REPORT
    fun exportPdfReport(
        context: Context,
        filterName: String,
        revenue: Double,
        expenses: Double,
        fuelCost: Double,
        profit: Double,
        distanceKm: Double,
        workingHours: Double,
        costPerKm: Double,
        platformMap: Map<String, Double>,
        expenseMap: Map<String, Double>,
        userProfile: UserProfile? = null,
        bikeProfile: BikeProfile? = null
    ) {
        try {
            val pdfDocument = generatePdfDocument(
                filterName = filterName,
                revenue = revenue,
                expenses = expenses,
                fuelCost = fuelCost,
                profit = profit,
                distanceKm = distanceKm,
                workingHours = workingHours,
                costPerKm = costPerKm,
                platformMap = platformMap,
                expenseMap = expenseMap,
                userProfile = userProfile,
                bikeProfile = bikeProfile
            )

            val file = File(context.cacheDir, "GigMate_Report_${System.currentTimeMillis()}.pdf")
            pdfDocument.writeTo(file.outputStream())
            pdfDocument.close()

            shareFile(context, file, "application/pdf", "GigMate Report PDF")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun generatePdfDocument(
        filterName: String,
        revenue: Double,
        expenses: Double,
        fuelCost: Double,
        profit: Double,
        distanceKm: Double,
        workingHours: Double,
        costPerKm: Double,
        platformMap: Map<String, Double>,
        expenseMap: Map<String, Double>,
        userProfile: UserProfile? = null,
        bikeProfile: BikeProfile? = null
    ): PdfDocument {
        val pdfDocument = PdfDocument()

        val primaryGreen = Color.rgb(16, 124, 65)      // Emerald Green
        val darkGreen = Color.rgb(22, 101, 52)         // Deep Forest Green
        val charcoalHeader = Color.rgb(30, 41, 59)     // Slate 800
        val subtextColor = Color.rgb(71, 85, 105)      // Slate 600
        val lightSlate = Color.rgb(100, 116, 139)      // Slate 500
        val borderColor = Color.rgb(226, 232, 240)     // Slate 200

        val titlePaint = Paint().apply {
            textSize = 19f
            isFakeBoldText = true
            color = primaryGreen
        }

        val unionPaint = Paint().apply {
            textSize = 11.5f
            isFakeBoldText = true
            color = darkGreen
        }

        val devPaint = Paint().apply {
            textSize = 10f
            isFakeBoldText = true
            color = subtextColor
        }

        val subtitlePaint = Paint().apply {
            textSize = 9.5f
            color = lightSlate
        }

        val headerPaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = charcoalHeader
        }

        val sectionBadgePaint = Paint().apply {
            textSize = 12f
            isFakeBoldText = true
            color = primaryGreen
        }

        val textPaint = Paint().apply {
            textSize = 11f
            color = Color.rgb(15, 23, 42)
        }

        val boldTextPaint = Paint().apply {
            textSize = 11f
            isFakeBoldText = true
            color = Color.rgb(15, 23, 42)
        }

        val linePaint = Paint().apply {
            color = borderColor
            strokeWidth = 1f
        }

        val boxPaint = Paint().apply {
            style = Paint.Style.STROKE
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }

        val boxBgPaint = Paint().apply {
            style = Paint.Style.FILL
            color = Color.rgb(248, 250, 252)
        }

        val placeholderPaint = Paint().apply {
            textSize = 8.5f
            color = Color.rgb(148, 163, 184)
            isFakeBoldText = false
        }

        val notePaint = Paint().apply {
            textSize = 8f
            color = Color.rgb(100, 116, 139)
        }

        val accentPaint = Paint().apply {
            style = Paint.Style.FILL
            color = primaryGreen
        }

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        var y = 38f

        fun checkPageBreak(requiredHeight: Float) {
            if (y + requiredHeight > 790f) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                y = 38f
                // Continuation Header
                canvas.drawText("GigMate Business Analytics & Reports", 36f, y, subtitlePaint)
                canvas.drawText("Page $pageNumber", 520f, y, subtitlePaint)
                y += 12f
                canvas.drawLine(36f, y, 559f, y, linePaint)
                y += 20f
            }
        }

        // ================= PAGE 1 HEADER =================
        // Title
        canvas.drawText(REPORT_TITLE, 36f, y, titlePaint)
        y += 18f

        // Powered by – ALL ODISHA GIG WORKERS UNION
        canvas.drawText(POWERED_BY_AOGWU, 36f, y, unionPaint)
        y += 15f

        // Developed by – Er.Samuel ❤️
        canvas.drawText(DEVELOPED_BY, 36f, y, devPaint)
        y += 16f

        // Subtitle metadata
        val dateStr = SimpleDateFormat("dd MMMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
        canvas.drawText("Filter: $filterName | Generated: $dateStr | Offline SQLite Ledger", 36f, y, subtitlePaint)
        y += 14f

        // Divider
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 18f

        // ================= RIDER & VEHICLE DETAILS =================
        checkPageBreak(110f)
        val riderInfo = resolveRiderReportInfo(userProfile, bikeProfile, filterName)

        val riderCardTop = y
        val riderCardHeight = 98f
        val riderCardRect = RectF(36f, riderCardTop, 559f, riderCardTop + riderCardHeight)

        // Draw soft card background & border
        canvas.drawRoundRect(riderCardRect, 8f, 8f, boxBgPaint)
        canvas.drawRoundRect(riderCardRect, 8f, 8f, boxPaint)

        // Left accent bar
        val riderAccentBar = RectF(36f, riderCardTop, 41f, riderCardTop + riderCardHeight)
        canvas.drawRoundRect(riderAccentBar, 4f, 4f, accentPaint)

        var ry = riderCardTop + 16f
        canvas.drawText(SECTION_RIDER_DETAILS, 50f, ry, sectionBadgePaint)
        ry += 16f

        // Row 1: Rider Name | Registration Number
        canvas.drawText("Rider Name:", 50f, ry, textPaint)
        canvas.drawText(riderInfo.riderName, 135f, ry, boldTextPaint)

        canvas.drawText("Reg Number:", 295f, ry, textPaint)
        canvas.drawText(riderInfo.registrationNumber, 385f, ry, boldTextPaint)
        ry += 15f

        // Row 2: Contact | Blood Group
        canvas.drawText("Contact:", 50f, ry, textPaint)
        canvas.drawText(riderInfo.contactNumber, 135f, ry, boldTextPaint)

        canvas.drawText("Blood Group:", 295f, ry, textPaint)
        canvas.drawText(riderInfo.bloodGroup, 385f, ry, boldTextPaint)
        ry += 15f

        // Row 3: Vehicle Type | Make / Model
        canvas.drawText("Vehicle Type:", 50f, ry, textPaint)
        canvas.drawText(riderInfo.vehicleType, 135f, ry, boldTextPaint)

        canvas.drawText("Make / Model:", 295f, ry, textPaint)
        val makeModelDisplay = if (riderInfo.makeModel.length > 22) riderInfo.makeModel.take(20) + "…" else riderInfo.makeModel
        canvas.drawText(makeModelDisplay, 385f, ry, boldTextPaint)
        ry += 15f

        // Row 4: Report Period | Generated Date & Time
        canvas.drawText("Report Period:", 50f, ry, textPaint)
        canvas.drawText(riderInfo.reportPeriod, 135f, ry, boldTextPaint)

        canvas.drawText("Generated On:", 295f, ry, textPaint)
        canvas.drawText(riderInfo.generatedDateTime, 385f, ry, boldTextPaint)

        y = riderCardTop + riderCardHeight + 16f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 20f

        // ================= 1. BUSINESS OVERVIEW =================
        checkPageBreak(180f)
        canvas.drawText("1. BUSINESS OVERVIEW", 36f, y, headerPaint)
        y += 18f

        canvas.drawText("Total Revenue:", 36f, y, textPaint)
        canvas.drawText("₹${String.format("%,.2f", revenue)}", 200f, y, boldTextPaint)
        y += 16f

        canvas.drawText("Total Expenses:", 36f, y, textPaint)
        canvas.drawText("₹${String.format("%,.2f", expenses)}", 200f, y, boldTextPaint)
        y += 16f

        canvas.drawText("Total Fuel Cost:", 36f, y, textPaint)
        canvas.drawText("₹${String.format("%,.2f", fuelCost)}", 200f, y, boldTextPaint)
        y += 16f

        canvas.drawText("Net Profit:", 36f, y, textPaint)
        canvas.drawText("₹${String.format("%,.2f", profit)}", 200f, y, boldTextPaint)
        y += 16f

        canvas.drawText("Distance Travelled:", 36f, y, textPaint)
        canvas.drawText("${String.format("%.1f", distanceKm)} KM", 200f, y, boldTextPaint)
        y += 16f

        canvas.drawText("Working Hours:", 36f, y, textPaint)
        canvas.drawText("${String.format("%.1f", workingHours)} hrs", 200f, y, boldTextPaint)
        y += 16f

        val profitPerKm = if (distanceKm > 0) profit / distanceKm else 0.0
        canvas.drawText("Profit / KM:", 36f, y, textPaint)
        canvas.drawText("₹${String.format("%.2f", profitPerKm)}/km", 200f, y, boldTextPaint)
        y += 16f

        canvas.drawText("Operating Cost / KM:", 36f, y, textPaint)
        canvas.drawText("₹${String.format("%.2f", costPerKm)}/km", 200f, y, boldTextPaint)
        y += 20f

        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 20f

        // ================= 2. PLATFORM REVENUE BREAKDOWN =================
        checkPageBreak(50f)
        canvas.drawText("2. PLATFORM REVENUE BREAKDOWN", 36f, y, headerPaint)
        y += 18f

        val filteredPlatforms = platformMap.filter { it.value > 0 }
        if (filteredPlatforms.isEmpty()) {
            canvas.drawText("No platform earnings recorded for this period.", 36f, y, subtitlePaint)
            y += 16f
        } else {
            filteredPlatforms.forEach { (platform, amount) ->
                checkPageBreak(18f)
                val pct = if (revenue > 0) (amount / revenue * 100) else 0.0
                canvas.drawText("$platform:", 36f, y, textPaint)
                canvas.drawText("₹${String.format("%,.2f", amount)} (${String.format("%.1f", pct)}%)", 200f, y, boldTextPaint)
                y += 16f
            }
        }

        y += 8f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 20f

        // ================= 3. EXPENSE CATEGORY BREAKDOWN =================
        checkPageBreak(50f)
        canvas.drawText("3. EXPENSE CATEGORY BREAKDOWN", 36f, y, headerPaint)
        y += 18f

        val filteredExpenses = expenseMap.filter { it.value > 0 }
        if (filteredExpenses.isEmpty()) {
            canvas.drawText("No expense entries recorded for this period.", 36f, y, subtitlePaint)
            y += 16f
        } else {
            filteredExpenses.forEach { (cat, amount) ->
                checkPageBreak(18f)
                val pct = if (expenses > 0) (amount / expenses * 100) else 0.0
                canvas.drawText("$cat:", 36f, y, textPaint)
                canvas.drawText("₹${String.format("%,.2f", amount)} (${String.format("%.1f", pct)}%)", 200f, y, boldTextPaint)
                y += 16f
            }
        }

        y += 8f
        canvas.drawLine(36f, y, 559f, y, linePaint)
        y += 20f

        // ================= 4. CHAIRMAN VERIFICATION FOOTER =================
        val footerRequiredHeight = 175f

        // Check if footer fits on current page; if not, break to new page
        if (y + footerRequiredHeight > 790f) {
            pdfDocument.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            y = 40f
            canvas.drawText("GigMate Business Analytics & Reports — Verification", 36f, y, subtitlePaint)
            canvas.drawText("Page $pageNumber", 520f, y, subtitlePaint)
            y += 12f
            canvas.drawLine(36f, y, 559f, y, linePaint)
            y += 25f
        } else {
            // Position comfortably towards the bottom if plenty of space is available on single page
            if (pageNumber == 1 && y < 580f) {
                y = maxOf(y + 20f, 580f)
            }
        }

        // Verification Card / Section
        val cardTop = y
        val cardHeight = 160f
        val cardRect = RectF(36f, cardTop, 559f, cardTop + cardHeight)

        // Draw soft background and border for the verification section
        canvas.drawRoundRect(cardRect, 10f, 10f, boxBgPaint)
        canvas.drawRoundRect(cardRect, 10f, 10f, boxPaint)

        // Left accent bar (green)
        val accentBar = RectF(36f, cardTop, 42f, cardTop + cardHeight)
        canvas.drawRoundRect(accentBar, 4f, 4f, accentPaint)

        var vy = cardTop + 22f
        canvas.drawText(VERIFICATION_HEADING, 54f, vy, sectionBadgePaint)
        vy += 16f

        canvas.drawText(VERIFICATION_SUBTITLE, 54f, vy, subtitlePaint)
        vy += 18f

        val chairmanNamePaint = Paint().apply {
            textSize = 13f
            isFakeBoldText = true
            color = Color.rgb(15, 23, 42)
        }
        canvas.drawText(CHAIRMAN_NAME, 54f, vy, chairmanNamePaint)
        vy += 16f

        canvas.drawText(CHAIRMAN_DESIGNATION, 54f, vy, unionPaint)
        vy += 18f

        // Authorized Signature / Digital Seal Placeholder box
        val sigBoxWidth = 260f
        val sigBoxHeight = 44f
        val sigBox = RectF(54f, vy, 54f + sigBoxWidth, vy + sigBoxHeight)

        val sigBoxBorder = Paint().apply {
            style = Paint.Style.STROKE
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
            pathEffect = DashPathEffect(floatArrayOf(5f, 3f), 0f)
        }
        val sigBoxFill = Paint().apply {
            style = Paint.Style.FILL
            color = Color.rgb(255, 255, 255)
        }
        canvas.drawRoundRect(sigBox, 6f, 6f, sigBoxFill)
        canvas.drawRoundRect(sigBox, 6f, 6f, sigBoxBorder)

        canvas.drawText(
            SIGNATURE_PLACEHOLDER,
            66f,
            vy + 26f,
            placeholderPaint
        )

        // Notice text below signature box
        val noticeY = vy + sigBoxHeight + 14f
        canvas.drawText(
            VERIFICATION_NOTE,
            54f,
            noticeY,
            notePaint
        )

        pdfDocument.finishPage(page)
        return pdfDocument
    }

    // 2. GENERATE & SHARE EXCEL (.CSV) REPORT
    fun exportCsvReport(
        context: Context,
        transactions: List<TransactionRecord>,
        dutySessions: List<DutySession>
    ) {
        try {
            val sb = StringBuilder()
            sb.append("=== TRANSACTIONS LEDGER ===\n")
            sb.append("ID,Date,Type,Category,Platform,Amount (INR),PaymentMethod,RideID,Odometer,Notes\n")

            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())

            transactions.forEach { t ->
                val dateStr = sdf.format(Date(t.timestamp))
                sb.append("${t.id},\"$dateStr\",${t.type},\"${t.category}\",\"${t.platform}\",${t.amount},\"${t.paymentMethod}\",\"${t.rideId}\",${t.odometer},\"${t.notes.replace("\"", "'")}\"\n")
            }

            sb.append("\n=== SHIFT DUTY SESSIONS ===\n")
            sb.append("ID,ShiftName,Bike,StartKm,EndKm,DistanceKm,StartTime,EndTime,Status\n")

            dutySessions.forEach { d ->
                val startStr = sdf.format(Date(d.startTime))
                val endStr = d.endTime?.let { sdf.format(Date(it)) } ?: "Active"
                sb.append("${d.id},\"${d.shiftName}\",\"${d.selectedBike}\",${d.startKm},${d.endKm ?: d.startKm},${d.distanceKm},\"$startStr\",\"$endStr\",\"${d.status}\"\n")
            }

            val file = File(context.cacheDir, "GigMate_Ledger_${System.currentTimeMillis()}.csv")
            file.writeText(sb.toString())

            shareFile(context, file, "text/csv", "GigMate Excel CSV Export")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // 3. GENERATE & SHARE SQLITE BACKUP (.JSON)
    fun exportJsonBackup(
        context: Context,
        transactions: List<TransactionRecord>,
        dutySessions: List<DutySession>,
        bikes: List<BikeProfile>,
        maintenance: List<MaintenanceRecord>,
        userProfile: UserProfile
    ) {
        try {
            val root = JSONObject()
            root.put("app", "GigMate")
            root.put("exportTime", System.currentTimeMillis())
            root.put("version", 11)

            // User Profile
            val userObj = JSONObject().apply {
                put("name", userProfile.name)
                put("vehicleName", userProfile.vehicleName)
                put("vehicleNumber", userProfile.vehicleNumber)
                put("dailyGoal", userProfile.dailyGoal)
            }
            root.put("userProfile", userObj)

            // Transactions
            val txArray = JSONArray()
            transactions.forEach { t ->
                txArray.put(JSONObject().apply {
                    put("id", t.id)
                    put("type", t.type)
                    put("amount", t.amount)
                    put("category", t.category)
                    put("platform", t.platform)
                    put("paymentMethod", t.paymentMethod)
                    put("rideId", t.rideId)
                    put("timestamp", t.timestamp)
                    put("notes", t.notes)
                    put("odometer", t.odometer)
                })
            }
            root.put("transactions", txArray)

            // Duty Sessions
            val dutyArray = JSONArray()
            dutySessions.forEach { d ->
                dutyArray.put(JSONObject().apply {
                    put("id", d.id)
                    put("shiftName", d.shiftName)
                    put("selectedBike", d.selectedBike)
                    put("startKm", d.startKm)
                    put("endKm", d.endKm ?: d.startKm)
                    put("distanceKm", d.distanceKm)
                    put("startTime", d.startTime)
                    put("endTime", d.endTime ?: 0L)
                    put("status", d.status)
                    put("targetEarning", d.targetEarning)
                })
            }
            root.put("dutySessions", dutyArray)

            // Bikes
            val bikeArray = JSONArray()
            bikes.forEach { b ->
                bikeArray.put(JSONObject().apply {
                    put("id", b.id)
                    put("bikeName", b.bikeName)
                    put("brand", b.brand)
                    put("registrationNumber", b.registrationNumber)
                    put("fuelType", b.fuelType)
                    put("averageMileage", b.averageMileage)
                    put("currentFuelPrice", b.currentFuelPrice)
                    put("isDefault", b.isDefault)
                })
            }
            root.put("bikes", bikeArray)

            val file = File(context.cacheDir, "GigMate_SQLite_Backup_${System.currentTimeMillis()}.json")
            file.writeText(root.toString(2))

            shareFile(context, file, "application/json", "GigMate SQLite Backup (.json)")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, title)
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
