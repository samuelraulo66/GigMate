package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SheetState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProfile
import com.example.ui.theme.EmeraldGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBikeSheet(
    sheetState: SheetState,
    initialBike: BikeProfile? = null,
    onSaveBike: (BikeProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var vehicleType by remember { mutableStateOf(initialBike?.vehicleType ?: "Bike") }
    var bikeName by remember { mutableStateOf(initialBike?.bikeName ?: "") }
    var brand by remember { mutableStateOf(initialBike?.brand ?: "") }
    var model by remember { mutableStateOf(initialBike?.model ?: "") }
    var registrationNumber by remember { mutableStateOf(initialBike?.registrationNumber ?: "") }
    var yearStr by remember { mutableStateOf(initialBike?.year?.toString() ?: "2024") }

    val vehicleTypeOptions = listOf(
        Triple("Bike", "🏍", "Bike"),
        Triple("Scooty", "🛵", "Scooty"),
        Triple("Auto", "🛺", "Auto"),
        Triple("Car", "🚗", "Car"),
        Triple("EV", "⚡", "EV")
    )

    // Allowed fuel types based on vehicle type
    val allowedFuelTypes = remember(vehicleType) {
        when (vehicleType) {
            "Scooty" -> listOf("Petrol")
            "Auto" -> listOf("Petrol", "Diesel", "CNG")
            "Car" -> listOf("Petrol", "Diesel", "CNG", "Electric")
            "EV" -> listOf("Electric")
            else -> listOf("Petrol", "Diesel") // Bike
        }
    }

    var fuelType by remember {
        mutableStateOf(
            if (initialBike != null && allowedFuelTypes.contains(initialBike.fuelType)) initialBike.fuelType
            else allowedFuelTypes.first()
        )
    }

    val isEV = vehicleType == "EV" || fuelType == "Electric"

    var mileageStr by remember {
        mutableStateOf(
            if (initialBike != null && initialBike.averageMileage > 0) initialBike.averageMileage.toString() else ""
        )
    }
    var tankCapStr by remember { mutableStateOf(if (initialBike != null && initialBike.fuelTankCapacity > 0) initialBike.fuelTankCapacity.toString() else "") }
    var odometerStr by remember { mutableStateOf(initialBike?.currentOdometer?.toString() ?: "") }
    var fuelPriceStr by remember {
        mutableStateOf(
            if (initialBike != null && initialBike.currentFuelPrice > 0) initialBike.currentFuelPrice.toString() else ""
        )
    }
    var isDefault by remember { mutableStateOf(initialBike?.isDefault ?: true) }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DirectionsBike,
                        contentDescription = null,
                        tint = EmeraldGreenPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (initialBike == null) "Add New Bike" else "Edit Bike Profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Vehicle Type Selector
            Text(
                text = "VEHICLE TYPE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                vehicleTypeOptions.forEach { option ->
                    val isSelected = vehicleType == option.first
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                color = if (isSelected) EmeraldGreenPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                vehicleType = option.first
                                val newAllowed = when (option.first) {
                                    "Scooty" -> listOf("Petrol")
                                    "Auto" -> listOf("Petrol", "Diesel", "CNG")
                                    "Car" -> listOf("Petrol", "Diesel", "CNG", "Electric")
                                    "EV" -> listOf("Electric")
                                    else -> listOf("Petrol", "Diesel")
                                }
                                fuelType = newAllowed.first()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = option.second, fontSize = 16.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.third,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Preset / Fields
            OutlinedTextField(
                value = bikeName,
                onValueChange = { bikeName = it },
                label = { Text("Vehicle Name / Nickname *") },
                placeholder = { Text("e.g. Honda Activa 6G / Ola S1 Pro / Swift") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand") },
                    placeholder = { Text("e.g. Honda / Ather / Tata") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model") },
                    placeholder = { Text("e.g. Activa / 450X / Nexon") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = registrationNumber,
                    onValueChange = { registrationNumber = it.uppercase() },
                    label = { Text("Registration No.") },
                    placeholder = { Text("e.g. MH-02-CB-1234") },
                    modifier = Modifier.weight(1.2f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = yearStr,
                    onValueChange = { yearStr = it },
                    label = { Text("Year") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(0.8f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fuel Type Selector
            if (allowedFuelTypes.size > 1) {
                Text(
                    text = "FUEL TYPE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allowedFuelTypes.forEach { type ->
                        val isSelected = fuelType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) EmeraldGreenPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { fuelType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = type,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = mileageStr,
                    onValueChange = { mileageStr = it },
                    label = { Text(if (isEV) "Range (KM/Chg)" else "Mileage (KM/L)") },
                    placeholder = { Text(if (isEV) "e.g. 120" else "e.g. 50") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = tankCapStr,
                    onValueChange = { tankCapStr = it },
                    label = { Text(if (isEV) "Battery (kWh)" else "Tank (L) [Opt]") },
                    placeholder = { Text(if (isEV) "e.g. 15" else "e.g. 10") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = odometerStr,
                    onValueChange = { odometerStr = it },
                    label = { Text("Odometer (KM)") },
                    placeholder = { Text("e.g. 12500") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = fuelPriceStr,
                    onValueChange = { fuelPriceStr = it },
                    label = { Text(if (isEV) "Unit Price (₹/kWh)" else "Fuel Price (₹/L)") },
                    placeholder = { Text(if (isEV) "e.g. 12.00" else "e.g. 100.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Default Bike Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Set as Default Vehicle",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Auto-selected for daily duty sessions",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
                Switch(
                    checked = isDefault,
                    onCheckedChange = { isDefault = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = EmeraldGreenPrimary)
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (bikeName.isBlank()) {
                        errorMessage = "Please enter vehicle name"
                        return@Button
                    }
                    val yr = yearStr.toIntOrNull() ?: 2024
                    val odo = odometerStr.toDoubleOrNull() ?: 0.0
                    val mileage = mileageStr.toDoubleOrNull() ?: 0.0
                    val tankCap = tankCapStr.toDoubleOrNull() ?: 10.0
                    val fuelPrice = fuelPriceStr.toDoubleOrNull() ?: 0.0

                    if (mileage <= 0) {
                        errorMessage = if (isEV) "Please enter your vehicle range (KM/charge)." else "Please enter your vehicle average mileage (KM/L)."
                        return@Button
                    }
                    if (fuelPrice <= 0) {
                        errorMessage = if (isEV) "Please enter charging cost per kWh." else "Please enter current fuel price per Litre."
                        return@Button
                    }
                    if (odo < 0) {
                        errorMessage = "Odometer reading cannot be negative."
                        return@Button
                    }

                    val record = (initialBike ?: BikeProfile()).copy(
                        bikeName = bikeName,
                        brand = brand,
                        model = model,
                        registrationNumber = registrationNumber,
                        year = yr,
                        fuelType = if (isEV) "Electric" else fuelType,
                        averageMileage = mileage,
                        fuelTankCapacity = tankCap,
                        currentOdometer = odo,
                        currentFuelPrice = fuelPrice,
                        isDefault = isDefault,
                        vehicleType = vehicleType
                    )
                    onSaveBike(record)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreenPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "SAVE BIKE PROFILE", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
