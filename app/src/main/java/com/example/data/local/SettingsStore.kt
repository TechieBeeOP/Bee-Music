package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeId
import com.example.data.model.BrightnessMode
import com.example.data.model.EqPresetOption
import com.example.data.model.EqSettings
import com.example.data.model.PlaylistSortOption
import com.example.data.model.ReverbPresetOption
import com.example.data.model.SongSortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.beeSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "bee_music_settings")

class SettingsStore(private val context: Context) {

  private object Keys {
    val THEME_ID = stringPreferencesKey("theme_id")
    val BRIGHTNESS_MODE = stringPreferencesKey("brightness_mode")
    val MATERIAL_YOU = booleanPreferencesKey("material_you_enabled")
    val EXTRA_DARK_AMOLED = booleanPreferencesKey("extra_dark_amoled")
    val LIQUID_GLASS = booleanPreferencesKey("liquid_glass_enabled")
    val MIN_DURATION_SEC = intPreferencesKey("min_duration_sec")
    val GAPLESS = booleanPreferencesKey("gapless_playback")
    val FADE_ON_PAUSE = booleanPreferencesKey("fade_on_pause")
    val REPLAY_GAIN = booleanPreferencesKey("replay_gain_enabled")
    val SHOW_ALBUM_ART = booleanPreferencesKey("show_album_art")
    val PLAYLIST_GRID_MODE = booleanPreferencesKey("playlist_grid_mode")
    val PLAYLIST_SORT = stringPreferencesKey("playlist_sort")
    val SONG_SORT = stringPreferencesKey("song_sort")
    val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
    val EQ_PRESET = stringPreferencesKey("eq_preset")
    val EQ_BANDS = stringPreferencesKey("eq_bands")
    val EQ_BASS = intPreferencesKey("eq_bass_percent")
    val EQ_VIRTUALIZER = intPreferencesKey("eq_virtualizer_percent")
    val EQ_REVERB = stringPreferencesKey("eq_reverb")
  }

  val settingsFlow: Flow<AppSettings> = context.beeSettingsDataStore.data.map { prefs ->
    val themeId = prefs[Keys.THEME_ID]?.let { name ->
      AppThemeId.entries.firstOrNull { it.name == name }
    } ?: AppThemeId.DYNAMIC

    val brightness = prefs[Keys.BRIGHTNESS_MODE]?.let { name ->
      BrightnessMode.entries.firstOrNull { it.name == name }
    } ?: BrightnessMode.DARK

    val playlistSort = prefs[Keys.PLAYLIST_SORT]?.let { name ->
      PlaylistSortOption.entries.firstOrNull { it.name == name }
    } ?: PlaylistSortOption.NAME_ASC

    val songSort = prefs[Keys.SONG_SORT]?.let { name ->
      SongSortOption.entries.firstOrNull { it.name == name }
    } ?: SongSortOption.TITLE_ASC

    val eqPreset = prefs[Keys.EQ_PRESET]?.let { name ->
      EqPresetOption.entries.firstOrNull { it.name == name }
    } ?: EqPresetOption.NORMAL

    val reverb = prefs[Keys.EQ_REVERB]?.let { name ->
      ReverbPresetOption.entries.firstOrNull { it.name == name }
    } ?: ReverbPresetOption.NONE

    val rawBands = prefs[Keys.EQ_BANDS]
    val bands = rawBands
      ?.split(",")
      ?.mapNotNull { it.trim().toIntOrNull()?.coerceIn(-12, 12) }
      ?.takeIf { it.size == 5 }
      ?: eqPreset.bandsDb

    AppSettings(
      themeId = themeId,
      brightnessMode = brightness,
      materialYouEnabled = prefs[Keys.MATERIAL_YOU] ?: false,
      extraDarkAmoled = prefs[Keys.EXTRA_DARK_AMOLED] ?: false,
      liquidGlassEnabled = prefs[Keys.LIQUID_GLASS] ?: true,
      minDurationSec = prefs[Keys.MIN_DURATION_SEC] ?: 15,
      gaplessPlayback = prefs[Keys.GAPLESS] ?: true,
      fadeOnPause = prefs[Keys.FADE_ON_PAUSE] ?: true,
      replayGainEnabled = prefs[Keys.REPLAY_GAIN] ?: false,
      showAlbumArt = prefs[Keys.SHOW_ALBUM_ART] ?: true,
      playlistGridMode = prefs[Keys.PLAYLIST_GRID_MODE] ?: true,
      playlistSort = playlistSort,
      songSort = songSort,
      eq = EqSettings(
        enabled = prefs[Keys.EQ_ENABLED] ?: true,
        preset = eqPreset,
        bandLevelsDb = bands,
        bassBoostPercent = (prefs[Keys.EQ_BASS] ?: 0).coerceIn(0, 100),
        virtualizerPercent = (prefs[Keys.EQ_VIRTUALIZER] ?: 0).coerceIn(0, 100),
        reverb = reverb
      )
    )
  }

  suspend fun setTheme(themeId: AppThemeId) {
    context.beeSettingsDataStore.edit { it[Keys.THEME_ID] = themeId.name }
  }

  suspend fun setBrightnessMode(mode: BrightnessMode) {
    context.beeSettingsDataStore.edit { it[Keys.BRIGHTNESS_MODE] = mode.name }
  }

  suspend fun setMaterialYou(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.MATERIAL_YOU] = enabled }
  }

  suspend fun setExtraDarkAmoled(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.EXTRA_DARK_AMOLED] = enabled }
  }

  suspend fun setLiquidGlass(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.LIQUID_GLASS] = enabled }
  }

  suspend fun setMinDurationSec(seconds: Int) {
    context.beeSettingsDataStore.edit { it[Keys.MIN_DURATION_SEC] = seconds.coerceIn(0, 120) }
  }

  suspend fun setGapless(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.GAPLESS] = enabled }
  }

  suspend fun setFadeOnPause(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.FADE_ON_PAUSE] = enabled }
  }

  suspend fun setReplayGain(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.REPLAY_GAIN] = enabled }
  }

  suspend fun setShowAlbumArt(enabled: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.SHOW_ALBUM_ART] = enabled }
  }

  suspend fun setPlaylistGridMode(grid: Boolean) {
    context.beeSettingsDataStore.edit { it[Keys.PLAYLIST_GRID_MODE] = grid }
  }

  suspend fun setPlaylistSort(sort: PlaylistSortOption) {
    context.beeSettingsDataStore.edit { it[Keys.PLAYLIST_SORT] = sort.name }
  }

  suspend fun setSongSort(sort: SongSortOption) {
    context.beeSettingsDataStore.edit { it[Keys.SONG_SORT] = sort.name }
  }

  suspend fun saveEq(eq: EqSettings) {
    context.beeSettingsDataStore.edit { prefs ->
      prefs[Keys.EQ_ENABLED] = eq.enabled
      prefs[Keys.EQ_PRESET] = eq.preset.name
      prefs[Keys.EQ_BANDS] = eq.bandLevelsDb.joinToString(",")
      prefs[Keys.EQ_BASS] = eq.bassBoostPercent.coerceIn(0, 100)
      prefs[Keys.EQ_VIRTUALIZER] = eq.virtualizerPercent.coerceIn(0, 100)
      prefs[Keys.EQ_REVERB] = eq.reverb.name
    }
  }
}
