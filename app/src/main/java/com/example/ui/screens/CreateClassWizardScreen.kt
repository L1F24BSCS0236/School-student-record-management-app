package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.ExcelImportDialog
import com.example.ui.theme.GoldDark
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PassGreen
import com.example.ui.theme.TealSecondary
import com.example.util.ExcelHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateClassWizardScreen(
    defaultYear: String,
    onClassCreated: (classId: Long, className: String) -> Unit,
    onCancel: () -> Unit,
    onOpenClass: (Long) -> Unit,
    onCreateExamForClass: (Long) -> Unit,
    onSaveClassAction: (className: String, section: String, year: String, students: List<Pair<Int, String>>, onSuccess: (Long) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentStep by remember { mutableIntStateOf(1) }

    // Step 1 State
    var className by remember { mutableStateOf("8th") }
    var section by remember { mutableStateOf("A") }
    var academicYear by remember { mutableStateOf(defaultYear) }
    var step1Error by remember { mutableStateOf<String?>(null) }

    // Step 2 State
    var studentCountInput by remember { mutableStateOf("30") }
    var step2Error by remember { mutableStateOf<String?>(null) }

    // Step 3 State: List of (RollNo, StudentName)
    val studentsList = remember {
        mutableStateListOf<Pair<Int, String>>().apply {
            for (i in 1..30) {
                add(Pair(i, ""))
            }
        }
    }

    var showImportDialog by remember { mutableStateOf(false) }
    var createdClassId by remember { mutableStateOf<Long?>(null) }
    var isSuccessScreen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isSuccessScreen) "Class Created Successfully" else "Create New Class (Step $currentStep of 3)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    if (!isSuccessScreen) {
                        IconButton(onClick = {
                            if (currentStep > 1) currentStep-- else onCancel()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
            )
        }
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isSuccessScreen && createdClassId != null) {
                // Success Screen (Requirement 5)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(PassGreen.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PassGreen, modifier = Modifier.size(48.dp))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Class Created Successfully!",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = NavyPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$className - $section",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val validStudentsCount = studentsList.count { it.second.isNotBlank() }
                            Text(
                                text = "$validStudentsCount Students Saved Permanently",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = TealSecondary
                            )
                            Text(
                                text = "Academic Session: $academicYear",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Buttons (Requirement 5)
                    Column(
                        modifier = Modifier.fillMaxWidth(0.9f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenClass(createdClassId!!) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("open_created_class_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Open Class", fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onCreateExamForClass(createdClassId!!) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("create_exam_for_created_class_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = TealSecondary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Create Exam for this Class", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { onOpenClass(createdClassId!!) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("View Students")
                        }
                    }
                }
            } else {
                // Step-by-Step Wizard Form
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Wizard Step Indicator
                    WizardStepBar(currentStep = currentStep)

                    Spacer(modifier = Modifier.height(16.dp))

                    when (currentStep) {
                        1 -> {
                            // Step 1: Class Information
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Step 1 — Class Information",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "Specify the grade level, section, and academic year.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    OutlinedTextField(
                                        value = className,
                                        onValueChange = {
                                            className = it
                                            step1Error = null
                                        },
                                        label = { Text("Class (e.g. 8th, 9th, 10th)") },
                                        placeholder = { Text("8th") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("class_name_input"),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = section,
                                        onValueChange = {
                                            section = it
                                            step1Error = null
                                        },
                                        label = { Text("Section (e.g. A, B, Green)") },
                                        placeholder = { Text("A") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("section_input"),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = academicYear,
                                        onValueChange = {
                                            academicYear = it
                                            step1Error = null
                                        },
                                        label = { Text("Academic Year") },
                                        placeholder = { Text("2026") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("academic_year_input"),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    if (step1Error != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = step1Error!!,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Button(
                                        onClick = {
                                            if (className.isBlank()) {
                                                step1Error = "Please enter a class name."
                                            } else if (section.isBlank()) {
                                                step1Error = "Please enter a section."
                                            } else if (academicYear.isBlank()) {
                                                step1Error = "Please enter an academic year."
                                            } else {
                                                currentStep = 2
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("step1_next_button"),
                                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Next: Number of Students")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Step 2: Number of Students
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = "Step 2 — Number of Students",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "How many students are in Class $className - $section?",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    OutlinedTextField(
                                        value = studentCountInput,
                                        onValueChange = {
                                            studentCountInput = it
                                            step2Error = null
                                        },
                                        label = { Text("How many students in this class?") },
                                        placeholder = { Text("30") },
                                        singleLine = true,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("student_count_input"),
                                        shape = RoundedCornerShape(12.dp)
                                    )

                                    if (step2Error != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = step2Error!!,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { currentStep = 1 },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Back")
                                        }

                                        Button(
                                            onClick = {
                                                val count = studentCountInput.trim().toIntOrNull()
                                                if (count == null || count <= 0 || count > 200) {
                                                    step2Error = "Please enter a valid count between 1 and 200."
                                                } else {
                                                    // Resize list preserving existing entries
                                                    studentsList.clear()
                                                    for (i in 1..count) {
                                                        studentsList.add(Pair(i, ""))
                                                    }
                                                    currentStep = 3
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1.5f)
                                                .height(50.dp)
                                                .testTag("step2_next_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Generate $studentCountInput Rows")
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            // Step 3: Student Information Table
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "Step 3 — Student Information",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "$className - $section (${studentsList.size} student slots)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { showImportDialog = true },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Paste Excel/CSV")
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Table Header
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("#", fontWeight = FontWeight.Bold, modifier = Modifier.width(36.dp), color = NavyPrimary)
                                        Text("Roll No", fontWeight = FontWeight.Bold, modifier = Modifier.width(70.dp), color = NavyPrimary)
                                        Text("Student Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), color = NavyPrimary)
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Students List
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        itemsIndexed(studentsList) { index, pair ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.surface)
                                                    .padding(vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${index + 1}",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    modifier = Modifier.width(36.dp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )

                                                OutlinedTextField(
                                                    value = "${pair.first}",
                                                    onValueChange = { newRollStr ->
                                                        val newRoll = newRollStr.toIntOrNull() ?: pair.first
                                                        studentsList[index] = Pair(newRoll, pair.second)
                                                    },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .width(70.dp)
                                                        .testTag("roll_input_$index"),
                                                    shape = RoundedCornerShape(8.dp)
                                                )

                                                Spacer(modifier = Modifier.width(8.dp))

                                                OutlinedTextField(
                                                    value = pair.second,
                                                    onValueChange = { newName ->
                                                        studentsList[index] = Pair(pair.first, newName)
                                                    },
                                                    placeholder = { Text("Enter student name...") },
                                                    singleLine = true,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .testTag("student_name_row_$index"),
                                                    shape = RoundedCornerShape(8.dp)
                                                )

                                                IconButton(
                                                    onClick = {
                                                        if (studentsList.size > 1) {
                                                            studentsList.removeAt(index)
                                                        }
                                                    }
                                                ) {
                                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                                                }
                                            }
                                        }

                                        item {
                                            TextButton(
                                                onClick = {
                                                    val nextRoll = (studentsList.maxOfOrNull { it.first } ?: 0) + 1
                                                    studentsList.add(Pair(nextRoll, ""))
                                                },
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Add Another Student Row")
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Action Buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { currentStep = 2 },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(50.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("Back")
                                        }

                                        Button(
                                            onClick = {
                                                // Save class permanently
                                                onSaveClassAction(
                                                    className,
                                                    section,
                                                    academicYear,
                                                    studentsList.toList()
                                                ) { newId ->
                                                    createdClassId = newId
                                                    isSuccessScreen = true
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1.5f)
                                                .height(50.dp)
                                                .testTag("save_class_button"),
                                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Save Class Permanently")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        ExcelImportDialog(
            onImport = { rawText ->
                val parsed = ExcelHelper.parseStudentListText(rawText)
                if (parsed.isNotEmpty()) {
                    studentsList.clear()
                    parsed.forEach {
                        studentsList.add(Pair(it.rollNumber, it.name))
                    }
                }
                showImportDialog = false
            },
            onDismiss = { showImportDialog = false }
        )
    }
}

@Composable
fun WizardStepBar(currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        StepNode(stepNumber = 1, title = "Class Info", isActive = currentStep >= 1, isCurrent = currentStep == 1)
        StepDivider(isDone = currentStep > 1, modifier = Modifier.weight(1f))
        StepNode(stepNumber = 2, title = "Count", isActive = currentStep >= 2, isCurrent = currentStep == 2)
        StepDivider(isDone = currentStep > 2, modifier = Modifier.weight(1f))
        StepNode(stepNumber = 3, title = "Students", isActive = currentStep >= 3, isCurrent = currentStep == 3)
    }
}

@Composable
fun StepNode(stepNumber: Int, title: String, isActive: Boolean, isCurrent: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (isCurrent) NavyPrimary else if (isActive) PassGreen else MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$stepNumber",
                color = if (isActive || isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (isCurrent) NavyPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun StepDivider(isDone: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .padding(horizontal = 8.dp, vertical = 12.dp)
            .height(2.dp)
            .background(if (isDone) PassGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    )
}
