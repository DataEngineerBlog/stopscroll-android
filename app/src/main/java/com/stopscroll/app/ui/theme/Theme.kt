package com.stopscroll.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.stopscroll.app.data.model.ThemePreference

// Calm "Digital Sanctuary" Palette — Sage Emerald & Deep Slate Teal
val SageEmerald = Color(0xFF10B981)
val MintGlow = Color(0xFF6EE7B7)
val DeepTeal = Color(0xFF0F2E2B)
val TealContainerDark = Color(0xFF17403B)
val TealContainerLight = Color(0xFFD9F3EA)
val WarmAmber = Color(0xFFD97706)
val SoftAmberLight = Color(0xFFFEF3C7)
val SoftAmberDark = Color(0xFF3E2D12)
val CalmBlue = Color(0xFF3B82F6)
val SoftRose = Color(0xFFE11D48)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF0D7A5F),
    onPrimary = Color.White,
    primaryContainer = TealContainerLight,
    onPrimaryContainer = Color(0xFF073B2E),
    secondary = Color(0xFF47635C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE2ECE9),
    onSecondaryContainer = Color(0xFF1D322D),
    tertiary = WarmAmber,
    onTertiary = Color.White,
    background = Color(0xFFF6F9F8),
    onBackground = Color(0xFF111C19),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111C19),
    surfaceVariant = Color(0xFFEBF1EF),
    onSurfaceVariant = Color(0xFF465651),
    outline = Color(0xFFC5D1CD),
    outlineVariant = Color(0xFFE0E8E5),
    error = Color(0xFFB91C1C),
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = MintGlow,
    onPrimary = Color(0xFF052E24),
    primaryContainer = TealContainerDark,
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFF9FBAB3),
    onSecondary = Color(0xFF132622),
    secondaryContainer = Color(0xFF1F322E),
    onSecondaryContainer = Color(0xFFCFE0DB),
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF3A2500),
    background = Color(0xFF0B1412),
    onBackground = Color(0xFFE7F0ED),
    surface = Color(0xFF121E1B),
    onSurface = Color(0xFFE7F0ED),
    surfaceVariant = Color(0xFF1B2B27),
    onSurfaceVariant = Color(0xFF9DB0AA),
    outline = Color(0xFF31443F),
    outlineVariant = Color(0xFF21312D),
    error = Color(0xFFFCA5A5),
    onError = Color(0xFF450A0A)
)

@Composable
fun StopScrollTheme(
    themePreference: ThemePreference = ThemePreference.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themePreference) {
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
        content = content
    )
}
