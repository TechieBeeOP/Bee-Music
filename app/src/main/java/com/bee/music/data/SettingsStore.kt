package com.bee.music.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bee.music.ui.theme.AppBrightnessMode
import com.bee.music.ui.theme.BeeThemeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bee_music_settings")

data class BeeSettings(
    val selectedTheme: BeeThemeType = BeeThemeType.DYNAMIC,
    val brightnessMode: AppBrightnessMode = AppBrightnessMode.LIGHT,
    val useMaterialYou: Boolean = true,
    val useExtraDark: Boolean = false,
    val useLiquidGlass: Boolean = false
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val BRIGHTNESS = stringPreferencesKey("brightness")
        val MATERIAL_YOU = booleanPreferencesKey("material_you")
        val EXTRA_DARK = booleanPreferencesKey("extra_dark")
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass")
    }

    val settingsFlow: Flow<BeeSettings> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME]?.let { runCatching { BeeThemeType.valueOf(it) }.getOrNull() }
            ?: BeeThemeType.DYNAMIC
        val brightness = prefs[Keys.BRIGHTNESS]?.let { runCatching { AppBrightnessMode.valueOf(it) }.getOrNull() }
            ?: AppBrightnessMode.LIGHT

        BeeSettings(
            selectedTheme = theme,
            brightnessMode = brightness,
            useMaterialYou = prefs[Keys.MATERIAL_YOU] ?: true,
            useExtraDark = prefs[Keys.EXTRA_DARK] ?: false,
            useLiquidGlass = prefs[Keys.LIQUID_GLASS] ?: false
        )
    }

    suspend fun setTheme(theme: BeeThemeType) = context.dataStore.edit { it[Keys.THEME] = theme.name }
    suspend fun setBrightness(mode: AppBrightnessMode) = context.dataStore.edit { it[Keys.BRIGHTNESS] = mode.name }
    suspend fun setMaterialYou(enabled: Boolean) = context.dataStore.edit { it[Keys.MATERIAL_YOU] = enabled }
    suspend fun setExtraDark(enabled: Boolean) = context.dataStore.edit { it[Keys.EXTRA_DARK] = enabled }
    suspend fun setLiquidGlass(enabled: Boolean) = context.dataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
}
