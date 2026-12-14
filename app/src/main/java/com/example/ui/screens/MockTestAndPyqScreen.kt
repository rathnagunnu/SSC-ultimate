package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.SscQuestionBank
import com.example.data.content.SscSyllabusRepository
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.SavedQuestionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.ExamQuestion
import com.example.data.model.MockTestTemplate
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassPalette
import kotlinx.coroutines.delay

@Composable
fun MockTestAndPyqScreen(
    language: AppLanguage,
    attempts: List<MockTestAttemptEntity>,
    savedQuestions: Map<String, SavedQuestionEntity>,
    aiGeneratedQuestions: List<ExamQuestion>,
    weakSubjectId: String,
    onToggleSaveQuestion: (String) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onSaveMockAttempt: (
        templateId: String,
        title: String,
        tier: String,
        totalQuestions: Int,
        correctCount: Int,
        incorrectCount: Int,
        unattemptedCount: Int,
        score: Double,
        maxScore: Double,
        durationSeconds: Int,
        weakSubjectId: String
    ) -> Unit
) {
    val allQuestions = remember(aiGeneratedQuestions) {
        SscQuestionBank.questions + aiGeneratedQuestions
    }
    var topTab by remember { mutableIntStateOf(0) } // 0 = Mock Tests & Builder, 1 = Multi-Filter Question Bank
    var activeTest by remember { mutableStateOf<MockTestTemplate?>(null) }
    var applyNegativeMarking by remember { mutableStateOf(true) }
    var showCustomBuilder by remember { mutableStateOf(false) }

    BackHandler(enabled = activeTest != null) {
        activeTest = null
    }

    if (activeTest != null) {
        MockExamRunner(
            template = activeTest!!,
            extraQuestions = aiGeneratedQuestions,
            language = language,
            useNegativeMarking = applyNegativeMarking,
            savedQuestions = savedQuestions,
            onToggleSaveQuestion = onToggleSaveQuestion,
            onAskAiTutor = onAskAiTutor,
            onExit = { activeTest = null },
            onSubmitAttempt = onSaveMockAttempt
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Segmented Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Mock CBT & Question Bank",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassFilterChip(
                        label = "Mock Tests & Builder",
                        selected = topTab == 0,
                        onClick = { topTab = 0 },
                        modifier = Modifier.weight(1f),
                        testTag = "tests_tab_mock"
                    )
                    GlassFilterChip(
                        label = "Question Bank (${allQuestions.size})",
                        selected = topTab == 1,
                        onClick = { topTab = 1 },
                        modifier = Modifier.weight(1f),
                        testTag = "tests_tab_pyq"
                    )
                }
            }

            if (topTab == 0) {
                MockLobbyView(
                    language = language,
                    allQuestions = allQuestions,
                    attempts = attempts,
                    savedQuestions = savedQuestions,
                    weakSubjectId = weakSubjectId,
                    applyNegativeMarking = applyNegativeMarking,
                    onToggleNegative = { applyNegativeMarking = it },
                    onOpenCustomBuilder = { showCustomBuilder = true },
                    onStartMock = { activeTest = it }
                )
            } else {
                AdvancedQuestionBankView(
                    allQuestions = allQuestions,
                    language = language,
                    savedQuestions = savedQuestions,
                    onToggleSaveQuestion = onToggleSaveQuestion,
                    onAskAiExplain = onAskAiTutor
                )
            }
        }
    }

    if (showCustomBuilder) {
        CustomTestBuilderDialog(
            allQuestions = allQuestions,
            language = language,
            onDismiss = { showCustomBuilder = false },
            onLaunchCustomTest = { tpl ->
                showCustomBuilder = false
                activeTest = tpl
            }
        )
    }
}

@Composable
private fun MockLobbyView(
    language: AppLanguage,
    allQuestions: List<ExamQuestion>,
    attempts: List<MockTestAttemptEntity>,
    savedQuestions: Map<String, SavedQuestionEntity>,
    weakSubjectId: String,
    applyNegativeMarking: Boolean,
    onToggleNegative: (Boolean) -> Unit,
    onOpenCustomBuilder: () -> Unit,
    onStartMock: (MockTestTemplate) -> Unit
) {
    val glass = LocalGlassPalette.current

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(elevated = true, accentBorder = glass.cyan) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Custom Test Builder & Practice Modes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Button(
                                onClick = onOpenCustomBuilder,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("open_custom_test_builder_btn")
                            ) {
                                Text("Build Custom Test")
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = {
                                    val weakQs = allQuestions.filter { it.subjectId == weakSubjectId }.ifEmpty { allQuestions.take(5) }
                                    onStartMock(
                                        MockTestTemplate(
                                            id = "weak_drill_${System.currentTimeMillis()}",
                                            title = com.example.data.model.LocalizedText("Weak-Topic Drill (${weakQs.size} Q)"),
                                            subtitle = com.example.data.model.LocalizedText("Targeted accuracy repair • Untimed Learning Mode"),
                                            tier = com.example.data.model.ExamTier.BOTH,
                                            durationMinutes = 10,
                                            positiveMarks = 2.0,
                                            negativeMarks = 0.50,
                                            allowPause = true,
                                            patternVersion = "Adaptive Weak Drill",
                                            sections = listOf(weakSubjectId),
                                            questionIds = weakQs.map { it.id },
                                            isUntimedLearningMode = true
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Weak-Topic Drill")
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = {
                                    val daily = allQuestions.shuffled().take(6)
                                    onStartMock(
                                        MockTestTemplate(
                                            id = "daily_challenge_${System.currentTimeMillis()}",
                                            title = com.example.data.model.LocalizedText("Daily SSC 6-Q Challenge"),
                                            subtitle = com.example.data.model.LocalizedText("Mixed multi-subject speed sprint"),
                                            tier = com.example.data.model.ExamTier.BOTH,
                                            durationMinutes = 6,
                                            positiveMarks = 2.0,
                                            negativeMarks = 0.50,
                                            allowPause = true,
                                            patternVersion = "Daily Challenge",
                                            sections = daily.map { it.subjectId }.distinct(),
                                            questionIds = daily.map { it.id }
                                        )
                                    )
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Daily Challenge")
                            }
                        }
                        if (savedQuestions.isNotEmpty()) {
                            item {
                                OutlinedButton(
                                    onClick = {
                                        val bookmarkedIds = savedQuestions.keys.toList()
                                        val valid = allQuestions.filter { it.id in bookmarkedIds }
                                        if (valid.isNotEmpty()) {
                                            onStartMock(
                                                MockTestTemplate(
                                                    id = "mistake_drill_${System.currentTimeMillis()}",
                                                    title = com.example.data.model.LocalizedText("Bookmarked / Mistake Drill (${valid.size} Q)"),
                                                    subtitle = com.example.data.model.LocalizedText("Re-practice saved questions"),
                                                    tier = com.example.data.model.ExamTier.BOTH,
                                                    durationMinutes = 10,
                                                    positiveMarks = 2.0,
                                                    negativeMarks = 0.50,
                                                    allowPause = true,
                                                    patternVersion = "Mistake Notebook Drill",
                                                    sections = valid.map { it.subjectId }.distinct(),
                                                    questionIds = valid.map { it.id },
                                                    isUntimedLearningMode = true
                                                )
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Saved / Mistakes (${savedQuestions.size})")
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Official Negative Marking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (applyNegativeMarking) "Enabled (−0.50 Tier I / −1.00 Tier II)" else "Disabled (Practice Mode)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = applyNegativeMarking,
                        onCheckedChange = onToggleNegative,
                        modifier = Modifier.testTag("mock_negative_toggle")
                    )
                }
            }
        }

        items(SscQuestionBank.mockTemplates, key = { it.id }) { tpl ->
            val accent = if (tpl.tier.label == "Tier II") glass.violet else MaterialTheme.colorScheme.primary
            GlassCard(
                elevated = true,
                accentBorder = accent,
                modifier = Modifier.testTag("mock_card_${tpl.id}")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(text = tpl.tier.label, color = accent, icon = Icons.Rounded.Quiz)
                        GlassBadge(text = "${tpl.durationMinutes} min • ${tpl.questionIds.size} Q", color = glass.cyan, icon = Icons.Rounded.Timer)
                    }
                    Text(
                        text = tpl.title.get(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tpl.subtitle.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${tpl.patternVersion} • Pause: ${if (tpl.allowPause) "Allowed" else "Strict Exam Mode"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.gold
                    )
                    Button(
                        onClick = { onStartMock(tpl) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("start_mock_${tpl.id}")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.padding(3.dp))
                        Text("Launch CBT Exam Simulator")
                    }
                }
            }
        }

        if (attempts.isNotEmpty()) {
            item {
                Text(
                    text = "Recent Mock Attempts (${attempts.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            items(attempts.take(5), key = { it.id }) { att ->
                GlassCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(att.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = "✓ ${att.correctCount}  ✗ ${att.incorrectCount}  − ${att.unattemptedCount} • Accuracy ${att.accuracyPercent.toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${String.format("%.1f", att.score)}/${att.maxScore.toInt()}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JetBrainsMonoFamily,
                            color = glass.success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MockExamRunner(
    template: MockTestTemplate,
    extraQuestions: List<ExamQuestion>,
    language: AppLanguage,
    useNegativeMarking: Boolean,
    savedQuestions: Map<String, SavedQuestionEntity>,
    onToggleSaveQuestion: (String) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onExit: () -> Unit,
    onSubmitAttempt: (
        String, String, String, Int, Int, Int, Int, Double, Double, Int, String
    ) -> Unit
) {
    val glass = LocalGlassPalette.current
    val questions = remember(template.id, extraQuestions.size) {
        SscQuestionBank.getQuestionsByIds(template.questionIds, extraQuestions)
    }
    if (questions.isEmpty()) {
        onExit()
        return
    }
    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    val markedForReview = remember { mutableStateMapOf<Int, Boolean>() }
    val totalSeconds = template.durationMinutes * 60
    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var elapsedLearningSeconds by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var submitted by remember { mutableStateOf(false) }
    var showPalette by remember { mutableStateOf(false) }
    var showConfirmSubmit by remember { mutableStateOf(false) }

    fun finalizeExam() {
        if (submitted) return
        submitted = true
        val neg = if (useNegativeMarking) template.negativeMarks else 0.0
        var correct = 0
        var incorrect = 0
        val subjectWrongCounts = mutableMapOf<String, Int>()
        questions.forEachIndexed { idx, q ->
            val ans = selectedAnswers[idx]
            when {
                ans == null -> Unit
                ans == q.correctIndex -> correct++
                else -> {
                    incorrect++
                    subjectWrongCounts[q.subjectId] = (subjectWrongCounts[q.subjectId] ?: 0) + 1
                }
            }
        }
        val unattempted = questions.size - correct - incorrect
        val score = (correct * template.positiveMarks) - (incorrect * neg)
        val maxScore = questions.size * template.positiveMarks
        val weakSub = subjectWrongCounts.maxByOrNull { it.value }?.key ?: questions.firstOrNull()?.subjectId ?: "quant"
        val elapsed = if (template.isUntimedLearningMode) elapsedLearningSeconds.coerceAtLeast(1) else (totalSeconds - remainingSeconds).coerceAtLeast(1)
        onSubmitAttempt(
            template.id,
            template.title.en,
            template.tier.label,
            questions.size,
            correct,
            incorrect,
            unattempted,
            score,
            maxScore,
            elapsed,
            weakSub
        )
    }

    LaunchedEffect(isPaused, submitted, template.isUntimedLearningMode) {
        while (!isPaused && !submitted) {
            delay(1000L)
            if (template.isUntimedLearningMode) {
                elapsedLearningSeconds++
            } else if (remainingSeconds > 0) {
                remainingSeconds--
                if (remainingSeconds == 0) {
                    finalizeExam()
                }
            }
        }
    }

    if (submitted) {
        val elapsed = if (template.isUntimedLearningMode) elapsedLearningSeconds.coerceAtLeast(1) else (totalSeconds - remainingSeconds).coerceAtLeast(1)
        MockResultScreen(
            template = template,
            questions = questions,
            selectedAnswers = selectedAnswers,
            useNegativeMarking = useNegativeMarking,
            elapsedSeconds = elapsed,
            language = language,
            savedQuestions = savedQuestions,
            onToggleSaveQuestion = onToggleSaveQuestion,
            onAskAiTutor = onAskAiTutor,
            onDone = onExit
        )
        return
    }

    val currentQuestion = questions[currentIndex]
    val displaySecs = if (template.isUntimedLearningMode) elapsedLearningSeconds else remainingSeconds
    val mins = displaySecs / 60
    val secs = displaySecs % 60
    val timerText = if (template.isUntimedLearningMode) "Learn ${String.format("%02d:%02d", mins, secs)}" else String.format("%02d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top CBT Bar
        GlassCard(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IconButton(onClick = onExit) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Exit Test")
                    }
                    Column {
                        Text(
                            text = "Q ${currentIndex + 1} / ${questions.size}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = SscSyllabusRepository.findSubject(currentQuestion.subjectId)?.shortTitle?.get(language) ?: currentQuestion.subjectId,
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.cyan
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    GlassBadge(
                        text = timerText,
                        color = if (remainingSeconds < 90) glass.danger else glass.gold,
                        icon = Icons.Rounded.Timer
                    )
                    if (template.allowPause) {
                        IconButton(onClick = { isPaused = !isPaused }) {
                            Icon(
                                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = if (isPaused) "Resume" else "Pause"
                            )
                        }
                    }
                    IconButton(
                        onClick = { showPalette = true },
                        modifier = Modifier.testTag("mock_palette_btn")
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = "Question Palette")
                    }
                }
            }
        }

        // Section Quick Navigation
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(template.sections) { secId ->
                val secName = SscSyllabusRepository.findSubject(secId)?.shortTitle?.get(language) ?: secId
                val isCurrentSec = currentQuestion.subjectId == secId
                GlassFilterChip(
                    label = secName,
                    selected = isCurrentSec,
                    onClick = {
                        val firstIdx = questions.indexOfFirst { it.subjectId == secId }
                        if (firstIdx >= 0) currentIndex = firstIdx
                    }
                )
            }
        }

        // Question & Options Scrollable Area
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(elevated = true) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            GlassBadge(
                                text = currentQuestion.verificationStatus.label.get(language),
                                color = if (currentQuestion.isPyq) glass.success else glass.cyan
                            )
                            Text(
                                text = "+${template.positiveMarks} / −${if (useNegativeMarking) template.negativeMarks else 0.0}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = currentQuestion.prompt.get(language),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            items(currentQuestion.options.indices.toList()) { optIdx ->
                val isSelected = selectedAnswers[currentIndex] == optIdx
                val optLabel = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }
                GlassCard(
                    modifier = Modifier.testTag("mock_option_$optIdx"),
                    accentBorder = if (isSelected) MaterialTheme.colorScheme.primary else null,
                    elevated = isSelected,
                    onClick = { selectedAnswers[currentIndex] = optIdx }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = currentQuestion.options[optIdx].get(language),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Bottom CBT Control Bar
        GlassCard(
            modifier = Modifier.padding(bottom = 86.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            markedForReview[currentIndex] = !(markedForReview[currentIndex] ?: false)
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.padding(2.dp))
                        Text(if (markedForReview[currentIndex] == true) "Marked" else "Review", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { selectedAnswers.remove(currentIndex) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Clear")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            if (currentIndex < questions.lastIndex) {
                                currentIndex++
                            } else {
                                showConfirmSubmit = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mock_save_next_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (currentIndex < questions.lastIndex) "Save & Next" else "Finish & Submit")
                    }
                    Button(
                        onClick = { showConfirmSubmit = true },
                        colors = ButtonDefaults.buttonColors(containerColor = glass.success),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("mock_submit_btn")
                    ) {
                        Text("Submit", color = Color.White)
                    }
                }
            }
        }
    }

    if (showPalette) {
        AlertDialog(
            onDismissRequest = { showPalette = false },
            title = { Text("SSC Question Palette") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Answered: ${selectedAnswers.size} • Marked: ${markedForReview.values.count { it }} • Left: ${questions.size - selectedAnswers.size}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        questions.indices.forEach { idx ->
                            val ans = selectedAnswers.containsKey(idx)
                            val mark = markedForReview[idx] == true
                            val color = when {
                                ans && mark -> glass.cyan
                                ans -> glass.success
                                mark -> glass.violet
                                else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                            }
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(color)
                                    .border(
                                        width = if (idx == currentIndex) 2.dp else 0.dp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        currentIndex = idx
                                        showPalette = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${idx + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (ans || mark) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPalette = false }) { Text("Close") }
            }
        )
    }

    if (showConfirmSubmit) {
        AlertDialog(
            onDismissRequest = { showConfirmSubmit = false },
            title = { Text("Submit Mock Test?") },
            text = {
                Text("You have answered ${selectedAnswers.size} of ${questions.size} questions. Ready to view your detailed scorecard and weakness analysis?")
            },
            confirmButton = {
                Button(onClick = {
                    showConfirmSubmit = false
                    finalizeExam()
                }) { Text("Submit Now") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSubmit = false }) { Text("Continue Test") }
            }
        )
    }
}

@Composable
private fun MockResultScreen(
    template: MockTestTemplate,
    questions: List<ExamQuestion>,
    selectedAnswers: Map<Int, Int>,
    useNegativeMarking: Boolean,
    elapsedSeconds: Int,
    language: AppLanguage,
    savedQuestions: Map<String, SavedQuestionEntity>,
    onToggleSaveQuestion: (String) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onDone: () -> Unit
) {
    val glass = LocalGlassPalette.current
    val neg = if (useNegativeMarking) template.negativeMarks else 0.0
    val correct = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
    val incorrect = questions.indices.count { selectedAnswers[it] != null && selectedAnswers[it] != questions[it].correctIndex }
    val unattempted = questions.size - correct - incorrect
    val score = correct * template.positiveMarks - incorrect * neg
    val maxScore = questions.size * template.positiveMarks
    val accuracy = if (correct + incorrect == 0) 0 else (correct * 100) / (correct + incorrect)
    val avgSecPerQ = elapsedSeconds / questions.size.coerceAtLeast(1)
    val wrongTopics = questions.indices
        .filter { selectedAnswers[it] != null && selectedAnswers[it] != questions[it].correctIndex }
        .map { questions[it].chapterName }
        .distinct()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(elevated = true, accentBorder = glass.success) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassBadge(text = "CBT Result & AI Performance Analysis", color = glass.success, icon = Icons.Rounded.CheckCircle)
                    Text(
                        text = "${String.format("%.2f", score)} / ${maxScore.toInt()} Marks",
                        style = MaterialTheme.typography.displayLarge,
                        fontFamily = JetBrainsMonoFamily,
                        color = glass.success
                    )
                    Text(
                        text = "Accuracy: $accuracy% • Avg Time: ${avgSecPerQ}s / Q • ✓ $correct  ✗ $incorrect  − $unattempted",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            val summaryPrompt = "Analyze my SSC CGL mock test '${template.title.en}': Score ${String.format("%.1f", score)}/${maxScore.toInt()}, Accuracy $accuracy%, Avg ${avgSecPerQ}s/Q, Correct $correct, Wrong $incorrect, Unattempted $unattempted. Weak chapters: ${wrongTopics.joinToString(", ").ifBlank { "Speed optimization" }}. Give me a 7-day targeted study roadmap and error-reduction tips."
                            onAskAiTutor(summaryPrompt)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_mock_analysis_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Generate Live Gemini AI Mock Analysis")
                    }
                    OutlinedButton(
                        onClick = onDone,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Mock Test Hub")
                    }
                }
            }
        }

        // Subject-wise performance
        item {
            val grouped = questions.withIndex().groupBy { it.value.subjectId }
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Subject-Wise Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    grouped.forEach { (subId, list) ->
                        val subCorrect = list.count { selectedAnswers[it.index] == it.value.correctIndex }
                        val ratio = subCorrect.toFloat() / list.size
                        val subName = SscSyllabusRepository.findSubject(subId)?.shortTitle?.get(language) ?: subId
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(subName, style = MaterialTheme.typography.labelLarge)
                                Text("$subCorrect / ${list.size} correct", style = MaterialTheme.typography.labelMedium)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = if (ratio >= 0.7f) glass.success else if (ratio >= 0.4f) glass.gold else glass.danger,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("10-Point Detailed Answer Breakdown", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        items(questions.indices.toList()) { idx ->
            val q = questions[idx]
            val userAns = selectedAnswers[idx]
            val isRight = userAns == q.correctIndex
            val isSaved = savedQuestions.containsKey(q.id)
            GlassCard(
                accentBorder = when {
                    userAns == null -> null
                    isRight -> glass.success
                    else -> glass.danger
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(
                            text = when {
                                userAns == null -> "Q${idx + 1} Unattempted"
                                isRight -> "Q${idx + 1} Correct"
                                else -> "Q${idx + 1} Incorrect"
                            },
                            color = when {
                                userAns == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                isRight -> glass.success
                                else -> glass.danger
                            }
                        )
                        IconButton(onClick = { onToggleSaveQuestion(q.id) }) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Save to Mistake Notebook",
                                tint = if (isSaved) glass.gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(q.prompt.get(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Correct Answer: ${q.options[q.correctIndex].get(language)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.success
                    )
                    Text("Solution: ${q.explanation.get(language)}", style = MaterialTheme.typography.bodySmall)
                    Text("Why Others Are Wrong: ${q.whyOthersWrong.get(language)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Formula / Rule: ${q.formulaOrRule.get(language)}", style = MaterialTheme.typography.bodySmall, color = glass.cyan)
                    Text("Shortcut: ${q.shortcutTip.get(language)}", style = MaterialTheme.typography.bodySmall, color = glass.gold)
                    OutlinedButton(
                        onClick = {
                            onAskAiTutor("Explain this question step-by-step with a faster SSC exam shortcut:\n${q.prompt.get(language)}\nCorrect Answer: ${q.options[q.correctIndex].get(language)}")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("Ask AI for Additional Explanation")
                    }
                }
            }
        }
    }
}
