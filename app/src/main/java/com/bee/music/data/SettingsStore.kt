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
    val useLiquidGlass: Boolean = false,
    val showSeeAllButton: Boolean = true,
    val multipleArtistsSupport: Boolean = false,
    val multipleGenresSupport: Boolean = false,
    val cacheImages: Boolean = true,
    val useMediaStoreArtwork: Boolean = true,
    val gaplessPlayback: Boolean = false,
    val keepShuffleMode: Boolean = false,
    val lowerVolumeOnFocusLoss: Boolean = true,
    val autoPlay: Boolean = false,
    val automaticBackups: Boolean = false
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val BRIGHTNESS = stringPreferencesKey("brightness")
        val MATERIAL_YOU = booleanPreferencesKey("material_you")
        val EXTRA_DARK = booleanPreferencesKey("extra_dark")
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass")
        val SHOW_SEE_ALL = booleanPreferencesKey("show_see_all")
        val MULTI_ARTISTS = booleanPreferencesKey("multi_artists")
        val MULTI_GENRES = booleanPreferencesKey("multi_genres")
        val CACHE_IMAGES = booleanPreferencesKey("cache_images")
        val MEDIASTORE_ART = booleanPreferencesKey("mediastore_art")
        val GAPLESS = booleanPreferencesKey("gapless")
        val KEEP_SHUFFLE = booleanPreferencesKey("keep_shuffle")
        val FOCUS_DUCK = booleanPreferencesKey("focus_duck")
        val AUTO_PLAY = booleanPreferencesKey("auto_play")
        val AUTO_BACKUP = booleanPreferencesKey("auto_backup")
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
            useLiquidGlass = prefs[Keys.LIQUID_GLASS] ?: false,
            showSeeAllButton = prefs[Keys.SHOW_SEE_ALL] ?: true,
            multipleArtistsSupport = prefs[Keys.MULTI_ARTISTS] ?: false,
            multipleGenresSupport = prefs[Keys.MULTI_GENRES] ?: false,
            cacheImages = prefs[Keys.CACHE_IMAGES] ?: true,
            useMediaStoreArtwork = prefs[Keys.MEDIASTORE_ART] ?: true,
            gaplessPlayback = prefs[Keys.GAPLESS] ?: false,
            keepShuffleMode = prefs[Keys.KEEP_SHUFFLE] ?: false,
            lowerVolumeOnFocusLoss = prefs[Keys.FOCUS_DUCK] ?: true,
            autoPlay = prefs[Keys.AUTO_PLAY] ?: false,
            automaticBackups = prefs[Keys.AUTO_BACKUP] ?: false
        )
    }

    suspend fun setTheme(theme: BeeThemeType) = context.dataStore.edit { it[Keys.THEME] = theme.name }
    suspend fun setBrightness(mode: AppBrightnessMode) = context.dataStore.edit { it[Keys.BRIGHTNESS] = mode.name }
    suspend fun setMaterialYou(enabled: Boolean) = context.dataStore.edit { it[Keys.MATERIAL_YOU] = enabled }
    suspend fun setExtraDark(enabled: Boolean) = context.dataStore.edit { it[Keys.EXTRA_DARK] = enabled }
    suspend fun setLiquidGlass(enabled: Boolean) = context.dataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
    suspend fun setShowSeeAll(enabled: Boolean) = context.dataStore.edit { it[Keys.SHOW_SEE_ALL] = enabled }
    suspend fun setMultiArtists(enabled: Boolean) = context.dataStore.edit { it[Keys.MULTI_ARTISTS] = enabled }
    suspend fun setMultiGenres(enabled: Boolean) = context.dataStore.edit { it[Keys.MULTI_GENRES] = enabled }
    suspend fun setCacheImages(enabled: Boolean) = context.dataStore.edit { it[Keys.CACHE_IMAGES] = enabled }
    suspend fun setMediaStoreArt(enabled: Boolean) = context.dataStore.edit { it[Keys.MEDIASTORE_ART] = enabled }
    suspend fun setGapless(enabled: Boolean) = context.dataStore.edit { it[Keys.GAPLESS] = enabled }
    suspend fun setKeepShuffle(enabled: Boolean) = context.dataStore.edit { it[Keys.KEEP_SHUFFLE] = enabled }
    suspend fun setFocusDuck(enabled: Boolean) = context.dataStore.edit { it[Keys.FOCUS_DUCK] = enabled }
    suspend fun setAutoPlay(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_PLAY] = enabled }
    suspend fun setAutoBackup(enabled: Boolean) = context.dataStore.edit { it[Keys.AUTO_BACKUP] = enabled }
}
