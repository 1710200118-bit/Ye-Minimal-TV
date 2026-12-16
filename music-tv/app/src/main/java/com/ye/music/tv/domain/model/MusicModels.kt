package com.ye.music.tv.domain.model

data class Song(val id: String, val title: String, val artist: String = "未知歌手", val album: String? = null, val durationMs: Long? = null, val coverUrl: String? = null, val sourceId: String, val quality: String? = null, val isPlayable: Boolean = false, val playbackUrl: String? = null)
data class MusicSourceInfo(val sourceId: String, val sourceName: String, val enabled: Boolean = true, val priority: Int = 0, val latencyMs: Long? = null, val failureCount: Int = 0, val lastCheckedAt: Long? = null)
data class SearchResult(val songs: List<Song> = emptyList(), val nextPage: String? = null, val total: Int? = null)
data class PlayResult(val url: String?, val sourceId: String, val isPlayable: Boolean, val reason: String? = null)
data class QueueItem(val song: Song, val addedAt: Long = System.currentTimeMillis())
data class Favorite(val song: Song, val createdAt: Long = System.currentTimeMillis())
data class PlayHistory(val song: Song, val positionMs: Long = 0, val playedAt: Long = System.currentTimeMillis())
data class Playlist(val id: String, val name: String, val songIds: List<String> = emptyList(), val updatedAt: Long = System.currentTimeMillis())
data class LyricsLine(val timeMs: Long?, val text: String)
data class Lyrics(val songId: String, val lines: List<LyricsLine>, val sourceId: String? = null)