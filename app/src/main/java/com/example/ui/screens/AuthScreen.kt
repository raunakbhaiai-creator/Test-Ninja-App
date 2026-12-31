package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FirebaseConfig
import com.example.ui.components.BrandStackBlock
import com.example.ui.components.NeonMessageBanner
import com.example.ui.state.MainUiState
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.DeepOutline
import com.example.ui.theme.LocalNinjaAccent
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextOnGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AuthScreen(
    state: MainUiState,
    onLoginStudent: (String, String) -> Unit,
    onRegisterStudent: (String, String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onLoginAdmin: (String, String) -> Unit,
    onEnterPreview: (String) -> Unit
) {
    val accent = LocalNinjaAccent.current
    var modeTab by remember { mutableIntStateOf(0) } // 0=Student, 1=Register, 2=Admin
    var name by remember { mutableStateOf("") }
    var email by remember(state.rememberedEmail) { mutableStateOf(state.rememberedEmail) }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1024), ObsidianVoid, Color(0xFF03050A))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BrandStackBlock(logoSize = 96.dp, titleSize = 26.sp)

            if (!FirebaseConfig.isConfigured) {
                NeonMessageBanner(
                    message = "Firebase Auth ready (test-ninja-bcbdd). Add FIREBASE_API_KEY in AI Studio Secrets for live login, or tap Offline Preview below.",
                    isError = false
                )
            }

            state.errorMessage?.let { NeonMessageBanner(message = it, isError = true) }
            state.bannerMessage?.let { NeonMessageBanner(message = it, isError = false) }

            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonSurface),
                border = BorderStroke(
                    1.2.dp,
                    Brush.linearGradient(listOf(accent.primary.copy(alpha = 0.65f), accent.secondary.copy(alpha = 0.55f)))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TabRow(
                        selectedTabIndex = modeTab,
                        containerColor = CarbonElevated,
                        contentColor = accent.primary
                    ) {
                        Tab(
                            selected = modeTab == 0,
                            onClick = { modeTab = 0 },
                            text = { Text("Login", style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("auth_tab_login")
                        )
                        Tab(
                            selected = modeTab == 1,
                            onClick = { modeTab = 1 },
                            text = { Text("Register", style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("auth_tab_register")
                        )
                        Tab(
                            selected = modeTab == 2,
                            onClick = { modeTab = 2 },
                            text = { Text("Admin", style = MaterialTheme.typography.labelLarge) },
                            modifier = Modifier.testTag("auth_tab_admin")
                        )
                    }

                    AnimatedVisibility(visible = modeTab == 2) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(accent.secondary.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = null,
                                tint = accent.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Authorized Firebase Admin claim login only. No hardcoded PIN.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent.primary,
                        unfocusedBorderColor = DeepOutline,
                        focusedLabelColor = accent.primary,
                        unfocusedLabelColor = TextMuted,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = accent.primary
                    )

                    AnimatedVisibility(visible = modeTab == 1) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Student Full Name") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = accent.primary) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input")
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(if (modeTab == 2) "Admin Email" else "Email Address") },
                        leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null, tint = accent.secondary) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_email_input")
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null, tint = accent.primary) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password",
                                    tint = TextSecondary
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input")
                    )

                    if (modeTab == 0) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = { onForgotPassword(email) },
                                modifier = Modifier.testTag("forgot_password_button")
                            ) {
                                Text("Forgot Password?", color = accent.secondary, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            when (modeTab) {
                                0 -> onLoginStudent(email, password)
                                1 -> onRegisterStudent(name, email, password)
                                else -> onLoginAdmin(email, password)
                            }
                        },
                        enabled = !state.isLoading,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (modeTab == 2) accent.secondary else accent.primary,
                            contentColor = TextOnGold
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("auth_submit_button")
                    ) {
                        if (state.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = TextOnGold, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = if (modeTab == 2) Icons.Rounded.Security else Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (modeTab) {
                                    0 -> "LOGIN TO TEST NINJA"
                                    1 -> "CREATE STUDENT ACCOUNT"
                                    else -> "VERIFY ADMIN LOGIN"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            if (modeTab != 2) {
                OutlinedButton(
                    onClick = { onEnterPreview(name.ifBlank { "Champion Student" }) },
                    border = BorderStroke(1.dp, accent.secondary.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("offline_preview_button")
                ) {
                    Text(
                        text = "Explore Offline Preview (Local Starter Tests)",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent.secondary
                    )
                }
            }

            Text(
                text = "Firebase Project: ${FirebaseConfig.PROJECT_ID}\nGlobal Theme is controlled solely from Admin Studio.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun PostLoginFlashScreen() {
    val accent = LocalNinjaAccent.current
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val scale by animateFloatAsState(
        targetValue = if (started) 1f else 0.78f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "flashScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (started) 1f else 0.15f,
        animationSpec = tween(durationMillis = 550),
        label = "flashAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0E1D45), ObsidianVoid, Color.Black),
                    radius = 900f
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .scale(scale)
                .alpha(alpha)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            BrandStackBlock(logoSize = 152.dp, titleSize = 32.sp)
            CircularProgressIndicator(
                color = accent.secondary,
                trackColor = accent.primary.copy(alpha = 0.25f),
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
