package com.ye.music.tv.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AudiusSearchResponse(@Json(name = "data") val data: List<AudiusTrackDto> = emptyList())

@JsonClass(generateAdapter = true)
data class AudiusTrackDto(
    val id: String,
    val title: String?,
    val duration: Long?,
    val user: AudiusUserDto?,
    val artwork: AudiusArtworkDto?
)

@JsonClass(generateAdapter = true)
data class AudiusUserDto(val name: String?)

@JsonClass(generateAdapter = true)
data class AudiusArtworkDto(
    @Json(name = "150x150") val small: String?,
    @Json(name = "480x480") val large: String?
)

interface AudiusApi {
    @GET("v1/tracks/search")
    suspend fun search(
        @Query("query") query: String,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
        @Query("app_name") appName: String = "YeMusicTV"
    ): AudiusSearchResponse
}