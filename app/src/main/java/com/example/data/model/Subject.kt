package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class Subject(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val code: String,
    val defaultTotalMarks: Double = 100.0,
    val displayOrder: Int = 0
) {
    companion object {
        val DEFAULT_SUBJECTS = listOf(
            Subject(id = 1, name = "English", code = "ENG", defaultTotalMarks = 100.0, displayOrder = 1),
            Subject(id = 2, name = "Urdu", code = "URD", defaultTotalMarks = 100.0, displayOrder = 2),
            Subject(id = 3, name = "Mathematics", code = "MATH", defaultTotalMarks = 100.0, displayOrder = 3),
            Subject(id = 4, name = "Science", code = "SCI", defaultTotalMarks = 100.0, displayOrder = 4),
            Subject(id = 5, name = "Islamiat", code = "ISL", defaultTotalMarks = 50.0, displayOrder = 5),
            Subject(id = 6, name = "Tarjama-tul-Quran", code = "TTQ", defaultTotalMarks = 50.0, displayOrder = 6),
            Subject(id = 7, name = "History/Geography", code = "HIS_GEO", defaultTotalMarks = 100.0, displayOrder = 7),
            Subject(id = 8, name = "Computer", code = "COMP", defaultTotalMarks = 50.0, displayOrder = 8)
        )
    }
}
