package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import com.example.api.AiProviderMode
import com.example.model.AppLanguage
import com.example.ui.components.DevotionalTopBar
import com.example.ui.theme.BrightGold
import com.example.ui.theme.DeepMaroon
import com.example.ui.theme.LocalDevotionalColors
import com.example.ui.theme.SaffronOrange
import com.example.ui.theme.SoftIvory
import com.example.ui.theme.TempleMaroonDark
import com.example.viewmodel.DivyaKathaluViewModel

@Composable
fun AiAssistantScreen(
    viewModel: DivyaKathaluViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val devotional = LocalDevotionalColors.current
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val activeProviderMode by viewModel.activeAiProviderMode.collectAsStateWithLifecycle()
    val isOpenAiConfigured = remember(viewModel) { viewModel.openApiRegistry.aiDevotionalApi.isOpenAiAvailable() }
    val isTelugu = selectedLanguage == AppLanguage.TELUGU
    val listState = rememberLazyListState()

    var inputText by remember { mutableStateOf("") }
    var isListeningVoice by remember { mutableStateOf(false) }
    var voiceStatusMsg by remember { mutableStateOf<String?>(null) }

    val suggestedQuestions = remember(isTelugu) {
        if (isTelugu) {
            listOf(
                "శ్రీరాముడి ధర్మ లక్షణాలు ఏమిటి?",
                "హనుమాన్ చాలీసా పఠన ఫలితం ఏమిటి?",
                "భగవద్గీతలోని ముఖ్య సందేశం చెప్పు",
                "ఏకాదశి వ్రతం ఎలా ఆచరించాలి?",
                "గాయత్రీ మంత్రం అర్థం వివరించు"
            )
        } else {
            listOf(
                "Explain the key teachings of Bhagavad Gita",
                "Tell me about Lord Hanuman's devotion to Rama",
                "Meaning of Gayatri Mantra in simple words",
                "శ్రీరాముడి ధర్మ లక్షణాలు ఏమిటి?",
                "How to perform daily Nitya Pooja at home?"
            )
        }
    }

    // Auto-scroll smoothly when new messages or streaming chunks arrive
    LaunchedEffect(aiState.messages.size, aiState.streamingText.length, aiState.isLoading) {
        val totalItems = aiState.messages.size +
            (if (aiState.isLoading || aiState.streamingText.isNotEmpty()) 1 else 0) +
            (if (aiState.errorMessage != null) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer?.destroy()
        }
    }

    fun submitCurrentPrompt() {
        val trimmed = inputText.trim()
        if (trimmed.isNotEmpty() && !aiState.isLoading) {
            viewModel.askBhaktiAssistant(trimmed)
            inputText = ""
        }
    }

    fun startVoiceInput() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            voiceStatusMsg = if (isTelugu) {
                "ఈ పరికరంలో వాయిస్ రికగ్నిషన్ అందుబాటులో లేదు."
            } else {
                "Voice recognition is unavailable on this device."
            }
            return
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListeningVoice = true
                voiceStatusMsg = if (isTelugu) "తెలుగులో మాట్లాడండి..." else "Speak your devotional question..."
            }
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() { isListeningVoice = false }
            override fun onError(error: Int) {
                isListeningVoice = false
                voiceStatusMsg = if (isTelugu) "వాయిస్ వినబడలేదు. దయచేసి మళ్ళీ ప్రయత్నించండి." else "Could not hear voice. Please retry."
            }
            override fun onResults(results: Bundle?) {
                isListeningVoice = false
                voiceStatusMsg = null
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    inputText = ""
                    viewModel.askBhaktiAssistant(spoken, speakReply = true)
                }
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isTelugu) "te-IN" else "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (isTelugu) "తెలుగులో భక్తి ప్రశ్న అడగండి" else "Ask a devotional question")
        }
        recognizer.startListening(intent)
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceInput()
        } else {
            voiceStatusMsg = if (isTelugu) "వాయిస్ ఇన్‌పుట్ కోసం మైక్రోఫోన్ అనుమతి అవసరం." else "Microphone permission is needed for voice input."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("ai_assistant_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = if (isTelugu) "దివ్య భక్తి AI సహాయకుడు" else "Divya Bhakti AI Guide",
            subtitleTelugu = if (isTelugu) "Firebase AI • తెలుగు & English" else "Firebase AI • Telugu & English",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { viewModel.startNewAiChat() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_new_chat_button")
                ) {
                    Icon(Icons.Default.AddComment, contentDescription = "New Chat", tint = BrightGold)
                }
                IconButton(
                    onClick = { viewModel.clearAiChatHistory() },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_clear_history_button")
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat History", tint = SoftIvory)
                }
            }
        )

        // Live AI Provider & Connectivity Status Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = devotional.cardHighlight,
            border = BorderStroke(1.dp, devotional.goldBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (isOnline) Color(0xFF2E7D32) else SaffronOrange)
                    )
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (!isOnline) {
                            if (isTelugu) "ఆఫ్‌లైన్ • AI సహాయకుడి కోసం ఇంటర్నెట్ కనెక్ట్ చేయండి" else "Offline • Reconnect to ask the AI Devotional Assistant"
                        } else {
                            aiState.statusNoticeTelugu
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TempleMaroonDark,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (isOpenAiConfigured) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = activeProviderMode == AiProviderMode.FIREBASE_AI_LOGIC,
                            onClick = { viewModel.setAiProviderMode(AiProviderMode.FIREBASE_AI_LOGIC) },
                            label = { Text("Gemini (Firebase AI)", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = BrightGold
                            )
                        )
                        FilterChip(
                            selected = activeProviderMode == AiProviderMode.OPENAI_COMPATIBLE_REST,
                            onClick = { viewModel.setAiProviderMode(AiProviderMode.OPENAI_COMPATIBLE_REST) },
                            label = { Text("OpenAI", style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepMaroon,
                                selectedLabelColor = BrightGold
                            )
                        )
                    }
                }
            }
        }

        // Suggested Questions Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(suggestedQuestions) { q ->
                AssistChip(
                    onClick = { viewModel.askBhaktiAssistant(q) },
                    enabled = !aiState.isLoading,
                    label = { Text(q, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Chat Messages + Live Streaming Bubble + Error/Retry Card
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(aiState.messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.isUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 18.dp
                        ),
                        color = if (msg.isUser) DeepMaroon else MaterialTheme.colorScheme.surface,
                        border = if (msg.isUser) null else BorderStroke(1.dp, devotional.goldBorder),
                        modifier = Modifier.fillMaxWidth(0.88f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (!msg.isUser) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = if (isTelugu) "దివ్య భక్తి AI" else "Divya Bhakti AI",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SaffronOrange,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = msg.textTelugu,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isUser) SoftIvory else MaterialTheme.colorScheme.onSurface
                            )
                            if (!msg.isUser) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = {
                                            viewModel.storyNarrationService.speakSingleMantra(
                                                msg.textTelugu,
                                                selectedLanguage
                                            )
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = if (isTelugu) "వినండి" else "Listen",
                                            tint = SaffronOrange,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Streaming / Loading Response Bubble
            if (aiState.isLoading) {
                item(key = "streaming_bubble") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, SaffronOrange.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth(0.88f)
                                .testTag("ai_streaming_bubble")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = DeepMaroon)
                                    Text(
                                        text = if (isTelugu) "దివ్య భక్తి AI ఆలోచిస్తోంది..." else "Divya Bhakti AI is responding...",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SaffronOrange,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                if (aiState.streamingText.isNotEmpty()) {
                                    Text(
                                        text = aiState.streamingText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Honest Error Card with Retry Action (No mock fallback)
            aiState.errorMessage?.let { err ->
                item(key = "ai_error_card") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF3E0),
                        border = BorderStroke(1.dp, SaffronOrange),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_error_banner")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = DeepMaroon)
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TempleMaroonDark,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (aiState.lastFailedPrompt != null) {
                                    OutlinedButton(
                                        onClick = { viewModel.retryLastAiQuestion() },
                                        border = BorderStroke(1.dp, DeepMaroon),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepMaroon),
                                        modifier = Modifier.testTag("ai_retry_button")
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (isTelugu) "మళ్ళీ ప్రయత్నించండి" else "Retry")
                                    }
                                }
                                TextButton(onClick = { viewModel.clearAiError() }) {
                                    Text(if (isTelugu) "మూసివేయి" else "Dismiss")
                                }
                            }
                        }
                    }
                }
            }
        }

        voiceStatusMsg?.let { status ->
            Text(
                text = status,
                style = MaterialTheme.typography.labelSmall,
                color = SaffronOrange,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        // Input Row (with Enter-to-Send & Voice Input)
        Surface(
            tonalElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                        if (granted) startVoiceInput() else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_voice_input_button")
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = if (isTelugu) "వాయిస్ ఇన్‌పుట్" else "Voice Input",
                        tint = if (isListeningVoice) SaffronOrange else DeepMaroon
                    )
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            if (isTelugu) "తెలుగు లేదా English లో భక్తి ప్రశ్న అడగండి..."
                            else "Ask a devotional question in English or Telugu..."
                        )
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitCurrentPrompt() }),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_question_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = { submitCurrentPrompt() },
                    enabled = inputText.isNotBlank() && !aiState.isLoading,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_send_button")
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = if (isTelugu) "పంపు" else "Send",
                        tint = if (inputText.isNotBlank() && !aiState.isLoading) DeepMaroon else Color.Gray
                    )
                }
            }
        }
    }
}
