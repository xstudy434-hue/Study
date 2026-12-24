package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Light Blue-and-White Surface System
val IceBackground = Color(0xFFF3F7FD)
val PureWhite = Color(0xFFFFFFFF)
val SoftBlueSurfaceVariant = Color(0xFFE6EFFB)
val SubtleBlueBorder = Color(0xFFD5E3F5)
val NavyInk = Color(0xFF0E1B33)
val SlateInk = Color(0xFF475B78)

// Royal Blue (Default)
val RoyalPrimary = Color(0xFF1565C0)
val RoyalPrimaryDark = Color(0xFF0D47A1)
val RoyalPrimaryContainer = Color(0xFFDCEBFF)
val RoyalOnPrimaryContainer = Color(0xFF082E63)
val RoyalSecondary = Color(0xFF2979FF)
val RoyalSecondaryContainer = Color(0xFFE3F0FF)

// Ocean Blue
val OceanPrimary = Color(0xFF0277BD)
val OceanPrimaryDark = Color(0xFF01579B)
val OceanPrimaryContainer = Color(0xFFD2F0FF)
val OceanOnPrimaryContainer = Color(0xFF003452)
val OceanSecondary = Color(0xFF0097A7)
val OceanSecondaryContainer = Color(0xFFD7F5F7)

// Azure Sky
val SkyPrimary = Color(0xFF1E88E5)
val SkyPrimaryDark = Color(0xFF1565C0)
val SkyPrimaryContainer = Color(0xFFDCF0FF)
val SkyOnPrimaryContainer = Color(0xFF0A3966)
val SkySecondary = Color(0xFF3B82F6)
val SkySecondaryContainer = Color(0xFFE4EEFF)

// Dark Mode Midnight Navy Surfaces
val MidnightBackground = Color(0xFF0B1324)
val MidnightSurface = Color(0xFF121D35)
val MidnightSurfaceVariant = Color(0xFF1B2B4B)
val MidnightBorder = Color(0xFF273B63)
val FrostText = Color(0xFFF1F5FB)
val FrostMuted = Color(0xFFA9BBD6)
val DarkRoyalPrimary = Color(0xFF7CB4FF)
val DarkRoyalContainer = Color(0xFF133A6E)
val DarkOceanPrimary = Color(0xFF6CD3FF)
val DarkOceanContainer = Color(0xFF0B415F)
val DarkSkyPrimary = Color(0xFF8CC8FF)
val DarkSkyContainer = Color(0xFF154475)

// Status Accents
val SuccessGreen = Color(0xFF0E9F6E)
val SuccessGreenContainer = Color(0xFFE3F7EF)
val WarningAmber = Color(0xFFD97706)
val WarningAmberContainer = Color(0xFFFEF3C7)
val AlertRed = Color(0xFFDC2626)
val AlertRedContainer = Color(0xFFFEE2E2)

// Subject Palette (Blue-harmonious editorial tones)
object SubjectPalette {
    val options: List<Pair<String, Color>> = listOf(
        "cobalt" to Color(0xFF1565C0),
        "azure" to Color(0xFF0284C7),
        "indigo" to Color(0xFF4F46E5),
        "teal" to Color(0xFF0D9488),
        "slate" to Color(0xFF475569)
    )

    fun colorFor(key: String): Color =
        options.firstOrNull { it.first.equals(key, ignoreCase = true) }?.second
            ?: Color(0xFF1565C0)

    fun colorForSubject(subject: String): Color {
        return when {
            subject.contains("Math", ignoreCase = true) -> Color(0xFF1565C0)
            subject.contains("Phys", ignoreCase = true) -> Color(0xFF0284C7)
            subject.contains("Chem", ignoreCase = true) -> Color(0xFF0D9488)
            subject.contains("Bio", ignoreCase = true) -> Color(0xFF0891B2)
            subject.contains("Eng", ignoreCase = true) -> Color(0xFF4F46E5)
            subject.contains("Comp", ignoreCase = true) || subject.contains("CS", ignoreCase = true) -> Color(0xFF2563EB)
            subject.contains("Hist", ignoreCase = true) -> Color(0xFF475569)
            else -> Color(0xFF1E88E5)
        }
    }
}
