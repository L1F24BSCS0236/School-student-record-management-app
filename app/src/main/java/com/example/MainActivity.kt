package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.SchoolClass
import com.example.data.model.TeacherSettings
import com.example.ui.components.SchoolHeader
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ClassDetailScreen
import com.example.ui.screens.ClassPerformanceScreen
import com.example.ui.screens.ClassesScreen
import com.example.ui.screens.CreateClassWizardScreen
import com.example.ui.screens.CreateExamScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ExamResultDetailScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.MarksEntryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.viewmodel.SchoolViewModel

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Home, Icons.Outlined.Home)
    object Classes : Screen("classes", "Classes", Icons.Filled.School, Icons.Outlined.School)
    object Exams : Screen("exams", "Exams", Icons.Filled.Assessment, Icons.Outlined.Assessment)
    object Students : Screen("students", "Students", Icons.Filled.Group, Icons.Outlined.Group)
    object Settings : Screen("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)

    // Sub-screens
    object CreateClassWizard : Screen("create_class_wizard", "Create Class", Icons.Filled.School, Icons.Outlined.School)
    object ClassDetail : Screen("class_detail/{classId}", "Class Details", Icons.Filled.School, Icons.Outlined.School) {
        fun createRoute(classId: Long) = "class_detail/$classId"
    }
    object CreateExam : Screen("create_exam?classId={classId}", "Create Exam", Icons.Filled.Assessment, Icons.Outlined.Assessment) {
        fun createRoute(classId: Long?) = if (classId != null) "create_exam?classId=$classId" else "create_exam"
    }
    object MarksEntry : Screen("marks_entry/{examId}", "Marks Entry", Icons.Filled.Assessment, Icons.Outlined.Assessment) {
        fun createRoute(examId: Long) = "marks_entry/$examId"
    }
    object ExamResultDetail : Screen("exam_result/{examId}", "Exam Results", Icons.Filled.Assessment, Icons.Outlined.Assessment) {
        fun createRoute(examId: Long) = "exam_result/$examId"
    }
    object StudentDetail : Screen("student_detail/{studentId}", "Student Profile", Icons.Filled.Group, Icons.Outlined.Group) {
        fun createRoute(studentId: Long) = "student_detail/$studentId"
    }
    object ClassPerformance : Screen("class_performance/{classId}", "Class Analytics", Icons.Filled.Assessment, Icons.Outlined.Assessment) {
        fun createRoute(classId: Long) = "class_performance/$classId"
    }
}

class MainActivity : ComponentActivity() {

    private val viewModel: SchoolViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: SchoolViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val classes by viewModel.allClasses.collectAsState()
    val students by viewModel.allStudents.collectAsState()
    val exams by viewModel.allExams.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isTeacherUnlocked by viewModel.isTeacherUnlocked.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    if (!isTeacherUnlocked && settings.isPinEnabled) {
        AuthScreen(
            settings = settings,
            onUnlockSuccess = { viewModel.unlockTeacher(settings.teacherPin) }
        )
        return
    }

    val bottomNavItems = listOf(
        Screen.Dashboard,
        Screen.Classes,
        Screen.Exams,
        Screen.Students,
        Screen.Settings
    )

    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            SchoolHeader(
                settings = settings,
                searchQuery = searchQuery,
                onSearchQueryChange = { viewModel.setSearchQuery(it) },
                onOpenSettings = {
                    navController.navigate(Screen.Settings.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onLockApp = { viewModel.lockTeacher() }
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    tonalElevation = 0.dp
                ) {
                    bottomNavItems.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (screen == Screen.Classes && classes.isNotEmpty()) {
                                    BadgedBox(
                                        badge = {
                                            Badge { Text("${classes.size}") }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                            contentDescription = screen.title
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                        contentDescription = screen.title
                                    )
                                }
                            },
                            label = { 
                                Text(
                                    screen.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal
                                    )
                                ) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = com.example.ui.theme.NaturalPrimary,
                                selectedTextColor = com.example.ui.theme.NaturalPrimary,
                                indicatorColor = com.example.ui.theme.NaturalPrimaryContainer,
                                unselectedIconColor = com.example.ui.theme.NaturalTextSecondary,
                                unselectedTextColor = com.example.ui.theme.NaturalTextSecondary
                            ),
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Dashboard
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    classes = classes,
                    students = students,
                    exams = exams,
                    settings = settings,
                    searchQuery = searchQuery,
                    onNavigateToClasses = { navController.navigate(Screen.Classes.route) },
                    onNavigateToExams = { navController.navigate(Screen.Exams.route) },
                    onNavigateToStudents = { navController.navigate(Screen.Students.route) },
                    onOpenClass = { classId -> navController.navigate(Screen.ClassDetail.createRoute(classId)) },
                    onCreateClassWizard = { navController.navigate(Screen.CreateClassWizard.route) },
                    onCreateExamForClass = { classId -> navController.navigate(Screen.CreateExam.createRoute(classId)) },
                    onOpenExam = { examId ->
                        val exam = exams.firstOrNull { it.id == examId }
                        if (exam?.isDraft == true) {
                            navController.navigate(Screen.MarksEntry.createRoute(examId))
                        } else {
                            navController.navigate(Screen.ExamResultDetail.createRoute(examId))
                        }
                    },
                    onOpenStudent = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) },
                    onLoadDemoData = { viewModel.loadDemoData() }
                )
            }

            // Classes List Screen
            composable(Screen.Classes.route) {
                ClassesScreen(
                    classes = classes,
                    students = students,
                    searchQuery = searchQuery,
                    onOpenClass = { classId -> navController.navigate(Screen.ClassDetail.createRoute(classId)) },
                    onCreateClassWizard = { navController.navigate(Screen.CreateClassWizard.route) },
                    onCreateExam = { classId -> navController.navigate(Screen.CreateExam.createRoute(classId)) },
                    onDeleteClass = { viewModel.deleteClass(it) }
                )
            }

            // Create Class Wizard
            composable(Screen.CreateClassWizard.route) {
                CreateClassWizardScreen(
                    defaultYear = settings.defaultAcademicYear,
                    onClassCreated = { classId, _ ->
                        navController.navigate(Screen.ClassDetail.createRoute(classId)) {
                            popUpTo(Screen.Classes.route)
                        }
                    },
                    onCancel = { navController.popBackStack() },
                    onOpenClass = { classId ->
                        navController.navigate(Screen.ClassDetail.createRoute(classId)) {
                            popUpTo(Screen.Classes.route)
                        }
                    },
                    onCreateExamForClass = { classId ->
                        navController.navigate(Screen.CreateExam.createRoute(classId)) {
                            popUpTo(Screen.Classes.route)
                        }
                    },
                    onSaveClassAction = { className, section, year, list, onSuccess ->
                        viewModel.createClassWithStudents(className, section, year, list, onSuccess)
                    }
                )
            }

            // Class Detail
            composable(
                route = Screen.ClassDetail.route,
                arguments = listOf(navArgument("classId") { type = NavType.LongType })
            ) { backStackEntry ->
                val classId = backStackEntry.arguments?.getLong("classId") ?: 0L
                val currentClass = classes.firstOrNull { it.id == classId }
                val classStudents by viewModel.getStudentsForClass(classId).collectAsState(initial = emptyList())
                val classExams by viewModel.getExamsForClass(classId).collectAsState(initial = emptyList())

                if (currentClass != null) {
                    ClassDetailScreen(
                        schoolClass = currentClass,
                        students = classStudents,
                        exams = classExams,
                        onBack = { navController.popBackStack() },
                        onCreateExam = { navController.navigate(Screen.CreateExam.createRoute(classId)) },
                        onOpenExam = { examId ->
                            val exam = classExams.firstOrNull { it.id == examId }
                            if (exam?.isDraft == true) {
                                navController.navigate(Screen.MarksEntry.createRoute(examId))
                            } else {
                                navController.navigate(Screen.ExamResultDetail.createRoute(examId))
                            }
                        },
                        onOpenStudent = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) },
                        onOpenClassPerformance = { cId -> navController.navigate(Screen.ClassPerformance.createRoute(cId)) },
                        onAddStudent = { roll, name -> viewModel.addStudent(classId, roll, name) },
                        onUpdateStudent = { student -> viewModel.updateStudent(student) },
                        onRemoveStudent = { student, permanent -> viewModel.removeStudent(student, permanent) },
                        onImportStudents = { raw -> viewModel.importStudentsToClass(classId, raw) {} }
                    )
                }
            }

            // Create Exam
            composable(
                route = Screen.CreateExam.route,
                arguments = listOf(navArgument("classId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { backStackEntry ->
                val classIdStr = backStackEntry.arguments?.getString("classId")
                val initialClassId = classIdStr?.toLongOrNull()

                CreateExamScreen(
                    classes = classes,
                    initialClassId = initialClassId,
                    students = students,
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onCheckDuplicate = { cId, name -> viewModel.checkDuplicateExamName(cId, name) },
                    onCreateExamWithSubjects = { cId, name, date, passPct, selectedSubjects, onSuccess ->
                        viewModel.createNewExamWithSubjects(cId, name, date, passPct, selectedSubjects, onSuccess)
                    },
                    onExamCreated = { newExamId ->
                        navController.navigate(Screen.MarksEntry.createRoute(newExamId)) {
                            popUpTo(Screen.Exams.route)
                        }
                    }
                )
            }

            // Marks Entry Screen
            composable(
                route = Screen.MarksEntry.route,
                arguments = listOf(navArgument("examId") { type = NavType.LongType })
            ) { backStackEntry ->
                val examId = backStackEntry.arguments?.getLong("examId") ?: 0L
                val currentExam by viewModel.getExamById(examId).collectAsState(initial = null)
                val examSubjects by viewModel.getExamSubjects(examId).collectAsState(initial = emptyList())
                val results by viewModel.getExamResultsFlow(examId).collectAsState(initial = emptyList())

                if (currentExam != null) {
                    val examClass = classes.firstOrNull { it.id == currentExam!!.classId }
                    val classStudents by viewModel.getStudentsForClass(currentExam!!.classId).collectAsState(initial = emptyList())

                    if (examClass != null) {
                        MarksEntryScreen(
                            schoolClass = examClass,
                            exam = currentExam!!,
                            examSubjects = examSubjects,
                            students = classStudents,
                            initialResults = results,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onSaveSubjectMarks = { marksMap, remarksMap, isDraft, onSuccess ->
                                viewModel.saveExamSubjectMarks(examId, marksMap, remarksMap, isDraft, onSuccess)
                            },
                            onViewFullResults = {
                                navController.navigate(Screen.ExamResultDetail.createRoute(examId)) {
                                    popUpTo(Screen.MarksEntry.createRoute(examId)) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }

            // Exam Result Detail
            composable(
                route = Screen.ExamResultDetail.route,
                arguments = listOf(navArgument("examId") { type = NavType.LongType })
            ) { backStackEntry ->
                val examId = backStackEntry.arguments?.getLong("examId") ?: 0L
                val currentExam by viewModel.getExamById(examId).collectAsState(initial = null)
                val results by viewModel.getExamResultsFlow(examId).collectAsState(initial = emptyList())

                if (currentExam != null) {
                    val examClass = classes.firstOrNull { it.id == currentExam!!.classId }
                    if (examClass != null) {
                        ExamResultDetailScreen(
                            schoolClass = examClass,
                            exam = currentExam!!,
                            results = results,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onEditMarks = { navController.navigate(Screen.MarksEntry.createRoute(examId)) },
                            onOpenStudent = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) },
                            onSaveRemark = { studentId, remark ->
                                viewModel.saveExamSubjectMarks(
                                    examId,
                                    emptyMap(),
                                    mapOf(studentId to remark),
                                    currentExam!!.isDraft
                                ) {}
                            },
                            onDeleteExam = { viewModel.deleteExam(it) }
                        )
                    }
                }
            }

            // All Exams Screen
            composable(Screen.Exams.route) {
                ExamsScreen(
                    exams = exams,
                    classes = classes,
                    searchQuery = searchQuery,
                    onOpenExam = { examId ->
                        val exam = exams.firstOrNull { it.id == examId }
                        if (exam?.isDraft == true) {
                            navController.navigate(Screen.MarksEntry.createRoute(examId))
                        } else {
                            navController.navigate(Screen.ExamResultDetail.createRoute(examId))
                        }
                    },
                    onCreateExam = { navController.navigate(Screen.CreateExam.createRoute(classes.firstOrNull()?.id)) },
                    onDeleteExam = { viewModel.deleteExam(it) }
                )
            }

            // Students Screen
            composable(Screen.Students.route) {
                StudentsScreen(
                    students = students,
                    classes = classes,
                    searchQuery = searchQuery,
                    onOpenStudent = { studentId -> navController.navigate(Screen.StudentDetail.createRoute(studentId)) }
                )
            }

            // Student Detail Screen
            composable(
                route = Screen.StudentDetail.route,
                arguments = listOf(navArgument("studentId") { type = NavType.LongType })
            ) { backStackEntry ->
                val studentId = backStackEntry.arguments?.getLong("studentId") ?: 0L
                val currentStudent by viewModel.getStudentById(studentId).collectAsState(initial = null)
                val history by viewModel.getStudentPerformanceHistory(studentId).collectAsState(initial = emptyList())

                if (currentStudent != null) {
                    val studentClass = classes.firstOrNull { it.id == currentStudent!!.classId }
                    StudentDetailScreen(
                        student = currentStudent!!,
                        schoolClass = studentClass,
                        history = history,
                        settings = settings,
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // Class Performance Screen
            composable(
                route = Screen.ClassPerformance.route,
                arguments = listOf(navArgument("classId") { type = NavType.LongType })
            ) { backStackEntry ->
                val classId = backStackEntry.arguments?.getLong("classId") ?: 0L
                val currentClass = classes.firstOrNull { it.id == classId }
                val classStudents by viewModel.getStudentsForClass(classId).collectAsState(initial = emptyList())
                val classExams by viewModel.getExamsForClass(classId).collectAsState(initial = emptyList())

                if (currentClass != null) {
                    ClassPerformanceScreen(
                        schoolClass = currentClass,
                        students = classStudents,
                        exams = classExams,
                        allExamResults = emptyList(),
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            // Settings Screen
            composable(Screen.Settings.route) {
                SettingsScreen(
                    currentSettings = settings,
                    onBack = { navController.popBackStack() },
                    onSaveSettings = { viewModel.updateSettings(it) },
                    onLoadDemoData = { viewModel.loadDemoData() },
                    onResetAllData = { viewModel.resetAllData() }
                )
            }
        }
    }
}
