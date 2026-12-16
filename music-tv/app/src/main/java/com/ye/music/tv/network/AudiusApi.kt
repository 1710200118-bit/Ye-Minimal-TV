package com.ye.music.tv.network

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class AudiusSearchResponse(@Json(name = "data") val data: List<AudiusTrackDto> = emptyList())

data class AudiusTrackDto(
    val id: String,
    val title: String?,
    val duration: Long?,
    val user: AudiusUserDto?,
    val artwork: AudiusArtworkDto?
)

data class AudiusUserDto(val name: String?)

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