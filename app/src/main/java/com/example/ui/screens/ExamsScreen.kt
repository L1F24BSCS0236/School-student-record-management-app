package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Exam
import com.example.data.model.SchoolClass
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.theme.FailRed
import com.example.ui.theme.NaturalAccentDark
import com.example.ui.theme.NaturalAccentLime
import com.example.ui.theme.NaturalOutline
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface
import com.example.ui.theme.NaturalTextPrimary
import com.example.ui.theme.NaturalTextSecondary

@Composable
fun ExamsScreen(
    exams: List<Exam>,
    classes: List<SchoolClass>,
    searchQuery: String,
    onOpenExam: (Long) -> Unit,
    onCreateExam: () -> Unit,
    onDeleteExam: (Exam) -> Unit,
    modifier: Modifier = Modifier
) {
    var localSearch by remember { mutableStateOf("") }
    var selectedClassFilter by remember { mutableStateOf<Long?>(null) }
    var examToDelete by remember { mutableStateOf<Exam?>(null) }

    val activeSearch = if (searchQuery.isNotBlank()) searchQuery else localSearch

    val filteredExams = exams.filter { exam ->
        val matchesClass = selectedClassFilter == null || exam.classId == selectedClassFilter
        val matchesText = activeSearch.isBlank() ||
                exam.examName.contains(activeSearch, ignoreCase = true) ||
                exam.examDate.contains(activeSearch, ignoreCase = true)
        matchesClass && matchesText
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            if (classes.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onCreateExam,
                    containerColor = NaturalAccentLime,
                    contentColor = NaturalAccentDark,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.testTag("create_exam_fab_main")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create New Exam", modifier = Modifier.size(26.dp))
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Exams & Tests",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = NaturalTextPrimary
                    )
                    Text(
                        text = "${exams.size} Exams recorded across all classes",
                        style = MaterialTheme.typography.bodySmall,
                        color = NaturalTextSecondary
                    )
                }

                if (classes.isNotEmpty()) {
                    Button(
                        onClick = onCreateExam,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaturalPrimary,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Exam", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = localSearch,
                onValueChange = { localSearch = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exams_search_bar"),
                placeholder = { Text("Search exams by title or date...", color = NaturalTextSecondary.copy(alpha = 0.7f)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = NaturalPrimary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = NaturalTextPrimary,
                    unfocusedTextColor = NaturalTextPrimary,
                    focusedBorderColor = NaturalPrimary,
                    unfocusedBorderColor = NaturalOutline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = NaturalSecondaryContainer
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredExams.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Assessment,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = NaturalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (exams.isEmpty()) "No exams recorded yet" else "No matching exams found",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NaturalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (exams.isEmpty()) "Create an exam to begin entering marks for your class." else "Try searching with a different keyword.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NaturalTextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredExams, key = { it.id }) { exam ->
                        val examClass = classes.firstOrNull { it.id == exam.classId }
                        var showMenu by remember { mutableStateOf(false) }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenExam(exam.id) },
                            shape = RoundedCornerShape(20.dp),
                            color = NaturalSurface,
                            border = BorderStroke(1.dp, NaturalOutline),
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exam.examName,
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                            color = NaturalTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${examClass?.displayName ?: "Class"} • Date: ${exam.examDate}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NaturalTextSecondary
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (exam.isDraft) NaturalSecondaryContainer else NaturalAccentLime,
                                            border = BorderStroke(1.dp, NaturalOutline)
                                        ) {
                                            Text(
                                                text = if (exam.isDraft) "Draft" else "Published",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (exam.isDraft) NaturalTextSecondary else NaturalPrimary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }

                                        Box {
                                            IconButton(onClick = { showMenu = true }) {
                                                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = NaturalTextSecondary)
                                            }
                                            DropdownMenu(
                                                expanded = showMenu,
                                                onDismissRequest = { showMenu = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Open Results & Marks") },
                                                    onClick = {
                                                        showMenu = false
                                                        onOpenExam(exam.id)
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Delete Exam", color = FailRed) },
                                                    onClick = {
                                                        showMenu = false
                                                        examToDelete = exam
                                                    },
                                                    leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = FailRed) }
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "English Max: ${exam.englishTotalMarks.toInt()}  |  Urdu Max: ${exam.urduTotalMarks.toInt()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NaturalTextSecondary
                                    )
                                    Text(
                                        text = "Pass: ${exam.passingPercentage.toInt()}%",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = NaturalPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (examToDelete != null) {
        ConfirmDeleteDialog(
            title = "Delete Exam ${examToDelete!!.examName}?",
            message = "Are you sure you want to delete this exam? All student marks recorded for this exam will be permanently removed.",
            confirmText = "Delete Exam",
            onConfirm = {
                onDeleteExam(examToDelete!!)
                examToDelete = null
            },
            onDismiss = { examToDelete = null }
        )
    }
}
