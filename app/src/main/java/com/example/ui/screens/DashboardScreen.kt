package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.content.SscStudyContent
import com.example.data.local.StudyTaskEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AppLanguage
import com.example.data.model.AppStrings
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.AnalyticsSnapshot

private data class ShortcutAction(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val tint: Color,
    val destination: String
)

@Composable
fun DashboardScreen(
    prefs: UserPreferences,
    analytics: AnalyticsSnapshot,
    tasks: List<StudyTaskEntity>,
    onCycleLanguage: () -> Unit,
    onToggleTask: (Long, Boolean) -> Unit,
    onNavigate: (String) -> Unit,
    onOpenPracticeTool: (String) -> Unit,
    onOpenExploreSection: (String) -> Unit
) {
    val glass = LocalGlassPalette.current
    val lang = prefs.language
    var factIndex by remember { mutableIntStateOf(0) }
    val facts = SscStudyContent.flashcards
    val activeFact = facts[factIndex % facts.size]

    val dailyTargetMins = (prefs.dailyTargetHours * 60).toInt().coerceAtLeast(60)
    val dailyProgress = (prefs.todayStudiedMinutes.toFloat() / dailyTargetMins).coerceIn(0f, 1f)
    val totalHoursLabel = String.format("%.1fh", prefs.totalLearningMinutes / 60f)

    val shortcuts = listOf(
        ShortcutAction("syllabus", "Syllabus", Icons.Rounded.MenuBook, MaterialTheme.colorScheme.primary, "syllabus"),
        ShortcutAction("mock", "Mock CBT", Icons.Rounded.Quiz, glass.violet, "tests"),
        ShortcutAction("flashcards", "Flashcards", Icons.Rounded.Style, glass.gold, "tool:flashcards"),
        ShortcutAction("vocab", "Vocab Lab", Icons.Rounded.Translate, glass.cyan, "tool:vocab"),
        ShortcutAction("dest", "DEST Typing", Icons.Rounded.Keyboard, Color(0xFFEC4899), "tool:dest"),
        ShortcutAction("planner", "Planner", Icons.Rounded.CalendarMonth, glass.success, "tool:planner"),
        ShortcutAction("analytics", "Analytics", Icons.Rounded.BarChart, MaterialTheme.colorScheme.primary, "explore:analytics"),
        ShortcutAction("ca", "Current Affairs", Icons.Rounded.Newspaper, glass.gold, "explore:ca"),
        ShortcutAction("notices", "SSC Notices", Icons.Rounded.NotificationsActive, glass.danger, "explore:notices"),
        ShortcutAction("careers", "Career Posts", Icons.Rounded.WorkOutline, glass.cyan, "explore:careers")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Liquid Glass Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dashboard_hero_1797250667385),
                    contentDescription = "Liquid Glass Dashboard Backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x88060B18),
                                    Color(0xD6081126)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(
                            text = AppStrings.freeForever.get(lang),
                            color = Color(0xFF34D399),
                            icon = Icons.Rounded.OfflinePin
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .testTag("dashboard_language_toggle")
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0x33FFFFFF))
                                    .clickable(onClick = onCycleLanguage)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${lang.shortLabel} ▾",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Column {
                        Text(
                            text = "${AppStrings.welcomeBack.get(lang)}, ${prefs.studentName}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${prefs.targetExamCycle} • ${prefs.daysToExam} days milestone",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFCBD5E1)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HeroMetricChip(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = Color(0xFFFBBF24),
                            value = "${prefs.studyStreakDays}d",
                            label = AppStrings.streak.get(lang),
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            icon = Icons.Rounded.AutoAwesome,
                            tint = Color(0xFF67E8F9),
                            value = totalHoursLabel,
                            label = "Total Study",
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            icon = Icons.Rounded.Refresh,
                            tint = Color(0xFFA78BFA),
                            value = "${analytics.revisionDueCount}",
                            label = "Rev Due",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Three Animated Progress Rings
        item {
            GlassCard(elevated = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedProgressRing(
                            progress = dailyProgress,
                            color = MaterialTheme.colorScheme.primary,
                            size = 74.dp,
                            centerLabel = "${(dailyProgress * 100).toInt()}%",
                            subtitle = "${prefs.todayStudiedMinutes}m"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = AppStrings.dailyTarget.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedProgressRing(
                            progress = analytics.syllabusCompletionPercent / 100f,
                            color = glass.cyan,
                            size = 74.dp,
                            centerLabel = "${analytics.syllabusCompletionPercent}%",
                            subtitle = "${analytics.completedTopicsCount}/${analytics.totalTopicsCount}"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = AppStrings.syllabusDone.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedProgressRing(
                            progress = (analytics.averageMockAccuracy / 100f).coerceAtLeast(0.05f),
                            color = glass.gold,
                            size = 74.dp,
                            centerLabel = if (analytics.totalMocksTaken > 0) "${analytics.averageMockAccuracy}%" else "--",
                            subtitle = "${analytics.totalMocksTaken} tests"
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = AppStrings.mockAccuracy.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 3. Weak Subject & Smart Revision Alert Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_weak_subject_card"),
                    accentBorder = glass.warning,
                    onClick = { onNavigate("syllabus") }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = glass.warning,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = AppStrings.weakAreaAlert.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.warning
                        )
                        Text(
                            text = analytics.weakSubjectName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tap to drill now →",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dashboard_revision_card"),
                    accentBorder = glass.violet,
                    onClick = { onOpenPracticeTool("flashcards") }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = glass.violet,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = AppStrings.revisionDue.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.violet
                        )
                        Text(
                            text = "${analytics.revisionDueCount} Cards Ready",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Spaced repetition →",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 4. Quick-Access Shortcuts Horizontal Carousel
        item {
            SectionHeader(
                title = AppStrings.quickTools.get(lang),
                subtitle = "Jump directly into any SSC CGL module"
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(shortcuts, key = { it.id }) { sc ->
                    GlassCard(
                        modifier = Modifier
                            .width(104.dp)
                            .testTag("shortcut_${sc.id}"),
                        cornerRadius = 20.dp,
                        contentPadding = PaddingValues(12.dp),
                        onClick = {
                            when {
                                sc.destination.startsWith("tool:") ->
                                    onOpenPracticeTool(sc.destination.removePrefix("tool:"))
                                sc.destination.startsWith("explore:") ->
                                    onOpenExploreSection(sc.destination.removePrefix("explore:"))
                                else -> onNavigate(sc.destination)
                            }
                        }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(sc.tint.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sc.icon,
                                    contentDescription = sc.label,
                                    tint = sc.tint,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = sc.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Daily Fact Card
        item {
            SectionHeader(
                title = AppStrings.dailyFact.get(lang),
                actionLabel = "Next Fact ↻",
                onActionClick = { factIndex++ }
            )
            Spacer(modifier = Modifier.height(8.dp))
            GlassCard(
                elevated = true,
                accentBorder = glass.cyan,
                modifier = Modifier.testTag("dashboard_daily_fact_card")
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(
                            text = activeFact.category.label.get(lang),
                            color = glass.cyan
                        )
                        Text(
                            text = "${(factIndex % facts.size) + 1}/${facts.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = activeFact.front.get(lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = activeFact.back.get(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Exam Tip: ${activeFact.examTip.get(lang)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.gold
                    )
                }
            }
        }

        // 6. Today's Timetable Preview
        item {
            SectionHeader(
                title = AppStrings.todaysPlan.get(lang),
                subtitle = "${tasks.count { it.completed }}/${tasks.size} tasks completed",
                actionLabel = "Full Planner →",
                onActionClick = { onOpenPracticeTool("planner") }
            )
        }

        items(tasks.take(4), key = { it.id }) { task ->
            GlassCard(
                modifier = Modifier.testTag("dashboard_task_${task.id}"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                onClick = { onToggleTask(task.id, task.completed) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (task.completed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = if (task.completed) "Completed" else "Pending",
                        tint = if (task.completed) glass.success else MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.titleSmall,
                            textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (task.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${task.startTimeLabel} • ${task.durationMinutes} min • ${task.scheduledDay}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (task.isRevisionTask) {
                        GlassBadge(text = "Revision", color = glass.violet)
                    }
                }
            }
        }

        // 7. AI Tutor Launch Strip
        item {
            GlassCard(
                elevated = true,
                accentBorder = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("dashboard_ai_banner"),
                onClick = { onNavigate("tutor") }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = "AI Personal Tutor",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column {
                            Text(
                                text = "AI Personal Tutor Studio",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Math solver, reasoning shortcuts & RAG explanations in EN / తెలుగు / हिन्दी",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Open AI Tutor",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetricChip(
    icon: ImageVector,
    tint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x28FFFFFF))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFCBD5E1),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
