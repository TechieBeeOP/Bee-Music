package com.example.data.model

import android.net.Uri

enum class AppThemeId(val displayName: String) {
  DYNAMIC("Dynamic"),
  NEON_LIME("Neon Lime"),
  MINIMAL_WHITE("Minimal White"),
  WARM_TERRACOTTA("Warm Terracotta"),
  TEAL_YELLOW("Teal Yellow"),
  NAVY_CORAL("Navy Coral");

  val supportsBrightness: Boolean get() = this == DYNAMIC
  val supportsMaterialYou: Boolean get() = this == DYNAMIC
  val supportsAmoled: Boolean get() = this == DYNAMIC
}

enum class BrightnessMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark")
}

enum class SmartPlaylistType(val title: String) {
  FAVORITES("Favorites"),
  RECENTLY_PLAYED("Recently Played"),
  LAST_ADDED("Last Added"),
  MOST_PLAYED("Most Played"),
  HISTORY("History")
}

enum class SongSortOption(val label: String) {
  TITLE_ASC("Title A–Z"),
  TITLE_DESC("Title Z–A"),
  DATE_ADDED_DESC("Newest"),
  ARTIST_ASC("Artist"),
  DURATION_DESC("Duration")
}

enum class PlaylistSortOption(val label: String) {
  NAME_ASC("NAME ↑"),
  NAME_DESC("NAME ↓"),
  COUNT_DESC("SONGS ↓"),
  RECENT("RECENT")
}

enum class ReverbPresetOption(val label: String, val androidPreset: Short) {
  NONE("None", 0),
  SMALL_ROOM("Small Room", 1),
  MEDIUM_ROOM("Medium Room", 2),
  LARGE_HALL("Large Hall", 5),
  PLATE("Plate", 6)
}

enum class EqPresetOption(val label: String, val bandsDb: List<Int>) {
  CUSTOM("Custom", listOf(0, 0, 0, 0, 0)),
  NORMAL("Normal", listOf(0, 0, 0, 0, 0)),
  BASS_BOOST("Bass Boost", listOf(6, 4, 0, 1, 2)),
  POP("Pop", listOf(2, 4, 2, 3, 2)),
  ROCK("Rock", listOf(5, 3, -2, 3, 5)),
  JAZZ("Jazz", listOf(3, 2, 1, 2, 4)),
  CLASSIC("Classic", listOf(4, 3, -1, 2, 4)),
  ACOUSTIC("Acoustic", listOf(3, 2, 1, 3, 2)),
  LO_FI("Lo-Fi", listOf(4, 2, -3, -2, -1)),
  VOCAL("Vocal", listOf(-2, 1, 4, 3, 1))
}

data class Song(
  val id: Long,
  val title: String,
  val artist: String,
  val album: String,
  val albumId: Long,
  val durationMs: Long,
  val dateAddedSec: Long,
  val year: Int,
  val folderName: String,
  val folderPath: String,
  val contentUri: Uri,
  val albumArtUri: Uri,
  val filePath: String = "",
  val mimeType: String = "audio/*",
  val sizeBytes: Long = 0L
)

data class FolderItem(
  val name: String,
  val path: String,
  val songCount: Int,
  val totalDurationMs: Long,
  val coverArtUri: Uri?
)

data class AlbumItem(
  val id: Long,
  val title: String,
  val artist: String,
  val year: Int,
  val songCount: Int,
  val coverArtUri: Uri
)

data class ArtistItem(
  val name: String,
  val songCount: Int,
  val albumCount: Int,
  val coverArtUri: Uri?
)

data class CustomPlaylist(
  val id: Long,
  val name: String,
  val createdAtMs: Long,
  val isPinned: Boolean,
  val songIds: List<Long>
)

data class LyricLine(
  val timeMs: Long,
  val text: String
)

data class SongMeta(
  val songId: Long,
  val isFavorite: Boolean = false,
  val playCount: Int = 0,
  val lastPlayedMs: Long = 0L,
  val rawLyrics: String? = null
)

data class EqSettings(
  val enabled: Boolean = true,
  val preset: EqPresetOption = EqPresetOption.NORMAL,
  val bandLevelsDb: List<Int> = listOf(0, 0, 0, 0, 0),
  val bassBoostPercent: Int = 0,
  val virtualizerPercent: Int = 0,
  val reverb: ReverbPresetOption = ReverbPresetOption.NONE
)

data class AppSettings(
  val themeId: AppThemeId = AppThemeId.DYNAMIC,
  val brightnessMode: BrightnessMode = BrightnessMode.DARK,
  val materialYouEnabled: Boolean = false,
  val extraDarkAmoled: Boolean = false,
  val liquidGlassEnabled: Boolean = true,
  val minDurationSec: Int = 15,
  val gaplessPlayback: Boolean = true,
  val fadeOnPause: Boolean = true,
  val replayGainEnabled: Boolean = false,
  val showAlbumArt: Boolean = true,
  val playlistGridMode: Boolean = true,
  val playlistSort: PlaylistSortOption = PlaylistSortOption.NAME_ASC,
  val songSort: SongSortOption = SongSortOption.TITLE_ASC,
  val eq: EqSettings = EqSettings()
)

data class PlaybackSnapshot(
  val currentSong: Song? = null,
  val queue: List<Song> = emptyList(),
  val currentIndex: Int = -1,
  val isPlaying: Boolean = false,
  val positionMs: Long = 0L,
  val durationMs: Long = 0L,
  val shuffleEnabled: Boolean = false,
  val repeatMode: Int = 0,
  val playbackSpeed: Float = 1.0f,
  val audioSessionId: Int = 0,
  val sleepTimerRemainingMs: Long = 0L,
  val sleepAfterCurrentTrack: Boolean = false
)

fun formatDuration(ms: Long): String {
  val safeMs = ms.coerceAtLeast(0L)
  val totalSeconds = safeMs / 1000L
  val hours = totalSeconds / 3600L
  val minutes = (totalSeconds % 3600L) / 60L
  val seconds = totalSeconds % 60L
  return if (hours > 0) {
    "%d:%02d:%02d".format(hours, minutes, seconds)
  } else {
    "%02d:%02d".format(minutes, seconds)
  }
}

fun formatRemaining(positionMs: Long, durationMs: Long): String {
  val rem = (durationMs - positionMs).coerceAtLeast(0L)
  return "-${formatDuration(rem)}"
}

fun parseLrcLyrics(raw: String): List<LyricLine> {
  if (raw.isBlank()) return emptyList()
  val tagRegex = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")
  val parsed = mutableListOf<LyricLine>()
  raw.lineSequence().forEach { line ->
    val matches = tagRegex.findAll(line).toList()
    if (matches.isNotEmpty()) {
      val lyricText = line.replace(tagRegex, "").trim()
      if (lyricText.isNotEmpty()) {
        matches.forEach { match ->
          val min = match.groupValues[1].toLongOrNull() ?: 0L
          val sec = match.groupValues[2].toLongOrNull() ?: 0L
          val fracRaw = match.groupValues.getOrNull(3).orEmpty()
          val ms = when (fracRaw.length) {
            1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
            2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
            3 -> fracRaw.toLongOrNull() ?: 0L
            else -> 0L
          }
          parsed.add(LyricLine(timeMs = min * 60_000L + sec * 1_000L + ms, text = lyricText))
        }
      }
    }
  }
  if (parsed.isNotEmpty()) {
    return parsed.sortedBy { it.timeMs }
  }
  return raw.lineSequence()
    .map { it.trim() }
    .filter { it.isNotEmpty() }
    .mapIndexed { idx, text -> LyricLine(timeMs = idx * 4_000L, text = text) }
    .toList()
}

fun buildDeterministicWaveform(seed: Long, barCount: Int = 52): List<Float> {
  var state = seed * 6364136223846793005L + 1442695040888963407L
  return List(barCount) { idx ->
    state = state * 6364136223846793005L + 1442695040888963407L
    val raw = ((state ushr 33).toInt() and 0x7FFF) / 32767f
    val envelope = kotlin.math.sin((idx.toFloat() / (barCount - 1).coerceAtLeast(1)) * Math.PI).toFloat()
    (0.18f + (0.28f + 0.54f * raw) * (0.45f + 0.55f * envelope)).coerceIn(0.16f, 1.0f)
  }
}
