package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StudentExamHistoryItem
import com.example.data.model.SubjectStatItem
import com.example.ui.theme.FailRed
import com.example.ui.theme.GoldDark
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PassGreen
import com.example.ui.theme.TealSecondary
import java.util.Locale

private val SUBJECT_COLORS = listOf(
    InfoBlue,
    TealSecondary,
    Color(0xFF388E3C), // Forest green
    Color(0xFFE65100), // Orange
    Color(0xFF6A1B9A), // Purple
    Color(0xFF00838F), // Cyan
    Color(0xFFAD1457), // Magenta
    Color(0xFF2E7D32)  // Green
)

@Composable
fun DynamicSubjectComparisonBarChart(
    subjectStats: List<SubjectStatItem>,
    classAverage: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Subject Performance Comparison",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Average score comparison across all active subjects (${subjectStats.size} subjects)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bars for each subject
            subjectStats.forEachIndexed { index, stat ->
                val color = SUBJECT_COLORS.getOrElse(index % SUBJECT_COLORS.size) { TealSecondary }
                SubjectBarItem(
                    subject = "${stat.subjectName} Average",
                    percentage = stat.averagePercentage,
                    barColor = color
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            SubjectBarItem(
                subject = "Overall Class Average",
                percentage = classAverage,
                barColor = GoldDark
            )
        }
    }
}

@Composable
fun SubjectComparisonBarChart(
    englishAverage: Double,
    urduAverage: Double,
    classAverage: Double,
    modifier: Modifier = Modifier
) {
    DynamicSubjectComparisonBarChart(
        subjectStats = listOf(
            SubjectStatItem(subjectName = "English", averagePercentage = englishAverage),
            SubjectStatItem(subjectName = "Urdu", averagePercentage = urduAverage)
        ),
        classAverage = classAverage,
        modifier = modifier
    )
}

@Composable
private fun SubjectBarItem(
    subject: String,
    percentage: Double,
    barColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = subject,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = String.format(Locale.US, "%.1f%%", percentage),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = barColor
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .background(
                    MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(6.dp)
                )
        ) {
            val fraction = (percentage / 100.0).coerceIn(0.0, 1.0).toFloat()
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(12.dp)
                    .background(barColor, shape = RoundedCornerShape(6.dp))
            )
        }
    }
}

@Composable
fun GradeDistributionHistogram(
    distribution: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val grades = listOf("A+", "A", "B", "C", "D", "E", "F")
    val maxCount = distribution.values.maxOrNull()?.coerceAtLeast(1) ?: 1

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Grade Distribution",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Number of students in each grade tier",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                grades.forEach { grade ->
                    val count = distribution[grade] ?: 0
                    val fraction = (count.toFloat() / maxCount).coerceIn(0.05f, 1f)
                    val barColor = when (grade) {
                        "A+" -> PassGreen
                        "A" -> Color(0xFF16A34A)
                        "B" -> InfoBlue
                        "C" -> Color(0xFF0284C7)
                        "D" -> GoldDark
                        "E" -> Color(0xFFEA580C)
                        else -> FailRed
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height((100 * fraction).dp)
                                .background(barColor, shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = grade,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudentPerformanceTrendChart(
    history: List<StudentExamHistoryItem>,
    modifier: Modifier = Modifier
) {
    if (history.isEmpty()) return

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Performance Over Time",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Track progression across consecutive exams",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Custom Line Graph
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                val chartWidth = size.width
                val chartHeight = size.height
                val count = history.size

                if (count == 1) {
                    val pct = history[0].overallPercentage.toFloat()
                    val y = chartHeight - (pct / 100f * chartHeight)
                    drawCircle(
                        color = NavyPrimary,
                        radius = 8.dp.toPx(),
                        center = Offset(chartWidth / 2f, y)
                    )
                    return@Canvas
                }

                val points = history.mapIndexed { index, item ->
                    val x = (index.toFloat() / (count - 1)) * chartWidth
                    val y = chartHeight - ((item.overallPercentage.toFloat() / 100f) * chartHeight)
                    Offset(x, y)
                }

                // Draw Grid Baseline (40% pass line)
                val passY = chartHeight - (0.4f * chartHeight)
                drawLine(
                    color = Color.LightGray.copy(alpha = 0.5f),
                    start = Offset(0f, passY),
                    end = Offset(chartWidth, passY),
                    strokeWidth = 1.dp.toPx()
                )

                // Draw Smooth Line
                val path = Path().apply {
                    moveTo(points[0].x, points[0].y)
                    for (i in 1 until points.size) {
                        val p0 = points[i - 1]
                        val p1 = points[i]
                        val midX = (p0.x + p1.x) / 2f
                        cubicTo(midX, p0.y, midX, p1.y, p1.x, p1.y)
                    }
                }

                drawPath(
                    path = path,
                    color = NavyPrimary,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw Data Points
                points.forEachIndexed { idx, point ->
                    val isPass = history[idx].isPass
                    drawCircle(
                        color = if (isPass) PassGreen else FailRed,
                        radius = 6.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.dp.toPx(),
                        center = point
                    )
                }
            }

            // Exam Legend
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                history.forEach { item ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = item.exam.examName.take(12),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f%%", item.overallPercentage),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.isPass) PassGreen else FailRed
                        )
                    }
                }
            }
        }
    }
}
