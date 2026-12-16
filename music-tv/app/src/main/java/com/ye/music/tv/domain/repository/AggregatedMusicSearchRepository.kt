package com.ye.music.tv.domain.repository

import com.ye.music.tv.core.AppError
import com.ye.music.tv.core.AppResult
import com.ye.music.tv.core.ErrorType
import com.ye.music.tv.domain.model.SearchResult
import com.ye.music.tv.domain.model.Song
import com.ye.music.tv.network.AudiusApi
import com.ye.music.tv.network.InternetArchiveApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.supervisorScope
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

/** Parallel search across independent public catalogs; partial results survive source failures. */
class AggregatedMusicSearchRepository(
    private val audius: AudiusApi,
    private val archive: InternetArchiveApi
) {
    suspend fun search(keyword: String, page: Int = 0, pageSize: Int = 20): AppResult<SearchResult> {
        val q = keyword.trim()
        if (q.isEmpty()) return AppResult.Success(SearchResult())
        return try {
            val limit = (pageSize.coerceIn(1, 30) / 2).coerceAtLeast(6)
            val results = supervisorScope {
                val a = async { try { searchAudius(q, page, limit) } catch (e: CancellationException) { throw e } catch (_: Exception) { emptyList() } }
                val b = async { try { searchArchive(q, page, limit) } catch (e: CancellationException) { throw e } catch (_: Exception) { emptyList() } }
                listOf(a, b).awaitAll().flatten()
            }
            val unique = results.distinctBy { normalize(it.title) + "|" + normalize(it.artist) }
                .take(pageSize.coerceIn(1, 30))
            AppResult.Success(SearchResult(unique, if (unique.size >= pageSize.coerceIn(1, 30)) (page + 1).toString() else null, unique.size))
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            AppResult.Failure(AppError(ErrorType.TIMEOUT, "音乐源响应超时，请稍后重试", cause = e))
        } catch (e: IOException) {
            AppResult.Failure(AppError(ErrorType.NETWORK, "网络连接失败，请检查电视网络", cause = e))
        } catch (e: Exception) {
            AppResult.Failure(AppError(ErrorType.SOURCE_UNAVAILABLE, "暂时无法搜索音乐，请稍后重试", cause = e))
        }
    }

    private suspend fun searchAudius(q: String, page: Int, limit: Int): List<Song> {
        val response = audius.search(q, limit, (page * limit).coerceAtLeast(0))
        return response.data.mapNotNull { track ->
            val title = track.title?.trim().orEmpty()
            if (title.isBlank()) return@mapNotNull null
            Song(
                id = "audius:${track.id}", title = title,
                artist = track.user?.name?.takeIf(String::isNotBlank) ?: "未知歌手",
                durationMs = track.duration?.times(1000),
                coverUrl = track.artwork?.large ?: track.artwork?.small,
                sourceId = "audius", quality = "Audius 开放音源",
                isPlayable = true,
                playbackUrl = "https://api.audius.co/v1/tracks/${track.id}/stream?app_name=YeMusicTV"
            )
        }
    }

    private suspend fun searchArchive(q: String, page: Int, limit: Int): List<Song> = coroutineScope {
        val safe = q.filter { it.isLetterOrDigit() || it.isWhitespace() }.trim().replace(Regex("\\s+"), " ")
        if (safe.isBlank()) return@coroutineScope emptyList()
        val response = archive.search(
            query = "mediatype:audio AND (title:\"$safe\" OR creator:\"$safe\")",
            rows = limit, page = page + 1
        )
        response.response?.docs.orEmpty().take(8).map { doc ->
            async {
                try {
                    val metadata = archive.metadata(doc.identifier)
                    val license = metadata.metadata?.licenseurl?.toString()?.lowercase(Locale.ROOT).orEmpty()
                    val allowed = license.contains("creativecommons.org/licenses") ||
                        license.contains("creativecommons.org/publicdomain") || license.contains("publicdomain")
                    if (!allowed) return@async null
                    val audio = metadata.files.firstOrNull { file ->
                        val name = file.name.orEmpty().lowercase(Locale.ROOT)
                        val format = file.format.orEmpty().lowercase(Locale.ROOT)
                        file.isPrivate != "true" &&
                            (name.endsWith(".mp3") || format.contains("mp3")) &&
                            file.size?.toLongOrNull()?.let { it > 0L } == true
                    } ?: return@async null
                    val fileName = audio.name ?: return@async null
                    val encodedName = URLEncoder.encode(fileName, StandardCharsets.UTF_8.name()).replace("+", "%20")
                    val title = metadata.metadata?.title?.takeIf(String::isNotBlank)
                        ?: doc.title?.takeIf(String::isNotBlank) ?: fileName.substringBeforeLast('.')
                    val creator = metadata.metadata?.creator
                    val artist = (if (creator is List<*>) creator.joinToString(", ") else creator?.toString())
                        ?.takeIf(String::isNotBlank) ?: doc.creator?.takeIf(String::isNotBlank) ?: "Internet Archive"
                    Song(
                        id = "archive:${doc.identifier}:$fileName", title = title, artist = artist,
                        coverUrl = "https://archive.org/services/img/${doc.identifier}",
                        sourceId = "internet_archive", quality = "Internet Archive · MP3",
                        isPlayable = true,
                        playbackUrl = "https://archive.org/download/${doc.identifier}/$encodedName"
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
            }
        }.awaitAll().filterNotNull()
    }

    private fun normalize(value: String): String =
        value.lowercase(Locale.ROOT).replace(Regex("[^\\p{L}\\p{N}]"), "")
}
