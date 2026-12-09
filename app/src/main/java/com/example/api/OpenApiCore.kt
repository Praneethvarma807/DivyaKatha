package com.example.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.local.ApiCacheEntity
import com.example.data.local.DevotionalDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Environment-driven Open API configuration.
 * - Uses public verified open API endpoints by default (Wikipedia REST v1, Wikimedia Commons,
 *   Vedic Scriptures Open Gita JSON, Sunrise-Sunset Astronomical API).
 * - Supports optional third-party OpenAI-compatible AI provider configured securely through
 *   AI Studio Secrets (`BuildConfig.OPENAI_API_KEY`). Secrets are never hardcoded in source.
 */
data class OpenApiConfig(
    val environment: String = if (BuildConfig.DEBUG) "debug" else "production",
    val wikipediaRestBaseTemplate: String = "https://%s.wikipedia.org/api/rest_v1",
    val wikimediaCommonsApiUrl: String = "https://commons.wikimedia.org/w/api.php",
    val vedicScripturesBaseUrl: String = "https://vedicscriptures.github.io",
    val sunriseSunsetBaseUrl: String = "https://api.sunrise-sunset.org/json",
    val openAiBaseUrl: String = "https://api.openai.com/v1",
    val openAiModel: String = "gpt-4o-mini",
    val connectTimeoutSec: Long = 10L,
    val readTimeoutSec: Long = 15L,
    val writeTimeoutSec: Long = 15L,
    val maxRetries: Int = 2,
    val initialRetryDelayMs: Long = 450L,
    val defaultCacheTtlMs: Long = 24L * 60 * 60 * 1000,
    val enableDebugLogging: Boolean = BuildConfig.DEBUG,
    val userAgent: String = "DivyaKathaluAndroid/${BuildConfig.VERSION_NAME} (Telugu Devotional App)"
) {
    companion object {
        private const val PLACEHOLDER_OPENAI_KEY = "OPENAI_API_KEY_DEFAULT_VALUE"
    }

    /**
     * Reads optional OpenAI API key from BuildConfig (injected via Secrets Gradle Plugin).
     * Returns null if unset or still holding the placeholder value.
     */
    fun resolveOptionalOpenAiApiKey(): String? {
        val raw = runCatching { BuildConfig.OPENAI_API_KEY.trim() }.getOrDefault("")
        if (raw.isBlank() || raw == PLACEHOLDER_OPENAI_KEY || raw.startsWith("YOUR_")) {
            return null
        }
        return raw
    }

    val isOpenAiConfigured: Boolean
        get() = resolveOptionalOpenAiApiKey() != null
}

sealed interface ApiResult<out T> {
    data class Success<T>(
        val data: T,
        val fromCache: Boolean = false,
        val sourceName: String = ""
    ) : ApiResult<T>

    data class OfflineFallback<T>(
        val data: T,
        val reason: String
    ) : ApiResult<T>

    data class Error(
        val message: String,
        val httpCode: Int? = null,
        val cause: Throwable? = null
    ) : ApiResult<Nothing>
}

interface ApiCacheStore {
    suspend fun get(key: String, allowExpired: Boolean = false): ApiCacheEntity?
    suspend fun put(entry: ApiCacheEntity)
    suspend fun pruneExpired(nowMillis: Long = System.currentTimeMillis())
}

class RoomApiCacheStore(private val dao: DevotionalDao) : ApiCacheStore {
    private val memory = ConcurrentHashMap<String, ApiCacheEntity>()

    override suspend fun get(key: String, allowExpired: Boolean): ApiCacheEntity? {
        val now = System.currentTimeMillis()
        val mem = memory[key]
        if (mem != null && (allowExpired || mem.expiresAt >= now)) {
            return mem
        }
        return withContext(Dispatchers.IO) {
            val disk = runCatching { dao.getApiCache(key) }.getOrNull() ?: return@withContext null
            memory[key] = disk
            if (allowExpired || disk.expiresAt >= now) disk else null
        }
    }

    override suspend fun put(entry: ApiCacheEntity) {
        memory[entry.cacheKey] = entry
        withContext(Dispatchers.IO) {
            runCatching { dao.upsertApiCache(entry) }
        }
    }

    override suspend fun pruneExpired(nowMillis: Long) {
        memory.entries.removeIf { it.value.expiresAt < nowMillis }
        withContext(Dispatchers.IO) {
            runCatching { dao.pruneExpiredApiCache(nowMillis) }
        }
    }
}

class InMemoryApiCacheStore : ApiCacheStore {
    private val map = ConcurrentHashMap<String, ApiCacheEntity>()

    override suspend fun get(key: String, allowExpired: Boolean): ApiCacheEntity? {
        val now = System.currentTimeMillis()
        val entry = map[key] ?: return null
        return if (allowExpired || entry.expiresAt >= now) entry else null
    }

    override suspend fun put(entry: ApiCacheEntity) {
        map[entry.cacheKey] = entry
    }

    override suspend fun pruneExpired(nowMillis: Long) {
        map.entries.removeIf { it.value.expiresAt < nowMillis }
    }
}

/**
 * Centralized OkHttp REST client supporting:
 * - Configurable connect/read/write timeouts
 * - Automatic exponential-backoff retry for transient IO / 429 / 5xx responses
 * - Room + in-memory TTL response caching with graceful stale-cache offline fallback
 * - Connectivity pre-check
 * - Debug-only HTTP logging (strictly redacted headers, disabled in release builds)
 */
class OpenApiHttpClient(
    val config: OpenApiConfig = OpenApiConfig(),
    private val cacheStore: ApiCacheStore = InMemoryApiCacheStore(),
    private val isOnlineProvider: () -> Boolean = { true },
    customClient: OkHttpClient? = null
) {
    companion object {
        private const val TAG = "OpenApiHttpClient"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    private val okHttpClient: OkHttpClient = customClient ?: OkHttpClient.Builder()
        .connectTimeout(config.connectTimeoutSec, TimeUnit.SECONDS)
        .readTimeout(config.readTimeoutSec, TimeUnit.SECONDS)
        .writeTimeout(config.writeTimeoutSec, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .apply {
            if (config.enableDebugLogging) {
                val logger = HttpLoggingInterceptor { msg -> Log.d(TAG, msg) }.apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                    redactHeader("Authorization")
                    redactHeader("X-Api-Key")
                }
                addInterceptor(logger)
            }
        }
        .build()

    suspend fun getJsonWithCache(
        url: String,
        serviceName: String,
        cacheKey: String = url,
        ttlMs: Long = config.defaultCacheTtlMs,
        headers: Map<String, String> = emptyMap(),
        forceRefresh: Boolean = false
    ): ApiResult<JSONObject> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            val cached = cacheStore.get(cacheKey, allowExpired = false)
            if (cached != null) {
                parseJsonSafe(cached.payloadJson)?.let { json ->
                    return@withContext ApiResult.Success(json, fromCache = true, sourceName = "$serviceName (cached)")
                }
            }
        }

        if (!isOnlineProvider()) {
            val stale = cacheStore.get(cacheKey, allowExpired = true)
            if (stale != null) {
                parseJsonSafe(stale.payloadJson)?.let { json ->
                    return@withContext ApiResult.OfflineFallback(json, "Offline — serving cached $serviceName data")
                }
            }
            return@withContext ApiResult.Error("No internet connection and no cached response for $serviceName.")
        }

        val networkResult = executeWithRetry(
            requestBuilder = {
                Request.Builder()
                    .url(url)
                    .header("User-Agent", config.userAgent)
                    .header("Accept", "application/json")
                    .apply { headers.forEach { (k, v) -> header(k, v) } }
                    .get()
                    .build()
            },
            serviceName = serviceName
        )

        when (networkResult) {
            is ApiResult.Success -> {
                val body = networkResult.data
                val parsed = parseJsonSafe(body)
                if (parsed != null) {
                    val now = System.currentTimeMillis()
                    cacheStore.put(
                        ApiCacheEntity(
                            cacheKey = cacheKey,
                            serviceName = serviceName,
                            payloadJson = body,
                            cachedAt = now,
                            expiresAt = now + ttlMs
                        )
                    )
                    ApiResult.Success(parsed, fromCache = false, sourceName = serviceName)
                } else {
                    serveStaleOrError(cacheKey, serviceName, "Invalid JSON received from $serviceName")
                }
            }
            is ApiResult.Error -> {
                serveStaleOrError(cacheKey, serviceName, networkResult.message, networkResult.httpCode, networkResult.cause)
            }
            is ApiResult.OfflineFallback -> {
                val parsed = parseJsonSafe(networkResult.data)
                if (parsed != null) ApiResult.OfflineFallback(parsed, networkResult.reason)
                else ApiResult.Error("Invalid cached payload for $serviceName")
            }
        }
    }

    suspend fun postJson(
        url: String,
        bodyJson: String,
        serviceName: String,
        headers: Map<String, String> = emptyMap()
    ): ApiResult<JSONObject> = withContext(Dispatchers.IO) {
        if (!isOnlineProvider()) {
            return@withContext ApiResult.Error("Device is offline; cannot reach $serviceName.")
        }
        val raw = executeWithRetry(
            requestBuilder = {
                Request.Builder()
                    .url(url)
                    .header("User-Agent", config.userAgent)
                    .header("Accept", "application/json")
                    .apply { headers.forEach { (k, v) -> header(k, v) } }
                    .post(bodyJson.toRequestBody(JSON_MEDIA_TYPE))
                    .build()
            },
            serviceName = serviceName
        )
        when (raw) {
            is ApiResult.Success -> {
                val parsed = parseJsonSafe(raw.data)
                if (parsed != null) ApiResult.Success(parsed, fromCache = false, sourceName = serviceName)
                else ApiResult.Error("Malformed JSON returned by $serviceName.")
            }
            is ApiResult.Error -> raw
            is ApiResult.OfflineFallback -> ApiResult.Error(raw.reason)
        }
    }

    private suspend fun serveStaleOrError(
        cacheKey: String,
        serviceName: String,
        errorMessage: String,
        httpCode: Int? = null,
        cause: Throwable? = null
    ): ApiResult<JSONObject> {
        val stale = cacheStore.get(cacheKey, allowExpired = true)
        if (stale != null) {
            parseJsonSafe(stale.payloadJson)?.let { json ->
                return ApiResult.OfflineFallback(json, "Fallback to cached $serviceName ($errorMessage)")
            }
        }
        return ApiResult.Error(errorMessage, httpCode, cause)
    }

    private suspend fun executeWithRetry(
        requestBuilder: () -> Request,
        serviceName: String
    ): ApiResult<String> {
        var attempt = 0
        var delayMs = config.initialRetryDelayMs
        var lastError: ApiResult.Error = ApiResult.Error("Request failed for $serviceName")

        while (attempt <= config.maxRetries) {
            try {
                val request = requestBuilder()
                okHttpClient.newCall(request).execute().use { response ->
                    val code = response.code
                    val bodyString = response.body?.string().orEmpty()
                    if (response.isSuccessful) {
                        return if (bodyString.isNotBlank()) {
                            ApiResult.Success(bodyString, fromCache = false, sourceName = serviceName)
                        } else {
                            ApiResult.Error("Empty response body from $serviceName", httpCode = code)
                        }
                    }
                    lastError = ApiResult.Error(
                        message = "$serviceName HTTP $code",
                        httpCode = code
                    )
                    val retryable = code == 429 || code in 500..599
                    if (!retryable || attempt == config.maxRetries) {
                        return lastError
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (io: IOException) {
                lastError = ApiResult.Error(
                    message = "$serviceName network error: ${io.localizedMessage ?: "timeout/IO"}",
                    cause = io
                )
                if (attempt == config.maxRetries) {
                    return lastError
                }
            } catch (e: Exception) {
                return ApiResult.Error(
                    message = "$serviceName unexpected error: ${e.localizedMessage ?: "unknown"}",
                    cause = e
                )
            }

            delay(delayMs)
            delayMs = (delayMs * 2L).coerceAtMost(4_000L)
            attempt++
        }
        return lastError
    }

    fun parseJsonSafe(raw: String): JSONObject? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("{")) return null
        return runCatching { JSONObject(trimmed) }.getOrNull()
    }
}
