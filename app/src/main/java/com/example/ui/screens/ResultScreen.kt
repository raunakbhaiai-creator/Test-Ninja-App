package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExamAttempt
import com.example.data.ExamLanguage
import com.example.data.QuestionItem
import com.example.data.ShareAndPdfHelper
import com.example.data.TopicPerformance
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusPill
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ResultScreen(
    attempt: ExamAttempt,
    allQuestions: List<QuestionItem>,
    language: ExamLanguage,
    studentName: String,
    onToggleLanguage: () -> Unit,
    onBackToDashboard: () -> Unit
) {
    BackHandler { onBackToDashboard() }
    val context = LocalContext.current
    val accent = LocalNinjaAccent.current
    val trophyPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_trophy_badge) else null
    val solutionFont = if (language == ExamLanguage.HINDI) DevanagariFontFamily else PlusJakartaFontFamily

    val reviewedQuestions = allQuestions.filter { it.id in attempt.answers.keys || attempt.totalQuestions <= 20 }.take(20)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1228), ObsidianVoid)))
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBackToDashboard) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = TextPrimary)
                        }
                        Text("RESULT ANALYTICS", style = MaterialTheme.typography.headlineSmall, color = accent.primary)
                    }
                    IconButton(onClick = onToggleLanguage) {
                        Icon(Icons.Rounded.Translate, contentDescription = stringResource(R.string.cd_language_toggle), tint = accent.secondary)
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(accent.primary, accent.secondary))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_trophy_badge,
                            contentDescription = stringResource(R.string.cd_trophy_badge),
                            placeholder = trophyPreview,
                            error = trophyPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(attempt.testTitle, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "${"%.2f".format(attempt.obtainedMarks)} / ${"%.2f".format(attempt.totalMarks)}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontFamily = OrbitronFontFamily),
                                color = accent.primary
                            )
                            Text(
                                text = if (attempt.isServerRanked && attempt.rank != null) {
                                    "Server Rank #${attempt.rank}/${attempt.totalCandidates ?: attempt.rank} • ${"%.1f".format(attempt.percentile ?: 0.0)}%ile"
                                } else {
                                    "Percentage: ${"%.1f".format(attempt.percentage)}% • Offline Result (Not Server Ranked)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = accent.secondary
                            )
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile("CORRECT", "${attempt.correctCount}", EmeraldNeon, Modifier.weight(1f))
                    MetricTile("WRONG", "${attempt.wrongCount}", CrimsonNeon, Modifier.weight(1f))
                    MetricTile("SKIPPED", "${attempt.unattemptedCount}", TextMuted, Modifier.weight(1f))
                    MetricTile("NEG MARKS", "-${"%.1f".format(attempt.negativeMarksTotal)}", accent.primary, Modifier.weight(1f))
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { ShareAndPdfHelper.shareScore(context, attempt, studentName) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_score_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share Score", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { ShareAndPdfHelper.exportAndSharePdf(context, attempt, studentName) },
                        border = BorderStroke(1.dp, accent.secondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = accent.secondary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF Report", style = MaterialTheme.typography.labelLarge, color = accent.secondary)
                    }
                }
            }

            if (attempt.subjectStats.isNotEmpty()) {
                item {
                    PerformanceBarChartCard(
                        title = "SUBJECT-WISE ACCURACY",
                        stats = attempt.subjectStats,
                        barColor = accent.secondary
                    )
                }
            }

            item {
                Text(
                    text = "DETAILED SOLUTIONS (${language.label})",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent.primary
                )
            }

            items(reviewedQuestions, key = { it.id }) { q ->
                val userAns = attempt.answers[q.id]
                val isCorrect = userAns != null && userAns.equals(q.correctAnswer, ignoreCase = true)
                val badgeColor = when {
                    userAns == null -> TextMuted
                    isCorrect -> EmeraldNeon
                    else -> CrimsonNeon
                }
                val badgeText = when {
                    userAns == null -> "Unattempted"
                    isCorrect -> "Correct ($userAns)"
                    else -> "Wrong ($userAns • Ans ${q.correctAnswer})"
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, DeepOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            StatusPill(q.subject, accent.secondary)
                            StatusPill(badgeText, badgeColor)
                        }
                        Text(
                            text = q.questionText(language),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = solutionFont),
                            color = TextPrimary
                        )
                        Text(
                            text = "Correct Answer: ${q.correctAnswer}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldNeon
                        )
                        if (q.explanation(language).isNotBlank()) {
                            Text(
                                text = q.explanation(language),
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = solutionFont),
                                color = TextSecondary
                            )
                        }
                        if (q.trick(language).isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = CarbonElevated,
                                border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = accent.primary, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Trick: ${q.trick(language)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = solutionFont),
                                        color = accent.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PerformanceBarChartCard(
    title: String,
    stats: List<TopicPerformance>,
    barColor: Color
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(1.dp, DeepOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = barColor)
            stats.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.topic, style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.Medium)
                        Text("${"%.0f".format(item.accuracyPercent)}% (${item.correct}/${item.correct + item.wrong})", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        drawRoundRect(
                            color = Color(0xFF1D2946),
                            size = Size(size.width, size.height),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                        val frac = (item.accuracyPercent / 100.0).coerceIn(0.0, 1.0).toFloat()
                        drawRoundRect(
                            color = if (frac >= 0.7f) EmeraldNeon else if (frac >= 0.4f) barColor else CrimsonNeon,
                            size = Size(size.width * frac, size.height),
                            cornerRadius = CornerRadius(6f, 6f)
                        )
                    }
                }
            }
        }
    }
}
