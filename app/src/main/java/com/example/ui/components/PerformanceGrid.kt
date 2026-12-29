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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.DirectionsBike
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.WarningOrange

@Composable
fun PerformanceGrid(
    distanceKm: Double,
    workingHours: Double,
    todayRevenue: Double,
    todayExpenses: Double,
    modifier: Modifier = Modifier
) {
    val netProfit = todayRevenue - todayExpenses
    val profitPerKm = if (distanceKm > 0) netProfit / distanceKm else 0.0
    val costPerKm = if (distanceKm > 0) todayExpenses / distanceKm else 0.0
    val earningsPerKm = if (distanceKm > 0) todayRevenue / distanceKm else 0.0

    val workingHoursFormatted = if (workingHours <= 0.0) {
        "0h 0m"
    } else {
        val h = workingHours.toInt()
        val m = (((workingHours - h) * 60) + 0.5).toInt()
        if (h > 0) "${h}h ${m}m" else "${m}m"
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "TODAY PERFORMANCE",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Top 3 Core Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PerformanceItemCard(
                modifier = Modifier.weight(1f),
                title = "Distance",
                value = String.format("%.1f KM", distanceKm),
                icon = Icons.Default.DirectionsBike,
                iconColor = EmeraldGreenPrimary,
                iconBg = EmeraldGreenPrimary.copy(alpha = 0.15f)
            )
            PerformanceItemCard(
                modifier = Modifier.weight(1f),
                title = "Working Hours",
                value = workingHoursFormatted,
                icon = Icons.Default.AccessTime,
                iconColor = AnalyticsPurple,
                iconBg = AnalyticsPurple.copy(alpha = 0.15f)
            )
            PerformanceItemCard(
                modifier = Modifier.weight(1f),
                title = "Earning / KM",
                value = if (distanceKm > 0) String.format("₹%.1f / KM", earningsPerKm) else "₹0 / KM",
                icon = Icons.Default.MonetizationOn,
                iconColor = WarningOrange,
                iconBg = WarningOrange.copy(alpha = 0.15f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom 2 Efficiency Metrics Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PerformanceItemCard(
                modifier = Modifier.weight(1f),
                title = "Profit / KM",
                value = if (distanceKm > 0) String.format("₹%.2f / KM", profitPerKm) else "₹0 / KM",
                icon = Icons.Default.TrendingUp,
                iconColor = EmeraldGreenPrimary,
                iconBg = EmeraldGreenPrimary.copy(alpha = 0.15f)
            )
            PerformanceItemCard(
                modifier = Modifier.weight(1f),
                title = "Cost / KM",
                value = if (distanceKm > 0) String.format("₹%.2f / KM", costPerKm) else "₹0 / KM",
                icon = Icons.Default.Speed,
                iconColor = WarningOrange,
                iconBg = WarningOrange.copy(alpha = 0.15f)
            )
        }
    }
}

@Composable
private fun PerformanceItemCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = iconColor.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(iconColor.copy(alpha = 0.08f), iconColor.copy(alpha = 0.03f))
                    )
                )
                .border(1.dp, iconColor.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(iconBg)
                        .border(1.dp, iconColor.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
