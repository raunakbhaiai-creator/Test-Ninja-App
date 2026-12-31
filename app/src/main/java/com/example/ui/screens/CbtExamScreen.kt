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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CbtSessionState
import com.example.data.ExamLanguage
import com.example.data.QuestionItem
import com.example.data.QuestionVisitState
import com.example.ui.components.StatusPill
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PaletteAnswered
import com.example.ui.theme.PaletteMarkedReview
import com.example.ui.theme.PaletteNotAnswered
import com.example.ui.theme.PaletteNotVisited
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CbtExamScreen(
    session: CbtSessionState,
    onToggleLanguage: () -> Unit,
    onSelectAnswer: (String, String) -> Unit,
    onClearResponse: (String) -> Unit,
    onToggleMarkReview: (String) -> Unit,
    onSaveAndNext: () -> Unit,
    onPrevious: () -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onFilterSubject: (String) -> Unit,
    onSubmitExam: () -> Unit,
    onExitToDashboard: () -> Unit
) {
    val accent = LocalNinjaAccent.current
    var showPaletteSheet by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    val question = session.questions.getOrNull(session.currentIndex) ?: return
    val selectedOption = session.answers[question.id]
    val isMarked = question.id in session.markedForReview
    val subjects = remember(session.questions) {
        listOf("All") + session.questions.map { it.subject }.distinct()
    }
    val textFont = if (session.language == ExamLanguage.HINDI) DevanagariFontFamily else PlusJakartaFontFamily

    val mins = session.remainingSeconds / 60
    val secs = session.remainingSeconds % 60
    val timerUrgent = session.remainingSeconds < 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Exam Bar
        Surface(
            color = CarbonSurface,
            border = BorderStroke(1.dp, DeepOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = { showExitDialog = true },
                        modifier = Modifier.testTag("cbt_exit_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = TextPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = session.test.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Q${session.currentIndex + 1}/${session.questions.size} • Auto-Saved",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (timerUrgent) CrimsonNeon.copy(alpha = 0.2f) else CarbonElevated,
                    border = BorderStroke(1.dp, if (timerUrgent) CrimsonNeon else accent.secondary.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Timer,
                            contentDescription = stringResource(R.string.cd_timer),
                            tint = if (timerUrgent) CrimsonNeon else accent.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = OrbitronFontFamily),
                            color = if (timerUrgent) CrimsonNeon else accent.secondary
                        )
                    }
                }

                IconButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.testTag("cbt_language_toggle")
                ) {
                    Icon(
                        Icons.Rounded.Translate,
                        contentDescription = stringResource(R.string.cd_language_toggle),
                        tint = accent.primary
                    )
                }

                IconButton(
                    onClick = { showPaletteSheet = true },
                    modifier = Modifier.testTag("cbt_palette_button")
                ) {
                    Icon(
                        Icons.Rounded.GridView,
                        contentDescription = "Question Palette",
                        tint = accent.secondary
                    )
                }
            }
        }

        // Section Navigation Row
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0A0F1E)),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(subjects) { subject ->
                val selected = session.selectedSubjectFilter == subject
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) accent.secondary else CarbonSurface,
                    border = BorderStroke(1.dp, if (selected) accent.secondary else DeepOutline),
                    modifier = Modifier.clickable { onFilterSubject(subject) }
                ) {
                    Text(
                        text = subject,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color(0xFF00141A) else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Question Area
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(question.subject, accent.secondary)
                    StatusPill(question.difficulty, accent.primary)
                }
                Text(
                    text = "+${question.marks} / -${question.negativeMarks}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Question ${session.currentIndex + 1} (${session.language.label})",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent.primary
                    )
                    Text(
                        text = question.questionText(session.language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = textFont,
                            lineHeight = 25.sp
                        ),
                        color = TextPrimary
                    )
                }
            }

            question.options(session.language).forEach { (key, text) ->
                val isSelected = selectedOption == key
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) accent.primary.copy(alpha = 0.16f) else CarbonSurface,
                    border = BorderStroke(
                        width = if (isSelected) 1.8.dp else 1.dp,
                        color = if (isSelected) accent.primary else DeepOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cbt_option_$key")
                        .clickable { onSelectAnswer(question.id, key) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) accent.primary else CarbonElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) TextOnGold else TextSecondary
                            )
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = textFont),
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = accent.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onToggleMarkReview(question.id) },
                    border = BorderStroke(1.dp, PaletteMarkedReview),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isMarked) PaletteMarkedReview.copy(alpha = 0.25f) else Color.Transparent,
                        contentColor = Color(0xFFD8B4FE)
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cbt_mark_review_button")
                ) {
                    Icon(Icons.Rounded.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isMarked) "Marked" else "Mark Review", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = { onClearResponse(question.id) },
                    border = BorderStroke(1.dp, DeepOutline),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cbt_clear_button")
                ) {
                    Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = TextSecondary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Clear", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                }
            }
        }

        // Bottom Controls
        Surface(
            color = CarbonSurface,
            border = BorderStroke(1.dp, DeepOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = session.currentIndex > 0,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, DeepOutline),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cbt_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Previous", modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = onSaveAndNext,
                    colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("cbt_save_next_button")
                ) {
                    Text(
                        text = if (session.currentIndex < session.questions.lastIndex) "SAVE & NEXT" else "SAVE RESPONSE",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }

                Button(
                    onClick = { showSubmitDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAnswered, contentColor = Color.Black),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("cbt_submit_button")
                ) {
                    Text("SUBMIT", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    if (showPaletteSheet) {
        ModalBottomSheet(
            onDismissRequest = { showPaletteSheet = false },
            containerColor = CarbonSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Question Palette", style = MaterialTheme.typography.titleMedium, color = accent.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendDot("Answered", PaletteAnswered)
                    LegendDot("Unanswered", PaletteNotAnswered)
                    LegendDot("Review", PaletteMarkedReview)
                    LegendDot("Not Visited", PaletteNotVisited)
                }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 52.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                ) {
                    itemsIndexed(session.questions) { idx, q ->
                        val stateColor = when (questionVisitState(q, session)) {
                            QuestionVisitState.ANSWERED -> PaletteAnswered
                            QuestionVisitState.MARKED_FOR_REVIEW -> PaletteMarkedReview
                            QuestionVisitState.NOT_ANSWERED -> PaletteNotAnswered
                            QuestionVisitState.NOT_VISITED -> PaletteNotVisited
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = stateColor,
                            border = if (idx == session.currentIndex) BorderStroke(2.dp, Color.White) else null,
                            modifier = Modifier
                                .height(48.dp)
                                .clickable {
                                    onJumpToQuestion(idx)
                                    showPaletteSheet = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (stateColor == PaletteAnswered) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showSubmitDialog) {
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            containerColor = CarbonSurface,
            title = { Text("Submit Exam?", color = accent.primary) },
            text = {
                Text(
                    "Answered: ${session.answers.size} / ${session.questions.size}\nMarked for Review: ${session.markedForReview.size}\n\nAre you ready to view your result?",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmitExam()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PaletteAnswered, contentColor = Color.Black)
                ) { Text("Confirm Submit") }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) { Text("Continue Test", color = TextSecondary) }
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = CarbonSurface,
            title = { Text("Pause & Exit Exam?", color = accent.primary) },
            text = { Text("Your answers are auto-saved locally so you can resume this test later.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onExitToDashboard()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold)
                ) { Text("Exit to Home") }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) { Text("Stay", color = TextSecondary) }
            }
        )
    }
}

private fun questionVisitState(q: QuestionItem, session: CbtSessionState): QuestionVisitState = when {
    q.id in session.markedForReview -> QuestionVisitState.MARKED_FOR_REVIEW
    !session.answers[q.id].isNullOrBlank() -> QuestionVisitState.ANSWERED
    q.id in session.visitedIds -> QuestionVisitState.NOT_ANSWERED
    else -> QuestionVisitState.NOT_VISITED
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
