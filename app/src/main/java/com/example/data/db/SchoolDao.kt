package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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

@Dao
interface SchoolDao {

    // --- Classes ---
    @Query("SELECT * FROM classes ORDER BY academicYear DESC, className ASC, section ASC")
    fun getAllClasses(): Flow<List<SchoolClass>>

    @Query("SELECT * FROM classes WHERE id = :id LIMIT 1")
    fun getClassById(id: Long): Flow<SchoolClass?>

    @Query("SELECT * FROM classes WHERE id = :id LIMIT 1")
    suspend fun getClassByIdDirect(id: Long): SchoolClass?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(schoolClass: SchoolClass): Long

    @Update
    suspend fun updateClass(schoolClass: SchoolClass)

    @Delete
    suspend fun deleteClass(schoolClass: SchoolClass)

    @Query("DELETE FROM classes WHERE id = :id")
    suspend fun deleteClassById(id: Long)

    // --- Students ---
    @Query("SELECT * FROM students WHERE classId = :classId ORDER BY rollNumber ASC")
    fun getStudentsForClass(classId: Long): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE classId = :classId ORDER BY rollNumber ASC")
    suspend fun getStudentsForClassDirect(classId: Long): List<Student>

    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    fun getStudentById(id: Long): Flow<Student?>

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    suspend fun getStudentByIdDirect(id: Long): Student?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("UPDATE students SET isActive = :isActive WHERE id = :studentId")
    suspend fun setStudentActiveStatus(studentId: Long, isActive: Boolean)

    // --- Subjects (Default catalogue) ---
    @Query("SELECT * FROM subjects ORDER BY displayOrder ASC")
    fun getAllSubjects(): Flow<List<Subject>>

    @Query("SELECT * FROM subjects ORDER BY displayOrder ASC")
    suspend fun getAllSubjectsDirect(): List<Subject>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(subjects: List<Subject>)

    // --- Exams ---
    @Query("SELECT * FROM exams ORDER BY createdAt DESC")
    fun getAllExams(): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE classId = :classId ORDER BY createdAt DESC")
    fun getExamsForClass(classId: Long): Flow<List<Exam>>

    @Query("SELECT * FROM exams WHERE classId = :classId ORDER BY createdAt DESC")
    suspend fun getExamsForClassDirect(classId: Long): List<Exam>

    @Query("SELECT * FROM exams WHERE id = :id LIMIT 1")
    fun getExamById(id: Long): Flow<Exam?>

    @Query("SELECT * FROM exams WHERE id = :id LIMIT 1")
    suspend fun getExamByIdDirect(id: Long): Exam?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExam(exam: Exam): Long

    @Update
    suspend fun updateExam(exam: Exam)

    @Delete
    suspend fun deleteExam(exam: Exam)

    @Query("DELETE FROM exams WHERE id = :id")
    suspend fun deleteExamById(id: Long)

    // --- Exam Subjects ---
    @Query("SELECT * FROM exam_subjects WHERE examId = :examId ORDER BY displayOrder ASC, id ASC")
    fun getExamSubjects(examId: Long): Flow<List<ExamSubject>>

    @Query("SELECT * FROM exam_subjects WHERE examId = :examId ORDER BY displayOrder ASC, id ASC")
    suspend fun getExamSubjectsDirect(examId: Long): List<ExamSubject>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamSubjects(examSubjects: List<ExamSubject>)

    @Query("DELETE FROM exam_subjects WHERE examId = :examId")
    suspend fun deleteExamSubjects(examId: Long)

    // --- Student Subject Marks ---
    @Query("SELECT * FROM student_subject_marks WHERE examId = :examId")
    fun getSubjectMarksForExam(examId: Long): Flow<List<StudentSubjectMark>>

    @Query("SELECT * FROM student_subject_marks WHERE examId = :examId")
    suspend fun getSubjectMarksForExamDirect(examId: Long): List<StudentSubjectMark>

    @Query("SELECT * FROM student_subject_marks WHERE studentId = :studentId")
    fun getSubjectMarksForStudent(studentId: Long): Flow<List<StudentSubjectMark>>

    @Query("SELECT * FROM student_subject_marks WHERE studentId = :studentId")
    suspend fun getSubjectMarksForStudentDirect(studentId: Long): List<StudentSubjectMark>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjectMarks(marks: List<StudentSubjectMark>)

    @Query("DELETE FROM student_subject_marks WHERE examId = :examId")
    suspend fun deleteSubjectMarksForExam(examId: Long)

    // --- Student Exam Summaries (Remarks) ---
    @Query("SELECT * FROM student_exam_summaries WHERE examId = :examId")
    fun getSummariesForExam(examId: Long): Flow<List<StudentExamSummary>>

    @Query("SELECT * FROM student_exam_summaries WHERE examId = :examId")
    suspend fun getSummariesForExamDirect(examId: Long): List<StudentExamSummary>

    @Query("SELECT * FROM student_exam_summaries WHERE studentId = :studentId")
    suspend fun getSummariesForStudentDirect(studentId: Long): List<StudentExamSummary>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentExamSummary(summary: StudentExamSummary): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudentExamSummaries(summaries: List<StudentExamSummary>)

    // --- Legacy Marks (For full backward compatibility) ---
    @Query("SELECT * FROM marks WHERE examId = :examId")
    fun getMarksForExam(examId: Long): Flow<List<StudentExamMark>>

    @Query("SELECT * FROM marks WHERE examId = :examId")
    suspend fun getMarksForExamDirect(examId: Long): List<StudentExamMark>

    @Query("SELECT * FROM marks WHERE studentId = :studentId")
    fun getMarksForStudent(studentId: Long): Flow<List<StudentExamMark>>

    @Query("SELECT * FROM marks WHERE studentId = :studentId")
    suspend fun getMarksForStudentDirect(studentId: Long): List<StudentExamMark>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMark(mark: StudentExamMark): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMarks(marks: List<StudentExamMark>)

    @Update
    suspend fun updateMark(mark: StudentExamMark)

    @Query("DELETE FROM marks WHERE examId = :examId")
    suspend fun deleteMarksForExam(examId: Long)

    // --- Settings ---
    @Query("SELECT * FROM teacher_settings WHERE id = 1 LIMIT 1")
    fun getSettings(): Flow<TeacherSettings?>

    @Query("SELECT * FROM teacher_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsDirect(): TeacherSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: TeacherSettings)

    // --- Clear all for reset ---
    @Query("DELETE FROM student_subject_marks")
    suspend fun clearStudentSubjectMarks()

    @Query("DELETE FROM exam_subjects")
    suspend fun clearExamSubjects()

    @Query("DELETE FROM student_exam_summaries")
    suspend fun clearStudentExamSummaries()

    @Query("DELETE FROM marks")
    suspend fun clearMarks()

    @Query("DELETE FROM exams")
    suspend fun clearExams()

    @Query("DELETE FROM students")
    suspend fun clearStudents()

    @Query("DELETE FROM classes")
    suspend fun clearClasses()
}
