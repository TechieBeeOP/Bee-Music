package com.bee.music.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalLiquidGlass = staticCompositionLocalOf { false }

// Fallback Dynamic (Emerald / Sage)
private val DynamicDarkFallback = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF062112),
    primaryContainer = Color(0xFF1A3A2A),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF86EFAC),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFECFDF5),
    surface = Color(0xFF16201B),
    onSurface = Color(0xFFECFDF5),
    surfaceVariant = Color(0xFF1E2B24),
    onSurfaceVariant = Color(0xFF9FB5A8)
)

private val DynamicLightFallback = lightColorScheme(
    primary = Color(0xFF166534),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8DC),
    onPrimaryContainer = Color(0xFF0F291A),
    secondary = Color(0xFF15803D),
    background = Color(0xFFF7FBF8),
    onBackground = Color(0xFF131A16),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF131A16),
    surfaceVariant = Color(0xFFEAF2EC),
    onSurfaceVariant = Color(0xFF4B5C52)
)

// Fixed 5 themes
private val NeonLimeScheme = darkColorScheme(
    primary = Color(0xFFB8F000),
    onPrimary = Color(0xFF111600),
    primaryContainer = Color(0xFF2B3500),
    onPrimaryContainer = Color(0xFFE5FF80),
    secondary = Color(0xFFD4FF4D),
    background = Color(0xFF0C0E0A),
    onBackground = Color(0xFFF4F7EE),
    surface = Color(0xFF161A13),
    onSurface = Color(0xFFF4F7EE),
    surfaceVariant = Color(0xFF22281D),
    onSurfaceVariant = Color(0xFFA8B39C)
)

private val MinimalWhiteScheme = lightColorScheme(
    primary = Color(0xFF111111),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAEAEA),
    onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF444444),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF5A5A5A)
)

private val WarmTerracottaScheme = lightColorScheme(
    primary = Color(0xFFC85A2D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7DFD4),
    onPrimaryContainer = Color(0xFF3E1808),
    secondary = Color(0xFFD97B4A),
    background = Color(0xFFFDF6EE),
    onBackground = Color(0xFF2B1C14),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2B1C14),
    surfaceVariant = Color(0xFFF4E8DC),
    onSurfaceVariant = Color(0xFF70584A)
)

private val TealYellowScheme = darkColorScheme(
    primary = Color(0xFFFACC15),
    onPrimary = Color(0xFF1F1900),
    primaryContainer = Color(0xFF114242),
    onPrimaryContainer = Color(0xFFFEF08A),
    secondary = Color(0xFF2DD4BF),
    background = Color(0xFF0A1F20),
    onBackground = Color(0xFFECFEFF),
    surface = Color(0xFF122C2E),
    onSurface = Color(0xFFECFEFF),
    surfaceVariant = Color(0xFF1A3C3E),
    onSurfaceVariant = Color(0xFF96B8B8)
)

private val NavyCoralScheme = darkColorScheme(
    primary = Color(0xFFFF6B6B),
    onPrimary = Color(0xFF2A0707),
    primaryContainer = Color(0xFF253252),
    onPrimaryContainer = Color(0xFFFFD1D1),
    secondary = Color(0xFFFF8E8E),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF182238),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF23304D),
    onSurfaceVariant = Color(0xFF94A3B8)
)

@Composable
fun BeeMusicTheme(
    selectedTheme: BeeThemeType,
    brightnessMode: AppBrightnessMode,
    useMaterialYou: Boolean,
    useExtraDark: Boolean,
    useLiquidGlass: Boolean,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()

    // Rule: Brightness mode & Material You apply ONLY when selectedTheme == DYNAMIC
    val isDarkEffective = when (selectedTheme) {
        BeeThemeType.DYNAMIC -> when (brightnessMode) {
            AppBrightnessMode.LIGHT -> false
            AppBrightnessMode.DARK -> true
            AppBrightnessMode.SYSTEM -> systemDark
        }
        BeeThemeType.MINIMAL_WHITE, BeeThemeType.WARM_TERRACOTTA -> false
        BeeThemeType.NEON_LIME, BeeThemeType.TEAL_YELLOW, BeeThemeType.NAVY_CORAL -> true
    }

    var colorScheme: ColorScheme = when (selectedTheme) {
        BeeThemeType.DYNAMIC -> {
            if (useMaterialYou && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isDarkEffective) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (isDarkEffective) DynamicDarkFallback else DynamicLightFallback
            }
        }
        BeeThemeType.NEON_LIME -> NeonLimeScheme
        BeeThemeType.MINIMAL_WHITE -> MinimalWhiteScheme
        BeeThemeType.WARM_TERRACOTTA -> WarmTerracottaScheme
        BeeThemeType.TEAL_YELLOW -> TealYellowScheme
        BeeThemeType.NAVY_CORAL -> NavyCoralScheme
    }

    if (useExtraDark && isDarkEffective) {
        colorScheme = colorScheme.copy(
            background = Color.Black,
            surface = Color(0xFF0A0A0A)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = if (useLiquidGlass) {
                colorScheme.surface.copy(alpha = 0.65f).toArgb()
            } else {
                colorScheme.surface.toArgb()
            }
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !isDarkEffective
                isAppearanceLightNavigationBars = !isDarkEffective
            }
        }
    }

    CompositionLocalProvider(LocalLiquidGlass provides useLiquidGlass) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(),
            content = content
        )
    }
}
