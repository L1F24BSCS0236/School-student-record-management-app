package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exam_subjects",
    foreignKeys = [
        ForeignKey(
            entity = Exam::class,
            parentColumns = ["id"],
            childColumns = ["examId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("examId"),
        Index(value = ["examId", "subjectName"], unique = true)
    ]
)
data class ExamSubject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val examId: Long,
    val subjectName: String,
    val totalMarks: Double = 100.0,
    val displayOrder: Int = 0
)
