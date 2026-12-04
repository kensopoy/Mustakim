package com.haydinamaza.app.data.quranaudio

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface Mp3QuranApi {
    @GET("api/v3/reciters")
    suspend fun getReciters(@Query("language") language: String): RecitersResponse

    @GET("api/v3/suwar")
    suspend fun getSuwar(@Query("language") language: String): SuwarResponse

    companion object {
        private const val BASE_URL = "https://www.mp3quran.net/"

        fun create(): Mp3QuranApi {
            val json = Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(Mp3QuranApi::class.java)
        }
    }
}
