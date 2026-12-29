package com.example.ui.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricBike
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsMotorsports
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProfile
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.TealSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class VehicleTypeItem(
    val code: String,
    val title: String,
    val icon: String,
    val subtitle: String,
    val defaultFuel: String,
    val defaultMileage: Double,
    val defaultPrice: Double
)

val VEHICLE_TYPES = listOf(
    VehicleTypeItem("Bike", "🏍 Bike", "🏍", "Motorcycle & Sports", "Petrol", 0.0, 0.0),
    VehicleTypeItem("Scooty", "🛵 Scooty", "🛵", "Gearless Scooter", "Petrol", 0.0, 0.0),
    VehicleTypeItem("EV", "⚡ EV", "⚡", "Electric Scooter / Bike", "Electric", 0.0, 0.0),
    VehicleTypeItem("Auto", "🛺 Auto", "🛺", "3-Wheeler Passenger / Cargo", "CNG", 0.0, 0.0),
    VehicleTypeItem("Car", "🚗 Car", "🚗", "Cab & Taxi Service", "Petrol", 0.0, 0.0)
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StartDutyBottomSheet(
    sheetState: SheetState,
    savedBikes: List<BikeProfile>,
    defaultVehicleName: String,
    defaultVehicleNumber: String,
    lastEndKm: Double,
    defaultGoal: Double,
    onDismiss: () -> Unit,
    onAddNewVehicle: (BikeProfile) -> Unit,
    onStartDuty: (bike: String, platforms: List<String>, startKm: Double, shiftType: String, targetEarning: Double, startTimeMs: Long) -> Unit
) {
    val context = LocalContext.current
    var dutyStartTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }
    val defaultBike = remember(savedBikes) { savedBikes.find { it.isDefault } ?: savedBikes.firstOrNull() }
    var selectedBikeProfile by remember(defaultBike) { mutableStateOf<BikeProfile?>(defaultBike) }

    val initialTypeItem = remember(defaultBike) {
        val bike = defaultBike
        if (bike != null) {
            VEHICLE_TYPES.find { v ->
                v.code.equals(bike.vehicleType, ignoreCase = true) ||
                (bike.fuelType.contains("Electric", ignoreCase = true) && v.code == "EV")
            } ?: VEHICLE_TYPES.first()
        } else null
    }

    var selectedVehicleType by remember(initialTypeItem) { mutableStateOf<VehicleTypeItem?>(initialTypeItem) }
    var showAddForm by remember { mutableStateOf(false) }
    var showChangePicker by remember { mutableStateOf(false) }

    // Helper to filter matching vehicles
    fun filterVehiclesForType(type: String): List<BikeProfile> {
        return savedBikes.filter { bike ->
            when (type) {
                "EV" -> bike.fuelType.contains("Electric", ignoreCase = true) ||
                        bike.brand.contains("EV", ignoreCase = true) ||
                        bike.bikeName.contains("EV", ignoreCase = true) ||
                        bike.bikeName.contains("Ather", ignoreCase = true) ||
                        bike.bikeName.contains("Ola", ignoreCase = true)
                "Scooty" -> bike.brand.contains("Scooty", ignoreCase = true) ||
                        bike.bikeName.contains("Scooty", ignoreCase = true) ||
                        bike.bikeName.contains("Activa", ignoreCase = true) ||
                        bike.bikeName.contains("Jupiter", ignoreCase = true) ||
                        bike.bikeName.contains("Ntorq", ignoreCase = true) ||
                        bike.bikeName.contains("Access", ignoreCase = true) ||
                        bike.bikeName.contains("Burgman", ignoreCase = true)
                "Auto" -> bike.brand.contains("Auto", ignoreCase = true) ||
                        bike.bikeName.contains("Auto", ignoreCase = true) ||
                        bike.bikeName.contains("Ape", ignoreCase = true) ||
                        bike.bikeName.contains("Rikshaw", ignoreCase = true)
                "Car" -> bike.brand.contains("Car", ignoreCase = true) ||
                        bike.bikeName.contains("Car", ignoreCase = true) ||
                        bike.bikeName.contains("Cab", ignoreCase = true) ||
                        bike.bikeName.contains("WagonR", ignoreCase = true) ||
                        bike.bikeName.contains("Dzire", ignoreCase = true)
                else -> bike.brand.contains("Bike", ignoreCase = true) ||
                        bike.bikeName.contains("Raider", ignoreCase = true) ||
                        bike.bikeName.contains("Splendor", ignoreCase = true) ||
                        bike.bikeName.contains("Shine", ignoreCase = true) ||
                        bike.bikeName.contains("Pulsar", ignoreCase = true) ||
                        (!bike.bikeName.contains("Activa", ignoreCase = true) &&
                         !bike.bikeName.contains("Auto", ignoreCase = true) &&
                         !bike.bikeName.contains("Car", ignoreCase = true) &&
                         !bike.fuelType.contains("Electric", ignoreCase = true))
            }
        }
    }

    // New Vehicle Form State
    var newVehicleName by remember { mutableStateOf("") }
    var newRegNumber by remember { mutableStateOf("") }
    var newFuelType by remember { mutableStateOf("Petrol") }
    var newMileageText by remember { mutableStateOf("") }
    var newFuelPriceText by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    // Shift Form State
    val allPlatforms = listOf(
        "Uber", "Rapido", "Ola", "Swiggy",
        "Zomato", "Blinkit", "Porter", "Amazon", "Flipkart", "Other"
    )
    var selectedPlatforms by remember {
        mutableStateOf(setOf("Uber", "Swiggy", "Zomato", "Rapido"))
    }

    var startKmText by remember { mutableStateOf("") }
    var kmError by remember { mutableStateOf<String?>(null) }

    val shiftTypes = listOf("Morning ☀️", "Afternoon 🌤️", "Evening 🌙", "Night 🌌")
    var selectedShift by remember { mutableStateOf("Morning ☀️") }

    var targetEarningText by remember { mutableStateOf(String.format("%.0f", defaultGoal)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldGreenPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.SportsMotorsports,
                            contentDescription = null,
                            tint = EmeraldGreenPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "START DUTY SHIFT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Vehicle setup & shift parameters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STEP 1: SELECT VEHICLE TYPE FIRST
            if (selectedVehicleType == null) {
                Text(
                    text = "STEP 1: SELECT VEHICLE TYPE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 0.8.sp
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    VEHICLE_TYPES.forEach { vType ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    selectedVehicleType = vType
                                    newFuelType = vType.defaultFuel
                                    newMileageText = String.format("%.0f", vType.defaultMileage)
                                    newFuelPriceText = String.format("%.2f", vType.defaultPrice)

                                    val matching = filterVehiclesForType(vType.code)
                                    if (matching.isEmpty()) {
                                        showAddForm = true
                                        selectedBikeProfile = null
                                    } else {
                                        showAddForm = false
                                        selectedBikeProfile = matching.firstOrNull { it.isDefault } ?: matching.first()
                                    }
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp, MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = vType.icon,
                                    fontSize = 28.sp,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = vType.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = vType.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = EmeraldGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                // STEP 2 & 3: VEHICLE PROFILE SELECTED OR CREATION FORM
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = EmeraldGreenPrimary.copy(alpha = 0.08f)
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldGreenPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "VEHICLE TYPE: ${selectedVehicleType?.title}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldGreenDark
                            )

                            TextButton(
                                onClick = {
                                    selectedVehicleType = null
                                    selectedBikeProfile = null
                                    showAddForm = false
                                }
                            ) {
                                Text("Change Type 🔄", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldGreenPrimary)
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // IF SHOW ADD FORM OR NO VEHICLES EXIST FOR THIS TYPE
                        if (showAddForm) {
                            Text(
                                text = "➕ Add New Vehicle (${selectedVehicleType?.code})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = newVehicleName,
                                onValueChange = { newVehicleName = it; formError = null },
                                label = { Text("Vehicle Name *") },
                                placeholder = { Text("e.g. Honda Activa 6G") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = newRegNumber,
                                onValueChange = { newRegNumber = it },
                                label = { Text("Registration Number (Optional)") },
                                placeholder = { Text("e.g. MH-02-CB-1234") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Fuel Type", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("Petrol", "Diesel", "CNG", "Electric").forEach { ft ->
                                    FilterChip(
                                        selected = newFuelType == ft,
                                        onClick = { newFuelType = ft },
                                        label = { Text(ft, fontSize = 12.sp) },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newMileageText,
                                    onValueChange = { newMileageText = it },
                                    label = { Text("Mileage (KM/L or KM/Chg)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )

                                OutlinedTextField(
                                    value = newFuelPriceText,
                                    onValueChange = { newFuelPriceText = it },
                                    label = { Text("Fuel Price (₹/L)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }

                            if (formError != null) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = formError!!, color = ExpenseRed, style = MaterialTheme.typography.bodySmall)
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    if (newVehicleName.isBlank()) {
                                        formError = "Vehicle Name is required."
                                        return@Button
                                    }
                                    val mileageVal = newMileageText.toDoubleOrNull() ?: selectedVehicleType?.defaultMileage ?: 0.0
                                    val priceVal = newFuelPriceText.toDoubleOrNull() ?: selectedVehicleType?.defaultPrice ?: 0.0
                                    val regVal = newRegNumber.trim()

                                    val created = BikeProfile(
                                        bikeName = newVehicleName.trim(),
                                        brand = selectedVehicleType?.code ?: "Bike",
                                        model = selectedVehicleType?.subtitle ?: "",
                                        registrationNumber = regVal.trim(),
                                        fuelType = newFuelType,
                                        averageMileage = mileageVal,
                                        currentFuelPrice = priceVal,
                                        isDefault = true
                                    )

                                    onAddNewVehicle(created)
                                    selectedBikeProfile = created
                                    showAddForm = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary)
                            ) {
                                Text("💾 SAVE VEHICLE & SELECT", fontWeight = FontWeight.Bold)
                            }
                        } else if (selectedBikeProfile != null) {
                            // STEP 3: DISPLAY SELECTED VEHICLE
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldGreenPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(selectedVehicleType?.icon ?: "🏍", fontSize = 22.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedBikeProfile!!.bikeName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${selectedBikeProfile!!.registrationNumber} • ${selectedBikeProfile!!.fuelType}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                    Text(
                                        text = "Mileage: ${String.format("%.0f", selectedBikeProfile!!.averageMileage)} KM/L • ₹${String.format("%.1f", selectedBikeProfile!!.currentFuelPrice)}/L",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldGreenDark
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (savedBikes.size > 1) {
                                    OutlinedButton(
                                        onClick = { showChangePicker = !showChangePicker },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Change Vehicle", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        showAddForm = true
                                        newVehicleName = ""
                                        newRegNumber = ""
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("+ Add New", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (showChangePicker) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    savedBikes.forEach { bike ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (bike.id == selectedBikeProfile?.id) EmeraldGreenPrimary.copy(alpha = 0.2f)
                                                    else MaterialTheme.colorScheme.surface
                                                )
                                                .clickable {
                                                    selectedBikeProfile = bike
                                                    showChangePicker = false
                                                }
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(bike.bikeName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                            Spacer(modifier = Modifier.weight(1f))
                                            Text(bike.registrationNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // STEP 4: CONTINUE WITH SHIFT PARAMETERS
                if (!showAddForm && selectedBikeProfile != null) {
                    Spacer(modifier = Modifier.height(20.dp))

                    // 0. DUTY START DATE & TIME CONFIRMATION 📅⏰
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📅 START DUTY DATE & TIME",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    letterSpacing = 0.8.sp
                                )
                                Text(
                                    text = "Auto-set",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldGreenPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Date Chip
                                Surface(
                                    onClick = {
                                        val cal = Calendar.getInstance().apply { timeInMillis = dutyStartTimestamp }
                                        DatePickerDialog(
                                            context,
                                            { _, y, m, d ->
                                                cal.set(Calendar.YEAR, y)
                                                cal.set(Calendar.MONTH, m)
                                                cal.set(Calendar.DAY_OF_MONTH, d)
                                                dutyStartTimestamp = cal.timeInMillis
                                            },
                                            cal.get(Calendar.YEAR),
                                            cal.get(Calendar.MONTH),
                                            cal.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = EmeraldGreenPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Start Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                            Text(
                                                text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(dutyStartTimestamp)),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Start Time Chip
                                Surface(
                                    onClick = {
                                        val cal = Calendar.getInstance().apply { timeInMillis = dutyStartTimestamp }
                                        TimePickerDialog(
                                            context,
                                            { _, h, min ->
                                                cal.set(Calendar.HOUR_OF_DAY, h)
                                                cal.set(Calendar.MINUTE, min)
                                                dutyStartTimestamp = cal.timeInMillis
                                            },
                                            cal.get(Calendar.HOUR_OF_DAY),
                                            cal.get(Calendar.MINUTE),
                                            false
                                        ).show()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = EmeraldGreenPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text("Start Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                            Text(
                                                text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(dutyStartTimestamp)),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 1. WORKING PLATFORMS 🚖
                    Text(
                        text = "🚖 WORKING PLATFORMS (SELECT MULTIPLE)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allPlatforms.forEach { platform ->
                            val isChecked = selectedPlatforms.contains(platform)
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isChecked) TealSecondary.copy(alpha = 0.15f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isChecked) TealSecondary else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedPlatforms = if (isChecked) {
                                            selectedPlatforms - platform
                                        } else {
                                            selectedPlatforms + platform
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = {
                                        selectedPlatforms = if (it) {
                                            selectedPlatforms + platform
                                        } else {
                                            selectedPlatforms - platform
                                        }
                                    },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = TealSecondary,
                                        checkmarkColor = Color.White
                                    ),
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = platform,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isChecked) TealSecondary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. START ODOMETER 🛣
                    Text(
                        text = "🛣 START ODOMETER (KM)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = startKmText,
                        onValueChange = {
                            startKmText = it
                            kmError = null
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        label = { Text("Start Odometer (KM) *") },
                        placeholder = { Text("Enter current odometer (e.g. 45231)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = kmError != null,
                        supportingText = {
                            if (kmError != null) {
                                Text(text = kmError!!, color = ExpenseRed)
                            } else if (lastEndKm > 0) {
                                Text("Last End Odometer: ${String.format("%.0f", lastEndKm)} KM")
                            } else {
                                Text("Enter current odometer (e.g. 45231)")
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldGreenPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. SHIFT TYPE ⏰
                    Text(
                        text = "⏰ SHIFT TYPE (OPTIONAL)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        shiftTypes.forEach { shift ->
                            val isSelected = shift == selectedShift
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedShift = shift },
                                label = {
                                    Text(
                                        text = shift,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EmeraldGreenPrimary.copy(alpha = 0.18f),
                                    selectedLabelColor = EmeraldGreenDark
                                ),
                                shape = RoundedCornerShape(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 4. EARNING GOAL TARGET 🎯
                    Text(
                        text = "🎯 TODAY'S EARNING TARGET (₹)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = targetEarningText,
                        onValueChange = { targetEarningText = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        leadingIcon = { Text("₹", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldGreenPrimary) },
                        label = { Text("Target Goal") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // START BUTTON 🟢
                    val buttonGradient = Brush.horizontalGradient(
                        colors = listOf(EmeraldGreenPrimary, TealSecondary)
                    )

                    Button(
                        onClick = {
                            val parsedStartKm = startKmText.toDoubleOrNull()
                            if (parsedStartKm == null || parsedStartKm <= 0) {
                                kmError = "Please enter current odometer reading."
                                return@Button
                            }
                            if (lastEndKm > 0 && parsedStartKm < lastEndKm) {
                                kmError = "Start odometer cannot be less than your last recorded odometer."
                                return@Button
                            }

                            val targetGoal = targetEarningText.toDoubleOrNull() ?: defaultGoal
                            val bikeNameWithReg = "${selectedBikeProfile!!.bikeName} (${selectedBikeProfile!!.registrationNumber})"

                            onStartDuty(
                                bikeNameWithReg,
                                selectedPlatforms.toList(),
                                parsedStartKm,
                                selectedShift,
                                targetGoal,
                                dutyStartTimestamp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(buttonGradient),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "START DUTY SHIFT NOW 🟢",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}
