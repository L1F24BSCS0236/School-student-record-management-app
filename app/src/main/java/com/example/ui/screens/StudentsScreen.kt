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
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.ui.theme.NaturalOutline
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalPrimaryContainer
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface
import com.example.ui.theme.NaturalTextPrimary
import com.example.ui.theme.NaturalTextSecondary

@Composable
fun StudentsScreen(
    students: List<Student>,
    classes: List<SchoolClass>,
    searchQuery: String,
    onOpenStudent: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var localSearch by remember { mutableStateOf("") }
    val classMap = remember(classes) { classes.associateBy { it.id } }

    val activeSearch = if (searchQuery.isNotBlank()) searchQuery else localSearch

    val activeStudents = students.filter { it.isActive }
    val filteredStudents = if (activeSearch.isBlank()) activeStudents else {
        activeStudents.filter {
            it.name.contains(activeSearch, ignoreCase = true) ||
                    it.rollNumber.toString().contains(activeSearch) ||
                    (classMap[it.classId]?.displayName?.contains(activeSearch, ignoreCase = true) == true)
        }
    }.sortedWith(compareBy<Student> { it.classId }.thenBy { it.rollNumber })

    Scaffold(modifier = modifier.fillMaxSize()) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Column {
                Text(
                    text = "Student Directory",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = NaturalTextPrimary
                )
                Text(
                    text = "${activeStudents.size} Enrolled students across all classes",
                    style = MaterialTheme.typography.bodySmall,
                    color = NaturalTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = localSearch,
                onValueChange = { localSearch = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("students_search_bar"),
                placeholder = { Text("Search by student name, roll # or class...", color = NaturalTextSecondary.copy(alpha = 0.7f)) },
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

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = NaturalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (students.isEmpty()) "No students registered yet" else "No matching students found",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NaturalTextPrimary
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredStudents, key = { it.id }) { student ->
                        val studentClass = classMap[student.classId]

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenStudent(student.id) },
                            shape = RoundedCornerShape(18.dp),
                            color = NaturalSurface,
                            border = BorderStroke(1.dp, NaturalOutline),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = NaturalPrimaryContainer,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${student.rollNumber}",
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = NaturalPrimary
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = NaturalTextPrimary
                                        )
                                        Text(
                                            text = "Roll #${student.rollNumber}  •  ${studentClass?.displayName ?: "Class"}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NaturalTextSecondary
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NaturalSecondaryContainer,
                                    border = BorderStroke(1.dp, NaturalOutline)
                                ) {
                                    Text(
                                        text = studentClass?.displayName ?: "Class",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        ),
                                        color = NaturalTextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
