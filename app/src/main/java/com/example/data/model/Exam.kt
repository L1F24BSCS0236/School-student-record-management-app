package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exams",
    foreignKeys = [
        ForeignKey(
            entity = SchoolClass::class,
            parentColumns = ["id"],
            childColumns = ["classId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("classId")]
)
data class Exam(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val classId: Long,
    val examName: String, // e.g. "Monthly Test 1", "Mid Term"
    val examDate: String, // e.g. "2026-04-15"
    val englishTotalMarks: Double = 100.0,
    val urduTotalMarks: Double = 100.0,
    val passingPercentage: Double = 40.0,
    val isDraft: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalMaxMarks: Double
        get() = englishTotalMarks + urduTotalMarks
}
