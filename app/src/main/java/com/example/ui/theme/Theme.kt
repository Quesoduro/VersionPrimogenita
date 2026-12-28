package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography as M3Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val label: String) {
    SYSTEM("Sistema"),
    LIGHT("Claro"),
    DARK("Oscuro")
}

val LocalDataSaver = staticCompositionLocalOf { false }
val LocalUltraLightMode = staticCompositionLocalOf { false }
val LocalSeniorMode = staticCompositionLocalOf { false }
val LocalIsDarkTheme = staticCompositionLocalOf { false }

private val PrimogenitaLightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = PureWhite,
    primaryContainer = NavySoft,
    onPrimaryContainer = NavyDeep,
    secondary = CoralSunset,
    onSecondary = PureWhite,
    secondaryContainer = CoralSoft,
    onSecondaryContainer = CoralDeep,
    tertiary = ChickYellow,
    onTertiary = NavyDeep,
    tertiaryContainer = ChickYellowSoft,
    onTertiaryContainer = NavyDeep,
    background = SeaMist,
    onBackground = NavyDeep,
    surface = PureWhite,
    onSurface = NavyDeep,
    surfaceVariant = SurfaceLow,
    onSurfaceVariant = SlateMuted,
    outline = SurfaceBorder,
    outlineVariant = SurfaceLow,
    error = CoralDeep,
    onError = PureWhite
)

private val PrimogenitaHighContrastLightColorScheme = lightColorScheme(
    primary = Color(0xFF001429),
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFD6E4F5),
    onPrimaryContainer = Color(0xFF001429),
    secondary = Color(0xFFB32412),
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFFFFDAD4),
    onSecondaryContainer = Color(0xFF540A00),
    tertiary = Color(0xFFFFD000),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFFFFF0A6),
    onTertiaryContainer = Color(0xFF000000),
    background = PureWhite,
    onBackground = Color(0xFF000000),
    surface = PureWhite,
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE7ECF2),
    onSurfaceVariant = Color(0xFF1A2433),
    outline = Color(0xFF0B2545),
    outlineVariant = Color(0xFF475C75),
    error = Color(0xFFB00020),
    onError = PureWhite
)

private val PrimogenitaDarkColorScheme = darkColorScheme(
    primary = ChickYellow,
    onPrimary = NavyDeep,
    primaryContainer = NightSurfaceHigh,
    onPrimaryContainer = NightTextPrimary,
    secondary = CoralSunset,
    onSecondary = PureWhite,
    secondaryContainer = NightCoralSoft,
    onSecondaryContainer = Color(0xFFFFB2A6),
    tertiary = ChickYellowBright,
    onTertiary = NavyDeep,
    tertiaryContainer = NightYellowSoft,
    onTertiaryContainer = ChickYellowBright,
    background = NightBackground,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightSurfaceLow,
    onSurfaceVariant = NightTextMuted,
    outline = NightBorder,
    outlineVariant = NightSurfaceLow,
    error = CoralSunset,
    onError = NavyDeep
)

private val PrimogenitaHighContrastDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFE552),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF142A45),
    onPrimaryContainer = PureWhite,
    secondary = Color(0xFFFF8673),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF4D1A14),
    onSecondaryContainer = PureWhite,
    tertiary = Color(0xFFFFE552),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF3E3408),
    onTertiaryContainer = Color(0xFFFFF3A3),
    background = Color(0xFF000811),
    onBackground = PureWhite,
    surface = Color(0xFF061322),
    onSurface = PureWhite,
    surfaceVariant = Color(0xFF10243C),
    onSurfaceVariant = Color(0xFFDDE8F5),
    outline = Color(0xFF8AA8C9),
    outlineVariant = Color(0xFF4C6B8F),
    error = Color(0xFFFF7A6B),
    onError = Color(0xFF000000)
)

private val PrimogenitaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun TextStyle.scaledBy(factor: Float): TextStyle =
    copy(
        fontSize = fontSize * factor,
        lineHeight = lineHeight * factor
    )

private fun buildScaledTypography(base: M3Typography, factor: Float): M3Typography =
    if (factor == 1f) base else M3Typography(
        displayLarge = base.displayLarge.scaledBy(factor),
        displayMedium = base.displayMedium.scaledBy(factor),
        displaySmall = base.displaySmall.scaledBy(factor),
        headlineLarge = base.headlineLarge.scaledBy(factor),
        headlineMedium = base.headlineMedium.scaledBy(factor),
        headlineSmall = base.headlineSmall.scaledBy(factor),
        titleLarge = base.titleLarge.scaledBy(factor),
        titleMedium = base.titleMedium.scaledBy(factor),
        titleSmall = base.titleSmall.scaledBy(factor),
        bodyLarge = base.bodyLarge.scaledBy(factor),
        bodyMedium = base.bodyMedium.scaledBy(factor),
        bodySmall = base.bodySmall.scaledBy(factor),
        labelLarge = base.labelLarge.scaledBy(factor),
        labelMedium = base.labelMedium.scaledBy(factor),
        labelSmall = base.labelSmall.scaledBy(factor)
    )

@Composable
fun PrimogenitaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dataSaverEnabled: Boolean = false,
    ultraLightModeEnabled: Boolean = false,
    seniorModeEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    val colorScheme = when {
        useDark && seniorModeEnabled -> PrimogenitaHighContrastDarkColorScheme
        !useDark && seniorModeEnabled -> PrimogenitaHighContrastLightColorScheme
        useDark -> PrimogenitaDarkColorScheme
        else -> PrimogenitaLightColorScheme
    }

    val activeTypography = remember(seniorModeEnabled) {
        buildScaledTypography(Typography, if (seniorModeEnabled) 1.2f else 1f)
    }

    CompositionLocalProvider(
        LocalIsDarkTheme provides useDark,
        LocalDataSaver provides (dataSaverEnabled || ultraLightModeEnabled),
        LocalUltraLightMode provides ultraLightModeEnabled,
        LocalSeniorMode provides seniorModeEnabled
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = activeTypography,
            shapes = PrimogenitaShapes,
            content = content
        )
    }
}
