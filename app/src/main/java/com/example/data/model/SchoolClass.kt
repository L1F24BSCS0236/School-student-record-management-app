package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "classes")
data class SchoolClass(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val className: String, // e.g. "8th", "9th", "10th"
    val section: String,   // e.g. "A", "B", "C"
    val academicYear: String, // e.g. "2026"
    val createdAt: Long = System.currentTimeMillis()
) {
    val displayName: String
        get() = "$className - $section"
}
