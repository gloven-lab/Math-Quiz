package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.PracticeMode

@Immutable
data class ModeVisualStyle(
    val accent: Color,
    val container: Color,
    val onContainer: Color
)

@Immutable
data class MathQuizExtendedColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val wrong: Color,
    val wrongContainer: Color,
    val onWrongContainer: Color,
    val star: Color,
    val starContainer: Color,
    val onStarContainer: Color,
    val addition: ModeVisualStyle,
    val subtraction: ModeVisualStyle,
    val multiplication: ModeVisualStyle,
    val division: ModeVisualStyle,
    val mixed: ModeVisualStyle
) {
    fun styleFor(mode: PracticeMode): ModeVisualStyle = when (mode) {
        PracticeMode.ADDITION -> addition
        PracticeMode.SUBTRACTION -> subtraction
        PracticeMode.MULTIPLICATION -> multiplication
        PracticeMode.DIVISION -> division
        PracticeMode.MIXED -> mixed
    }
}

private val LightExtendedColors = MathQuizExtendedColors(
    success = EmeraldSuccess,
    successContainer = EmeraldSuccessContainer,
    onSuccessContainer = EmeraldOnSuccessContainer,
    wrong = CoralWrong,
    wrongContainer = CoralWrongContainer,
    onWrongContainer = CoralOnWrongContainer,
    star = StarGold,
    starContainer = StarGoldContainer,
    onStarContainer = StarOnGoldContainer,
    addition = ModeVisualStyle(ModeAddition, ModeAdditionBg, Color(0xFF075985)),
    subtraction = ModeVisualStyle(ModeSubtraction, ModeSubtractionBg, Color(0xFF9A3412)),
    multiplication = ModeVisualStyle(ModeMultiplication, ModeMultiplicationBg, Color(0xFF6B21A8)),
    division = ModeVisualStyle(ModeDivision, ModeDivisionBg, Color(0xFF115E59)),
    mixed = ModeVisualStyle(ModeMixed, ModeMixedBg, Color(0xFF92400E))
)

private val DarkExtendedColors = MathQuizExtendedColors(
    success = EmeraldSuccessDark,
    successContainer = EmeraldSuccessContainerDark,
    onSuccessContainer = Color(0xFFDCFCE7),
    wrong = CoralWrongDark,
    wrongContainer = CoralWrongContainerDark,
    onWrongContainer = Color(0xFFFEE2E2),
    star = StarGoldDark,
    starContainer = StarGoldContainerDark,
    onStarContainer = Color(0xFFFEF3C7),
    addition = ModeVisualStyle(Color(0xFF38BDF8), ModeAdditionBgDark, Color(0xFFE0F2FE)),
    subtraction = ModeVisualStyle(Color(0xFFFB923C), ModeSubtractionBgDark, Color(0xFFFFEDD5)),
    multiplication = ModeVisualStyle(Color(0xFFC084FC), ModeMultiplicationBgDark, Color(0xFFF3E8FF)),
    division = ModeVisualStyle(Color(0xFF2DD4BF), ModeDivisionBgDark, Color(0xFFCCFBF1)),
    mixed = ModeVisualStyle(Color(0xFFFBBF24), ModeMixedBgDark, Color(0xFFFEF3C7))
)

val LocalMathQuizColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = CobaltOnPrimary,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = CobaltOnContainer,
    secondary = TangerineSecondary,
    onSecondary = TangerineOnSecondary,
    secondaryContainer = TangerineContainer,
    onSecondaryContainer = TangerineOnContainer,
    tertiary = VioletTertiary,
    onTertiary = VioletOnTertiary,
    tertiaryContainer = VioletContainer,
    onTertiaryContainer = VioletOnContainer,
    background = WarmCreamBackground,
    onBackground = InkOnBackground,
    surface = WarmSurface,
    onSurface = InkOnBackground,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = SoftOutline,
    error = CoralWrong,
    errorContainer = CoralWrongContainer,
    onErrorContainer = CoralOnWrongContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = CobaltPrimaryDark,
    onPrimary = CobaltOnPrimaryDark,
    primaryContainer = CobaltContainerDark,
    onPrimaryContainer = CobaltOnContainerDark,
    secondary = TangerineSecondaryDark,
    onSecondary = TangerineOnSecondaryDark,
    secondaryContainer = TangerineContainerDark,
    onSecondaryContainer = TangerineOnContainerDark,
    tertiary = VioletTertiaryDark,
    onTertiary = VioletOnTertiaryDark,
    tertiaryContainer = VioletContainerDark,
    onTertiaryContainer = VioletOnContainerDark,
    background = MidnightBackground,
    onBackground = ChalkOnBackground,
    surface = MidnightSurface,
    onSurface = ChalkOnBackground,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = ChalkMuted,
    outline = MidnightOutline,
    error = CoralWrongDark,
    errorContainer = CoralWrongContainerDark,
    onErrorContainer = Color(0xFFFEE2E2)
)

private val MathQuizShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MathQuizTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalMathQuizColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = MathQuizShapes,
            content = content
        )
    }
}
