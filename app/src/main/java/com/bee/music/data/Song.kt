package com.bee.music.data

import android.net.Uri

data class Song(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val folderName: String,
    val folderPath: String,
    val durationMs: Long,
    val dateAdded: Long,
    val uri: Uri,
    val albumArtUri: Uri?
)

data class FolderGroup(
    val name: String,
    val path: String,
    val songCount: Int
)
