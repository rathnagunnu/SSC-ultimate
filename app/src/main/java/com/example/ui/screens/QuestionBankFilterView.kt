package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.SscSyllabusRepository
import com.example.data.local.SavedQuestionEntity
import com.example.data.model.AppLanguage
import com.example.data.model.Difficulty
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamTier
import com.example.data.model.LocalizedText
import com.example.data.model.MockTestTemplate
import com.example.data.model.QuestionFormat
import com.example.data.model.VerificationStatus
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.LocalGlassPalette
import kotlin.math.roundToInt

enum class QuestionSortOption(val label: String) {
    TOPIC_ORDER("Topic Order"),
    EXAM_YEAR_DESC("Exam Year (Newest)"),
    EASIEST_FIRST("Easiest First"),
    HARDEST_FIRST("Most Difficult"),
    RANDOM("Random Shuffle")
}

enum class QuestionStatusFilter(val label: String) {
    ALL("All Status"),
    UNATTEMPTED("Unattempted"),
    ATTEMPTED("Attempted"),
    CORRECT("Correct"),
    INCORRECT("Incorrect"),
    BOOKMARKED("Bookmarked")
}

@Composable
fun AdvancedQuestionBankView(
    allQuestions: List<ExamQuestion>,
    language: AppLanguage,
    savedQuestions: Map<String, SavedQuestionEntity>,
    onToggleSaveQuestion: (String) -> Unit,
    onAskAiExplain: (String) -> Unit
) {
    val glass = LocalGlassPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf<ExamTier?>(null) }
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var selectedSource by remember { mutableStateOf<VerificationStatus?>(null) }
    var selectedFormat by remember { mutableStateOf<QuestionFormat?>(null) }
    var selectedStatus by remember { mutableStateOf(QuestionStatusFilter.ALL) }
    var sortOption by remember { mutableStateOf(QuestionSortOption.TOPIC_ORDER) }
    var shuffleSeed by remember { mutableIntStateOf(0) }
    var showAdvancedFilters by remember { mutableStateOf(false) }

    // Interactive practice state inside the Question Bank
    val chosenAnswers = remember { mutableStateMapOf<String, Int>() }
    val revealedMap = remember { mutableStateMapOf<String, Boolean>() }

    val filteredAndSorted = remember(
        allQuestions, searchQuery, selectedTier, selectedSubject, selectedDifficulty,
        selectedSource, selectedFormat, selectedStatus, sortOption, shuffleSeed,
        chosenAnswers.size, savedQuestions.size
    ) {
        val base = allQuestions.filter { q ->
            val matchTier = selectedTier == null || q.tier == selectedTier || q.tier == ExamTier.BOTH
            val matchSubject = selectedSubject == null || q.subjectId == selectedSubject
            val matchDiff = selectedDifficulty == null || q.difficulty.normalizedFiveLevel() == selectedDifficulty
            val matchSource = selectedSource == null || q.verificationStatus == selectedSource
            val matchFormat = selectedFormat == null || q.format == selectedFormat
            val userAns = chosenAnswers[q.id]
            val matchStatus = when (selectedStatus) {
                QuestionStatusFilter.ALL -> true
                QuestionStatusFilter.UNATTEMPTED -> userAns == null
                QuestionStatusFilter.ATTEMPTED -> userAns != null
                QuestionStatusFilter.CORRECT -> userAns != null && userAns == q.correctIndex
                QuestionStatusFilter.INCORRECT -> userAns != null && userAns != q.correctIndex
                QuestionStatusFilter.BOOKMARKED -> savedQuestions.containsKey(q.id)
            }
            val matchText = searchQuery.isBlank() ||
                q.prompt.en.contains(searchQuery, ignoreCase = true) ||
                q.chapterName.contains(searchQuery, ignoreCase = true) ||
                q.subtopicName.contains(searchQuery, ignoreCase = true) ||
                q.explanation.en.contains(searchQuery, ignoreCase = true)
            matchTier && matchSubject && matchDiff && matchSource && matchFormat && matchStatus && matchText
        }

        when (sortOption) {
            QuestionSortOption.TOPIC_ORDER -> base
            QuestionSortOption.EXAM_YEAR_DESC -> base.sortedByDescending { it.examYear ?: 0 }
            QuestionSortOption.EASIEST_FIRST -> base.sortedBy { it.difficulty.rank }
            QuestionSortOption.HARDEST_FIRST -> base.sortedByDescending { it.difficulty.rank }
            QuestionSortOption.RANDOM -> base.shuffled()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Real Published Count & Filter Toggle
        item {
            GlassCard(contentPadding = PaddingValues(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Showing ${filteredAndSorted.size} of ${allQuestions.size} Published Questions",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Verified PYQs: ${allQuestions.count { it.isPyq }} • Original: ${allQuestions.count { it.verificationStatus == VerificationStatus.PRACTICE_ORIGINAL }} • AI Bank: ${allQuestions.count { it.verificationStatus == VerificationStatus.AI_GENERATED }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { showAdvancedFilters = !showAdvancedFilters },
                            modifier = Modifier.testTag("qbank_toggle_filters_btn")
                        ) {
                            Icon(
                                Icons.Rounded.FilterList,
                                contentDescription = "Toggle multi-filters",
                                tint = if (showAdvancedFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by topic, subtopic, formula, or year...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pyq_search_input")
                    )

                    // Subject filter row (all 8 official modules)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            GlassFilterChip(
                                label = "All 8 Subjects",
                                selected = selectedSubject == null,
                                onClick = { selectedSubject = null }
                            )
                        }
                        items(SscSyllabusRepository.subjects, key = { it.id }) { sub ->
                            GlassFilterChip(
                                label = sub.shortTitle.get(language),
                                selected = selectedSubject == sub.id,
                                onClick = { selectedSubject = if (selectedSubject == sub.id) null else sub.id }
                            )
                        }
                    }

                    // Sort Row
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Icon(Icons.Rounded.Sort, contentDescription = null, modifier = Modifier.size(16.dp), tint = glass.cyan)
                        }
                        items(QuestionSortOption.entries) { opt ->
                            GlassFilterChip(
                                label = opt.label,
                                selected = sortOption == opt,
                                onClick = {
                                    sortOption = opt
                                    if (opt == QuestionSortOption.RANDOM) shuffleSeed++
                                }
                            )
                        }
                    }

                    if (showAdvancedFilters) {
                        // Tier filter
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                GlassFilterChip(label = "All Tiers", selected = selectedTier == null, onClick = { selectedTier = null })
                            }
                            items(listOf(ExamTier.TIER_1, ExamTier.TIER_2)) { t ->
                                GlassFilterChip(
                                    label = t.label,
                                    selected = selectedTier == t,
                                    onClick = { selectedTier = if (selectedTier == t) null else t }
                                )
                            }
                        }
                        // 5-Level Difficulty filter
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                GlassFilterChip(label = "All Levels", selected = selectedDifficulty == null, onClick = { selectedDifficulty = null })
                            }
                            items(Difficulty.fiveLevels) { d ->
                                GlassFilterChip(
                                    label = d.label.get(language),
                                    selected = selectedDifficulty == d,
                                    onClick = { selectedDifficulty = if (selectedDifficulty == d) null else d }
                                )
                            }
                        }
                        // Source filter
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                GlassFilterChip(label = "All Sources", selected = selectedSource == null, onClick = { selectedSource = null })
                            }
                            items(listOf(VerificationStatus.VERIFIED_PYQ, VerificationStatus.PRACTICE_ORIGINAL, VerificationStatus.AI_GENERATED)) { src ->
                                GlassFilterChip(
                                    label = src.label.get(language),
                                    selected = selectedSource == src,
                                    onClick = { selectedSource = if (selectedSource == src) null else src }
                                )
                            }
                        }
                        // Format filter
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                GlassFilterChip(label = "All Formats", selected = selectedFormat == null, onClick = { selectedFormat = null })
                            }
                            items(QuestionFormat.entries) { fmt ->
                                GlassFilterChip(
                                    label = fmt.label.get(language),
                                    selected = selectedFormat == fmt,
                                    onClick = { selectedFormat = if (selectedFormat == fmt) null else fmt }
                                )
                            }
                        }
                        // Status filter
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(QuestionStatusFilter.entries) { st ->
                                GlassFilterChip(
                                    label = st.label,
                                    selected = selectedStatus == st,
                                    onClick = { selectedStatus = st }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredAndSorted.isEmpty()) {
            item {
                GlassCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("No questions match this filter combination.", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = {
                            searchQuery = ""
                            selectedTier = null
                            selectedSubject = null
                            selectedDifficulty = null
                            selectedSource = null
                            selectedFormat = null
                            selectedStatus = QuestionStatusFilter.ALL
                        }) {
                            Text("Reset All Filters")
                        }
                    }
                }
            }
        }

        items(filteredAndSorted, key = { it.id }) { q ->
            val chosen = chosenAnswers[q.id]
            val revealed = revealedMap[q.id] == true || chosen != null
            val isSaved = savedQuestions.containsKey(q.id)
            val similarQuestions = remember(q.id, allQuestions.size) {
                allQuestions.filter { it.subjectId == q.subjectId && it.id != q.id }.take(2)
            }

            GlassCard(
                elevated = true,
                modifier = Modifier.testTag("pyq_card_${q.id}")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassBadge(
                                text = q.verificationStatus.label.get(language),
                                color = when (q.verificationStatus) {
                                    VerificationStatus.VERIFIED_PYQ -> glass.success
                                    VerificationStatus.AI_GENERATED -> glass.gold
                                    else -> glass.cyan
                                },
                                icon = if (q.isPyq) Icons.Rounded.Verified else null
                            )
                            GlassBadge(text = q.difficulty.normalizedFiveLevel().label.get(language), color = glass.violet)
                        }
                        IconButton(onClick = { onToggleSaveQuestion(q.id) }) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = "Bookmark Question",
                                tint = if (isSaved) glass.gold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "${q.chapterName} • ${q.format.label.get(language)}${q.examYear?.let { " • $it" } ?: ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(q.prompt.get(language), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                    // Interactive Options
                    q.options.forEachIndexed { idx, opt ->
                        val isCorrectOpt = revealed && idx == q.correctIndex
                        val isWrongChosen = chosen == idx && idx != q.correctIndex
                        val optBorder = when {
                            isCorrectOpt -> glass.success
                            isWrongChosen -> glass.danger
                            else -> null
                        }
                        GlassCard(
                            accentBorder = optBorder,
                            contentPadding = PaddingValues(10.dp),
                            onClick = {
                                chosenAnswers[q.id] = idx
                                revealedMap[q.id] = true
                            }
                        ) {
                            Text(
                                text = "${listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }}) ${opt.get(language)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = when {
                                    isCorrectOpt -> glass.success
                                    isWrongChosen -> glass.danger
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                fontWeight = if (isCorrectOpt) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }

                    // 10-Point Detailed Explanation Card
                    if (revealed) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(glass.success.copy(alpha = 0.10f))
                                .padding(12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "1. Correct Answer: Option ${listOf("A", "B", "C", "D")[q.correctIndex]} — ${q.options[q.correctIndex].get(language)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = glass.success,
                                    fontWeight = FontWeight.Bold
                                )
                                Text("2. Step-by-Step Solution: ${q.explanation.get(language)}", style = MaterialTheme.typography.bodySmall)
                                Text("3. Why Others Are Wrong: ${q.whyOthersWrong.get(language)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("4. Formula / Rule: ${q.formulaOrRule.get(language)}", style = MaterialTheme.typography.bodySmall, color = glass.cyan)
                                Text("5. Exam Shortcut: ${q.shortcutTip.get(language)}", style = MaterialTheme.typography.bodySmall, color = glass.gold)
                                Text(
                                    text = "6. Tagging: ${q.tier.label} • ${q.difficulty.normalizedFiveLevel().label.get(language)} • ${q.chapterName} → ${q.subtopicName} • Source: ${q.source}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (similarQuestions.isNotEmpty()) {
                                    Text(
                                        text = "7. Similar Practice: ${similarQuestions.joinToString(" | ") { it.chapterName }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                OutlinedButton(
                                    onClick = {
                                        onAskAiExplain("Explain this SSC CGL question in detail with an alternate shortcut:\n${q.prompt.get(language)}\nCorrect Answer: ${q.options[q.correctIndex].get(language)}")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.size(6.dp))
                                    Text("Ask Gemini AI for Additional Explanation")
                                }
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = { revealedMap[q.id] = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Reveal 10-Point Solution")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomTestBuilderDialog(
    allQuestions: List<ExamQuestion>,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onLaunchCustomTest: (MockTestTemplate) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<String?>(null) }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var pyqOnly by remember { mutableStateOf(false) }
    var untimedLearning by remember { mutableStateOf(false) }
    var questionCountSlider by remember { mutableFloatStateOf(8f) }
    var timeMinutesSlider by remember { mutableFloatStateOf(10f) }

    val matchingQuestions = remember(allQuestions, selectedSubject, selectedDifficulty, pyqOnly) {
        allQuestions.filter { q ->
            (selectedSubject == null || q.subjectId == selectedSubject) &&
                (selectedDifficulty == null || q.difficulty.normalizedFiveLevel() == selectedDifficulty) &&
                (!pyqOnly || q.isPyq)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Practice Test Builder", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Available matching questions: ${matchingQuestions.size}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        GlassFilterChip(label = "All Subjects", selected = selectedSubject == null, onClick = { selectedSubject = null })
                    }
                    items(SscSyllabusRepository.subjects) { sub ->
                        GlassFilterChip(
                            label = sub.shortTitle.get(language),
                            selected = selectedSubject == sub.id,
                            onClick = { selectedSubject = if (selectedSubject == sub.id) null else sub.id }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        GlassFilterChip(label = "Any Level", selected = selectedDifficulty == null, onClick = { selectedDifficulty = null })
                    }
                    items(Difficulty.fiveLevels) { diff ->
                        GlassFilterChip(
                            label = diff.label.get(language),
                            selected = selectedDifficulty == diff,
                            onClick = { selectedDifficulty = if (selectedDifficulty == diff) null else diff }
                        )
                    }
                }

                val maxCount = matchingQuestions.size.coerceAtLeast(1)
                val effectiveCount = questionCountSlider.roundToInt().coerceIn(1, maxCount)
                Text("Questions: $effectiveCount", style = MaterialTheme.typography.labelLarge)
                if (maxCount > 1) {
                    Slider(
                        value = effectiveCount.toFloat(),
                        onValueChange = { questionCountSlider = it },
                        valueRange = 1f..maxCount.toFloat()
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Verified PYQs Only", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = pyqOnly, onCheckedChange = { pyqOnly = it })
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Untimed Learning Mode", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = untimedLearning, onCheckedChange = { untimedLearning = it })
                }

                if (!untimedLearning) {
                    Text("Time Limit: ${timeMinutesSlider.roundToInt()} min", style = MaterialTheme.typography.labelLarge)
                    Slider(
                        value = timeMinutesSlider,
                        onValueChange = { timeMinutesSlider = it },
                        valueRange = 3f..30f
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = matchingQuestions.isNotEmpty(),
                onClick = {
                    val chosen = matchingQuestions.shuffled().take(questionCountSlider.roundToInt().coerceIn(1, matchingQuestions.size))
                    val template = MockTestTemplate(
                        id = "custom_${System.currentTimeMillis()}",
                        title = LocalizedText("Custom SSC Practice (${chosen.size} Q)"),
                        subtitle = LocalizedText(if (untimedLearning) "Untimed Learning Mode" else "Timed Custom Drill • +2.0 / −0.50"),
                        tier = ExamTier.BOTH,
                        durationMinutes = timeMinutesSlider.roundToInt(),
                        positiveMarks = 2.0,
                        negativeMarks = 0.50,
                        allowPause = true,
                        patternVersion = "Custom Builder",
                        sections = chosen.map { it.subjectId }.distinct(),
                        questionIds = chosen.map { it.id },
                        isUntimedLearningMode = untimedLearning
                    )
                    onLaunchCustomTest(template)
                },
                modifier = Modifier.testTag("launch_custom_test_confirm_btn")
            ) {
                Text("Start Test")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
