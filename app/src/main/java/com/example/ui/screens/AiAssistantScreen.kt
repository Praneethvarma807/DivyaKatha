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
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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

    var inputText by remember { mutableStateOf("") }
    var isListeningVoice by remember { mutableStateOf(false) }
    var voiceStatusMsg by remember { mutableStateOf<String?>(null) }

    val suggestedQuestions = remember {
        listOf(
            "శ్రీరాముడు ఎవరు?",
            "హనుమంతుడి జన్మ కథ చెప్పు.",
            "భగవద్గీతలో కృష్ణుడి బోధనలు ఏమిటి?",
            "శివుడి కథ చెప్పు.",
            "ధర్మం అంటే ఏమిటి?"
        )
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

    fun startTeluguVoiceInput() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            voiceStatusMsg = "ఈ పరికరంలో వాయిస్ రికగ్నిషన్ అందుబాటులో లేదు."
            return
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListeningVoice = true; voiceStatusMsg = "తెలుగులో మాట్లాడండి..." }
            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() { isListeningVoice = false }
            override fun onError(error: Int) {
                isListeningVoice = false
                voiceStatusMsg = "వాయిస్ వినబడలేదు. దయచేసి మళ్ళీ ప్రయత్నించండి."
            }
            override fun onResults(results: Bundle?) {
                isListeningVoice = false
                voiceStatusMsg = null
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    inputText = spoken
                    viewModel.askBhaktiAssistant(spoken, speakReply = true)
                    inputText = ""
                }
            }
            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "te-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "తెలుగులో భక్తి ప్రశ్న అడగండి")
        }
        recognizer.startListening(intent)
    }

    val audioPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startTeluguVoiceInput()
        } else {
            voiceStatusMsg = "వాయిస్ ఇన్‌పుట్ కోసం మైక్రోఫోన్ అనుమతి అవసరం."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .testTag("ai_assistant_screen")
    ) {
        DevotionalTopBar(
            titleTelugu = "దివ్య భక్తి సహాయకుడు",
            subtitleTelugu = "తెలుగు ఆధ్యాత్మిక సందేహ నివృత్తి",
            onBack = onBack
        )

        // Prominent Firebase AI Logic Requirement Notice
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = devotional.cardHighlight,
            border = BorderStroke(1.dp, SaffronOrange),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = DeepMaroon, modifier = Modifier.size(18.dp))
                Text(
                    text = aiState.statusNoticeTelugu,
                    style = MaterialTheme.typography.bodySmall,
                    color = TempleMaroonDark
                )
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
                    label = { Text(q, style = MaterialTheme.typography.labelMedium) }
                )
            }
        }

        Spacer(Modifier.height(6.dp))

        // Chat Messages
        LazyColumn(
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
                                            viewModel.ttsEngine.speakSingleMantra(
                                                msg.textTelugu.replace("[నమూనా సమాధానం — Sample Response]", "")
                                            )
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "వినండి", tint = SaffronOrange, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (aiState.isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = DeepMaroon)
                        Text("సమాధానం సిద్ధమవుతోంది...", style = MaterialTheme.typography.bodySmall)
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

        // Input Row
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
                        if (granted) startTeluguVoiceInput() else audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_voice_input_button")
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = "తెలుగు వాయిస్ ఇన్‌పుట్",
                        tint = if (isListeningVoice) SaffronOrange else DeepMaroon
                    )
                }
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("మీ భక్తి ప్రశ్నను తెలుగులో రాయండి...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_question_input"),
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            viewModel.askBhaktiAssistant(inputText)
                            inputText = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "పంపు", tint = DeepMaroon)
                }
            }
        }
    }
}
