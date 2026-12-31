package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.TestNinjaApp
import com.example.data.AppScreen
import com.example.data.AppSettings
import com.example.data.AttemptHistoryEntity
import com.example.data.CbtSessionState
import com.example.data.CsvHelper
import com.example.data.CsvImportReport
import com.example.data.ExamAttempt
import com.example.data.ExamDraftEntity
import com.example.data.ExamLanguage
import com.example.data.ExamTest
import com.example.data.FirebaseConfig
import com.example.data.NotificationItem
import com.example.data.QuestionItem
import com.example.data.StarterContent
import com.example.data.TopicPerformance
import com.example.data.UserProfile
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.AUTH,
    val showPostLoginFlash: Boolean = false,
    val pendingDestinationAfterFlash: AppScreen = AppScreen.DASHBOARD,
    val isLoading: Boolean = false,
    val bannerMessage: String? = null,
    val errorMessage: String? = null,
    val user: UserProfile? = null,
    val idToken: String = "",
    val appSettings: AppSettings = AppSettings(),
    val language: ExamLanguage = ExamLanguage.ENGLISH,
    val selectedCategory: String = "All",
    val selectedZone: String = "All",
    val notifications: List<NotificationItem> = emptyList(),
    val tests: List<ExamTest> = StarterContent.starterTests,
    val questions: List<QuestionItem> = StarterContent.starterQuestions,
    val attempts: List<ExamAttempt> = emptyList(),
    val students: List<UserProfile> = emptyList(),
    val cbtSession: CbtSessionState? = null,
    val latestResult: ExamAttempt? = null,
    val lastCsvReport: CsvImportReport? = null,
    val isLiveFirebaseSynced: Boolean = false,
    val rememberedEmail: String = ""
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as TestNinjaApp
    private val repo = app.firebaseRepository
    private val prefs = app.localPrefs
    private val dao = app.database.dao()
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val attemptAdapter = moshi.adapter(ExamAttempt::class.java)
    private val mapAdapter = moshi.adapter<Map<String, String>>(
        Types.newParameterizedType(Map::class.java, String::class.java, String::class.java)
    )
    private val setAdapter = moshi.adapter<Set<String>>(
        Types.newParameterizedType(Set::class.java, String::class.java)
    )

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            val cachedSettings = prefs.appSettingsFlow.first()
            val cachedLang = prefs.languageFlow.first()
            val lastEmail = prefs.lastEmailFlow.first()
            val photoUri = prefs.localPhotoUriFlow.first()
            _uiState.update {
                it.copy(
                    appSettings = cachedSettings,
                    language = cachedLang,
                    rememberedEmail = lastEmail,
                    user = it.user?.copy(photoUrl = it.user.photoUrl.ifBlank { photoUri })
                )
            }
            // Attempt public read of theme/countdown/notifications from Firebase RTDB immediately
            syncGlobalSettingsAndContent(silent = true)
        }

        viewModelScope.launch {
            dao.observeAttempts().collect { entities ->
                val localAttempts = entities.mapNotNull { e ->
                    runCatching { attemptAdapter.fromJson(e.payloadJson) }.getOrNull()
                }
                if (localAttempts.isNotEmpty() && _uiState.value.user?.isOfflinePreview != false) {
                    _uiState.update { it.copy(attempts = localAttempts) }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(bannerMessage = null, errorMessage = null) }
    }

    fun navigateTo(screen: AppScreen) {
        if (screen == AppScreen.ADMIN_STUDIO && _uiState.value.user?.isAdmin != true) {
            _uiState.update { it.copy(errorMessage = "Admin access requires verified Firebase Admin login.") }
            return
        }
        _uiState.update { it.copy(currentScreen = screen, errorMessage = null) }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun selectZone(zone: String) {
        _uiState.update { it.copy(selectedZone = zone) }
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == ExamLanguage.ENGLISH) ExamLanguage.HINDI else ExamLanguage.ENGLISH
        _uiState.update { state ->
            state.copy(
                language = next,
                cbtSession = state.cbtSession?.copy(language = next)
            )
        }
        viewModelScope.launch { prefs.saveLanguage(next) }
    }

    private fun triggerPostLoginFlash(destination: AppScreen) {
        _uiState.update {
            it.copy(
                showPostLoginFlash = true,
                pendingDestinationAfterFlash = destination,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            delay(1500L)
            _uiState.update {
                it.copy(
                    showPostLoginFlash = false,
                    currentScreen = destination
                )
            }
        }
    }

    fun loginStudent(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter both email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.signInStudent(email, password).fold(
                onSuccess = { session ->
                    prefs.saveLastEmail(email.trim())
                    val localPhoto = prefs.localPhotoUriFlow.first()
                    val mergedUser = session.user.copy(photoUrl = session.user.photoUrl.ifBlank { localPhoto })
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = mergedUser,
                            idToken = session.idToken,
                            bannerMessage = "Signed in as ${mergedUser.name}"
                        )
                    }
                    syncGlobalSettingsAndContent(silent = true)
                    loadStudentResults()
                    triggerPostLoginFlash(AppScreen.DASHBOARD)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }

    fun registerStudent(name: String, email: String, password: String) {
        if (name.isBlank() || email.isBlank() || password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Enter name, valid email, and password (6+ chars).") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.registerStudent(name, email, password).fold(
                onSuccess = { session ->
                    prefs.saveLastEmail(email.trim())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = session.user,
                            idToken = session.idToken,
                            bannerMessage = "Registration complete! Welcome ${session.user.name}"
                        )
                    }
                    syncGlobalSettingsAndContent(silent = true)
                    triggerPostLoginFlash(AppScreen.DASHBOARD)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }

    fun sendPasswordReset(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter your email to receive a reset link.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.sendPasswordReset(email).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, bannerMessage = "Password reset link sent to $email")
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }

    fun loginAdmin(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter authorized Admin email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repo.signInAdmin(email, password).fold(
                onSuccess = { session ->
                    prefs.saveLastEmail(email.trim())
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            user = session.user,
                            idToken = session.idToken,
                            bannerMessage = "Admin Studio verified via Firebase Auth."
                        )
                    }
                    syncGlobalSettingsAndContent(silent = true)
                    loadAdminDirectory()
                    triggerPostLoginFlash(AppScreen.ADMIN_STUDIO)
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }

    fun enterOfflinePreview(studentName: String) {
        viewModelScope.launch {
            val photoUri = prefs.localPhotoUriFlow.first()
            val cleanName = studentName.trim().ifBlank { "Champion Student" }
            val user = UserProfile(
                uid = "offline_preview",
                name = cleanName,
                email = "offline-preview@local",
                photoUrl = photoUri,
                isAdmin = false,
                isOfflinePreview = true
            )
            _uiState.update {
                it.copy(
                    user = user,
                    idToken = "",
                    bannerMessage = "Offline Preview Mode — add FIREBASE_API_KEY in Secrets for live sync."
                )
            }
            triggerPostLoginFlash(AppScreen.DASHBOARD)
        }
    }

    fun updateProfilePhoto(uriString: String) {
        viewModelScope.launch {
            prefs.saveLocalPhotoUri(uriString)
            val current = _uiState.value.user ?: return@launch
            val updated = current.copy(photoUrl = uriString)
            _uiState.update { it.copy(user = updated, bannerMessage = "Profile photo updated.") }
            val token = _uiState.value.idToken
            if (token.isNotBlank() && !current.isOfflinePreview) {
                repo.saveStudentProfile(updated, token)
            }
        }
    }

    fun logout() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.AUTH,
                showPostLoginFlash = false,
                user = null,
                idToken = "",
                cbtSession = null,
                bannerMessage = "Logged out securely."
            )
        }
    }

    fun syncGlobalSettingsAndContent(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _uiState.update { it.copy(isLoading = true) }
            val token = _uiState.value.idToken.takeIf { it.isNotBlank() }
            var anyLive = false

            repo.fetchAppSettings(token).onSuccess { settings ->
                if (settings != null) {
                    anyLive = true
                    prefs.saveAppSettings(settings)
                    _uiState.update { it.copy(appSettings = settings) }
                }
            }

            repo.fetchNotifications(token).onSuccess { list ->
                if (list.isNotEmpty()) {
                    anyLive = true
                    _uiState.update { it.copy(notifications = list) }
                }
            }

            repo.fetchQuestions(token).onSuccess { remoteQ ->
                if (remoteQ.isNotEmpty()) {
                    anyLive = true
                    _uiState.update { it.copy(questions = remoteQ) }
                }
            }

            repo.fetchTests(token).onSuccess { remoteTests ->
                if (remoteTests.isNotEmpty()) {
                    anyLive = true
                    _uiState.update { it.copy(tests = remoteTests) }
                }
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isLiveFirebaseSynced = anyLive,
                    bannerMessage = if (!silent) {
                        if (anyLive) "Synced with Firebase Realtime Database." else "Showing local starter content (Firebase unreachable)."
                    } else it.bannerMessage
                )
            }
        }
    }

    private fun loadStudentResults() {
        val state = _uiState.value
        val uid = state.user?.uid ?: return
        if (state.idToken.isBlank() || state.user.isOfflinePreview) return
        viewModelScope.launch {
            repo.fetchStudentResults(uid, state.idToken).onSuccess { list ->
                _uiState.update { it.copy(attempts = list) }
            }
        }
    }

    private fun loadAdminDirectory() {
        val token = _uiState.value.idToken
        if (token.isBlank()) return
        viewModelScope.launch {
            repo.fetchAllStudents(token).onSuccess { students ->
                _uiState.update { it.copy(students = students) }
            }
        }
    }

    // --- CBT EXAM ENGINE ---
    fun startTest(test: ExamTest) {
        viewModelScope.launch {
            val allQ = _uiState.value.questions
            val matched = if (test.questionIds.isNotEmpty()) {
                val byId = allQ.associateBy { it.id }
                test.questionIds.mapNotNull { byId[it] }
            } else {
                emptyList()
            }
            val finalQuestions = (if (matched.isNotEmpty()) matched else allQ.take(10)).shuffled()
            if (finalQuestions.isEmpty()) {
                _uiState.update { it.copy(errorMessage = "No questions available for this test.") }
                return@launch
            }

            val draft = dao.getDraft(test.id)
            val totalSeconds = (test.durationMinutes.coerceAtLeast(1) * 60L)
            val restoredAnswers = draft?.let { runCatching { mapAdapter.fromJson(it.answersJson) }.getOrNull() }.orEmpty()
            val restoredMarked = draft?.let { runCatching { setAdapter.fromJson(it.markedJson) }.getOrNull() }.orEmpty()
            val restoredVisited = draft?.let { runCatching { setAdapter.fromJson(it.visitedJson) }.getOrNull() }
                ?.toMutableSet() ?: mutableSetOf(finalQuestions.first().id)
            if (restoredVisited.isEmpty()) restoredVisited.add(finalQuestions.first().id)
            val remaining = draft?.remainingSeconds?.takeIf { it in 1..totalSeconds } ?: totalSeconds

            val session = CbtSessionState(
                test = test,
                questions = finalQuestions,
                currentIndex = draft?.currentIndex?.coerceIn(0, finalQuestions.lastIndex) ?: 0,
                answers = restoredAnswers,
                markedForReview = restoredMarked,
                visitedIds = restoredVisited,
                remainingSeconds = remaining,
                totalSeconds = totalSeconds,
                language = _uiState.value.language,
                autoSavedAtMillis = System.currentTimeMillis()
            )
            _uiState.update {
                it.copy(
                    cbtSession = session,
                    currentScreen = AppScreen.CBT_EXAM,
                    errorMessage = null
                )
            }
            startExamTimer()
        }
    }

    private fun startExamTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val session = _uiState.value.cbtSession ?: break
                if (_uiState.value.currentScreen != AppScreen.CBT_EXAM) break
                val nextSec = (session.remainingSeconds - 1L).coerceAtLeast(0L)
                _uiState.update { it.copy(cbtSession = session.copy(remainingSeconds = nextSec)) }
                if (nextSec % 10L == 0L) autoSaveDraft()
                if (nextSec == 0L) {
                    submitCurrentExam(autoSubmitted = true)
                    break
                }
            }
        }
    }

    fun selectAnswer(questionId: String, optionKey: String) {
        val session = _uiState.value.cbtSession ?: return
        val nextAnswers = session.answers.toMutableMap().apply { put(questionId, optionKey) }
        val nextVisited = session.visitedIds + questionId
        _uiState.update {
            it.copy(cbtSession = session.copy(answers = nextAnswers, visitedIds = nextVisited))
        }
        autoSaveDraft()
    }

    fun clearResponse(questionId: String) {
        val session = _uiState.value.cbtSession ?: return
        val nextAnswers = session.answers.toMutableMap().apply { remove(questionId) }
        _uiState.update { it.copy(cbtSession = session.copy(answers = nextAnswers)) }
        autoSaveDraft()
    }

    fun toggleMarkForReview(questionId: String) {
        val session = _uiState.value.cbtSession ?: return
        val nextMarked = session.markedForReview.toMutableSet().apply {
            if (!add(questionId)) remove(questionId)
        }
        _uiState.update {
            it.copy(
                cbtSession = session.copy(
                    markedForReview = nextMarked,
                    visitedIds = session.visitedIds + questionId
                )
            )
        }
        autoSaveDraft()
    }

    fun jumpToQuestion(index: Int) {
        val session = _uiState.value.cbtSession ?: return
        val safe = index.coerceIn(0, session.questions.lastIndex)
        val qId = session.questions[safe].id
        _uiState.update {
            it.copy(cbtSession = session.copy(currentIndex = safe, visitedIds = session.visitedIds + qId))
        }
    }

    fun saveAndNext() {
        val session = _uiState.value.cbtSession ?: return
        autoSaveDraft()
        if (session.currentIndex < session.questions.lastIndex) {
            jumpToQuestion(session.currentIndex + 1)
        }
    }

    fun previousQuestion() {
        val session = _uiState.value.cbtSession ?: return
        if (session.currentIndex > 0) jumpToQuestion(session.currentIndex - 1)
    }

    fun filterCbtSubject(subject: String) {
        val session = _uiState.value.cbtSession ?: return
        val firstMatch = if (subject == "All") 0 else session.questions.indexOfFirst { it.subject == subject }.takeIf { it >= 0 } ?: 0
        _uiState.update {
            it.copy(
                cbtSession = session.copy(
                    selectedSubjectFilter = subject,
                    currentIndex = firstMatch,
                    visitedIds = session.visitedIds + session.questions[firstMatch].id
                )
            )
        }
    }

    private fun autoSaveDraft() {
        val session = _uiState.value.cbtSession ?: return
        val now = System.currentTimeMillis()
        _uiState.update { it.copy(cbtSession = session.copy(autoSavedAtMillis = now)) }
        viewModelScope.launch {
            dao.saveDraft(
                ExamDraftEntity(
                    testId = session.test.id,
                    answersJson = mapAdapter.toJson(session.answers),
                    markedJson = setAdapter.toJson(session.markedForReview),
                    visitedJson = setAdapter.toJson(session.visitedIds),
                    currentIndex = session.currentIndex,
                    remainingSeconds = session.remainingSeconds,
                    savedAtMillis = now
                )
            )
        }
    }

    fun submitCurrentExam(autoSubmitted: Boolean = false) {
        val session = _uiState.value.cbtSession ?: return
        timerJob?.cancel()
        val user = _uiState.value.user ?: UserProfile(uid = "offline_preview", name = "Student", isOfflinePreview = true)

        var correct = 0
        var wrong = 0
        var unattempted = 0
        var totalMarks = 0.0
        var obtained = 0.0
        var negativeTotal = 0.0

        val bySubject = mutableMapOf<String, Triple<Int, Int, Int>>()
        val byChapter = mutableMapOf<String, Triple<Int, Int, Int>>()

        for (q in session.questions) {
            totalMarks += q.marks
            val picked = session.answers[q.id]
            val subjCur = bySubject[q.subject] ?: Triple(0, 0, 0)
            val chapCur = byChapter[q.chapter] ?: Triple(0, 0, 0)
            when {
                picked.isNullOrBlank() -> {
                    unattempted++
                    bySubject[q.subject] = subjCur.copy(third = subjCur.third + 1)
                    byChapter[q.chapter] = chapCur.copy(third = chapCur.third + 1)
                }
                picked.equals(q.correctAnswer, ignoreCase = true) -> {
                    correct++
                    obtained += q.marks
                    bySubject[q.subject] = subjCur.copy(first = subjCur.first + 1)
                    byChapter[q.chapter] = chapCur.copy(first = chapCur.first + 1)
                }
                else -> {
                    wrong++
                    val neg = if (q.negativeMarks > 0) q.negativeMarks else session.test.negativeMarksPerWrong
                    negativeTotal += neg
                    obtained -= neg
                    bySubject[q.subject] = subjCur.copy(second = subjCur.second + 1)
                    byChapter[q.chapter] = chapCur.copy(second = chapCur.second + 1)
                }
            }
        }

        val percentage = if (totalMarks > 0) ((obtained / totalMarks) * 100.0).coerceIn(0.0, 100.0) else 0.0
        val subjectStats = bySubject.map { (k, v) ->
            val att = v.first + v.second
            TopicPerformance(k, v.first, v.second, v.third, if (att > 0) (v.first * 100.0) / att else 0.0)
        }
        val chapterStats = byChapter.map { (k, v) ->
            val att = v.first + v.second
            TopicPerformance(k, v.first, v.second, v.third, if (att > 0) (v.first * 100.0) / att else 0.0)
        }

        val baseAttempt = ExamAttempt(
            id = "att_${UUID.randomUUID().toString().take(10)}",
            testId = session.test.id,
            testTitle = session.test.title,
            studentUid = user.uid,
            studentName = user.name,
            totalQuestions = session.questions.size,
            attemptedCount = correct + wrong,
            correctCount = correct,
            wrongCount = wrong,
            unattemptedCount = unattempted,
            negativeMarksTotal = negativeTotal,
            obtainedMarks = obtained,
            totalMarks = totalMarks,
            percentage = percentage,
            answers = session.answers,
            subjectStats = subjectStats,
            chapterStats = chapterStats,
            submittedAtMillis = System.currentTimeMillis(),
            timeTakenSeconds = (session.totalSeconds - session.remainingSeconds).coerceAtLeast(0L)
        )

        viewModelScope.launch {
            dao.deleteDraft(session.test.id)
            var finalAttempt = baseAttempt
            val token = _uiState.value.idToken
            if (token.isNotBlank() && !user.isOfflinePreview) {
                repo.submitResultAndComputeRank(baseAttempt, token).onSuccess { ranked ->
                    finalAttempt = ranked
                }
            }
            dao.saveAttempt(
                AttemptHistoryEntity(
                    id = finalAttempt.id,
                    testId = finalAttempt.testId,
                    testTitle = finalAttempt.testTitle,
                    studentUid = finalAttempt.studentUid,
                    studentName = finalAttempt.studentName,
                    totalQuestions = finalAttempt.totalQuestions,
                    attemptedCount = finalAttempt.attemptedCount,
                    correctCount = finalAttempt.correctCount,
                    wrongCount = finalAttempt.wrongCount,
                    unattemptedCount = finalAttempt.unattemptedCount,
                    negativeMarksTotal = finalAttempt.negativeMarksTotal,
                    obtainedMarks = finalAttempt.obtainedMarks,
                    totalMarks = finalAttempt.totalMarks,
                    percentage = finalAttempt.percentage,
                    payloadJson = attemptAdapter.toJson(finalAttempt),
                    submittedAtMillis = finalAttempt.submittedAtMillis
                )
            )
            _uiState.update { state ->
                state.copy(
                    latestResult = finalAttempt,
                    attempts = listOf(finalAttempt) + state.attempts.filterNot { it.id == finalAttempt.id },
                    currentScreen = AppScreen.RESULT,
                    bannerMessage = if (autoSubmitted) "Time up! Exam auto-submitted." else "Exam submitted successfully!"
                )
            }
        }
    }

    fun openAttemptResult(attempt: ExamAttempt) {
        _uiState.update { it.copy(latestResult = attempt, currentScreen = AppScreen.RESULT) }
    }

    // --- ADMIN STUDIO ACTIONS (Protected: require verified isAdmin == true) ---
    private fun requireAdminToken(): String? {
        val state = _uiState.value
        if (state.user?.isAdmin != true || state.idToken.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Admin authentication token required for cloud changes.") }
            return null
        }
        return state.idToken
    }

    fun adminUpdateGlobalTheme(themePresetId: String) {
        val token = requireAdminToken() ?: return
        val updated = _uiState.value.appSettings.copy(
            themePresetId = themePresetId,
            updatedBy = _uiState.value.user?.email.orEmpty()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(appSettings = updated) }
            prefs.saveAppSettings(updated)
            repo.saveAppSettings(updated, token).fold(
                onSuccess = {
                    _uiState.update { it.copy(bannerMessage = "Global theme updated for ALL students!") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }

    fun adminUpdateCountdownAndBanner(examTitle: String, daysFromNow: Int, notificationText: String) {
        val token = requireAdminToken() ?: return
        val targetEpoch = System.currentTimeMillis() + (daysFromNow.coerceAtLeast(0) * 86_400_000L)
        val updated = _uiState.value.appSettings.copy(
            examTitle = examTitle.trim().ifBlank { "Live Mock Exam" },
            examTargetEpochMillis = targetEpoch,
            notificationText = notificationText.trim(),
            updatedBy = _uiState.value.user?.email.orEmpty()
        )
        viewModelScope.launch {
            _uiState.update { it.copy(appSettings = updated) }
            prefs.saveAppSettings(updated)
            repo.saveAppSettings(updated, token).fold(
                onSuccess = {
                    if (notificationText.isNotBlank()) {
                        val notif = NotificationItem(
                            id = "n_${System.currentTimeMillis()}",
                            message = notificationText.trim(),
                            author = _uiState.value.user?.name ?: "Admin"
                        )
                        repo.saveNotification(notif, token)
                        _uiState.update { it.copy(notifications = listOf(notif) + it.notifications) }
                    }
                    _uiState.update { it.copy(bannerMessage = "Countdown & notification published to all students.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }

    fun adminSaveTest(test: ExamTest) {
        val token = requireAdminToken() ?: return
        val clean = test.copy(id = test.id.ifBlank { "t_${UUID.randomUUID().toString().take(8)}" }, isStarterLocal = false)
        viewModelScope.launch {
            repo.saveTest(clean, token).fold(
                onSuccess = { saved ->
                    _uiState.update { state ->
                        val others = state.tests.filterNot { it.id == saved.id }
                        state.copy(tests = listOf(saved) + others, bannerMessage = "Test '${saved.title}' saved.")
                    }
                },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = repo.extractReadableError(err)) } }
            )
        }
    }

    fun adminToggleTestPublished(test: ExamTest) {
        adminSaveTest(test.copy(published = !test.published))
    }

    fun adminDeleteTest(testId: String) {
        val token = requireAdminToken() ?: return
        viewModelScope.launch {
            repo.deleteTest(testId, token).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            tests = state.tests.filterNot { it.id == testId },
                            bannerMessage = "Test deleted."
                        )
                    }
                },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = repo.extractReadableError(err)) } }
            )
        }
    }

    fun adminSaveQuestion(question: QuestionItem) {
        val token = requireAdminToken() ?: return
        val clean = question.copy(id = question.id.ifBlank { "q_${UUID.randomUUID().toString().take(10)}" })
        viewModelScope.launch {
            repo.saveQuestion(clean, token).fold(
                onSuccess = { saved ->
                    _uiState.update { state ->
                        val others = state.questions.filterNot { it.id == saved.id }
                        state.copy(questions = listOf(saved) + others, bannerMessage = "Question saved to bank.")
                    }
                },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = repo.extractReadableError(err)) } }
            )
        }
    }

    fun adminDeleteQuestion(questionId: String) {
        val token = requireAdminToken() ?: return
        viewModelScope.launch {
            repo.deleteQuestion(questionId, token).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            questions = state.questions.filterNot { it.id == questionId },
                            bannerMessage = "Question deleted."
                        )
                    }
                },
                onFailure = { err -> _uiState.update { it.copy(errorMessage = repo.extractReadableError(err)) } }
            )
        }
    }

    fun adminPreviewCsv(rawCsv: String) {
        val report = CsvHelper.parseCsv(rawCsv, _uiState.value.questions)
        _uiState.update {
            it.copy(
                lastCsvReport = report,
                bannerMessage = "Preview ready: ${report.validQuestions.size} valid, ${report.duplicateCount} duplicates, ${report.errors.size} errors."
            )
        }
    }

    fun adminCommitCsvImport() {
        val token = requireAdminToken() ?: return
        val valid = _uiState.value.lastCsvReport?.validQuestions.orEmpty()
        if (valid.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "No valid questions to import.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repo.batchSaveQuestions(valid, token).fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            questions = valid + state.questions,
                            lastCsvReport = null,
                            bannerMessage = "${valid.size} questions uploaded to Firebase RTDB!"
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = repo.extractReadableError(err)) }
                }
            )
        }
    }
}
