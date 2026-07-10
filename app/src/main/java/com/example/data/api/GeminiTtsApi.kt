package com.example.data.api

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// Request Models
data class GeminiTtsRequest(
    val model: String = "gemini-3.1-flash-tts-preview",
    val input: String,
    val response_format: ResponseFormat = ResponseFormat(),
    val generation_config: GenerationConfig
)

data class ResponseFormat(
    val type: String = "audio"
)

data class GenerationConfig(
    val speech_config: List<SpeechConfig>,
    val audio_config: AudioConfig
)

data class SpeechConfig(
    val voice: String
)

data class AudioConfig(
    val pitch: Float,
    val speed: Float
)

// Response Models
data class GeminiTtsResponse(
    val audio: String? = null,
    val audioContent: String? = null,
    val content: String? = null
) {
    fun getAudioBase64(): String? {
        // Checking multiple potential keys for maximum resilience
        return audio ?: audioContent ?: content
    }
}

interface GeminiTtsService {
    @POST("interactions")
    suspend fun generateSpeech(
        @Header("x-goog-api-key") apiKey: String,
        @Body request: GeminiTtsRequest
    ): GeminiTtsResponse
}

object GeminiTtsApi {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    val service: GeminiTtsService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiTtsService::class.java)
    }
}
