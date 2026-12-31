package com.example.data

import java.util.UUID

object CsvHelper {
    val EXPECTED_HEADERS = listOf(
        "question_hi", "question_en",
        "opt_a_hi", "opt_a_en", "opt_b_hi", "opt_b_en",
        "opt_c_hi", "opt_c_en", "opt_d_hi", "opt_d_en",
        "correct_answer",
        "explanation_hi", "explanation_en",
        "trick_hi", "trick_en",
        "subject", "chapter", "difficulty", "marks", "negative_marks"
    )

    private val VALID_ANSWERS = setOf("A", "B", "C", "D")
    private val VALID_DIFFICULTIES = setOf("Easy", "Medium", "Hard")

    fun parseCsv(rawCsv: String, existingQuestions: List<QuestionItem>): CsvImportReport {
        val lines = parseCsvLines(rawCsv)
        if (lines.isEmpty()) {
            return CsvImportReport(emptyList(), 0, listOf(CsvValidationError(1, "CSV file is empty.")))
        }
        val header = lines.first().map { it.trim().lowercase() }
        val errors = mutableListOf<CsvValidationError>()
        val missingCols = EXPECTED_HEADERS.filter { it !in header }
        if (missingCols.isNotEmpty()) {
            return CsvImportReport(
                validQuestions = emptyList(),
                duplicateCount = 0,
                errors = listOf(CsvValidationError(1, "Missing columns: ${missingCols.joinToString(", ")}"))
            )
        }

        val indexMap = header.withIndex().associate { it.value to it.index }
        val seenFingerprints = existingQuestions
            .map { fingerprint(it.questionEn.ifBlank { it.questionHi }) }
            .toMutableSet()

        val valid = mutableListOf<QuestionItem>()
        var duplicates = 0

        for (i in 1 until lines.size) {
            val row = lines[i]
            val rowNum = i + 1
            if (row.all { it.isBlank() }) continue

            fun col(name: String): String = indexMap[name]?.let { idx -> row.getOrNull(idx)?.trim().orEmpty() }.orEmpty()

            val qHi = col("question_hi")
            val qEn = col("question_en")
            if (qHi.isBlank() && qEn.isBlank()) {
                errors.add(CsvValidationError(rowNum, "Both Hindi and English question text are empty."))
                continue
            }

            val fp = fingerprint(qEn.ifBlank { qHi })
            if (fp in seenFingerprints) {
                duplicates++
                errors.add(CsvValidationError(rowNum, "Duplicate question skipped."))
                continue
            }

            val ans = col("correct_answer").uppercase()
            if (ans !in VALID_ANSWERS) {
                errors.add(CsvValidationError(rowNum, "Invalid correct_answer '$ans'. Expected A, B, C, or D."))
                continue
            }

            val rawDiff = col("difficulty").replaceFirstChar { it.uppercase() }
            val diff = if (rawDiff in VALID_DIFFICULTIES) rawDiff else "Medium"
            val marks = col("marks").toDoubleOrNull()?.takeIf { it > 0 } ?: 2.0
            val neg = col("negative_marks").toDoubleOrNull()?.takeIf { it >= 0 } ?: 0.5

            val item = QuestionItem(
                id = "q_${UUID.randomUUID().toString().take(10)}",
                questionHi = qHi,
                questionEn = qEn,
                optAHi = col("opt_a_hi"), optAEn = col("opt_a_en"),
                optBHi = col("opt_b_hi"), optBEn = col("opt_b_en"),
                optCHi = col("opt_c_hi"), optCEn = col("opt_c_en"),
                optDHi = col("opt_d_hi"), optDEn = col("opt_d_en"),
                correctAnswer = ans,
                explanationHi = col("explanation_hi"), explanationEn = col("explanation_en"),
                trickHi = col("trick_hi"), trickEn = col("trick_en"),
                subject = col("subject").ifBlank { "General Knowledge" },
                chapter = col("chapter").ifBlank { "General" },
                difficulty = diff,
                marks = marks,
                negativeMarks = neg
            )
            seenFingerprints.add(fp)
            valid.add(item)
        }

        return CsvImportReport(valid, duplicates, errors)
    }

    fun exportQuestionsToCsv(questions: List<QuestionItem>): String {
        val sb = StringBuilder()
        sb.appendLine(EXPECTED_HEADERS.joinToString(","))
        for (q in questions) {
            val cols = listOf(
                q.questionHi, q.questionEn,
                q.optAHi, q.optAEn, q.optBHi, q.optBEn,
                q.optCHi, q.optCEn, q.optDHi, q.optDEn,
                q.correctAnswer,
                q.explanationHi, q.explanationEn,
                q.trickHi, q.trickEn,
                q.subject, q.chapter, q.difficulty,
                q.marks.toString(), q.negativeMarks.toString()
            )
            sb.appendLine(cols.joinToString(",") { escape(it) })
        }
        return sb.toString()
    }

    fun exportResultsToCsv(attempts: List<ExamAttempt>): String {
        val sb = StringBuilder()
        sb.appendLine("id,student_name,test_title,total_questions,correct,wrong,unattempted,negative_marks,obtained_marks,total_marks,percentage,rank")
        for (a in attempts) {
            val cols = listOf(
                a.id, a.studentName, a.testTitle,
                a.totalQuestions.toString(), a.correctCount.toString(),
                a.wrongCount.toString(), a.unattemptedCount.toString(),
                "%.2f".format(a.negativeMarksTotal),
                "%.2f".format(a.obtainedMarks),
                "%.2f".format(a.totalMarks),
                "%.2f".format(a.percentage),
                a.rank?.toString() ?: "Unranked"
            )
            sb.appendLine(cols.joinToString(",") { escape(it) })
        }
        return sb.toString()
    }

    fun sampleTemplateCsv(): String {
        val header = EXPECTED_HEADERS.joinToString(",")
        val sample = listOf(
            "भारत की राजधानी क्या है?", "What is the capital of India?",
            "मुंबई", "Mumbai", "नई दिल्ली", "New Delhi",
            "कोलकाता", "Kolkata", "चेन्नई", "Chennai",
            "B",
            "नई दिल्ली 1911 से भारत की राजधानी घोषित हुई।", "New Delhi became the capital of India in 1911.",
            "दिल्ली दिल वालों की!", "Delhi is at the heart of India.",
            "Geography", "Indian Capitals", "Easy", "2", "0.5"
        ).joinToString(",") { escape(it) }
        return "$header\n$sample\n"
    }

    private fun fingerprint(text: String): String =
        text.lowercase().replace(Regex("\\s+"), " ").trim()

    private fun escape(value: String): String {
        val needsQuote = value.contains(',') || value.contains('"') || value.contains('\n')
        return if (needsQuote) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun parseCsvLines(raw: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val currentRow = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        val clean = raw.removePrefix("\uFEFF")
        while (i < clean.length) {
            val ch = clean[i]
            when {
                inQuotes -> {
                    if (ch == '"') {
                        if (i + 1 < clean.length && clean[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    } else {
                        field.append(ch)
                    }
                }
                ch == '"' -> inQuotes = true
                ch == ',' -> {
                    currentRow.add(field.toString())
                    field.clear()
                }
                ch == '\n' -> {
                    currentRow.add(field.toString())
                    field.clear()
                    rows.add(currentRow.toList())
                    currentRow.clear()
                }
                ch == '\r' -> Unit
                else -> field.append(ch)
            }
            i++
        }
        if (field.isNotEmpty() || currentRow.isNotEmpty()) {
            currentRow.add(field.toString())
            rows.add(currentRow.toList())
        }
        return rows
    }
}
