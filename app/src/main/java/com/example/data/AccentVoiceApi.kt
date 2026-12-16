package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

private const val TAG = "AccentVoiceApi"

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val status: String,
    val version: String? = null
)

@JsonClass(generateAdapter = true)
data class ApiVoiceDto(
    val accent: String = "English",
    val id: String,
    val name: String = "",
    val gender: String = "Voice",
    val style: String? = null
)

@JsonClass(generateAdapter = true)
data class VoicesResponse(
    val voices: List<ApiVoiceDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class NaturalSettingsDto(
    val enabled: Boolean = true,
    val expressiveness: Int = 65,
    val stability: Int = 70,
    @Json(name = "sentence_pause_ms") val sentencePauseMs: Int = 220,
    @Json(name = "cleanup_text") val cleanupText: Boolean = true
)

@JsonClass(generateAdapter = true)
data class TtsRequestDto(
    val text: String,
    @Json(name = "voice_id") val voiceId: String,
    val rate: Int = 0,
    val pitch: Int = 0,
    val natural: NaturalSettingsDto? = null
)

@JsonClass(generateAdapter = true)
data class ApiErrorDto(
    val error: String? = null
)

interface AccentVoiceApiService {
    @GET("health")
    suspend fun getHealth(): HealthResponse

    @GET("voices")
    suspend fun getVoices(): Response<VoicesResponse>

    @POST("tts")
    suspend fun synthesizeSpeech(@Body request: TtsRequestDto): Response<ResponseBody>

    @GET("usage")
    suspend fun getUsage(): Response<ResponseBody>
}

class AccentVoiceApiClient {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val errorAdapter = moshi.adapter(ApiErrorDto::class.java)

    private var cachedBaseUrl: String? = null
    private var cachedService: AccentVoiceApiService? = null

    private fun sanitizeSecretValue(raw: String, prefixName: String): String {
        var value = raw.trim().trim('"', '\'')
        val prefix = "$prefixName="
        if (value.startsWith(prefix, ignoreCase = true)) {
            value = value.substring(prefix.length).trim().trim('"', '\'')
        }
        return value
    }

    fun resolveBaseUrl(overrideUrl: String): String {
        val raw = overrideUrl.ifBlank { BuildConfig.ACCENT_API_BASE_URL }
        val candidate = sanitizeSecretValue(raw, "ACCENT_API_BASE_URL")
        if (candidate.isBlank() ||
            candidate.contains("your-render-service", ignoreCase = true) ||
            candidate.contains("<your-render-service>", ignoreCase = true)
        ) {
            throw IllegalStateException(
                "Set your Render API URL (ACCENT_API_BASE_URL) in AI Studio Secrets or Settings."
            )
        }
        val withScheme = if (candidate.startsWith("http://") || candidate.startsWith("https://")) {
            candidate
        } else {
            "https://$candidate"
        }
        val trimmed = withScheme.trimEnd('/')
        val withApiPath = when {
            trimmed.endsWith("/api/v1") -> trimmed
            else -> "$trimmed/api/v1"
        }
        return "$withApiPath/"
    }

    private fun requireApiKey(): String {
        val key = sanitizeSecretValue(BuildConfig.ACCENT_API_KEY_1, "ACCENT_API_KEY_1")
        if (key.isBlank() || key == "YOUR_ACCENT_API_KEY_1") {
            throw IllegalStateException(
                "ACCENT_API_KEY_1 is missing. Add it in the AI Studio Secrets panel and rebuild."
            )
        }
        return key
    }

    @Synchronized
    private fun getService(overrideUrl: String): AccentVoiceApiService {
        val normalizedUrl = resolveBaseUrl(overrideUrl)
        val existing = cachedService
        if (existing != null && cachedBaseUrl == normalizedUrl) {
            return existing
        }

        val apiKey = requireApiKey()
        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .header("X-API-Key", apiKey)
                .header("Accept", "*/*")
                .build()
            chain.proceed(request)
        }

        val logger = HttpLoggingInterceptor { message ->
            Log.d(TAG, message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BASIC
            redactHeader("X-API-Key")
        }

        val okHttp = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logger)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        val service = Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AccentVoiceApiService::class.java)

        cachedBaseUrl = normalizedUrl
        cachedService = service
        return service
    }

    suspend fun fetchVoices(overrideUrl: String): List<ApiVoiceDto> {
        val service = getService(overrideUrl)
        val response = service.getVoices()
        if (!response.isSuccessful) {
            throw IllegalStateException(parseErrorMessage(response.code(), response.errorBody()?.string()))
        }
        return response.body()?.voices.orEmpty()
    }

    suspend fun synthesizeSpeechMp3(
        overrideUrl: String,
        text: String,
        voiceId: String,
        rate: Int = 0,
        pitch: Int = 0
    ): ByteArray {
        val service = getService(overrideUrl)
        val response = service.synthesizeSpeech(
            TtsRequestDto(
                text = text,
                voiceId = voiceId,
                rate = rate.coerceIn(-50, 50),
                pitch = pitch.coerceIn(-25, 25)
            )
        )
        if (!response.isSuccessful) {
            throw IllegalStateException(parseErrorMessage(response.code(), response.errorBody()?.string()))
        }
        val bytes = response.body()?.bytes()
            ?: throw IllegalStateException("The TTS endpoint returned an empty response.")
        if (bytes.isEmpty()) {
            throw IllegalStateException("The TTS endpoint returned empty MP3 audio.")
        }
        return bytes
    }

    private fun parseErrorMessage(code: Int, rawBody: String?): String {
        val apiError = try {
            if (!rawBody.isNullOrBlank()) errorAdapter.fromJson(rawBody)?.error else null
        } catch (_: Exception) {
            null
        }
        return when {
            !apiError.isNullOrBlank() -> apiError
            code == 401 -> "Unauthorized (401): Check ACCENT_API_KEY_1 in AI Studio Secrets."
            code == 400 -> "Invalid speech request or unsupported voice (400)."
            code == 413 -> "Text exceeds the server request size limit (413)."
            code == 502 -> "Speech generation failed on the server (502). Please retry."
            else -> "API request failed with HTTP $code."
        }
    }
}
