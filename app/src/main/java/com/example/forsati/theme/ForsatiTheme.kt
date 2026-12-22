package com.example.forsati.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.forsati.types.ThemePreference

data class ForsatiExtendedColors(
    val heroStart: Color,
    val heroEnd: Color,
    val heroAccent: Color,
    val subtleBorder: Color,
    val cardElevated: Color,
    val mutedText: Color,
    val scholarshipFg: Color,
    val scholarshipBg: Color,
    val jobFg: Color,
    val jobBg: Color,
    val internshipFg: Color,
    val internshipBg: Color,
    val remoteFg: Color,
    val remoteBg: Color,
    val successFg: Color,
    val successBg: Color,
    val warningFg: Color,
    val warningBg: Color,
    val infoFg: Color,
    val infoBg: Color,
    val isDark: Boolean
)

private val LightExtendedColors = ForsatiExtendedColors(
    heroStart = Navy900,
    heroEnd = Navy700,
    heroAccent = Turquoise500,
    subtleBorder = LightOutlineSubtle,
    cardElevated = LightSurface,
    mutedText = LightInkMuted,
    scholarshipFg = CatScholarshipFg,
    scholarshipBg = CatScholarshipBg,
    jobFg = CatJobFg,
    jobBg = CatJobBg,
    internshipFg = CatInternshipFg,
    internshipBg = CatInternshipBg,
    remoteFg = CatRemoteFg,
    remoteBg = CatRemoteBg,
    successFg = StatusSuccess,
    successBg = StatusSuccessBg,
    warningFg = StatusWarning,
    warningBg = StatusWarningBg,
    infoFg = StatusInfo,
    infoBg = StatusInfoBg,
    isDark = false
)

private val DarkExtendedColors = ForsatiExtendedColors(
    heroStart = Navy950,
    heroEnd = Navy800,
    heroAccent = Turquoise400,
    subtleBorder = DarkOutlineSubtle,
    cardElevated = DarkSurface,
    mutedText = DarkInkMuted,
    scholarshipFg = CatScholarshipFgDark,
    scholarshipBg = CatScholarshipBgDark,
    jobFg = CatJobFgDark,
    jobBg = CatJobBgDark,
    internshipFg = CatInternshipFgDark,
    internshipBg = CatInternshipBgDark,
    remoteFg = CatRemoteFgDark,
    remoteBg = CatRemoteBgDark,
    successFg = Turquoise400,
    successBg = Color(0xFF0A322E),
    warningFg = Color(0xFFFCD34D),
    warningBg = Color(0xFF3A280A),
    infoFg = Color(0xFF7DD3FC),
    infoBg = Color(0xFF0C2F49),
    isDark = true
)

val LocalForsatiColors = staticCompositionLocalOf { LightExtendedColors }

private val ForsatiLightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = Color.White,
    primaryContainer = Navy100,
    onPrimaryContainer = Navy900,
    secondary = Turquoise600,
    onSecondary = Color.White,
    secondaryContainer = Turquoise100,
    onSecondaryContainer = Turquoise700,
    tertiary = Navy700,
    onTertiary = Color.White,
    tertiaryContainer = Navy50,
    onTertiaryContainer = Navy900,
    background = LightBg,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceAlt,
    onSurfaceVariant = LightInkSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = LightSurfaceAlt,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightOutline,
    outline = LightOutline,
    outlineVariant = LightOutlineSubtle,
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusError
)

private val ForsatiDarkColorScheme = darkColorScheme(
    primary = Turquoise400,
    onPrimary = Navy950,
    primaryContainer = Navy800,
    onPrimaryContainer = Color.White,
    secondary = Turquoise500,
    onSecondary = Navy950,
    secondaryContainer = Color(0xFF0E3B39),
    onSecondaryContainer = Turquoise100,
    tertiary = Color(0xFF93C5FD),
    onTertiary = Navy950,
    tertiaryContainer = DarkSurfaceHigh,
    onTertiaryContainer = DarkInk,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceAlt,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = Navy950,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceAlt,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkOutlineSubtle,
    error = Color(0xFFF87171),
    onError = Navy950,
    errorContainer = Color(0xFF451414),
    onErrorContainer = Color(0xFFFECACA)
)

object ForsatiTheme {
    val colors: ForsatiExtendedColors
        @Composable
        get() = LocalForsatiColors.current
}

@Composable
fun ForsatiAppTheme(
    themePreference: ThemePreference = ThemePreference.LIGHT,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDarkTheme) ForsatiDarkColorScheme else ForsatiLightColorScheme
    val extendedColors = if (useDarkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalForsatiColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ForsatiTypography,
            shapes = ForsatiShapes,
            content = content
        )
    }
}
