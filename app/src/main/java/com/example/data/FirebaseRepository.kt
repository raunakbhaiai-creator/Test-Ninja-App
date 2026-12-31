package com.example.data

import android.util.Base64
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

data class AuthSession(
    val user: UserProfile,
    val idToken: String,
    val refreshToken: String
)

class FirebaseRepository {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val authApi: FirebaseAuthApi = Retrofit.Builder()
        .baseUrl(FirebaseConfig.AUTH_BASE_URL)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(FirebaseAuthApi::class.java)

    private val rtdbApi: FirebaseRtdbApi = Retrofit.Builder()
        .baseUrl(FirebaseConfig.DATABASE_URL)
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(FirebaseRtdbApi::class.java)

    fun extractReadableError(t: Throwable): String {
        if (t is HttpException) {
            val raw = runCatching { t.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val code = runCatching {
                JSONObject(raw).optJSONObject("error")?.optString("message").orEmpty()
            }.getOrDefault("")
            return when {
                code.contains("INVALID_LOGIN_CREDENTIALS") ||
                    code.contains("INVALID_PASSWORD") ||
                    code.contains("EMAIL_NOT_FOUND") -> "Invalid email or password."
                code.contains("EMAIL_EXISTS") -> "An account with this email already exists."
                code.contains("WEAK_PASSWORD") -> "Password must be at least 6 characters."
                code.contains("INVALID_EMAIL") -> "Please enter a valid email address."
                code.contains("TOO_MANY_ATTEMPTS") -> "Too many attempts. Please wait and try again."
                t.code() == 401 || t.code() == 403 -> "Permission denied by Firebase security rules."
                else -> "Firebase request failed (${t.code()})."
            }
        }
        return t.message?.takeIf { it.isNotBlank() } ?: "Unable to connect right now."
    }

    private fun verifyAdminClaim(idToken: String, uid: String): Boolean {
        val claimFromJwt = runCatching {
            val parts = idToken.split(".")
            if (parts.size < 2) return@runCatching false
            val decoded = String(Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
            val json = JSONObject(decoded)
            json.optBoolean("admin", false)
        }.getOrDefault(false)
        return claimFromJwt || uid == FirebaseConfig.AUTHORIZED_ADMIN_UID
    }

    suspend fun signInStudent(email: String, password: String): Result<AuthSession> = runCatching {
        check(FirebaseConfig.isConfigured) {
            "FIREBASE_API_KEY is not set in AI Studio Secrets. Use Offline Preview or add your key."
        }
        val response = authApi.signIn(
            apiKey = FirebaseConfig.apiKey,
            request = AuthRequest(email = email.trim(), password = password)
        )
        val isAdmin = verifyAdminClaim(response.idToken, response.localId)
        val profile = runCatching {
            rtdbApi.getStudentProfile(response.localId, response.idToken)
        }.getOrNull() ?: UserProfile(
            uid = response.localId,
            name = response.displayName?.takeIf { it.isNotBlank() }
                ?: response.email.substringBefore("@").replaceFirstChar { it.uppercase() },
            email = response.email,
            isAdmin = isAdmin
        )
        val merged = profile.copy(isAdmin = isAdmin, email = response.email, uid = response.localId)
        AuthSession(user = merged, idToken = response.idToken, refreshToken = response.refreshToken)
    }

    suspend fun signInAdmin(email: String, password: String): Result<AuthSession> = runCatching {
        val session = signInStudent(email, password).getOrThrow()
        // Confirm server-side customAttributes via accounts:lookup as well
        val lookup = runCatching {
            authApi.lookupUser(FirebaseConfig.apiKey, TokenLookupRequest(session.idToken))
        }.getOrNull()
        val serverAttrAdmin = lookup?.users?.firstOrNull()?.customAttributes?.let { attrs ->
            runCatching { JSONObject(attrs).optBoolean("admin", false) }.getOrDefault(false)
        } ?: false
        val authorized = session.user.isAdmin || serverAttrAdmin
        check(authorized) {
            "Access Denied: This account does not have authorized Admin privileges."
        }
        session.copy(user = session.user.copy(isAdmin = true))
    }

    suspend fun registerStudent(name: String, email: String, password: String): Result<AuthSession> = runCatching {
        check(FirebaseConfig.isConfigured) {
            "FIREBASE_API_KEY is not set in AI Studio Secrets. Use Offline Preview or add your key."
        }
        val response = authApi.signUp(
            apiKey = FirebaseConfig.apiKey,
            request = AuthRequest(email = email.trim(), password = password)
        )
        runCatching {
            authApi.updateProfile(
                apiKey = FirebaseConfig.apiKey,
                request = UpdateProfileRequest(idToken = response.idToken, displayName = name.trim())
            )
        }
        val profile = UserProfile(
            uid = response.localId,
            name = name.trim(),
            email = response.email,
            isAdmin = false,
            registeredAtMillis = System.currentTimeMillis()
        )
        runCatching { rtdbApi.saveStudentProfile(response.localId, profile, response.idToken) }
        AuthSession(user = profile, idToken = response.idToken, refreshToken = response.refreshToken)
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        check(FirebaseConfig.isConfigured) {
            "FIREBASE_API_KEY is not set in AI Studio Secrets."
        }
        authApi.sendPasswordReset(
            apiKey = FirebaseConfig.apiKey,
            request = PasswordResetRequest(email = email.trim())
        )
    }

    suspend fun fetchAppSettings(idToken: String?): Result<AppSettings?> = runCatching {
        rtdbApi.getAppSettings(idToken?.takeIf { it.isNotBlank() })
    }

    suspend fun saveAppSettings(settings: AppSettings, idToken: String): Result<AppSettings> = runCatching {
        rtdbApi.saveAppSettings(settings, idToken)
    }

    suspend fun fetchNotifications(idToken: String?): Result<List<NotificationItem>> = runCatching {
        val map = rtdbApi.getNotifications(idToken?.takeIf { it.isNotBlank() }).orEmpty()
        map.entries.map { (key, value) -> value.copy(id = value.id.ifBlank { key }) }
            .sortedByDescending { it.createdAtMillis }
    }

    suspend fun saveNotification(item: NotificationItem, idToken: String): Result<NotificationItem> = runCatching {
        rtdbApi.saveNotification(item.id, item, idToken)
    }

    suspend fun deleteNotification(id: String, idToken: String): Result<Unit> = runCatching {
        rtdbApi.deleteNotification(id, idToken)
    }

    suspend fun fetchTests(idToken: String?): Result<List<ExamTest>> = runCatching {
        val map = rtdbApi.getTests(idToken?.takeIf { it.isNotBlank() }).orEmpty()
        map.entries.map { (key, value) -> value.copy(id = value.id.ifBlank { key }) }
            .sortedByDescending { it.scheduledDateMillis }
    }

    suspend fun saveTest(test: ExamTest, idToken: String): Result<ExamTest> = runCatching {
        rtdbApi.saveTest(test.id, test, idToken)
    }

    suspend fun deleteTest(id: String, idToken: String): Result<Unit> = runCatching {
        rtdbApi.deleteTest(id, idToken)
    }

    suspend fun fetchQuestions(idToken: String?): Result<List<QuestionItem>> = runCatching {
        val map = rtdbApi.getQuestions(idToken?.takeIf { it.isNotBlank() }).orEmpty()
        map.entries.map { (key, value) -> value.copy(id = value.id.ifBlank { key }) }
    }

    suspend fun saveQuestion(question: QuestionItem, idToken: String): Result<QuestionItem> = runCatching {
        rtdbApi.saveQuestion(question.id, question, idToken)
    }

    suspend fun batchSaveQuestions(questions: List<QuestionItem>, idToken: String): Result<Unit> = runCatching {
        val payload = questions.associateBy { it.id }
        if (payload.isNotEmpty()) {
            rtdbApi.batchSaveQuestions(payload, idToken)
        }
    }

    suspend fun deleteQuestion(id: String, idToken: String): Result<Unit> = runCatching {
        rtdbApi.deleteQuestion(id, idToken)
    }

    suspend fun saveStudentProfile(profile: UserProfile, idToken: String): Result<UserProfile> = runCatching {
        rtdbApi.saveStudentProfile(profile.uid, profile, idToken)
    }

    suspend fun fetchStudentResults(uid: String, idToken: String): Result<List<ExamAttempt>> = runCatching {
        val map = rtdbApi.getStudentResults(uid, idToken).orEmpty()
        map.values.sortedByDescending { it.submittedAtMillis }
    }

    suspend fun submitResultAndComputeRank(
        attempt: ExamAttempt,
        idToken: String
    ): Result<ExamAttempt> = runCatching {
        rtdbApi.submitLeaderboardScore(
            testId = attempt.testId,
            uid = attempt.studentUid,
            score = attempt.obtainedMarks,
            idToken = idToken
        )
        val board = rtdbApi.getTestLeaderboard(attempt.testId, idToken).orEmpty()
        val rankedAttempt = if (board.isNotEmpty()) {
            val total = board.size
            val higherCount = board.values.count { it > attempt.obtainedMarks }
            val rank = higherCount + 1
            val belowOrEqual = board.values.count { it <= attempt.obtainedMarks }
            val percentile = (belowOrEqual.toDouble() / total.toDouble()) * 100.0
            attempt.copy(
                rank = rank,
                percentile = percentile,
                totalCandidates = total,
                isServerRanked = true
            )
        } else {
            attempt
        }
        rtdbApi.saveResult(
            uid = attempt.studentUid,
            attemptId = attempt.id,
            attempt = rankedAttempt,
            idToken = idToken
        )
        rankedAttempt
    }

    suspend fun fetchAllStudents(idToken: String): Result<List<UserProfile>> = runCatching {
        val raw = rtdbApi.getAllStudents(idToken).orEmpty()
        raw.entries.mapNotNull { (uid, entry) ->
            val profileMap = entry["profile"] as? Map<*, *> ?: return@mapNotNull null
            UserProfile(
                uid = uid,
                name = profileMap["name"]?.toString().orEmpty(),
                email = profileMap["email"]?.toString().orEmpty(),
                photoUrl = profileMap["photoUrl"]?.toString().orEmpty(),
                isAdmin = profileMap["isAdmin"] == true,
                registeredAtMillis = (profileMap["registeredAtMillis"] as? Number)?.toLong() ?: 0L
            )
        }
    }
}
