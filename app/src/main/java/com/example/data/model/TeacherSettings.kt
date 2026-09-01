package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teacher_settings")
data class TeacherSettings(
    @PrimaryKey
    val id: Int = 1,
    val schoolName: String = "Government Higher Secondary School (GHSS) Ugali",
    val schoolShortName: String = "GHSS Ugali",
    val teacherName: String = "Teacher",
    val teacherPin: String = "1234",
    val isPinEnabled: Boolean = false,
    val defaultAcademicYear: String = "2026",
    val defaultPassingPercentage: Double = 40.0,
    val gradeAPlusMin: Double = 90.0,
    val gradeAMin: Double = 80.0,
    val gradeBMin: Double = 70.0,
    val gradeCMin: Double = 60.0,
    val gradeDMin: Double = 50.0,
    val gradeEMin: Double = 40.0
)
