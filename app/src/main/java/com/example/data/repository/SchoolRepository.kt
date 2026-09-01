package com.example.data.repository

import com.example.data.db.SchoolDao
import com.example.data.model.Exam
import com.example.data.model.ExamSubject
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.StudentExamMark
import com.example.data.model.StudentExamSummary
import com.example.data.model.StudentSubjectMark
import com.example.data.model.Subject
import com.example.data.model.TeacherSettings
import kotlinx.coroutines.flow.Flow

class SchoolRepository(private val dao: SchoolDao) {

    // Classes
    val allClasses: Flow<List<SchoolClass>> = dao.getAllClasses()
    fun getClassById(id: Long): Flow<SchoolClass?> = dao.getClassById(id)
    suspend fun getClassByIdDirect(id: Long): SchoolClass? = dao.getClassByIdDirect(id)
    suspend fun insertClass(schoolClass: SchoolClass): Long = dao.insertClass(schoolClass)
    suspend fun updateClass(schoolClass: SchoolClass) = dao.updateClass(schoolClass)
    suspend fun deleteClassById(id: Long) = dao.deleteClassById(id)

    // Students
    val allStudents: Flow<List<Student>> = dao.getAllStudents()
    fun getStudentsForClass(classId: Long): Flow<List<Student>> = dao.getStudentsForClass(classId)
    suspend fun getStudentsForClassDirect(classId: Long): List<Student> = dao.getStudentsForClassDirect(classId)
    fun getStudentById(id: Long): Flow<Student?> = dao.getStudentById(id)
    suspend fun getStudentByIdDirect(id: Long): Student? = dao.getStudentByIdDirect(id)
    suspend fun insertStudent(student: Student): Long = dao.insertStudent(student)
    suspend fun insertStudents(students: List<Student>) = dao.insertStudents(students)
    suspend fun updateStudent(student: Student) = dao.updateStudent(student)
    suspend fun deleteStudent(student: Student) = dao.deleteStudent(student)
    suspend fun setStudentActiveStatus(studentId: Long, isActive: Boolean) = dao.setStudentActiveStatus(studentId, isActive)

    // Subjects Catalogue
    val allSubjects: Flow<List<Subject>> = dao.getAllSubjects()
    suspend fun getAllSubjectsDirect(): List<Subject> {
        val existing = dao.getAllSubjectsDirect()
        return if (existing.isEmpty()) {
            dao.insertSubjects(Subject.DEFAULT_SUBJECTS)
            Subject.DEFAULT_SUBJECTS
        } else {
            existing
        }
    }
    suspend fun insertSubjects(subjects: List<Subject>) = dao.insertSubjects(subjects)

    // Exams
    val allExams: Flow<List<Exam>> = dao.getAllExams()
    fun getExamsForClass(classId: Long): Flow<List<Exam>> = dao.getExamsForClass(classId)
    suspend fun getExamsForClassDirect(classId: Long): List<Exam> = dao.getExamsForClassDirect(classId)
    fun getExamById(id: Long): Flow<Exam?> = dao.getExamById(id)
    suspend fun getExamByIdDirect(id: Long): Exam? = dao.getExamByIdDirect(id)
    suspend fun insertExam(exam: Exam): Long = dao.insertExam(exam)
    suspend fun updateExam(exam: Exam) = dao.updateExam(exam)
    suspend fun deleteExamById(id: Long) {
        dao.deleteExamSubjects(id)
        dao.deleteSubjectMarksForExam(id)
        dao.deleteMarksForExam(id)
        dao.deleteExamById(id)
    }

    // Exam Subjects
    fun getExamSubjects(examId: Long): Flow<List<ExamSubject>> = dao.getExamSubjects(examId)
    suspend fun getExamSubjectsDirect(examId: Long): List<ExamSubject> = dao.getExamSubjectsDirect(examId)
    suspend fun insertExamSubjects(examSubjects: List<ExamSubject>) = dao.insertExamSubjects(examSubjects)
    suspend fun deleteExamSubjects(examId: Long) = dao.deleteExamSubjects(examId)

    // Student Subject Marks
    fun getSubjectMarksForExam(examId: Long): Flow<List<StudentSubjectMark>> = dao.getSubjectMarksForExam(examId)
    suspend fun getSubjectMarksForExamDirect(examId: Long): List<StudentSubjectMark> = dao.getSubjectMarksForExamDirect(examId)
    fun getSubjectMarksForStudent(studentId: Long): Flow<List<StudentSubjectMark>> = dao.getSubjectMarksForStudent(studentId)
    suspend fun getSubjectMarksForStudentDirect(studentId: Long): List<StudentSubjectMark> = dao.getSubjectMarksForStudentDirect(studentId)
    suspend fun insertSubjectMarks(marks: List<StudentSubjectMark>) = dao.insertSubjectMarks(marks)

    // Student Exam Summaries (Remarks)
    fun getSummariesForExam(examId: Long): Flow<List<StudentExamSummary>> = dao.getSummariesForExam(examId)
    suspend fun getSummariesForExamDirect(examId: Long): List<StudentExamSummary> = dao.getSummariesForExamDirect(examId)
    suspend fun getSummariesForStudentDirect(studentId: Long): List<StudentExamSummary> = dao.getSummariesForStudentDirect(studentId)
    suspend fun insertStudentExamSummary(summary: StudentExamSummary): Long = dao.insertStudentExamSummary(summary)
    suspend fun insertStudentExamSummaries(summaries: List<StudentExamSummary>) = dao.insertStudentExamSummaries(summaries)

    // Legacy Marks
    fun getMarksForExam(examId: Long): Flow<List<StudentExamMark>> = dao.getMarksForExam(examId)
    suspend fun getMarksForExamDirect(examId: Long): List<StudentExamMark> = dao.getMarksForExamDirect(examId)
    fun getMarksForStudent(studentId: Long): Flow<List<StudentExamMark>> = dao.getMarksForStudent(studentId)
    suspend fun getMarksForStudentDirect(studentId: Long): List<StudentExamMark> = dao.getMarksForStudentDirect(studentId)
    suspend fun insertMarks(marks: List<StudentExamMark>) = dao.insertMarks(marks)

    // Settings
    val settings: Flow<TeacherSettings?> = dao.getSettings()
    suspend fun getSettingsDirect(): TeacherSettings {
        return dao.getSettingsDirect() ?: TeacherSettings().also {
            dao.insertOrUpdateSettings(it)
        }
    }
    suspend fun updateSettings(settings: TeacherSettings) = dao.insertOrUpdateSettings(settings)

    // Load Demo Data with Multi-Subject Support
    suspend fun loadDemoData() {
        dao.insertSubjects(Subject.DEFAULT_SUBJECTS)
        val currentSettings = dao.getSettingsDirect() ?: TeacherSettings()
        dao.insertOrUpdateSettings(currentSettings)

        // 1. Create Class 8th - A
        val classId = dao.insertClass(
            SchoolClass(
                className = "8th",
                section = "A",
                academicYear = "2026"
            )
        )

        // 2. Create 10 permanent students
        val studentNames = listOf(
            "Muhammad Ali",
            "Ahmed Raza",
            "Sara Fatima",
            "Usman Tariq",
            "Zainab Bibi",
            "Hamza Khan",
            "Ayesha Noor",
            "Bilal Hassan",
            "Fatima Zahra",
            "Abdullah Malik"
        )
        val students = studentNames.mapIndexed { index, name ->
            Student(
                classId = classId,
                rollNumber = index + 1,
                name = name,
                isActive = true
            )
        }
        dao.insertStudents(students)
        val insertedStudents = dao.getStudentsForClassDirect(classId)

        // 3. Exam 1: Mid Term Exam with all 8 Subjects
        val exam1Id = dao.insertExam(
            Exam(
                classId = classId,
                examName = "Mid Term Examination 2026",
                examDate = "2026-03-20",
                englishTotalMarks = 100.0,
                urduTotalMarks = 100.0,
                passingPercentage = 40.0,
                isDraft = false
            )
        )

        val all8Subjects = listOf(
            ExamSubject(examId = exam1Id, subjectName = "English", totalMarks = 100.0, displayOrder = 1),
            ExamSubject(examId = exam1Id, subjectName = "Urdu", totalMarks = 100.0, displayOrder = 2),
            ExamSubject(examId = exam1Id, subjectName = "Mathematics", totalMarks = 100.0, displayOrder = 3),
            ExamSubject(examId = exam1Id, subjectName = "Science", totalMarks = 100.0, displayOrder = 4),
            ExamSubject(examId = exam1Id, subjectName = "Islamiat", totalMarks = 50.0, displayOrder = 5),
            ExamSubject(examId = exam1Id, subjectName = "Tarjama-tul-Quran", totalMarks = 50.0, displayOrder = 6),
            ExamSubject(examId = exam1Id, subjectName = "History/Geography", totalMarks = 100.0, displayOrder = 7),
            ExamSubject(examId = exam1Id, subjectName = "Computer", totalMarks = 50.0, displayOrder = 8)
        )
        dao.insertExamSubjects(all8Subjects)

        // Marks for Mid Term (English, Urdu, Maths, Science, Islamiat, TTQ, History/Geo, Computer)
        val scoresGrid = listOf(
            listOf(88.0, 84.0, 92.0, 89.0, 46.0, 48.0, 85.0, 47.0), // Ali
            listOf(78.0, 75.0, 82.0, 70.0, 42.0, 44.0, 76.0, 40.0), // Ahmed
            listOf(95.0, 92.0, 98.0, 96.0, 49.0, 50.0, 94.0, 49.0), // Sara (Top Scorer)
            listOf(62.0, 58.0, 55.0, 48.0, 35.0, 38.0, 60.0, 32.0), // Usman
            listOf(84.0, 88.0, 79.0, 82.0, 45.0, 47.0, 80.0, 43.0), // Zainab
            listOf(52.0, 48.0, 45.0, 42.0, 28.0, 30.0, 50.0, 26.0), // Hamza
            listOf(90.0, 86.0, 88.0, 91.0, 47.0, 49.0, 87.0, 46.0), // Ayesha
            listOf(72.0, 76.0, 68.0, 74.0, 39.0, 41.0, 70.0, 38.0), // Bilal
            listOf(86.0, 90.0, 84.0, 87.0, 46.0, 48.0, 85.0, 45.0), // Fatima
            listOf(42.0, 38.0, 35.0, 32.0, 24.0, 26.0, 40.0, 22.0)  // Abdullah (Needs help)
        )

        val subjectMarksToInsert = mutableListOf<StudentSubjectMark>()
        val summariesToInsert = mutableListOf<StudentExamSummary>()

        insertedStudents.forEachIndexed { sIdx, student ->
            val scores = scoresGrid.getOrElse(sIdx) { listOf(70.0, 70.0, 70.0, 70.0, 35.0, 35.0, 70.0, 35.0) }
            all8Subjects.forEachIndexed { subIdx, sub ->
                subjectMarksToInsert.add(
                    StudentSubjectMark(
                        examId = exam1Id,
                        studentId = student.id,
                        subjectName = sub.subjectName,
                        marksObtained = scores.getOrElse(subIdx) { 50.0 }
                    )
                )
            }

            val remark = when (sIdx) {
                0 -> "Excellent overall performance. Demonstrated strong grasp across Science, Mathematics, and Computer."
                1 -> "Good overall results. Commendable effort across core subjects. Maintain daily revision."
                2 -> "Outstanding academic distinction across all 8 subjects. First class excellence throughout."
                3 -> "Satisfactory performance. Additional attention should be given to Science and Mathematics to improve results."
                4 -> "Very solid performance, particularly in Urdu, Islamiat, and Tarjama-tul-Quran."
                5 -> "Passed majority of subjects. Needs remedial focus and regular written practice in Mathematics and Science."
                6 -> "Exceptional performance across Science, English, and Tarjama-tul-Quran."
                7 -> "Good, consistent performance across all subjects. Keep striving for higher grades."
                8 -> "Excellent results with top scores in Urdu, Science, and Islamiat."
                else -> "The student needs focused remedial guidance in Science and Mathematics. Regular homework review recommended."
            }

            summariesToInsert.add(
                StudentExamSummary(
                    examId = exam1Id,
                    studentId = student.id,
                    teacherRemarks = remark
                )
            )
        }

        dao.insertSubjectMarks(subjectMarksToInsert)
        dao.insertStudentExamSummaries(summariesToInsert)

        // 4. Exam 2: Monthly Test 1 (4 Subjects: English, Urdu, Mathematics, Science)
        val exam2Id = dao.insertExam(
            Exam(
                classId = classId,
                examName = "Monthly Test 1",
                examDate = "2026-02-10",
                englishTotalMarks = 50.0,
                urduTotalMarks = 50.0,
                passingPercentage = 40.0,
                isDraft = false
            )
        )

        val month1Subjects = listOf(
            ExamSubject(examId = exam2Id, subjectName = "English", totalMarks = 50.0, displayOrder = 1),
            ExamSubject(examId = exam2Id, subjectName = "Urdu", totalMarks = 50.0, displayOrder = 2),
            ExamSubject(examId = exam2Id, subjectName = "Mathematics", totalMarks = 50.0, displayOrder = 3),
            ExamSubject(examId = exam2Id, subjectName = "Science", totalMarks = 50.0, displayOrder = 4)
        )
        dao.insertExamSubjects(month1Subjects)

        val m1MarksGrid = listOf(
            listOf(44.0, 42.0, 45.0, 43.0),
            listOf(39.0, 37.0, 40.0, 36.0),
            listOf(48.0, 46.0, 49.0, 47.0),
            listOf(31.0, 29.0, 27.0, 24.0),
            listOf(42.0, 44.0, 39.0, 41.0),
            listOf(26.0, 24.0, 22.0, 21.0),
            listOf(45.0, 43.0, 44.0, 45.0),
            listOf(36.0, 38.0, 34.0, 37.0),
            listOf(43.0, 45.0, 42.0, 43.0),
            listOf(21.0, 19.0, 18.0, 16.0)
        )

        val m1MarksToInsert = mutableListOf<StudentSubjectMark>()
        val m1Summaries = mutableListOf<StudentExamSummary>()

        insertedStudents.forEachIndexed { sIdx, student ->
            val scores = m1MarksGrid.getOrElse(sIdx) { listOf(35.0, 35.0, 35.0, 35.0) }
            month1Subjects.forEachIndexed { subIdx, sub ->
                m1MarksToInsert.add(
                    StudentSubjectMark(
                        examId = exam2Id,
                        studentId = student.id,
                        subjectName = sub.subjectName,
                        marksObtained = scores.getOrElse(subIdx) { 25.0 }
                    )
                )
            }
            m1Summaries.add(
                StudentExamSummary(
                    examId = exam2Id,
                    studentId = student.id,
                    teacherRemarks = if (sIdx == 2) "Brilliant scores across English, Maths, and Science." else "Good progress in monthly test."
                )
            )
        }

        dao.insertSubjectMarks(m1MarksToInsert)
        dao.insertStudentExamSummaries(m1Summaries)

        // 5. Also create Class 9th - A
        val class2Id = dao.insertClass(
            SchoolClass(
                className = "9th",
                section = "A",
                academicYear = "2026"
            )
        )
        val students9th = listOf(
            "Danyal Tariq",
            "Mariam Jameel",
            "Saad Rehman",
            "Hassan Ali",
            "Iqra Parveen",
            "Shoaib Akhtar",
            "Rabia Basri",
            "Tahir Mahmood"
        ).mapIndexed { idx, sName ->
            Student(
                classId = class2Id,
                rollNumber = idx + 1,
                name = sName,
                isActive = true
            )
        }
        dao.insertStudents(students9th)
    }

    suspend fun clearAllData() {
        dao.clearStudentSubjectMarks()
        dao.clearExamSubjects()
        dao.clearStudentExamSummaries()
        dao.clearMarks()
        dao.clearExams()
        dao.clearStudents()
        dao.clearClasses()
    }
}
