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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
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
import com.example.data.DutySession
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EndDutyBottomSheet(
    sheetState: SheetState,
    activeDutySession: DutySession,
    activeBike: BikeProfile = BikeProfile(),
    todayRevenue: Double,
    todayExpenses: Double,
    todayFuelCost: Double,
    onDismiss: () -> Unit,
    onConfirmEndDuty: (endKm: Double, finalFuelCost: Double, endTimeMs: Long) -> Unit
) {
    val context = LocalContext.current
    var endDutyTimestamp by remember { mutableStateOf(System.currentTimeMillis()) }

    val startKm = activeDutySession.startKm
    val estimatedEndKm = startKm + activeDutySession.distanceKm

    var endKmText by remember { mutableStateOf(if (estimatedEndKm > 0) String.format("%.0f", estimatedEndKm) else "") }
    var kmError by remember { mutableStateOf<String?>(null) }
    var showZeroDistanceDialog by remember { mutableStateOf(false) }
    var showHighDistanceDialog by remember { mutableStateOf(false) }
    var confirmedZeroDist by remember { mutableStateOf(false) }
    var confirmedHighDist by remember { mutableStateOf(false) }

    val parsedEndKm = endKmText.toDoubleOrNull() ?: estimatedEndKm
    val distanceTravelled = (parsedEndKm - startKm).coerceAtLeast(0.0)

    val mileage = if (activeBike.averageMileage > 0) activeBike.averageMileage else 0.0
    val fuelPrice = if (activeBike.currentFuelPrice > 0) activeBike.currentFuelPrice else 0.0
    val hasValidMileageAndPrice = mileage > 0 && fuelPrice > 0
    val estFuelUsedL = if (mileage > 0) distanceTravelled / mileage else 0.0
    val estFuelCost = if (hasValidMileageAndPrice) estFuelUsedL * fuelPrice else 0.0

    var userEditedFuelCostText by remember { mutableStateOf<String?>(null) }
    val currentFuelCostInput = userEditedFuelCostText ?: String.format("%.2f", estFuelCost)
    val finalFuelCost = currentFuelCostInput.toDoubleOrNull() ?: estFuelCost

    val elapsedTimeMs = (endDutyTimestamp - activeDutySession.startTime).coerceAtLeast(0L)
    val workingHours = elapsedTimeMs / 3600000.0
    val hoursInt = elapsedTimeMs / 3600000
    val minutesInt = (elapsedTimeMs % 3600000) / 60000

    val formattedDuration = if (hoursInt > 0) "${hoursInt}h ${minutesInt}m" else "${minutesInt}m"

    val totalExpensesWithShiftFuel = todayExpenses + finalFuelCost
    val todayProfit = todayRevenue - totalExpensesWithShiftFuel
    val costPerKm = if (distanceTravelled > 0) totalExpensesWithShiftFuel / distanceTravelled else 0.0
    val profitPerKm = if (distanceTravelled > 0) todayProfit / distanceTravelled else 0.0
    val earningsPerHour = if (workingHours > 0) todayRevenue / workingHours else 0.0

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
                            .background(ExpenseRed.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = null,
                            tint = ExpenseRed,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "END DUTY SHIFT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Enter Final Odometer to calculate shift metrics",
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

            Spacer(modifier = Modifier.height(20.dp))

            // 0. DUTY END DATE & TIME 📅⏰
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
                            text = "🏁 END DUTY DATE & TIME",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = "Started: ${SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(activeDutySession.startTime))}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // End Date Chip
                        Surface(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = endDutyTimestamp }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        cal.set(Calendar.YEAR, y)
                                        cal.set(Calendar.MONTH, m)
                                        cal.set(Calendar.DAY_OF_MONTH, d)
                                        endDutyTimestamp = cal.timeInMillis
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
                                    tint = ExpenseRed
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("End Date", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text(
                                        text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(endDutyTimestamp)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // End Time Chip
                        Surface(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = endDutyTimestamp }
                                TimePickerDialog(
                                    context,
                                    { _, h, min ->
                                        cal.set(Calendar.HOUR_OF_DAY, h)
                                        cal.set(Calendar.MINUTE, min)
                                        endDutyTimestamp = cal.timeInMillis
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
                                    tint = ExpenseRed
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("End Time", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, fontSize = 10.sp)
                                    Text(
                                        text = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(endDutyTimestamp)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 1. ODOMETER INPUT FIELD 🛣
            Text(
                text = "🛣 ENTER END ODOMETER (KM)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = endKmText,
                onValueChange = {
                    endKmText = it
                    kmError = null
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = ExpenseRed
                    )
                },
                label = { Text("Final Meter Reading") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = kmError != null,
                supportingText = {
                    if (kmError != null) {
                        Text(text = kmError!!, color = ExpenseRed)
                    } else {
                        Text("Start Odometer: ${String.format("%.0f", startKm)} KM")
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ExpenseRed,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            val isEV = activeBike.vehicleType == "EV" || activeBike.fuelType == "Electric"

            // 2. AUTOMATIC FUEL / CHARGING CALCULATION ⛽/⚡
            Text(
                text = if (isEV) "⚡ AUTOMATIC ENERGY INTELLIGENCE" else "⛽ AUTOMATIC FUEL INTELLIGENCE",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = currentFuelCostInput,
                onValueChange = { userEditedFuelCostText = it },
                label = { Text(if (isEV) "Estimated Charging Cost (Editable ₹)" else "Estimated Fuel Cost (Editable ₹)") },
                leadingIcon = {
                    Text(
                        text = "₹",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 12.dp, end = 4.dp)
                    )
                },
                supportingText = {
                    if (!hasValidMileageAndPrice) {
                        Text("Please add your vehicle mileage/range to calculate fuel or charging cost.", color = MaterialTheme.colorScheme.error)
                    } else if (isEV) {
                        Text("Calculated: ${String.format("%.1f", distanceTravelled)} km ÷ ${String.format("%.0f", mileage)} km/Chg = ${String.format("%.2f", estFuelUsedL)} kWh @ ₹${String.format("%.1f", fuelPrice)}/kWh")
                    } else {
                        Text("Calculated: ${String.format("%.1f", distanceTravelled)} km ÷ ${String.format("%.0f", mileage)} km/L = ${String.format("%.2f", estFuelUsedL)} L @ ₹${String.format("%.1f", fuelPrice)}/L")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 3. SHIFT SUMMARY CARD 📊
            Text(
                text = "📊 SHIFT PERFORMANCE SUMMARY",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryRow(
                        label = "Distance Travelled",
                        value = String.format("%.1f KM", distanceTravelled),
                        highlightColor = EmeraldGreenPrimary
                    )
                    SummaryRow(
                        label = if (isEV) "Estimated Energy Used" else "Estimated Fuel Used",
                        value = if (isEV) String.format("%.2f kWh", estFuelUsedL) else String.format("%.2f L", estFuelUsedL),
                        highlightColor = AnalyticsPurple
                    )
                    SummaryRow(
                        label = if (isEV) "Shift Charging Cost" else "Shift Fuel Cost",
                        value = String.format("₹%.2f", finalFuelCost),
                        highlightColor = ExpenseRed,
                        isBold = true
                    )
                    SummaryRow(
                        label = "Total Shift Time",
                        value = formattedDuration,
                        highlightColor = MaterialTheme.colorScheme.onSurface
                    )
                    SummaryRow(
                        label = "Today's Revenue",
                        value = String.format("₹%.2f", todayRevenue),
                        highlightColor = SuccessGreen
                    )
                    SummaryRow(
                        label = "Today's Expenses & Fuel",
                        value = String.format("₹%.2f", totalExpensesWithShiftFuel),
                        highlightColor = ExpenseRed
                    )
                    SummaryRow(
                        label = "Today's Net Profit",
                        value = String.format("₹%.2f", todayProfit),
                        highlightColor = if (todayProfit >= 0) EmeraldGreenDark else ExpenseRed,
                        isBold = true
                    )
                    SummaryRow(
                        label = "Operating Cost / KM",
                        value = String.format("₹%.2f / km", costPerKm),
                        highlightColor = MaterialTheme.colorScheme.outline
                    )
                    SummaryRow(
                        label = "Profit / KM",
                        value = String.format("₹%.2f / km", profitPerKm),
                        highlightColor = if (profitPerKm >= 0) EmeraldGreenDark else ExpenseRed,
                        isBold = true
                    )

                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // CONFIRM END DUTY BUTTON 🛑
            Button(
                onClick = {
                    if (endDutyTimestamp < activeDutySession.startTime) {
                        kmError = "End Date/Time cannot be earlier than Start Date/Time."
                        return@Button
                    }
                    val parsed = endKmText.toDoubleOrNull()
                    if (parsed == null || parsed < startKm) {
                        kmError = "End Odometer cannot be less than Start Odometer (${startKm.toInt()} KM)."
                        return@Button
                    }
                    val dist = parsed - startKm

                    if (dist == 0.0 && !confirmedZeroDist) {
                        showZeroDistanceDialog = true
                        return@Button
                    }

                    if (dist > 800.0 && !confirmedHighDist) {
                        showHighDistanceDialog = true
                        return@Button
                    }

                    onConfirmEndDuty(parsed, finalFuelCost, endDutyTimestamp)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(ExpenseRed, Color(0xFF991B1B))
                        )
                    ),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "CONFIRM & END DUTY SHIFT 🏁",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }

            if (showZeroDistanceDialog) {
                AlertDialog(
                    onDismissRequest = { showZeroDistanceDialog = false },
                    title = { Text("⚠️ No Distance Travelled", fontWeight = FontWeight.Bold) },
                    text = { Text("No distance travelled. Are you sure?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showZeroDistanceDialog = false
                                confirmedZeroDist = true
                                val parsed = endKmText.toDoubleOrNull() ?: startKm
                                if (parsed - startKm > 800.0 && !confirmedHighDist) {
                                    showHighDistanceDialog = true
                                } else {
                                    onConfirmEndDuty(parsed, finalFuelCost, endDutyTimestamp)
                                }
                            }
                        ) {
                            Text("End Duty Anyway", fontWeight = FontWeight.Bold, color = ExpenseRed)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showZeroDistanceDialog = false }) {
                            Text("Cancel / Edit Odometer")
                        }
                    }
                )
            }

            if (showHighDistanceDialog) {
                AlertDialog(
                    onDismissRequest = { showHighDistanceDialog = false },
                    title = { Text("⚠️ High Distance Warning (> 800 KM)", fontWeight = FontWeight.Bold) },
                    text = { Text("Distance travelled is ${String.format("%.1f", distanceTravelled)} KM, which exceeds 800 KM in one shift. Are you sure?") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showHighDistanceDialog = false
                                confirmedHighDist = true
                                val parsed = endKmText.toDoubleOrNull() ?: startKm
                                onConfirmEndDuty(parsed, finalFuelCost, endDutyTimestamp)
                            }
                        ) {
                            Text("Confirm ${distanceTravelled.toInt()} KM & End", fontWeight = FontWeight.Bold, color = ExpenseRed)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showHighDistanceDialog = false }) {
                            Text("Check Odometer")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    highlightColor: Color,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isBold) FontWeight.ExtraBold else FontWeight.Bold,
            color = highlightColor
        )
    }
}
