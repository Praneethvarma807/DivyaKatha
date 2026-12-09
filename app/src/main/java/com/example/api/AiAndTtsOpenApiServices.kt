package com.example.api

import android.content.Context
import android.util.Log
import com.example.data.DevotionalRepository
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.example.service.BhaktiAiRepository
import com.example.service.BhaktiAiResult
import com.example.service.FirebaseAIService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONArray
import org.json.JSONObject

enum class AiProviderMode {
    FIREBASE_AI_LOGIC,
    OPENAI_COMPATIBLE_REST
}

/**
 * 10. Configurable AI Devotional Assistant API Service.
 * - Primary zero-key provider: [FirebaseAIService] (Firebase AI Logic with Gemini 4 Hydrogen + 3.5 Flash-Lite failover).
 * - Optional configurable REST provider: OpenAI-compatible Chat Completions endpoint when
 *   `OPENAI_API_KEY` is securely supplied via AI Studio Secrets (never hardcoded in source).
 * - Automatically detects offline state and surfaces clear, respectful error messages without crashing.
 */
interface AiDevotionalApiService : BhaktiAiRepository {
    val activeProviderMode: AiProviderMode
    val activeProviderLabel: String
    fun setPreferredProvider(mode: AiProviderMode)
    fun isOpenAiAvailable(): Boolean
    suspend fun syncMessageIfSignedIn(message: AiChatMessage, languageCode: String)
    suspend fun clearRemoteHistoryIfSignedIn()
}

class ConfigurableAiDevotionalApiService(
    val firebaseAiService: FirebaseAIService,
    private val httpClient: OpenApiHttpClient,
    private val isOnlineProvider: () -> Boolean
) : AiDevotionalApiService {

    companion object {
        private const val TAG = "AiDevotionalApi"
        private const val SYSTEM_PROMPT = """
You are "Divya Bhakti Sahayakudu" (దివ్య భక్తి సహాయకుడు), a warm, scholarly, respectful spiritual companion inside the Divya Kathalu Telugu devotional app.
Answer questions about Ramayanam, Bhagavatam, Bhagavad Gita, Hanuman Charitra, Lord Rama, Lord Krishna, Lord Shiva, Goddess Devi, Hindu festivals, Puranas, temples, and daily devotional practices.
Respond in the user's language (Telugu, English, Hindi, Tamil, Kannada, or Malayalam). Include scripture/source references wherever appropriate. Keep answers clear, reverent, and mobile-friendly.
"""
    }

    @Volatile
    private var preferredMode: AiProviderMode = AiProviderMode.FIREBASE_AI_LOGIC

    override val activeProviderMode: AiProviderMode
        get() = if (preferredMode == AiProviderMode.OPENAI_COMPATIBLE_REST && isOpenAiAvailable()) {
            AiProviderMode.OPENAI_COMPATIBLE_REST
        } else {
            AiProviderMode.FIREBASE_AI_LOGIC
        }

    override val activeProviderLabel: String
        get() = when (activeProviderMode) {
            AiProviderMode.FIREBASE_AI_LOGIC -> "Firebase AI Logic (Gemini)"
            AiProviderMode.OPENAI_COMPATIBLE_REST -> "OpenAI (${httpClient.config.openAiModel})"
        }

    override val isLiveAiEnabled: Boolean = true

    override val statusNoticeTelugu: String
        get() = when (activeProviderMode) {
            AiProviderMode.FIREBASE_AI_LOGIC ->
                "Firebase AI Logic (Gemini) అనుసంధానించబడింది — తెలుగు, English & బహుభాషా భక్తి ప్రశ్నలు అడగండి."
            AiProviderMode.OPENAI_COMPATIBLE_REST ->
                "OpenAI REST Provider (${httpClient.config.openAiModel}) అనుసంధానించబడింది — తెలుగు & English భక్తి ప్రశ్నలు అడగండి."
        }

    override fun setPreferredProvider(mode: AiProviderMode) {
        preferredMode = mode
    }

    override fun isOpenAiAvailable(): Boolean = httpClient.config.isOpenAiConfigured

    override suspend fun askQuestionTelugu(question: String): BhaktiAiResult {
        val sb = StringBuilder()
        streamDevotionalAnswer(question, emptyList(), AppLanguage.TELUGU).collect { sb.append(it) }
        return BhaktiAiResult(answerTelugu = sb.toString().trim(), isSampleResponse = false)
    }

    override fun streamDevotionalAnswer(
        question: String,
        history: List<AiChatMessage>,
        preferredLanguage: AppLanguage
    ): Flow<String> {
        if (activeProviderMode == AiProviderMode.OPENAI_COMPATIBLE_REST) {
            return streamViaOpenAiOrFallback(question, history, preferredLanguage)
        }
        return firebaseAiService.streamDevotionalAnswer(question, history, preferredLanguage)
    }

    private fun streamViaOpenAiOrFallback(
        question: String,
        history: List<AiChatMessage>,
        preferredLanguage: AppLanguage
    ): Flow<String> = flow {
        val apiKey = httpClient.config.resolveOptionalOpenAiApiKey()
        if (apiKey.isNullOrBlank()) {
            firebaseAiService.streamDevotionalAnswer(question, history, preferredLanguage).collect { emit(it) }
            return@flow
        }
        if (!isOnlineProvider()) {
            throw IllegalStateException("No internet connection. Please reconnect to ask the AI Devotional Assistant.")
        }

        val payload = buildOpenAiRequestPayload(
            model = httpClient.config.openAiModel,
            question = question,
            history = history,
            preferredLanguage = preferredLanguage
        )
        val res = httpClient.postJson(
            url = "${httpClient.config.openAiBaseUrl.trimEnd('/')}/chat/completions",
            bodyJson = payload.toString(),
            serviceName = "OpenAIChatAPI",
            headers = mapOf("Authorization" to "Bearer $apiKey")
        )
        when (res) {
            is ApiResult.Success -> {
                val text = extractOpenAiReply(res.data)
                if (!text.isNullOrBlank()) {
                    emit(text)
                } else {
                    Log.w(TAG, "OpenAI returned empty content; falling back to Firebase AI Logic.")
                    firebaseAiService.streamDevotionalAnswer(question, history, preferredLanguage).collect { emit(it) }
                }
            }
            is ApiResult.Error -> {
                Log.w(TAG, "OpenAI REST call failed (${res.message}); failing over to Firebase AI Logic.")
                try {
                    firebaseAiService.streamDevotionalAnswer(question, history, preferredLanguage).collect { emit(it) }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (_: Exception) {
                    throw IllegalStateException(res.message)
                }
            }
            is ApiResult.OfflineFallback -> {
                throw IllegalStateException(res.reason)
            }
        }
    }

    fun buildOpenAiRequestPayload(
        model: String,
        question: String,
        history: List<AiChatMessage>,
        preferredLanguage: AppLanguage
    ): JSONObject {
        val messages = JSONArray()
        messages.put(
            JSONObject()
                .put("role", "system")
                .put("content", "${SYSTEM_PROMPT.trimIndent()}\nPreferred response language: ${preferredLanguage.englishName} (${preferredLanguage.nativeName}).")
        )
        history.filter { it.id != "welcome_msg" && it.textTelugu.isNotBlank() }
            .takeLast(12)
            .forEach { msg ->
                messages.put(
                    JSONObject()
                        .put("role", if (msg.isUser) "user" else "assistant")
                        .put("content", msg.textTelugu)
                )
            }
        messages.put(JSONObject().put("role", "user").put("content", question.trim()))
        return JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.5)
    }

    fun extractOpenAiReply(json: JSONObject): String? {
        return json.optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
    }

    override suspend fun syncMessageIfSignedIn(message: AiChatMessage, languageCode: String) {
        firebaseAiService.syncMessageToFirestoreIfSignedIn(message, languageCode)
    }

    override suspend fun clearRemoteHistoryIfSignedIn() {
        firebaseAiService.clearFirestoreChatHistoryIfSignedIn()
    }
}

/**
 * 11. Text-to-Speech Provider Abstraction (Offline Android TTS + Pluggable Cloud TTS).
 * Allows plugging in a cloud TTS provider later without rewriting story narration screens.
 */
data class TtsVoiceCapability(
    val language: AppLanguage,
    val providerName: String,
    val isOfflineAvailable: Boolean,
    val isCloudProviderConfigured: Boolean,
    val fallbackHint: String
)

interface CloudTtsApiService {
    val providerName: String
    val isCloudTtsConfigured: Boolean
    fun describeCapability(language: AppLanguage, isDeviceVoiceInstalled: Boolean): TtsVoiceCapability
}

class DefaultCloudTtsApiService(
    private val config: OpenApiConfig
) : CloudTtsApiService {
    override val providerName: String
        get() = if (isCloudTtsConfigured) "OpenAI Speech / Android TTS Hybrid" else "Android On-Device Neural TTS"

    override val isCloudTtsConfigured: Boolean
        get() = config.isOpenAiConfigured

    override fun describeCapability(language: AppLanguage, isDeviceVoiceInstalled: Boolean): TtsVoiceCapability {
        val hint = when {
            isDeviceVoiceInstalled -> "${language.nativeName} voice ready offline."
            isCloudTtsConfigured -> "${language.nativeName} device voice pack missing; cloud/device fallback active."
            else -> "${language.nativeName} voice pack not installed on device; using system voice fallback (tap Install Voice)."
        }
        return TtsVoiceCapability(
            language = language,
            providerName = providerName,
            isOfflineAvailable = isDeviceVoiceInstalled,
            isCloudProviderConfigured = isCloudTtsConfigured,
            fallbackHint = hint
        )
    }
}

/**
 * Centralized Registry exposing all 12 configurable Open API services and shared network/cache utilities.
 */
class OpenApiRegistry(
    context: Context,
    repository: DevotionalRepository,
    cacheStore: ApiCacheStore,
    val connectivityMonitor: NetworkConnectivityMonitor,
    val config: OpenApiConfig = OpenApiConfig()
) {
    val httpClient = OpenApiHttpClient(
        config = config,
        cacheStore = cacheStore,
        isOnlineProvider = { connectivityMonitor.checkCurrentlyOnline() }
    )

    val storiesApi: DevotionalStoriesApiService = DefaultDevotionalStoriesApiService(repository, httpClient)
    val ramayanamApi: RamayanamApiService = DefaultRamayanamApiService(repository, httpClient)
    val bhagavatamApi: BhagavatamApiService = DefaultBhagavatamApiService(repository, httpClient)
    val hanumanApi: HanumanCharitraApiService = DefaultHanumanCharitraApiService(repository, httpClient)
    val teluguDevotionalApi: TeluguDevotionalApiService = DefaultTeluguDevotionalApiService(httpClient)
    val songsApi: BhajansSongsApiService = DefaultBhajansSongsApiService(repository, httpClient)
    val templesApi: TempleInfoApiService = DefaultTempleInfoApiService(repository, httpClient)
    val festivalsApi: FestivalInfoApiService = DefaultFestivalInfoApiService(repository, httpClient)
    val wallpapersApi: DevotionalWallpapersApiService = DefaultDevotionalWallpapersApiService(repository, httpClient)
    val aiDevotionalApi: AiDevotionalApiService = ConfigurableAiDevotionalApiService(
        firebaseAiService = FirebaseAIService(context),
        httpClient = httpClient,
        isOnlineProvider = { connectivityMonitor.checkCurrentlyOnline() }
    )
    val ttsApi: CloudTtsApiService = DefaultCloudTtsApiService(config)
    val multilingualApi: MultilingualContentApiService = DefaultMultilingualContentApiService(httpClient)

    fun release() {
        connectivityMonitor.release()
    }
}
