
package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppThemeId
import com.example.data.model.BrightnessMode
import com.example.ui.theme.DynDarkBg
import com.example.ui.theme.DynMint
import com.example.ui.theme.LimeAccent
import com.example.ui.theme.LimeBg
import com.example.ui.theme.LimeCharcoal
import com.example.ui.theme.LocalBeeThemeSpec
import com.example.ui.theme.MonoBg
import com.example.ui.theme.MonoInk
import com.example.ui.theme.NavyBg
import com.example.ui.theme.NavyCoral
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.TealBg
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealYellow
import com.example.ui.theme.TerraAccent
import com.example.ui.theme.TerraBg
import com.example.ui.theme.TerraInk
import com.example.ui.viewmodel.BeeUiState

private val ThemeGlassBackground = Color(0xFFF1F8F8)
private val ThemeGlassSurface = Color(0xDFFFFFFF)
private val ThemeGlassHighlight = Color(0xF5FFFFFF)
private val ThemeGlassBorder = Color(0xBFFFFFFF)
private val ThemeGlassInk = Color(0xFF17282D)
private val ThemeGlassMuted = Color(0xFF60757A)

@Composable
fun ThemesColorsScreen(
    state: BeeUiState,
    onBack: () -> Unit,
    onSelectTheme: (AppThemeId) -> Unit,
    onSelectBrightness: (BrightnessMode) -> Unit,
    onToggleMaterialYou: (Boolean) -> Unit,
    onToggleAmoled: (Boolean) -> Unit,
    onToggleLiquidGlass: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = state.settings
    val dynamicUnlocked = settings.themeId.supportsBrightness
    val spec = LocalBeeThemeSpec.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFF9FFFF),
                        ThemeGlassBackground,
                        Color(0xFFEAF3F3)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ThemeGlassIconButton(
                onClick = onBack,
                testTag = "themes_back_button"
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = ThemeGlassInk
                )
            }

            Spacer(Modifier.width(12.dp))

            Column {
                Text(
                    "Themes & Colors",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ThemeGlassInk
                )
                Text(
                    "Six themes · One glass design",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeGlassMuted
                )
            }
        }

        Text(
            "Choose your preferred color palette",
            style = MaterialTheme.typography.bodyMedium,
            color = ThemeGlassMuted,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AppThemeId.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { themeId ->
                        ThemeSwatchCard(
                            themeId = themeId,
                            selected = settings.themeId == themeId,
                            onClick = { onSelectTheme(themeId) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(ThemeGlassSurface)
                .border(
                    1.dp,
                    ThemeGlassBorder,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Dynamic Controls",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeGlassInk
                    )
                    Text(
                        "Available only with Dynamic theme",
                        style = MaterialTheme.typography.bodySmall,
                        color = ThemeGlassMuted
                    )
                }

                if (!dynamicUnlocked) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFEAF1F1))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = ThemeGlassMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "Locked",
                            style = MaterialTheme.typography.labelSmall,
                            color = ThemeGlassMuted
                        )
                    }
                }
            }

            if (!dynamicUnlocked) {
                Text(
                    "${settings.themeId.displayName} uses its fixed color palette. Switch to Dynamic to adjust these options.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeGlassMuted
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!dynamicUnlocked) {
                            Modifier
                                .background(
                                    Color(0xFFEAF0F0).copy(alpha = 0.45f),
                                    RoundedCornerShape(16.dp)
                                )
                        } else {
                            Modifier
                        }
                    )
                    .padding(4.dp)
            ) {
                Text(
                    "Brightness",
                    style = MaterialTheme.typography.labelLarge,
                    color = ThemeGlassInk
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BrightnessMode.entries.forEach { mode ->
                        val selected = settings.brightnessMode == mode

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (selected && dynamicUnlocked) {
                                        spec.primary
                                    } else {
                                        Color(0xFFEAF1F1)
                                    }
                                )
                                .clickable(enabled = dynamicUnlocked) {
                                    onSelectBrightness(mode)
                                }
                                .testTag("brightness_${mode.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected && dynamicUnlocked) {
                                    spec.onPrimary
                                } else {
                                    ThemeGlassInk
                                }
                            )
                        }
                    }
                }
            }

            ThemeSettingSwitch(
                title = "Material You",
                description = "Pull wallpaper accent colors on Android 12+",
                checked = settings.materialYouEnabled,
                enabled = dynamicUnlocked,
                testTag = "material_you_switch",
                onCheckedChange = onToggleMaterialYou
            )

            ThemeSettingSwitch(
                title = "Extra Dark (AMOLED)",
                description = "Use pure true-black backgrounds in dark mode",
                checked = settings.extraDarkAmoled,
                enabled = dynamicUnlocked,
                testTag = "amoled_switch",
                onCheckedChange = onToggleAmoled
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(ThemeGlassSurface)
                .border(
                    1.dp,
                    ThemeGlassBorder,
                    RoundedCornerShape(24.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(ThemeGlassHighlight)
                    .border(
                        1.dp,
                        ThemeGlassBorder,
                        RoundedCornerShape(15.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = spec.primary,
                    modifier = Modifier.size(23.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    "Liquid Glass",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ThemeGlassInk
                )
                Text(
                    "Frosted glass surfaces are used across all six themes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ThemeGlassMuted
                )
            }

            Switch(
                checked = settings.liquidGlassEnabled,
                onCheckedChange = onToggleLiquidGlass,
                modifier = Modifier.testTag("liquid_glass_switch")
            )
        }

        Spacer(Modifier.height(80.dp))
    }
}

@Composable
private fun ThemeSettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = ThemeGlassInk
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = ThemeGlassMuted
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ThemeGlassIconButton(
    onClick: () -> Unit,
    testTag: String? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(15.dp))
            .background(ThemeGlassSurface)
            .border(
                1.dp,
                ThemeGlassBorder,
                RoundedCornerShape(15.dp)
            )
            .clickable(onClick = onClick)
            .then(
                if (testTag != null) {
                    Modifier.testTag(testTag)
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun ThemeSwatchCard(
    themeId: AppThemeId,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spec = LocalBeeThemeSpec.current

    val (bg, c1, c2) = when (themeId) {
        AppThemeId.DYNAMIC -> Triple(
            DynDarkBg,
            DynMint,
            Color(0xFF1F352E)
        )

        AppThemeId.NEON_LIME -> Triple(
            LimeBg,
            LimeAccent,
            LimeCharcoal
        )

        AppThemeId.MINIMAL_WHITE -> Triple(
            MonoBg,
            MonoInk,
            Color(0xFFE5E7EB)
        )

        AppThemeId.WARM_TERRACOTTA -> Triple(
            TerraBg,
            TerraAccent,
            TerraInk
        )

        AppThemeId.TEAL_YELLOW -> Triple(
            TealBg,
            TealPrimary,
            TealYellow
        )

        AppThemeId.NAVY_CORAL -> Triple(
            NavyBg,
            NavyPrimary,
            NavyCoral
        )
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(ThemeGlassSurface)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) spec.primary else ThemeGlassBorder,
                shape = RoundedCornerShape(22.dp)
            )
            .clickable(onClick = onClick)
            .padding(10.dp)
            .testTag("theme_card_${themeId.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.55f),
                    RoundedCornerShape(16.dp)
                )
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(c1)
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.5f),
                            CircleShape
                        )
                )

                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(c2)
                        .border(
                            1.dp,
                            Color.White.copy(alpha = 0.5f),
                            CircleShape
                        )
                )
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(25.dp)
                        .clip(CircleShape)
                        .background(ThemeGlassHighlight)
                        .border(
                            1.dp,
                            ThemeGlassBorder,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = spec.primary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Text(
            themeId.displayName,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold
            ),
            color = ThemeGlassInk,
            maxLines = 1
        )

        Text(
            text = if (themeId == AppThemeId.DYNAMIC) {
                "Adaptive colors"
            } else {
                "Color palette"
            },
            style = MaterialTheme.typography.labelSmall,
            color = ThemeGlassMuted,
            maxLines = 1
        )
    }
}
