package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DutySession
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import kotlinx.coroutines.delay

@Composable
fun DutyStatusCard(
    activeDutySession: DutySession?,
    todayDistanceKm: Double,
    todayProfit: Double = 0.0,
    onToggleDuty: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOnDuty = activeDutySession?.status == "ON_DUTY"

    var elapsedTimeSeconds by remember(activeDutySession) {
        mutableStateOf(
            if (isOnDuty && activeDutySession != null) {
                (System.currentTimeMillis() - activeDutySession.startTime) / 1000
            } else 0L
        )
    }

    LaunchedEffect(isOnDuty, activeDutySession) {
        if (isOnDuty && activeDutySession != null) {
            while (true) {
                elapsedTimeSeconds = (System.currentTimeMillis() - activeDutySession.startTime) / 1000
                delay(1000)
            }
        } else {
            elapsedTimeSeconds = 0L
        }
    }

    val workingTimeFormatted = remember(elapsedTimeSeconds) {
        val hours = elapsedTimeSeconds / 3600
        val minutes = (elapsedTimeSeconds % 3600) / 60
        val seconds = elapsedTimeSeconds % 60
        if (hours > 0) {
            String.format("%02dh %02dm %02ds", hours, minutes, seconds)
        } else {
            String.format("%02dm %02ds", minutes, seconds)
        }
    }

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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column {
                // Top Duty Status Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "DUTY CONTROL",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF526174),
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnDuty) Color(0xFF079B55) else ExpenseRed)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isOnDuty) "🟢 ON DUTY" else "🔴 OFF DUTY",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isOnDuty) Color(0xFF087443) else Color(0xFF172033)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isOnDuty) Color(0xFFDCFCE7) else Color(0xFFF3E8FF))
                            .border(
                                1.dp,
                                if (isOnDuty) Color(0xFF86EFAC) else Color(0xFFDDD6FE),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isOnDuty) "SHIFT ACTIVE ⚡" else "READY TO START",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isOnDuty) Color(0xFF087443) else Color(0xFF6D28D9)
                        )
                    }
                }

                if (isOnDuty && activeDutySession != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "🏍 ${activeDutySession.selectedBike} • 🚖 ${activeDutySession.platforms}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF526174),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                } else if (!isOnDuty && todayDistanceKm == 0.0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "No duty started today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF526174),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Stats Banner inside Card
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Working Time",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF526174),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isOnDuty) workingTimeFormatted else "0h 0m",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF172033)
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Distance",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF526174),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format("%.1f km", todayDistanceKm),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF079B55)
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Current Profit",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF526174),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = String.format("₹%.0f", todayProfit),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF6D28D9)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // PREMIUM GRADIENT START/END DUTY BUTTON
                val buttonGradient = if (isOnDuty) {
                    Brush.horizontalGradient(
                        colors = listOf(ExpenseRed, Color(0xFFB91C1C))
                    )
                } else {
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFF079B55), Color(0xFF087443))
                    )
                }

                Surface(
                    onClick = onToggleDuty,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(elevation = 6.dp, shape = RoundedCornerShape(18.dp)),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(buttonGradient),
                        contentAlignment = Alignment.Center
                    ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isOnDuty) Icons.Default.Stop else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (isOnDuty) "END DUTY SHIFT 🛑" else "START DUTY SHIFT 🟢",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }
        }
    }
}
