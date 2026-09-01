package com.example

import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.SchoolClass
import com.example.data.model.Student
import com.example.data.model.TeacherSettings
import com.example.util.CalculationEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculationEngineTest {

    private val settings = TeacherSettings()

    @Test
    fun testGradeCalculation() {
        assertEquals("A+", CalculationEngine.calculateGrade(95.0, settings))
        assertEquals("A+", CalculationEngine.calculateGrade(90.0, settings))
        assertEquals("A", CalculationEngine.calculateGrade(85.0, settings))
        assertEquals("B", CalculationEngine.calculateGrade(75.0, settings))
        assertEquals("C", CalculationEngine.calculateGrade(65.0, settings))
        assertEquals("D", CalculationEngine.calculateGrade(55.0, settings))
        assertEquals("E", CalculationEngine.calculateGrade(45.0, settings))
        assertEquals("F", CalculationEngine.calculateGrade(35.0, settings))
    }

    @Test
    fun testAutoRemarksGeneration() {
        val remarkTop = CalculationEngine.generateAutoRemark(95.0, 92.0, 93.5, 40.0)
        assertEquals("Outstanding Academic Performance!", remarkTop)

        val remarkEnglishNeedImp = CalculationEngine.generateAutoRemark(35.0, 80.0, 57.5, 40.0)
        assertEquals("Good in Urdu, needs attention in English.", remarkEnglishNeedImp)

        val remarkUrduNeedImp = CalculationEngine.generateAutoRemark(80.0, 35.0, 57.5, 40.0)
        assertEquals("Good in English, needs attention in Urdu.", remarkUrduNeedImp)

        val remarkFailBoth = CalculationEngine.generateAutoRemark(30.0, 30.0, 30.0, 40.0)
        assertEquals("Needs immediate parental guidance and hard work.", remarkFailBoth)
    }

    @Test
    fun testStandard1224RankingWithTies() {
        val dummyClass = SchoolClass(id = 1L, className = "8th", section = "A", academicYear = "2026")
        val student1 = Student(id = 1L, classId = 1L, rollNumber = 1, name = "Ali")
        val student2 = Student(id = 2L, classId = 1L, rollNumber = 2, name = "Sara")
        val student3 = Student(id = 3L, classId = 1L, rollNumber = 3, name = "Ahmed")
        val student4 = Student(id = 4L, classId = 1L, rollNumber = 4, name = "Zain")

        val rawList = listOf(
            Triple(student1, 95.0, 95.0), // Total 190 (1st)
            Triple(student2, 90.0, 90.0), // Total 180 (2nd - Tie)
            Triple(student3, 85.0, 95.0), // Total 180 (2nd - Tie)
            Triple(student4, 70.0, 70.0)  // Total 140 (4th - skip 3rd!)
        )

        val computed = CalculationEngine.calculateExamResults(
            students = listOf(student1, student2, student3, student4),
            markRecords = emptyList(),
            englishTotal = 100.0,
            urduTotal = 100.0,
            passingPercentage = 40.0,
            settings = settings
        ).mapIndexed { idx, res ->
            val match = rawList[idx]
            val eng = match.second
            val urdu = match.third
            val total = eng + urdu
            val pct = (total / 200.0) * 100.0
            res.copy(
                student = match.first,
                englishMarks = eng,
                urduMarks = urdu,
                totalObtained = total,
                overallPercentage = pct,
                isCompleted = true,
                isEnglishPass = true,
                isUrduPass = true,
                isOverallPass = true,
                grade = CalculationEngine.calculateGrade(pct, settings)
            )
        }

        val ranked = CalculationEngine.assignRankings(computed)

        assertEquals("1st", ranked.first { it.student.id == 1L }.position)
        assertEquals("2nd (Tie)", ranked.first { it.student.id == 2L }.position)
        assertEquals("2nd (Tie)", ranked.first { it.student.id == 3L }.position)
        assertEquals("4th", ranked.first { it.student.id == 4L }.position)
    }
}
