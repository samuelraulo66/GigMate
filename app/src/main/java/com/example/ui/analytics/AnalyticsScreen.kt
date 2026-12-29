package com.example.ui.analytics

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BikeProfile
import com.example.data.DutySession
import com.example.data.MaintenanceRecord
import com.example.data.TransactionRecord
import com.example.data.UserProfile
import com.example.ui.earnings.platformIcon
import com.example.ui.home.HomeViewModel
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.RevenueBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ReportFilterPeriod(val label: String) {
    TODAY("Today"),
    YESTERDAY("Yesterday"),
    LAST_7_DAYS("Last 7 Days"),
    LAST_30_DAYS("Last 30 Days"),
    THIS_MONTH("This Month"),
    LAST_MONTH("Last Month"),
    THIS_YEAR("This Year"),
    CUSTOM("Custom Range")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AnalyticsScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allDutySessions by viewModel.allDutySessions.collectAsStateWithLifecycle()
    val allBikes by viewModel.allBikes.collectAsStateWithLifecycle()
    val defaultBike by viewModel.defaultBike.collectAsStateWithLifecycle()
    val allMaintenance by viewModel.allMaintenance.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    // 1. REPORT DATE FILTERS STATE
    val todaySdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val monthStartSdf = remember { SimpleDateFormat("yyyy-MM-01", Locale.getDefault()) }
    var selectedFilterPeriod by remember { mutableStateOf(ReportFilterPeriod.LAST_30_DAYS) }
    var showCustomDateDialog by remember { mutableStateOf(false) }
    var customStartDateText by remember { mutableStateOf(monthStartSdf.format(Date())) }
    var customEndDateText by remember { mutableStateOf(todaySdf.format(Date())) }
    var customStartMs by remember { mutableStateOf(0L) }
    var customEndMs by remember { mutableStateOf(System.currentTimeMillis()) }

    // Search and Ledger Filters
    var searchQuery by remember { mutableStateOf("") }
    var selectedBikeFilter by remember { mutableStateOf("All Vehicles") }
    var selectedPlatformFilter by remember { mutableStateOf("All Platforms") }
    var selectedCategoryFilter by remember { mutableStateOf("All Categories") }

    var showExportMenu by remember { mutableStateOf(false) }

    // Helper functions for date matching
    val now = Calendar.getInstance()

    fun isSameDay(t1: Long, t2: Long): Boolean {
        val c1 = Calendar.getInstance().apply { timeInMillis = t1 }
        val c2 = Calendar.getInstance().apply { timeInMillis = t2 }
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR) &&
                c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR)
    }

    fun isYesterday(t: Long): Boolean {
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return isSameDay(t, yesterday.timeInMillis)
    }

    fun isWithinLastDays(t: Long, days: Int): Boolean {
        val start = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -days)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis
        return t >= start
    }

    fun isThisMonth(t: Long): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = t }
        return c.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                c.get(Calendar.MONTH) == now.get(Calendar.MONTH)
    }

    fun isLastMonth(t: Long): Boolean {
        val lastMonth = Calendar.getInstance().apply {
            add(Calendar.MONTH, -1)
        }
        val c = Calendar.getInstance().apply { timeInMillis = t }
        return c.get(Calendar.YEAR) == lastMonth.get(Calendar.YEAR) &&
                c.get(Calendar.MONTH) == lastMonth.get(Calendar.MONTH)
    }

    fun isThisYear(t: Long): Boolean {
        val c = Calendar.getInstance().apply { timeInMillis = t }
        return c.get(Calendar.YEAR) == now.get(Calendar.YEAR)
    }

    fun isTimestampInFilter(t: Long): Boolean {
        return when (selectedFilterPeriod) {
            ReportFilterPeriod.TODAY -> isSameDay(t, now.timeInMillis)
            ReportFilterPeriod.YESTERDAY -> isYesterday(t)
            ReportFilterPeriod.LAST_7_DAYS -> isWithinLastDays(t, 7)
            ReportFilterPeriod.LAST_30_DAYS -> isWithinLastDays(t, 30)
            ReportFilterPeriod.THIS_MONTH -> isThisMonth(t)
            ReportFilterPeriod.LAST_MONTH -> isLastMonth(t)
            ReportFilterPeriod.THIS_YEAR -> isThisYear(t)
            ReportFilterPeriod.CUSTOM -> t in customStartMs..customEndMs
        }
    }

    // FILTERED REQUISITE COLLECTIONS
    val filteredTransactions = remember(allTransactions, selectedFilterPeriod, customStartMs, customEndMs) {
        allTransactions.filter { isTimestampInFilter(it.timestamp) }
    }

    val filteredDuties = remember(allDutySessions, selectedFilterPeriod, customStartMs, customEndMs) {
        allDutySessions.filter { isTimestampInFilter(it.startTime) }
    }

    val filteredMaintenance = remember(allMaintenance, selectedFilterPeriod, customStartMs, customEndMs) {
        allMaintenance.filter { isTimestampInFilter(it.dateTimestamp) }
    }

    // 2. BUSINESS OVERVIEW CALCULATIONS
    val totalRevenue = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == "EARNING" }.sumOf { it.amount }
    }

    val totalFuelExpenses = remember(filteredTransactions) {
        filteredTransactions.filter { it.type == "FUEL" }.sumOf { it.amount }
    }

    val totalOtherExpenses = remember(filteredTransactions, filteredMaintenance) {
        val txExp = filteredTransactions.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        val mainExp = filteredMaintenance.sumOf { it.cost }
        txExp + mainExp
    }

    val totalExpenses = totalFuelExpenses + totalOtherExpenses
    val netProfit = totalRevenue - totalExpenses

    val totalDistanceKm = remember(filteredDuties) {
        filteredDuties.sumOf { it.distanceKm }
    }

    val totalWorkingHours = remember(filteredDuties) {
        filteredDuties.sumOf { session ->
            val endTime = session.endTime ?: System.currentTimeMillis()
            ((endTime - session.startTime) / 1000.0) / 3600.0
        }
    }

    val operatingCostPerKm = if (totalDistanceKm > 0) totalExpenses / totalDistanceKm else 0.0

    val profitMarginPct = if (totalRevenue > 0) ((netProfit / totalRevenue) * 100).coerceAtLeast(0.0) else 0.0
    val dailyGoal = userProfile.dailyGoal
    val targetAchievementPct = if (dailyGoal > 0) ((totalRevenue / dailyGoal) * 100) else 0.0

    // 3. PLATFORM PERFORMANCE BREAKDOWN
    val platformList = listOf("Uber", "Rapido", "Ola", "Swiggy", "Zomato", "Blinkit", "Porter", "Amazon", "Flipkart", "Other")

    val platformPerformanceMap = remember(filteredTransactions) {
        val earnings = filteredTransactions.filter { it.type == "EARNING" }
        platformList.associateWith { platform ->
            val platformEarn = earnings.filter {
                it.platform.equals(platform, ignoreCase = true) || (platform == "Other" && !platformList.contains(it.platform))
            }
            val rev = platformEarn.sumOf { it.amount }
            val count = platformEarn.size
            val pct = if (totalRevenue > 0) (rev / totalRevenue * 100) else 0.0
            PlatformPerformanceData(
                platformName = platform,
                revenue = rev,
                profit = rev, // Net direct platform revenue
                entryCount = count,
                percentageContribution = pct
            )
        }
    }

    val bestPlatformName = remember(platformPerformanceMap) {
        platformPerformanceMap.values.filter { it.revenue > 0 }.maxByOrNull { it.revenue }?.platformName
    }

    // 4. VEHICLE PERFORMANCE BREAKDOWN
    val vehiclePerformanceList = remember(allBikes, filteredDuties, filteredTransactions) {
        allBikes.map { bike ->
            val bikeKey = bike.bikeName
            val bikeReg = bike.registrationNumber

            val bikeDuties = filteredDuties.filter {
                it.selectedBike.contains(bikeKey, ignoreCase = true) || it.selectedBike.contains(bikeReg, ignoreCase = true)
            }
            val bikeDist = bikeDuties.sumOf { it.distanceKm }

            val bikeTx = filteredTransactions.filter {
                it.notes.contains(bikeKey, ignoreCase = true) || it.notes.contains(bikeReg, ignoreCase = true) ||
                        it.category.contains(bikeKey, ignoreCase = true)
            }
            val bikeRev = bikeTx.filter { it.type == "EARNING" }.sumOf { it.amount }
            val bikeFuel = bikeTx.filter { it.type == "FUEL" }.sumOf { it.amount }
            val bikeOtherExp = bikeTx.filter { it.type == "EXPENSE" }.sumOf { it.amount }

            val bikeTotalFuelEst = if (bikeFuel > 0) bikeFuel else {
                if (bike.averageMileage > 0) (bikeDist / bike.averageMileage) * bike.currentFuelPrice else 0.0
            }

            val bikeTotalExp = bikeTotalFuelEst + bikeOtherExp
            val bikeNetProf = bikeRev - bikeTotalExp

            VehiclePerformanceData(
                bikeName = bike.bikeName,
                regNumber = bike.registrationNumber,
                fuelType = bike.fuelType,
                distanceKm = bikeDist,
                revenue = bikeRev,
                fuelCost = bikeTotalFuelEst,
                expenses = bikeTotalExp,
                netProfit = bikeNetProf
            )
        }
    }

    val bestVehicleName = remember(vehiclePerformanceList) {
        vehiclePerformanceList.filter { it.revenue > 0 || it.distanceKm > 0 }.maxByOrNull { it.netProfit }?.bikeName
    }

    // 5. EXPENSE BREAKDOWN GROUPING
    val expenseCategories = listOf(
        "Fuel", "Food", "Tea", "Parking", "Maintenance",
        "Bike Service", "Insurance", "EMI", "Accessories", "Other"
    )

    val expenseBreakdownMap = remember(filteredTransactions, filteredMaintenance) {
        val expTx = filteredTransactions.filter { it.type == "EXPENSE" || it.type == "FUEL" }
        expenseCategories.associateWith { category ->
            when (category) {
                "Fuel" -> totalFuelExpenses
                "Maintenance" -> expTx.filter { it.category.equals("Maintenance", ignoreCase = true) }.sumOf { it.amount } + filteredMaintenance.sumOf { it.cost }
                else -> expTx.filter { it.category.equals(category, ignoreCase = true) }.sumOf { it.amount }
            }
        }
    }

    // 6. SMART CHARTS DATA POINTS GENERATION
    val dailyProfitChartPoints = remember(filteredTransactions) {
        val map = mutableMapOf<String, Double>()
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        for (t in filteredTransactions) {
            val dayKey = sdf.format(Date(t.timestamp))
            val current = map[dayKey] ?: 0.0
            val delta = if (t.type == "EARNING") t.amount else -t.amount
            map[dayKey] = current + delta
        }
        map.entries.toList().takeLast(7).map { entry -> ChartPoint(entry.key, entry.value) }
    }

    val weeklyProfitChartPoints = remember(filteredTransactions) {
        val map = mutableMapOf<String, Double>()
        for (t in filteredTransactions) {
            val cal = Calendar.getInstance().apply { timeInMillis = t.timestamp }
            val weekKey = "W${cal.get(Calendar.WEEK_OF_YEAR)}"
            val current = map[weekKey] ?: 0.0
            val delta = if (t.type == "EARNING") t.amount else -t.amount
            map[weekKey] = current + delta
        }
        map.entries.toList().takeLast(6).map { entry -> ChartPoint(entry.key, entry.value) }
    }

    val monthlyProfitChartPoints = remember(filteredTransactions) {
        val map = mutableMapOf<String, Double>()
        val sdf = SimpleDateFormat("MMM", Locale.getDefault())
        for (t in filteredTransactions) {
            val monthKey = sdf.format(Date(t.timestamp))
            val current = map[monthKey] ?: 0.0
            val delta = if (t.type == "EARNING") t.amount else -t.amount
            map[monthKey] = current + delta
        }
        map.entries.toList().takeLast(6).map { entry -> ChartPoint(entry.key, entry.value) }
    }

    val revenueVsExpenseChartPoints = remember(filteredTransactions) {
        val revMap = mutableMapOf<String, Double>()
        val expMap = mutableMapOf<String, Double>()
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())

        for (t in filteredTransactions) {
            val dayKey = sdf.format(Date(t.timestamp))
            if (t.type == "EARNING") {
                revMap[dayKey] = (revMap[dayKey] ?: 0.0) + t.amount
            } else {
                expMap[dayKey] = (expMap[dayKey] ?: 0.0) + t.amount
            }
        }

        val allKeys = (revMap.keys + expMap.keys).distinct().takeLast(7)
        allKeys.map { key ->
            ChartPoint(key, revMap[key] ?: 0.0, expMap[key] ?: 0.0)
        }
    }

    val platformChartPoints = remember(platformPerformanceMap) {
        platformPerformanceMap.values.filter { it.revenue > 0 }.map { ChartPoint(it.platformName, it.revenue) }
    }

    val expenseChartPoints = remember(expenseBreakdownMap) {
        expenseBreakdownMap.filter { it.value > 0 }.map { ChartPoint(it.key, it.value) }
    }

    val distanceChartPoints = remember(filteredDuties) {
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        val map = mutableMapOf<String, Double>()
        for (d in filteredDuties) {
            val dayKey = sdf.format(Date(d.startTime))
            map[dayKey] = (map[dayKey] ?: 0.0) + d.distanceKm
        }
        map.entries.toList().takeLast(7).map { entry -> ChartPoint(entry.key, entry.value) }
    }

    val hoursChartPoints = remember(filteredDuties) {
        val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
        val map = mutableMapOf<String, Double>()
        for (d in filteredDuties) {
            val dayKey = sdf.format(Date(d.startTime))
            val hrs = ((d.endTime ?: System.currentTimeMillis()) - d.startTime) / 3600000.0
            map[dayKey] = (map[dayKey] ?: 0.0) + hrs
        }
        map.entries.toList().takeLast(7).map { entry -> ChartPoint(entry.key, entry.value) }
    }

    // 7. PERFORMANCE RECORDS
    val highestRevenueRecord = remember(allTransactions) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val revByDay = allTransactions.filter { it.type == "EARNING" }.groupBy { sdf.format(Date(it.timestamp)) }
        val topDay = revByDay.maxByOrNull { entry -> entry.value.sumOf { it.amount } }
        topDay?.let { PerformanceRecordItem("Highest Revenue Day 🏆", it.key, "₹${it.value.sumOf { t -> t.amount }.toInt()}") }
    }

    val highestProfitRecord = remember(allTransactions) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val profByDay = allTransactions.groupBy { sdf.format(Date(it.timestamp)) }
        val topDay = profByDay.maxByOrNull { entry ->
            val rev = entry.value.filter { it.type == "EARNING" }.sumOf { it.amount }
            val exp = entry.value.filter { it.type != "EARNING" }.sumOf { it.amount }
            rev - exp
        }
        topDay?.let {
            val rev = it.value.filter { t -> t.type == "EARNING" }.sumOf { t -> t.amount }
            val exp = it.value.filter { t -> t.type != "EARNING" }.sumOf { t -> t.amount }
            PerformanceRecordItem("Highest Profit Day 💰", it.key, "₹${(rev - exp).toInt()}")
        }
    }

    val longestDutyRecord = remember(allDutySessions) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val topDuty = allDutySessions.maxByOrNull { d -> ((d.endTime ?: System.currentTimeMillis()) - d.startTime) }
        topDuty?.let {
            val hrs = ((it.endTime ?: System.currentTimeMillis()) - it.startTime) / 3600000.0
            PerformanceRecordItem("Longest Duty Shift 🕒", sdf.format(Date(it.startTime)), "${String.format("%.1f", hrs)} hrs")
        }
    }

    val longestDistanceRecord = remember(allDutySessions) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val topDuty = allDutySessions.maxByOrNull { it.distanceKm }
        topDuty?.let {
            PerformanceRecordItem("Longest Distance Shift 🛣️", sdf.format(Date(it.startTime)), "${String.format("%.1f", it.distanceKm)} KM")
        }
    }

    val lowestExpenseRecord = remember(allTransactions) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val expDays = allTransactions.filter { it.type != "EARNING" }.groupBy { sdf.format(Date(it.timestamp)) }
        val lowDay = expDays.minByOrNull { entry -> entry.value.sumOf { it.amount } }
        lowDay?.let { PerformanceRecordItem("Lowest Expense Day 🟢", it.key, "₹${it.value.sumOf { t -> t.amount }.toInt()}") }
    }

    // 8. SEARCH & LEDGER FILTERING
    val searchedLedgerItems = remember(
        filteredTransactions,
        searchQuery,
        selectedBikeFilter,
        selectedPlatformFilter,
        selectedCategoryFilter
    ) {
        filteredTransactions.filter { item ->
            val matchesBike = if (selectedBikeFilter == "All Vehicles") true else item.notes.contains(selectedBikeFilter, ignoreCase = true) || item.category.contains(selectedBikeFilter, ignoreCase = true)
            val matchesPlatform = if (selectedPlatformFilter == "All Platforms") true else item.platform.equals(selectedPlatformFilter, ignoreCase = true)
            val matchesCategory = if (selectedCategoryFilter == "All Categories") true else item.category.equals(selectedCategoryFilter, ignoreCase = true) || item.type.equals(selectedCategoryFilter, ignoreCase = true)

            val matchesQuery = if (searchQuery.isBlank()) true else {
                val q = searchQuery.trim().lowercase()
                item.platform.lowercase().contains(q) ||
                        item.category.lowercase().contains(q) ||
                        item.notes.lowercase().contains(q) ||
                        item.amount.toString().contains(q) ||
                        item.rideId.lowercase().contains(q)
            }

            matchesBike && matchesPlatform && matchesCategory && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TOP HEADER & EXPORT ACTIONS
        item {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "REPORTS & BUSINESS INTELLIGENCE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "100% Offline SQLite Financial Analytics",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Box {
                    Button(
                        onClick = { showExportMenu = true },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    DropdownMenu(
                        expanded = showExportMenu,
                        onDismissRequest = { showExportMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("📄 Export PDF Report") },
                            onClick = {
                                showExportMenu = false
                                val activeBike = if (selectedBikeFilter != "All Vehicles") {
                                    allBikes.find {
                                        it.bikeName.equals(selectedBikeFilter, ignoreCase = true) ||
                                                "${it.bikeName} (${it.registrationNumber})".equals(selectedBikeFilter, ignoreCase = true)
                                    } ?: defaultBike ?: allBikes.firstOrNull()
                                } else {
                                    defaultBike ?: allBikes.firstOrNull()
                                }

                                AnalyticsExportUtils.exportPdfReport(
                                    context = context,
                                    filterName = selectedFilterPeriod.label,
                                    revenue = totalRevenue,
                                    expenses = totalExpenses,
                                    fuelCost = totalFuelExpenses,
                                    profit = netProfit,
                                    distanceKm = totalDistanceKm,
                                    workingHours = totalWorkingHours,
                                    costPerKm = operatingCostPerKm,
                                    platformMap = platformPerformanceMap.mapValues { it.value.revenue },
                                    expenseMap = expenseBreakdownMap,
                                    userProfile = userProfile,
                                    bikeProfile = activeBike
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("📊 Export Excel (.csv)") },
                            onClick = {
                                showExportMenu = false
                                AnalyticsExportUtils.exportCsvReport(context, allTransactions, allDutySessions)
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("💾 Export SQLite Backup (.json)") },
                            onClick = {
                                showExportMenu = false
                                AnalyticsExportUtils.exportJsonBackup(context, allTransactions, allDutySessions, allBikes, allMaintenance, userProfile)
                            }
                        )
                    }
                }
            }
        }

        // 1. FILTER BAR
        item {
            Column {
                Text(
                    text = "🗓️ FILTER PERIOD",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ReportFilterPeriod.values()) { filter ->
                        val isSelected = filter == selectedFilterPeriod
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (filter == ReportFilterPeriod.CUSTOM) {
                                    showCustomDateDialog = true
                                } else {
                                    selectedFilterPeriod = filter
                                }
                            },
                            label = { Text(filter.label, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldGreenPrimary.copy(alpha = 0.2f),
                                selectedLabelColor = EmeraldGreenDark
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // 10. EMPTY STATE CHECK
        if (filteredTransactions.isEmpty() && filteredDuties.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(EmeraldGreenPrimary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Default.Assessment, contentDescription = null, tint = EmeraldGreenPrimary, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No Reports Available Yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Start a duty shift, log rides, or add expenses for ${selectedFilterPeriod.label} to generate reports.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                    }
                }
            }
        } else {
            // 2. BUSINESS OVERVIEW CARDS
            item {
                BusinessOverviewGrid(
                    revenue = totalRevenue,
                    expenses = totalExpenses,
                    fuelCost = totalFuelExpenses,
                    profit = netProfit,
                    distanceKm = totalDistanceKm,
                    workingHours = totalWorkingHours,
                    costPerKm = operatingCostPerKm,
                    profitMarginPct = profitMarginPct,
                    targetAchievedPct = targetAchievementPct
                )
            }

            // 3. PLATFORM PERFORMANCE CARD
            item {
                PlatformPerformanceCard(
                    platformMap = platformPerformanceMap,
                    bestPlatform = bestPlatformName
                )
            }

            // 4. VEHICLE PERFORMANCE CARD
            item {
                VehiclePerformanceCard(
                    vehicles = vehiclePerformanceList,
                    bestVehicle = bestVehicleName
                )
            }

            // 5. EXPENSE BREAKDOWN CARD
            item {
                ExpenseBreakdownCard(
                    expenseMap = expenseBreakdownMap,
                    totalExpenses = totalExpenses
                )
            }

            // 6. SMART CHARTS CARD
            item {
                SmartChartsCard(
                    dailyProfitPoints = dailyProfitChartPoints,
                    weeklyProfitPoints = weeklyProfitChartPoints,
                    monthlyProfitPoints = monthlyProfitChartPoints,
                    revenueVsExpensePoints = revenueVsExpenseChartPoints,
                    platformPoints = platformChartPoints,
                    expensePoints = expenseChartPoints,
                    distancePoints = distanceChartPoints,
                    hoursPoints = hoursChartPoints
                )
            }

            // 7. PERFORMANCE RECORDS CARD
            item {
                PerformanceRecordsCard(
                    records = listOfNotNull(
                        highestRevenueRecord,
                        highestProfitRecord,
                        longestDutyRecord,
                        longestDistanceRecord,
                        lowestExpenseRecord
                    )
                )
            }

            // 8. SEARCH & LEDGER LIST
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🔍 SEARCH & FILTER LEDGER",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search date, vehicle, platform, or category...") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldGreenPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            items(searchedLedgerItems.take(20), key = { it.id }) { item ->
                AnalyticsLedgerRow(item = item)
            }
        }

        item {
            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // CUSTOM DATE DIALOG
    if (showCustomDateDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDateDialog = false },
            title = { Text("Select Custom Date Range", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = customStartDateText,
                        onValueChange = { customStartDateText = it },
                        label = { Text("Start Date (YYYY-MM-DD)") },
                        shape = RoundedCornerShape(12.dp)
                    )
                    OutlinedTextField(
                        value = customEndDateText,
                        onValueChange = { customEndDateText = it },
                        label = { Text("End Date (YYYY-MM-DD)") },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        try {
                            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                            customStartMs = sdf.parse(customStartDateText)?.time ?: 0L
                            customEndMs = sdf.parse(customEndDateText)?.time ?: System.currentTimeMillis()
                            selectedFilterPeriod = ReportFilterPeriod.CUSTOM
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        showCustomDateDialog = false
                    }
                ) {
                    Text("Apply Range", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// ==========================================
// BUSINESS OVERVIEW GRID
// ==========================================

@Composable
private fun BusinessOverviewGrid(
    revenue: Double,
    expenses: Double,
    fuelCost: Double,
    profit: Double,
    distanceKm: Double,
    workingHours: Double,
    costPerKm: Double,
    profitMarginPct: Double,
    targetAchievedPct: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(22.dp), spotColor = EmeraldGreenPrimary.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF065F46), Color(0xFF047857), Color(0xFF0F766E))
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Analytics, contentDescription = null, tint = Color(0xFFA7F3D0), modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("BUSINESS OVERVIEW", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = Color(0xFFA7F3D0), letterSpacing = 1.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Target: ${targetAchievedPct.toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Net Profit", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0))
                        Text(String.format("₹%,.0f", profit), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Profit Margin", style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0))
                        Text(String.format("%.1f%%", profitMarginPct), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFFA7F3D0))
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OverviewCell("Revenue", String.format("₹%,.0f", revenue))
                    OverviewCell("Expenses", String.format("₹%,.0f", expenses))
                    OverviewCell("Fuel Cost", String.format("₹%,.0f", fuelCost))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    OverviewCell("Distance", String.format("%.1f KM", distanceKm))
                    OverviewCell("Hours", String.format("%.1f hrs", workingHours))
                    OverviewCell("Cost/KM", String.format("₹%.1f/km", costPerKm))
                }
            }
        }
    }
}

@Composable
private fun OverviewCell(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFA7F3D0), fontSize = 10.sp)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

// ==========================================
// PLATFORM PERFORMANCE CARD
// ==========================================

data class PlatformPerformanceData(
    val platformName: String,
    val revenue: Double,
    val profit: Double,
    val entryCount: Int,
    val percentageContribution: Double
)

@Composable
private fun PlatformPerformanceCard(
    platformMap: Map<String, PlatformPerformanceData>,
    bestPlatform: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🚀 PLATFORM PERFORMANCE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                if (bestPlatform != null) {
                    Text("Top: $bestPlatform ⭐", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EmeraldGreenDark)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            platformMap.values.filter { it.revenue > 0 }.forEach { stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(platformIcon(stat.platformName), fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(stat.platformName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                if (stat.platformName == bestPlatform) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("⭐ Best", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenDark)
                                }
                            }
                            Text("${stat.entryCount} Entries • ${String.format("%.1f%%", stat.percentageContribution)} total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(String.format("₹%,.0f", stat.revenue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = EmeraldGreenDark)
                    }
                }
            }
        }
    }
}

// ==========================================
// VEHICLE PERFORMANCE CARD
// ==========================================

data class VehiclePerformanceData(
    val bikeName: String,
    val regNumber: String,
    val fuelType: String,
    val distanceKm: Double,
    val revenue: Double,
    val fuelCost: Double,
    val expenses: Double,
    val netProfit: Double
)

@Composable
private fun VehiclePerformanceCard(
    vehicles: List<VehiclePerformanceData>,
    bestVehicle: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("🏍️ VEHICLE PERFORMANCE", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))

            vehicles.forEach { bike ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(bike.bikeName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    if (bike.bikeName == bestVehicle) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("🏆 Best", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenDark)
                                    }
                                }
                                Text("${bike.regNumber} • ${bike.fuelType}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                            Text(String.format("₹%,.0f profit", bike.netProfit), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = SuccessGreen)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val isEvVehicle = bike.fuelType.contains("Electric", ignoreCase = true) || bike.fuelType.contains("EV", ignoreCase = true)
                            Text("Distance: ${String.format("%.1f KM", bike.distanceKm)}", style = MaterialTheme.typography.labelSmall)
                            Text("Revenue: ₹${bike.revenue.toInt()}", style = MaterialTheme.typography.labelSmall)
                            Text("${if (isEvVehicle) "Charging" else "Fuel"}: ₹${bike.fuelCost.toInt()}", style = MaterialTheme.typography.labelSmall, color = WarningOrange)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// EXPENSE BREAKDOWN CARD
// ==========================================

@Composable
private fun ExpenseBreakdownCard(
    expenseMap: Map<String, Double>,
    totalExpenses: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("💸 EXPENSE BREAKDOWN BY CATEGORY", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))

            expenseMap.filter { it.value > 0 }.forEach { (cat, amount) ->
                val pct = if (totalExpenses > 0) (amount / totalExpenses) else 0.0
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(cat, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(String.format("₹%,.0f (%.1f%%)", amount, pct * 100), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ExpenseRed)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    LinearProgressIndicator(
                        progress = { pct.toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                        color = ExpenseRed,
                        trackColor = ExpenseRed.copy(alpha = 0.15f)
                    )
                }
            }
        }
    }
}

// ==========================================
// PERFORMANCE RECORDS CARD
// ==========================================

data class PerformanceRecordItem(
    val title: String,
    val date: String,
    val value: String
)

@Composable
private fun PerformanceRecordsCard(records: List<PerformanceRecordItem>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("🏆 PERFORMANCE RECORDS & MILESTONES", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(12.dp))

            records.forEach { rec ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(rec.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(rec.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Text(rec.value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = EmeraldGreenDark)
                }
            }
        }
    }
}

@Composable
private fun AnalyticsLedgerRow(item: TransactionRecord) {
    val isEarning = item.type == "EARNING"
    val color = if (isEarning) SuccessGreen else ExpenseRed

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(platformIcon(item.platform), fontSize = 18.sp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(item.category.ifEmpty { item.platform }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    Text("${item.platform} • ${item.paymentMethod}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                }
            }

            Text(
                text = "${if (isEarning) "+" else "-"}₹${item.amount.toInt()}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
        }
    }
}
