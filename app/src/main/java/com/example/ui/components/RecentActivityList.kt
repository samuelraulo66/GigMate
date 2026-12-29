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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.LocalGasStation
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.TransactionRecord
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecentActivityList(
    recentTransactions: List<TransactionRecord>,
    modifier: Modifier = Modifier
) {
    val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "RECENT ACTIVITY",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFF526174),
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Live Ledger Feed",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF526174),
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (recentTransactions.isEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(18.dp)),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    GigMateLogo(
                        size = 36.dp,
                        showText = false,
                        watermarkAlpha = 0.35f
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No activity yet\nTap 'Quick Add' or use quick actions above!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF526174),
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                recentTransactions.take(5).forEach { transaction ->
                    ActivityItemRow(transaction = transaction, timeStr = timeFormatter.format(Date(transaction.timestamp)))
                }
            }
        }
    }
}

@Composable
private fun ActivityItemRow(
    transaction: TransactionRecord,
    timeStr: String
) {
    val isEarning = transaction.type == "EARNING"
    val isFuel = transaction.type == "FUEL"

    val (platformBg, platformText, platformLabel) = when (transaction.platform) {
        "Swiggy" -> Triple(Color(0xFFFC8019), Color.White, "Swiggy")
        "Zomato" -> Triple(Color(0xFFE23744), Color.White, "Zomato")
        "Uber Moto", "Uber" -> Triple(Color(0xFF000000), Color(0xFF00EDFF), "Uber")
        "Rapido" -> Triple(Color(0xFFF39C12), Color.Black, "Rapido")
        "Ola" -> Triple(Color(0xFF00B140), Color.White, "Ola")
        "Blinkit" -> Triple(Color(0xFFF7C41F), Color.Black, "Blinkit")
        "Zepto" -> Triple(Color(0xFF7B2CBF), Color.White, "Zepto")
        "Petrol Pump" -> Triple(WarningOrange, Color.White, "Fuel Station")
        else -> Triple(Color(0xFF079B55), Color(0xFF172033), transaction.platform)
    }

    val glowColor = when {
        isEarning -> Color(0xFF079B55)
        isFuel -> WarningOrange
        else -> ExpenseRed
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = glowColor.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFFFFFFF), glowColor.copy(alpha = 0.05f))
                    )
                )
                .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(glowColor.copy(alpha = 0.15f))
                        .border(1.dp, glowColor.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            isEarning -> Icons.Default.ArrowUpward
                            isFuel -> Icons.Default.LocalGasStation
                            else -> Icons.Default.ArrowDownward
                        },
                        contentDescription = null,
                        tint = glowColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = transaction.category,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF172033)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(platformBg.copy(alpha = 0.25f))
                                .border(0.5.dp, platformBg, RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = platformLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = if (platformText == Color.Black) Color(0xFF172033) else platformText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (transaction.notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = transaction.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF526174),
                            maxLines = 1
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = String.format("%s₹%,.0f", if (isEarning) "+" else "-", transaction.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isEarning) Color(0xFF087443) else ExpenseRed
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                )
            }
        }
    }
}
}
