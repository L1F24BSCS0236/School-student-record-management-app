package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.ExamSubject
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.StudentExamHistoryItem
import com.example.data.model.StudentExamMark
import com.example.data.model.StudentExamSummary
import com.example.data.model.StudentSubjectMark
import com.example.data.model.Subject
import com.example.data.model.SubjectScore
import com.example.data.model.TeacherSettings
import com.example.data.repository.SchoolRepository
import com.example.util.CalculationEngine
import com.example.util.ExcelHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SchoolViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: SchoolRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = SchoolRepository(db.schoolDao())
        viewModelScope.launch {
            repository.getAllSubjectsDirect()
        }
    }

    val allClasses: StateFlow<List<SchoolClass>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allStudents: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExams: StateFlow<List<Exam>> = repository.allExams
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSubjects: StateFlow<List<Subject>> = repository.allSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Subject.DEFAULT_SUBJECTS)

    val settings: StateFlow<TeacherSettings> = repository.settings
        .combine(MutableStateFlow(Unit)) { s, _ -> s ?: TeacherSettings() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TeacherSettings())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _isTeacherUnlocked = MutableStateFlow(true)
    val isTeacherUnlocked: StateFlow<Boolean> = _isTeacherUnlocked.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    fun lockTeacher() {
        if (settings.value.isPinEnabled) {
            _isTeacherUnlocked.value = false
        }
    }

    fun unlockTeacher(pin: String): Boolean {
        if (!settings.value.isPinEnabled || pin == settings.value.teacherPin) {
            _isTeacherUnlocked.value = true
            return true
        }
        return false
    }

    // --- Class & Student Management ---

    fun createClassWithStudents(
        className: String,
        section: String,
        academicYear: String,
        studentsList: List<Pair<Int, String>>,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val newClass = SchoolClass(
                    className = className.trim(),
                    section = section.trim().uppercase(),
                    academicYear = academicYear.trim()
                )
                val classId = repository.insertClass(newClass)

                val students = studentsList
                    .filter { it.second.isNotBlank() }
                    .map { (roll, name) ->
                        Student(
                            classId = classId,
                            rollNumber = roll,
                            name = name.trim(),
                            isActive = true
                        )
                    }
                if (students.isNotEmpty()) {
                    repository.insertStudents(students)
                }

                _userMessage.value = "Class ${newClass.displayName} created successfully with ${students.size} students!"
                onSuccess(classId)
            } catch (e: Exception) {
                _userMessage.value = "Error creating class: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateClass(schoolClass: SchoolClass) {
        viewModelScope.launch {
            try {
                repository.updateClass(schoolClass)
                _userMessage.value = "Class updated successfully"
            } catch (e: Exception) {
                _userMessage.value = "Error updating class: ${e.localizedMessage}"
            }
        }
    }

    fun deleteClass(schoolClass: SchoolClass) {
        viewModelScope.launch {
            try {
                repository.deleteClassById(schoolClass.id)
                _userMessage.value = "Class deleted"
            } catch (e: Exception) {
                _userMessage.value = "Error deleting class: ${e.localizedMessage}"
            }
        }
    }

    fun getStudentsForClass(classId: Long): Flow<List<Student>> {
        return repository.getStudentsForClass(classId)
    }

    fun addStudent(classId: Long, rollNumber: Int, name: String) {
        viewModelScope.launch {
            try {
                val newStudent = Student(
                    classId = classId,
                    rollNumber = rollNumber,
                    name = name.trim(),
                    isActive = true
                )
                repository.insertStudent(newStudent)
                _userMessage.value = "Student ${newStudent.name} added"
            } catch (e: Exception) {
                _userMessage.value = "Error adding student: ${e.localizedMessage}"
            }
        }
    }

    fun updateStudent(student: Student) {
        viewModelScope.launch {
            try {
                repository.updateStudent(student)
                _userMessage.value = "Student updated"
            } catch (e: Exception) {
                _userMessage.value = "Error updating student: ${e.localizedMessage}"
            }
        }
    }

    fun removeStudent(student: Student, permanently: Boolean = false) {
        viewModelScope.launch {
            try {
                if (permanently) {
                    repository.deleteStudent(student)
                    _userMessage.value = "Student removed"
                } else {
                    repository.setStudentActiveStatus(student.id, false)
                    _userMessage.value = "Student marked inactive (historical marks preserved)"
                }
            } catch (e: Exception) {
                _userMessage.value = "Error removing student: ${e.localizedMessage}"
            }
        }
    }

    fun importStudentsToClass(classId: Long, rawText: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            try {
                val parsed = ExcelHelper.parseStudentListText(rawText)
                if (parsed.isEmpty()) {
                    _userMessage.value = "No valid student records found in input."
                    return@launch
                }
                val existing = repository.getStudentsForClassDirect(classId)
                val existingRolls = existing.map { it.rollNumber }.toSet()

                val toInsert = parsed.filter { it.rollNumber !in existingRolls }.map {
                    Student(
                        classId = classId,
                        rollNumber = it.rollNumber,
                        name = it.name,
                        isActive = true
                    )
                }

                if (toInsert.isNotEmpty()) {
                    repository.insertStudents(toInsert)
                    _userMessage.value = "Successfully imported ${toInsert.size} new students!"
                    onComplete(toInsert.size)
                } else {
                    _userMessage.value = "All students already exist in this class."
                }
            } catch (e: Exception) {
                _userMessage.value = "Import error: ${e.localizedMessage}"
            }
        }
    }

    // --- Exam & Multi-Subject Management ---

    fun getExamsForClass(classId: Long): Flow<List<Exam>> {
        return repository.getExamsForClass(classId)
    }

    fun getExamById(examId: Long): Flow<Exam?> {
        return repository.getExamById(examId)
    }

    fun getClassById(classId: Long): Flow<SchoolClass?> {
        return repository.getClassById(classId)
    }

    fun getStudentById(studentId: Long): Flow<Student?> {
        return repository.getStudentById(studentId)
    }

    fun getExamSubjects(examId: Long): Flow<List<ExamSubject>> {
        return repository.getExamSubjects(examId)
    }

    suspend fun getExamSubjectsDirect(examId: Long): List<ExamSubject> {
        return repository.getExamSubjectsDirect(examId)
    }

    suspend fun checkDuplicateExamName(classId: Long, examName: String): Boolean {
        val existingExams = repository.getExamsForClassDirect(classId)
        return existingExams.any { it.examName.trim().equals(examName.trim(), ignoreCase = true) }
    }

    /**
     * Creates a new exam with selected dynamic subjects and custom total marks per subject.
     * Automatically pulls permanent students from the selected class. Zero re-entry!
     */
    fun createNewExamWithSubjects(
        classId: Long,
        examName: String,
        examDate: String,
        passingPercentage: Double,
        selectedSubjects: List<Pair<String, Double>>, // subjectName -> totalMarks
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val engTotal = selectedSubjects.firstOrNull { it.first.equals("English", ignoreCase = true) }?.second ?: 100.0
                val urduTotal = selectedSubjects.firstOrNull { it.first.equals("Urdu", ignoreCase = true) }?.second ?: 100.0

                val newExam = Exam(
                    classId = classId,
                    examName = examName.trim(),
                    examDate = examDate.trim(),
                    englishTotalMarks = engTotal,
                    urduTotalMarks = urduTotal,
                    passingPercentage = passingPercentage,
                    isDraft = true
                )
                val examId = repository.insertExam(newExam)

                // Insert selected ExamSubjects
                val examSubjects = selectedSubjects.mapIndexed { index, (sName, totalM) ->
                    ExamSubject(
                        examId = examId,
                        subjectName = sName,
                        totalMarks = totalM,
                        displayOrder = index + 1
                    )
                }
                repository.insertExamSubjects(examSubjects)

                // Initialize empty subject marks for existing class students
                val students = repository.getStudentsForClassDirect(classId).filter { it.isActive }
                val initialSubjectMarks = mutableListOf<StudentSubjectMark>()
                val initialSummaries = mutableListOf<StudentExamSummary>()

                students.forEach { student ->
                    selectedSubjects.forEach { (sName, _) ->
                        initialSubjectMarks.add(
                            StudentSubjectMark(
                                examId = examId,
                                studentId = student.id,
                                subjectName = sName,
                                marksObtained = null
                            )
                        )
                    }
                    initialSummaries.add(
                        StudentExamSummary(
                            examId = examId,
                            studentId = student.id,
                            teacherRemarks = null
                        )
                    )
                }

                if (initialSubjectMarks.isNotEmpty()) {
                    repository.insertSubjectMarks(initialSubjectMarks)
                }
                if (initialSummaries.isNotEmpty()) {
                    repository.insertStudentExamSummaries(initialSummaries)
                }

                _userMessage.value = "Exam '${newExam.examName}' created with ${selectedSubjects.size} subjects for ${students.size} students!"
                onSuccess(examId)
            } catch (e: Exception) {
                _userMessage.value = "Error creating exam: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * Saves marks for dynamic subjects.
     * marksMap: studentId -> (subjectName -> marksObtained)
     */
    fun saveExamSubjectMarks(
        examId: Long,
        marksMap: Map<Long, Map<String, Double?>>,
        remarksMap: Map<Long, String>,
        isDraft: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val exam = repository.getExamByIdDirect(examId)
                if (exam != null) {
                    repository.updateExam(exam.copy(isDraft = isDraft))

                    val subjectMarksList = mutableListOf<StudentSubjectMark>()
                    val summaryList = mutableListOf<StudentExamSummary>()

                    marksMap.forEach { (studentId, subMarks) ->
                        subMarks.forEach { (sName, obtMarks) ->
                            subjectMarksList.add(
                                StudentSubjectMark(
                                    examId = examId,
                                    studentId = studentId,
                                    subjectName = sName,
                                    marksObtained = obtMarks
                                )
                            )
                        }

                        val customRemark = remarksMap[studentId]
                        summaryList.add(
                            StudentExamSummary(
                                examId = examId,
                                studentId = studentId,
                                teacherRemarks = customRemark
                            )
                        )
                    }

                    repository.insertSubjectMarks(subjectMarksList)
                    repository.insertStudentExamSummaries(summaryList)

                    _userMessage.value = if (isDraft) "Draft saved successfully!" else "Results published and saved!"
                    onSuccess()
                }
            } catch (e: Exception) {
                _userMessage.value = "Error saving marks: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveSingleRemark(examId: Long, studentId: Long, remark: String) {
        viewModelScope.launch {
            try {
                repository.insertStudentExamSummary(
                    StudentExamSummary(
                        examId = examId,
                        studentId = studentId,
                        teacherRemarks = remark.trim()
                    )
                )
                _userMessage.value = "Remark saved"
            } catch (e: Exception) {
                _userMessage.value = "Error saving remark: ${e.localizedMessage}"
            }
        }
    }

    fun deleteExam(exam: Exam) {
        viewModelScope.launch {
            try {
                repository.deleteExamById(exam.id)
                _userMessage.value = "Exam '${exam.examName}' deleted"
            } catch (e: Exception) {
                _userMessage.value = "Error deleting exam: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Flow of fully computed results for an exam with dynamic subjects.
     */
    fun getExamResultsFlow(examId: Long): Flow<List<ExamResultItem>> {
        return flow {
            val exam = repository.getExamByIdDirect(examId)
            if (exam == null) {
                emit(emptyList())
                return@flow
            }
            val currentSettings = repository.getSettingsDirect()
            val students = repository.getStudentsForClassDirect(exam.classId)
            val examSubjects = repository.getExamSubjectsDirect(examId)

            repository.getSubjectMarksForExam(examId).collect { subjectMarks ->
                val summaries = repository.getSummariesForExamDirect(examId)
                val legacyMarks = repository.getMarksForExamDirect(examId)

                val computed = CalculationEngine.computeExamResults(
                    exam = exam,
                    examSubjects = examSubjects,
                    students = students,
                    subjectMarks = subjectMarks,
                    summaries = summaries,
                    settings = currentSettings,
                    legacyMarks = legacyMarks
                )
                emit(computed)
            }
        }
    }

    /**
     * Flow of student performance history across multiple exams with subject breakdown.
     */
    fun getStudentPerformanceHistory(studentId: Long): Flow<List<StudentExamHistoryItem>> {
        return flow {
            val student = repository.getStudentByIdDirect(studentId)
            if (student == null) {
                emit(emptyList())
                return@flow
            }
            val currentSettings = repository.getSettingsDirect()
            val classExams = repository.getExamsForClassDirect(student.classId)
            val allSubjectMarks = repository.getSubjectMarksForStudentDirect(studentId).groupBy { it.examId }
            val allSummaries = repository.getSummariesForStudentDirect(studentId).associateBy { it.examId }
            val legacyMarks = repository.getMarksForStudentDirect(studentId).associateBy { it.examId }

            val history = classExams.mapNotNull { exam ->
                val examSubjects = repository.getExamSubjectsDirect(exam.id)
                val effectiveSubjects = if (examSubjects.isNotEmpty()) examSubjects else listOf(
                    ExamSubject(examId = exam.id, subjectName = "English", totalMarks = exam.englishTotalMarks, displayOrder = 1),
                    ExamSubject(examId = exam.id, subjectName = "Urdu", totalMarks = exam.urduTotalMarks, displayOrder = 2)
                )

                val studentSubMarks = allSubjectMarks[exam.id]?.associateBy { it.subjectName } ?: emptyMap()
                val legacy = legacyMarks[exam.id]

                val scores = effectiveSubjects.map { sub ->
                    val mark = studentSubMarks[sub.subjectName]?.marksObtained
                        ?: if (sub.subjectName.equals("English", ignoreCase = true)) legacy?.englishMarks
                        else if (sub.subjectName.equals("Urdu", ignoreCase = true)) legacy?.urduMarks
                        else null

                    val tot = sub.totalMarks
                    val pct = if (tot > 0 && mark != null) (mark / tot) * 100.0 else 0.0
                    val isPass = mark != null && (pct >= exam.passingPercentage)

                    SubjectScore(
                        subjectName = sub.subjectName,
                        obtainedMarks = mark,
                        totalMarks = tot,
                        percentage = pct,
                        isPass = isPass
                    )
                }

                val hasAnyMarks = scores.any { it.obtainedMarks != null }
                if (!hasAnyMarks) return@mapNotNull null

                val totalObtained = scores.mapNotNull { it.obtainedMarks }.sum()
                val totalMax = scores.sumOf { it.totalMarks }
                val overallPct = if (totalMax > 0) (totalObtained / totalMax) * 100.0 else 0.0

                val isPass = scores.all { it.isPass } && (overallPct >= exam.passingPercentage)
                val grade = CalculationEngine.calculateGrade(overallPct, currentSettings)

                // Get rank among classmates
                val allExamMarks = repository.getSubjectMarksForExamDirect(exam.id)
                val allStudents = repository.getStudentsForClassDirect(student.classId)
                val allSummariesExam = repository.getSummariesForExamDirect(exam.id)
                val allLegacy = repository.getMarksForExamDirect(exam.id)

                val allResults = CalculationEngine.computeExamResults(
                    exam = exam,
                    examSubjects = examSubjects,
                    students = allStudents,
                    subjectMarks = allExamMarks,
                    summaries = allSummariesExam,
                    settings = currentSettings,
                    legacyMarks = allLegacy
                )
                val studentResult = allResults.firstOrNull { it.student.id == studentId }

                val summary = allSummaries[exam.id]?.teacherRemarks
                    ?: legacy?.teacherRemarks
                    ?: CalculationEngine.generateAutoRemark(scores, overallPct, exam.passingPercentage)

                StudentExamHistoryItem(
                    exam = exam,
                    subjectScores = scores,
                    totalObtained = totalObtained,
                    totalMax = totalMax,
                    overallPercentage = overallPct,
                    grade = grade,
                    isPass = isPass,
                    position = studentResult?.position ?: "-",
                    remarks = summary
                )
            }.sortedBy { it.exam.createdAt }

            emit(history)
        }
    }

    // --- Settings ---

    fun updateSettings(newSettings: TeacherSettings) {
        viewModelScope.launch {
            try {
                repository.updateSettings(newSettings)
                _userMessage.value = "Settings updated successfully"
            } catch (e: Exception) {
                _userMessage.value = "Error updating settings: ${e.localizedMessage}"
            }
        }
    }

    // --- Demo Data & Reset ---

    fun loadDemoData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.loadDemoData()
                _userMessage.value = "Demo Data loaded: Class 8th-A with 10 students & Mid Term Exam with all 8 subjects!"
            } catch (e: Exception) {
                _userMessage.value = "Error loading demo data: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.clearAllData()
                _userMessage.value = "All data has been cleared."
            } catch (e: Exception) {
                _userMessage.value = "Error clearing data: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
