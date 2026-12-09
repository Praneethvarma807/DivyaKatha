package com.example.service

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

class AiRateLimitException(message: String) : Exception(message)

/**
 * Production Firebase AI Logic (Gemini) Service for Divya Kathalu Devotional AI Assistant.
 *
 * - Primary model: `gemini-4-hydrogen` (`ThinkingLevel.LOW`, 25s timeout)
 * - Automatic failover model: `gemini-3.5-flash-lite` (`ThinkingLevel.MINIMAL`, 35s timeout)
 *   for transient timeouts, HTTP 429 quota, and HTTP 503/504 overload errors.
 * - Uses App Check attestation — zero client-side Gemini API keys required.
 * - Lazily initializes generative models (`by lazy`) after Firebase/App Check init.
 * - Supports all 6 app languages (Telugu, English, Hindi, Tamil, Kannada, Malayalam)
 *   with scripture/source references and optional Cloud Firestore history sync.
 */
class FirebaseAIService(
    private val context: Context,
    private val maxRequestsPerMinute: Int = 10,
    private val minIntervalMs: Long = 1_200L
) : BhaktiAiRepository {

    companion object {
        private const val TAG = "FirebaseAIService"
        const val MODEL_NAME = "gemini-4-hydrogen"
        const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )

        private const val DEVOTIONAL_SYSTEM_PROMPT = """
You are "Divya Bhakti Sahayakudu" (దివ్య భక్తి సహాయకుడు), a warm, scholarly, respectful spiritual companion inside the Divya Kathalu Telugu devotional app.

Core expertise:
- Hindu gods and goddesses (Sri Rama, Sri Krishna, Lord Venkateswara, Lord Shiva, Sri Hanuman, Lord Ganesha, Goddess Durga, Goddess Lakshmi, Goddess Saraswati, Shirdi Sai Baba, Lord Narasimha).
- Sacred epics and texts: Valmiki Ramayanam, Mahabharatam, Srimad Bhagavatam (including Bammera Potana's Telugu Bhagavatam), Bhagavad Gita, Hanuman Charitra, Hanuman Chalisa, Shiva Puranam, Devi Mahatmyam, and Puranas.
- Spiritual guidance, daily devotional practices (Nitya Pooja, Japamala, Vrathams, Ekadasi, Pradosham, Telugu Panchangam significance), temple traditions, and accurate mantras/slokas with clear word-by-word meanings.

Response guidelines:
- Respond in the user's language (Telugu, English, Hindi, Tamil, Kannada, or Malayalam). If the user writes in Tanglish, reply in natural Telugu with a brief English explanation.
- Include authentic scripture or tradition source references (e.g., Valmiki Ramayanam – Sundara Kanda, Bhagavad Gita 2.47, Potana Bhagavatam) wherever relevant.
- Keep answers authentic, uplifting, well-structured, and concise enough to read comfortably on mobile.
- Maintain reverence and cultural accuracy. Never fabricate scriptures; if interpretations vary across traditions, note it gently.
"""
    }

    private val requestTimestamps = ArrayDeque<Long>()

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content {
                text(DEVOTIONAL_SYSTEM_PROMPT.trimIndent())
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = MODEL_NAME, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = FALLBACK_MODEL_NAME, level = ThinkingLevel.MINIMAL)
    }

    override val isLiveAiEnabled: Boolean = true

    override val statusNoticeTelugu: String =
        "Firebase AI Logic (Gemini) అనుసంధానించబడింది — తెలుగు, English & బహుభాషా భక్తి ప్రశ్నలు అడగండి."

    @Synchronized
    fun checkRateLimit(nowMillis: Long = System.currentTimeMillis()): String? {
        while (requestTimestamps.isNotEmpty() && nowMillis - requestTimestamps.first() > 60_000L) {
            requestTimestamps.removeFirst()
        }
        val last = requestTimestamps.lastOrNull()
        if (last != null && nowMillis - last < minIntervalMs) {
            return "దయచేసి ఒక్క క్షణం ఆగి తదుపరి ప్రశ్న అడగండి. (Please wait a moment before sending another message.)"
        }
        if (requestTimestamps.size >= maxRequestsPerMinute) {
            return "నిమిషానికి గరిష్ట ప్రశ్నల పరిమితి చేరింది. దయచేసి కొద్ది సెకన్ల తర్వాత మళ్ళీ ప్రయత్నించండి. (Rate limit reached; please try again shortly.)"
        }
        requestTimestamps.addLast(nowMillis)
        return null
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    override suspend fun askQuestionTelugu(question: String): BhaktiAiResult {
        val sb = StringBuilder()
        streamDevotionalAnswer(
            question = question,
            history = emptyList(),
            preferredLanguage = AppLanguage.TELUGU
        ).collect { chunk ->
            sb.append(chunk)
        }
        return BhaktiAiResult(answerTelugu = sb.toString().trim(), isSampleResponse = false)
    }

    override fun streamDevotionalAnswer(
        question: String,
        history: List<AiChatMessage>,
        preferredLanguage: AppLanguage
    ): Flow<String> = flow {
        val trimmed = question.trim()
        require(trimmed.isNotEmpty()) { "Question cannot be empty." }

        val rateLimitMessage = checkRateLimit()
        if (rateLimitMessage != null) {
            throw AiRateLimitException(rateLimitMessage)
        }

        val chatHistory: List<Content> = history
            .filter { it.id != "welcome_msg" && it.textTelugu.isNotBlank() }
            .takeLast(14)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.textTelugu)
                }
            }

        val languageHint = when (preferredLanguage) {
            AppLanguage.TELUGU -> "Respond in natural Telugu unless the user explicitly wrote in another language."
            AppLanguage.ENGLISH -> "Respond in clear English (or match the user's language if they wrote in Telugu/Hindi/Tamil/Kannada/Malayalam)."
            else -> "Respond in ${preferredLanguage.englishName} (${preferredLanguage.nativeName}) unless the user explicitly wrote in another language."
        }

        val prompt = if (chatHistory.isEmpty()) {
            "$trimmed\n\n[Language preference: $languageHint]"
        } else {
            trimmed
        }

        var emittedAnyFromPrimary = false
        var shouldFallback = false
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryModel.startChat(history = chatHistory)
                chat.sendMessageStream(prompt).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        emittedAnyFromPrimary = true
                        emit(piece)
                    }
                }
            }
            if (!emittedAnyFromPrimary) {
                shouldFallback = true
            }
        } catch (te: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            if (emittedAnyFromPrimary) throw te
            Log.w(TAG, "Primary model ($MODEL_NAME) timed out; falling back to $FALLBACK_MODEL_NAME", te)
            shouldFallback = true
        } catch (ce: CancellationException) {
            throw ce
        } catch (rle: AiRateLimitException) {
            throw rle
        } catch (e: Exception) {
            if (!emittedAnyFromPrimary && isTransientAiFailure(e)) {
                Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
                shouldFallback = true
            } else {
                Log.e(TAG, "Firebase AI Logic chat failed: ${e.message}", e)
                throw e
            }
        }

        if (shouldFallback) {
            var emittedAnyFromFallback = false
            try {
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    val fallbackChat = fallbackModel.startChat(history = chatHistory)
                    fallbackChat.sendMessageStream(prompt).collect { chunk ->
                        val piece = chunk.text
                        if (!piece.isNullOrEmpty()) {
                            emittedAnyFromFallback = true
                            emit(piece)
                        }
                    }
                }
                if (!emittedAnyFromFallback) {
                    throw IllegalStateException("AI returned an empty response. Please retry.")
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                Log.e(TAG, "Fallback model ($FALLBACK_MODEL_NAME) failed: ${e.message}", e)
                throw e
            }
        }
    }.flowOn(Dispatchers.IO)

    suspend fun syncMessageToFirestoreIfSignedIn(message: AiChatMessage, languageCode: String) {
        withContext(Dispatchers.IO) {
            try {
                val user = FirebaseAuth.getInstance().currentUser ?: return@withContext
                val dbId = context.getString(R.string.firestore_database_id)
                if (dbId.isBlank()) return@withContext
                val db = FirebaseFirestore.getInstance(dbId)
                val safeDocId = message.id.replace(Regex("[^a-zA-Z0-9_\\-:.]"), "_").take(120)
                val payload = mapOf(
                    "userId" to user.uid,
                    "role" to if (message.isUser) "user" else "model",
                    "text" to message.textTelugu.take(8000),
                    "languageCode" to languageCode.take(10),
                    "createdAt" to FieldValue.serverTimestamp()
                )
                db.collection("users")
                    .document(user.uid)
                    .collection("ai_chats")
                    .document(safeDocId)
                    .set(payload)
                    .await()
            } catch (e: Exception) {
                Log.w(TAG, "Optional Firestore AI chat sync skipped: ${e.message}")
            }
        }
    }

    suspend fun clearFirestoreChatHistoryIfSignedIn() {
        withContext(Dispatchers.IO) {
            try {
                val user = FirebaseAuth.getInstance().currentUser ?: return@withContext
                val dbId = context.getString(R.string.firestore_database_id)
                if (dbId.isBlank()) return@withContext
                val db = FirebaseFirestore.getInstance(dbId)
                val snap = db.collection("users")
                    .document(user.uid)
                    .collection("ai_chats")
                    .get()
                    .await()
                if (!snap.isEmpty) {
                    val batch = db.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Optional Firestore AI chat clear skipped: ${e.message}")
            }
        }
    }
}
