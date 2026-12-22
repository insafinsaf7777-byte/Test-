package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

val LocalFontScale = staticCompositionLocalOf { 1.0f }

private val ColorElevatedHighest = androidx.compose.ui.graphics.Color(0xFF1F3A6B)

private val AcademyDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = NavyDeepest,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = OnElectricBlueContainer,
    secondary = AmberOrange,
    onSecondary = NavyDeepest,
    secondaryContainer = AmberOrangeContainer,
    onSecondaryContainer = OnAmberOrangeContainer,
    tertiary = EmeraldCorrect,
    onTertiary = NavyDeepest,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = OnEmeraldContainer,
    error = CrimsonWrong,
    onError = NavyDeepest,
    errorContainer = CrimsonContainer,
    onErrorContainer = OnCrimsonContainer,
    background = NavyDeepest,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavyCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NavyDeepest,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavyCard,
    surfaceContainerHigh = NavyCardElevated,
    surfaceContainerHighest = ColorElevatedHighest,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle
)

val AcademyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AcademyTheme(
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val typography = buildAcademyTypography(fontScale)
    CompositionLocalProvider(LocalFontScale provides fontScale) {
        MaterialTheme(
            colorScheme = AcademyDarkColorScheme,
            typography = typography,
            shapes = AcademyShapes,
            content = content
        )
    }
}
