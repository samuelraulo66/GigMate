package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProfile
import com.example.data.MaintenanceRecord
import com.example.data.ReminderRecord
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BikeCareManagerSheet(
    sheetState: SheetState,
    bikes: List<BikeProfile>,
    maintenanceRecords: List<MaintenanceRecord>,
    reminders: List<ReminderRecord>,
    totalFuelExpense: Double,
    totalOdometerDistance: Double,
    initialTab: Int = 0,
    onAddBikeClick: () -> Unit,
    onEditBikeClick: (BikeProfile) -> Unit,
    onDeleteBikeClick: (Long) -> Unit,
    onSetDefaultBikeClick: (Long) -> Unit,
    onAddMaintenanceClick: () -> Unit,
    onEditMaintenanceClick: (MaintenanceRecord) -> Unit,
    onDeleteMaintenanceClick: (Long) -> Unit,
    onAddReminderClick: () -> Unit,
    onEditReminderClick: (ReminderRecord) -> Unit,
    onDeleteReminderClick: (Long) -> Unit,
    onToggleReminderCompleted: (Long, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(initialTab) }
    val tabs = listOf("🚘 Vehicles", "🔧 Service History", "🚨 Reminders", "📊 Stats")

    // Service History Filter & Sorting
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf("NEWEST") } // NEWEST, OLDEST, COST_HIGH, BIKE

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(AnalyticsPurple.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🏍️", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Vehicle Care & Smart Fleet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Maintenance, Pass Renewals & Cost/KM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary,
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = EmeraldGreenPrimary
                        )
                    }
                },
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Content per Tab
            when (selectedTab) {
                0 -> BikeProfilesTab(
                    bikes = bikes,
                    onAddBikeClick = onAddBikeClick,
                    onEditBikeClick = onEditBikeClick,
                    onDeleteBikeClick = onDeleteBikeClick,
                    onSetDefaultBikeClick = onSetDefaultBikeClick
                )

                1 -> MaintenanceTab(
                    maintenanceRecords = maintenanceRecords,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    sortOrder = sortOrder,
                    onSortOrderChange = { sortOrder = it },
                    dateFormatter = dateFormatter,
                    onAddMaintenanceClick = onAddMaintenanceClick,
                    onEditMaintenanceClick = onEditMaintenanceClick,
                    onDeleteMaintenanceClick = onDeleteMaintenanceClick
                )

                2 -> RemindersTab(
                    reminders = reminders,
                    dateFormatter = dateFormatter,
                    onAddReminderClick = onAddReminderClick,
                    onEditReminderClick = onEditReminderClick,
                    onDeleteReminderClick = onDeleteReminderClick,
                    onToggleReminderCompleted = onToggleReminderCompleted
                )

                3 -> BikeStatsTab(
                    bikes = bikes,
                    maintenanceRecords = maintenanceRecords,
                    reminders = reminders,
                    totalFuelExpense = totalFuelExpense,
                    totalOdometerDistance = totalOdometerDistance
                )
            }
        }
    }
}

@Composable
private fun BikeProfilesTab(
    bikes: List<BikeProfile>,
    onAddBikeClick: () -> Unit,
    onEditBikeClick: (BikeProfile) -> Unit,
    onDeleteBikeClick: (Long) -> Unit,
    onSetDefaultBikeClick: (Long) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MY VEHICLES (${bikes.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onAddBikeClick,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Add Bike", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (bikes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No bikes registered. Tap '+ Add Bike' above.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(bikes) { bike ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (bike.isDefault) EmeraldGreenPrimary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = if (bike.isDefault) androidx.compose.foundation.BorderStroke(1.5.dp, EmeraldGreenPrimary) else null
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = bike.bikeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (bike.isDefault) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(EmeraldGreenPrimary)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "DEFAULT",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }

                                Row {
                                    IconButton(
                                        onClick = { onEditBikeClick(bike) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    if (bikes.size > 1) {
                                        IconButton(
                                            onClick = { onDeleteBikeClick(bike.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ExpenseRed)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${bike.brand} ${bike.model} • ${bike.registrationNumber} • ${bike.year}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    val isEvBike = bike.vehicleType == "EV" || bike.fuelType == "Electric"
                                    val vehicleEmoji = when (bike.vehicleType) {
                                        "Car" -> "🚗"
                                        "Auto" -> "🛺"
                                        "Scooty" -> "🛵"
                                        "EV" -> "⚡"
                                        else -> "🏍️"
                                    }
                                    Text(
                                        text = "$vehicleEmoji ${if (isEvBike) "Electric EV" else bike.fuelType} • 📟 ${String.format("%.0f", bike.currentOdometer)} KM",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenPrimary
                                    )
                                    Text(
                                        text = if (isEvBike) {
                                            "⚡ Range: ${bike.averageMileage} KM/Chg • Price: ₹${String.format("%.2f", bike.currentFuelPrice)}/kWh${if (bike.fuelTankCapacity > 0) " • Battery: ${bike.fuelTankCapacity}kWh" else ""}"
                                        } else {
                                            "⛽ Mileage: ${bike.averageMileage} KM/L • Fuel Price: ₹${String.format("%.2f", bike.currentFuelPrice)}/L${if (bike.fuelTankCapacity > 0) " • Tank: ${bike.fuelTankCapacity}L" else ""}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (!bike.isDefault) {
                                    Text(
                                        text = "Set Default",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable { onSetDefaultBikeClick(bike.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceTab(
    maintenanceRecords: List<MaintenanceRecord>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    sortOrder: String,
    onSortOrderChange: (String) -> Unit,
    dateFormatter: SimpleDateFormat,
    onAddMaintenanceClick: () -> Unit,
    onEditMaintenanceClick: (MaintenanceRecord) -> Unit,
    onDeleteMaintenanceClick: (Long) -> Unit
) {
    val filteredList = remember(maintenanceRecords, searchQuery, sortOrder) {
        var list = maintenanceRecords.filter { record ->
            searchQuery.isBlank() ||
                    record.serviceType.contains(searchQuery, ignoreCase = true) ||
                    record.bikeName.contains(searchQuery, ignoreCase = true) ||
                    record.workshopName.contains(searchQuery, ignoreCase = true) ||
                    record.notes.contains(searchQuery, ignoreCase = true)
        }

        when (sortOrder) {
            "NEWEST" -> list.sortedByDescending { it.dateTimestamp }
            "OLDEST" -> list.sortedBy { it.dateTimestamp }
            "COST_HIGH" -> list.sortedByDescending { it.cost }
            "BIKE" -> list.sortedBy { it.bikeName }
            else -> list
        }
    }

    val totalCost = remember(maintenanceRecords) { maintenanceRecords.sumOf { it.cost } }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Summary Header Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF06B6D4).copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TOTAL MAINTENANCE COST",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF06B6D4)
                    )
                    Text(
                        text = "₹${String.format("%.0f", totalCost)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Button(
                    onClick = onAddMaintenanceClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Log Service", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search & Filter Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text("Search service, workshop...", fontSize = 12.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Sort Toggle
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable {
                        val nextSort = when (sortOrder) {
                            "NEWEST" -> "OLDEST"
                            "OLDEST" -> "COST_HIGH"
                            "COST_HIGH" -> "BIKE"
                            else -> "NEWEST"
                        }
                        onSortOrderChange(nextSort)
                    }
                    .padding(horizontal = 10.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = sortOrder,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No service records match filter.", color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredList) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = record.serviceType,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "• ${record.bikeName}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Text(
                                    text = "${dateFormatter.format(Date(record.dateTimestamp))}${if (record.odometerKm > 0) " • " + String.format("%.0f", record.odometerKm) + " KM" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (record.workshopName.isNotBlank() || record.notes.isNotBlank()) {
                                    Text(
                                        text = listOfNotNull(record.workshopName.takeIf { it.isNotBlank() }, record.notes.takeIf { it.isNotBlank() }).joinToString(" - "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline,
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "₹${String.format("%.0f", record.cost)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = ExpenseRed
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                IconButton(
                                    onClick = { onEditMaintenanceClick(record) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteMaintenanceClick(record.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ExpenseRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RemindersTab(
    reminders: List<ReminderRecord>,
    dateFormatter: SimpleDateFormat,
    onAddReminderClick: () -> Unit,
    onEditReminderClick: (ReminderRecord) -> Unit,
    onDeleteReminderClick: (Long) -> Unit,
    onToggleReminderCompleted: (Long, Boolean) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SUBSCRIPTIONS & RENEWALS (${reminders.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = onAddReminderClick,
                colors = ButtonDefaults.buttonColors(containerColor = WarningOrange),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Add Reminder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (reminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "No active reminders or pass renewals.")
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(reminders) { reminder ->
                    val status = getReminderStatus(reminder)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = if (status == ReminderStatus.OVERDUE) androidx.compose.foundation.BorderStroke(1.dp, ExpenseRed) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (reminder.isCompleted) EmeraldGreenPrimary else Color.Transparent)
                                        .border(1.5.dp, if (reminder.isCompleted) EmeraldGreenPrimary else status.color, CircleShape)
                                        .clickable { onToggleReminderCompleted(reminder.id, reminder.isCompleted) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (reminder.isCompleted) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Done",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = reminder.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${status.emoji} ${status.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = status.color
                                        )
                                    }
                                    Text(
                                        text = "Due: ${dateFormatter.format(Date(reminder.dueDateTimestamp))} • ${reminder.frequency}${if (reminder.amount > 0) " • ₹" + String.format("%.0f", reminder.amount) else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row {
                                IconButton(
                                    onClick = { onEditReminderClick(reminder) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteReminderClick(reminder.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = ExpenseRed, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BikeStatsTab(
    bikes: List<BikeProfile>,
    maintenanceRecords: List<MaintenanceRecord>,
    reminders: List<ReminderRecord>,
    totalFuelExpense: Double,
    totalOdometerDistance: Double
) {
    val totalMaintenance = remember(maintenanceRecords) { maintenanceRecords.sumOf { it.cost } }
    val totalSubscriptions = remember(reminders) { reminders.sumOf { it.amount } }
    val totalBikeExpenses = totalMaintenance + totalFuelExpense + totalSubscriptions
    val avgCostPerKm = if (totalOdometerDistance > 0) totalBikeExpenses / totalOdometerDistance else 0.0

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "FLEET COST & EFFICIENCY STATS",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Total Fleet Expense Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = EmeraldGreenPrimary.copy(alpha = 0.12f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "TOTAL BIKE EXPENSES",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldGreenPrimary
                )
                Text(
                    text = "₹${String.format("%.0f", totalBikeExpenses)}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Includes Maintenance + Fuel + Fleet Pass / Subscriptions",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Breakdown Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBox(
                title = "Maintenance",
                value = "₹${String.format("%.0f", totalMaintenance)}",
                color = Color(0xFF06B6D4),
                modifier = Modifier.weight(1f)
            )
            StatBox(
                title = "Fuel Expense",
                value = "₹${String.format("%.0f", totalFuelExpense)}",
                color = WarningOrange,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatBox(
                title = "Pass & Subscriptions",
                value = "₹${String.format("%.0f", totalSubscriptions)}",
                color = AnalyticsPurple,
                modifier = Modifier.weight(1f)
            )
            StatBox(
                title = "Avg Cost / KM",
                value = "₹${String.format("%.2f", avgCostPerKm)}/km",
                color = EmeraldGreenPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
