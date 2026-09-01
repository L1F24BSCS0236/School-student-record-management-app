package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.SchoolClass
import com.example.data.model.TeacherSettings
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.components.EditRemarkDialog
import com.example.ui.components.ResultCardPreviewDialog
import com.example.ui.theme.FailRed
import com.example.ui.theme.FailRedLight
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PassGreen
import com.example.ui.theme.PassGreenLight
import com.example.util.CalculationEngine
import com.example.util.ExcelHelper
import com.example.util.ResultCardGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamResultDetailScreen(
    schoolClass: SchoolClass,
    exam: Exam,
    results: List<ExamResultItem>,
    settings: TeacherSettings,
    onBack: () -> Unit,
    onEditMarks: () -> Unit,
    onOpenStudent: (Long) -> Unit,
    onSaveRemark: (studentId: Long, remark: String) -> Unit,
    onDeleteExam: (Exam) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var previewCardItem by remember { mutableStateOf<ExamResultItem?>(null) }
    var editingRemarkItem by remember { mutableStateOf<ExamResultItem?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var isGeneratingZip by remember { mutableStateOf(false) }
    var showTopMenu by remember { mutableStateOf(false) }

    val stats = remember(results) { CalculationEngine.computeClassStats(results) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = exam.examName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "${schoolClass.displayName} • Date: ${exam.examDate}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onEditMarks) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Marks", tint = Color.White)
                    }
                    Box {
                        IconButton(onClick = { showTopMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = showTopMenu,
                            onDismissRequest = { showTopMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export to CSV / Excel") },
                                onClick = {
                                    showTopMenu = false
                                    val csvFile = ExcelHelper.exportExamToCsv(context, schoolClass, exam, results, stats, settings)
                                    if (csvFile != null) {
                                        ExcelHelper.shareCsvFile(context, csvFile, "${schoolClass.displayName} - ${exam.examName}")
                                    } else {
                                        Toast.makeText(context, "Export error", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Exam", color = FailRed) },
                                onClick = {
                                    showTopMenu = false
                                    showDeleteConfirm = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
        ) {
            // Exam Analytics Overview Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Exam Summary & Statistics",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (stats.passPercentage >= 70.0) PassGreenLight else if (stats.passPercentage >= 50.0) InfoBlue.copy(alpha = 0.15f) else FailRedLight
                            ) {
                                Text(
                                    text = "${String.format(Locale.US, "%.1f%%", stats.passPercentage)} Pass Rate",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (stats.passPercentage >= 70.0) PassGreen else if (stats.passPercentage >= 50.0) NavyPrimary else FailRed,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Stats Grid Row 1
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            SummaryItem("Total", "${stats.totalStudents}")
                            SummaryItem("Evaluated", "${stats.evaluatedStudents}")
                            SummaryItem("Passed", "${stats.passedStudents}", PassGreen)
                            SummaryItem("Failed", "${stats.failedStudents}", FailRed)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Stats Grid Row 2
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            SummaryItem("Highest", String.format(Locale.US, "%.1f%%", stats.highestPercentage), GoldDark)
                            SummaryItem("Lowest", String.format(Locale.US, "%.1f%%", stats.lowestPercentage))
                            SummaryItem("Class Avg", String.format(Locale.US, "%.1f%%", stats.classAveragePercentage))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val csvFile = ExcelHelper.exportExamToCsv(context, schoolClass, exam, results, stats, settings)
                                    if (csvFile != null) {
                                        ExcelHelper.shareCsvFile(context, csvFile, "${schoolClass.displayName} - ${exam.examName}")
                                    } else {
                                        Toast.makeText(context, "Export error", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_excel_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Excel CSV", fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    isGeneratingZip = true
                                    coroutineScope.launch {
                                        val zip = withContext(Dispatchers.IO) {
                                            ResultCardGenerator.generateAllCardsZip(context, schoolClass, exam, results, settings)
                                        }
                                        isGeneratingZip = false
                                        if (zip != null) {
                                            ResultCardGenerator.shareZipFile(context, zip, "${schoolClass.displayName} ${exam.examName}")
                                        } else {
                                            Toast.makeText(context, "Error creating ZIP", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("batch_cards_zip_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                if (isGeneratingZip) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("All Cards (ZIP)", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Results List Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Student Result Roster (${results.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyPrimary
                    )
                    TextButton(onClick = onEditMarks) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit Marks")
                    }
                }
            }

            // Individual Student Result Cards
            items(results, key = { it.student.id }) { item ->
                ResultCardListItem(
                    item = item,
                    onOpenStudent = { onOpenStudent(item.student.id) },
                    onPreviewCard = { previewCardItem = item },
                    onEditRemark = { editingRemarkItem = item }
                )
            }
        }
    }

    if (previewCardItem != null) {
        ResultCardPreviewDialog(
            schoolClass = schoolClass,
            exam = exam,
            item = previewCardItem!!,
            settings = settings,
            onDismiss = { previewCardItem = null }
        )
    }

    if (editingRemarkItem != null) {
        val item = editingRemarkItem!!
        val autoRemark = CalculationEngine.generateAutoRemark(item.subjectScores, item.overallPercentage, item.passingPercentage)
        EditRemarkDialog(
            studentName = item.student.name,
            currentRemark = item.teacherRemarks,
            autoRemark = autoRemark,
            onSave = { newRemark ->
                onSaveRemark(item.student.id, newRemark)
                editingRemarkItem = null
            },
            onDismiss = { editingRemarkItem = null }
        )
    }

    if (showDeleteConfirm) {
        ConfirmDeleteDialog(
            title = "Delete Exam ${exam.examName}?",
            message = "Are you sure you want to delete this exam and its recorded marks? This action cannot be undone.",
            confirmText = "Delete Exam",
            onConfirm = {
                onDeleteExam(exam)
                showDeleteConfirm = false
                onBack()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}

@Composable
fun SummaryItem(label: String, value: String, valueColor: Color = NavyPrimary) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResultCardListItem(
    item: ExamResultItem,
    onOpenStudent: () -> Unit,
    onPreviewCard: () -> Unit,
    onEditRemark: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreviewCard),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Row 1: Roll #, Name, Position & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NavyPrimary.copy(alpha = 0.1f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${item.student.rollNumber}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = item.student.name,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (item.isCompleted) "Total: ${CalculationEngine.formatDouble(item.totalObtained)} / ${CalculationEngine.formatDouble(item.totalMax)} (${String.format(Locale.US, "%.1f%%", item.overallPercentage)})" else "Marks pending",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.isCompleted) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = GoldLight
                        ) {
                            Text(
                                text = item.position,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = GoldDark,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (item.isOverallPass) PassGreenLight else FailRedLight
                        ) {
                            Text(
                                text = "${item.grade} • ${if (item.isOverallPass) "PASS" else "FAIL"}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (item.isOverallPass) PassGreen else FailRed,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Dynamic Subject Breakdown Chips
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item.subjectScores.forEach { score ->
                        val obtStr = score.obtainedMarks?.let { CalculationEngine.formatDouble(it) } ?: "-"
                        val totStr = if (score.totalMarks % 1.0 == 0.0) "${score.totalMarks.toInt()}" else "${score.totalMarks}"
                        Text(
                            text = "${score.subjectName}: $obtStr/$totStr",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (score.isPass) FontWeight.Normal else FontWeight.Bold
                            ),
                            color = if (score.obtainedMarks == null) MaterialTheme.colorScheme.onSurfaceVariant
                            else if (score.isPass) PassGreen else FailRed
                        )
                    }
                }
            }

            if (item.teacherRemarks.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "“${item.teacherRemarks}”",
                    style = MaterialTheme.typography.labelSmall.copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEditRemark) {
                    Icon(Icons.Default.Comment, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remark", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(4.dp))

                TextButton(onClick = onOpenStudent) {
                    Text("History", fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(4.dp))

                Button(
                    onClick = onPreviewCard,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Result Card", fontSize = 12.sp)
                }
            }
        }
    }
}
