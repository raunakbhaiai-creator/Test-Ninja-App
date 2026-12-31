package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.ExamTest
import com.example.data.StarterContent
import com.example.ui.components.BrandStackBlock
import com.example.ui.components.LiveCountdownBanner
import com.example.ui.components.NeonMessageBanner
import com.example.ui.components.StatusPill
import com.example.ui.components.localTimeGreeting
import com.example.ui.state.MainUiState
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudentDashboardScreen(
    state: MainUiState,
    onSelectCategory: (String) -> Unit,
    onSelectZone: (String) -> Unit,
    onStartTest: (ExamTest) -> Unit,
    onRefresh: () -> Unit,
    onOpenAdminStudio: () -> Unit
) {
    val accent = LocalNinjaAccent.current
    val greeting = remember { localTimeGreeting() }
    val heroPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_exam_hero_banner) else null

    val visibleTests = remember(state.tests, state.selectedCategory, state.selectedZone) {
        state.tests.filter { it.published }.filter { test ->
            val catOk = state.selectedCategory == "All" || test.category.equals(state.selectedCategory, ignoreCase = true)
            val zoneOk = state.selectedZone == "All" || test.zone.equals(state.selectedZone, ignoreCase = true)
            catOk && zoneOk
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(Color(0xFF0A1022), ObsidianVoid, Color(0xFF04060B)))
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. COUNTDOWN AT THE VERY TOP (Exact user requirement)
            item {
                LiveCountdownBanner(
                    examTitle = state.appSettings.examTitle,
                    targetEpochMillis = state.appSettings.examTargetEpochMillis
                )
            }

            // 2. OFFICIAL LOGO + TEST NINJA + TAGLINE + BY SUBHASH GUPTA
            item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    BrandStackBlock(
                        logoSize = 84.dp,
                        titleSize = 24.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Row(
                        modifier = Modifier.align(Alignment.TopEnd),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.testTag("dashboard_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Sync Firebase",
                                tint = accent.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        // Only visible if signed-in user holds verified Admin privileges
                        if (state.user?.isAdmin == true) {
                            IconButton(
                                onClick = onOpenAdminStudio,
                                modifier = Modifier.testTag("dashboard_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AdminPanelSettings,
                                    contentDescription = stringResource(R.string.cd_admin_shield),
                                    tint = accent.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. NOTIFICATION BAR (Admin Controlled)
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonSurface,
                    border = BorderStroke(1.dp, accent.secondary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = stringResource(R.string.cd_notifications),
                            tint = accent.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = state.notifications.firstOrNull()?.message
                                ?: state.appSettings.notificationText,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            state.errorMessage?.let { item { NeonMessageBanner(it, isError = true) } }
            state.bannerMessage?.let { item { NeonMessageBanner(it, isError = false) } }

            // 4. LOCAL-TIME GREETING + HERO BANNER
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                    border = BorderStroke(1.dp, accent.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_exam_hero_banner,
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            placeholder = heroPreview,
                            error = heroPreview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianVoid.copy(alpha = 0.94f), ObsidianVoid.copy(alpha = 0.65f), Color.Transparent)
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = accent.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "$greeting,",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent.secondary
                                )
                            }
                            Text(
                                text = state.user?.name?.ifBlank { "Champion" } ?: "Champion",
                                style = MaterialTheme.typography.headlineMedium,
                                color = accent.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusPill(
                                text = if (state.isLiveFirebaseSynced) "LIVE FIREBASE SYNC" else "OFFLINE STARTER PACK",
                                color = if (state.isLiveFirebaseSynced) accent.secondary else GoldPrimary
                            )
                        }
                    }
                }
            }

            // 5. EXAM CATEGORIES
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "EXAM CATEGORIES",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent.primary
                    )
                    if (state.selectedCategory != "All") {
                        Text(
                            text = "Show All",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent.secondary,
                            modifier = Modifier
                                .clickable { onSelectCategory("All") }
                                .padding(8.dp)
                        )
                    }
                }
            }

            items(StarterContent.examCategories.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { (title, subtitle) ->
                        val selected = state.selectedCategory.equals(title, ignoreCase = true)
                        val (icon, tint) = categoryMeta(title)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("category_${title.lowercase().replace(" ", "_")}")
                                .clickable {
                                    onSelectCategory(if (selected) "All" else title)
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) CarbonElevated else CarbonSurface
                            ),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) tint else tint.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(tint.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = title,
                                        tint = tint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. PRACTICE ZONES
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StarterContent.dashboardZones) { zone ->
                        val selected = state.selectedZone == zone
                        Surface(
                            modifier = Modifier
                                .testTag("zone_${zone.lowercase().replace(" ", "_")}")
                                .clickable { onSelectZone(zone) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) accent.primary else CarbonSurface,
                            border = BorderStroke(1.dp, if (selected) accent.primary else DeepOutline)
                        ) {
                            Text(
                                text = zone,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) TextOnGold else TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 7. AVAILABLE MOCK TESTS
            item {
                Text(
                    text = "AVAILABLE CBT TESTS (${visibleTests.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent.secondary
                )
            }

            if (visibleTests.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No tests match this filter yet. Tap 'Show All' or 'All' zone to see available exams.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                items(visibleTests, key = { it.id }) { test ->
                    TestListCard(
                        test = test,
                        accentPrimary = accent.primary,
                        accentSecondary = accent.secondary,
                        onStart = { onStartTest(test) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TestListCard(
    test: ExamTest,
    accentPrimary: Color,
    accentSecondary: Color,
    onStart: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonSurface),
        border = BorderStroke(1.dp, DeepOutline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(test.category, accentPrimary)
                    StatusPill(test.zone, accentSecondary)
                }
                if (test.isStarterLocal) {
                    Text("Local Pack", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }

            Text(
                text = test.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = accentSecondary, modifier = Modifier.size(15.dp))
                        Text("${test.durationMinutes} min", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Text(
                        "${test.totalMarks.toInt()} Marks • -${test.negativeMarksPerWrong}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Button(
                    onClick = onStart,
                    colors = ButtonDefaults.buttonColors(containerColor = accentPrimary, contentColor = TextOnGold),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("start_test_${test.id}")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("START", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun categoryMeta(title: String): Pair<ImageVector, Color> = when (title) {
    "SSC" -> Icons.Rounded.EmojiEvents to GoldPrimary
    "Railway" -> Icons.Rounded.Train to NeonCyan
    "UP Board" -> Icons.Rounded.School to NeonViolet
    "TGT / PGT" -> Icons.Rounded.Book to ElectricBlue
    "Police Exams" -> Icons.Rounded.LocalPolice to GoldRich
    else -> Icons.Rounded.Verified to NeonMagenta
}
