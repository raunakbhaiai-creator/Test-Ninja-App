package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ExamTest
import com.example.data.QuestionItem
import com.example.ui.components.MetricTile
import com.example.ui.components.NeonMessageBanner
import com.example.ui.state.MainUiState
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.NinjaAccentPreset
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AdminStudioScreen(
    state: MainUiState,
    onBackToStudentView: () -> Unit,
    onLogout: () -> Unit,
    onUpdateGlobalTheme: (String) -> Unit,
    onUpdateCountdownAndBanner: (String, Int, String) -> Unit,
    onSaveTest: (ExamTest) -> Unit,
    onToggleTestPublished: (ExamTest) -> Unit,
    onDeleteTest: (String) -> Unit,
    onSaveQuestion: (QuestionItem) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onPreviewCsv: (String) -> Unit,
    onCommitCsvImport: () -> Unit
) {
    BackHandler { onBackToStudentView() }
    val accent = LocalNinjaAccent.current

    // Strict defense-in-depth UI gate (real authorization is also enforced in Firebase RTDB Rules + Admin JWT Claim)
    if (state.user?.isAdmin != true) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianVoid)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = CrimsonNeon, modifier = Modifier.size(48.dp))
                Text("Admin Access Denied", style = MaterialTheme.typography.headlineSmall, color = CrimsonNeon)
                Text("Sign in with the authorized Firebase Admin account to unlock Admin Studio.", color = TextSecondary)
                Button(onClick = onLogout) { Text("Back to Login") }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Overview", "Theme & Live", "Tests", "Questions", "CSV Bulk", "Students")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Surface(color = CarbonSurface, border = BorderStroke(1.dp, DeepOutline), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackToStudentView) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = TextPrimary)
                    }
                    Column {
                        Text("ADMIN STUDIO", style = MaterialTheme.typography.titleMedium, color = accent.primary)
                        Text(state.user.email, style = MaterialTheme.typography.labelSmall, color = accent.secondary)
                    }
                }
                IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_button")) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout", tint = CrimsonNeon)
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CarbonSurface,
            contentColor = accent.primary,
            edgePadding = 8.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("admin_tab_${title.lowercase().replace(" ", "_")}")
                )
            }
        }

        state.errorMessage?.let {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                NeonMessageBanner(it, isError = true)
            }
        }
        state.bannerMessage?.let {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                NeonMessageBanner(it, isError = false)
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewTab(state = state)
            1 -> AdminThemeAndCountdownTab(
                state = state,
                onUpdateGlobalTheme = onUpdateGlobalTheme,
                onUpdateCountdownAndBanner = onUpdateCountdownAndBanner
            )
            2 -> AdminTestsTab(
                tests = state.tests,
                allQuestionIds = state.questions.map { it.id },
                onSaveTest = onSaveTest,
                onTogglePublished = onToggleTestPublished,
                onDeleteTest = onDeleteTest
            )
            3 -> AdminQuestionsTab(
                questions = state.questions,
                onSaveQuestion = onSaveQuestion,
                onDeleteQuestion = onDeleteQuestion
            )
            4 -> AdminCsvBulkTab(
                state = state,
                onPreviewCsv = onPreviewCsv,
                onCommitCsvImport = onCommitCsvImport
            )
            5 -> AdminStudentsTab(state = state)
        }
    }
}

@Composable
private fun AdminOverviewTab(state: MainUiState) {
    val accent = LocalNinjaAccent.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile("STUDENTS", "${state.students.size}", accent.secondary, Modifier.weight(1f))
                MetricTile("TESTS", "${state.tests.size}", accent.primary, Modifier.weight(1f))
                MetricTile("QUESTIONS", "${state.questions.size}", accent.tertiary, Modifier.weight(1f))
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ACTIVE GLOBAL THEME", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                    Text(NinjaAccentPreset.fromId(state.appSettings.themePresetId).label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Synced via Firebase RTDB (/appSettings/themePresetId) to ALL students.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("LIVE COUNTDOWN TARGET", style = MaterialTheme.typography.labelLarge, color = accent.secondary)
                    Text(state.appSettings.examTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(state.appSettings.notificationText, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun AdminThemeAndCountdownTab(
    state: MainUiState,
    onUpdateGlobalTheme: (String) -> Unit,
    onUpdateCountdownAndBanner: (String, Int, String) -> Unit
) {
    val accent = LocalNinjaAccent.current
    var examTitle by remember(state.appSettings.examTitle) { mutableStateOf(state.appSettings.examTitle) }
    var daysStr by remember { mutableStateOf("14") }
    var notification by remember(state.appSettings.notificationText) { mutableStateOf(state.appSettings.notificationText) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent.primary,
        unfocusedBorderColor = DeepOutline,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = accent.primary,
        unfocusedLabelColor = TextMuted
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = accent.primary, modifier = Modifier.size(20.dp))
                        Text("GLOBAL APP THEME (ALL STUDENTS)", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                    }
                    Text(
                        "Pick a theme here to immediately apply it to every student connected to Test Ninja.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    NinjaAccentPreset.entries.forEach { preset ->
                        val active = state.appSettings.themePresetId == preset.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) CarbonElevated else ObsidianVoid,
                            border = BorderStroke(if (active) 1.6.dp else 1.dp, if (active) preset.primary else DeepOutline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_theme_${preset.id}")
                                .clickable { onUpdateGlobalTheme(preset.id) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(preset.primary, preset.secondary)))
                                    )
                                    Text(preset.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                }
                                if (active) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = preset.primary)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("COUNTDOWN & NOTIFICATION BAR", style = MaterialTheme.typography.labelLarge, color = accent.secondary)
                    OutlinedTextField(
                        value = examTitle,
                        onValueChange = { examTitle = it },
                        label = { Text("Countdown Exam Title") },
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = daysStr,
                        onValueChange = { daysStr = it.filter { c -> c.isDigit() } },
                        label = { Text("Days Remaining From Today") },
                        colors = fieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notification,
                        onValueChange = { notification = it },
                        label = { Text("Top Notification Banner Message") },
                        colors = fieldColors,
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onUpdateCountdownAndBanner(examTitle, daysStr.toIntOrNull() ?: 14, notification) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_publish_countdown_button")
                    ) {
                        Text("PUBLISH TO ALL STUDENTS", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStudentsTab(state: MainUiState) {
    val accent = LocalNinjaAccent.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (state.students.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "No registered student records loaded yet from Firebase Realtime Database.",
                        modifier = Modifier.padding(16.dp),
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(state.students, key = { it.uid }) { student ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, DeepOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name.ifBlank { "Student" }, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(student.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (student.isAdmin) "ADMIN" else "STUDENT", style = MaterialTheme.typography.labelSmall, color = accent.secondary)
                    }
                }
            }
        }
    }
}
