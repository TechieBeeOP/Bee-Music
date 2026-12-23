package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.BeeMusicDatabase
import com.example.data.local.LibraryMetaRepository
import com.example.data.local.SettingsStore
import com.example.data.model.AlbumItem
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeId
import com.example.data.model.ArtistItem
import com.example.data.model.BrightnessMode
import com.example.data.model.CustomPlaylist
import com.example.data.model.EqPresetOption
import com.example.data.model.FolderItem
import com.example.data.model.LyricLine
import com.example.data.model.PlaybackSnapshot
import com.example.data.model.PlaylistSortOption
import com.example.data.model.ReverbPresetOption
import com.example.data.model.SmartPlaylistType
import com.example.data.model.Song
import com.example.data.model.SongMeta
import com.example.data.model.SongSortOption
import com.example.data.model.parseLrcLyrics
import com.example.data.repository.MediaStoreRepository
import com.example.playback.AudioEffectsController
import com.example.playback.PlaybackController
import com.example.ui.theme.AlbumColorExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class BeeUiState(
  val songs: List<Song> = emptyList(),
  val folders: List<FolderItem> = emptyList(),
  val albums: List<AlbumItem> = emptyList(),
  val artists: List<ArtistItem> = emptyList(),
  val customPlaylists: List<CustomPlaylist> = emptyList(),
  val songMetaMap: Map<Long, SongMeta> = emptyMap(),
  val settings: AppSettings = AppSettings(),
  val playback: PlaybackSnapshot = PlaybackSnapshot(),
  val currentLyrics: List<LyricLine> = emptyList(),
  val albumTint: Color? = null,
  val volumeFraction: Float = 0.6f,
  val isScanning: Boolean = false,
  val hasAudioPermission: Boolean = false,
  val statusMessage: String? = null
) {
  val favoritesCount: Int get() = songMetaMap.values.count { it.isFavorite }

  fun isFavorite(songId: Long): Boolean = songMetaMap[songId]?.isFavorite == true

  fun songsForSmartPlaylist(type: SmartPlaylistType): List<Song> {
    val byId = songs.associateBy { it.id }
    return when (type) {
      SmartPlaylistType.FAVORITES ->
        songMetaMap.values.filter { it.isFavorite }.mapNotNull { byId[it.songId] }
      SmartPlaylistType.RECENTLY_PLAYED ->
        songMetaMap.values.filter { it.lastPlayedMs > 0L }
          .sortedByDescending { it.lastPlayedMs }
          .mapNotNull { byId[it.songId] }
      SmartPlaylistType.LAST_ADDED ->
        songs.sortedByDescending { it.dateAddedSec }
      SmartPlaylistType.MOST_PLAYED ->
        songMetaMap.values.filter { it.playCount > 0 }
          .sortedByDescending { it.playCount }
          .mapNotNull { byId[it.songId] }
      SmartPlaylistType.HISTORY ->
        songMetaMap.values.filter { it.lastPlayedMs > 0L }
          .sortedByDescending { it.lastPlayedMs }
          .mapNotNull { byId[it.songId] }
    }
  }

  fun songsForCustomPlaylist(playlistId: Long): List<Song> {
    val pl = customPlaylists.firstOrNull { it.id == playlistId } ?: return emptyList()
    val byId = songs.associateBy { it.id }
    return pl.songIds.mapNotNull { byId[it] }
  }

  fun songsForFolder(folderPath: String): List<Song> =
    songs.filter { it.folderPath == folderPath }

  fun sortedSongs(list: List<Song>): List<Song> = when (settings.songSort) {
    SongSortOption.TITLE_ASC -> list.sortedBy { it.title.lowercase() }
    SongSortOption.TITLE_DESC -> list.sortedByDescending { it.title.lowercase() }
    SongSortOption.DATE_ADDED_DESC -> list.sortedByDescending { it.dateAddedSec }
    SongSortOption.ARTIST_ASC -> list.sortedBy { it.artist.lowercase() }
    SongSortOption.DURATION_DESC -> list.sortedByDescending { it.durationMs }
  }

  fun sortedCustomPlaylists(): List<CustomPlaylist> = when (settings.playlistSort) {
    PlaylistSortOption.NAME_ASC -> customPlaylists.sortedWith(
      compareByDescending<CustomPlaylist> { it.isPinned }.thenBy { it.name.lowercase() }
    )
    PlaylistSortOption.NAME_DESC -> customPlaylists.sortedWith(
      compareByDescending<CustomPlaylist> { it.isPinned }.thenByDescending { it.name.lowercase() }
    )
    PlaylistSortOption.COUNT_DESC -> customPlaylists.sortedWith(
      compareByDescending<CustomPlaylist> { it.isPinned }.thenByDescending { it.songIds.size }
    )
    PlaylistSortOption.RECENT -> customPlaylists.sortedWith(
      compareByDescending<CustomPlaylist> { it.isPinned }.thenByDescending { it.createdAtMs }
    )
  }
}

class BeeMusicViewModel(application: Application) : AndroidViewModel(application) {
  private val settingsStore = SettingsStore(application)
  private val mediaRepo = MediaStoreRepository(application)
  private val metaRepo = LibraryMetaRepository(BeeMusicDatabase.getInstance(application).dao())
  private val audioManager = application.getSystemService(Context.AUDIO_SERVICE) as AudioManager

  private val playbackController = PlaybackController(application) { songId ->
    viewModelScope.launch { metaRepo.recordSongPlay(songId) }
  }

  private val _songs = MutableStateFlow<List<Song>>(emptyList())
  private val _isScanning = MutableStateFlow(false)
  private val _hasPermission = MutableStateFlow(false)
  private val _albumTint = MutableStateFlow<Color?>(null)
  private val _currentLyrics = MutableStateFlow<List<LyricLine>>(emptyList())
  private val _volumeFraction = MutableStateFlow(readCurrentVolume())
  private val _statusMessage = MutableStateFlow<String?>(null)
  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private var lastLoadedArtId: Long = -1L
  private var lastLoadedLyricsId: Long = -1L

  val uiState: StateFlow<BeeUiState> = combine(
    combine(_songs, metaRepo.playlists, metaRepo.songMetaMap) { s, p, m -> Triple(s, p, m) },
    combine(settingsStore.settingsFlow, playbackController.snapshot) { st, pb -> st to pb },
    combine(_albumTint, _currentLyrics, _volumeFraction) { t, l, v -> Triple(t, l, v) },
    combine(_isScanning, _hasPermission, _statusMessage) { sc, hp, msg -> Triple(sc, hp, msg) }
  ) { (songs, playlists, metaMap), (settings, playback), (tint, lyrics, vol), (scanning, hasPerm, msg) ->
    BeeUiState(
      songs = songs,
      folders = mediaRepo.buildFolders(songs),
      albums = mediaRepo.buildAlbums(songs),
      artists = mediaRepo.buildArtists(songs),
      customPlaylists = playlists,
      songMetaMap = metaMap,
      settings = settings,
      playback = playback,
      currentLyrics = lyrics,
      albumTint = tint,
      volumeFraction = vol,
      isScanning = scanning,
      hasAudioPermission = hasPerm,
      statusMessage = msg
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5_000L),
    initialValue = BeeUiState(volumeFraction = _volumeFraction.value)
  )

  init {
    playbackController.connect()
    viewModelScope.launch {
      playbackController.snapshot.collect { snap ->
        val song = snap.currentSong
        if (song == null) {
          lastLoadedArtId = -1L
          lastLoadedLyricsId = -1L
          _albumTint.value = null
          _currentLyrics.value = emptyList()
          return@collect
        }
        if (song.id != lastLoadedArtId) {
          lastLoadedArtId = song.id
          _albumTint.value = null
          _albumTint.value = withContext(Dispatchers.IO) {
            AlbumColorExtractor.extractDominantColor(getApplication(), song.albumArtUri)
          }
        }
        if (song.id != lastLoadedLyricsId) {
          lastLoadedLyricsId = song.id
          loadLyricsForSong(song)
        }
      }
    }
  }

  private suspend fun loadLyricsForSong(song: Song) {
    val saved = uiState.value.songMetaMap[song.id]?.rawLyrics
    if (!saved.isNullOrBlank()) {
      _currentLyrics.value = parseLrcLyrics(saved)
      return
    }
    val companion = withContext(Dispatchers.IO) {
      runCatching { mediaRepo.readCompanionLrc(song) }.getOrNull()
    }
    _currentLyrics.value = if (!companion.isNullOrBlank()) parseLrcLyrics(companion) else emptyList()
  }

  fun onPermissionResult(granted: Boolean) {
    _hasPermission.value = granted
    if (granted) rescanLibrary()
  }

  fun rescanLibrary() {
    viewModelScope.launch {
      _isScanning.value = true
      val minSec = uiState.value.settings.minDurationSec
      val scanned = withContext(Dispatchers.IO) {
        mediaRepo.scanAudioLibrary(minSec)
      }
      _songs.value = scanned
      _isScanning.value = false
      _statusMessage.value = "Scanned ${scanned.size} songs"
    }
  }

  fun updateSearchQuery(query: String) {
    _searchQuery.value = query
  }

  fun clearStatusMessage() {
    _statusMessage.value = null
  }

  fun playSongs(songs: List<Song>, startIndex: Int = 0, shuffle: Boolean = false) {
    if (songs.isEmpty()) {
      _statusMessage.value = "No songs to play here yet"
      return
    }
    playbackController.playQueue(songs, startIndex, shuffle)
  }

  fun playSongFromList(song: Song, contextList: List<Song>) {
    val idx = contextList.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
    playSongs(contextList, idx, shuffle = false)
  }

  fun togglePlayPause() = playbackController.togglePlayPause()
  fun seekTo(positionMs: Long) = playbackController.seekTo(positionMs)
  fun next() = playbackController.next()
  fun previous() = playbackController.previous()
  fun toggleShuffle() = playbackController.toggleShuffle()
  fun cycleRepeatMode() = playbackController.cycleRepeatMode()
  fun cyclePlaybackSpeed() = playbackController.cyclePlaybackSpeed()

  fun playNext(song: Song) {
    playbackController.playNext(song)
    _statusMessage.value = "Added to play next"
  }

  fun addToQueue(song: Song) {
    playbackController.addToQueue(song)
    _statusMessage.value = "Added to queue"
  }

  fun removeFromQueue(index: Int) = playbackController.removeFromQueue(index)
  fun jumpToQueueIndex(index: Int) = playbackController.jumpToQueueIndex(index)
  fun moveQueueItem(from: Int, to: Int) = playbackController.moveQueueItem(from, to)
  fun setSleepTimerMinutes(minutes: Int) = playbackController.setSleepTimerMinutes(minutes)
  fun toggleSleepAfterTrack() = playbackController.toggleSleepAfterTrack()

  fun setVolumeFraction(fraction: Float) {
    val clamped = fraction.coerceIn(0f, 1f)
    _volumeFraction.value = clamped
    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    val target = (clamped * maxVol).toInt().coerceIn(0, maxVol)
    runCatching { audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0) }
  }

  fun refreshVolume() {
    _volumeFraction.value = readCurrentVolume()
  }

  private fun readCurrentVolume(): Float {
    val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
    val curVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    return curVol.toFloat() / maxVol.toFloat()
  }

  fun toggleFavorite(songId: Long) {
    viewModelScope.launch { metaRepo.toggleFavorite(songId) }
  }

  fun createPlaylist(name: String, initialSongIds: List<Long> = emptyList()) {
    viewModelScope.launch {
      val id = metaRepo.createPlaylist(name, initialSongIds)
      if (id > 0L) _statusMessage.value = "Created playlist"
    }
  }

  fun renamePlaylist(id: Long, newName: String) {
    viewModelScope.launch { metaRepo.renamePlaylist(id, newName) }
  }

  fun togglePinPlaylist(id: Long, currentPinned: Boolean) {
    viewModelScope.launch { metaRepo.togglePinPlaylist(id, !currentPinned) }
  }

  fun deletePlaylist(id: Long) {
    viewModelScope.launch { metaRepo.deletePlaylist(id) }
  }

  fun addSongToPlaylist(playlistId: Long, songId: Long) {
    viewModelScope.launch {
      metaRepo.addSongToPlaylist(playlistId, songId)
      _statusMessage.value = "Added to playlist"
    }
  }

  fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
    viewModelScope.launch { metaRepo.removeSongFromPlaylist(playlistId, songId) }
  }

  fun saveLyrics(songId: Long, rawLyrics: String) {
    viewModelScope.launch {
      metaRepo.saveLyrics(songId, rawLyrics)
      if (uiState.value.playback.currentSong?.id == songId) {
        _currentLyrics.value = parseLrcLyrics(rawLyrics)
      }
      _statusMessage.value = "Lyrics saved"
    }
  }

  fun importLyricsFromUri(songId: Long, uri: Uri) {
    viewModelScope.launch {
      val text = withContext(Dispatchers.IO) {
        runCatching {
          getApplication<Application>().contentResolver.openInputStream(uri)
            ?.bufferedReader(Charsets.UTF_8)
            ?.readText()
        }.getOrNull()
      }
      if (!text.isNullOrBlank()) {
        saveLyrics(songId, text)
      } else {
        _statusMessage.value = "Could not read lyrics file"
      }
    }
  }

  fun setTheme(themeId: AppThemeId) {
    viewModelScope.launch {
      settingsStore.setTheme(themeId)
      if (!themeId.supportsMaterialYou) {
        settingsStore.setMaterialYou(false)
      }
      if (!themeId.supportsAmoled) {
        settingsStore.setExtraDarkAmoled(false)
      }
    }
  }

  fun setBrightnessMode(mode: BrightnessMode) {
    if (!uiState.value.settings.themeId.supportsBrightness) return
    viewModelScope.launch { settingsStore.setBrightnessMode(mode) }
  }

  fun setMaterialYou(enabled: Boolean) {
    if (!uiState.value.settings.themeId.supportsMaterialYou) return
    viewModelScope.launch { settingsStore.setMaterialYou(enabled) }
  }

  fun setExtraDarkAmoled(enabled: Boolean) {
    if (!uiState.value.settings.themeId.supportsAmoled) return
    viewModelScope.launch { settingsStore.setExtraDarkAmoled(enabled) }
  }

  fun setLiquidGlass(enabled: Boolean) {
    viewModelScope.launch { settingsStore.setLiquidGlass(enabled) }
  }

  fun setMinDurationSec(sec: Int) {
    viewModelScope.launch {
      settingsStore.setMinDurationSec(sec)
      if (_hasPermission.value) rescanLibrary()
    }
  }

  fun setGapless(enabled: Boolean) = viewModelScope.launch { settingsStore.setGapless(enabled) }
  fun setFadeOnPause(enabled: Boolean) = viewModelScope.launch { settingsStore.setFadeOnPause(enabled) }
  fun setReplayGain(enabled: Boolean) = viewModelScope.launch { settingsStore.setReplayGain(enabled) }
  fun setShowAlbumArt(enabled: Boolean) = viewModelScope.launch { settingsStore.setShowAlbumArt(enabled) }
  fun setPlaylistGridMode(grid: Boolean) = viewModelScope.launch { settingsStore.setPlaylistGridMode(grid) }
  fun setPlaylistSort(sort: PlaylistSortOption) = viewModelScope.launch { settingsStore.setPlaylistSort(sort) }
  fun setSongSort(sort: SongSortOption) = viewModelScope.launch { settingsStore.setSongSort(sort) }

  fun setEqEnabled(enabled: Boolean) = viewModelScope.launch {
    settingsStore.saveEq(uiState.value.settings.eq.copy(enabled = enabled))
  }

  fun selectEqPreset(preset: EqPresetOption) = viewModelScope.launch {
    settingsStore.saveEq(
      uiState.value.settings.eq.copy(
        preset = preset,
        bandLevelsDb = preset.bandsDb
      )
    )
  }

  fun updateEqBand(index: Int, db: Int) = viewModelScope.launch {
    val bands = uiState.value.settings.eq.bandLevelsDb.toMutableList()
    if (index !in bands.indices) return@launch
    bands[index] = db.coerceIn(-12, 12)
    settingsStore.saveEq(
      uiState.value.settings.eq.copy(preset = EqPresetOption.CUSTOM, bandLevelsDb = bands)
    )
  }

  fun setBassBoost(percent: Int) = viewModelScope.launch {
    settingsStore.saveEq(uiState.value.settings.eq.copy(bassBoostPercent = percent.coerceIn(0, 100)))
  }

  fun setVirtualizer(percent: Int) = viewModelScope.launch {
    settingsStore.saveEq(uiState.value.settings.eq.copy(virtualizerPercent = percent.coerceIn(0, 100)))
  }

  fun setReverb(preset: ReverbPresetOption) = viewModelScope.launch {
    settingsStore.saveEq(uiState.value.settings.eq.copy(reverb = preset))
  }

  fun resetEq() = viewModelScope.launch {
    settingsStore.saveEq(
      uiState.value.settings.eq.copy(
        preset = EqPresetOption.NORMAL,
        bandLevelsDb = listOf(0, 0, 0, 0, 0),
        bassBoostPercent = 0,
        virtualizerPercent = 0,
        reverb = ReverbPresetOption.NONE
      )
    )
  }

  fun openSystemEqualizer(context: Context) {
    val ok = AudioEffectsController.launchSystemAudioEffects(
      context,
      uiState.value.playback.audioSessionId
    )
    if (!ok) {
      _statusMessage.value = "System equalizer / Dolby panel is not available on this device"
    }
  }

  fun shareSong(context: Context, song: Song) {
    val text = "${song.title} — ${song.artist} (${song.album})"
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share track")) }
  }

  fun exportBackup(uri: Uri) {
    viewModelScope.launch {
      val json = metaRepo.exportBackupJson()
      val ok = withContext(Dispatchers.IO) {
        runCatching {
          getApplication<Application>().contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(json.toByteArray(Charsets.UTF_8))
          }
          true
        }.getOrDefault(false)
      }
      _statusMessage.value = if (ok) "Backup saved" else "Backup failed"
    }
  }

  fun importBackup(uri: Uri) {
    viewModelScope.launch {
      val json = withContext(Dispatchers.IO) {
        runCatching {
          getApplication<Application>().contentResolver.openInputStream(uri)
            ?.bufferedReader(Charsets.UTF_8)
            ?.readText()
        }.getOrNull()
      }
      val ok = if (!json.isNullOrBlank()) metaRepo.importBackupJson(json) else false
      _statusMessage.value = if (ok) "Backup restored" else "Invalid backup file"
    }
  }

  override fun onCleared() {
    playbackController.release()
    super.onCleared()
  }
}
