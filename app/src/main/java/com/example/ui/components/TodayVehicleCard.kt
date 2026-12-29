package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProfile
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed

@Composable
fun TodayVehicleCard(
    currentBike: BikeProfile,
    todayDistanceKm: Double,
    todayFuelExpenses: Double,
    todayProfit: Double,
    modifier: Modifier = Modifier
) {
    val isEV = currentBike.vehicleType == "EV" || currentBike.fuelType == "Electric"
    val vehicleType = if (currentBike.vehicleType.isNotBlank()) currentBike.vehicleType else "Vehicle"

    val vehicleEmoji = when (vehicleType) {
        "Car" -> "🚗"
        "Auto" -> "🛺"
        "Scooty" -> "🛵"
        "EV" -> "⚡"
        else -> "🏍️"
    }

    val profitPerKm = if (todayDistanceKm > 0) todayProfit / todayDistanceKm else 0.0

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = Color.Black.copy(alpha = 0.06f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🚘 TODAY'S VEHICLE",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF526174),
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFEAFBF5))
                        .border(1.dp, Color(0xFFA7F3D0), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$vehicleEmoji $vehicleType",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF087443)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Vehicle Name & Registration
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = currentBike.bikeName.ifBlank { "Default Vehicle" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF172033),
                        fontSize = 18.sp
                    )
                    if (currentBike.registrationNumber.isNotBlank()) {
                        Text(
                            text = "${currentBike.registrationNumber} • ${currentBike.fuelType}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF526174),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3 Metrics: Distance Covered, Fuel/Charging Cost, Profit per KM
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Metric 1: Distance Covered
                MetricTile(
                    modifier = Modifier.weight(1f),
                    title = "Distance",
                    value = String.format("%.1f KM", todayDistanceKm),
                    subtitle = if (todayDistanceKm > 0) "Covered Today" else "No distance logged",
                    color = Color(0xFF079B55)
                )

                // Metric 2: Fuel / Charging Cost
                MetricTile(
                    modifier = Modifier.weight(1f),
                    title = if (isEV) "Charging Cost" else "Fuel Cost",
                    value = String.format("₹%.0f", todayFuelExpenses),
                    subtitle = if (isEV) "Electricity" else "Fuel Fill",
                    color = Color(0xFFDC2626)
                )

                // Metric 3: Profit per KM
                MetricTile(
                    modifier = Modifier.weight(1f),
                    title = "Profit / KM",
                    value = if (todayDistanceKm > 0) String.format("₹%.1f", profitPerKm) else "₹0.0",
                    subtitle = "Net yield",
                    color = Color(0xFF087443)
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
            .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF526174),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = color
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF64748B),
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp
            )
        }
    }
}
