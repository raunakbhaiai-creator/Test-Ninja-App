package com.example.data

import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AuthRequest(
    val email: String,
    val password: String,
    val returnSecureToken: Boolean = true
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    val idToken: String = "",
    val email: String = "",
    val refreshToken: String = "",
    val expiresIn: String = "3600",
    val localId: String = "",
    val displayName: String? = null
)

@JsonClass(generateAdapter = true)
data class UpdateProfileRequest(
    val idToken: String,
    val displayName: String? = null,
    val photoUrl: String? = null,
    val returnSecureToken: Boolean = true
)

@JsonClass(generateAdapter = true)
data class PasswordResetRequest(
    val requestType: String = "PASSWORD_RESET",
    val email: String
)

@JsonClass(generateAdapter = true)
data class TokenLookupRequest(
    val idToken: String
)

@JsonClass(generateAdapter = true)
data class AuthUserInfo(
    val localId: String = "",
    val email: String = "",
    val displayName: String? = null,
    val photoUrl: String? = null,
    val customAttributes: String? = null
)

@JsonClass(generateAdapter = true)
data class TokenLookupResponse(
    val users: List<AuthUserInfo> = emptyList()
)

interface FirebaseAuthApi {
    @POST("accounts:signInWithPassword")
    suspend fun signIn(
        @Query("key") apiKey: String,
        @Body request: AuthRequest
    ): AuthResponse

    @POST("accounts:signUp")
    suspend fun signUp(
        @Query("key") apiKey: String,
        @Body request: AuthRequest
    ): AuthResponse

    @POST("accounts:update")
    suspend fun updateProfile(
        @Query("key") apiKey: String,
        @Body request: UpdateProfileRequest
    ): AuthResponse

    @POST("accounts:sendOobCode")
    suspend fun sendPasswordReset(
        @Query("key") apiKey: String,
        @Body request: PasswordResetRequest
    ): Map<String, Any?>

    @POST("accounts:lookup")
    suspend fun lookupUser(
        @Query("key") apiKey: String,
        @Body request: TokenLookupRequest
    ): TokenLookupResponse
}

interface FirebaseRtdbApi {
    @GET("appSettings.json")
    suspend fun getAppSettings(
        @Query("auth") idToken: String? = null
    ): AppSettings?

    @PUT("appSettings.json")
    suspend fun saveAppSettings(
        @Body settings: AppSettings,
        @Query("auth") idToken: String
    ): AppSettings

    @GET("notifications.json")
    suspend fun getNotifications(
        @Query("auth") idToken: String? = null
    ): Map<String, NotificationItem>?

    @PUT("notifications/{id}.json")
    suspend fun saveNotification(
        @Path("id") id: String,
        @Body item: NotificationItem,
        @Query("auth") idToken: String
    ): NotificationItem

    @DELETE("notifications/{id}.json")
    suspend fun deleteNotification(
        @Path("id") id: String,
        @Query("auth") idToken: String
    )

    @GET("tests.json")
    suspend fun getTests(
        @Query("auth") idToken: String? = null
    ): Map<String, ExamTest>?

    @PUT("tests/{id}.json")
    suspend fun saveTest(
        @Path("id") id: String,
        @Body test: ExamTest,
        @Query("auth") idToken: String
    ): ExamTest

    @DELETE("tests/{id}.json")
    suspend fun deleteTest(
        @Path("id") id: String,
        @Query("auth") idToken: String
    )

    @GET("questions.json")
    suspend fun getQuestions(
        @Query("auth") idToken: String? = null
    ): Map<String, QuestionItem>?

    @PUT("questions/{id}.json")
    suspend fun saveQuestion(
        @Path("id") id: String,
        @Body question: QuestionItem,
        @Query("auth") idToken: String
    ): QuestionItem

    @PATCH("questions.json")
    suspend fun batchSaveQuestions(
        @Body questions: Map<String, QuestionItem>,
        @Query("auth") idToken: String
    ): Map<String, QuestionItem>

    @DELETE("questions/{id}.json")
    suspend fun deleteQuestion(
        @Path("id") id: String,
        @Query("auth") idToken: String
    )

    @PUT("students/{uid}/profile.json")
    suspend fun saveStudentProfile(
        @Path("uid") uid: String,
        @Body profile: UserProfile,
        @Query("auth") idToken: String
    ): UserProfile

    @GET("students/{uid}/profile.json")
    suspend fun getStudentProfile(
        @Path("uid") uid: String,
        @Query("auth") idToken: String
    ): UserProfile?

    @GET("students.json")
    suspend fun getAllStudents(
        @Query("auth") idToken: String
    ): Map<String, Map<String, Any?>>?

    @PUT("results/{uid}/{attemptId}.json")
    suspend fun saveResult(
        @Path("uid") uid: String,
        @Path("attemptId") attemptId: String,
        @Body attempt: ExamAttempt,
        @Query("auth") idToken: String
    ): ExamAttempt

    @GET("results/{uid}.json")
    suspend fun getStudentResults(
        @Path("uid") uid: String,
        @Query("auth") idToken: String
    ): Map<String, ExamAttempt>?

    @GET("testLeaderboard/{testId}.json")
    suspend fun getTestLeaderboard(
        @Path("testId") testId: String,
        @Query("auth") idToken: String? = null
    ): Map<String, Double>?

    @PUT("testLeaderboard/{testId}/{uid}.json")
    suspend fun submitLeaderboardScore(
        @Path("testId") testId: String,
        @Path("uid") uid: String,
        @Body score: Double,
        @Query("auth") idToken: String
    ): Double
}
