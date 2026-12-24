package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.AppThemeMode
import com.example.data.BlueAccent

private val StudyXShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private fun lightScheme(accent: BlueAccent) = when (accent) {
    BlueAccent.ROYAL -> lightColorScheme(
        primary = RoyalPrimary,
        onPrimary = PureWhite,
        primaryContainer = RoyalPrimaryContainer,
        onPrimaryContainer = RoyalOnPrimaryContainer,
        secondary = RoyalSecondary,
        onSecondary = PureWhite,
        secondaryContainer = RoyalSecondaryContainer,
        onSecondaryContainer = RoyalPrimaryDark,
        background = IceBackground,
        onBackground = NavyInk,
        surface = PureWhite,
        onSurface = NavyInk,
        surfaceVariant = SoftBlueSurfaceVariant,
        onSurfaceVariant = SlateInk,
        outline = SubtleBlueBorder,
        outlineVariant = Color(0xFFE3ECF8),
        error = AlertRed,
        onError = PureWhite,
        errorContainer = AlertRedContainer,
        onErrorContainer = Color(0xFF7F1D1D)
    )
    BlueAccent.OCEAN -> lightColorScheme(
        primary = OceanPrimary,
        onPrimary = PureWhite,
        primaryContainer = OceanPrimaryContainer,
        onPrimaryContainer = OceanOnPrimaryContainer,
        secondary = OceanSecondary,
        onSecondary = PureWhite,
        secondaryContainer = OceanSecondaryContainer,
        onSecondaryContainer = OceanPrimaryDark,
        background = Color(0xFFF1F9FC),
        onBackground = NavyInk,
        surface = PureWhite,
        onSurface = NavyInk,
        surfaceVariant = Color(0xFFE1F1F7),
        onSurfaceVariant = SlateInk,
        outline = Color(0xFFCAE3EE),
        outlineVariant = Color(0xFFDEEEF5),
        error = AlertRed,
        onError = PureWhite,
        errorContainer = AlertRedContainer,
        onErrorContainer = Color(0xFF7F1D1D)
    )
    BlueAccent.SKY -> lightColorScheme(
        primary = SkyPrimary,
        onPrimary = PureWhite,
        primaryContainer = SkyPrimaryContainer,
        onPrimaryContainer = SkyOnPrimaryContainer,
        secondary = SkySecondary,
        onSecondary = PureWhite,
        secondaryContainer = SkySecondaryContainer,
        onSecondaryContainer = SkyPrimaryDark,
        background = Color(0xFFF4F8FE),
        onBackground = NavyInk,
        surface = PureWhite,
        onSurface = NavyInk,
        surfaceVariant = Color(0xFFE5F0FD),
        onSurfaceVariant = SlateInk,
        outline = Color(0xFFD2E3F8),
        outlineVariant = Color(0xFFE2EEFC),
        error = AlertRed,
        onError = PureWhite,
        errorContainer = AlertRedContainer,
        onErrorContainer = Color(0xFF7F1D1D)
    )
}

private fun darkScheme(accent: BlueAccent) = when (accent) {
    BlueAccent.ROYAL -> darkColorScheme(
        primary = DarkRoyalPrimary,
        onPrimary = Color(0xFF062147),
        primaryContainer = DarkRoyalContainer,
        onPrimaryContainer = Color(0xFFD6E6FF),
        secondary = Color(0xFF6BA6FF),
        onSecondary = Color(0xFF062147),
        secondaryContainer = Color(0xFF1A355E),
        onSecondaryContainer = Color(0xFFDCEBFF),
        background = MidnightBackground,
        onBackground = FrostText,
        surface = MidnightSurface,
        onSurface = FrostText,
        surfaceVariant = MidnightSurfaceVariant,
        onSurfaceVariant = FrostMuted,
        outline = MidnightBorder,
        outlineVariant = Color(0xFF1F3052),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF450A0A)
    )
    BlueAccent.OCEAN -> darkColorScheme(
        primary = DarkOceanPrimary,
        onPrimary = Color(0xFF002D47),
        primaryContainer = DarkOceanContainer,
        onPrimaryContainer = Color(0xFFCDEFFF),
        secondary = Color(0xFF56C9D6),
        onSecondary = Color(0xFF002B30),
        secondaryContainer = Color(0xFF0E3E4A),
        onSecondaryContainer = Color(0xFFD0F6F9),
        background = Color(0xFF091620),
        onBackground = FrostText,
        surface = Color(0xFF0F202D),
        onSurface = FrostText,
        surfaceVariant = Color(0xFF173044),
        onSurfaceVariant = FrostMuted,
        outline = Color(0xFF23425A),
        outlineVariant = Color(0xFF1C354A),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF450A0A)
    )
    BlueAccent.SKY -> darkColorScheme(
        primary = DarkSkyPrimary,
        onPrimary = Color(0xFF06274D),
        primaryContainer = DarkSkyContainer,
        onPrimaryContainer = Color(0xFFD9EDFF),
        secondary = Color(0xFF7CB4FF),
        onSecondary = Color(0xFF06274D),
        secondaryContainer = Color(0xFF1A3A63),
        onSecondaryContainer = Color(0xFFE0F0FF),
        background = MidnightBackground,
        onBackground = FrostText,
        surface = MidnightSurface,
        onSurface = FrostText,
        surfaceVariant = MidnightSurfaceVariant,
        onSurfaceVariant = FrostMuted,
        outline = MidnightBorder,
        outlineVariant = Color(0xFF1F3052),
        error = Color(0xFFFCA5A5),
        onError = Color(0xFF450A0A)
    )
}

@Composable
fun StudyXTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    accent: BlueAccent = BlueAccent.ROYAL,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (darkTheme) darkScheme(accent) else lightScheme(accent)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = StudyXTypography,
        shapes = StudyXShapes,
        content = content
    )
}
