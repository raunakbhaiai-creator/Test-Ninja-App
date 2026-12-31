package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CsvHelper
import com.example.data.ExamTest
import com.example.data.QuestionItem
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.BufferedReader
import java.io.InputStreamReader

@Composable
fun AdminTestsTab(
    tests: List<ExamTest>,
    allQuestionIds: List<String>,
    onSaveTest: (ExamTest) -> Unit,
    onTogglePublished: (ExamTest) -> Unit,
    onDeleteTest: (String) -> Unit
) {
    val accent = LocalNinjaAccent.current
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SSC") }
    var zone by remember { mutableStateOf("Daily Test") }
    var duration by remember { mutableStateOf("20") }
    var negMarks by remember { mutableStateOf("0.5") }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent.primary, unfocusedBorderColor = DeepOutline,
        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
        focusedLabelColor = accent.primary, unfocusedLabelColor = TextMuted
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CREATE / PUBLISH TEST", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Test Title") }, colors = colors, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = zone, onValueChange = { zone = it }, label = { Text("Zone") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = duration, onValueChange = { duration = it.filter { c -> c.isDigit() } }, label = { Text("Mins") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = negMarks, onValueChange = { negMarks = it }, label = { Text("Neg Marks") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                val ids = allQuestionIds.take(20)
                                onSaveTest(
                                    ExamTest(
                                        title = title.trim(),
                                        category = category.trim().ifBlank { "SSC" },
                                        zone = zone.trim().ifBlank { "Daily Test" },
                                        durationMinutes = duration.toIntOrNull()?.coerceAtLeast(1) ?: 20,
                                        totalMarks = (ids.size * 2).toDouble().coerceAtLeast(2.0),
                                        negativeMarksPerWrong = negMarks.toDoubleOrNull() ?: 0.5,
                                        questionIds = ids,
                                        published = true
                                    )
                                )
                                title = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CREATE TEST", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        items(tests, key = { it.id }) { test ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(test.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(test.category, accent.primary)
                            StatusPill("${test.durationMinutes}m", accent.secondary)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(checked = test.published, onCheckedChange = { onTogglePublished(test) })
                        IconButton(onClick = { onDeleteTest(test.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete Test", tint = CrimsonNeon)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminQuestionsTab(
    questions: List<QuestionItem>,
    onSaveQuestion: (QuestionItem) -> Unit,
    onDeleteQuestion: (String) -> Unit
) {
    val accent = LocalNinjaAccent.current
    var qEn by remember { mutableStateOf("") }
    var qHi by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correct by remember { mutableStateOf("A") }
    var subject by remember { mutableStateOf("General Knowledge") }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent.primary, unfocusedBorderColor = DeepOutline,
        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
        focusedLabelColor = accent.primary, unfocusedLabelColor = TextMuted
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ADD BILINGUAL QUESTION", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                    OutlinedTextField(value = qEn, onValueChange = { qEn = it }, label = { Text("Question (English)") }, colors = colors, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = qHi, onValueChange = { qHi = it }, label = { Text("प्रश्न (Hindi)") }, colors = colors, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Opt A") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Opt B") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Opt C") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Opt D") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = correct, onValueChange = { correct = it.uppercase().take(1) }, label = { Text("Ans (A-D)") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, colors = colors, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Button(
                        onClick = {
                            if ((qEn.isNotBlank() || qHi.isNotBlank()) && correct in setOf("A", "B", "C", "D")) {
                                onSaveQuestion(
                                    QuestionItem(
                                        questionEn = qEn.trim(), questionHi = qHi.trim(),
                                        optAEn = optA.trim(), optAHi = optA.trim(),
                                        optBEn = optB.trim(), optBHi = optB.trim(),
                                        optCEn = optC.trim(), optCHi = optC.trim(),
                                        optDEn = optD.trim(), optDHi = optD.trim(),
                                        correctAnswer = correct,
                                        subject = subject.trim().ifBlank { "General Knowledge" }
                                    )
                                )
                                qEn = ""; qHi = ""; optA = ""; optB = ""; optC = ""; optD = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("SAVE QUESTION", style = MaterialTheme.typography.labelLarge) }
                }
            }
        }

        items(questions, key = { it.id }) { q ->
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, DeepOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(q.questionEn.ifBlank { q.questionHi }, style = MaterialTheme.typography.bodySmall, color = TextPrimary, maxLines = 2)
                        Text("${q.subject} • Ans: ${q.correctAnswer} • ${q.difficulty}", style = MaterialTheme.typography.labelSmall, color = accent.secondary)
                    }
                    IconButton(onClick = { onDeleteQuestion(q.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete Question", tint = CrimsonNeon)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCsvBulkTab(
    state: MainUiState,
    onPreviewCsv: (String) -> Unit,
    onCommitCsvImport: () -> Unit
) {
    val context = LocalContext.current
    val accent = LocalNinjaAccent.current

    val openCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
                }
            }.getOrNull()?.let { onPreviewCsv(it) }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(CsvHelper.exportQuestionsToCsv(state.questions).toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    val templateCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(CsvHelper.sampleTemplateCsv().toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(1.dp, accent.secondary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("BULK CSV QUESTION UPLOAD", style = MaterialTheme.typography.labelLarge, color = accent.secondary)
                    Text(
                        "Columns: question_hi, question_en, opt_a_hi..opt_d_en, correct_answer, explanation_hi/en, trick_hi/en, subject, chapter, difficulty, marks, negative_marks",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = { openCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain")) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("csv_import_button")
                    ) {
                        Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PICK & VALIDATE CSV", style = MaterialTheme.typography.labelLarge)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { exportCsvLauncher.launch("test_ninja_questions.csv") },
                            border = BorderStroke(1.dp, accent.secondary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = accent.secondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export Bank", style = MaterialTheme.typography.labelSmall, color = accent.secondary)
                        }
                        OutlinedButton(
                            onClick = { templateCsvLauncher.launch("test_ninja_template.csv") },
                            border = BorderStroke(1.dp, DeepOutline),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Template", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        state.lastCsvReport?.let { report ->
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, EmeraldNeon.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("VALIDATION PREVIEW", style = MaterialTheme.typography.labelLarge, color = EmeraldNeon)
                        Text("Valid: ${report.validQuestions.size} • Duplicates skipped: ${report.duplicateCount} • Errors: ${report.errors.size}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        if (report.validQuestions.isNotEmpty()) {
                            Button(
                                onClick = onCommitCsvImport,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldNeon, contentColor = TextOnGold),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("UPLOAD ${report.validQuestions.size} QUESTIONS TO FIREBASE", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        report.errors.take(8).forEach { err ->
                            Text("Row ${err.rowNumber}: ${err.message}", style = MaterialTheme.typography.labelSmall, color = CrimsonNeon)
                        }
                    }
                }
            }
        }
    }
}
