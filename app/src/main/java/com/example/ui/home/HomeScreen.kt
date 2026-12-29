package com.example.ui.home

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.BikeProfile
import com.example.data.MaintenanceRecord
import com.example.data.ReminderRecord
import com.example.data.TransactionRecord
import com.example.ui.analytics.AnalyticsScreen
import com.example.ui.components.AddBikeSheet
import com.example.ui.components.AddEarningBottomSheet
import com.example.ui.components.AddMaintenanceSheet
import com.example.ui.components.AddReminderSheet
import com.example.ui.components.BikeCareManagerSheet
import com.example.ui.components.BusinessSummaryCard
import com.example.ui.components.TodayVehicleCard
import com.example.ui.components.DutyStatusCard
import com.example.ui.components.EndDutyBottomSheet
import com.example.ui.components.ExpenseManagerSheet
import com.example.ui.components.ExpenseSheet
import com.example.ui.components.FuelFillSheet
import com.example.ui.components.GigBottomNavigation
import com.example.ui.components.GoalCard
import com.example.ui.components.PerformanceGrid
import com.example.ui.components.QuickActionsGrid
import com.example.ui.components.QuickAddBottomSheet
import com.example.ui.components.RecentActivityList
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SplashScreen
import com.example.ui.components.StartDutyBottomSheet
import com.example.ui.components.TopBarHeader
import com.example.ui.components.UpcomingRemindersCard
import com.example.ui.earnings.EarningsScreen
import com.example.ui.onboarding.VehicleOnboardingScreen
import com.example.ui.profile.ProfileScreen
import com.example.ui.theme.EmeraldGreenPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSplash by remember { mutableStateOf(true) }

    if (showSplash) {
        SplashScreen(onSplashFinished = { showSplash = false })
        return
    }

    val activeDutySession by viewModel.activeDutySession.collectAsStateWithLifecycle()
    val todayRevenue by viewModel.todayRevenue.collectAsStateWithLifecycle()
    val todayExpenses by viewModel.todayExpenses.collectAsStateWithLifecycle()
    val todayFuelExpenses by viewModel.todayFuelExpenses.collectAsStateWithLifecycle()
    val todayDistanceKm by viewModel.todayDistanceKm.collectAsStateWithLifecycle()
    val todayTripsCount by viewModel.todayTripsCount.collectAsStateWithLifecycle()
    val lastOdometerKm by viewModel.lastOdometerKm.collectAsStateWithLifecycle()
    val recentTransactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val currentLanguage by viewModel.currentLanguage.collectAsStateWithLifecycle()
    val bikes by viewModel.allBikes.collectAsStateWithLifecycle()
    val isSetupCompleted by viewModel.isSetupCompleted.collectAsStateWithLifecycle()
    val currentBikeProfile = bikes.find { it.isDefault } ?: bikes.firstOrNull() ?: com.example.data.BikeProfile()
    val maintenanceRecords by viewModel.allMaintenance.collectAsStateWithLifecycle()
    val allReminders by viewModel.allReminders.collectAsStateWithLifecycle()
    val upcomingReminders by viewModel.upcomingReminders.collectAsStateWithLifecycle()

    // 1. Loading state while database initial status is reading from disk
    if (isSetupCompleted == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF1FBF7)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = EmeraldGreenPrimary)
        }
        return
    }

    // 2. Initial Registration Gate: Onboarding is strictly displayed when setup is not completed
    if (isSetupCompleted == false) {
        VehicleOnboardingScreen(
            onCompleteOnboarding = { newBike, newProfile, onResult ->
                viewModel.completeOnboarding(
                    bike = newBike,
                    profile = newProfile,
                    onSuccess = {
                        onResult(true, null)
                        scope.launch {
                            snackbarHostState.showSnackbar("Welcome to GigMate, ${newProfile.name}! Registration completed.")
                        }
                    },
                    onError = { err ->
                        onResult(false, err)
                    }
                )
            }
        )
        return
    }

    // Prevent Back button from reopening completed onboarding from the dashboard
    BackHandler(enabled = true) {
        if (selectedTab != 0) {
            viewModel.setTab(0)
        } else {
            (context as? android.app.Activity)?.finish()
        }
    }

    var showQuickAddSheet by remember { mutableStateOf(false) }
    var quickAddInitialType by remember { mutableStateOf("EARNING") }

    var showAddEarningSheet by remember { mutableStateOf(false) }
    val addEarningSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showFuelSheet by remember { mutableStateOf(false) }
    var showExpenseSheet by remember { mutableStateOf(false) }
    var initialExpenseCategory by remember { mutableStateOf<String?>(null) }
    var showExpenseManagerSheet by remember { mutableStateOf(false) }
    var editingRecord by remember { mutableStateOf<TransactionRecord?>(null) }

    // Bike Care Sheets
    var showBikeCareManagerSheet by remember { mutableStateOf(false) }
    var bikeCareInitialTab by remember { mutableStateOf(0) }

    var showAddBikeSheet by remember { mutableStateOf(false) }
    val addBikeSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingBike by remember { mutableStateOf<BikeProfile?>(null) }

    var showAddMaintenanceSheet by remember { mutableStateOf(false) }
    val addMaintenanceSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingMaintenance by remember { mutableStateOf<MaintenanceRecord?>(null) }

    var showAddReminderSheet by remember { mutableStateOf(false) }
    val addReminderSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editingReminder by remember { mutableStateOf<ReminderRecord?>(null) }

    var showSettingsDialog by remember { mutableStateOf(false) }

    var showStartDutySheet by remember { mutableStateOf(false) }
    var showEndDutySheet by remember { mutableStateOf(false) }

    val startDutySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val endDutySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val todayProfit = todayRevenue - todayExpenses
    val todayWorkingHours by viewModel.todayWorkingHours.collectAsStateWithLifecycle()

    var liveDutySeconds by remember(activeDutySession) {
        mutableStateOf(
            if (activeDutySession?.status == "ON_DUTY" && activeDutySession?.startTime != null) {
                (System.currentTimeMillis() - activeDutySession!!.startTime) / 1000
            } else 0L
        )
    }

    LaunchedEffect(activeDutySession) {
        if (activeDutySession?.status == "ON_DUTY" && activeDutySession?.startTime != null) {
            while (true) {
                liveDutySeconds = (System.currentTimeMillis() - activeDutySession!!.startTime) / 1000
                kotlinx.coroutines.delay(1000)
            }
        } else {
            liveDutySeconds = 0L
        }
    }

    val workingHours = remember(todayWorkingHours, activeDutySession, liveDutySeconds) {
        if (activeDutySession?.status == "ON_DUTY" && activeDutySession?.startTime != null) {
            liveDutySeconds / 3600.0
        } else {
            todayWorkingHours
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            GigBottomNavigation(
                selectedTab = selectedTab,
                onTabSelected = { tabIndex ->
                    viewModel.setTab(tabIndex)
                },
                onQuickAddClick = {
                    showAddEarningSheet = true
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFE8FFF5), // Top: Soft mint emerald
                            Color(0xFFF2FCFF), // Middle: Soft cyan mist
                            Color(0xFFEDF7FF)  // Bottom: Soft sky blue
                        )
                    )
                )
        ) {
            when (selectedTab) {
                1 -> {
                    EarningsScreen(
                        viewModel = viewModel,
                        onOpenAddEarningSheet = { showAddEarningSheet = true }
                    )
                }
                3 -> {
                    AnalyticsScreen(viewModel = viewModel)
                }
                4 -> {
                    ProfileScreen(
                        userProfile = userProfile,
                        onEditProfileClick = { showSettingsDialog = true }
                    )
                }
                else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. TODAY AT A GLANCE Top Header
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(20.dp),
                                spotColor = EmeraldGreenPrimary.copy(alpha = 0.15f)
                            ),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFF0FDF4))
                                    )
                                )
                                .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(20.dp))
                        ) {
                            TopBarHeader(
                                userName = userProfile.name,
                                currentBike = currentBikeProfile,
                                isOnDuty = (activeDutySession?.status == "ON_DUTY"),
                                todayRevenue = todayRevenue,
                                todayExpenses = todayExpenses,
                                dailyGoal = userProfile.dailyGoal,
                                onNotificationClick = {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Notifications: 🟢 Offline Database active & synced")
                                    }
                                },
                                onSettingsClick = {
                                    showSettingsDialog = true
                                },
                                onProfileClick = {
                                    viewModel.setTab(4)
                                }
                            )
                        }
                    }

                    // SECTION 1: 🛑 / 🟢 Duty Control
                    DutyStatusCard(
                        activeDutySession = activeDutySession,
                        todayDistanceKm = todayDistanceKm,
                        todayProfit = todayProfit,
                        onToggleDuty = {
                            if (activeDutySession?.status == "ON_DUTY") {
                                showEndDutySheet = true
                            } else {
                                showStartDutySheet = true
                            }
                        }
                    )

                    // SECTION 2: 💰 Today's Business
                    BusinessSummaryCard(
                        todayRevenue = todayRevenue,
                        todayExpenses = todayExpenses
                    )

                    // SECTION 3: 🚘 Today's Vehicle
                    TodayVehicleCard(
                        currentBike = currentBikeProfile,
                        todayDistanceKm = todayDistanceKm,
                        todayFuelExpenses = todayFuelExpenses,
                        todayProfit = todayProfit
                    )

                    // SECTION 4: 🎯 Today's Goal
                    GoalCard(
                        dailyGoal = userProfile.dailyGoal,
                        currentRevenue = todayRevenue,
                        onUpdateGoal = { newGoal ->
                            viewModel.updateGoal(newGoal)
                            scope.launch {
                                snackbarHostState.showSnackbar("Daily goal updated to ₹${newGoal.toInt()}!")
                            }
                        }
                    )

                    // SECTION 5: ⚠ Upcoming Reminders
                    UpcomingRemindersCard(
                        reminders = allReminders,
                        currentBike = currentBikeProfile,
                        onToggleCompleted = { id, current ->
                            viewModel.toggleReminderCompleted(id, current)
                            scope.launch {
                                snackbarHostState.showSnackbar("Updated reminder status!")
                            }
                        },
                        onManageClick = {
                            bikeCareInitialTab = 2
                            showBikeCareManagerSheet = true
                        }
                    )

                    // Quick Actions Grid
                    QuickActionsGrid(
                        currentBike = currentBikeProfile,
                        isOnDuty = (activeDutySession?.status == "ON_DUTY"),
                        onToggleDutyClick = {
                            if (activeDutySession?.status == "ON_DUTY") {
                                showEndDutySheet = true
                            } else {
                                showStartDutySheet = true
                            }
                        },
                        onAddEarningsClick = {
                            showAddEarningSheet = true
                        },
                        onFuelClick = {
                            editingRecord = null
                            showFuelSheet = true
                        },
                        onExpenseClick = {
                            editingRecord = null
                            initialExpenseCategory = null
                            showExpenseSheet = true
                        },
                        onBikeClick = {
                            bikeCareInitialTab = 0
                            showBikeCareManagerSheet = true
                        },
                        onReportsClick = {
                            viewModel.setTab(3)
                        }
                    )

                    // Recent Activity List
                    RecentActivityList(
                        recentTransactions = recentTransactions
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

    if (showFuelSheet) {
        FuelFillSheet(
            lastKnownOdometer = lastOdometerKm,
            editingRecord = editingRecord,
            currentBike = currentBikeProfile,
            onDismiss = {
                showFuelSheet = false
                editingRecord = null
            },
            onSaveFuel = { record ->
                val isCharging = record.fuelType == "Electric Charging"
                if (editingRecord != null) {
                    viewModel.updateTransaction(record)
                    scope.launch {
                        snackbarHostState.showSnackbar("Updated ${if (isCharging) "Charging" else "Fuel Fill"} entry (₹${record.amount.toInt()}) in SQLite!")
                    }
                } else {
                    viewModel.addTransaction(record)
                    scope.launch {
                        snackbarHostState.showSnackbar("${if (isCharging) "🔋 Charging" else "⛽ Fuel Fill"} saved! Today's expense & profit updated.")
                    }
                }
                showFuelSheet = false
                editingRecord = null
            }
        )
    }

    if (showExpenseSheet) {
        ExpenseSheet(
            initialCategory = initialExpenseCategory,
            editingRecord = editingRecord,
            onDismiss = {
                showExpenseSheet = false
                editingRecord = null
                initialExpenseCategory = null
            },
            onSaveExpense = { record ->
                if (editingRecord != null) {
                    viewModel.updateTransaction(record)
                    scope.launch {
                        snackbarHostState.showSnackbar("Updated Expense entry (₹${record.amount.toInt()}) in SQLite!")
                    }
                } else {
                    viewModel.addTransaction(record)
                    scope.launch {
                        snackbarHostState.showSnackbar("💸 Logged ₹${record.amount.toInt()} ${record.category} expense!")
                    }
                }
                showExpenseSheet = false
                editingRecord = null
                initialExpenseCategory = null
            }
        )
    }

    if (showExpenseManagerSheet) {
        ExpenseManagerSheet(
            allTransactions = allTransactions,
            todayDistanceKm = todayDistanceKm,
            onDismiss = { showExpenseManagerSheet = false },
            onEditRecord = { record ->
                editingRecord = record
                if (record.type == "FUEL") {
                    showFuelSheet = true
                } else {
                    showExpenseSheet = true
                }
            },
            onDeleteRecord = { id ->
                viewModel.deleteTransaction(id)
                scope.launch {
                    snackbarHostState.showSnackbar("Deleted entry from SQLite!")
                }
            },
            onAddFuelClick = {
                editingRecord = null
                showFuelSheet = true
            },
            onAddExpenseClick = {
                editingRecord = null
                initialExpenseCategory = null
                showExpenseSheet = true
            }
        )
    }

    if (showAddEarningSheet) {
        AddEarningBottomSheet(
            sheetState = addEarningSheetState,
            onDismiss = { showAddEarningSheet = false },
            onSaveEarning = { record ->
                viewModel.addTransaction(record)
                showAddEarningSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("⚡ Saved ₹${record.amount.toInt()} ${record.platform} earning to SQLite!")
                }
            }
        )
    }

    if (showQuickAddSheet) {
        QuickAddBottomSheet(
            initialType = quickAddInitialType,
            onDismiss = { showQuickAddSheet = false },
            onSaveTransaction = { record ->
                viewModel.addTransaction(record)
                showQuickAddSheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("Saved ₹${record.amount.toInt()} ${record.category} entry to SQLite!")
                }
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            userProfile = userProfile,
            currentLanguage = currentLanguage,
            onDismiss = { showSettingsDialog = false },
            onOpenMyVehicles = {
                showSettingsDialog = false
                bikeCareInitialTab = 0
                showBikeCareManagerSheet = true
            },
            onLanguageSelected = { lang ->
                viewModel.setLanguage(lang)
            },
            onSaveFullProfile = { name, phone, dob, blood, vehicleName, vehicleNumber, goal ->
                viewModel.updateRiderProfile(
                    name = name,
                    dateOfBirth = dob,
                    bloodGroup = blood,
                    contactNumber = phone,
                    vehicleName = vehicleName,
                    vehicleNumber = vehicleNumber,
                    dailyGoal = goal
                )
                scope.launch {
                    snackbarHostState.showSnackbar("Preferences & Rider Profile updated in SQLite!")
                }
            }
        )
    }

    if (showStartDutySheet) {
        StartDutyBottomSheet(
            sheetState = startDutySheetState,
            savedBikes = bikes,
            defaultVehicleName = userProfile.vehicleName,
            defaultVehicleNumber = userProfile.vehicleNumber,
            lastEndKm = lastOdometerKm,
            defaultGoal = userProfile.dailyGoal,
            onDismiss = { showStartDutySheet = false },
            onAddNewVehicle = { newBike ->
                viewModel.saveBike(newBike)
            },
            onStartDuty = { bike, platforms, startKm, shiftType, targetEarning, startTimeMs ->
                viewModel.startDutySession(bike, platforms, startKm, shiftType, targetEarning, startTimeMs)
                showStartDutySheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("🟢 ON DUTY! Shift started on ${platforms.joinToString(", ")}")
                }
            }
        )
    }

    if (showEndDutySheet && activeDutySession != null) {
        val currentBike = bikes.find { it.isDefault } ?: bikes.firstOrNull() ?: com.example.data.BikeProfile()
        EndDutyBottomSheet(
            sheetState = endDutySheetState,
            activeDutySession = activeDutySession!!,
            activeBike = currentBike,
            todayRevenue = todayRevenue,
            todayExpenses = todayExpenses,
            todayFuelCost = todayFuelExpenses,
            onDismiss = { showEndDutySheet = false },
            onConfirmEndDuty = { endKm, finalFuelCost, endTimeMs ->
                viewModel.endDutySession(endKm, finalFuelCost, endTimeMs)
                showEndDutySheet = false
                scope.launch {
                    snackbarHostState.showSnackbar("🏁 OFF DUTY. Shift summary & ₹${finalFuelCost.toInt()} fuel expense saved to SQLite!")
                }
            }
        )
    }

    if (showBikeCareManagerSheet) {
        BikeCareManagerSheet(
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            bikes = bikes,
            maintenanceRecords = maintenanceRecords,
            reminders = allReminders,
            totalFuelExpense = todayFuelExpenses,
            totalOdometerDistance = todayDistanceKm,
            initialTab = bikeCareInitialTab,
            onAddBikeClick = {
                editingBike = null
                showAddBikeSheet = true
            },
            onEditBikeClick = { bike ->
                editingBike = bike
                showAddBikeSheet = true
            },
            onDeleteBikeClick = { id ->
                viewModel.deleteBike(id)
                scope.launch { snackbarHostState.showSnackbar("Bike profile deleted") }
            },
            onSetDefaultBikeClick = { id ->
                viewModel.setDefaultBike(id)
                scope.launch { snackbarHostState.showSnackbar("Default bike updated") }
            },
            onAddMaintenanceClick = {
                editingMaintenance = null
                showAddMaintenanceSheet = true
            },
            onEditMaintenanceClick = { record ->
                editingMaintenance = record
                showAddMaintenanceSheet = true
            },
            onDeleteMaintenanceClick = { id ->
                viewModel.deleteMaintenance(id)
                scope.launch { snackbarHostState.showSnackbar("Maintenance record deleted") }
            },
            onAddReminderClick = {
                editingReminder = null
                showAddReminderSheet = true
            },
            onEditReminderClick = { reminder ->
                editingReminder = reminder
                showAddReminderSheet = true
            },
            onDeleteReminderClick = { id ->
                viewModel.deleteReminder(id)
                scope.launch { snackbarHostState.showSnackbar("Reminder deleted") }
            },
            onToggleReminderCompleted = { id, current ->
                viewModel.toggleReminderCompleted(id, current)
                scope.launch { snackbarHostState.showSnackbar("Updated reminder status!") }
            },
            onDismiss = { showBikeCareManagerSheet = false }
        )
    }

    if (showAddBikeSheet) {
        AddBikeSheet(
            sheetState = addBikeSheetState,
            initialBike = editingBike,
            onSaveBike = { bike ->
                if (editingBike != null) {
                    viewModel.updateBike(bike)
                    scope.launch { snackbarHostState.showSnackbar("Bike profile updated!") }
                } else {
                    viewModel.saveBike(bike)
                    scope.launch { snackbarHostState.showSnackbar("New bike added to fleet!") }
                }
                showAddBikeSheet = false
                editingBike = null
            },
            onDismiss = {
                showAddBikeSheet = false
                editingBike = null
            }
        )
    }

    if (showAddMaintenanceSheet) {
        AddMaintenanceSheet(
            sheetState = addMaintenanceSheetState,
            bikes = bikes,
            initialRecord = editingMaintenance,
            onSaveMaintenance = { record ->
                if (editingMaintenance != null) {
                    viewModel.updateMaintenance(record)
                    scope.launch { snackbarHostState.showSnackbar("Updated maintenance record!") }
                } else {
                    viewModel.saveMaintenance(record)
                    scope.launch { snackbarHostState.showSnackbar("🔧 Service logged in SQLite!") }
                }
                showAddMaintenanceSheet = false
                editingMaintenance = null
            },
            onDismiss = {
                showAddMaintenanceSheet = false
                editingMaintenance = null
            }
        )
    }

    if (showAddReminderSheet) {
        AddReminderSheet(
            sheetState = addReminderSheetState,
            initialRecord = editingReminder,
            onSaveReminder = { reminder ->
                if (editingReminder != null) {
                    viewModel.updateReminder(reminder)
                    scope.launch { snackbarHostState.showSnackbar("Updated reminder!") }
                } else {
                    viewModel.saveReminder(reminder)
                    scope.launch { snackbarHostState.showSnackbar("🚨 Smart Reminder saved!") }
                }
                showAddReminderSheet = false
                editingReminder = null
            },
            onDismiss = {
                showAddReminderSheet = false
                editingReminder = null
            }
        )
    }
}
