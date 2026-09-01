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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.School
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
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.ui.components.ConfirmDeleteDialog
import com.example.ui.theme.FailRed
import com.example.ui.theme.NaturalAccentDark
import com.example.ui.theme.NaturalAccentLime
import com.example.ui.theme.NaturalOutline
import com.example.ui.theme.NaturalPrimary
import com.example.ui.theme.NaturalSecondaryContainer
import com.example.ui.theme.NaturalSurface
import com.example.ui.theme.NaturalTextPrimary
import com.example.ui.theme.NaturalTextSecondary

@Composable
fun ClassesScreen(
    classes: List<SchoolClass>,
    students: List<Student>,
    searchQuery: String,
    onOpenClass: (Long) -> Unit,
    onCreateClassWizard: () -> Unit,
    onCreateExam: (Long) -> Unit,
    onDeleteClass: (SchoolClass) -> Unit,
    modifier: Modifier = Modifier
) {
    var classToDelete by remember { mutableStateOf<SchoolClass?>(null) }
    var localFilter by remember { mutableStateOf("") }

    val combinedFilter = if (searchQuery.isNotBlank()) searchQuery else localFilter

    val filteredClasses = if (combinedFilter.isBlank()) classes else {
        classes.filter {
            it.displayName.contains(combinedFilter, ignoreCase = true) ||
                    it.academicYear.contains(combinedFilter, ignoreCase = true)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateClassWizard,
                containerColor = NaturalAccentLime,
                contentColor = NaturalAccentDark,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("create_class_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create New Class", modifier = Modifier.size(26.dp))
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

            // Title & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "My Classes",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = NaturalTextPrimary
                    )
                    Text(
                        text = "Manage classes and student rosters",
                        style = MaterialTheme.typography.bodySmall,
                        color = NaturalTextSecondary
                    )
                }

                Button(
                    onClick = onCreateClassWizard,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NaturalPrimary,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("create_class_top_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New Class", fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = localFilter,
                onValueChange = { localFilter = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("classes_search_bar"),
                placeholder = { Text("Filter classes by name or year...", color = NaturalTextSecondary.copy(alpha = 0.7f)) },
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

            if (filteredClasses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = NaturalTextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (classes.isEmpty()) "No classes created yet" else "No matching classes found",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NaturalTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (classes.isEmpty()) "Create your first class with students to get started." else "Try searching with a different keyword.",
                            style = MaterialTheme.typography.bodySmall,
                            color = NaturalTextSecondary
                        )
                        if (classes.isEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onCreateClassWizard,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NaturalPrimary,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text("Create New Class", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(filteredClasses, key = { it.id }) { schoolClass ->
                        val count = students.count { it.classId == schoolClass.id && it.isActive }
                        ClassListItemCard(
                            schoolClass = schoolClass,
                            studentCount = count,
                            onOpenClass = { onOpenClass(schoolClass.id) },
                            onCreateExam = { onCreateExam(schoolClass.id) },
                            onDelete = { classToDelete = schoolClass }
                        )
                    }
                }
            }
        }
    }

    if (classToDelete != null) {
        ConfirmDeleteDialog(
            title = "Delete Class ${classToDelete!!.displayName}?",
            message = "Are you sure you want to delete this class? This will also remove associated student lists and exams.",
            confirmText = "Delete Class",
            onConfirm = {
                onDeleteClass(classToDelete!!)
                classToDelete = null
            },
            onDismiss = { classToDelete = null }
        )
    }
}

@Composable
fun ClassListItemCard(
    schoolClass: SchoolClass,
    studentCount: Int,
    onOpenClass: () -> Unit,
    onCreateExam: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = NaturalSecondaryContainer,
                        border = BorderStroke(1.dp, NaturalOutline)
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

                    Spacer(modifier = Modifier.width(4.dp))

                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = NaturalTextSecondary)
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Open Class") },
                                onClick = {
                                    showMenu = false
                                    onOpenClass()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Create Exam") },
                                onClick = {
                                    showMenu = false
                                    onCreateExam()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Delete Class", color = FailRed) },
                                onClick = {
                                    showMenu = false
                                    onDelete()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Delete, contentDescription = null, tint = FailRed)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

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
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Create Exam", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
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
                    border = BorderStroke(1.dp, NaturalOutline)
                ) {
                    Text("Open Class", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
