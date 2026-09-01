package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.Subject
import com.example.data.model.TeacherSettings
import com.example.ui.theme.FailRed
import com.example.ui.theme.GoldDark
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PassGreen
import com.example.ui.theme.TealSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateExamScreen(
    classes: List<SchoolClass>,
    initialClassId: Long?,
    students: List<Student>,
    availableSubjects: List<Subject> = Subject.DEFAULT_SUBJECTS,
    settings: TeacherSettings,
    onBack: () -> Unit,
    onCheckDuplicate: suspend (classId: Long, name: String) -> Boolean,
    onCreateExamWithSubjects: (
        classId: Long,
        examName: String,
        examDate: String,
        passPct: Double,
        selectedSubjects: List<Pair<String, Double>>,
        onSuccess: (Long) -> Unit
    ) -> Unit,
    onExamCreated: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()

    var selectedClass by remember {
        mutableStateOf(
            classes.firstOrNull { it.id == initialClassId } ?: classes.firstOrNull()
        )
    }
    var classDropdownExpanded by remember { mutableStateOf(false) }

    var examName by remember { mutableStateOf("Monthly Test 1") }
    val todayFormatted = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    var examDate by remember { mutableStateOf(todayFormatted) }
    var passingPercentage by remember { mutableStateOf("${settings.defaultPassingPercentage.toInt()}") }

    // Subjects selection state
    val defaultList = if (availableSubjects.isNotEmpty()) availableSubjects else Subject.DEFAULT_SUBJECTS
    val subjectSelections = remember {
        mutableStateMapOf<String, Boolean>().apply {
            defaultList.forEach { put(it.name, true) }
        }
    }
    val subjectTotalMarks = remember {
        mutableStateMapOf<String, String>().apply {
            defaultList.forEach {
                val defaultVal = if (it.defaultTotalMarks % 1.0 == 0.0) "${it.defaultTotalMarks.toInt()}" else "${it.defaultTotalMarks}"
                put(it.name, defaultVal)
            }
        }
    }

    var duplicateWarning by remember { mutableStateOf<String?>(null) }
    var generalError by remember { mutableStateOf<String?>(null) }

    val quickExamNames = listOf(
        "Monthly Test 1",
        "Monthly Test 2",
        "Mid Term Exam",
        "Monthly Test 3",
        "Monthly Test 4",
        "Final Term Exam",
        "Send-up Examination"
    )

    val currentClassStudentsCount = if (selectedClass != null) {
        students.count { it.classId == selectedClass!!.id && it.isActive }
    } else 0

    val selectedSubjectList = defaultList.filter { subjectSelections[it.name] == true }
    val calculatedGrandTotal = selectedSubjectList.sumOf {
        subjectTotalMarks[it.name]?.toDoubleOrNull() ?: 0.0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Create New Exam",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Core Concept Zero Re-entry Card
            item {
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = InfoBlue.copy(alpha = 0.12f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = InfoBlue)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Zero Re-entry Policy",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyPrimary
                            )
                            Text(
                                text = "All $currentClassStudentsCount permanent students from ${selectedClass?.displayName ?: "the class"} will be loaded automatically into this exam.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // General Specifications Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Exam Information",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Target Class
                        Text(
                            text = "Target Class",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ExposedDropdownMenuBox(
                            expanded = classDropdownExpanded,
                            onExpandedChange = { classDropdownExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedClass?.let { "${it.displayName} (Session ${it.academicYear})" } ?: "Select Class",
                                onValueChange = {},
                                readOnly = true,
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = classDropdownExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                                    .testTag("select_class_dropdown"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            ExposedDropdownMenu(
                                expanded = classDropdownExpanded,
                                onDismissRequest = { classDropdownExpanded = false }
                            ) {
                                classes.forEach { cls ->
                                    val count = students.count { it.classId == cls.id && it.isActive }
                                    DropdownMenuItem(
                                        text = { Text("${cls.displayName} ($count Students - ${cls.academicYear})") },
                                        onClick = {
                                            selectedClass = cls
                                            classDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Exam Name
                        Text(
                            text = "Exam Title",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = examName,
                            onValueChange = {
                                examName = it
                                duplicateWarning = null
                                generalError = null
                            },
                            placeholder = { Text("e.g. Monthly Test 1, Mid Term Exam") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("exam_name_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Suggestion Chips
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            quickExamNames.forEach { suggestion ->
                                InputChip(
                                    selected = examName == suggestion,
                                    onClick = { examName = suggestion },
                                    label = { Text(suggestion, fontSize = 12.sp) },
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = NavyPrimary.copy(alpha = 0.15f),
                                        selectedLabelColor = NavyPrimary
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Exam Date & Passing Percentage
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = examDate,
                                onValueChange = { examDate = it },
                                label = { Text("Exam Date") },
                                placeholder = { Text("YYYY-MM-DD") },
                                leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp)) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("exam_date_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = passingPercentage,
                                onValueChange = { passingPercentage = it },
                                label = { Text("Pass %") },
                                placeholder = { Text("40") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("passing_percentage_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Subject Selection Section Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Subject Selection",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "Choose subjects included in this exam",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        defaultList.forEach { subjectSelections[it.name] = true }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.SelectAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("All", fontSize = 12.sp)
                                }

                                OutlinedButton(
                                    onClick = {
                                        defaultList.forEach { subjectSelections[it.name] = false }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Default.ClearAll, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear", fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Subjects List with Checkboxes & Total Marks Inputs
                        defaultList.forEachIndexed { index, subject ->
                            val isSelected = subjectSelections[subject.name] == true
                            val currentTotal = subjectTotalMarks[subject.name] ?: "100"

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        subjectSelections[subject.name] = !isSelected
                                    },
                                color = if (isSelected) NavyPrimary.copy(alpha = 0.06f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { isChecked ->
                                            subjectSelections[subject.name] = isChecked
                                        },
                                        colors = CheckboxDefaults.colors(checkedColor = NavyPrimary)
                                    )

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${index + 1}. ${subject.name}",
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Code: ${subject.code}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (isSelected) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Total:",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = NavyPrimary
                                            )
                                            OutlinedTextField(
                                                value = currentTotal,
                                                onValueChange = { subjectTotalMarks[subject.name] = it },
                                                placeholder = { Text("100") },
                                                singleLine = true,
                                                modifier = Modifier
                                                    .width(85.dp)
                                                    .testTag("subject_total_${subject.code}"),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Grand Total Calculation Summary Banner
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = TealSecondary.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${selectedSubjectList.size} Subjects Selected",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "Passing Threshold: ${passingPercentage}% per subject",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = "Grand Total: ${if (calculatedGrandTotal % 1.0 == 0.0) calculatedGrandTotal.toInt() else calculatedGrandTotal}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = NavyPrimary
                                )
                            }
                        }

                        // Errors & Warnings
                        if (duplicateWarning != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GoldDark.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = GoldDark)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = duplicateWarning!!,
                                    color = GoldDark,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        if (generalError != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = generalError!!,
                                color = FailRed,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                if (selectedClass == null) {
                                    generalError = "Please select a target class."
                                    return@Button
                                }
                                if (examName.isBlank()) {
                                    generalError = "Please enter an exam title."
                                    return@Button
                                }
                                if (selectedSubjectList.isEmpty()) {
                                    generalError = "Please select at least one subject for this exam."
                                    return@Button
                                }

                                val selectedWithTotals = mutableListOf<Pair<String, Double>>()
                                for (sub in selectedSubjectList) {
                                    val tot = subjectTotalMarks[sub.name]?.toDoubleOrNull()
                                    if (tot == null || tot <= 0) {
                                        generalError = "Please enter a valid positive total marks for ${sub.name}."
                                        return@Button
                                    }
                                    selectedWithTotals.add(Pair(sub.name, tot))
                                }

                                val passPct = passingPercentage.toDoubleOrNull()
                                if (passPct == null || passPct <= 0 || passPct > 100) {
                                    generalError = "Passing percentage must be between 1 and 100."
                                    return@Button
                                }

                                coroutineScope.launch {
                                    val isDup = onCheckDuplicate(selectedClass!!.id, examName)
                                    if (isDup) {
                                        duplicateWarning = "An exam named '$examName' already exists in ${selectedClass!!.displayName}."
                                    }

                                    onCreateExamWithSubjects(
                                        selectedClass!!.id,
                                        examName,
                                        examDate,
                                        passPct,
                                        selectedWithTotals
                                    ) { newExamId ->
                                        onExamCreated(newExamId)
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("create_exam_confirm_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Create Exam & Start Marks Entry", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}
