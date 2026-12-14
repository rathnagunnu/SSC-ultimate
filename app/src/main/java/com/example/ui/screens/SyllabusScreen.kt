package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.example.data.content.SscSyllabusRepository
import com.example.data.local.TopicProgressEntity
import com.example.data.model.AppLanguage
import com.example.data.model.Subject
import com.example.data.model.SyllabusTopic
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.LocalGlassPalette

@Composable
fun SyllabusScreen(
    language: AppLanguage,
    progressMap: Map<String, TopicProgressEntity>,
    onToggleComplete: (topicId: String, subjectId: String) -> Unit,
    onToggleBookmark: (topicId: String, subjectId: String) -> Unit,
    onScheduleRevision: (topicId: String, subjectId: String, highConfidence: Boolean) -> Unit,
    onAskAiTutor: (prompt: String) -> Unit
) {
    var selectedSubject by remember { mutableStateOf<Subject?>(null) }
    var selectedTopic by remember { mutableStateOf<SyllabusTopic?>(null) }
    var filterBookmarkedOnly by remember { mutableStateOf(false) }

    BackHandler(enabled = selectedTopic != null || selectedSubject != null) {
        if (selectedTopic != null) {
            selectedTopic = null
        } else {
            selectedSubject = null
        }
    }

    when {
        selectedTopic != null -> {
            TopicLessonReader(
                topic = selectedTopic!!,
                language = language,
                progress = progressMap[selectedTopic!!.id],
                onBack = { selectedTopic = null },
                onToggleComplete = { onToggleComplete(selectedTopic!!.id, selectedTopic!!.subjectId) },
                onToggleBookmark = { onToggleBookmark(selectedTopic!!.id, selectedTopic!!.subjectId) },
                onRecordRevision = { high -> onScheduleRevision(selectedTopic!!.id, selectedTopic!!.subjectId, high) },
                onAskAiTutor = onAskAiTutor
            )
        }
        selectedSubject != null -> {
            SubjectDetailView(
                subject = selectedSubject!!,
                language = language,
                progressMap = progressMap,
                onBack = { selectedSubject = null },
                onSelectTopic = { selectedTopic = it }
            )
        }
        else -> {
            SyllabusOverview(
                language = language,
                progressMap = progressMap,
                bookmarkedOnly = filterBookmarkedOnly,
                onToggleBookmarkedFilter = { filterBookmarkedOnly = !filterBookmarkedOnly },
                onSelectSubject = { selectedSubject = it },
                onSelectTopic = { selectedTopic = it }
            )
        }
    }
}

@Composable
private fun SyllabusOverview(
    language: AppLanguage,
    progressMap: Map<String, TopicProgressEntity>,
    bookmarkedOnly: Boolean,
    onToggleBookmarkedFilter: () -> Unit,
    onSelectSubject: (Subject) -> Unit,
    onSelectTopic: (SyllabusTopic) -> Unit
) {
    val glass = LocalGlassPalette.current
    val subjects = SscSyllabusRepository.subjects
    val bookmarkedTopics = SscSyllabusRepository.allTopics.filter { progressMap[it.id]?.bookmarked == true }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Complete SSC CGL Syllabus",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Mapped to Revised SSC CGL Tier I & Tier II Official Scheme • Full Trilingual Lessons",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassFilterChip(
                        label = "All 6 Subjects",
                        selected = !bookmarkedOnly,
                        onClick = { if (bookmarkedOnly) onToggleBookmarkedFilter() },
                        testTag = "syllabus_filter_all"
                    )
                    GlassFilterChip(
                        label = "Bookmarks (${bookmarkedTopics.size})",
                        selected = bookmarkedOnly,
                        onClick = { if (!bookmarkedOnly) onToggleBookmarkedFilter() },
                        testTag = "syllabus_filter_bookmarks"
                    )
                }
            }
        }

        if (bookmarkedOnly) {
            if (bookmarkedTopics.isEmpty()) {
                item {
                    GlassCard {
                        Text(
                            text = "No bookmarked topics yet. Open any lesson and tap the bookmark icon to pin high-yield chapters here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(bookmarkedTopics, key = { it.id }) { topic ->
                    GlassCard(onClick = { onSelectTopic(topic) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(topic.title.get(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(topic.simpleExplanation.get(language), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        } else {
            items(subjects, key = { it.id }) { subject ->
                val topics = subject.chapters.flatMap { it.topics }
                val completed = topics.count { progressMap[it.id]?.completed == true }
                val progress = if (topics.isEmpty()) 0f else completed.toFloat() / topics.size
                val accent = Color(subject.accentHex)

                GlassCard(
                    elevated = true,
                    accentBorder = accent,
                    modifier = Modifier.testTag("subject_card_${subject.id}"),
                    onClick = { onSelectSubject(subject) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlassBadge(text = subject.tier.label, color = accent, icon = Icons.Rounded.MenuBook)
                            Text(
                                text = "$completed/${topics.size} Done",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }
                        Text(
                            text = subject.title.get(language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = subject.description.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = subject.weightageInfo,
                            style = MaterialTheme.typography.labelSmall,
                            color = glass.gold
                        )
                        LinearProgressIndicator(
                            progress = { progress },
                            color = accent,
                            trackColor = accent.copy(alpha = 0.16f),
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
}

@Composable
private fun SubjectDetailView(
    subject: Subject,
    language: AppLanguage,
    progressMap: Map<String, TopicProgressEntity>,
    onBack: () -> Unit,
    onSelectTopic: (SyllabusTopic) -> Unit
) {
    val glass = LocalGlassPalette.current
    val accent = Color(subject.accentHex)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("subject_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Subjects")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(subject.title.get(language), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(subject.weightageInfo, style = MaterialTheme.typography.labelSmall, color = accent)
                }
            }
        }

        subject.chapters.forEach { chapter ->
            item(key = chapter.id) {
                Text(
                    text = chapter.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(chapter.topics, key = { it.id }) { topic ->
                val state = progressMap[topic.id]
                val done = state?.completed == true
                GlassCard(
                    modifier = Modifier.testTag("topic_card_${topic.id}"),
                    onClick = { onSelectTopic(topic) }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                GlassBadge(text = topic.difficulty.label.get(language), color = accent)
                                GlassBadge(text = "${topic.estimatedMinutes} min", color = glass.cyan, icon = Icons.Rounded.Schedule)
                            }
                            Icon(
                                imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = if (done) "Completed" else "Incomplete",
                                tint = if (done) glass.success else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = topic.title.get(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = topic.subtopics.joinToString(" • ") { it.get(language) },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicLessonReader(
    topic: SyllabusTopic,
    language: AppLanguage,
    progress: TopicProgressEntity?,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onToggleBookmark: () -> Unit,
    onRecordRevision: (Boolean) -> Unit,
    onAskAiTutor: (String) -> Unit
) {
    val glass = LocalGlassPalette.current
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Detailed", "Simple", "Formulae & Tricks", "Solved Examples", "Facts & PYQs")
    val isCompleted = progress?.completed == true
    val isBookmarked = progress?.bookmarked == true

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_btn")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = topic.title.get(language),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${topic.tier.label} • ${topic.syllabusVersionTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.cyan
                    )
                }
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("lesson_bookmark_btn")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Bookmark Topic",
                        tint = if (isBookmarked) glass.gold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Lesson Tab Strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.indices.toList()) { idx ->
                    GlassFilterChip(
                        label = tabs[idx],
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        testTag = "lesson_tab_$idx"
                    )
                }
            }
        }

        // Tab Body
        item {
            when (activeTab) {
                0 -> {
                    GlassCard(elevated = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Detailed Concept Explanation", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(topic.detailedExplanation.get(language), style = MaterialTheme.typography.bodyLarge)
                            Text("Subtopics Covered", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            topic.subtopics.forEach { sub ->
                                Text("• ${sub.get(language)}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                1 -> {
                    GlassCard(elevated = true, accentBorder = glass.cyan) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = glass.gold)
                                Text("Simple-Language Explanation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Text(topic.simpleExplanation.get(language), style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                2 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassCard(elevated = true, accentBorder = MaterialTheme.colorScheme.primary) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Formulae & Golden Rules", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                topic.formulaeAndRules.forEach { rule ->
                                    Text("▸ ${rule.get(language)}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        GlassCard(elevated = true, accentBorder = glass.gold) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Exam Shortcuts & Speed Tricks", style = MaterialTheme.typography.titleMedium, color = glass.gold)
                                topic.shortcutsAndTricks.forEach { trick ->
                                    Text("⚡ ${trick.get(language)}", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                3 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        topic.solvedExamples.forEachIndexed { i, ex ->
                            GlassCard(elevated = true) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GlassBadge(text = "Solved Example ${i + 1}", color = glass.success)
                                    Text(ex.problem.get(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    ex.solutionSteps.forEach { step ->
                                        Text("• ${step.get(language)}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(glass.success.copy(alpha = 0.16f))
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "Final Answer: ${ex.finalAnswer}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = glass.success
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    GlassCard(elevated = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("High-Yield Exam Facts", style = MaterialTheme.typography.titleMedium, color = glass.gold)
                            topic.importantFacts.forEach { fact ->
                                Text("★ ${fact.get(language)}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Verified PYQ References", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            topic.pyqReferences.forEach { ref ->
                                GlassBadge(text = ref, color = glass.violet)
                            }
                        }
                    }
                }
            }
        }

        // Action Buttons (Complete, Spaced Revision, AI Tutor)
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onToggleComplete,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lesson_mark_complete_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.padding(3.dp))
                            Text(if (isCompleted) "Completed ✓" else "Mark Complete")
                        }
                        OutlinedButton(
                            onClick = { onRecordRevision(true) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lesson_schedule_revision_btn"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Revise +3d")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            onAskAiTutor("Explain ${topic.title.en} with SSC CGL shortcuts and solved examples")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_ask_ai_btn"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.padding(4.dp))
                        Text("Ask AI Personal Tutor about this Topic")
                    }
                }
            }
        }
    }
}
