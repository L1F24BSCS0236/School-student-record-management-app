package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.ClassPerformanceStats
import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.ExamSubject
import com.example.data.model.SchoolClass
import com.example.data.model.TeacherSettings
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets
import java.util.Locale

object ExcelHelper {

    data class ParsedStudent(val rollNumber: Int, val name: String)

    fun parseStudentListText(rawText: String): List<ParsedStudent> {
        val list = mutableListOf<ParsedStudent>()
        val lines = rawText.split("\n", "\r\n")
        var autoRoll = 1

        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.isBlank() || trimmed.startsWith("#") || trimmed.startsWith("Roll", ignoreCase = true)) {
                continue
            }

            // Split by comma, tab, pipe or multiple spaces
            val parts = when {
                trimmed.contains(",") -> trimmed.split(",").map { it.trim() }
                trimmed.contains("\t") -> trimmed.split("\t").map { it.trim() }
                trimmed.contains("|") -> trimmed.split("|").map { it.trim() }
                else -> {
                    val firstSpace = trimmed.indexOfFirst { it.isWhitespace() }
                    if (firstSpace > 0 && trimmed.substring(0, firstSpace).toIntOrNull() != null) {
                        listOf(trimmed.substring(0, firstSpace).trim(), trimmed.substring(firstSpace).trim())
                    } else {
                        listOf(trimmed)
                    }
                }
            }.filter { it.isNotBlank() }

            if (parts.isEmpty()) continue

            if (parts.size >= 2) {
                val roll = parts[0].toIntOrNull() ?: autoRoll
                val name = parts[1].replace("\"", "")
                list.add(ParsedStudent(roll, name))
                autoRoll = maxOf(autoRoll, roll) + 1
            } else if (parts.size == 1) {
                val name = parts[0].replace("\"", "")
                list.add(ParsedStudent(autoRoll, name))
                autoRoll++
            }
        }

        return list.distinctBy { it.rollNumber }
    }

    fun exportExamToCsv(
        context: Context,
        schoolClass: SchoolClass,
        exam: Exam,
        items: List<ExamResultItem>,
        stats: ClassPerformanceStats,
        settings: TeacherSettings,
        examSubjects: List<ExamSubject> = emptyList()
    ): File? {
        return try {
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val exportDir = File(dir, "GHSS_Ugali_Spreadsheets")
            if (!exportDir.exists()) exportDir.mkdirs()

            val cleanExam = exam.examName.replace("\\s+".toRegex(), "_")
            val cleanClass = schoolClass.displayName.replace("\\s+".toRegex(), "_")
            val file = File(exportDir, "Exam_Result_${cleanClass}_${cleanExam}.csv")

            val subjectNames = if (examSubjects.isNotEmpty()) {
                examSubjects.map { it.subjectName }
            } else {
                items.firstOrNull()?.subjectScores?.map { it.subjectName } ?: listOf("English", "Urdu")
            }

            OutputStreamWriter(FileOutputStream(file), StandardCharsets.UTF_8).use { writer ->
                // Write UTF-8 BOM for Microsoft Excel auto-encoding
                writer.write("\uFEFF")

                // Header metadata
                writer.write("\"${settings.schoolName}\"\n")
                writer.write("\"STUDENT EXAMINATION RESULTS SHEET\"\n")
                writer.write("\"Academic Session:\",\"${schoolClass.academicYear}\",\"Class:\",\"${schoolClass.displayName}\"\n")
                writer.write("\"Exam Name:\",\"${exam.examName}\",\"Date:\",\"${exam.examDate}\",\"Passing %:\",\"${exam.passingPercentage}%\"\n\n")

                // Table Columns dynamically based on selected subjects
                val headers = mutableListOf<String>()
                headers.add("\"Roll No\"")
                headers.add("\"Student Name\"")
                subjectNames.forEach { sName ->
                    headers.add("\"$sName Obtained\"")
                    headers.add("\"$sName Total\"")
                    headers.add("\"$sName %\"")
                }
                headers.add("\"Total Obtained\"")
                headers.add("\"Grand Total\"")
                headers.add("\"Overall %\"")
                headers.add("\"Grade\"")
                headers.add("\"Result\"")
                headers.add("\"Position\"")
                headers.add("\"Teacher Remarks\"")

                writer.write(headers.joinToString(",") + "\n")

                // Table Rows
                for (item in items) {
                    val row = mutableListOf<String>()
                    row.add("\"${item.student.rollNumber}\"")
                    row.add("\"${item.student.name.replace("\"", "\"\"")}\"")

                    subjectNames.forEach { sName ->
                        val score = item.subjectScores.firstOrNull { it.subjectName.equals(sName, ignoreCase = true) }
                        val obt = score?.obtainedMarks?.let { CalculationEngine.formatDouble(it) } ?: "N/A"
                        val tot = score?.let { CalculationEngine.formatDouble(it.totalMarks) } ?: "100"
                        val pct = score?.obtainedMarks?.let { String.format(Locale.US, "%.1f%%", score.percentage) } ?: "N/A"
                        row.add("\"$obt\"")
                        row.add("\"$tot\"")
                        row.add("\"$pct\"")
                    }

                    row.add("\"${CalculationEngine.formatDouble(item.totalObtained)}\"")
                    row.add("\"${CalculationEngine.formatDouble(item.totalMax)}\"")
                    row.add("\"${String.format(Locale.US, "%.1f%%", item.overallPercentage)}\"")
                    row.add("\"${item.grade}\"")
                    row.add("\"${if (item.isOverallPass) "PASS" else "FAIL"}\"")
                    row.add("\"${item.position}\"")
                    row.add("\"${item.teacherRemarks.replace("\"", "\"\"")}\"")

                    writer.write(row.joinToString(",") + "\n")
                }

                // Summary Statistics Section
                writer.write("\n\"--- CLASS PERFORMANCE SUMMARY ---\"\n")
                writer.write("\"Total Enrolled Students:\",\"${stats.totalStudents}\"\n")
                writer.write("\"Evaluated Students:\",\"${stats.evaluatedStudents}\"\n")
                writer.write("\"Students Passed:\",\"${stats.passedStudents}\"\n")
                writer.write("\"Students Failed:\",\"${stats.failedStudents}\"\n")
                writer.write("\"Overall Pass Percentage:\",\"${String.format(Locale.US, "%.1f%%", stats.passPercentage)}\"\n")
                writer.write("\"Class Average Score:\",\"${String.format(Locale.US, "%.1f%%", stats.classAveragePercentage)}\"\n")

                // Per-subject statistics
                stats.subjectStats.forEach { sStat ->
                    writer.write("\"${sStat.subjectName} Subject Average:\",\"${String.format(Locale.US, "%.1f%%", sStat.averagePercentage)}\",\"Highest:\",\"${String.format(Locale.US, "%.1f%%", sStat.highestPercentage)}\",\"Passed:\",\"${sStat.passCount}\",\"Failed:\",\"${sStat.failCount}\"\n")
                }

                writer.write("\"Highest Class Score:\",\"${String.format(Locale.US, "%.1f%%", stats.highestPercentage)} (${stats.highestScorerName})\"\n")
                writer.write("\"Lowest Class Score:\",\"${String.format(Locale.US, "%.1f%%", stats.lowestPercentage)}\"\n\n")

                // Grade Distribution
                writer.write("\"Grade Distribution:\"\n")
                writer.write("\"Grade\",\"Count\"\n")
                stats.gradeDistribution.forEach { (g, count) ->
                    writer.write("\"$g\",\"$count\"\n")
                }
            }

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareCsvFile(context: Context, file: File, title: String) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "Exported Results Spreadsheet for $title.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Spreadsheet via"))
        } catch (e: Exception) {
            Toast.makeText(context, "Error sharing file: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
