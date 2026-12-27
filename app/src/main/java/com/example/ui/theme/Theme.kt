package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.local.AhmaThemeMode

val LocalAhmaIsDark = staticCompositionLocalOf { false }
val LocalAhmaThemeMode = staticCompositionLocalOf { AhmaThemeMode.LIGHT }

private val AhmaLightColorScheme = lightColorScheme(
    primary = ExecSlateBlue,
    onPrimary = Color.White,
    primaryContainer = ExecSlateSoft,
    onPrimaryContainer = ExecSlateBlue,
    secondary = Sky600,
    onSecondary = Color.White,
    secondaryContainer = Sky50,
    onSecondaryContainer = Sky700,
    tertiary = Rose500,
    onTertiary = Color.White,
    tertiaryContainer = Rose50,
    onTertiaryContainer = Rose600,
    background = LightBackground,
    onBackground = Slate900,
    surface = LightSurface,
    onSurface = Slate800,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = Slate500,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = Rose600,
    onError = Color.White,
)

private val AhmaDarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF063D31),
    onPrimaryContainer = Emerald200,
    secondary = Sky400,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Sky900.copy(alpha = 0.7f),
    onSecondaryContainer = Sky200,
    tertiary = Rose500,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4C0519),
    onTertiaryContainer = Rose200,
    background = DarkBackground,
    onBackground = Color(0xFFF1F5F9),
    surface = DarkSurface,
    onSurface = Color(0xFFE2E8F0),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Slate400,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = Rose300,
    onError = Color(0xFF4C0519),
)

private val AhmaBatikEmeraldColorScheme = lightColorScheme(
    primary = Emerald800,
    onPrimary = BatikParchment,
    primaryContainer = Color(0xFFE4EFE8),
    onPrimaryContainer = Emerald900,
    secondary = BatikGold,
    onSecondary = Color.White,
    secondaryContainer = BatikGoldSoft,
    onSecondaryContainer = Color(0xFF7A5A18),
    tertiary = Rose500,
    onTertiary = Color.White,
    tertiaryContainer = Rose50,
    onTertiaryContainer = Rose600,
    background = BatikCreamBg,
    onBackground = BatikInk,
    surface = BatikParchment,
    onSurface = BatikInk,
    surfaceVariant = BatikCreamVariant,
    onSurfaceVariant = BatikInkMuted,
    outline = BatikOutline,
    outlineVariant = BatikOutlineVariant,
    error = Rose600,
    onError = Color.White,
)

val AhmaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AhmaTheme(
    themeMode: AhmaThemeMode = AhmaThemeMode.LIGHT,
    content: @Composable () -> Unit,
) {
    val isDark = themeMode == AhmaThemeMode.DARK
    val colorScheme = when (themeMode) {
        AhmaThemeMode.LIGHT -> AhmaLightColorScheme
        AhmaThemeMode.DARK -> AhmaDarkColorScheme
        AhmaThemeMode.BATIK_EMERALD -> AhmaBatikEmeraldColorScheme
    }

    CompositionLocalProvider(
        LocalAhmaIsDark provides isDark,
        LocalAhmaThemeMode provides themeMode,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AhmaTypography,
            shapes = AhmaShapes,
            content = content,
        )
    }
}
