package com.example.playback

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.model.PlaybackSnapshot
import com.example.data.model.Song
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class PlaybackController(
  private val context: Context,
  private val onSongStarted: (Long) -> Unit
) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
  private var controllerFuture: ListenableFuture<MediaController>? = null
  private var controller: MediaController? = null
  private var positionTicker: Job? = null
  private var sleepJob: Job? = null
  private var activeQueue: List<Song> = emptyList()
  private var lastReportedSongId: Long = -1L

  private val _snapshot = MutableStateFlow(PlaybackSnapshot())
  val snapshot: StateFlow<PlaybackSnapshot> = _snapshot.asStateFlow()

  private val playerListener = object : Player.Listener {
    override fun onIsPlayingChanged(isPlaying: Boolean) {
      syncFromController()
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
      if (_snapshot.value.sleepAfterCurrentTrack && reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
        controller?.pause()
        _snapshot.update { it.copy(sleepAfterCurrentTrack = false) }
      }
      syncFromController()
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
      syncFromController()
    }

    override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
      syncFromController()
    }

    override fun onRepeatModeChanged(repeatMode: Int) {
      syncFromController()
    }

    override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {
      syncFromController()
    }
  }

  fun connect() {
    if (controllerFuture != null) return
    val sessionToken = SessionToken(context, ComponentName(context, BeePlaybackService::class.java))
    controllerFuture = MediaController.Builder(context, sessionToken).buildAsync().also { future ->
      future.addListener(
        {
          runCatching {
            val ctrl = future.get()
            controller = ctrl
            ctrl.addListener(playerListener)
            syncFromController()
            startPositionTicker()
          }
        },
        ContextCompat.getMainExecutor(context)
      )
    }
  }

  fun playQueue(songs: List<Song>, startIndex: Int = 0, shuffle: Boolean = false) {
    if (songs.isEmpty()) return
    val ctrl = controller ?: return
    val clampedIndex = startIndex.coerceIn(0, songs.lastIndex)
    activeQueue = songs
    val items = songs.map { song -> song.toMediaItem() }
    ctrl.shuffleModeEnabled = shuffle
    ctrl.setMediaItems(items, clampedIndex, 0L)
    ctrl.prepare()
    ctrl.play()
    syncFromController()
  }

  fun playNext(song: Song) {
    val ctrl = controller ?: return
    if (activeQueue.isEmpty()) {
      playQueue(listOf(song), 0)
      return
    }
    val insertAt = (ctrl.currentMediaItemIndex + 1).coerceIn(0, activeQueue.size)
    val mutable = activeQueue.toMutableList()
    mutable.add(insertAt, song)
    activeQueue = mutable
    ctrl.addMediaItem(insertAt, song.toMediaItem())
    syncFromController()
  }

  fun addToQueue(song: Song) {
    val ctrl = controller ?: return
    if (activeQueue.isEmpty()) {
      playQueue(listOf(song), 0)
      return
    }
    activeQueue = activeQueue + song
    ctrl.addMediaItem(song.toMediaItem())
    syncFromController()
  }

  fun removeFromQueue(index: Int) {
    val ctrl = controller ?: return
    if (index !in activeQueue.indices) return
    val mutable = activeQueue.toMutableList()
    mutable.removeAt(index)
    activeQueue = mutable
    ctrl.removeMediaItem(index)
    syncFromController()
  }

  fun jumpToQueueIndex(index: Int) {
    val ctrl = controller ?: return
    if (index !in activeQueue.indices) return
    ctrl.seekToDefaultPosition(index)
    ctrl.play()
    syncFromController()
  }

  fun moveQueueItem(from: Int, to: Int) {
    val ctrl = controller ?: return
    if (from !in activeQueue.indices || to !in activeQueue.indices || from == to) return
    val mutable = activeQueue.toMutableList()
    val item = mutable.removeAt(from)
    mutable.add(to, item)
    activeQueue = mutable
    ctrl.moveMediaItem(from, to)
    syncFromController()
  }

  fun togglePlayPause() {
    val ctrl = controller ?: return
    if (ctrl.isPlaying) ctrl.pause() else ctrl.play()
    syncFromController()
  }

  fun seekTo(positionMs: Long) {
    val ctrl = controller ?: return
    ctrl.seekTo(positionMs.coerceAtLeast(0L))
    _snapshot.update { it.copy(positionMs = positionMs.coerceAtLeast(0L)) }
  }

  fun next() {
    val ctrl = controller ?: return
    ctrl.seekToNextMediaItem()
    ctrl.play()
    syncFromController()
  }

  fun previous() {
    val ctrl = controller ?: return
    if (ctrl.currentPosition > 3_000L) {
      ctrl.seekTo(0L)
    } else {
      ctrl.seekToPreviousMediaItem()
    }
    syncFromController()
  }

  fun toggleShuffle() {
    val ctrl = controller ?: return
    ctrl.shuffleModeEnabled = !ctrl.shuffleModeEnabled
    syncFromController()
  }

  fun cycleRepeatMode() {
    val ctrl = controller ?: return
    val nextMode = when (ctrl.repeatMode) {
      Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
      Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
      else -> Player.REPEAT_MODE_OFF
    }
    ctrl.repeatMode = nextMode
    syncFromController()
  }

  fun cyclePlaybackSpeed() {
    val ctrl = controller ?: return
    val speeds = listOf(1.0f, 1.25f, 1.5f, 2.0f, 0.75f)
    val currentIdx = speeds.indexOfFirst { kotlin.math.abs(it - ctrl.playbackParameters.speed) < 0.05f }
    val nextSpeed = speeds[(currentIdx + 1) % speeds.size]
    ctrl.setPlaybackSpeed(nextSpeed)
    syncFromController()
  }

  fun setSleepTimerMinutes(minutes: Int) {
    sleepJob?.cancel()
    if (minutes <= 0) {
      _snapshot.update { it.copy(sleepTimerRemainingMs = 0L, sleepAfterCurrentTrack = false) }
      return
    }
    val endAtMs = System.currentTimeMillis() + minutes * 60_000L
    _snapshot.update { it.copy(sleepAfterCurrentTrack = false, sleepTimerRemainingMs = minutes * 60_000L) }
    sleepJob = scope.launch {
      while (isActive) {
        val left = (endAtMs - System.currentTimeMillis()).coerceAtLeast(0L)
        _snapshot.update { it.copy(sleepTimerRemainingMs = left) }
        if (left <= 0L) {
          controller?.pause()
          break
        }
        delay(1_000L)
      }
    }
  }

  fun toggleSleepAfterTrack() {
    sleepJob?.cancel()
    _snapshot.update {
      it.copy(
        sleepTimerRemainingMs = 0L,
        sleepAfterCurrentTrack = !it.sleepAfterCurrentTrack
      )
    }
  }

  private fun startPositionTicker() {
    positionTicker?.cancel()
    positionTicker = scope.launch {
      while (isActive) {
        val ctrl = controller
        if (ctrl != null) {
          val pos = ctrl.currentPosition.coerceAtLeast(0L)
          val dur = ctrl.duration.takeIf { it > 0L } ?: _snapshot.value.currentSong?.durationMs ?: 0L
          _snapshot.update { it.copy(positionMs = pos, durationMs = dur) }
        }
        delay(250L)
      }
    }
  }

  private fun syncFromController() {
    val ctrl = controller ?: return
    val idx = ctrl.currentMediaItemIndex
    val currentId = ctrl.currentMediaItem?.mediaId?.toLongOrNull()
    val song = activeQueue.firstOrNull { it.id == currentId } ?: activeQueue.getOrNull(idx)
    if (song != null && ctrl.isPlaying && song.id != lastReportedSongId) {
      lastReportedSongId = song.id
      onSongStarted(song.id)
    }
    _snapshot.update {
      it.copy(
        currentSong = song,
        queue = activeQueue,
        currentIndex = idx,
        isPlaying = ctrl.isPlaying,
        positionMs = ctrl.currentPosition.coerceAtLeast(0L),
        durationMs = ctrl.duration.takeIf { d -> d > 0L } ?: song?.durationMs ?: 0L,
        shuffleEnabled = ctrl.shuffleModeEnabled,
        repeatMode = ctrl.repeatMode,
        playbackSpeed = ctrl.playbackParameters.speed
      )
    }
  }

  fun release() {
    positionTicker?.cancel()
    sleepJob?.cancel()
    controller?.removeListener(playerListener)
    controllerFuture?.let { MediaController.releaseFuture(it) }
    controllerFuture = null
    controller = null
  }

  private fun Song.toMediaItem(): MediaItem {
    val metadata = MediaMetadata.Builder()
      .setTitle(title)
      .setArtist(artist)
      .setAlbumTitle(album)
      .setArtworkUri(albumArtUri)
      .build()
    return MediaItem.Builder()
      .setMediaId(id.toString())
      .setUri(contentUri)
      .setMediaMetadata(metadata)
      .build()
  }
}
