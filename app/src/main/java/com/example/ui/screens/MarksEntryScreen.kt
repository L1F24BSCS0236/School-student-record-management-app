package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Comment
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.ExamSubject
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.SubjectScore
import com.example.data.model.TeacherSettings
import com.example.ui.components.EditRemarkDialog
import com.example.ui.theme.FailRed
import com.example.ui.theme.FailRedLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PassGreen
import com.example.ui.theme.PassGreenLight
import com.example.ui.theme.TealSecondary
import com.example.util.CalculationEngine
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarksEntryScreen(
    schoolClass: SchoolClass,
    exam: Exam,
    examSubjects: List<ExamSubject>,
    students: List<Student>,
    initialResults: List<ExamResultItem>,
    settings: TeacherSettings,
    onBack: () -> Unit,
    onSaveSubjectMarks: (
        marksMap: Map<Long, Map<String, Double?>>,
        remarksMap: Map<Long, String>,
        isDraft: Boolean,
        onSuccess: () -> Unit
    ) -> Unit,
    onViewFullResults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeStudents = students.filter { it.isActive }.sortedBy { it.rollNumber }

    // Fallback effective subjects if none provided
    val effectiveSubjects = if (examSubjects.isNotEmpty()) examSubjects else listOf(
        ExamSubject(examId = exam.id, subjectName = "English", totalMarks = exam.englishTotalMarks, displayOrder = 1),
        ExamSubject(examId = exam.id, subjectName = "Urdu", totalMarks = exam.urduTotalMarks, displayOrder = 2)
    )

    // Nested map: studentId -> subjectName -> input string
    val marksInputs = remember {
        mutableStateMapOf<String, String>().apply {
            initialResults.forEach { res ->
                res.subjectScores.forEach { score ->
                    score.obtainedMarks?.let { obt ->
                        put("${res.student.id}_${score.subjectName}", CalculationEngine.formatDouble(obt))
                    }
                }
            }
        }
    }

    val remarksMap = remember {
        mutableStateMapOf<Long, String>().apply {
            initialResults.forEach { res ->
                if (res.teacherRemarks.isNotBlank()) {
                    put(res.student.id, res.teacherRemarks)
                }
            }
        }
    }

    var editingRemarkStudent by remember { mutableStateOf<Student?>(null) }
    val horizontalScrollState = rememberScrollState()

    // Live Stats calculation
    val evaluatedCount = activeStudents.count { std ->
        effectiveSubjects.all { sub ->
            val inputStr = marksInputs["${std.id}_${sub.subjectName}"]
            inputStr?.toDoubleOrNull() != null
        }
    }

    val totalExamMarks = effectiveSubjects.sumOf { it.totalMarks }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Marks Entry — ${exam.examName}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "${schoolClass.displayName} • ${effectiveSubjects.size} Subjects • Max Total: ${if (totalExamMarks % 1.0 == 0.0) totalExamMarks.toInt() else totalExamMarks}",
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
                    Button(
                        onClick = onViewFullResults,
                        colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Results Sheet", fontSize = 12.sp)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Live Stats Summary Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Evaluated Students: $evaluatedCount / ${activeStudents.size}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                        Text(
                            text = "Min Passing: ${exam.passingPercentage.toInt()}% per subject (${effectiveSubjects.size} subjects included)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (evaluatedCount == activeStudents.size) PassGreenLight else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (evaluatedCount == activeStudents.size) "Ready to Publish" else "In Progress",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (evaluatedCount == activeStudents.size) PassGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Horizontally Scrollable Table Container
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(horizontalScrollState)
                ) {
                    // Header Row
                    Surface(
                        modifier = Modifier.width(computeTableWidth(effectiveSubjects.size)),
                        shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp),
                        color = NavyPrimary
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("#", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(36.dp), fontSize = 12.sp)
                            Text("Student Name", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(160.dp), fontSize = 12.sp)

                            effectiveSubjects.forEach { sub ->
                                Text(
                                    text = "${sub.subjectName}\n(${sub.totalMarks.toInt()})",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.width(85.dp),
                                    fontSize = 11.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }

                            Text("Total", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(60.dp), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text("Grade", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(50.dp), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            Text("Rem", fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.width(42.dp), fontSize = 12.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }

                    // Student Rows
                    LazyColumn(
                        modifier = Modifier
                            .width(computeTableWidth(effectiveSubjects.size))
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(activeStudents) { index, student ->
                            // Calculate student's dynamic subject values
                            val subjectScores = effectiveSubjects.map { sub ->
                                val inputStr = marksInputs["${student.id}_${sub.subjectName}"] ?: ""
                                val obtVal = inputStr.toDoubleOrNull()
                                val isErr = obtVal != null && (obtVal < 0 || obtVal > sub.totalMarks)
                                val pct = if (obtVal != null && sub.totalMarks > 0) (obtVal / sub.totalMarks) * 100.0 else 0.0
                                val isPass = obtVal != null && pct >= exam.passingPercentage
                                SubjectScore(
                                    subjectName = sub.subjectName,
                                    obtainedMarks = obtVal,
                                    totalMarks = sub.totalMarks,
                                    percentage = pct,
                                    isPass = isPass
                                )
                            }

                            val allFilled = subjectScores.all { it.obtainedMarks != null }
                            val totalObt = subjectScores.mapNotNull { it.obtainedMarks }.sum()
                            val overallPct = if (totalExamMarks > 0 && allFilled) (totalObt / totalExamMarks) * 100.0 else 0.0
                            val isAllPass = allFilled && subjectScores.all { it.isPass } && overallPct >= exam.passingPercentage
                            val grade = if (allFilled) CalculationEngine.calculateGrade(overallPct, settings) else "-"

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(6.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (index % 2 == 0) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Roll No
                                    Text(
                                        text = "${student.rollNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.width(36.dp),
                                        color = NavyPrimary
                                    )

                                    // Student Name
                                    Column(modifier = Modifier.width(160.dp)) {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            maxLines = 1,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (allFilled) {
                                            Text(
                                                text = String.format(Locale.US, "%.1f%%  %s", overallPct, if (isAllPass) "PASS" else "FAIL"),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isAllPass) PassGreen else FailRed
                                            )
                                        }
                                    }

                                    // Dynamic Subject Input Fields
                                    effectiveSubjects.forEach { sub ->
                                        val key = "${student.id}_${sub.subjectName}"
                                        val inputVal = marksInputs[key] ?: ""
                                        val obt = inputVal.toDoubleOrNull()
                                        val isError = obt != null && (obt < 0 || obt > sub.totalMarks)

                                        OutlinedTextField(
                                            value = inputVal,
                                            onValueChange = { marksInputs[key] = it },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier
                                                .width(85.dp)
                                                .testTag("marks_input_${student.rollNumber}_${sub.subjectName}"),
                                            shape = RoundedCornerShape(6.dp),
                                            isError = isError,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = if (isError) FailRed else NavyPrimary,
                                                unfocusedBorderColor = if (isError) FailRed else MaterialTheme.colorScheme.outline
                                            )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }

                                    // Total Obtained
                                    Text(
                                        text = if (allFilled) CalculationEngine.formatDouble(totalObt) else "-",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.width(60.dp),
                                        color = NavyPrimary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )

                                    // Grade
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (allFilled) (if (isAllPass) PassGreenLight else FailRedLight) else Color.Transparent,
                                        modifier = Modifier.width(50.dp)
                                    ) {
                                        Text(
                                            text = grade,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (allFilled) (if (isAllPass) PassGreen else FailRed) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(vertical = 2.dp),
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )
                                    }

                                    // Remarks Button
                                    IconButton(
                                        onClick = { editingRemarkStudent = student },
                                        modifier = Modifier
                                            .size(42.dp)
                                            .testTag("remarks_btn_${student.rollNumber}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Comment,
                                            contentDescription = "Remarks",
                                            tint = if (remarksMap.containsKey(student.id)) NavyPrimary else Color.LightGray,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Bar: Save Draft & Publish
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val marksData = collectDynamicMarksData(activeStudents, effectiveSubjects, marksInputs)
                            onSaveSubjectMarks(marksData, remarksMap.toMap(), true) {
                                Toast.makeText(context, "Draft Saved Successfully!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_draft_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Draft")
                    }

                    Button(
                        onClick = {
                            val marksData = collectDynamicMarksData(activeStudents, effectiveSubjects, marksInputs)
                            val hasAnyErrors = activeStudents.any { s ->
                                effectiveSubjects.any { sub ->
                                    val obt = marksInputs["${s.id}_${sub.subjectName}"]?.toDoubleOrNull()
                                    obt != null && (obt < 0 || obt > sub.totalMarks)
                                }
                            }
                            if (hasAnyErrors) {
                                Toast.makeText(context, "Please fix invalid mark values exceeding maximum marks.", Toast.LENGTH_LONG).show()
                                return@Button
                            }

                            onSaveSubjectMarks(marksData, remarksMap.toMap(), false) {
                                Toast.makeText(context, "Results Published Successfully!", Toast.LENGTH_LONG).show()
                                onViewFullResults()
                            }
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag("publish_results_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish Results")
                    }
                }
            }
        }
    }

    if (editingRemarkStudent != null) {
        val student = editingRemarkStudent!!
        val studentScores = effectiveSubjects.map { sub ->
            val mark = marksInputs["${student.id}_${sub.subjectName}"]?.toDoubleOrNull()
            val pct = if (mark != null && sub.totalMarks > 0) (mark / sub.totalMarks) * 100.0 else 0.0
            SubjectScore(
                subjectName = sub.subjectName,
                obtainedMarks = mark,
                totalMarks = sub.totalMarks,
                percentage = pct,
                isPass = mark != null && pct >= exam.passingPercentage
            )
        }
        val totalObt = studentScores.mapNotNull { it.obtainedMarks }.sum()
        val overallPct = if (totalExamMarks > 0) (totalObt / totalExamMarks) * 100.0 else 0.0

        val autoRemark = CalculationEngine.generateAutoRemark(studentScores, overallPct, exam.passingPercentage)
        val currentRemark = remarksMap[student.id] ?: autoRemark

        EditRemarkDialog(
            studentName = student.name,
            currentRemark = currentRemark,
            autoRemark = autoRemark,
            onSave = { updatedText ->
                remarksMap[student.id] = updatedText
                editingRemarkStudent = null
            },
            onDismiss = { editingRemarkStudent = null }
        )
    }
}

private fun computeTableWidth(subjectCount: Int): androidx.compose.ui.unit.Dp {
    // 36 (roll) + 160 (name) + (subjectCount * 91) + 60 (total) + 50 (grade) + 42 (remarks) + 30 (padding)
    val width = 378 + (subjectCount * 91)
    return width.dp
}

private fun collectDynamicMarksData(
    students: List<Student>,
    subjects: List<ExamSubject>,
    inputs: Map<String, String>
): Map<Long, Map<String, Double?>> {
    val result = mutableMapOf<Long, MutableMap<String, Double?>>()
    students.forEach { std ->
        val subMap = mutableMapOf<String, Double?>()
        subjects.forEach { sub ->
            val key = "${std.id}_${sub.subjectName}"
            val obt = inputs[key]?.toDoubleOrNull()
            subMap[sub.subjectName] = obt
        }
        result[std.id] = subMap
    }
    return result
}
