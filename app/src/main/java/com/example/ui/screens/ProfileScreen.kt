package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.data.ShareAndPdfHelper
import com.example.ui.components.MetricTile
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CrimsonNeon
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.EmeraldNeon
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    state: MainUiState,
    onUpdatePhoto: (String) -> Unit,
    onOpenAttempt: (ExamAttempt) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val accent = LocalNinjaAccent.current
    val user = state.user ?: return
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) onUpdatePhoto(uri.toString())
    }

    val totalMarks = remember(state.attempts) { state.attempts.sumOf { it.obtainedMarks } }
    val avgPct = remember(state.attempts) {
        if (state.attempts.isEmpty()) 0.0 else state.attempts.map { it.percentage }.average()
    }
    val subjectAgg = remember(state.attempts) {
        val m = mutableMapOf<String, MutableList<Double>>()
        state.attempts.forEach { a ->
            a.subjectStats.forEach { s -> m.getOrPut(s.topic) { mutableListOf() }.add(s.accuracyPercent) }
        }
        m.mapValues { it.value.average() }.entries.sortedByDescending { it.value }
    }
    val strongSubjects = subjectAgg.filter { it.value >= 60.0 }.map { it.key }
    val weakSubjects = subjectAgg.filter { it.value < 60.0 }.map { it.key }

    val badges = remember(state.attempts.size, avgPct) {
        buildList {
            add("Ninja Starter" to true)
            add("5 Exams Warrior" to (state.attempts.size >= 5))
            add("80%+ Achiever" to (avgPct >= 80.0 && state.attempts.isNotEmpty()))
        }
    }

    val avatarPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_test_ninja_logo) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0A1022), ObsidianVoid)))
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.2.dp, accent.primary.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clickable {
                                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                }
                        ) {
                            AsyncImage(
                                model = user.photoUrl.ifBlank { R.drawable.img_test_ninja_logo },
                                contentDescription = stringResource(R.string.cd_student_avatar),
                                placeholder = avatarPreview,
                                error = avatarPreview,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .border(2.5.dp, Brush.linearGradient(listOf(accent.primary, accent.secondary)), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .align(Alignment.BottomEnd)
                                    .clip(CircleShape)
                                    .background(accent.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.AddAPhoto, contentDescription = "Pick Photo", tint = TextOnGold, modifier = Modifier.size(16.dp))
                            }
                        }

                        Text(user.name.ifBlank { "Student" }, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        StatusPill(
                            text = when {
                                user.isAdmin -> "AUTHORIZED ADMIN"
                                user.isOfflinePreview -> "OFFLINE PREVIEW"
                                else -> "VERIFIED STUDENT"
                            },
                            color = if (user.isAdmin) accent.secondary else accent.primary
                        )
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricTile("ATTEMPTS", "${state.attempts.size}", accent.secondary, Modifier.weight(1f))
                    MetricTile("TOTAL MARKS", "%.1f".format(totalMarks), accent.primary, Modifier.weight(1f))
                    MetricTile("AVG %", "%.0f%%".format(avgPct), EmeraldNeon, Modifier.weight(1f))
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, DeepOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = accent.primary, modifier = Modifier.size(18.dp))
                            Text("ACHIEVEMENTS & BADGES", style = MaterialTheme.typography.labelLarge, color = accent.primary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            badges.forEach { (title, unlocked) ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (unlocked) accent.primary.copy(alpha = 0.16f) else CarbonElevated,
                                    border = BorderStroke(1.dp, if (unlocked) accent.primary else DeepOutline),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = title,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) accent.primary else TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (strongSubjects.isNotEmpty() || weakSubjects.isNotEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        border = BorderStroke(1.dp, DeepOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = EmeraldNeon, modifier = Modifier.size(16.dp))
                                Text("Strong: ${strongSubjects.ifEmpty { listOf("Attempt more tests") }.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.TrendingDown, contentDescription = null, tint = CrimsonNeon, modifier = Modifier.size(16.dp))
                                Text("Focus Needed: ${weakSubjects.ifEmpty { listOf("Great balance so far!") }.joinToString(", ")}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { ShareAndPdfHelper.shareApp(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = accent.primary, contentColor = TextOnGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("share_app_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share App", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, CrimsonNeon.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CrimsonNeon, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Logout", style = MaterialTheme.typography.labelLarge, color = CrimsonNeon)
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.History, contentDescription = null, tint = accent.secondary, modifier = Modifier.size(18.dp))
                    Text("EXAM HISTORY (${state.attempts.size})", style = MaterialTheme.typography.labelLarge, color = accent.secondary)
                }
            }

            if (state.attempts.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No tests attempted yet. Start any CBT mock test from the Home tab to build your analytics!",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(state.attempts, key = { it.id }) { attempt ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        border = BorderStroke(1.dp, DeepOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAttempt(attempt) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(attempt.testTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(
                                    "Correct ${attempt.correctCount} • Wrong ${attempt.wrongCount} • ${"%.1f".format(attempt.percentage)}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "%.1f".format(attempt.obtainedMarks),
                                style = MaterialTheme.typography.titleMedium,
                                color = accent.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
