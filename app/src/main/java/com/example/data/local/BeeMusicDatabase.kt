package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CustomPlaylist
import com.example.data.model.SongMeta
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "custom_playlists")
data class CustomPlaylistEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val createdAtMs: Long = System.currentTimeMillis(),
  val isPinned: Boolean = false
)

@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"])
data class PlaylistSongCrossRef(
  val playlistId: Long,
  val songId: Long,
  val addedAtMs: Long = System.currentTimeMillis(),
  val position: Int = 0
)

@Entity(tableName = "song_meta")
data class SongMetaEntity(
  @PrimaryKey val songId: Long,
  val isFavorite: Boolean = false,
  val playCount: Int = 0,
  val lastPlayedMs: Long = 0L,
  val rawLyrics: String? = null
)

@Dao
interface BeeMusicDao {
  @Query("SELECT * FROM custom_playlists ORDER BY isPinned DESC, createdAtMs DESC")
  fun observePlaylists(): Flow<List<CustomPlaylistEntity>>

  @Query("SELECT * FROM playlist_songs ORDER BY position ASC, addedAtMs ASC")
  fun observePlaylistRefs(): Flow<List<PlaylistSongCrossRef>>

  @Query("SELECT * FROM song_meta")
  fun observeSongMetas(): Flow<List<SongMetaEntity>>

  @Query("SELECT * FROM song_meta WHERE songId = :songId LIMIT 1")
  suspend fun getSongMeta(songId: Long): SongMetaEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylist(entity: CustomPlaylistEntity): Long

  @Query("UPDATE custom_playlists SET name = :name WHERE id = :id")
  suspend fun renamePlaylist(id: Long, name: String)

  @Query("UPDATE custom_playlists SET isPinned = :pinned WHERE id = :id")
  suspend fun setPlaylistPinned(id: Long, pinned: Boolean)

  @Query("DELETE FROM custom_playlists WHERE id = :id")
  suspend fun deletePlaylist(id: Long)

  @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId")
  suspend fun clearPlaylistSongs(playlistId: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlaylistRef(ref: PlaylistSongCrossRef)

  @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
  suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSongMeta(entity: SongMetaEntity)

  @Query("SELECT * FROM custom_playlists")
  suspend fun getAllPlaylistsOnce(): List<CustomPlaylistEntity>

  @Query("SELECT * FROM playlist_songs")
  suspend fun getAllRefsOnce(): List<PlaylistSongCrossRef>

  @Query("SELECT * FROM song_meta")
  suspend fun getAllMetasOnce(): List<SongMetaEntity>

  @Query("DELETE FROM song_meta")
  suspend fun clearHistoryMeta()
}

@Database(
  entities = [CustomPlaylistEntity::class, PlaylistSongCrossRef::class, SongMetaEntity::class],
  version = 1,
  exportSchema = false
)
abstract class BeeMusicDatabase : RoomDatabase() {
  abstract fun dao(): BeeMusicDao

  companion object {
    @Volatile
    private var instance: BeeMusicDatabase? = null

    fun getInstance(context: Context): BeeMusicDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          BeeMusicDatabase::class.java,
          "bee_music.db"
        ).fallbackToDestructiveMigration(true).build().also { instance = it }
      }
    }
  }
}

class LibraryMetaRepository(private val dao: BeeMusicDao) {
  val playlists: Flow<List<CustomPlaylist>> = combine(
    dao.observePlaylists(),
    dao.observePlaylistRefs()
  ) { playlists, refs ->
    val grouped = refs.groupBy { it.playlistId }
    playlists.map { pl ->
      CustomPlaylist(
        id = pl.id,
        name = pl.name,
        createdAtMs = pl.createdAtMs,
        isPinned = pl.isPinned,
        songIds = grouped[pl.id]?.sortedBy { it.position }?.map { it.songId } ?: emptyList()
      )
    }
  }

  val songMetaMap: Flow<Map<Long, SongMeta>> = dao.observeSongMetas().map { list ->
    list.associate { entity ->
      entity.songId to SongMeta(
        songId = entity.songId,
        isFavorite = entity.isFavorite,
        playCount = entity.playCount,
        lastPlayedMs = entity.lastPlayedMs,
        rawLyrics = entity.rawLyrics
      )
    }
  }

  suspend fun createPlaylist(name: String, initialSongIds: List<Long> = emptyList()): Long {
    val cleanName = name.trim()
    if (cleanName.isEmpty()) return -1L
    val id = dao.insertPlaylist(CustomPlaylistEntity(name = cleanName))
    initialSongIds.distinct().forEachIndexed { idx, songId ->
      dao.insertPlaylistRef(PlaylistSongCrossRef(playlistId = id, songId = songId, position = idx))
    }
    return id
  }

  suspend fun renamePlaylist(id: Long, newName: String) {
    val clean = newName.trim()
    if (clean.isNotEmpty()) dao.renamePlaylist(id, clean)
  }

  suspend fun togglePinPlaylist(id: Long, pinned: Boolean) {
    dao.setPlaylistPinned(id, pinned)
  }

  suspend fun deletePlaylist(id: Long) {
    dao.clearPlaylistSongs(id)
    dao.deletePlaylist(id)
  }

  suspend fun addSongToPlaylist(playlistId: Long, songId: Long) {
    dao.insertPlaylistRef(
      PlaylistSongCrossRef(
        playlistId = playlistId,
        songId = songId,
        addedAtMs = System.currentTimeMillis(),
        position = Int.MAX_VALUE / 2
      )
    )
  }

  suspend fun removeSongFromPlaylist(playlistId: Long, songId: Long) {
    dao.removeSongFromPlaylist(playlistId, songId)
  }

  suspend fun toggleFavorite(songId: Long) {
    val current = dao.getSongMeta(songId) ?: SongMetaEntity(songId = songId)
    dao.upsertSongMeta(current.copy(isFavorite = !current.isFavorite))
  }

  suspend fun recordSongPlay(songId: Long) {
    val current = dao.getSongMeta(songId) ?: SongMetaEntity(songId = songId)
    dao.upsertSongMeta(
      current.copy(
        playCount = current.playCount + 1,
        lastPlayedMs = System.currentTimeMillis()
      )
    )
  }

  suspend fun saveLyrics(songId: Long, rawLyrics: String) {
    val current = dao.getSongMeta(songId) ?: SongMetaEntity(songId = songId)
    dao.upsertSongMeta(current.copy(rawLyrics = rawLyrics))
  }

  suspend fun exportBackupJson(): String {
    val root = JSONObject()
    val plArray = JSONArray()
    dao.getAllPlaylistsOnce().forEach { pl ->
      plArray.put(
        JSONObject().apply {
          put("id", pl.id)
          put("name", pl.name)
          put("createdAtMs", pl.createdAtMs)
          put("isPinned", pl.isPinned)
        }
      )
    }
    val refArray = JSONArray()
    dao.getAllRefsOnce().forEach { ref ->
      refArray.put(
        JSONObject().apply {
          put("playlistId", ref.playlistId)
          put("songId", ref.songId)
          put("addedAtMs", ref.addedAtMs)
          put("position", ref.position)
        }
      )
    }
    val metaArray = JSONArray()
    dao.getAllMetasOnce().forEach { meta ->
      metaArray.put(
        JSONObject().apply {
          put("songId", meta.songId)
          put("isFavorite", meta.isFavorite)
          put("playCount", meta.playCount)
          put("lastPlayedMs", meta.lastPlayedMs)
          if (meta.rawLyrics != null) put("rawLyrics", meta.rawLyrics)
        }
      )
    }
    root.put("version", 1)
    root.put("playlists", plArray)
    root.put("refs", refArray)
    root.put("metas", metaArray)
    return root.toString(2)
  }

  suspend fun importBackupJson(json: String): Boolean = runCatching {
    val root = JSONObject(json)
    val plArray = root.optJSONArray("playlists") ?: JSONArray()
    val refArray = root.optJSONArray("refs") ?: JSONArray()
    val metaArray = root.optJSONArray("metas") ?: JSONArray()
    for (i in 0 until plArray.length()) {
      val obj = plArray.getJSONObject(i)
      dao.insertPlaylist(
        CustomPlaylistEntity(
          id = obj.optLong("id", 0L),
          name = obj.getString("name"),
          createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
          isPinned = obj.optBoolean("isPinned", false)
        )
      )
    }
    for (i in 0 until refArray.length()) {
      val obj = refArray.getJSONObject(i)
      dao.insertPlaylistRef(
        PlaylistSongCrossRef(
          playlistId = obj.getLong("playlistId"),
          songId = obj.getLong("songId"),
          addedAtMs = obj.optLong("addedAtMs", System.currentTimeMillis()),
          position = obj.optInt("position", i)
        )
      )
    }
    for (i in 0 until metaArray.length()) {
      val obj = metaArray.getJSONObject(i)
      dao.upsertSongMeta(
        SongMetaEntity(
          songId = obj.getLong("songId"),
          isFavorite = obj.optBoolean("isFavorite", false),
          playCount = obj.optInt("playCount", 0),
          lastPlayedMs = obj.optLong("lastPlayedMs", 0L),
          rawLyrics = if (obj.has("rawLyrics")) obj.optString("rawLyrics") else null
        )
      )
    }
    true
  }.getOrDefault(false)
}
