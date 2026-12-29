package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.Speed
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.example.data.BikeProfile
import com.example.data.TransactionRecord
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.WarningOrange

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FuelFillSheet(
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    lastKnownOdometer: Double = 0.0,
    editingRecord: TransactionRecord? = null,
    currentBike: BikeProfile? = null,
    onDismiss: () -> Unit,
    onSaveFuel: (TransactionRecord) -> Unit
) {
    val strings = LocalAppStrings.current

    val vehicleType = currentBike?.vehicleType ?: "Bike"
    val isEVVehicle = vehicleType == "EV" || currentBike?.fuelType == "Electric" || editingRecord?.fuelType == "Electric Charging"

    // Allowed fuel options based on vehicle type
    val allowedFuelTypes = remember(vehicleType, currentBike?.fuelType, isEVVehicle) {
        if (isEVVehicle) {
            listOf("Electric Charging")
        } else {
            when (vehicleType) {
                "Scooty" -> listOf("Petrol")
                "Auto" -> listOf("Petrol", "Diesel", "CNG")
                "Car" -> listOf("Petrol", "Diesel", "CNG", "Electric Charging")
                else -> listOf("Petrol", "Diesel") // Bike
            }
        }
    }

    val initialFuelType = editingRecord?.fuelType ?: if (isEVVehicle) "Electric Charging" else currentBike?.fuelType ?: allowedFuelTypes.first()
    var fuelType by remember { mutableStateOf(if (allowedFuelTypes.contains(initialFuelType)) initialFuelType else allowedFuelTypes.first()) }

    val context = LocalContext.current
    var fuelTimestamp by remember { mutableStateOf(editingRecord?.timestamp ?: System.currentTimeMillis()) }

    var fuelStation by remember { mutableStateOf(editingRecord?.fuelStation ?: if (isEVVehicle) "Tata Power EV" else "IndianOil") }
    var amountText by remember { mutableStateOf(editingRecord?.let { if (it.amount > 0) it.amount.toString() else "" } ?: "") }
    var litresText by remember { mutableStateOf(editingRecord?.let { if (it.litres > 0) it.litres.toString() else "" } ?: "") }
    var batteryText by remember { mutableStateOf("") }
    var odometerText by remember { mutableStateOf(editingRecord?.let { if (it.odometer > 0) String.format("%.0f", it.odometer) else "" } ?: if (lastKnownOdometer > 0) String.format("%.0f", lastKnownOdometer) else "") }
    var paymentMethod by remember { mutableStateOf(editingRecord?.paymentMethod ?: "UPI") }
    var notesText by remember { mutableStateOf(editingRecord?.notes ?: "") }
    var formError by remember { mutableStateOf<String?>(null) }

    val isCharging = fuelType == "Electric Charging" || isEVVehicle

    val amountVal = amountText.toDoubleOrNull() ?: 0.0
    val litresVal = litresText.toDoubleOrNull() ?: 0.0
    val calculatedPricePerUnit = if (litresVal > 0) amountVal / litresVal else 0.0

    val stationSuggestions = remember(isCharging) {
        if (isCharging) {
            listOf("Tata Power EV", "Jio-bp pulse", "Ather Grid", "Home Charger", "Zeon", "PlugNGo")
        } else {
            listOf("IndianOil", "HPCL", "BPCL", "Jio-bp", "Shell", "Nayara")
        }
    }

    val paymentOptions = listOf("Cash", "UPI", "Card", "Wallet")

    val primaryThemeColor = if (isCharging) EmeraldGreenPrimary else WarningOrange

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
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
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryThemeColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isCharging) "🔋" else "⛽",
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (editingRecord != null) {
                                if (isCharging) "Edit Charging Record" else "Edit Fuel Record"
                            } else {
                                if (isCharging) "Charging Entry" else "Fuel Fill Entry"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isCharging) "Track EV charging cost, units (kWh) & station" else "Track fuel expense & price per litre",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 1. Fuel / Charging Type Options (If vehicle supports multiple fuel options)
            if (allowedFuelTypes.size > 1) {
                Text(
                    text = "FUEL TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allowedFuelTypes.forEach { type ->
                        val isSelected = type == fuelType
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) primaryThemeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    1.dp,
                                    if (isSelected) primaryThemeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable {
                                    fuelType = type
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (type) {
                                    "Petrol" -> "⛽ Petrol"
                                    "Diesel" -> "🛢 Petrol/Diesel"
                                    "CNG" -> "💨 CNG"
                                    else -> "⚡ Electric"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (isSelected) primaryThemeColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // 2. Amount & Quantity/Units Inputs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Amount / Cost Input
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCharging) "CHARGING COST (₹)" else "AMOUNT (₹)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            formError = null
                        },
                        placeholder = { Text(if (isCharging) "150" else "350", color = MaterialTheme.colorScheme.outline) },
                        prefix = { Text("₹ ", color = primaryThemeColor, fontWeight = FontWeight.Bold) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = formError != null,
                        supportingText = {
                            if (formError != null) {
                                Text(text = formError!!, color = ExpenseRed)
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryThemeColor,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Litres / Units Input
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            isCharging -> "UNITS (kWh)"
                            fuelType == "CNG" -> "QUANTITY (KG)"
                            else -> "LITRES (L)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = litresText,
                        onValueChange = { litresText = it },
                        placeholder = { Text(if (isCharging) "15" else "3.38", color = MaterialTheme.colorScheme.outline) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = primaryThemeColor,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Auto-calculated Price per Unit / Litre Box
            if (calculatedPricePerUnit > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = primaryThemeColor.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isCharging) "Cost per Unit (kWh):" else "Auto Price per Litre / KG:",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isCharging) String.format("₹%.2f / kWh", calculatedPricePerUnit) else String.format("₹%.2f / L", calculatedPricePerUnit),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = primaryThemeColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Extra for EV: Battery % (Optional)
            if (isCharging) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BATTERY % (OPTIONAL)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = batteryText,
                            onValueChange = { batteryText = it },
                            placeholder = { Text("e.g. 80%", color = MaterialTheme.colorScheme.outline) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryThemeColor,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CURRENT ODOMETER (KM)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = odometerText,
                            onValueChange = { odometerText = it },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.outline
                                )
                            },
                            placeholder = { Text("e.g. 12500", color = MaterialTheme.colorScheme.outline) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = primaryThemeColor,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                // 3. Current Odometer Input for Fuel
                Text(
                    text = "CURRENT ODOMETER (KM)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    },
                    placeholder = { Text("e.g. 45231", color = MaterialTheme.colorScheme.outline) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = primaryThemeColor,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // 4. Station Suggestions
            Text(
                text = if (isCharging) "CHARGING STATION / VENDOR" else "FUEL STATION / VENDOR",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                stationSuggestions.forEach { st ->
                    val isSelected = st == fuelStation
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) primaryThemeColor.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) primaryThemeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { fuelStation = st }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = st,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primaryThemeColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Payment Method
            Text(
                text = "PAYMENT METHOD",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                paymentOptions.forEach { method ->
                    val isSelected = method == paymentMethod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) EmeraldGreenPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                1.dp,
                                if (isSelected) EmeraldGreenPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { paymentMethod = method }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = method,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) EmeraldGreenPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 6. Notes (Optional)
            OutlinedTextField(
                value = notesText,
                onValueChange = { notesText = it },
                label = { Text(if (isCharging) "Notes (e.g. Fast Charging, Ather Grid)" else "Notes (e.g. Tank full, IndianOil Cuttack Rd)") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = primaryThemeColor,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // DATE & TIME SELECTION 📅⏰
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isCharging) "📅 CHARGING DATE & TIME" else "📅 FUEL FILL DATE & TIME",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = fuelTimestamp }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        cal.set(Calendar.YEAR, y)
                                        cal.set(Calendar.MONTH, m)
                                        cal.set(Calendar.DAY_OF_MONTH, d)
                                        fuelTimestamp = cal.timeInMillis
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
                                    tint = primaryThemeColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(fuelTimestamp)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = fuelTimestamp }
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        cal.set(Calendar.HOUR_OF_DAY, h)
                                        cal.set(Calendar.MINUTE, min)
                                        fuelTimestamp = cal.timeInMillis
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
                                    tint = primaryThemeColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text(
                                        text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(fuelTimestamp)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Save Button
            Button(
                onClick = {
                    if (amountVal <= 0) {
                        formError = if (isCharging) "Please enter a valid charging cost greater than 0." else "Please enter a valid fuel amount greater than 0."
                        return@Button
                    }
                    var notesSummary = notesText.ifEmpty {
                        if (isCharging) {
                            if (litresVal > 0) String.format("%.1f kWh @ %s", litresVal, fuelStation) else fuelStation
                        } else {
                            if (litresVal > 0) String.format("%.2f L @ %s", litresVal, fuelStation) else fuelStation
                        }
                    }
                    if (batteryText.isNotBlank()) {
                        notesSummary += " (Battery: ${batteryText.replace("%", "")}%)"
                    }

                    val record = TransactionRecord(
                        id = editingRecord?.id ?: 0,
                        type = "FUEL",
                        amount = amountVal,
                        category = if (isCharging) "Charging" else "Fuel ($fuelType)",
                        platform = fuelStation,
                        paymentMethod = paymentMethod,
                        notes = notesSummary,
                        timestamp = fuelTimestamp,
                        fuelType = if (isCharging) "Electric Charging" else fuelType,
                        fuelStation = fuelStation,
                        litres = litresVal,
                        pricePerLitre = calculatedPricePerUnit,
                        odometer = odometerText.toDoubleOrNull() ?: lastKnownOdometer
                    )
                    onSaveFuel(record)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryThemeColor,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (editingRecord != null) {
                        if (isCharging) "UPDATE CHARGING ENTRY" else "UPDATE FUEL ENTRY"
                    } else {
                        if (isCharging) "SAVE CHARGING ENTRY" else "SAVE FUEL FILL"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
