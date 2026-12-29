package com.example.ui.components

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetState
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
import com.example.data.MaintenanceRecord
import com.example.ui.theme.EmeraldGreenPrimary

import com.example.ui.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddMaintenanceSheet(
    sheetState: SheetState,
    bikes: List<BikeProfile>,
    initialRecord: MaintenanceRecord? = null,
    onSaveMaintenance: (MaintenanceRecord) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current

    var selectedBikeName by remember {
        mutableStateOf(initialRecord?.bikeName ?: bikes.firstOrNull { it.isDefault }?.bikeName ?: bikes.firstOrNull()?.bikeName ?: "My Vehicle")
    }

    val selectedBike = remember(selectedBikeName, bikes) {
        bikes.firstOrNull { it.bikeName == selectedBikeName } ?: bikes.firstOrNull()
    }
    val vType = selectedBike?.vehicleType ?: "Bike"
    val isEv = vType.contains("EV", ignoreCase = true) || selectedBike?.fuelType?.contains("EV", ignoreCase = true) == true || selectedBike?.fuelType?.contains("Electric", ignoreCase = true) == true

    val categories = remember(vType, isEv, strings) {
        when {
            isEv -> listOf(
                strings.batteryCheck,
                strings.chargerCheck,
                strings.generalService,
                strings.tyreChange,
                strings.brakePads,
                strings.vehicleWash,
                "🛠 Other Repairs"
            )
            vType.equals("Auto", ignoreCase = true) -> listOf(
                strings.engineOil,
                strings.generalService,
                strings.permitRenewal,
                strings.fitnessTest,
                strings.tyreChange,
                strings.brakePads,
                strings.vehicleWash,
                "🛠 Other Repairs"
            )
            vType.equals("Car", ignoreCase = true) -> listOf(
                strings.engineOil,
                strings.acService,
                strings.generalService,
                strings.permitRenewal,
                strings.tyreChange,
                strings.brakePads,
                strings.vehicleWash,
                "🛠 Other Repairs"
            )
            else -> listOf(
                strings.engineOil,
                strings.chainService,
                strings.generalService,
                strings.tyreChange,
                strings.brakePads,
                strings.batteryCheck,
                strings.vehicleWash,
                "🛠 Other Repairs"
            )
        }
    }

    var serviceType by remember(categories) { mutableStateOf(initialRecord?.serviceType ?: categories.first()) }
    var costStr by remember { mutableStateOf(initialRecord?.cost?.let { if (it > 0) it.toString() else "" } ?: "") }
    var odometerStr by remember { mutableStateOf(initialRecord?.odometerKm?.let { if (it > 0) it.toString() else "" } ?: "") }
    var workshopName by remember { mutableStateOf(initialRecord?.workshopName ?: "") }
    var notes by remember { mutableStateOf(initialRecord?.notes ?: "") }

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
                        imageVector = Icons.Default.Build,
                        contentDescription = null,
                        tint = Color(0xFF06B6D4)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (initialRecord == null) "${strings.addMaintenance} (${vType})" else "${strings.edit} ${strings.maintenanceCost}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bike Selector if multiple bikes exist
            if (bikes.size > 1) {
                Text(
                    text = "SELECT BIKE",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bikes.forEach { bike ->
                        val isSelected = selectedBikeName == bike.bikeName
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isSelected) Color(0xFF06B6D4) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { selectedBikeName = bike.bikeName }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = bike.bikeName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Categories Grid
            Text(
                text = "SERVICE TYPE",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                categories.forEach { cat ->
                    val isSelected = serviceType == cat
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) Color(0xFF06B6D4) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { serviceType = cat }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = costStr,
                    onValueChange = { costStr = it },
                    label = { Text("Cost (₹) *") },
                    placeholder = { Text("e.g. 450") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = odometerStr,
                    onValueChange = { odometerStr = it },
                    label = { Text("Odometer KM") },
                    placeholder = { Text("e.g. 45231") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = workshopName,
                onValueChange = { workshopName = it },
                label = { Text("Workshop / Garage Name") },
                placeholder = { Text("e.g. Motul Authorized Care") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (Optional)") },
                placeholder = { Text("Oil model, parts changed, warranty, etc.") },
                modifier = Modifier.fillMaxWidth()
            )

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
                    val cost = costStr.toDoubleOrNull()
                    if (cost == null || cost <= 0) {
                        errorMessage = "Please enter valid service cost"
                        return@Button
                    }
                    val odo = odometerStr.toDoubleOrNull() ?: 0.0

                    val record = (initialRecord ?: MaintenanceRecord()).copy(
                        bikeName = selectedBikeName,
                        serviceType = serviceType,
                        cost = cost,
                        odometerKm = odo,
                        workshopName = workshopName,
                        notes = notes,
                        dateTimestamp = initialRecord?.dateTimestamp ?: System.currentTimeMillis()
                    )
                    onSaveMaintenance(record)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "SAVE MAINTENANCE RECORD", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
