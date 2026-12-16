package com.ye.music.tv.domain.repository

import com.ye.music.tv.core.AppError
import com.ye.music.tv.core.AppResult
import com.ye.music.tv.core.ErrorType
import com.ye.music.tv.domain.model.SearchResult
import com.ye.music.tv.domain.model.Song
import com.ye.music.tv.network.AudiusApi
import kotlinx.coroutines.CancellationException
import java.io.IOException
import java.net.SocketTimeoutException

class MusicSearchRepository(private val audius: AudiusApi) {
    suspend fun search(keyword: String, page: Int = 0, pageSize: Int = 20): AppResult<SearchResult> {
        val query = keyword.trim()
        if (query.isEmpty()) return AppResult.Success(SearchResult())
        return try {
            val response = audius.search(query, pageSize.coerceIn(1, 30), (page * pageSize).coerceAtLeast(0))
            val songs = response.data.mapNotNull { track ->
                val title = track.title?.trim().orEmpty()
                if (title.isBlank()) return@mapNotNull null
                Song(
                    id = track.id,
                    title = title,
                    artist = track.user?.name?.takeIf { it.isNotBlank() } ?: "未知歌手",
                    durationMs = track.duration?.times(1000),
                    coverUrl = track.artwork?.large ?: track.artwork?.small,
                    sourceId = "audius",
                    quality = "开放音源",
                    isPlayable = true
                )
            }
            AppResult.Success(SearchResult(songs, if (songs.size == pageSize) (page + 1).toString() else null, songs.size))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (timeout: SocketTimeoutException) {
            AppResult.Failure(AppError(ErrorType.TIMEOUT, "搜索超时，请检查网络", "audius", timeout))
        } catch (network: IOException) {
            AppResult.Failure(AppError(ErrorType.NETWORK, "网络连接失败，请稍后重试", "audius", network))
        } catch (error: Exception) {
            AppResult.Failure(AppError(ErrorType.INVALID_RESPONSE, "音源暂时不可用", "audius", error))
        }
    }
}