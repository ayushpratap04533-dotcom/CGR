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

@Immutable
data class WholesaleExtendedColors(
    val headerContainer: Color,
    val headerContainerDeep: Color,
    val onHeader: Color,
    val onHeaderMuted: Color,
    val cardBorder: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val pendingAccent: Color,
    val pendingContainer: Color,
    val onPendingContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val mutedInk: Color,
    val infoAccent: Color,
    val infoContainer: Color
)

private val LightExtendedColors = WholesaleExtendedColors(
    headerContainer = WfNavy,
    headerContainerDeep = WfNavyDeep,
    onHeader = Color.White,
    onHeaderMuted = WfOnNavyMuted,
    cardBorder = WfBorder,
    success = WfGreen,
    successContainer = WfGreenContainer,
    onSuccessContainer = Color(0xFF0E4D2F),
    pendingAccent = WfGold,
    pendingContainer = WfGoldContainer,
    onPendingContainer = WfGoldDark,
    warning = WfAmber,
    warningContainer = WfAmberContainer,
    onWarningContainer = Color(0xFF744210),
    danger = WfCrimson,
    dangerContainer = WfCrimsonContainer,
    onDangerContainer = Color(0xFF7F1D1D),
    mutedInk = WfMuted,
    infoAccent = WfBlue,
    infoContainer = WfBlueContainer
)

private val DarkExtendedColors = WholesaleExtendedColors(
    headerContainer = WfDarkSurface,
    headerContainerDeep = WfDarkBackground,
    onHeader = WfDarkInk,
    onHeaderMuted = WfDarkMuted,
    cardBorder = WfDarkBorder,
    success = WfGreenDarkMode,
    successContainer = Color(0xFF123B2B),
    onSuccessContainer = Color(0xFFA7F3D0),
    pendingAccent = WfGold,
    pendingContainer = Color(0xFF3E3012),
    onPendingContainer = Color(0xFFFDE68A),
    warning = WfAmberDarkMode,
    warningContainer = Color(0xFF3B2A14),
    onWarningContainer = Color(0xFFFCD34D),
    danger = WfCrimsonDarkMode,
    dangerContainer = Color(0xFF3F1D22),
    onDangerContainer = Color(0xFFFECACA),
    mutedInk = WfDarkMuted,
    infoAccent = WfBlueLight,
    infoContainer = Color(0xFF143554)
)

val LocalWholesaleColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = WfBlue,
    onPrimary = Color.White,
    primaryContainer = WfBlueContainer,
    onPrimaryContainer = WfNavy,
    secondary = WfGreenBright,
    onSecondary = Color.White,
    secondaryContainer = WfGreenContainer,
    onSecondaryContainer = Color(0xFF0B4229),
    tertiary = WfGold,
    onTertiary = WfNavy,
    background = WfPale,
    onBackground = WfInk,
    surface = WfSurface,
    onSurface = WfInk,
    surfaceVariant = WfSurfaceVariant,
    onSurfaceVariant = WfMuted,
    outline = WfBorder,
    outlineVariant = WfSurfaceVariant,
    error = WfCrimson,
    onError = Color.White,
    errorContainer = WfCrimsonContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = WfBlueLight,
    onPrimary = WfNavyDeep,
    primaryContainer = Color(0xFF143554),
    onPrimaryContainer = WfDarkInk,
    secondary = WfGreenDarkMode,
    onSecondary = WfNavyDeep,
    secondaryContainer = Color(0xFF123B2B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = WfGold,
    onTertiary = WfNavyDeep,
    background = WfDarkBackground,
    onBackground = WfDarkInk,
    surface = WfDarkSurface,
    onSurface = WfDarkInk,
    surfaceVariant = WfDarkSurfaceVariant,
    onSurfaceVariant = WfDarkMuted,
    outline = WfDarkBorder,
    outlineVariant = WfDarkSurfaceVariant,
    error = WfCrimsonDarkMode,
    onError = WfNavyDeep,
    errorContainer = Color(0xFF3F1D22),
    onErrorContainer = Color(0xFFFECACA)
)

private val WholesaleShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun WholesaleFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalWholesaleColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WholesaleTypography,
            shapes = WholesaleShapes,
            content = content
        )
    }
}
