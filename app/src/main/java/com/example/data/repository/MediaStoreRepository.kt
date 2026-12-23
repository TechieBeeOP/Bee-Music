package com.example.data.repository

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.example.data.model.AlbumItem
import com.example.data.model.ArtistItem
import com.example.data.model.FolderItem
import com.example.data.model.Song
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStoreRepository(private val context: Context) {

  private val albumArtBaseUri: Uri = Uri.parse("content://media/external/audio/albumart")

  suspend fun scanAudioLibrary(minDurationSec: Int = 15): List<Song> = withContext(Dispatchers.IO) {
    val songs = mutableListOf<Song>()
    val minDurationMs = (minDurationSec * 1000L).coerceAtLeast(0L)
    val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
    } else {
      MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
    }

    val projection = buildList {
      add(MediaStore.Audio.Media._ID)
      add(MediaStore.Audio.Media.TITLE)
      add(MediaStore.Audio.Media.ARTIST)
      add(MediaStore.Audio.Media.ALBUM)
      add(MediaStore.Audio.Media.ALBUM_ID)
      add(MediaStore.Audio.Media.DURATION)
      add(MediaStore.Audio.Media.DATE_ADDED)
      add(MediaStore.Audio.Media.YEAR)
      add(MediaStore.Audio.Media.MIME_TYPE)
      add(MediaStore.Audio.Media.SIZE)
      add(MediaStore.Audio.Media.DATA)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        add(MediaStore.Audio.Media.RELATIVE_PATH)
      }
    }.toTypedArray()

    val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
    val selectionArgs = arrayOf(minDurationMs.toString())
    val sortOrder = "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE ASC"

    runCatching {
      context.contentResolver.query(
        collection,
        projection,
        selection,
        selectionArgs,
        sortOrder
      )?.use { cursor ->
        val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
        val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
        val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
        val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
        val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
        val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
        val dateAddedCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
        val yearCol = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)
        val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
        val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
        val dataCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATA)
        val relPathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
        } else {
          -1
        }

        while (cursor.moveToNext()) {
          val id = cursor.getLong(idCol)
          val rawTitle = cursor.getString(titleCol).orEmpty().trim()
          val rawArtist = cursor.getString(artistCol).orEmpty().trim()
          val rawAlbum = cursor.getString(albumCol).orEmpty().trim()
          val albumId = cursor.getLong(albumIdCol)
          val durationMs = cursor.getLong(durationCol)
          val dateAdded = cursor.getLong(dateAddedCol)
          val year = if (yearCol >= 0) cursor.getInt(yearCol) else 0
          val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty() else "audio/*"
          val size = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
          val filePath = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
          val relPath = if (relPathCol >= 0) cursor.getString(relPathCol).orEmpty() else ""

          val folderPath = resolveFolderPath(relPath, filePath)
          val folderName = resolveFolderName(folderPath)
          val contentUri = ContentUris.withAppendedId(collection, id)
          val artUri = ContentUris.withAppendedId(albumArtBaseUri, albumId)

          songs.add(
            Song(
              id = id,
              title = rawTitle.ifEmpty { "Unknown Track" },
              artist = if (rawArtist.isEmpty() || rawArtist == "<unknown>") "Unknown Artist" else rawArtist,
              album = if (rawAlbum.isEmpty() || rawAlbum == "<unknown>") "Unknown Album" else rawAlbum,
              albumId = albumId,
              durationMs = durationMs,
              dateAddedSec = dateAdded,
              year = year,
              folderName = folderName,
              folderPath = folderPath,
              contentUri = contentUri,
              albumArtUri = artUri,
              filePath = filePath,
              mimeType = mime.ifEmpty { "audio/*" },
              sizeBytes = size
            )
          )
        }
      }
    }
    songs
  }

  suspend fun readCompanionLrc(song: Song): String? = withContext(Dispatchers.IO) {
    if (song.filePath.isBlank()) return@withContext null
    runCatching {
      val audioFile = File(song.filePath)
      val baseName = audioFile.nameWithoutExtension
      val dir = audioFile.parentFile ?: return@withContext null
      val lrcFile = File(dir, "$baseName.lrc")
      if (lrcFile.exists() && lrcFile.canRead()) {
        lrcFile.readText(Charsets.UTF_8).takeIf { it.isNotBlank() }
      } else {
        null
      }
    }.getOrNull()
  }

  fun buildFolders(songs: List<Song>): List<FolderItem> {
    return songs
      .groupBy { it.folderPath }
      .map { (path, list) ->
        FolderItem(
          name = list.firstOrNull()?.folderName ?: "Music",
          path = path,
          songCount = list.size,
          totalDurationMs = list.sumOf { it.durationMs },
          coverArtUri = list.firstOrNull()?.albumArtUri
        )
      }
      .sortedBy { it.name.lowercase() }
  }

  fun buildAlbums(songs: List<Song>): List<AlbumItem> {
    return songs
      .groupBy { it.albumId }
      .map { (albumId, list) ->
        val first = list.first()
        AlbumItem(
          id = albumId,
          title = first.album,
          artist = first.artist,
          year = first.year,
          songCount = list.size,
          coverArtUri = first.albumArtUri
        )
      }
      .sortedBy { it.title.lowercase() }
  }

  fun buildArtists(songs: List<Song>): List<ArtistItem> {
    return songs
      .groupBy { it.artist }
      .map { (artist, list) ->
        ArtistItem(
          name = artist,
          songCount = list.size,
          albumCount = list.map { it.albumId }.distinct().size,
          coverArtUri = list.firstOrNull()?.albumArtUri
        )
      }
      .sortedBy { it.name.lowercase() }
  }

  private fun resolveFolderPath(relativePath: String, filePath: String): String {
    if (relativePath.isNotBlank()) {
      return relativePath.trimEnd('/')
    }
    if (filePath.isNotBlank()) {
      val parent = File(filePath).parent
      if (!parent.isNullOrBlank()) return parent
    }
    return "Music"
  }

  private fun resolveFolderName(folderPath: String): String {
    val cleaned = folderPath.trimEnd('/')
    val segment = cleaned.substringAfterLast('/')
    return segment.ifBlank { "Music" }
  }
}
