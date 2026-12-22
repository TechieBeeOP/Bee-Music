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

private val DynamicDarkFallback = darkColorScheme(
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF062112),
    primaryContainer = Color(0xFF1A3A2A),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = Color(0xFF86EFAC),
    secondaryContainer = Color(0xFF1A3A2A),
    onSecondaryContainer = Color(0xFFD1FAE5),
    background = Color(0xFF0F1512),
    onBackground = Color(0xFFECFDF5),
    surface = Color(0xFF16201B),
    onSurface = Color(0xFFECFDF5),
    surfaceVariant = Color(0xFF1E2B24),
    onSurfaceVariant = Color(0xFF9FB5A8),
    surfaceContainer = Color(0xFF16201B),
    surfaceContainerHigh = Color(0xFF1E2B24),
    surfaceContainerLowest = Color(0xFF0F1512)
)

private val DynamicLightFallback = lightColorScheme(
    primary = Color(0xFF166534),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E8DC),
    onPrimaryContainer = Color(0xFF0F291A),
    secondary = Color(0xFF15803D),
    secondaryContainer = Color(0xFFD7E8DC),
    onSecondaryContainer = Color(0xFF0F291A),
    background = Color(0xFFF7FBF8),
    onBackground = Color(0xFF131A16),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF131A16),
    surfaceVariant = Color(0xFFEAF2EC),
    onSurfaceVariant = Color(0xFF4B5C52),
    surfaceContainer = Color(0xFFEFF6F1),
    surfaceContainerHigh = Color(0xFFE4EFE7),
    surfaceContainerLowest = Color(0xFFFFFFFF)
)

// Fixed 5 themes — ALL Light (White) base with unique accents
private val NeonLimeScheme = lightColorScheme(
    primary = Color(0xFF4D7C0F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFECFCCB),
    onPrimaryContainer = Color(0xFF1A2E05),
    secondary = Color(0xFF65A30D),
    secondaryContainer = Color(0xFFD9F99D),
    onSecondaryContainer = Color(0xFF1A2E05),
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF11140E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF11140E),
    surfaceVariant = Color(0xFFF2F5EE),
    onSurfaceVariant = Color(0xFF4B5543),
    surfaceContainer = Color(0xFFF7FAF2),
    surfaceContainerHigh = Color(0xFFEEF4E6),
    surfaceContainerLowest = Color(0xFFFFFFFF)
)

private val MinimalWhiteScheme = lightColorScheme(
    primary = Color(0xFF111111),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAEAEA),
    onPrimaryContainer = Color(0xFF111111),
    secondary = Color(0xFF444444),
    secondaryContainer = Color(0xFFE5E5E5),
    onSecondaryContainer = Color(0xFF111111),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF5A5A5A),
    surfaceContainer = Color(0xFFF7F7F7),
    surfaceContainerHigh = Color(0xFFEEEEEE),
    surfaceContainerLowest = Color(0xFFFFFFFF)
)

private val WarmTerracottaScheme = lightColorScheme(
    primary = Color(0xFFC85A2D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF7DFD4),
    onPrimaryContainer = Color(0xFF3E1808),
    secondary = Color(0xFFD97B4A),
    secondaryContainer = Color(0xFFF5D8CA),
    onSecondaryContainer = Color(0xFF3E1808),
    background = Color(0xFFFFFBF7),
    onBackground = Color(0xFF2B1C14),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2B1C14),
    surfaceVariant = Color(0xFFF6ECE3),
    onSurfaceVariant = Color(0xFF70584A),
    surfaceContainer = Color(0xFFFCF3EC),
    surfaceContainerHigh = Color(0xFFF5E6DA),
    surfaceContainerLowest = Color(0xFFFFFFFF)
)

private val TealYellowScheme = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFEF08A),
    onPrimaryContainer = Color(0xFF1F1900),
    secondary = Color(0xFFCA8A04),
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF0F3D3A),
    background = Color(0xFFFBFEFD),
    onBackground = Color(0xFF0E1F1E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0E1F1E),
    surfaceVariant = Color(0xFFEEF5F4),
    onSurfaceVariant = Color(0xFF476361),
    surfaceContainer = Color(0xFFF3F9F8),
    surfaceContainerHigh = Color(0xFFE6F2F0),
    surfaceContainerLowest = Color(0xFFFFFFFF)
)

private val NavyCoralScheme = lightColorScheme(
    primary = Color(0xFFE11D48),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E6),
    onPrimaryContainer = Color(0xFF4C0519),
    secondary = Color(0xFF1E3A8A),
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = Color(0xFF172554),
    background = Color(0xFFFDFDFF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainer = Color(0xFFF4F6FB),
    surfaceContainerHigh = Color(0xFFE8EDF7),
    surfaceContainerLowest = Color(0xFFFFFFFF)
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

    // ONLY Dynamic can be dark/light/system; all 5 fixed themes are Light (White)
    val isDarkEffective = when (selectedTheme) {
        BeeThemeType.DYNAMIC -> when (brightnessMode) {
            AppBrightnessMode.LIGHT -> false
            AppBrightnessMode.DARK -> true
            AppBrightnessMode.SYSTEM -> systemDark
        }
        else -> false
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
            surface = Color(0xFF0A0A0A),
            surfaceContainer = Color(0xFF0A0A0A),
            surfaceContainerLowest = Color.Black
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
