package com.example.util

import com.example.data.model.ClassPerformanceStats
import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.ExamSubject
import com.example.data.model.Student
import com.example.data.model.StudentExamMark
import com.example.data.model.StudentExamSummary
import com.example.data.model.StudentSubjectMark
import com.example.data.model.SubjectScore
import com.example.data.model.SubjectStatItem
import com.example.data.model.TeacherSettings
import java.util.Locale

object CalculationEngine {

    fun calculateGrade(percentage: Double, settings: TeacherSettings): String {
        return when {
            percentage >= settings.gradeAPlusMin -> "A+"
            percentage >= settings.gradeAMin -> "A"
            percentage >= settings.gradeBMin -> "B"
            percentage >= settings.gradeCMin -> "C"
            percentage >= settings.gradeDMin -> "D"
            percentage >= settings.gradeEMin -> "E"
            else -> "F"
        }
    }

    /**
     * Generates intelligent, dynamic teacher suggestions based on marks in all selected subjects.
     * Evaluates strongest subjects, weakest subjects, and failing subjects accurately.
     */
    fun generateAutoRemark(
        subjectScores: List<SubjectScore>,
        overallPct: Double,
        passingPct: Double
    ): String {
        val validScores = subjectScores.filter { it.obtainedMarks != null }
        if (validScores.isEmpty()) return "No examination marks entered yet."

        val failedSubjects = validScores.filter { !it.isPass }.map { it.subjectName }
        val strongSubjects = validScores.filter { it.percentage >= 80.0 }.map { it.subjectName }
        val weakSubjects = validScores.filter { it.isPass && it.percentage < 60.0 }.map { it.subjectName }

        return when {
            // All distinctions (>= 85%)
            validScores.all { it.percentage >= 85.0 } ->
                "Outstanding academic excellence across all subjects. Maintain this top-tier consistency and dedication."

            // High overall with specific strengths and weakness
            strongSubjects.isNotEmpty() && (failedSubjects.isNotEmpty() || weakSubjects.isNotEmpty()) -> {
                val strongStr = strongSubjects.joinToString(", ")
                val needsHelp = (failedSubjects + weakSubjects).joinToString(", ")
                if (overallPct >= 70.0) {
                    "Excellent overall performance. The student has demonstrated strong performance in $strongStr. Additional attention should be given to $needsHelp to improve the overall result."
                } else {
                    "Good effort in $strongStr. Focused remedial guidance and regular practice are needed in $needsHelp."
                }
            }

            // Strong across the board with no failing subjects
            failedSubjects.isEmpty() && overallPct >= 75.0 -> {
                val strongStr = if (strongSubjects.isNotEmpty()) " particularly in ${strongSubjects.joinToString(", ")}" else ""
                "Very good overall performance$strongStr. Regular practice and thorough revision will help achieve even higher distinction."
            }

            // Passed all subjects solidly
            failedSubjects.isEmpty() ->
                "Satisfactory performance across all subjects. Consistent daily study and revision are recommended to strengthen core concepts."

            // Failed in 1 or 2 subjects
            failedSubjects.size in 1..2 -> {
                val failStr = failedSubjects.joinToString(" and ")
                val passStr = validScores.filter { it.isPass }.map { it.subjectName }.joinToString(", ")
                if (passStr.isNotBlank()) {
                    "Passed in $passStr. Needs targeted written practice and focused remedial revision in $failStr."
                } else {
                    "The student needs urgent remedial attention and dedicated practice in $failStr."
                }
            }

            // Failed in multiple subjects
            else -> {
                val failStr = failedSubjects.take(3).joinToString(", ")
                "Needs significant academic support and regular daily revision across core subjects, especially in $failStr."
            }
        }
    }

    /**
     * Backward-compatibility remark generator for legacy 2-subject exams
     */
    fun generateAutoRemark(
        englishPct: Double,
        urduPct: Double,
        overallPct: Double,
        passingPct: Double
    ): String {
        val scores = listOf(
            SubjectScore("English", englishPct, 100.0, englishPct, englishPct >= passingPct),
            SubjectScore("Urdu", urduPct, 100.0, urduPct, urduPct >= passingPct)
        )
        return generateAutoRemark(scores, overallPct, passingPct)
    }

    /**
     * Computes full exam results supporting dynamic subjects.
     * Backwards-compatible with legacy exams that stored marks in the 'marks' table.
     */
    fun computeExamResults(
        exam: Exam,
        examSubjects: List<ExamSubject>,
        students: List<Student>,
        subjectMarks: List<StudentSubjectMark>,
        summaries: List<StudentExamSummary>,
        settings: TeacherSettings,
        legacyMarks: List<StudentExamMark> = emptyList()
    ): List<ExamResultItem> {
        val activeStudents = students.filter { it.isActive }.sortedBy { it.rollNumber }

        // Determine effective subjects: if examSubjects is empty, fall back to English & Urdu
        val effectiveSubjects: List<ExamSubject> = if (examSubjects.isNotEmpty()) {
            examSubjects.sortedBy { it.displayOrder }
        } else {
            listOf(
                ExamSubject(examId = exam.id, subjectName = "English", totalMarks = exam.englishTotalMarks, displayOrder = 1),
                ExamSubject(examId = exam.id, subjectName = "Urdu", totalMarks = exam.urduTotalMarks, displayOrder = 2)
            )
        }

        val subjectMarksMap = subjectMarks.groupBy { it.studentId }
        val summariesMap = summaries.associateBy { it.studentId }
        val legacyMarksMap = legacyMarks.associateBy { it.studentId }

        val preliminaryItems = activeStudents.map { student ->
            val studentSubjectMarks = subjectMarksMap[student.id]?.associateBy { it.subjectName } ?: emptyMap()
            val legacyMark = legacyMarksMap[student.id]

            val scores = effectiveSubjects.map { subject ->
                val mark = studentSubjectMarks[subject.subjectName]?.marksObtained
                    ?: if (subject.subjectName.equals("English", ignoreCase = true)) legacyMark?.englishMarks
                    else if (subject.subjectName.equals("Urdu", ignoreCase = true)) legacyMark?.urduMarks
                    else null

                val total = subject.totalMarks
                val pct = if (total > 0 && mark != null) (mark / total) * 100.0 else 0.0
                val isPass = mark != null && (pct >= exam.passingPercentage)

                SubjectScore(
                    subjectName = subject.subjectName,
                    obtainedMarks = mark,
                    totalMarks = total,
                    percentage = pct,
                    isPass = isPass
                )
            }

            val hasAnyEntered = scores.any { it.obtainedMarks != null }
            val isCompleted = scores.isNotEmpty() && scores.all { it.obtainedMarks != null }

            val totalObtained = scores.mapNotNull { it.obtainedMarks }.sum()
            val totalMax = scores.sumOf { it.totalMarks }
            val overallPct = if (totalMax > 0 && hasAnyEntered) (totalObtained / totalMax) * 100.0 else 0.0

            val isAllSubjectsPass = scores.all { it.isPass }
            val isOverallPass = isCompleted && isAllSubjectsPass && (overallPct >= exam.passingPercentage)
            val grade = if (hasAnyEntered) calculateGrade(overallPct, settings) else "-"

            val autoRemark = if (hasAnyEntered) {
                generateAutoRemark(scores, overallPct, exam.passingPercentage)
            } else ""

            val customRemark = summariesMap[student.id]?.teacherRemarks
                ?: legacyMark?.teacherRemarks
                ?: autoRemark

            val finalRemark = if (customRemark.isNotBlank()) customRemark else autoRemark

            ExamResultItem(
                student = student,
                markRecordId = summariesMap[student.id]?.id ?: legacyMark?.id ?: 0L,
                subjectScores = scores,
                passingPercentage = exam.passingPercentage,
                totalObtained = totalObtained,
                totalMax = totalMax,
                overallPercentage = overallPct,
                grade = grade,
                isOverallPass = isOverallPass,
                position = "-",
                positionNumeric = 0,
                teacherRemarks = finalRemark,
                isCompleted = isCompleted
            )
        }

        // Standard Competition Ranking (1224 ranking with tie support)
        val completedItems = preliminaryItems.filter { it.isCompleted }
            .sortedWith(
                compareByDescending<ExamResultItem> { it.overallPercentage }
                    .thenByDescending { it.totalObtained }
                    .thenBy { it.student.rollNumber }
            )

        val rankMap = mutableMapOf<Long, Pair<Int, String>>()
        var previousPercentage = -1.0
        var previousObtained = -1.0
        var previousRankDisplay = "1st"

        completedItems.forEachIndexed { index, item ->
            val isTie = index > 0 &&
                    Math.abs(item.overallPercentage - previousPercentage) < 0.001 &&
                    Math.abs(item.totalObtained - previousObtained) < 0.001

            val rankNumber = if (isTie) {
                rankMap[completedItems[index - 1].student.id]?.first ?: (index + 1)
            } else {
                index + 1
            }

            val rankSuffix = formatPosition(rankNumber)
            rankMap[item.student.id] = Pair(rankNumber, rankSuffix)

            previousPercentage = item.overallPercentage
            previousObtained = item.totalObtained
            previousRankDisplay = rankSuffix
        }

        return preliminaryItems.map { item ->
            val rankInfo = rankMap[item.student.id]
            if (rankInfo != null) {
                item.copy(
                    position = rankInfo.second,
                    positionNumeric = rankInfo.first
                )
            } else {
                item
            }
        }.sortedBy { it.student.rollNumber }
    }

    fun formatPosition(rank: Int): String {
        return when {
            rank % 100 in 11..13 -> "${rank}th"
            rank % 10 == 1 -> "${rank}st"
            rank % 10 == 2 -> "${rank}nd"
            rank % 10 == 3 -> "${rank}rd"
            else -> "${rank}th"
        }
    }

    fun computeClassStats(
        results: List<ExamResultItem>,
        examSubjects: List<ExamSubject> = emptyList()
    ): ClassPerformanceStats {
        val completed = results.filter { it.isCompleted }
        if (completed.isEmpty()) {
            // Still compute available subjects if possible
            val subjectNames = if (examSubjects.isNotEmpty()) {
                examSubjects.map { it.subjectName }
            } else {
                results.firstOrNull()?.subjectScores?.map { it.subjectName } ?: listOf("English", "Urdu")
            }
            val emptyStats = subjectNames.map { SubjectStatItem(subjectName = it) }
            return ClassPerformanceStats(
                totalStudents = results.size,
                evaluatedStudents = 0,
                subjectStats = emptyStats
            )
        }

        val totalStudents = results.size
        val evaluatedCount = completed.size
        val passedCount = completed.count { it.isOverallPass }
        val failedCount = evaluatedCount - passedCount
        val passPct = (passedCount.toDouble() / evaluatedCount) * 100.0

        val classAvg = completed.map { it.overallPercentage }.average()
        val highest = completed.maxOfOrNull { it.overallPercentage } ?: 0.0
        val lowest = completed.minOfOrNull { it.overallPercentage } ?: 0.0
        val topScorer = completed.maxByOrNull { it.overallPercentage }?.student?.name ?: "-"

        // Collect all distinct subjects across results
        val subjectNames = if (examSubjects.isNotEmpty()) {
            examSubjects.map { it.subjectName }
        } else {
            completed.firstOrNull()?.subjectScores?.map { it.subjectName } ?: listOf("English", "Urdu")
        }

        val subjectStatsList = subjectNames.map { subjectName ->
            val scoresForSubject = completed.mapNotNull { res ->
                res.subjectScores.firstOrNull { it.subjectName.equals(subjectName, ignoreCase = true) }
            }.filter { it.obtainedMarks != null }

            if (scoresForSubject.isNotEmpty()) {
                val avgPct = scoresForSubject.map { it.percentage }.average()
                val highestMarks = scoresForSubject.maxOfOrNull { it.obtainedMarks ?: 0.0 } ?: 0.0
                val highestPct = scoresForSubject.maxOfOrNull { it.percentage } ?: 0.0
                val lowestMarks = scoresForSubject.minOfOrNull { it.obtainedMarks ?: 0.0 } ?: 0.0
                val lowestPct = scoresForSubject.minOfOrNull { it.percentage } ?: 0.0
                val passCnt = scoresForSubject.count { it.isPass }
                val failCnt = scoresForSubject.size - passCnt
                val totalM = scoresForSubject.firstOrNull()?.totalMarks ?: 100.0

                SubjectStatItem(
                    subjectName = subjectName,
                    averagePercentage = avgPct,
                    highestMarks = highestMarks,
                    highestPercentage = highestPct,
                    lowestMarks = lowestMarks,
                    lowestPercentage = lowestPct,
                    passCount = passCnt,
                    failCount = failCnt,
                    totalMarks = totalM
                )
            } else {
                SubjectStatItem(subjectName = subjectName)
            }
        }

        val distribution = mutableMapOf(
            "A+" to 0,
            "A" to 0,
            "B" to 0,
            "C" to 0,
            "D" to 0,
            "E" to 0,
            "F" to 0
        )
        completed.forEach {
            distribution[it.grade] = (distribution[it.grade] ?: 0) + 1
        }

        return ClassPerformanceStats(
            totalStudents = totalStudents,
            evaluatedStudents = evaluatedCount,
            passedStudents = passedCount,
            failedStudents = failedCount,
            passPercentage = passPct,
            classAveragePercentage = classAvg,
            subjectStats = subjectStatsList,
            highestPercentage = highest,
            lowestPercentage = lowest,
            highestScorerName = topScorer,
            gradeDistribution = distribution
        )
    }

    fun formatDouble(value: Double): String {
        return if (value % 1.0 == 0.0) {
            String.format(Locale.US, "%.0f", value)
        } else {
            String.format(Locale.US, "%.1f", value)
        }
    }
}
