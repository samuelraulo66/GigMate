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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ReminderRecord
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.WarningOrange
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ReminderStatus(val label: String, val color: Color, val emoji: String) {
    OVERDUE("Overdue", ExpenseRed, "🔴"),
    DUE_TODAY("Due Today", WarningOrange, "🟠"),
    DUE_SOON("Due Soon", Color(0xFFEAB308), "🟡"),
    COMPLETED("Completed", EmeraldGreenPrimary, "🟢")
}

fun getReminderStatus(record: ReminderRecord): ReminderStatus {
    if (record.isCompleted) return ReminderStatus.COMPLETED

    val now = Calendar.getInstance()
    val startOfToday = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    val endOfToday = startOfToday + 24 * 3600 * 1000L - 1
    val sevenDaysLater = startOfToday + 7 * 24 * 3600 * 1000L

    return when {
        record.dueDateTimestamp < startOfToday -> ReminderStatus.OVERDUE
        record.dueDateTimestamp in startOfToday..endOfToday -> ReminderStatus.DUE_TODAY
        record.dueDateTimestamp <= sevenDaysLater -> ReminderStatus.DUE_SOON
        else -> ReminderStatus.DUE_SOON
    }
}

@Composable
fun UpcomingRemindersCard(
    reminders: List<ReminderRecord>,
    onToggleCompleted: (Long, Boolean) -> Unit,
    onManageClick: () -> Unit,
    currentBike: com.example.data.BikeProfile? = null,
    modifier: Modifier = Modifier
) {
    val isEV = currentBike?.vehicleType == "EV" || currentBike?.fuelType == "Electric"
    val vehicleType = currentBike?.vehicleType ?: "Bike"

    val activeReminders = remember(reminders, currentBike) {
        reminders.filter { r ->
            // Filter by vehicle name/reg if specified in title or notes
            val text = "${r.title} ${r.notes}"
            val matchesVehicle = currentBike == null || text.isBlank() ||
                    currentBike.bikeName.isBlank() ||
                    text.contains(currentBike.bikeName, ignoreCase = true) ||
                    text.contains(currentBike.registrationNumber, ignoreCase = true) ||
                    !text.contains("Vehicle:") // If no specific vehicle tag, show for current

            // Filter out non-EV reminders like Engine Oil / Spark Plug / Fuel for EVs
            val matchesType = if (isEV) {
                !text.contains("Engine Oil", ignoreCase = true) &&
                        !text.contains("Spark Plug", ignoreCase = true) &&
                        !text.contains("Fuel", ignoreCase = true)
            } else true

            matchesVehicle && matchesType
        }.sortedWith(
            compareBy<ReminderRecord> { it.isCompleted }
                .thenBy { it.dueDateTimestamp }
        )
    }

    val overdueCount = remember(activeReminders) {
        activeReminders.count { getReminderStatus(it) == ReminderStatus.OVERDUE }
    }

    val dueTodayCount = remember(activeReminders) {
        activeReminders.count { getReminderStatus(it) == ReminderStatus.DUE_TODAY }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM", Locale.getDefault()) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 2.dp, shape = RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(20.dp))
                .padding(16.dp)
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
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "⚠ UPCOMING REMINDERS",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF526174),
                                letterSpacing = 1.2.sp
                            )
                            if (overdueCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "$overdueCount OVERDUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                        Text(
                            text = "PUC, Insurance, EMI & Subscriptions",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF526174),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(
                    onClick = onManageClick,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Manage Reminders",
                        tint = Color(0xFF526174)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (activeReminders.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFD9E2EA), RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No pending reminders. You're all clear! 🎉",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF172033)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    activeReminders.take(3).forEach { reminder ->
                        val status = getReminderStatus(reminder)
                        ReminderRowItem(
                            reminder = reminder,
                            status = status,
                            dateStr = dateFormatter.format(Date(reminder.dueDateTimestamp)),
                            onToggleCompleted = { onToggleCompleted(reminder.id, reminder.isCompleted) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Link
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onManageClick() },
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Manage All Subscriptions & Documents",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF087443)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFF087443),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun ReminderRowItem(
    reminder: ReminderRecord,
    status: ReminderStatus,
    dateStr: String,
    onToggleCompleted: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .border(
                1.dp,
                if (status == ReminderStatus.OVERDUE) Color(0xFFFCA5A5) else Color(0xFFD9E2EA),
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // Quick Complete Checkbox Circle
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (reminder.isCompleted) Color(0xFF079B55) else Color.Transparent)
                    .border(
                        1.5.dp,
                        if (reminder.isCompleted) Color(0xFF079B55) else status.color,
                        CircleShape
                    )
                    .clickable { onToggleCompleted() },
                contentAlignment = Alignment.Center
            ) {
                if (reminder.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Done",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = reminder.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF172033)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${status.emoji} ${status.label}",
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = status.color
                    )
                }
                Text(
                    text = "Due: $dateStr • ${reminder.frequency}${if (reminder.amount > 0) " • ₹" + String.format("%.0f", reminder.amount) else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF526174),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
