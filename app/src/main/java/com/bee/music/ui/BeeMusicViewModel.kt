package com.bee.music.ui

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.audiofx.AudioEffect
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.bee.music.data.BeeSettings
import com.bee.music.data.FolderGroup
import com.bee.music.data.MediaScanner
import com.bee.music.data.SettingsStore
import com.bee.music.data.Song
import com.bee.music.player.PlaybackService
import com.bee.music.ui.theme.AppBrightnessMode
import com.bee.music.ui.theme.BeeThemeType
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class BeeMusicViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsStore = SettingsStore(application)

    val settings: StateFlow<BeeSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, BeeSettings())

    private val _songs = MutableStateFlow<List<Song>>(emptyList())
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _folders = MutableStateFlow<List<FolderGroup>>(emptyList())
    val folders: StateFlow<List<FolderGroup>> = _folders.asStateFlow()

    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _isRepeat = MutableStateFlow(false)
    val isRepeat: StateFlow<Boolean> = _isRepeat.asStateFlow()

    private val _favorites = MutableStateFlow<Set<Long>>(emptySet())
    val favorites: StateFlow<Set<Long>> = _favorites.asStateFlow()

    private val _playCounts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val playCounts: StateFlow<Map<Long, Int>> = _playCounts.asStateFlow()

    private val _recentlyPlayedIds = MutableStateFlow<List<Long>>(emptyList())
    val recentlyPlayedIds: StateFlow<List<Long>> = _recentlyPlayedIds.asStateFlow()

    private val _customPlaylists = MutableStateFlow<Map<String, List<Long>>>(emptyMap())
    val customPlaylists: StateFlow<Map<String, List<Long>>> = _customPlaylists.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null

    init {
        connectPlayer()
        startProgressTicker()
    }

    private fun startProgressTicker() {
        viewModelScope.launch {
            while (isActive) {
                mediaController?.let { controller ->
                    if (controller.isPlaying) {
                        _positionMs.value = controller.currentPosition.coerceAtLeast(0L)
                        val dur = controller.duration
                        if (dur > 0) _durationMs.value = dur
                    }
                }
                delay(500L)
            }
        }
    }

    private fun connectPlayer() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        controllerFuture = MediaController.Builder(context, token).buildAsync()
        controllerFuture?.addListener({
            val controller = controllerFuture?.get()
            mediaController = controller
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                    if (controller.duration > 0) {
                        _durationMs.value = controller.duration
                    }
                }
            })
        }, MoreExecutors.directExecutor())
    }

    fun scanLibrary() {
        viewModelScope.launch(Dispatchers.IO) {
            val found = MediaScanner.scanAudio(getApplication())
            _songs.value = found
            _folders.value = found.groupBy { it.folderPath }
                .map { (path, list) ->
                    FolderGroup(
                        name = list.first().folderName,
                        path = path,
                        songCount = list.size
                    )
                }
                .sortedBy { it.name.lowercase() }
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun playSong(song: Song) {
        _currentSong.value = song
        _positionMs.value = 0L
        _durationMs.value = song.durationMs

        // Track Most Played count
        val updatedCounts = _playCounts.value.toMutableMap()
        updatedCounts[song.id] = (updatedCounts[song.id] ?: 0) + 1
        _playCounts.value = updatedCounts

        // Track Recently Played order
        val updatedRecent = _recentlyPlayedIds.value.toMutableList()
        updatedRecent.remove(song.id)
        updatedRecent.add(0, song.id)
        _recentlyPlayedIds.value = updatedRecent

        val controller = mediaController ?: return
        val metadata = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)
            .setArtworkUri(song.albumArtUri)
            .build()
        val mediaItem = MediaItem.Builder()
            .setUri(song.uri)
            .setMediaId(song.id.toString())
            .setMediaMetadata(metadata)
            .build()
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    fun getMostPlayedSongs(): List<Song> {
        val counts = _playCounts.value
        return _songs.value
            .filter { (counts[it.id] ?: 0) > 0 }
            .sortedByDescending { counts[it.id] ?: 0 }
    }

    fun getRecentlyAddedSongs(): List<Song> {
        return _songs.value.sortedByDescending { it.dateAdded }
    }

    fun getRecentlyPlayedSongs(): List<Song> {
        val byId = _songs.value.associateBy { it.id }
        return _recentlyPlayedIds.value.mapNotNull { byId[it] }
    }

    fun getFavoriteSongs(): List<Song> {
        val favs = _favorites.value
        return _songs.value.filter { it.id in favs }
    }

    fun getSongsInFolder(folderPath: String): List<Song> {
        return _songs.value.filter { it.folderPath == folderPath }
    }

    fun createPlaylist(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val map = _customPlaylists.value.toMutableMap()
        if (!map.containsKey(trimmed)) {
            map[trimmed] = emptyList()
            _customPlaylists.value = map
        }
    }

    fun addSongToPlaylist(playlistName: String, songId: Long) {
        val map = _customPlaylists.value.toMutableMap()
        val list = (map[playlistName] ?: emptyList()).toMutableList()
        if (songId !in list) list.add(songId)
        map[playlistName] = list
        _customPlaylists.value = map
    }

    fun getSongsInCustomPlaylist(name: String): List<Song> {
        val ids = _customPlaylists.value[name] ?: return emptyList()
        val byId = _songs.value.associateBy { it.id }
        return ids.mapNotNull { byId[it] }
    }

    fun seekTo(ms: Long) {
        mediaController?.seekTo(ms)
        _positionMs.value = ms
    }

    fun togglePlayPause() {
        val controller = mediaController ?: return
        if (controller.isPlaying) controller.pause() else controller.play()
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
    }

    fun toggleRepeat() {
        _isRepeat.value = !_isRepeat.value
        mediaController?.repeatMode = if (_isRepeat.value) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    fun toggleFavorite(songId: Long) {
        val current = _favorites.value.toMutableSet()
        if (!current.add(songId)) current.remove(songId)
        _favorites.value = current
    }

    fun skipNext() {
        val list = _songs.value
        val current = _currentSong.value ?: return
        if (list.isEmpty()) return
        if (_isShuffle.value) {
            playSong(list.random())
            return
        }
        val idx = list.indexOfFirst { it.id == current.id }
        if (idx != -1) playSong(list[(idx + 1) % list.size])
    }

    fun skipPrevious() {
        val list = _songs.value
        val current = _currentSong.value ?: return
        if (list.isEmpty()) return
        val idx = list.indexOfFirst { it.id == current.id }
        if (idx != -1) {
            val prevIdx = if (idx - 1 < 0) list.lastIndex else idx - 1
            playSong(list[prevIdx])
        }
    }

    fun shuffleAll() {
        val list = _songs.value
        if (list.isNotEmpty()) playSong(list.random())
    }

    fun openSystemEqualizer(context: Context) {
        val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
            putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
            putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
            putExtra(AudioEffect.EXTRA_AUDIO_SESSION, 0)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "System Equalizer / Dolby Atmos not found", Toast.LENGTH_SHORT).show()
        }
    }

    fun setTheme(theme: BeeThemeType) = viewModelScope.launch { settingsStore.setTheme(theme) }
    fun setBrightness(mode: AppBrightnessMode) = viewModelScope.launch { settingsStore.setBrightness(mode) }
    fun setMaterialYou(enabled: Boolean) = viewModelScope.launch { settingsStore.setMaterialYou(enabled) }
    fun setExtraDark(enabled: Boolean) = viewModelScope.launch { settingsStore.setExtraDark(enabled) }
    fun setLiquidGlass(enabled: Boolean) = viewModelScope.launch { settingsStore.setLiquidGlass(enabled) }

    override fun onCleared() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        super.onCleared()
    }
}
