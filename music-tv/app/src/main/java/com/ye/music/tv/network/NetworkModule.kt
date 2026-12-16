package com.ye.music.tv.network

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

object NetworkModule {
    private val moshi: Moshi by lazy { Moshi.Builder().add(KotlinJsonAdapterFactory()).build() }
    private val client: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .writeTimeout(5, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
    }

    val internetArchiveApi: InternetArchiveApi by lazy {\n        Retrofit.Builder()\n            .baseUrl("https://archive.org/")\n            .client(client)\n            .addConverterFactory(MoshiConverterFactory.create(moshi))\n            .build()\n            .create(InternetArchiveApi::class.java)\n    }\n\n    val audiusApi: AudiusApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.audius.co/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AudiusApi::class.java)
    }
}