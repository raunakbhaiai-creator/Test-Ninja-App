package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareAndPdfHelper {
    fun shareScore(context: Context, attempt: ExamAttempt, studentName: String) {
        val rankLine = if (attempt.isServerRanked && attempt.rank != null) {
            "Rank: #${attempt.rank}/${attempt.totalCandidates ?: attempt.rank} | Percentile: ${"%.1f".format(attempt.percentile ?: 0.0)}%"
        } else {
            "Mode: Offline Practice Result"
        }
        val text = buildString {
            appendLine("TEST NINJA — RESULT CARD")
            appendLine("By Subhash Gupta")
            appendLine("Test Karo • Seekho • Safal Bano")
            appendLine("---------------------------")
            appendLine("Student: ${studentName.ifBlank { attempt.studentName }}")
            appendLine("Exam: ${attempt.testTitle}")
            appendLine("Score: ${"%.2f".format(attempt.obtainedMarks)} / ${"%.2f".format(attempt.totalMarks)}")
            appendLine("Percentage: ${"%.1f".format(attempt.percentage)}%")
            appendLine("Correct: ${attempt.correctCount} | Wrong: ${attempt.wrongCount}")
            appendLine(rankLine)
            appendLine("Try now: ${FirebaseConfig.WEB_APP_URL}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "TEST NINJA Score — ${attempt.testTitle}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Score"))
    }

    fun shareApp(context: Context) {
        val text = buildString {
            appendLine("TEST NINJA")
            appendLine("By Subhash Gupta")
            appendLine("Test Karo • Seekho • Safal Bano")
            appendLine()
            appendLine("Join the competitive online CBT exam platform for SSC, Railway, UP Board, TGT/PGT, Police & CTET/TET!")
            appendLine("Open App: ${FirebaseConfig.WEB_APP_URL}")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "TEST NINJA by Subhash Gupta")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share Test Ninja App"))
    }

    fun exportAndSharePdf(context: Context, attempt: ExamAttempt, studentName: String): Result<Unit> = runCatching {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(reportsDir, "test_ninja_result_${attempt.id.take(8)}.pdf")
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.rgb(6, 8, 15) }
        canvas.drawRect(0f, 0f, 595f, 842f, bgPaint)

        val goldPaint = Paint().apply {
            color = Color.rgb(255, 209, 59)
            textSize = 28f
            isFakeBoldText = true
            isAntiAlias = true
        }
        val cyanPaint = Paint().apply {
            color = Color.rgb(0, 229, 255)
            textSize = 13f
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(240, 245, 252)
            textSize = 14f
            isAntiAlias = true
        }
        val mutedPaint = Paint().apply {
            color = Color.rgb(160, 174, 192)
            textSize = 11f
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.rgb(38, 51, 84)
            strokeWidth = 2f
        }

        var y = 64f
        canvas.drawText("TEST NINJA", 40f, y, goldPaint)
        y += 22f
        canvas.drawText("Test Karo • Seekho • Safal Bano  |  By Subhash Gupta", 40f, y, cyanPaint)
        y += 20f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 32f

        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(attempt.submittedAtMillis))
        canvas.drawText("OFFICIAL RESULT REPORT", 40f, y, goldPaint.apply { textSize = 16f })
        y += 26f
        canvas.drawText("Student: ${studentName.ifBlank { attempt.studentName }}", 40f, y, bodyPaint)
        y += 22f
        canvas.drawText("Exam: ${attempt.testTitle}", 40f, y, bodyPaint)
        y += 22f
        canvas.drawText("Submitted: $dateStr", 40f, y, mutedPaint)
        y += 28f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 32f

        val metrics = listOf(
            "Total Questions" to attempt.totalQuestions.toString(),
            "Attempted" to attempt.attemptedCount.toString(),
            "Correct Answers" to attempt.correctCount.toString(),
            "Wrong Answers" to attempt.wrongCount.toString(),
            "Unattempted" to attempt.unattemptedCount.toString(),
            "Negative Marks" to "-${"%.2f".format(attempt.negativeMarksTotal)}",
            "Obtained Marks" to "${"%.2f".format(attempt.obtainedMarks)} / ${"%.2f".format(attempt.totalMarks)}",
            "Percentage" to "${"%.1f".format(attempt.percentage)}%",
            "Rank" to (if (attempt.isServerRanked && attempt.rank != null) "#${attempt.rank} / ${attempt.totalCandidates ?: attempt.rank}" else "Offline Practice")
        )
        metrics.forEach { (label, value) ->
            canvas.drawText(label, 48f, y, mutedPaint.apply { textSize = 13f })
            canvas.drawText(value, 320f, y, bodyPaint.apply { isFakeBoldText = true })
            bodyPaint.isFakeBoldText = false
            y += 26f
        }

        y += 14f
        canvas.drawLine(40f, y, 555f, y, linePaint)
        y += 28f
        canvas.drawText("SUBJECT-WISE BREAKDOWN", 40f, y, cyanPaint)
        y += 22f
        attempt.subjectStats.forEach { stat ->
            canvas.drawText(
                "${stat.topic}: ${stat.correct} Correct • ${stat.wrong} Wrong • ${"%.0f".format(stat.accuracyPercent)}% Acc.",
                48f, y, bodyPaint.apply { textSize = 12f }
            )
            y += 20f
        }

        canvas.drawText("Generated by TEST NINJA Android App • ${FirebaseConfig.WEB_APP_URL}", 40f, 800f, mutedPaint.apply { textSize = 10f })
        doc.finishPage(page)
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "TEST NINJA Result PDF")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share PDF Result Report"))
    }
}
