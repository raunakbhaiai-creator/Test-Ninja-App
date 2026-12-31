package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.ui.screens.AdminStudioScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CbtExamScreen
import com.example.ui.screens.PostLoginFlashScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.NinjaAccentPreset
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TestNinjaTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            // Theme is strictly controlled by Admin Panel and synced to ALL students
            val activeAccent = NinjaAccentPreset.fromId(state.appSettings.themePresetId)

            TestNinjaTheme(accentPreset = activeAccent) {
                TestNinjaRootApp(state = state, viewModel = viewModel, activeAccent = activeAccent)
            }
        }
    }
}

@Composable
private fun TestNinjaRootApp(
    state: com.example.ui.state.MainUiState,
    viewModel: MainViewModel,
    activeAccent: NinjaAccentPreset
) {
    when {
        state.showPostLoginFlash -> {
            PostLoginFlashScreen()
        }
        state.currentScreen == AppScreen.AUTH -> {
            AuthScreen(
                state = state,
                onLoginStudent = viewModel::loginStudent,
                onRegisterStudent = viewModel::registerStudent,
                onForgotPassword = viewModel::sendPasswordReset,
                onLoginAdmin = viewModel::loginAdmin,
                onEnterPreview = viewModel::enterOfflinePreview
            )
        }
        state.currentScreen == AppScreen.CBT_EXAM && state.cbtSession != null -> {
            CbtExamScreen(
                session = state.cbtSession,
                onToggleLanguage = viewModel::toggleLanguage,
                onSelectAnswer = viewModel::selectAnswer,
                onClearResponse = viewModel::clearResponse,
                onToggleMarkReview = viewModel::toggleMarkForReview,
                onSaveAndNext = viewModel::saveAndNext,
                onPrevious = viewModel::previousQuestion,
                onJumpToQuestion = viewModel::jumpToQuestion,
                onFilterSubject = viewModel::filterCbtSubject,
                onSubmitExam = { viewModel.submitCurrentExam(autoSubmitted = false) },
                onExitToDashboard = { viewModel.navigateTo(AppScreen.DASHBOARD) }
            )
        }
        state.currentScreen == AppScreen.ADMIN_STUDIO -> {
            AdminStudioScreen(
                state = state,
                onBackToStudentView = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                onLogout = viewModel::logout,
                onUpdateGlobalTheme = viewModel::adminUpdateGlobalTheme,
                onUpdateCountdownAndBanner = viewModel::adminUpdateCountdownAndBanner,
                onSaveTest = viewModel::adminSaveTest,
                onToggleTestPublished = viewModel::adminToggleTestPublished,
                onDeleteTest = viewModel::adminDeleteTest,
                onSaveQuestion = viewModel::adminSaveQuestion,
                onDeleteQuestion = viewModel::adminDeleteQuestion,
                onPreviewCsv = viewModel::adminPreviewCsv,
                onCommitCsvImport = viewModel::adminCommitCsvImport
            )
        }
        else -> {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = ObsidianVoid,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NavigationBar(containerColor = CarbonSurface) {
                        val items = listOf(
                            Triple(AppScreen.DASHBOARD, "Home", Pair(Icons.Rounded.Home, Icons.Outlined.Home)),
                            Triple(AppScreen.RESULT, "Results", Pair(Icons.Rounded.Assessment, Icons.Outlined.Assessment)),
                            Triple(AppScreen.PROFILE, "Profile", Pair(Icons.Rounded.Person, Icons.Outlined.Person))
                        )
                        items.forEach { (screen, label, icons) ->
                            val selected = state.currentScreen == screen
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (screen == AppScreen.RESULT && state.latestResult == null && state.attempts.isNotEmpty()) {
                                        viewModel.openAttemptResult(state.attempts.first())
                                    } else {
                                        viewModel.navigateTo(screen)
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.first else icons.second,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = TextOnGold,
                                    selectedTextColor = activeAccent.primary,
                                    indicatorColor = activeAccent.primary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_${label.lowercase()}")
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (state.currentScreen) {
                        AppScreen.RESULT -> {
                            val result = state.latestResult ?: state.attempts.firstOrNull()
                            if (result != null) {
                                ResultScreen(
                                    attempt = result,
                                    allQuestions = state.questions,
                                    language = state.language,
                                    studentName = state.user?.name.orEmpty(),
                                    onToggleLanguage = viewModel::toggleLanguage,
                                    onBackToDashboard = { viewModel.navigateTo(AppScreen.DASHBOARD) }
                                )
                            } else {
                                StudentDashboardScreen(
                                    state = state,
                                    onSelectCategory = viewModel::selectCategory,
                                    onSelectZone = viewModel::selectZone,
                                    onStartTest = viewModel::startTest,
                                    onRefresh = { viewModel.syncGlobalSettingsAndContent(silent = false) },
                                    onOpenAdminStudio = { viewModel.navigateTo(AppScreen.ADMIN_STUDIO) }
                                )
                            }
                        }
                        AppScreen.PROFILE -> {
                            ProfileScreen(
                                state = state,
                                onUpdatePhoto = viewModel::updateProfilePhoto,
                                onOpenAttempt = viewModel::openAttemptResult,
                                onLogout = viewModel::logout
                            )
                        }
                        else -> {
                            StudentDashboardScreen(
                                state = state,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectZone = viewModel::selectZone,
                                onStartTest = viewModel::startTest,
                                onRefresh = { viewModel.syncGlobalSettingsAndContent(silent = false) },
                                onOpenAdminStudio = { viewModel.navigateTo(AppScreen.ADMIN_STUDIO) }
                            )
                        }
                    }
                }
            }
        }
    }
}
