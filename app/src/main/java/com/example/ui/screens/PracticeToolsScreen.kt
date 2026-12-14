package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.content.SscStudyContent
import com.example.data.local.DestResultEntity
import com.example.data.local.FlashcardReviewEntity
import com.example.data.local.NoteEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.model.AppLanguage
import com.example.data.model.FlashcardCategory
import com.example.data.model.VocabCategory
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassPalette
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun PracticeToolsScreen(
    initialTool: String,
    language: AppLanguage,
    flashcardReviews: Map<String, FlashcardReviewEntity>,
    tasks: List<StudyTaskEntity>,
    notes: List<NoteEntity>,
    destResults: List<DestResultEntity>,
    onFlashcardResponse: (String, Boolean) -> Unit,
    onFlashcardBookmark: (String) -> Unit,
    onAddTask: (String, String, String, String, Int) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onRescheduleTask: (Long, String) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onGenerateSmartPlan: () -> Unit,
    onSaveNote: (Long, String, String, String, String, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit,
    onSaveDestResult: (String, Int, Double, Int, Int, Int) -> Unit
) {
    var activeTool by remember(initialTool) { mutableStateOf(initialTool.ifBlank { "flashcards" }) }
    val tools = listOf(
        "flashcards" to "Flashcards",
        "vocab" to "Vocab Lab",
        "dest" to "DEST Typing",
        "planner" to "Planner",
        "notebook" to "Notebook"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Study & Mastery Studio",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tools) { (key, label) ->
                    GlassFilterChip(
                        label = label,
                        selected = activeTool == key,
                        onClick = { activeTool = key },
                        testTag = "practice_tab_$key"
                    )
                }
            }
        }

        when (activeTool) {
            "flashcards" -> FlashcardsDeckView(
                language = language,
                reviews = flashcardReviews,
                onRespond = onFlashcardResponse,
                onToggleBookmark = onFlashcardBookmark
            )
            "vocab" -> VocabBuilderView(language = language)
            "dest" -> DestTypingLabView(
                history = destResults,
                onSaveResult = onSaveDestResult
            )
            "planner" -> StudyPlannerView(
                tasks = tasks,
                onAddTask = onAddTask,
                onToggleTask = onToggleTask,
                onRescheduleTask = onRescheduleTask,
                onDeleteTask = onDeleteTask,
                onGenerateSmartPlan = onGenerateSmartPlan
            )
            else -> NotebookView(
                notes = notes,
                onSaveNote = onSaveNote,
                onDeleteNote = onDeleteNote
            )
        }
    }
}

@Composable
private fun FlashcardsDeckView(
    language: AppLanguage,
    reviews: Map<String, FlashcardReviewEntity>,
    onRespond: (String, Boolean) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val glass = LocalGlassPalette.current
    var selectedCategory by remember { mutableStateOf<FlashcardCategory?>(null) }
    val deck = remember(selectedCategory) {
        SscStudyContent.flashcards.filter { selectedCategory == null || it.category == selectedCategory }
    }
    var cardIndex by remember(selectedCategory) { mutableIntStateOf(0) }
    var flipped by remember(cardIndex, selectedCategory) { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 360),
        label = "flashcard_flip"
    )

    val currentCard = deck[cardIndex % deck.size]
    val review = reviews[currentCard.id]

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassFilterChip(
                        label = "All (${SscStudyContent.flashcards.size})",
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null }
                    )
                }
                items(FlashcardCategory.entries) { cat ->
                    GlassFilterChip(
                        label = cat.label.get(language),
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat }
                    )
                }
            }
        }

        item {
            // 3D Flip Card
            GlassCard(
                elevated = true,
                accentBorder = if (flipped) glass.success else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .testTag("flashcard_flip_surface")
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { flipped = !flipped }
            ) {
                if (rotation <= 90f) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassBadge(text = currentCard.category.label.get(language), color = glass.cyan)
                                GlassBadge(text = currentCard.difficulty.label.get(language), color = glass.gold)
                            }
                            IconButton(onClick = { onToggleBookmark(currentCard.id) }) {
                                Icon(
                                    imageVector = if (review?.bookmarked == true) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Bookmark Card",
                                    tint = if (review?.bookmarked == true) glass.gold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = currentCard.front.get(language),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Card ${(cardIndex % deck.size) + 1} of ${deck.size} • Interval: ${review?.intervalDays ?: 1}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text("Tap to flip", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f },
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        GlassBadge(text = "Verified Answer & Spaced Recall", color = glass.success)
                        Text(
                            text = currentCard.back.get(language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Exam Tip: ${currentCard.examTip.get(language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.gold
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onRespond(currentCard.id, false)
                        cardIndex++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.danger),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("flashcard_dont_know_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.padding(3.dp))
                    Text("Don't Know (1d)", color = Color.White)
                }
                Button(
                    onClick = {
                        onRespond(currentCard.id, true)
                        cardIndex++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.success),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("flashcard_know_btn")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.padding(3.dp))
                    Text("I Know It (+SM2)", color = Color.White)
                }
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Spaced Repetition Engine Active", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Every 'I Know It' increases your SM-2 retention interval (2d → 5d → 12d+). 'Don't Know' resets the card to tomorrow's Smart Revision queue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabBuilderView(language: AppLanguage) {
    val glass = LocalGlassPalette.current
    val context = LocalContext.current
    var selectedCat by remember { mutableStateOf<VocabCategory?>(null) }

    // Real on-device Android TextToSpeech pronunciation support
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    val filtered = remember(selectedCat) {
        SscStudyContent.vocabularyList.filter { selectedCat == null || it.category == selectedCat }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassFilterChip(
                        label = "All Vocab",
                        selected = selectedCat == null,
                        onClick = { selectedCat = null }
                    )
                }
                items(VocabCategory.entries) { cat ->
                    GlassFilterChip(
                        label = cat.label.get(language),
                        selected = selectedCat == cat,
                        onClick = { selectedCat = if (selectedCat == cat) null else cat }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            GlassCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.term, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = "/${item.pronunciation}/ • ${item.partOfSpeech}",
                                style = MaterialTheme.typography.labelSmall,
                                color = glass.cyan
                            )
                        }
                        IconButton(
                            onClick = {
                                if (ttsReady) {
                                    tts.speak(item.term, TextToSpeech.QUEUE_FLUSH, null, item.id)
                                }
                            },
                            modifier = Modifier.testTag("vocab_speak_${item.id}")
                        ) {
                            Icon(
                                Icons.Rounded.VolumeUp,
                                contentDescription = "Pronounce ${item.term}",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(item.meaning.get(language), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Synonyms: ${item.synonyms.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.success
                    )
                    Text(
                        text = "Antonyms: ${item.antonyms.joinToString(", ")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.danger
                    )
                    Text(
                        text = "Example: \"${item.example}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DestTypingLabView(
    history: List<DestResultEntity>,
    onSaveResult: (String, Int, Double, Int, Int, Int) -> Unit
) {
    val glass = LocalGlassPalette.current
    var passageIdx by remember { mutableIntStateOf(0) }
    val passage = SscStudyContent.destPassages[passageIdx % SscStudyContent.destPassages.size]
    var typedText by remember(passageIdx) { mutableStateOf("") }
    var elapsedSec by remember(passageIdx) { mutableIntStateOf(0) }
    var isRunning by remember(passageIdx) { mutableStateOf(false) }
    var completedMessage by remember(passageIdx) { mutableStateOf<String?>(null) }

    LaunchedEffect(isRunning, passageIdx) {
        while (isRunning) {
            delay(1000L)
            elapsedSec++
        }
    }

    // Live error and WPM computation
    val target = passage.text
    var correctChars = 0
    var errorChars = 0
    typedText.forEachIndexed { idx, ch ->
        if (idx < target.length && target[idx] == ch) {
            correctChars++
        } else {
            errorChars++
        }
    }
    val accuracy = if (typedText.isEmpty()) 100.0 else (correctChars * 100.0) / typedText.length
    val minutes = max(elapsedSec / 60.0, 1.0 / 60.0)
    val wpm = ((typedText.length / 5.0) / minutes).roundToInt().coerceAtLeast(0)

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SscStudyContent.destPassages.indices.toList()) { idx ->
                    GlassFilterChip(
                        label = "Passage ${idx + 1}",
                        selected = passageIdx == idx,
                        onClick = { passageIdx = idx }
                    )
                }
            }
        }

        // Live Telemetry Strip
        item {
            GlassCard(elevated = true, accentBorder = glass.cyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    DestStat("WPM", "$wpm", MaterialTheme.colorScheme.primary)
                    DestStat("Accuracy", "${String.format("%.1f", accuracy)}%", if (accuracy >= 95.0) glass.success else glass.danger)
                    DestStat("Errors", "$errorChars", glass.warning)
                    DestStat("Time", "${elapsedSec}s", glass.cyan)
                }
            }
        }

        // Highlighted Target Passage
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(passage.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val annotated = buildAnnotatedString {
                        target.forEachIndexed { idx, ch ->
                            val style = when {
                                idx >= typedText.length -> SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                typedText[idx] == ch -> SpanStyle(color = glass.success, fontWeight = FontWeight.SemiBold)
                                else -> SpanStyle(color = glass.danger, background = glass.danger.copy(alpha = 0.2f))
                            }
                            withStyle(style) { append(ch) }
                        }
                    }
                    Text(
                        text = annotated,
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = JetBrainsMonoFamily
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = typedText,
                onValueChange = { newText ->
                    if (!isRunning && newText.isNotEmpty()) isRunning = true
                    typedText = newText
                },
                label = { Text("Start typing the passage above (timer starts automatically)") },
                minLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dest_typing_input")
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        typedText = ""
                        elapsedSec = 0
                        isRunning = false
                        completedMessage = null
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(3.dp))
                    Text("Reset")
                }
                Button(
                    onClick = {
                        isRunning = false
                        if (typedText.length >= 20) {
                            onSaveResult(
                                passage.title,
                                wpm,
                                accuracy,
                                typedText.length,
                                errorChars,
                                elapsedSec.coerceAtLeast(5)
                            )
                            completedMessage = "Saved: $wpm WPM • ${String.format("%.1f", accuracy)}% accuracy (CPT Target: ≥95%)"
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dest_save_session_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Finish & Save")
                }
            }
            if (completedMessage != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(completedMessage!!, style = MaterialTheme.typography.labelLarge, color = glass.success)
            }
        }

        if (history.isNotEmpty()) {
            item {
                Text("DEST Practice History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(history.take(5), key = { it.id }) { res ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(res.passageTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${res.keystrokes} keystrokes • ${res.errorCount} errors • ${res.durationSeconds}s",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${res.wpm} WPM • ${res.accuracyPercent.toInt()}%",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFamily,
                            color = if (res.accuracyPercent >= 95.0) glass.success else glass.warning
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DestStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMonoFamily, color = color, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StudyPlannerView(
    tasks: List<StudyTaskEntity>,
    onAddTask: (String, String, String, String, Int) -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onRescheduleTask: (Long, String) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onGenerateSmartPlan: () -> Unit
) {
    val glass = LocalGlassPalette.current
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("planner_add_task_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.padding(3.dp))
                    Text("Add Task")
                }
                OutlinedButton(
                    onClick = onGenerateSmartPlan,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("planner_auto_generate_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.padding(3.dp))
                    Text("Smart Plan")
                }
            }
        }

        items(tasks, key = { it.id }) { task ->
            GlassCard(modifier = Modifier.testTag("planner_task_${task.id}")) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = { onToggleTask(task.id, task.completed) }) {
                        Icon(
                            imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = "Toggle Completed",
                            tint = if (task.completed) glass.success else MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${task.scheduledDay} • ${task.startTimeLabel} (${task.durationMinutes}m)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (!task.completed) {
                        IconButton(onClick = {
                            val nextDay = if (task.scheduledDay == "Today") "Tomorrow" else "Today"
                            onRescheduleTask(task.id, nextDay)
                        }) {
                            Icon(Icons.Rounded.Schedule, contentDescription = "Reschedule Task", tint = glass.gold)
                        }
                    }
                    IconButton(onClick = { onDeleteTask(task.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Task", tint = glass.danger)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var day by remember { mutableStateOf("Today") }
        var time by remember { mutableStateOf("06:00 PM") }
        var duration by remember { mutableStateOf("45") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Study Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Task Title") },
                        placeholder = { Text("e.g., Geometry Circle Theorems + 15 PYQs") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Today", "Tomorrow", "Weekend").forEach { d ->
                            GlassFilterChip(label = d, selected = day == d, onClick = { day = d })
                        }
                    }
                    OutlinedTextField(
                        value = time,
                        onValueChange = { time = it },
                        label = { Text("Start Time") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter { c -> c.isDigit() } },
                        label = { Text("Duration (minutes)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddTask(title, "quant", day, time, duration.toIntOrNull() ?: 45)
                    showAddDialog = false
                }) { Text("Save Task") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun NotebookView(
    notes: List<NoteEntity>,
    onSaveNote: (Long, String, String, String, String, Boolean) -> Unit,
    onDeleteNote: (Long) -> Unit
) {
    val glass = LocalGlassPalette.current
    var search by remember { mutableStateOf("") }
    var activeCategory by remember { mutableStateOf("All") }
    var showEditor by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }

    val categories = listOf("All", "Personal", "Formula", "Mistake", "Revision")
    val filtered = notes.filter { n ->
        (activeCategory == "All" || n.category == activeCategory) &&
            (search.isBlank() || n.title.contains(search, true) || n.body.contains(search, true) || n.tags.contains(search, true))
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search notes & tags...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        editingNote = null
                        showEditor = true
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.testTag("notebook_new_note_btn")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "New Note")
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    GlassFilterChip(
                        label = cat,
                        selected = activeCategory == cat,
                        onClick = { activeCategory = cat }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { note ->
            GlassCard(
                elevated = note.pinned,
                accentBorder = if (note.pinned) glass.gold else null,
                onClick = {
                    editingNote = note
                    showEditor = true
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            GlassBadge(text = note.category, color = glass.cyan)
                            if (note.pinned) {
                                Icon(Icons.Rounded.PushPin, contentDescription = "Pinned", tint = glass.gold, modifier = Modifier.size(16.dp))
                            }
                        }
                        IconButton(onClick = { onDeleteNote(note.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete Note", tint = glass.danger)
                        }
                    }
                    Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(note.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (note.tags.isNotBlank()) {
                        Text("#${note.tags}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showEditor) {
        var title by remember(editingNote) { mutableStateOf(editingNote?.title ?: "") }
        var body by remember(editingNote) { mutableStateOf(editingNote?.body ?: "") }
        var cat by remember(editingNote) { mutableStateOf(editingNote?.category ?: "Formula") }
        var tags by remember(editingNote) { mutableStateOf(editingNote?.tags ?: "") }
        var pinned by remember(editingNote) { mutableStateOf(editingNote?.pinned ?: false) }

        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text(if (editingNote == null) "New Offline Note" else "Edit Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Content / Formula / Mistake") }, minLines = 3)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Personal", "Formula", "Mistake", "Revision")) { c ->
                            GlassFilterChip(label = c, selected = cat == c, onClick = { cat = c })
                        }
                    }
                    OutlinedTextField(value = tags, onValueChange = { tags = it }, label = { Text("Tags (comma separated)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveNote(editingNote?.id ?: 0L, title, body, cat, tags, pinned)
                    showEditor = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) { Text("Cancel") }
            }
        )
    }
}
