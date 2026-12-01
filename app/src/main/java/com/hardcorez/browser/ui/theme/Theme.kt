package com.hardcorez.browser.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.hardcorez.browser.browser.AppLanguage
import com.hardcorez.browser.engine.PrivacyMode
import com.hardcorez.browser.ui.i18n.LocalAppStrings
import com.hardcorez.browser.ui.i18n.appStringsFor

object HardcorezRadii {
    val Sheet = 20.dp
    val Card = 16.dp
    val Container = 14.dp
    val Control = 12.dp
    val Nested = 10.dp
    val Stamp = 6.dp
}

object HardcorezMotion {
    const val FastMs = 160
    const val StandardMs = 200
}

@Immutable
data class HardcorezExtraColors(
    val brandAccent: Color,
    val onBrandAccent: Color,
    val shieldVerified: Color,
    val shieldHardcore: Color,
    val warning: Color,
    val surfaceTrough: Color,
    val hairline: Color,
    val controlBorder: Color,
)

private val BalancedLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFF141418),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE4E1D9),
    onPrimaryContainer = Color(0xFF141418),
    secondary = Color(0xFF55535E),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEFEDE8),
    onSecondaryContainer = Color(0xFF141418),
    tertiary = Color(0xFF146C43),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F6F3),
    onBackground = Color(0xFF141418),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141418),
    surfaceVariant = Color(0xFFEFEDE8),
    onSurfaceVariant = Color(0xFF55535E),
    surfaceContainerLowest = Color(0xFFF7F6F3),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEFEDE8),
    surfaceContainerHighest = Color(0xFFE4E1D9),
    outline = Color(0xFF7A7785),
    outlineVariant = Color(0xFFE4E1D9),
    error = Color(0xFFB42318),
    onError = Color(0xFFFFFFFF),
)

private val BalancedDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFF5F4F7),
    onPrimary = Color(0xFF0B0B0F),
    primaryContainer = Color(0xFF252531),
    onPrimaryContainer = Color(0xFFF5F4F7),
    secondary = Color(0xFFA6A4B2),
    onSecondary = Color(0xFF0B0B0F),
    secondaryContainer = Color(0xFF1E1E27),
    onSecondaryContainer = Color(0xFFF5F4F7),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF052E16),
    background = Color(0xFF0B0B0F),
    onBackground = Color(0xFFF5F4F7),
    surface = Color(0xFF14141A),
    onSurface = Color(0xFFF5F4F7),
    surfaceVariant = Color(0xFF1E1E27),
    onSurfaceVariant = Color(0xFFA6A4B2),
    surfaceContainerLowest = Color(0xFF0B0B0F),
    surfaceContainerLow = Color(0xFF14141A),
    surfaceContainer = Color(0xFF14141A),
    surfaceContainerHigh = Color(0xFF1E1E27),
    surfaceContainerHighest = Color(0xFF252531),
    outline = Color(0xFF626172),
    outlineVariant = Color(0xFF252531),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
)

private val HardcoreLightColors: ColorScheme = lightColorScheme(
    primary = Color(0xFFBE123C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFDECEF),
    onPrimaryContainer = Color(0xFF4C0519),
    secondary = Color(0xFF141418),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF2ECEE),
    onSecondaryContainer = Color(0xFF141418),
    tertiary = Color(0xFF146C43),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF7F8),
    onBackground = Color(0xFF141418),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141418),
    surfaceVariant = Color(0xFFF2ECEE),
    onSurfaceVariant = Color(0xFF55535E),
    surfaceContainerLowest = Color(0xFFFAF7F8),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF2ECEE),
    surfaceContainerHighest = Color(0xFFE8DCE0),
    outline = Color(0xFF7A7785),
    outlineVariant = Color(0xFFE8DCE0),
    error = Color(0xFFB42318),
    onError = Color(0xFFFFFFFF),
)

private val HardcoreDarkColors: ColorScheme = darkColorScheme(
    primary = Color(0xFFF43F5E),
    onPrimary = Color(0xFF0B0B0F),
    primaryContainer = Color(0xFF291219),
    onPrimaryContainer = Color(0xFFFCE7EB),
    secondary = Color(0xFFF5F4F7),
    onSecondary = Color(0xFF09090D),
    secondaryContainer = Color(0xFF1E1E27),
    onSecondaryContainer = Color(0xFFF5F4F7),
    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF052E16),
    background = Color(0xFF09090D),
    onBackground = Color(0xFFF5F4F7),
    surface = Color(0xFF14141A),
    onSurface = Color(0xFFF5F4F7),
    surfaceVariant = Color(0xFF1E1E27),
    onSurfaceVariant = Color(0xFFA6A4B2),
    surfaceContainerLowest = Color(0xFF09090D),
    surfaceContainerLow = Color(0xFF14141A),
    surfaceContainer = Color(0xFF14141A),
    surfaceContainerHigh = Color(0xFF1E1E27),
    surfaceContainerHighest = Color(0xFF291219),
    outline = Color(0xFF626172),
    outlineVariant = Color(0xFF2B1D24),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
)

private val HardcorezTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

val LocalHardcorezExtraColors = staticCompositionLocalOf {
    HardcorezExtraColors(
        brandAccent = Color(0xFFF43F5E),
        onBrandAccent = Color(0xFF0B0B0F),
        shieldVerified = Color(0xFF34D399),
        shieldHardcore = Color(0xFFF43F5E),
        warning = Color(0xFFFBBF24),
        surfaceTrough = Color(0xFF1E1E27),
        hairline = Color(0xFF252531),
        controlBorder = Color(0xFF626172),
    )
}

@Composable
fun HardcorezTheme(
    mode: PrivacyMode,
    darkTheme: Boolean = isSystemInDarkTheme(),
    language: AppLanguage = AppLanguage.INDONESIAN,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        mode == PrivacyMode.HARDCORE && darkTheme -> HardcoreDarkColors
        mode == PrivacyMode.HARDCORE -> HardcoreLightColors
        darkTheme -> BalancedDarkColors
        else -> BalancedLightColors
    }

    val extraColors = HardcorezExtraColors(
        brandAccent = if (darkTheme) Color(0xFFF43F5E) else Color(0xFFBE123C),
        onBrandAccent = if (darkTheme) Color(0xFF0B0B0F) else Color(0xFFFFFFFF),
        shieldVerified = if (darkTheme) Color(0xFF34D399) else Color(0xFF146C43),
        shieldHardcore = if (darkTheme) Color(0xFFF43F5E) else Color(0xFFBE123C),
        warning = if (darkTheme) Color(0xFFFBBF24) else Color(0xFF9A4D00),
        surfaceTrough = colorScheme.surfaceVariant,
        hairline = colorScheme.outlineVariant,
        controlBorder = colorScheme.outline,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalHardcorezExtraColors provides extraColors,
        LocalAppStrings provides appStringsFor(language),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HardcorezTypography,
            content = content,
        )
    }
}
