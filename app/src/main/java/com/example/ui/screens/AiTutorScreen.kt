package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.ai.AiStreamUiState
import com.example.data.content.SscSyllabusRepository
import com.example.data.local.AiChatMessageEntity
import com.example.data.model.AiServiceMode
import com.example.data.model.AppLanguage
import com.example.data.model.Difficulty
import com.example.data.model.ExamQuestion
import com.example.data.model.LearnerLevel
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.LocalGlassPalette
import java.util.Locale

@Composable
fun AiTutorScreen(
    language: AppLanguage,
    selectedMode: AiServiceMode,
    learnerLevel: LearnerLevel,
    messages: List<AiChatMessageEntity>,
    streamState: AiStreamUiState,
    generatedMcq: ExamQuestion?,
    isGeneratingMcq: Boolean,
    mcqError: String?,
    pendingPrompt: String?,
    onConsumePendingPrompt: () -> String?,
    onSelectMode: (AiServiceMode) -> Unit,
    onSelectLevel: (LearnerLevel) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSendQuery: (String, Bitmap?) -> Unit,
    onGenerateMcq: (String, String, Difficulty) -> Unit,
    onSaveGeneratedMcq: (ExamQuestion) -> Unit,
    onSubmitAiFeedback: (String, String, Boolean) -> Unit,
    onClearChat: () -> Unit
) {
    val context = LocalContext.current
    val glass = LocalGlassPalette.current

    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var lastSentQuery by remember { mutableStateOf("") }
    var isListeningVoice by remember { mutableStateOf(false) }
    var voiceStatusMessage by remember { mutableStateOf<String?>(null) }
    val feedbackSubmitted = remember { mutableStateMapOf<Long, Boolean>() }

    // Quiz Generator inline state
    var quizSubjectId by remember { mutableStateOf("quant") }
    var quizTopic by remember { mutableStateOf("Divisibility, Profit & Loss, or Algebra") }
    var quizDifficulty by remember { mutableStateOf(Difficulty.MODERATE) }
    var quizSavedNotice by remember { mutableStateOf(false) }
    var selectedQuizOption by remember { mutableStateOf<Int?>(null) }

    // Zero-permission Android Photo Picker (Google Play compliant)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    attachedBitmap = BitmapFactory.decodeStream(stream)
                }
            } catch (_: Exception) {
                voiceStatusMessage = "Could not decode the selected image."
            }
        }
    }

    // TextToSpeech for reading AI Tutor answers aloud in English / Telugu / Hindi
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        TextToSpeech(context) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }
    }
    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakOut(text: String) {
        if (!ttsReady) return
        val locale = when (language) {
            AppLanguage.ENGLISH -> Locale("en", "IN")
            AppLanguage.TELUGU -> Locale("te", "IN")
            AppLanguage.HINDI -> Locale("hi", "IN")
        }
        tts.language = locale
        tts.speak(text.take(1200), TextToSpeech.QUEUE_FLUSH, null, "ai_tutor_tts")
    }

    // On-device Android SpeechRecognizer for AI Voice Assistant
    val speechRecognizer = remember(context) {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }
    DisposableEffect(speechRecognizer) {
        onDispose { speechRecognizer?.destroy() }
    }

    fun startVoiceRecognition() {
        val recognizer = speechRecognizer
        if (recognizer == null) {
            voiceStatusMessage = "Speech recognition is not available on this device."
            return
        }
        val localeTag = when (language) {
            AppLanguage.ENGLISH -> "en-IN"
            AppLanguage.TELUGU -> "te-IN"
            AppLanguage.HINDI -> "hi-IN"
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                isListeningVoice = true
                voiceStatusMessage = "Listening (${language.nativeName})..."
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListeningVoice = false }
            override fun onError(error: Int) {
                isListeningVoice = false
                voiceStatusMessage = "Voice capture paused. Tap mic to try again."
            }
            override fun onResults(results: Bundle?) {
                isListeningVoice = false
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!text.isNullOrBlank()) {
                    inputText = text
                    voiceStatusMessage = null
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) inputText = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        recognizer.startListening(intent)
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecognition()
        } else {
            voiceStatusMessage = "Microphone permission denied. Type your question or grant mic access."
        }
    }

    LaunchedEffect(pendingPrompt) {
        if (!pendingPrompt.isNullOrBlank()) {
            val consumed = onConsumePendingPrompt()
            if (!consumed.isNullOrBlank()) {
                lastSentQuery = consumed
                onSendQuery(consumed, null)
            }
        }
    }

    val starterPrompts = listOf(
        "Explain 72 & 88 divisibility rules with SSC shortcut",
        "Solve: If x + 1/x = 5, find x³ + 1/x³ step-by-step",
        "Explain Standard Deviation & Variance for Tier II Statistics",
        "Summarize Fiscal Deficit vs Revenue Deficit for Finance Paper",
        "Give 5 high-frequency SSC CGL Idioms with Telugu/Hindi meaning"
    )

    val isBusy = streamState is AiStreamUiState.Loading || streamState is AiStreamUiState.Streaming

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(bottom = 92.dp)
    ) {
        // Header + Mode + Level + Language
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Gemini AI Studio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            GlassBadge(text = "LIVE", color = glass.success)
                        }
                        Text(selectedMode.description.get(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onClearChat, modifier = Modifier.testTag("ai_clear_chat_btn")) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear Conversation")
                }
            }

            // AI Mode Selector Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(AiServiceMode.entries) { mode ->
                    GlassFilterChip(
                        label = mode.label.get(language),
                        selected = selectedMode == mode,
                        onClick = { onSelectMode(mode) },
                        testTag = "ai_mode_${mode.name.lowercase()}"
                    )
                }
            }

            // Learner Level + Language Row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LearnerLevel.entries) { lvl ->
                    GlassFilterChip(
                        label = lvl.label.get(language),
                        selected = learnerLevel == lvl,
                        onClick = { onSelectLevel(lvl) },
                        testTag = "ai_level_${lvl.name.lowercase()}"
                    )
                }
                items(AppLanguage.entries) { lang ->
                    GlassFilterChip(
                        label = lang.nativeName,
                        selected = language == lang,
                        onClick = { onSelectLanguage(lang) }
                    )
                }
            }
        }

        // Main Body: AI Structured Question Generator OR Live Streaming Chat
        if (selectedMode == AiServiceMode.QUIZ_GEN) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(elevated = true, accentBorder = glass.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassBadge(text = "Structured Gemini JSON • Strictly AI-Labeled", color = glass.cyan, icon = Icons.Rounded.AutoAwesome)
                            Text("Generate Practice MCQ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(SscSyllabusRepository.subjects) { sub ->
                                    GlassFilterChip(
                                        label = sub.shortTitle.get(language),
                                        selected = quizSubjectId == sub.id,
                                        onClick = {
                                            quizSubjectId = sub.id
                                            quizTopic = sub.chapters.firstOrNull()?.title?.en ?: sub.shortTitle.en
                                        }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = quizTopic,
                                onValueChange = { quizTopic = it },
                                label = { Text("Topic / Subtopic") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_quiz_topic_input")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(Difficulty.fiveLevels) { diff ->
                                    GlassFilterChip(
                                        label = diff.label.get(language),
                                        selected = quizDifficulty == diff,
                                        onClick = { quizDifficulty = diff }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    quizSavedNotice = false
                                    selectedQuizOption = null
                                    onGenerateMcq(quizSubjectId, quizTopic, quizDifficulty)
                                },
                                enabled = !isGeneratingMcq && quizTopic.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_generate_mcq_btn")
                            ) {
                                if (isGeneratingMcq) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Generating verified JSON question...")
                                } else {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                                    Spacer(modifier = Modifier.size(8.dp))
                                    Text("Generate AI Practice Question")
                                }
                            }
                        }
                    }
                }

                if (!mcqError.isNullOrBlank()) {
                    item {
                        GlassCard(accentBorder = glass.danger) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = glass.danger)
                                Text(mcqError, style = MaterialTheme.typography.bodySmall, color = glass.danger)
                            }
                        }
                    }
                }

                if (generatedMcq != null) {
                    item {
                        GlassCard(elevated = true, accentBorder = glass.gold) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlassBadge(text = generatedMcq.verificationStatus.label.get(language), color = glass.gold)
                                    GlassBadge(text = generatedMcq.difficulty.label.get(language), color = glass.cyan)
                                }
                                Text(generatedMcq.prompt.en, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                generatedMcq.options.forEachIndexed { idx, opt ->
                                    val chosen = selectedQuizOption == idx
                                    val revealed = selectedQuizOption != null
                                    val border = when {
                                        revealed && idx == generatedMcq.correctIndex -> glass.success
                                        revealed && chosen && idx != generatedMcq.correctIndex -> glass.danger
                                        chosen -> MaterialTheme.colorScheme.primary
                                        else -> null
                                    }
                                    GlassCard(
                                        accentBorder = border,
                                        onClick = { selectedQuizOption = idx }
                                    ) {
                                        Text("${listOf("A", "B", "C", "D")[idx]}) ${opt.en}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                if (selectedQuizOption != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(glass.success.copy(alpha = 0.12f))
                                            .padding(12.dp)
                                    ) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text("Correct: Option ${listOf("A", "B", "C", "D")[generatedMcq.correctIndex]}", style = MaterialTheme.typography.labelLarge, color = glass.success, fontWeight = FontWeight.Bold)
                                            Text("Step-by-step: ${generatedMcq.explanation.en}", style = MaterialTheme.typography.bodySmall)
                                            Text("Formula/Rule: ${generatedMcq.formulaOrRule.en}", style = MaterialTheme.typography.bodySmall, color = glass.cyan)
                                            Text("Why Others Are Wrong: ${generatedMcq.whyOthersWrong.en}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Shortcut: ${generatedMcq.shortcutTip.en}", style = MaterialTheme.typography.bodySmall, color = glass.gold)
                                        }
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        onSaveGeneratedMcq(generatedMcq)
                                        quizSavedNotice = true
                                    },
                                    enabled = !quizSavedNotice,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_save_mcq_btn")
                                ) {
                                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null)
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text(if (quizSavedNotice) "Saved to Cloud AI Question Bank" else "Save to Question Bank (Cloud Sync)")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Live Streaming Chat Transcript
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && streamState is AiStreamUiState.Idle) {
                    item {
                        GlassCard(elevated = true) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "Ask any SSC CGL doubt by Text, Photo, or Voice",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Live Gemini AI grounded with verified SSC syllabus & PYQ rules (English, తెలుగు, हिन्दी):",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                starterPrompts.forEach { prompt ->
                                    GlassFilterChip(
                                        label = prompt,
                                        selected = false,
                                        onClick = {
                                            lastSentQuery = prompt
                                            onSendQuery(prompt, null)
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        val isUser = msg.role == "user"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(0.92f),
                                elevated = !isUser,
                                accentBorder = if (isUser) MaterialTheme.colorScheme.primary else glass.cyan
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (isUser) "You" else "Gemini AI (${msg.serviceMode})",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isUser) MaterialTheme.colorScheme.primary else glass.cyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!isUser) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = { speakOut(msg.messageText) },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                                        contentDescription = "Read answer aloud",
                                                        modifier = Modifier.size(18.dp),
                                                        tint = glass.cyan
                                                    )
                                                }
                                                val rated = feedbackSubmitted[msg.id]
                                                IconButton(
                                                    onClick = {
                                                        feedbackSubmitted[msg.id] = true
                                                        onSubmitAiFeedback(msg.serviceMode, msg.messageText.take(240), true)
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.ThumbUp,
                                                        contentDescription = "Mark helpful",
                                                        modifier = Modifier.size(16.dp),
                                                        tint = if (rated == true) glass.success else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                IconButton(
                                                    onClick = {
                                                        feedbackSubmitted[msg.id] = false
                                                        onSubmitAiFeedback(msg.serviceMode, msg.messageText.take(240), false)
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.ThumbDown,
                                                        contentDescription = "Report inaccuracy",
                                                        modifier = Modifier.size(16.dp),
                                                        tint = if (rated == false) glass.danger else MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = msg.messageText,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (msg.sourcesCsv.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        msg.sourcesCsv.split("||").filter { it.isNotBlank() }.forEach { src ->
                                            GlassBadge(
                                                text = src,
                                                color = glass.success,
                                                icon = Icons.Rounded.Verified
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Streaming Token Bubble
                when (streamState) {
                    is AiStreamUiState.Loading -> {
                        item {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Gemini AI is grounding syllabus & reasoning...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    is AiStreamUiState.Streaming -> {
                        item {
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(0.92f),
                                elevated = true,
                                accentBorder = glass.cyan
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Gemini AI (Streaming...)", style = MaterialTheme.typography.labelMedium, color = glass.cyan, fontWeight = FontWeight.Bold)
                                    Text(streamState.text, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                    is AiStreamUiState.Error -> {
                        item {
                            GlassCard(accentBorder = glass.danger, modifier = Modifier.testTag("ai_error_card")) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = glass.danger)
                                        Text("AI Request Failed", style = MaterialTheme.typography.titleSmall, color = glass.danger, fontWeight = FontWeight.Bold)
                                    }
                                    Text(streamState.message, style = MaterialTheme.typography.bodySmall)
                                    if (lastSentQuery.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = { onSendQuery(lastSentQuery, attachedBitmap) },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.size(6.dp))
                                            Text("Retry")
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }

            // Attached Vision Image Preview + Voice Status
            if (attachedBitmap != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        bitmap = attachedBitmap!!.asImageBitmap(),
                        contentDescription = "Attached question photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Text(
                        text = "Question image attached for Gemini Vision",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { attachedBitmap = null }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Remove image")
                    }
                }
            }

            if (!voiceStatusMessage.isNullOrBlank()) {
                Text(
                    text = voiceStatusMessage!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.cyan,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp)
                )
            }

            // Input Composer (Photo Picker + Voice Mic + Text Input + Send)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.testTag("ai_attach_image_btn")
                ) {
                    Icon(
                        Icons.Rounded.Image,
                        contentDescription = "Attach question image",
                        tint = if (attachedBitmap != null) glass.cyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            startVoiceRecognition()
                        } else {
                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    modifier = Modifier.testTag("ai_voice_mic_btn")
                ) {
                    Icon(
                        imageVector = if (isListeningVoice) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                        contentDescription = "Speak question",
                        tint = if (isListeningVoice) glass.danger else MaterialTheme.colorScheme.primary
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = { Text("Ask math, photo, voice, or GK...") },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        enabled = !isBusy,
                        onClick = {
                            val prompt = inputText.trim().ifEmpty {
                                if (attachedBitmap != null) "Solve the SSC CGL question shown in this image step-by-step." else ""
                            }
                            if (prompt.isNotBlank()) {
                                lastSentQuery = prompt
                                val img = attachedBitmap
                                onSendQuery(prompt, img)
                                inputText = ""
                                attachedBitmap = null
                            }
                        },
                        modifier = Modifier.testTag("ai_chat_send_btn")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send Question",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
