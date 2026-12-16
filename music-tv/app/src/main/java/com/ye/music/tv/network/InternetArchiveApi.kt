package com.ye.music.tv.network

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

data class ArchiveSearchResponse(val response: ArchiveSearchBody? = null)
data class ArchiveSearchBody(val docs: List<ArchiveSearchDoc> = emptyList(), val numFound: Long = 0)
data class ArchiveSearchDoc(
    val identifier: String,
    val title: String? = null,
    val creator: String? = null,
    val year: String? = null
)
data class ArchiveMetadataResponse(
    val metadata: ArchiveItemMetadata? = null,
    val files: List<ArchiveFileDto> = emptyList()
)
data class ArchiveItemMetadata(
    val title: String? = null,
    val creator: Any? = null,\n    val licenseurl: Any? = null,
    val year: String? = null
)
data class ArchiveFileDto(
    val name: String? = null,
    val format: String? = null,
    val size: String? = null,
    @Json(name = "private") val isPrivate: String? = null,
    @Json(name = "source") val source: String? = null
)

interface InternetArchiveApi {
    @GET("advancedsearch.php")
    suspend fun search(
        @Query("q") query: String,
        @Query("fl[]") fields: List<String> = listOf("identifier", "title", "creator", "year"),
        @Query("rows") rows: Int = 12,
        @Query("page") page: Int = 1,
        @Query("output") output: String = "json"
    ): ArchiveSearchResponse

    @GET("metadata/{identifier}")
    suspend fun metadata(@Path("identifier") identifier: String): ArchiveMetadataResponse
}
