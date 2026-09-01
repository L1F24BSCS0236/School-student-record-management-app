package com.example.data.model

data class SubjectScore(
    val subjectName: String,
    val obtainedMarks: Double?,
    val totalMarks: Double,
    val percentage: Double = if (totalMarks > 0 && obtainedMarks != null) (obtainedMarks / totalMarks) * 100.0 else 0.0,
    val isPass: Boolean = false
)

data class ExamResultItem(
    val student: Student,
    val markRecordId: Long = 0,
    val subjectScores: List<SubjectScore> = emptyList(),
    val passingPercentage: Double = 40.0,
    val totalObtained: Double = 0.0,
    val totalMax: Double = 0.0,
    val overallPercentage: Double = 0.0,
    val grade: String = "F",
    val isOverallPass: Boolean = false,
    val position: String = "-",
    val positionNumeric: Int = 0,
    val teacherRemarks: String = "",
    val isCompleted: Boolean = false
) {
    // Backward-compatibility accessors
    val englishScore: SubjectScore?
        get() = subjectScores.firstOrNull { it.subjectName.equals("English", ignoreCase = true) }
    val urduScore: SubjectScore?
        get() = subjectScores.firstOrNull { it.subjectName.equals("Urdu", ignoreCase = true) }

    val englishMarks: Double? get() = englishScore?.obtainedMarks
    val urduMarks: Double? get() = urduScore?.obtainedMarks
    val englishTotal: Double get() = englishScore?.totalMarks ?: 100.0
    val urduTotal: Double get() = urduScore?.totalMarks ?: 100.0
    val englishPercentage: Double get() = englishScore?.percentage ?: 0.0
    val urduPercentage: Double get() = urduScore?.percentage ?: 0.0
    val isEnglishPass: Boolean get() = englishScore?.isPass ?: true
    val isUrduPass: Boolean get() = urduScore?.isPass ?: true
}

data class StudentExamHistoryItem(
    val exam: Exam,
    val subjectScores: List<SubjectScore> = emptyList(),
    val totalObtained: Double,
    val totalMax: Double,
    val overallPercentage: Double,
    val grade: String,
    val isPass: Boolean,
    val position: String,
    val remarks: String
) {
    // Backward-compatibility accessors
    val englishMarks: Double get() = subjectScores.firstOrNull { it.subjectName.equals("English", ignoreCase = true) }?.obtainedMarks ?: 0.0
    val urduMarks: Double get() = subjectScores.firstOrNull { it.subjectName.equals("Urdu", ignoreCase = true) }?.obtainedMarks ?: 0.0
    val englishTotal: Double get() = subjectScores.firstOrNull { it.subjectName.equals("English", ignoreCase = true) }?.totalMarks ?: 100.0
    val urduTotal: Double get() = subjectScores.firstOrNull { it.subjectName.equals("Urdu", ignoreCase = true) }?.totalMarks ?: 100.0
    val englishPercentage: Double get() = subjectScores.firstOrNull { it.subjectName.equals("English", ignoreCase = true) }?.percentage ?: 0.0
    val urduPercentage: Double get() = subjectScores.firstOrNull { it.subjectName.equals("Urdu", ignoreCase = true) }?.percentage ?: 0.0
}

data class SubjectStatItem(
    val subjectName: String,
    val averagePercentage: Double = 0.0,
    val highestMarks: Double = 0.0,
    val highestPercentage: Double = 0.0,
    val lowestMarks: Double = 0.0,
    val lowestPercentage: Double = 0.0,
    val passCount: Int = 0,
    val failCount: Int = 0,
    val totalMarks: Double = 100.0
)

data class ClassPerformanceStats(
    val totalStudents: Int = 0,
    val evaluatedStudents: Int = 0,
    val passedStudents: Int = 0,
    val failedStudents: Int = 0,
    val passPercentage: Double = 0.0,
    val classAveragePercentage: Double = 0.0,
    val subjectStats: List<SubjectStatItem> = emptyList(),
    val highestPercentage: Double = 0.0,
    val lowestPercentage: Double = 0.0,
    val highestScorerName: String = "-",
    val gradeDistribution: Map<String, Int> = emptyMap()
) {
    // Backward-compatibility accessors
    val englishAveragePercentage: Double
        get() = subjectStats.firstOrNull { it.subjectName.equals("English", ignoreCase = true) }?.averagePercentage ?: 0.0
    val urduAveragePercentage: Double
        get() = subjectStats.firstOrNull { it.subjectName.equals("Urdu", ignoreCase = true) }?.averagePercentage ?: 0.0
}
