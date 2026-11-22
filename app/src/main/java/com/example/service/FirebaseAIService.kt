package com.example.service

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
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
 * - Uses Firebase AI Logic (`Firebase.ai`) with `gemini-3.8-flash` — no API key required on device.
 * - Lazily initializes the generative model (`by lazy`) so Firebase/App Check initialization completes first.
 * - Supports Telugu & English multi-turn devotional conversations with streaming responses.
 * - Enforces client-side rate limiting (sliding window + minimum cooldown) to prevent accidental spam.
 * - Syncs chat history to Cloud Firestore (`/users/{userId}/ai_chats/{messageId}`) when the user is
 *   authenticated with Firebase Auth, using the named database from `R.string.firestore_database_id`.
 * - Never returns fake/static fallback answers on network/service failures; errors propagate cleanly to the UI.
 */
class FirebaseAIService(
    private val context: Context,
    private val maxRequestsPerMinute: Int = 10,
    private val minIntervalMs: Long = 1_200L
) : BhaktiAiRepository {

    companion object {
        private const val TAG = "FirebaseAIService"
        const val MODEL_NAME = "gemini-3.8-flash"
        private const val REQUEST_TIMEOUT_MS = 60_000L

        private const val DEVOTIONAL_SYSTEM_PROMPT = """
You are "Divya Bhakti Sahayakudu" (దివ్య భక్తి సహాయకుడు), a warm, scholarly, respectful spiritual companion inside the Divya Kathalu Telugu devotional app.

Core expertise:
- Hindu gods and goddesses (Sri Rama, Sri Krishna, Lord Venkateswara, Lord Shiva, Sri Hanuman, Lord Ganesha, Goddess Durga, Goddess Lakshmi, Goddess Saraswati, Shirdi Sai Baba, Lord Narasimha).
- Sacred epics and texts: Valmiki Ramayanam, Mahabharatam, Srimad Bhagavatam (including Bammera Potana's Telugu Bhagavatam), Bhagavad Gita, Hanuman Charitra, Hanuman Chalisa, Shiva Puranam, Devi Mahatmyam, and Puranas.
- Spiritual guidance, daily devotional practices (Nitya Pooja, Japamala, Vrathams, Ekadasi, Pradosham, Telugu Panchangam significance), temple traditions, and accurate mantras/slokas with clear word-by-word meanings.

Response guidelines:
- Respond in natural, graceful Telugu when the user writes in Telugu or requests Telugu.
- Respond in clear, respectful English when the user writes in English (including relevant Sanskrit/Telugu terms where helpful).
- If the user asks in Tanglish (Telugu written in English script), reply in natural Telugu with a brief English explanation if helpful.
- Keep answers authentic, uplifting, well-structured, and concise enough to read comfortably on mobile (use short paragraphs or bullet points).
- Maintain reverence and cultural accuracy. Never fabricate scriptures; if an interpretation varies across traditions, note it gently.
"""
    }

    private val requestTimestamps = ArrayDeque<Long>()

    private val generativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = MODEL_NAME,
            systemInstruction = content {
                text(DEVOTIONAL_SYSTEM_PROMPT.trimIndent())
            }
        )
    }

    override val isLiveAiEnabled: Boolean = true

    override val statusNoticeTelugu: String =
        "Firebase AI Logic (Gemini) అనుసంధానించబడింది — తెలుగు & English భక్తి ప్రశ్నలు అడగండి."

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

        val languageHint = if (preferredLanguage == AppLanguage.TELUGU) {
            "Respond in natural Telugu unless the user explicitly wrote in English."
        } else {
            "Respond in the same language the user used (English or Telugu)."
        }

        val prompt = if (chatHistory.isEmpty()) {
            "$trimmed\n\n[Language preference: $languageHint]"
        } else {
            trimmed
        }

        try {
            withTimeout(REQUEST_TIMEOUT_MS) {
                val chat = generativeModel.startChat(history = chatHistory)
                var receivedAnyChunk = false
                chat.sendMessageStream(prompt).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        receivedAnyChunk = true
                        emit(piece)
                    }
                }
                if (!receivedAnyChunk) {
                    throw IllegalStateException("AI returned an empty response. Please retry.")
                }
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (rle: AiRateLimitException) {
            throw rle
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI Logic chat failed: ${e.message}", e)
            throw e
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Syncs a single chat message to Cloud Firestore when the user has an active Firebase Auth session.
     * Uses the explicitly provisioned database ID from `R.string.firestore_database_id`.
     */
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
                // Non-fatal: Room persistence already holds local chat history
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
