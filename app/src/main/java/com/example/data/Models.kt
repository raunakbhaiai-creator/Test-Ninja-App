package com.example.data

import com.squareup.moshi.JsonClass

enum class AppScreen {
    AUTH,
    DASHBOARD,
    CBT_EXAM,
    RESULT,
    PROFILE,
    ADMIN_STUDIO
}

enum class ExamLanguage(val code: String, val label: String) {
    ENGLISH("en", "EN"),
    HINDI("hi", "हिन्दी")
}

enum class QuestionVisitState {
    NOT_VISITED,
    NOT_ANSWERED,
    ANSWERED,
    MARKED_FOR_REVIEW
}

@JsonClass(generateAdapter = true)
data class AppSettings(
    val themePresetId: String = "gold_cyber",
    val examTitle: String = "SSC CGL Tier-I Grand Mock",
    val examTargetEpochMillis: Long = System.currentTimeMillis() + (14L * 86_400_000L) + (7L * 3_600_000L) + (42L * 60_000L),
    val notificationText: String = "Welcome to TEST NINJA by Subhash Gupta • New Live Mock Tests updated weekly!",
    val allowRegistration: Boolean = true,
    val updatedBy: String = ""
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isAdmin: Boolean = false,
    val isOfflinePreview: Boolean = false,
    val registeredAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ExamTest(
    val id: String = "",
    val title: String = "",
    val category: String = "SSC",
    val zone: String = "Daily Test",
    val subject: String = "Mixed",
    val durationMinutes: Int = 20,
    val totalMarks: Double = 20.0,
    val negativeMarksPerWrong: Double = 0.5,
    val questionIds: List<String> = emptyList(),
    val published: Boolean = true,
    val scheduledDateMillis: Long = System.currentTimeMillis(),
    val isStarterLocal: Boolean = false
)

@JsonClass(generateAdapter = true)
data class QuestionItem(
    val id: String = "",
    val questionHi: String = "",
    val questionEn: String = "",
    val optAHi: String = "",
    val optAEn: String = "",
    val optBHi: String = "",
    val optBEn: String = "",
    val optCHi: String = "",
    val optCEn: String = "",
    val optDHi: String = "",
    val optDEn: String = "",
    val correctAnswer: String = "A",
    val explanationHi: String = "",
    val explanationEn: String = "",
    val trickHi: String = "",
    val trickEn: String = "",
    val subject: String = "General Knowledge",
    val chapter: String = "Core Concepts",
    val difficulty: String = "Medium",
    val marks: Double = 2.0,
    val negativeMarks: Double = 0.5
) {
    fun questionText(lang: ExamLanguage): String =
        if (lang == ExamLanguage.HINDI && questionHi.isNotBlank()) questionHi else questionEn.ifBlank { questionHi }

    fun options(lang: ExamLanguage): List<Pair<String, String>> = listOf(
        "A" to (if (lang == ExamLanguage.HINDI && optAHi.isNotBlank()) optAHi else optAEn.ifBlank { optAHi }),
        "B" to (if (lang == ExamLanguage.HINDI && optBHi.isNotBlank()) optBHi else optBEn.ifBlank { optBHi }),
        "C" to (if (lang == ExamLanguage.HINDI && optCHi.isNotBlank()) optCHi else optCEn.ifBlank { optCHi }),
        "D" to (if (lang == ExamLanguage.HINDI && optDHi.isNotBlank()) optDHi else optDEn.ifBlank { optDHi })
    )

    fun explanation(lang: ExamLanguage): String =
        if (lang == ExamLanguage.HINDI && explanationHi.isNotBlank()) explanationHi else explanationEn.ifBlank { explanationHi }

    fun trick(lang: ExamLanguage): String =
        if (lang == ExamLanguage.HINDI && trickHi.isNotBlank()) trickHi else trickEn.ifBlank { trickHi }
}

@JsonClass(generateAdapter = true)
data class TopicPerformance(
    val topic: String = "",
    val correct: Int = 0,
    val wrong: Int = 0,
    val unattempted: Int = 0,
    val accuracyPercent: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class ExamAttempt(
    val id: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val totalQuestions: Int = 0,
    val attemptedCount: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val unattemptedCount: Int = 0,
    val negativeMarksTotal: Double = 0.0,
    val obtainedMarks: Double = 0.0,
    val totalMarks: Double = 0.0,
    val percentage: Double = 0.0,
    val rank: Int? = null,
    val percentile: Double? = null,
    val totalCandidates: Int? = null,
    val answers: Map<String, String> = emptyMap(),
    val subjectStats: List<TopicPerformance> = emptyList(),
    val chapterStats: List<TopicPerformance> = emptyList(),
    val submittedAtMillis: Long = System.currentTimeMillis(),
    val timeTakenSeconds: Long = 0L,
    val isServerRanked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class NotificationItem(
    val id: String = "",
    val message: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val author: String = "Admin"
)

data class CsvValidationError(
    val rowNumber: Int,
    val message: String
)

data class CsvImportReport(
    val validQuestions: List<QuestionItem>,
    val duplicateCount: Int,
    val errors: List<CsvValidationError>
)

data class CbtSessionState(
    val test: ExamTest,
    val questions: List<QuestionItem>,
    val currentIndex: Int = 0,
    val answers: Map<String, String> = emptyMap(),
    val markedForReview: Set<String> = emptySet(),
    val visitedIds: Set<String> = emptySet(),
    val remainingSeconds: Long = 0L,
    val totalSeconds: Long = 0L,
    val selectedSubjectFilter: String = "All",
    val language: ExamLanguage = ExamLanguage.ENGLISH,
    val autoSavedAtMillis: Long = 0L
)
