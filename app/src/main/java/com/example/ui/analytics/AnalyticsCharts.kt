package com.example.ui.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AnalyticsPurple
import com.example.ui.theme.EmeraldGreenDark
import com.example.ui.theme.EmeraldGreenPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.RevenueBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.WarningOrange

data class ChartPoint(val label: String, val value1: Double, val value2: Double = 0.0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartChartsCard(
    dailyProfitPoints: List<ChartPoint>,
    weeklyProfitPoints: List<ChartPoint>,
    monthlyProfitPoints: List<ChartPoint>,
    revenueVsExpensePoints: List<ChartPoint>,
    platformPoints: List<ChartPoint>,
    expensePoints: List<ChartPoint>,
    distancePoints: List<ChartPoint>,
    hoursPoints: List<ChartPoint>
) {
    var selectedChartIndex by remember { mutableStateOf(0) }

    val chartTabs = listOf(
        "Revenue vs Expense ⚖️",
        "Daily Profit 📈",
        "Weekly Profit 📅",
        "Monthly Profit 🗓️",
        "Platforms 🚀",
        "Expenses 💸",
        "Distance 🛣️",
        "Duty Hours 🕒"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "📊 INTERACTIVE BUSINESS CHARTS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(10.dp))

            ScrollableTabRow(
                selectedTabIndex = selectedChartIndex,
                edgePadding = 0.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                contentColor = EmeraldGreenPrimary,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
            ) {
                chartTabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedChartIndex == index,
                        onClick = { selectedChartIndex = index },
                        text = {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (selectedChartIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedChartIndex) {
                0 -> DualBarChart(points = revenueVsExpensePoints, title = "Revenue (Green) vs Expenses (Red)")
                1 -> SmoothLineChart(points = dailyProfitPoints, title = "Daily Profit Trend (₹)", lineStartColor = EmeraldGreenPrimary)
                2 -> SmoothLineChart(points = weeklyProfitPoints, title = "Weekly Profit Trend (₹)", lineStartColor = RevenueBlue)
                3 -> SmoothLineChart(points = monthlyProfitPoints, title = "Monthly Profit Trend (₹)", lineStartColor = AnalyticsPurple)
                4 -> HorizontalBarDistributionChart(points = platformPoints, title = "Platform Revenue Breakdown", barColor = TealSecondary)
                5 -> HorizontalBarDistributionChart(points = expensePoints, title = "Expense Category Breakdown", barColor = ExpenseRed)
                6 -> SmoothLineChart(points = distancePoints, title = "Distance Travelled Trend (KM)", lineStartColor = WarningOrange)
                7 -> SmoothLineChart(points = hoursPoints, title = "Working Hours Trend (Hrs)", lineStartColor = EmeraldGreenDark)
            }
        }
    }
}

@Composable
fun DualBarChart(points: List<ChartPoint>, title: String) {
    val maxVal = points.flatMap { listOf(it.value1, it.value2) }.maxOrNull()?.coerceAtLeast(100.0) ?: 100.0

    Column {
        Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(12.dp))

        if (points.isEmpty() || points.all { it.value1 == 0.0 && it.value2 == 0.0 }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No data logged for this period", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                points.takeLast(7).forEach { pt ->
                    val ratio1 = (pt.value1 / maxVal).toFloat().coerceIn(0.02f, 1f)
                    val ratio2 = (pt.value2 / maxVal).toFloat().coerceIn(0.02f, 1f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.height(120.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(8.dp)
                                    .fillMaxHeight(ratio1)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(SuccessGreen)
                            )
                            Box(
                                modifier = Modifier
                                    .width(8.dp)
                                    .fillMaxHeight(ratio2)
                                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                    .background(ExpenseRed)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(pt.label, fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@Composable
fun SmoothLineChart(points: List<ChartPoint>, title: String, lineStartColor: Color) {
    val maxVal = points.map { it.value1 }.maxOrNull()?.coerceAtLeast(10.0) ?: 10.0

    Column {
        Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(12.dp))

        if (points.isEmpty() || points.all { it.value1 == 0.0 }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No data points available yet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        } else {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                val width = size.width
                val height = size.height
                val spacing = width / (points.size.coerceAtLeast(2) - 1)

                val path = Path()
                val fillPath = Path()

                points.forEachIndexed { index, pt ->
                    val x = index * spacing
                    val y = height - ((pt.value1 / maxVal) * height * 0.85).toFloat() - 10f

                    if (index == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, height)
                        fillPath.lineTo(x, y)
                    } else {
                        val prevX = (index - 1) * spacing
                        val prevY = height - ((points[index - 1].value1 / maxVal) * height * 0.85).toFloat() - 10f
                        val controlX1 = prevX + (x - prevX) / 2f
                        val controlX2 = prevX + (x - prevX) / 2f
                        path.cubicTo(controlX1, prevY, controlX2, y, x, y)
                        fillPath.cubicTo(controlX1, prevY, controlX2, y, x, y)
                    }

                    if (index == points.size - 1) {
                        fillPath.lineTo(x, height)
                        fillPath.close()
                    }

                    drawCircle(color = lineStartColor, radius = 4.dp.toPx(), center = Offset(x, y))
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(lineStartColor.copy(alpha = 0.3f), Color.Transparent)
                    )
                )

                drawPath(
                    path = path,
                    color = lineStartColor,
                    style = Stroke(width = 3.dp.toPx())
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                points.forEach { pt ->
                    Text(pt.label, fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

@Composable
fun HorizontalBarDistributionChart(points: List<ChartPoint>, title: String, barColor: Color) {
    val totalSum = points.sumOf { it.value1 }.let { if (it > 0) it else 1.0 }

    Column {
        Text(title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
        Spacer(modifier = Modifier.height(10.dp))

        if (points.isEmpty() || points.all { it.value1 == 0.0 }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No activity recorded for this category", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        } else {
            points.filter { it.value1 > 0 }.forEach { pt ->
                val ratio = (pt.value1 / totalSum).toFloat().coerceIn(0f, 1f)
                val pct = (ratio * 100).toInt()

                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(pt.label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text("₹${pt.value1.toInt()} ($pct%)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = barColor)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(barColor.copy(alpha = 0.15f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(barColor)
                        )
                    }
                }
            }
        }
    }
}
