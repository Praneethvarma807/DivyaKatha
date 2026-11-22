package com.example.service

import com.example.model.AiChatMessage
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Unified interface for the AI Bhakti Assistant (దివ్య భక్తి సహాయకుడు).
 * Production implementation is [FirebaseAIService] backed by Firebase AI Logic (`Firebase.ai`).
 */
interface BhaktiAiRepository {
    val isLiveAiEnabled: Boolean
    val statusNoticeTelugu: String
    suspend fun askQuestionTelugu(question: String): BhaktiAiResult
    fun streamDevotionalAnswer(
        question: String,
        history: List<AiChatMessage> = emptyList(),
        preferredLanguage: AppLanguage = AppLanguage.TELUGU
    ): Flow<String> = flow {
        emit(askQuestionTelugu(question).answerTelugu)
    }
}

data class BhaktiAiResult(
    val answerTelugu: String,
    val isSampleResponse: Boolean
)
