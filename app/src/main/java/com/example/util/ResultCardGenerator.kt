package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.Exam
import com.example.data.model.ExamResultItem
import com.example.data.model.SchoolClass
import com.example.data.model.TeacherSettings
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ResultCardGenerator {

    fun generateResultCardBitmap(
        schoolClass: SchoolClass,
        exam: Exam,
        item: ExamResultItem,
        settings: TeacherSettings
    ): Bitmap {
        val width = 1200
        val subjectCount = item.subjectScores.size.coerceAtLeast(2)
        val rowHeight = 75f
        val tableRowsHeight = (subjectCount + 2) * rowHeight + 20f // header + rows + grand total
        val height = (1400f + tableRowsHeight).toInt().coerceAtLeast(1800)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background - Natural warm off-white
        canvas.drawColor(Color.parseColor("#FBFDF8"))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Decorative Outer Double Border (Forest Green & Sage)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 6f
        paint.color = Color.parseColor("#386B1F") // Forest Green
        canvas.drawRoundRect(RectF(30f, 30f, width - 30f, height - 30f), 24f, 24f, paint)

        paint.strokeWidth = 2f
        paint.color = Color.parseColor("#749B5B") // Sage inner border
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 18f, 18f, paint)

        // Top Header Banner (Forest Green Gradient)
        val headerRect = RectF(50f, 50f, width - 50f, 260f)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                50f, 50f, width - 50f, 260f,
                Color.parseColor("#204E0C"), // Deep Forest
                Color.parseColor("#386B1F"), // Natural Primary Green
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(headerRect, 16f, 16f, headerPaint)

        // School Emblem / Badge on Header
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#B8F397") // Natural Lime Accent
        canvas.drawCircle(130f, 155f, 42f, paint)
        paint.color = Color.parseColor("#204E0C")
        canvas.drawCircle(130f, 155f, 36f, paint)
        paint.color = Color.parseColor("#B8F397")
        paint.textSize = 28f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("GHSS", 130f, 164f, paint)

        // Header Text
        paint.color = Color.WHITE
        paint.textSize = 34f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.CENTER
        val schoolTitle = settings.schoolName.uppercase(Locale.US)
        canvas.drawText(schoolTitle, (width / 2f) + 30f, 120f, paint)

        paint.color = Color.parseColor("#B8F397") // Lime Subtitle
        paint.textSize = 28f
        paint.letterSpacing = 0.08f
        canvas.drawText("OFFICIAL STUDENT RESULT CARD", (width / 2f) + 30f, 170f, paint)

        paint.color = Color.parseColor("#E2E8D8")
        paint.textSize = 22f
        paint.letterSpacing = 0.02f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        canvas.drawText("Session: ${schoolClass.academicYear}  |  Govt. Registration No. ED-UG-2026", (width / 2f) + 30f, 215f, paint)

        // Student Info Card Block
        val infoRect = RectF(60f, 280f, width - 60f, 490f)
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(infoRect, 14f, 14f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.parseColor("#DDE6D3")
        canvas.drawRoundRect(infoRect, 14f, 14f, paint)

        // Student Info Fields
        val leftX = 90f
        val midX = 640f
        val line1Y = 340f
        val line2Y = 405f
        val line3Y = 465f

        fun drawField(label: String, value: String, x: Float, y: Float) {
            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 22f
            paint.color = Color.parseColor("#44493F") // Secondary
            canvas.drawText(label, x, y, paint)

            val labelWidth = paint.measureText(label)
            paint.color = Color.parseColor("#191C19") // Primary Text
            paint.textSize = 24f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(value, x + labelWidth + 10f, y, paint)
        }

        drawField("Student Name: ", item.student.name, leftX, line1Y)
        drawField("Roll Number: ", "${item.student.rollNumber}", midX, line1Y)

        drawField("Class & Section: ", schoolClass.displayName, leftX, line2Y)
        drawField("Academic Year: ", schoolClass.academicYear, midX, line2Y)

        drawField("Examination: ", exam.examName, leftX, line3Y)
        drawField("Exam Date: ", exam.examDate, midX, line3Y)

        // Marks Table
        val tableTop = 520f
        val tableBottom = tableTop + tableRowsHeight
        val tableRect = RectF(60f, tableTop, width - 60f, tableBottom)

        // Table Background
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(tableRect, 14f, 14f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.parseColor("#DDE6D3")
        canvas.drawRoundRect(tableRect, 14f, 14f, paint)

        // Table Header Row
        val headerRowRect = RectF(60f, tableTop, width - 60f, tableTop + 65f)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#386B1F") // Forest Green Header
        canvas.drawRoundRect(headerRowRect, 14f, 14f, paint)
        canvas.drawRect(RectF(60f, tableTop + 30f, width - 60f, tableTop + 65f), paint)

        val colXSubject = 100f
        val colXTotal = 440f
        val colXObtained = 660f
        val colXPct = 870f
        val colXStatus = 1040f

        paint.color = Color.WHITE
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Subject", colXSubject, tableTop + 42f, paint)
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("Total Marks", colXTotal, tableTop + 42f, paint)
        canvas.drawText("Obtained Marks", colXObtained, tableTop + 42f, paint)
        canvas.drawText("Percentage", colXPct, tableTop + 42f, paint)
        canvas.drawText("Status", colXStatus, tableTop + 42f, paint)

        // Render Dynamic Subject Rows
        var currentY = tableTop + 65f

        item.subjectScores.forEachIndexed { index, score ->
            val rowY = currentY + (rowHeight / 2f) + 8f

            // Alternate row subtle shading
            if (index % 2 == 1) {
                paint.style = Paint.Style.FILL
                paint.color = Color.parseColor("#F7F9F3")
                canvas.drawRect(RectF(60f, currentY, width - 60f, currentY + rowHeight), paint)
            }

            // Grid Line
            paint.color = Color.parseColor("#DDE6D3")
            paint.strokeWidth = 1f
            paint.style = Paint.Style.STROKE
            canvas.drawLine(60f, currentY + rowHeight, width - 60f, currentY + rowHeight, paint)

            // Subject Title
            paint.style = Paint.Style.FILL
            paint.textSize = 22f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = Color.parseColor("#191C19")
            paint.textAlign = Paint.Align.LEFT
            canvas.drawText("${index + 1}. ${score.subjectName}", colXSubject, rowY, paint)

            // Total Marks
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(CalculationEngine.formatDouble(score.totalMarks), colXTotal, rowY, paint)

            // Obtained Marks
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val obtStr = score.obtainedMarks?.let { CalculationEngine.formatDouble(it) } ?: "-"
            canvas.drawText(obtStr, colXObtained, rowY, paint)

            // Percentage
            val pctStr = if (score.obtainedMarks != null) String.format(Locale.US, "%.1f%%", score.percentage) else "-"
            canvas.drawText(pctStr, colXPct, rowY, paint)

            // Status
            paint.color = if (score.isPass) Color.parseColor("#386B1F") else Color.parseColor("#BA1A1A")
            canvas.drawText(if (score.isPass) "PASS" else "FAIL", colXStatus, rowY, paint)

            currentY += rowHeight
        }

        // Grand Total Row
        val totalRowTop = currentY
        val totalRowY = totalRowTop + (rowHeight / 2f) + 8f

        val totalBgRect = RectF(60f, totalRowTop, width - 60f, tableBottom)
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#EBF0E4") // Sage container
        canvas.drawRoundRect(totalBgRect, 14f, 14f, paint)
        canvas.drawRect(RectF(60f, totalRowTop, width - 60f, totalRowTop + 20f), paint)

        paint.style = Paint.Style.FILL
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.parseColor("#191C19")
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("GRAND TOTAL", colXSubject, totalRowY, paint)

        paint.textAlign = Paint.Align.CENTER
        canvas.drawText(CalculationEngine.formatDouble(item.totalMax), colXTotal, totalRowY, paint)
        canvas.drawText(CalculationEngine.formatDouble(item.totalObtained), colXObtained, totalRowY, paint)
        canvas.drawText(String.format(Locale.US, "%.1f%%", item.overallPercentage), colXPct, totalRowY, paint)

        paint.color = if (item.isOverallPass) Color.parseColor("#386B1F") else Color.parseColor("#BA1A1A")
        canvas.drawText(if (item.isOverallPass) "PASS" else "FAIL", colXStatus, totalRowY, paint)

        // Performance Badges Section (Grade, Position, Overall Result)
        val badgeBoxTop = tableBottom + 30f
        val badgeWidth = (width - 160f) / 3f

        fun drawBadge(title: String, value: String, subtext: String, xOffset: Float, accentColor: Int) {
            val bRect = RectF(xOffset, badgeBoxTop, xOffset + badgeWidth, badgeBoxTop + 140f)
            paint.style = Paint.Style.FILL
            paint.color = Color.WHITE
            canvas.drawRoundRect(bRect, 14f, 14f, paint)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            paint.color = Color.parseColor("#DDE6D3")
            canvas.drawRoundRect(bRect, 14f, 14f, paint)

            paint.style = Paint.Style.FILL
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.parseColor("#44493F")
            canvas.drawText(title, xOffset + badgeWidth / 2f, badgeBoxTop + 36f, paint)

            paint.textSize = 38f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = accentColor
            canvas.drawText(value, xOffset + badgeWidth / 2f, badgeBoxTop + 88f, paint)

            paint.textSize = 18f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.parseColor("#74796E")
            canvas.drawText(subtext, xOffset + badgeWidth / 2f, badgeBoxTop + 120f, paint)
        }

        drawBadge("FINAL GRADE", item.grade, "Scale: A+ to F", 60f, Color.parseColor("#386B1F"))
        drawBadge("CLASS POSITION", item.position, "Competition Rank", 60f + badgeWidth + 20f, Color.parseColor("#749B5B"))
        drawBadge("FINAL STATUS", if (item.isOverallPass) "PASS" else "FAIL", "Min: ${exam.passingPercentage.toInt()}%", 60f + (badgeWidth + 20f) * 2, if (item.isOverallPass) Color.parseColor("#386B1F") else Color.parseColor("#BA1A1A"))

        // Teacher's Remarks Box
        val remarksTop = badgeBoxTop + 170f
        val remarksRect = RectF(60f, remarksTop, width - 60f, remarksTop + 240f)
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(remarksRect, 14f, 14f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.parseColor("#DDE6D3")
        canvas.drawRoundRect(remarksRect, 14f, 14f, paint)

        // Remarks Title Header inside box
        paint.style = Paint.Style.FILL
        paint.color = Color.parseColor("#386B1F")
        paint.textSize = 22f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("TEACHER'S EVALUATION & RECOMMENDATION", 90f, remarksTop + 45f, paint)

        // Divider
        paint.color = Color.parseColor("#DDE6D3")
        paint.strokeWidth = 1.5f
        canvas.drawLine(90f, remarksTop + 60f, width - 90f, remarksTop + 60f, paint)

        // Remarks Text with multi-line wrap
        val remarkText = item.teacherRemarks.ifBlank { "Satisfactory effort. Regular study and consistency recommended." }
        paint.color = Color.parseColor("#191C19")
        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)

        val words = remarkText.split(" ")
        var currentLine = ""
        var lineY = remarksTop + 105f
        val maxLineWidth = width - 180f

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(testLine) < maxLineWidth) {
                currentLine = testLine
            } else {
                canvas.drawText("“$currentLine", 90f, lineY, paint)
                currentLine = word
                lineY += 36f
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(if (lineY == remarksTop + 105f) "“$currentLine”" else "$currentLine”", 90f, lineY, paint)
        }

        // Footer / Signature Section
        val footerTop = remarksTop + 270f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f
        paint.color = Color.parseColor("#74796E")
        paint.pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)

        // Signature Lines
        canvas.drawLine(100f, footerTop + 100f, 450f, footerTop + 100f, paint)
        canvas.drawLine(width - 450f, footerTop + 100f, width - 100f, footerTop + 100f, paint)
        paint.pathEffect = null // reset

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 22f
        paint.color = Color.parseColor("#191C19")

        canvas.drawText("Class Teacher / Incharge", 275f, footerTop + 135f, paint)
        canvas.drawText("Principal / Headmaster", width - 275f, footerTop + 135f, paint)

        val currentDate = SimpleDateFormat("dd MMMM, yyyy", Locale.getDefault()).format(Date())
        paint.textSize = 18f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.parseColor("#44493F")
        canvas.drawText("Date of Issue: $currentDate", 275f, footerTop + 165f, paint)
        canvas.drawText(settings.schoolShortName, width - 275f, footerTop + 165f, paint)

        // School Stamp / Watermark Notice
        paint.textSize = 16f
        paint.textAlign = Paint.Align.CENTER
        paint.color = Color.parseColor("#74796E")
        canvas.drawText("Official computerized document generated by GHSS Ugali Smart Result Manager. Valid without manual seal.", width / 2f, height - 40f, paint)

        return bitmap
    }

    fun saveResultCardToCache(context: Context, bitmap: Bitmap, fileName: String): File {
        val cacheDir = File(context.cacheDir, "result_cards")
        if (!cacheDir.exists()) cacheDir.mkdirs()
        val file = File(cacheDir, "$fileName.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return file
    }

    fun saveResultCardToDownloads(context: Context, bitmap: Bitmap, fileName: String): File? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "$fileName.png")
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/GHSS_Ugali_Results")
                }
                val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                }
                saveResultCardToCache(context, bitmap, fileName)
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "GHSS_Ugali_Results")
                if (!dir.exists()) dir.mkdirs()
                val file = File(dir, "$fileName.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                file
            }
        } catch (e: Exception) {
            e.printStackTrace()
            saveResultCardToCache(context, bitmap, fileName)
        }
    }

    fun shareResultCard(
        context: Context,
        schoolClass: SchoolClass,
        exam: Exam,
        item: ExamResultItem,
        settings: TeacherSettings
    ) {
        val bitmap = generateResultCardBitmap(schoolClass, exam, item, settings)
        val fileName = "Result_${schoolClass.className}_${item.student.rollNumber}_${exam.examName.replace(" ", "_")}"
        val file = saveResultCardToCache(context, bitmap, fileName)

        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_SUBJECT,
                "Result Card: ${item.student.name} (Roll #${item.student.rollNumber})"
            )
            putExtra(
                Intent.EXTRA_TEXT,
                "GHSS Ugali Smart Result Manager - Result Card for ${item.student.name} (${schoolClass.displayName}, ${exam.examName}). Total: ${item.totalObtained}/${item.totalMax}, Grade: ${item.grade}, Position: ${item.position}."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Share Result Card"))
    }

    fun generateAllCardsZip(
        context: Context,
        schoolClass: SchoolClass,
        exam: Exam,
        results: List<ExamResultItem>,
        settings: TeacherSettings
    ): File? {
        return try {
            val outputDir = File(context.cacheDir, "exported_zips")
            if (!outputDir.exists()) outputDir.mkdirs()

            val zipFileName = "ResultCards_${schoolClass.className}_${exam.examName.replace(" ", "_")}.zip"
            val zipFile = File(outputDir, zipFileName)

            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                results.forEach { item ->
                    val bitmap = generateResultCardBitmap(schoolClass, exam, item, settings)
                    val entryName = "Roll_${item.student.rollNumber}_${item.student.name.replace(" ", "_")}.png"
                    zos.putNextEntry(ZipEntry(entryName))
                    bitmap.compress(Bitmap.CompressFormat.PNG, 95, zos)
                    zos.closeEntry()
                }
            }
            zipFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun shareZipFile(context: Context, zipFile: File, title: String) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            zipFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Result Cards: $title")
            putExtra(Intent.EXTRA_TEXT, "All student result cards archive from GHSS Ugali Smart Result Manager.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Share ZIP of Result Cards"))
    }
}
