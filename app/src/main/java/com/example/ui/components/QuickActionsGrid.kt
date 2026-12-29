package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BikeProfile
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.WarningOrange

@Composable
fun QuickActionsGrid(
    onAddEarningsClick: () -> Unit,
    onFuelClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onBikeClick: () -> Unit,
    onReportsClick: () -> Unit,
    currentBike: BikeProfile? = null,
    isOnDuty: Boolean = false,
    onToggleDutyClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isEV = currentBike?.vehicleType == "EV" || currentBike?.fuelType == "Electric"
    val vehicleType = currentBike?.vehicleType ?: "Vehicle"

    val fuelActionTitle = if (isEV) "Fuel / Charging" else "Fuel / Charging"
    val fuelActionEmoji = if (isEV) "🔋" else "⛽"
    val fuelActionColor = if (isEV) EmeraldGreenPrimary else WarningOrange

    val vehicleCareTitle = "Vehicle Care"
    val vehicleCareEmoji = when (vehicleType) {
        "Car" -> "🚗"
        "Auto" -> "🛺"
        "Scooty" -> "🛵"
        "EV" -> "⚡"
        else -> "🏍️"
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "⚡ QUICK ACTIONS",
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF526174),
            letterSpacing = 1.2.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Row 1
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                title = if (isOnDuty) "End Duty" else "Start Duty",
                emoji = if (isOnDuty) "🏁" else "🟢",
                badgeColor = if (isOnDuty) ExpenseRed else Color(0xFF079B55),
                onClick = onToggleDutyClick
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                title = "Add Earnings",
                emoji = "💰",
                badgeColor = Color(0xFF079B55),
                onClick = onAddEarningsClick
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                title = "Add Expense",
                emoji = "💸",
                badgeColor = ExpenseRed,
                onClick = onExpenseClick
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Row 2
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                title = fuelActionTitle,
                emoji = fuelActionEmoji,
                badgeColor = fuelActionColor,
                onClick = onFuelClick
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                title = vehicleCareTitle,
                emoji = vehicleCareEmoji,
                badgeColor = AnalyticsPurple,
                onClick = onBikeClick
            )
            QuickActionButton(
                modifier = Modifier.weight(1f),
                title = "Reports",
                emoji = "📊",
                badgeColor = Color(0xFFF43F5E),
                onClick = onReportsClick
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    title: String,
    emoji: String,
    badgeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = badgeColor.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(badgeColor.copy(alpha = 0.08f), badgeColor.copy(alpha = 0.03f))
                    )
                )
                .border(1.dp, badgeColor.copy(alpha = 0.25f), RoundedCornerShape(20.dp))
                .padding(vertical = 14.dp, horizontal = 8.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(badgeColor.copy(alpha = 0.18f))
                        .border(1.dp, badgeColor.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emoji,
                        fontSize = 20.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF172033),
                    textAlign = TextAlign.Center,
                    fontSize = 11.sp
                )
            }
        }
    }
}
