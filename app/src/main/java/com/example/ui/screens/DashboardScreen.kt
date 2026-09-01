package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Exam
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.TeacherSettings
import com.example.ui.theme.NaturalAccentDark
import com.example.ui.theme.NaturalAccentLime
import com.example.ui.theme.NaturalBackground
import com.example.ui.theme.NaturalOnPrimaryContainer
import com.example.ui.theme.NaturalOutline
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondary
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface
import com.example.ui.theme.NaturalTextPrimary
import com.example.ui.theme.NaturalTextSecondary
import com.example.ui.theme.PassGreen

@Composable
fun DashboardScreen(
    classes: List<SchoolClass>,
    students: List<Student>,
    exams: List<Exam>,
    settings: TeacherSettings,
    searchQuery: String,
    onNavigateToClasses: () -> Unit,
    onNavigateToExams: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onOpenClass: (Long) -> Unit,
    onCreateClassWizard: () -> Unit,
    onCreateExamForClass: (Long) -> Unit,
    onOpenExam: (Long) -> Unit,
    onOpenStudent: (Long) -> Unit,
    onLoadDemoData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredClasses = if (searchQuery.isBlank()) classes else {
        classes.filter {
            it.displayName.contains(searchQuery, ignoreCase = true) ||
                    it.academicYear.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredExams = if (searchQuery.isBlank()) exams else {
        exams.filter {
            it.examName.contains(searchQuery, ignoreCase = true) ||
                    it.examDate.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredStudents = if (searchQuery.isBlank()) emptyList() else {
        students.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                    it.rollNumber.toString().contains(searchQuery)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp)
    ) {
        // Search Results Section if query is not empty
        if (searchQuery.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = NaturalSecondaryContainer),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(NaturalOutline, NaturalOutline)))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Search Results for \"$searchQuery\"",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NaturalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        if (filteredClasses.isEmpty() && filteredExams.isEmpty() && filteredStudents.isEmpty()) {
                            Text(
                                "No matching classes, exams, or students found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = NaturalTextSecondary
                            )
                        } else {
                            if (filteredClasses.isNotEmpty()) {
                                Text("Classes (${filteredClasses.size}):", fontWeight = FontWeight.Bold, color = NaturalPrimary)
                                filteredClasses.forEach { cls ->
                                    Text(
                                        "• ${cls.displayName} (${cls.academicYear})",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenClass(cls.id) }
                                            .padding(vertical = 4.dp),
                                        color = NaturalPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            if (filteredExams.isNotEmpty()) {
                                Text("Exams (${filteredExams.size}):", fontWeight = FontWeight.Bold, color = NaturalPrimary)
                                filteredExams.forEach { ex ->
                                    Text(
                                        "• ${ex.examName} (${ex.examDate})",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenExam(ex.id) }
                                            .padding(vertical = 4.dp),
                                        color = NaturalPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                            if (filteredStudents.isNotEmpty()) {
                                Text("Students (${filteredStudents.size}):", fontWeight = FontWeight.Bold, color = NaturalPrimary)
                                filteredStudents.forEach { std ->
                                    Text(
                                        "• Roll #${std.rollNumber} - ${std.name}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenStudent(std.id) }
                                            .padding(vertical = 4.dp),
                                        color = NaturalPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3-Column Metric Cards in Natural Tones (Classes, Students, Exams)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NaturalStatCard(
                    label = "Classes",
                    value = String.format("%02d", classes.size),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToClasses
                )
                NaturalStatCard(
                    label = "Students",
                    value = "${students.filter { it.isActive }.size}",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToStudents
                )
                NaturalStatCard(
                    label = "Exams",
                    value = "${exams.size}",
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToExams
                )
            }
        }

        // Quick Actions or Demo Banner
        if (classes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = NaturalSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.horizontalGradient(listOf(NaturalOutline, NaturalOutline)))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NaturalPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                modifier = Modifier.size(28.dp),
                                tint = NaturalPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No Classes Created Yet",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = NaturalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Get started by creating your first class roster or load sample demo data for GHSS Ugali.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = NaturalTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = onCreateClassWizard,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NaturalPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Create Class", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = onLoadDemoData,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NaturalAccentLime,
                                    contentColor = NaturalAccentDark
                                ),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline)
                            ) {
                                Text("Load Demo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // "My Classes" Section Header with "View All" pill button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "My Classes",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = NaturalTextPrimary
                )
                Surface(
                    onClick = onNavigateToClasses,
                    shape = RoundedCornerShape(50),
                    color = NaturalAccentLime
                ) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NaturalPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Classes List Cards
        if (classes.isNotEmpty()) {
            items(classes.take(3)) { schoolClass ->
                val classStudentCount = students.count { it.classId == schoolClass.id && it.isActive }
                NaturalClassCard(
                    schoolClass = schoolClass,
                    studentCount = classStudentCount,
                    onOpenClass = { onOpenClass(schoolClass.id) },
                    onCreateExam = { onCreateExamForClass(schoolClass.id) }
                )
            }
        }

        // Recent Exams Section
        if (exams.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Exams",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = NaturalTextPrimary
                    )
                    Surface(
                        onClick = onNavigateToExams,
                        shape = RoundedCornerShape(50),
                        color = NaturalSecondaryContainer,
                        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline)
                    ) {
                        Text(
                            text = "All (${exams.size})",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NaturalTextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            items(exams.take(3)) { exam ->
                val examClass = classes.firstOrNull { it.id == exam.classId }
                NaturalExamCard(
                    exam = exam,
                    schoolClass = examClass,
                    onOpen = { onOpenExam(exam.id) }
                )
            }
        }
    }
}

@Composable
fun NaturalStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = NaturalPrimaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                ),
                color = NaturalAccentDark.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                ),
                color = NaturalPrimary
            )
        }
    }
}

@Composable
fun NaturalClassCard(
    schoolClass: SchoolClass,
    studentCount: Int,
    onOpenClass: () -> Unit,
    onCreateExam: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = NaturalSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = schoolClass.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = NaturalTextPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Academic Year: ${schoolClass.academicYear}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NaturalTextSecondary
                    )
                }

                // Student Count Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NaturalSecondaryContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline)
                ) {
                    Text(
                        text = "$studentCount STUDENTS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            fontSize = 10.sp
                        ),
                        color = NaturalTextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons Row matching Natural Tones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onCreateExam,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaturalPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "Create New Exam",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }

                Button(
                    onClick = onOpenClass,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaturalSecondaryContainer,
                        contentColor = NaturalPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline)
                ) {
                    Text(
                        text = "Open Class",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
fun NaturalExamCard(
    exam: Exam,
    schoolClass: SchoolClass?,
    onOpen: () -> Unit
) {
    Surface(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = NaturalSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (exam.isDraft) NaturalPrimaryContainer else NaturalAccentLime
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (exam.isDraft) Icons.Default.EditNote else Icons.Default.Assessment,
                        contentDescription = null,
                        tint = NaturalPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = exam.examName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NaturalTextPrimary
                    )
                    Text(
                        text = "${schoolClass?.displayName ?: "Class"}  •  Date: ${exam.examDate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NaturalTextSecondary
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (exam.isDraft) NaturalSecondaryContainer else NaturalAccentLime,
                border = androidx.compose.foundation.BorderStroke(1.dp, NaturalOutline)
            ) {
                Text(
                    text = if (exam.isDraft) "Draft" else "Published",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (exam.isDraft) NaturalTextSecondary else NaturalPrimary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
