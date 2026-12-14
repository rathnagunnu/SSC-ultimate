package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.content.SscStudyContent
import com.example.data.content.SscSyllabusRepository
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.UserPreferences
import com.example.data.model.AiServiceMode
import com.example.data.model.AppLanguage
import com.example.data.model.CareerPostItem
import com.example.data.model.ThemeMode
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.viewmodel.AnalyticsSnapshot
import kotlin.math.roundToInt

@Composable
fun ExploreHubScreen(
    initialSection: String,
    prefs: UserPreferences,
    analytics: AnalyticsSnapshot,
    mockAttempts: List<MockTestAttemptEntity>,
    accountName: String,
    accountEmail: String,
    cloudSyncStatus: String,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetDailyTargetHours: (Float) -> Unit,
    onUpdateNotificationPrefs: (Boolean, Boolean, Boolean, Boolean, String, String) -> Unit,
    onAskAiExplore: (String, AiServiceMode) -> Unit,
    onSignOut: () -> Unit,
    onDeleteCloudAccount: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection.ifBlank { "analytics" }) }
    val sections = listOf(
        "analytics" to "Analytics",
        "ca" to "Current Affairs",
        "notices" to "SSC Notices",
        "careers" to "Career Posts",
        "settings" to "Account & Settings"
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
                text = "Intelligence, Careers & Controls",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sections) { (key, label) ->
                    GlassFilterChip(
                        label = label,
                        selected = activeSection == key,
                        onClick = { activeSection = key },
                        testTag = "explore_tab_$key"
                    )
                }
            }
        }

        when (activeSection) {
            "analytics" -> PerformanceAnalyticsView(prefs.language, prefs, analytics, mockAttempts)
            "ca" -> CurrentAffairsView(prefs.language, onAskAiExplore)
            "notices" -> OfficialNotificationsView(prefs.language)
            "careers" -> CareerExplorerView(onAskAiExplore)
            else -> SettingsAndNotificationsView(
                prefs = prefs,
                accountName = accountName,
                accountEmail = accountEmail,
                cloudSyncStatus = cloudSyncStatus,
                onSetLanguage = onSetLanguage,
                onSetThemeMode = onSetThemeMode,
                onSetFontScale = onSetFontScale,
                onSetDailyTargetHours = onSetDailyTargetHours,
                onUpdateNotificationPrefs = onUpdateNotificationPrefs,
                onSignOut = onSignOut,
                onDeleteCloudAccount = onDeleteCloudAccount
            )
        }
    }
}

@Composable
private fun PerformanceAnalyticsView(
    language: AppLanguage,
    prefs: UserPreferences,
    analytics: AnalyticsSnapshot,
    attempts: List<MockTestAttemptEntity>
) {
    val glass = LocalGlassPalette.current
    val primary = MaterialTheme.colorScheme.primary
    val weeklyMinutes = listOf(110f, 145f, 95f, 180f, 160f, 210f, prefs.todayStudiedMinutes.toFloat().coerceAtLeast(60f))
    val dayLabels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(elevated = true, accentBorder = primary) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Weekly Study Productivity (Minutes)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val maxVal = weeklyMinutes.maxOrNull()?.coerceAtLeast(1f) ?: 1f
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        val barCount = weeklyMinutes.size
                        val spacing = 14.dp.toPx()
                        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
                        weeklyMinutes.forEachIndexed { idx, value ->
                            val barHeight = (value / maxVal) * (size.height - 16.dp.toPx())
                            val x = idx * (barWidth + spacing)
                            val y = size.height - barHeight
                            drawRoundRect(
                                color = if (idx == barCount - 1) glass.cyan else primary.copy(alpha = 0.78f),
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        dayLabels.forEach { d ->
                            Text(d, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Subject Mastery Coverage", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    SscSyllabusRepository.subjects.forEach { sub ->
                        val ratio = analytics.subjectProgressMap[sub.id] ?: 0f
                        val accent = Color(sub.accentHex)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(sub.shortTitle.get(language), style = MaterialTheme.typography.labelLarge)
                                Text("${(ratio * 100).roundToInt()}%", style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = accent,
                                trackColor = accent.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }
        }

        item {
            GlassCard(accentBorder = glass.gold) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Actionable Score Recommendation", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "• Weak Area Focus: ${analytics.weakSubjectName} needs priority practice this week.\n" +
                            "• Flashcard Retention: ${analytics.masteredFlashcards} cards mastered • ${analytics.revisionDueCount} due.\n" +
                            "• DEST Speed Peak: ${if (analytics.bestDestWpm > 0) "${analytics.bestDestWpm} WPM" else "Take your first timed typing drill"}.\n" +
                            "• Mocks Completed: ${attempts.size} (Avg Accuracy: ${analytics.averageMockAccuracy}%).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrentAffairsView(
    language: AppLanguage,
    onAskAiExplore: (String, AiServiceMode) -> Unit
) {
    val glass = LocalGlassPalette.current
    var categoryFilter by remember { mutableStateOf<String?>(null) }
    val categories = SscStudyContent.currentAffairs.map { it.category }.distinct()
    val itemsList = SscStudyContent.currentAffairs.filter { categoryFilter == null || it.category == categoryFilter }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    GlassFilterChip(label = "All News", selected = categoryFilter == null, onClick = { categoryFilter = null })
                }
                items(categories) { cat ->
                    GlassFilterChip(
                        label = cat,
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = if (categoryFilter == cat) null else cat }
                    )
                }
            }
        }

        items(itemsList, key = { it.id }) { ca ->
            GlassCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GlassBadge(text = ca.category, color = glass.cyan)
                        Text(ca.publicationDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(ca.title.get(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(ca.summary.get(language), style = MaterialTheme.typography.bodyMedium)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(glass.gold.copy(alpha = 0.14f))
                            .padding(10.dp)
                    ) {
                        Text(ca.sscRelevance.get(language), style = MaterialTheme.typography.bodySmall, color = glass.gold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Source: ${ca.sourceName} (${ca.sourceUrl})",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onAskAiExplore(
                                "Summarize this SSC CGL Current Affairs topic into 5 crisp revision points + 2 practice MCQs: ${ca.title.en} — ${ca.summary.en}",
                                AiServiceMode.GK_SUMMARY
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(6.dp))
                        Text("AI Revision Bullets & Practice Quiz")
                    }
                }
            }
        }
    }
}

@Composable
private fun OfficialNotificationsView(language: AppLanguage) {
    val glass = LocalGlassPalette.current
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(SscStudyContent.officialNotifications, key = { it.id }) { notice ->
            GlassCard(elevated = true, accentBorder = glass.success) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GlassBadge(
                            text = notice.verificationStatus.label.get(language),
                            color = glass.success,
                            icon = Icons.Rounded.Verified
                        )
                        GlassBadge(text = notice.category, color = glass.cyan)
                    }
                    Text(notice.title.get(language), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(notice.summary.get(language), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "${notice.sourceName} • ${notice.sourceUrl} • ${notice.publicationDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CareerExplorerView(
    onAskAiExplore: (String, AiServiceMode) -> Unit
) {
    val glass = LocalGlassPalette.current
    val posts = SscStudyContent.careerPosts
    var compareA by remember { mutableStateOf<CareerPostItem?>(posts[0]) }
    var compareB by remember { mutableStateOf<CareerPostItem?>(posts[1]) }
    var showCompare by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                GlassFilterChip(
                    label = if (showCompare) "Hide Comparison" else "Compare Posts",
                    selected = showCompare,
                    onClick = { showCompare = !showCompare },
                    modifier = Modifier.weight(1f),
                    testTag = "career_compare_toggle"
                )
                GlassFilterChip(
                    label = "Ask AI Career Guide",
                    selected = false,
                    onClick = {
                        onAskAiExplore(
                            "Compare SSC CGL posts: ASO in CSS vs Income Tax Inspector vs Inspector (Preventive Officer) vs AAO in terms of Pay Level, postings, work-life balance, CPT/DEST requirements, and promotion speed.",
                            AiServiceMode.CAREER
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (showCompare && compareA != null && compareB != null) {
            item {
                GlassCard(elevated = true, accentBorder = glass.cyan) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = glass.cyan)
                            Text("Post Preference Comparison", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(posts) { p ->
                                GlassFilterChip(
                                    label = "A: ${p.postName.take(14)}",
                                    selected = compareA?.id == p.id,
                                    onClick = { compareA = p }
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(posts) { p ->
                                GlassFilterChip(
                                    label = "B: ${p.postName.take(14)}",
                                    selected = compareB?.id == p.id,
                                    onClick = { compareB = p }
                                )
                            }
                        }
                        HorizontalDivider()
                        CompareRow("Post", compareA!!.postName, compareB!!.postName)
                        CompareRow("Pay Level", compareA!!.payLevel, compareB!!.payLevel)
                        CompareRow("Age Limit", compareA!!.ageLimit, compareB!!.ageLimit)
                        CompareRow("Physical / CPT", compareA!!.physicalStandard, compareB!!.physicalStandard)
                        CompareRow("Posting", compareA!!.postingProfile, compareB!!.postingProfile)
                    }
                }
            }
        }

        items(posts, key = { it.id }) { post ->
            GlassCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        GlassBadge(text = post.payLevel, color = glass.gold)
                        GlassBadge(text = post.groupClassification, color = glass.cyan)
                    }
                    Text(post.postName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(post.department, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Pay Scale: ${post.payScale}", style = MaterialTheme.typography.bodySmall, fontFamily = JetBrainsMonoFamily)
                    Text("Age Limit: ${post.ageLimit}", style = MaterialTheme.typography.bodySmall)
                    Text("Standards: ${post.physicalStandard}", style = MaterialTheme.typography.bodySmall, color = glass.warning)
                    Text("Posting: ${post.postingProfile}", style = MaterialTheme.typography.bodySmall)
                    Text("Promotions: ${post.promotionPath}", style = MaterialTheme.typography.bodySmall, color = glass.success)
                    Text("Work Profile: ${post.workProfile}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun CompareRow(label: String, a: String, b: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(a, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(b, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun SettingsAndNotificationsView(
    prefs: UserPreferences,
    accountName: String,
    accountEmail: String,
    cloudSyncStatus: String,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onSetDailyTargetHours: (Float) -> Unit,
    onUpdateNotificationPrefs: (Boolean, Boolean, Boolean, Boolean, String, String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteCloudAccount: () -> Unit
) {
    val glass = LocalGlassPalette.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Firebase Account & Cloud Sync Card
        item {
            GlassCard(elevated = true, accentBorder = glass.cyan) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassBadge(text = cloudSyncStatus, color = glass.success, icon = Icons.Rounded.CloudDone)
                        GlassBadge(text = "Google Sign-In", color = glass.cyan)
                    }
                    Text(
                        text = accountName.ifBlank { prefs.studentName },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (accountEmail.isNotBlank()) {
                        Text(
                            text = accountEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_sign_out_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Sign Out")
                        }
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_delete_cloud_btn")
                        ) {
                            Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = glass.danger, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Delete Cloud", color = glass.danger)
                        }
                    }
                }
            }
        }

        item {
            GlassCard(elevated = true) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Language (English / తెలుగు / हिन्दी)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEach { lang ->
                            GlassFilterChip(
                                label = lang.nativeName,
                                selected = prefs.language == lang,
                                onClick = { onSetLanguage(lang) },
                                modifier = Modifier.weight(1f),
                                testTag = "settings_lang_${lang.code}"
                            )
                        }
                    }

                    Text("Liquid Glass Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf(ThemeMode.DARK to "Dark", ThemeMode.LIGHT to "Light", ThemeMode.SYSTEM to "System").forEach { (mode, label) ->
                            GlassFilterChip(
                                label = label,
                                selected = prefs.themeMode == mode,
                                onClick = { onSetThemeMode(mode) },
                                modifier = Modifier.weight(1f),
                                testTag = "settings_theme_${mode.key}"
                            )
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Accessibility Text Size", style = MaterialTheme.typography.titleMedium)
                        Text("${(prefs.fontScale * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = prefs.fontScale,
                        onValueChange = onSetFontScale,
                        valueRange = 0.85f..1.30f,
                        modifier = Modifier.testTag("settings_font_slider")
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Daily Study Target", style = MaterialTheme.typography.titleMedium)
                        Text("${prefs.dailyTargetHours.roundToInt()} hrs", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = prefs.dailyTargetHours,
                        onValueChange = onSetDailyTargetHours,
                        valueRange = 1f..10f,
                        steps = 8
                    )
                }
            }
        }

        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Study Reminder Preferences", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Reminder Time: ${prefs.reminderTimeLabel} • Quiet Hours: ${prefs.quietHoursLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = glass.cyan
                    )
                    PrefToggleRow("Daily Study Reminders", prefs.dailyReminderEnabled) { v ->
                        onUpdateNotificationPrefs(v, prefs.revisionReminderEnabled, prefs.factCardAlertEnabled, prefs.vocabAlertEnabled, prefs.reminderTimeLabel, prefs.quietHoursLabel)
                    }
                    PrefToggleRow("Smart Revision Due Alerts", prefs.revisionReminderEnabled) { v ->
                        onUpdateNotificationPrefs(prefs.dailyReminderEnabled, v, prefs.factCardAlertEnabled, prefs.vocabAlertEnabled, prefs.reminderTimeLabel, prefs.quietHoursLabel)
                    }
                    PrefToggleRow("Daily GK Fact Card Delivery", prefs.factCardAlertEnabled) { v ->
                        onUpdateNotificationPrefs(prefs.dailyReminderEnabled, prefs.revisionReminderEnabled, v, prefs.vocabAlertEnabled, prefs.reminderTimeLabel, prefs.quietHoursLabel)
                    }
                    PrefToggleRow("Daily Vocabulary Delivery", prefs.vocabAlertEnabled) { v ->
                        onUpdateNotificationPrefs(prefs.dailyReminderEnabled, prefs.revisionReminderEnabled, prefs.factCardAlertEnabled, v, prefs.reminderTimeLabel, prefs.quietHoursLabel)
                    }
                }
            }
        }

        item {
            GlassCard(accentBorder = glass.success) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.OfflinePin, contentDescription = null, tint = glass.success)
                    Column {
                        Text("Hybrid Cloud Firestore + Offline SQLite Active", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Your profile, topic mastery, mock history, notes, and AI-generated practice questions sync securely to Firebase Cloud Firestore while remaining available offline. Completely free forever with zero ads.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Cloud Profile Data?") },
            text = { Text("This will delete your synced cloud profile, progress, mock history, notes, and AI question bank from Firestore and sign you out.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteCloudAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = glass.danger)
                ) {
                    Text("Delete & Sign Out", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PrefToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
