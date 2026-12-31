package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class NinjaAccentPreset(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color
) {
    GOLD_CYBER("gold_cyber", "Gold & Electric Blue", GoldPrimary, NeonCyan, NeonViolet),
    NEON_RAINBOW("neon_rainbow", "Neon Rainbow", NeonCyan, NeonMagenta, GoldPrimary),
    EMERALD_GOLD("emerald_gold", "Champion Emerald", EmeraldNeon, GoldPrimary, ElectricBlue),
    ROYAL_CRIMSON("royal_crimson", "Royal Esports", CrimsonNeon, GoldBright, NeonCyan);

    companion object {
        fun fromId(id: String): NinjaAccentPreset = entries.firstOrNull { it.id == id } ?: GOLD_CYBER
    }
}

val LocalNinjaAccent = staticCompositionLocalOf { NinjaAccentPreset.GOLD_CYBER }

val TestNinjaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TestNinjaTheme(
    accentPreset: NinjaAccentPreset = NinjaAccentPreset.GOLD_CYBER,
    content: @Composable () -> Unit
) {
    val colorScheme = darkColorScheme(
        primary = accentPreset.primary,
        onPrimary = TextOnGold,
        primaryContainer = GoldDeep.copy(alpha = 0.35f),
        onPrimaryContainer = GoldBright,
        secondary = accentPreset.secondary,
        onSecondary = TextOnCyan,
        secondaryContainer = DeepElectric.copy(alpha = 0.32f),
        onSecondaryContainer = NeonCyan,
        tertiary = accentPreset.tertiary,
        onTertiary = Color.White,
        background = ObsidianVoid,
        onBackground = TextPrimary,
        surface = CarbonSurface,
        onSurface = TextPrimary,
        surfaceVariant = CarbonElevated,
        onSurfaceVariant = TextSecondary,
        outline = DeepOutline,
        outlineVariant = CarbonHighlight,
        error = CrimsonNeon,
        onError = Color.White,
        errorContainer = CrimsonNeon.copy(alpha = 0.18f),
        onErrorContainer = CrimsonNeon
    )

    CompositionLocalProvider(LocalNinjaAccent provides accentPreset) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TestNinjaTypography,
            shapes = TestNinjaShapes,
            content = content
        )
    }
}
