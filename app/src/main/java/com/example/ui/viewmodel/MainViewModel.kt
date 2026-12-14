package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiRepository
import com.example.data.ai.AiStreamUiState
import com.example.data.content.SscSyllabusRepository
import com.example.data.firebase.CloudStreamState
import com.example.data.firebase.CloudSyncRepository
import com.example.data.local.AiChatMessageEntity
import com.example.data.local.AppDatabase
import com.example.data.local.DestResultEntity
import com.example.data.local.FlashcardReviewEntity
import com.example.data.local.MockTestAttemptEntity
import com.example.data.local.NoteEntity
import com.example.data.local.SavedQuestionEntity
import com.example.data.local.StudyTaskEntity
import com.example.data.local.TopicProgressEntity
import com.example.data.local.UserPreferences
import com.example.data.local.UserPreferencesRepository
import com.example.data.model.AiServiceMode
import com.example.data.model.AppLanguage
import com.example.data.model.Difficulty
import com.example.data.model.ExamQuestion
import com.example.data.model.LearnerLevel
import com.example.data.model.ThemeMode
import com.example.data.content.SscStudyContent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.roundToInt

private const val VM_TAG = "MainViewModel"

data class AnalyticsSnapshot(
    val syllabusCompletionPercent: Int = 0,
    val completedTopicsCount: Int = 0,
    val totalTopicsCount: Int = SscSyllabusRepository.allTopics.size,
    val averageMockAccuracy: Int = 0,
    val totalMocksTaken: Int = 0,
    val weakSubjectId: String = "quant",
    val weakSubjectName: String = "Quantitative Aptitude",
    val revisionDueCount: Int = 0,
    val subjectProgressMap: Map<String, Float> = emptyMap(),
    val masteredFlashcards: Int = 0,
    val bestDestWpm: Int = 0
)

class MainViewModel(
    private val db: AppDatabase,
    private val prefsRepo: UserPreferencesRepository,
    private val cloudSyncRepo: CloudSyncRepository,
    val aiRepository: AiRepository,
    val currentUserId: String,
    val currentUserName: String,
    val currentUserEmail: String
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = prefsRepo.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences()
    )

    val topicProgress: StateFlow<Map<String, TopicProgressEntity>> =
        db.topicProgressDao().observeAll()
            .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.topicId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val mockAttempts: StateFlow<List<MockTestAttemptEntity>> =
        db.mockTestAttemptDao().observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val flashcardReviews: StateFlow<Map<String, FlashcardReviewEntity>> =
        db.flashcardReviewDao().observeAll()
            .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.cardId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val studyTasks: StateFlow<List<StudyTaskEntity>> =
        db.studyTaskDao().observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notes: StateFlow<List<NoteEntity>> =
        db.noteDao().observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val destResults: StateFlow<List<DestResultEntity>> =
        db.destResultDao().observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedQuestions: StateFlow<Map<String, SavedQuestionEntity>> =
        db.savedQuestionDao().observeAll()
            .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.questionId } }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val aiMessages: StateFlow<List<AiChatMessageEntity>> =
        db.aiChatDao().observeAll()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Live Cloud Firestore AI Question Bank
    val cloudAiQuestions: StateFlow<List<ExamQuestion>> =
        cloudSyncRepo.observeAiGeneratedQuestions(currentUserId)
            .combine(MutableStateFlow(Unit)) { state, _ ->
                when (state) {
                    is CloudStreamState.Success -> state.data.map { it.toExamQuestion() }
                    else -> emptyList()
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _cloudSyncStatus = MutableStateFlow("Cloud Sync Connected")
    val cloudSyncStatus: StateFlow<String> = _cloudSyncStatus.asStateFlow()

    // Live Gemini AI Streaming & Structured MCQ States
    private val _aiStreamState = MutableStateFlow<AiStreamUiState>(AiStreamUiState.Idle)
    val aiStreamState: StateFlow<AiStreamUiState> = _aiStreamState.asStateFlow()

    private val _selectedAiMode = MutableStateFlow(AiServiceMode.TUTOR)
    val selectedAiMode: StateFlow<AiServiceMode> = _selectedAiMode.asStateFlow()

    private val _learnerLevel = MutableStateFlow(LearnerLevel.INTERMEDIATE)
    val learnerLevel: StateFlow<LearnerLevel> = _learnerLevel.asStateFlow()

    private val _pendingAiPrompt = MutableStateFlow<String?>(null)
    val pendingAiPrompt: StateFlow<String?> = _pendingAiPrompt.asStateFlow()

    private val _generatedMcq = MutableStateFlow<ExamQuestion?>(null)
    val generatedMcq: StateFlow<ExamQuestion?> = _generatedMcq.asStateFlow()

    private val _isGeneratingMcq = MutableStateFlow(false)
    val isGeneratingMcq: StateFlow<Boolean> = _isGeneratingMcq.asStateFlow()

    private val _mcqError = MutableStateFlow<String?>(null)
    val mcqError: StateFlow<String?> = _mcqError.asStateFlow()

    val analytics: StateFlow<AnalyticsSnapshot> = combine(
        topicProgress,
        mockAttempts,
        flashcardReviews,
        destResults
    ) { progressMap, attempts, fcReviews, dests ->
        val allTopics = SscSyllabusRepository.allTopics
        val completedCount = allTopics.count { progressMap[it.id]?.completed == true }
        val syllabusPct = if (allTopics.isEmpty()) 0 else ((completedCount * 100f) / allTopics.size).roundToInt()

        val subjectMap = SscSyllabusRepository.subjects.associate { subject ->
            val topicsInSub = subject.chapters.flatMap { it.topics }
            val done = topicsInSub.count { progressMap[it.id]?.completed == true }
            val ratio = if (topicsInSub.isEmpty()) 0f else done.toFloat() / topicsInSub.size
            subject.id to ratio
        }

        val avgAcc = if (attempts.isEmpty()) 0 else attempts.map { it.accuracyPercent }.average().roundToInt()
        val weakSubId = attempts.firstOrNull()?.weakSubjectId
            ?: subjectMap.minByOrNull { it.value }?.key
            ?: "quant"
        val weakSubName = SscSyllabusRepository.findSubject(weakSubId)?.shortTitle?.en ?: "Quant"

        val now = System.currentTimeMillis()
        val topicsDue = progressMap.values.count { it.nextRevisionMillis in 1..now }
        val cardsDue = SscStudyContent.flashcards.count { card ->
            val rev = fcReviews[card.id]
            rev == null || rev.nextReviewMillis <= now
        }
        val masteredCards = fcReviews.values.count { it.knownCount >= 2 && it.intervalDays >= 3 }
        val bestWpm = dests.maxOfOrNull { it.wpm } ?: 0

        AnalyticsSnapshot(
            syllabusCompletionPercent = syllabusPct,
            completedTopicsCount = completedCount,
            totalTopicsCount = allTopics.size,
            averageMockAccuracy = avgAcc,
            totalMocksTaken = attempts.size,
            weakSubjectId = weakSubId,
            weakSubjectName = weakSubName,
            revisionDueCount = topicsDue + cardsDue,
            subjectProgressMap = subjectMap,
            masteredFlashcards = masteredCards,
            bestDestWpm = bestWpm
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AnalyticsSnapshot())

    init {
        seedInitialOfflineData()
        syncProfileFromAndToCloud()
    }

    private fun syncProfileFromAndToCloud() {
        viewModelScope.launch {
            cloudSyncRepo.observeUserProfile(currentUserId).collect { state ->
                when (state) {
                    is CloudStreamState.Success -> {
                        val cloudProfile = state.data
                        if (cloudProfile == null) {
                            val local = preferences.value
                            val res = cloudSyncRepo.upsertUserProfile(
                                uid = currentUserId,
                                displayName = currentUserName.ifBlank { local.studentName },
                                language = local.language,
                                themeMode = local.themeMode,
                                dailyTargetHours = local.dailyTargetHours,
                                studyStreakDays = local.studyStreakDays,
                                totalLearningMinutes = local.totalLearningMinutes
                            )
                            _cloudSyncStatus.value = if (res.isSuccess) "Synced to Cloud Firestore" else "Offline Cache Active"
                        } else {
                            _cloudSyncStatus.value = "Synced • ${cloudProfile.displayName}"
                        }
                    }
                    is CloudStreamState.Error -> {
                        _cloudSyncStatus.value = "Offline Cache Active"
                    }
                    CloudStreamState.Loading -> {
                        _cloudSyncStatus.value = "Syncing Cloud Profile..."
                    }
                }
            }
        }
    }

    private fun pushCurrentProfileToCloud() {
        viewModelScope.launch {
            val p = preferences.value
            val res = cloudSyncRepo.upsertUserProfile(
                uid = currentUserId,
                displayName = p.studentName.ifBlank { currentUserName },
                language = p.language,
                themeMode = p.themeMode,
                dailyTargetHours = p.dailyTargetHours,
                studyStreakDays = p.studyStreakDays,
                totalLearningMinutes = p.totalLearningMinutes
            )
            if (res.isSuccess) {
                _cloudSyncStatus.value = "Cloud Synced"
            }
        }
    }

    private fun seedInitialOfflineData() {
        viewModelScope.launch {
            if (db.studyTaskDao().count() == 0) {
                db.studyTaskDao().insertAll(
                    listOf(
                        StudyTaskEntity(
                            title = "Quant: Divisibility (72, 88, 99) + 15 PYQs",
                            subjectId = "quant",
                            scheduledDay = "Today",
                            startTimeLabel = "07:30 AM",
                            durationMinutes = 60,
                            completed = false
                        ),
                        StudyTaskEntity(
                            title = "English: Subject-Verb Agreement & 10 Daily Vocab",
                            subjectId = "english",
                            scheduledDay = "Today",
                            startTimeLabel = "10:00 AM",
                            durationMinutes = 45,
                            completed = false
                        ),
                        StudyTaskEntity(
                            title = "Polity Revision: Articles 12–51A Flashcards",
                            subjectId = "ga",
                            scheduledDay = "Today",
                            startTimeLabel = "05:30 PM",
                            durationMinutes = 30,
                            completed = false,
                            isRevisionTask = true
                        ),
                        StudyTaskEntity(
                            title = "DEST Typing Lab: 15-Min Accuracy Drill (97%+)",
                            subjectId = "dest",
                            scheduledDay = "Today",
                            startTimeLabel = "08:00 PM",
                            durationMinutes = 15,
                            completed = false
                        )
                    )
                )
            }
            if (db.noteDao().count() == 0) {
                db.noteDao().upsert(
                    NoteEntity(
                        title = "Golden CP / MP Ratio Shortcut",
                        body = "CP / MP = (100 − Discount%) / (100 + Profit%)\nAlways check successive net change: x + y + xy/100.",
                        category = "Formula",
                        tags = "quant, profit-loss, tier1",
                        pinned = true
                    )
                )
                db.noteDao().upsert(
                    NoteEntity(
                        title = "5 Constitutional Writs (Art. 32)",
                        body = "Mnemonic: H-M-P-C-Q\nHabeas Corpus, Mandamus, Prohibition, Certiorari, Quo Warranto.",
                        category = "Revision",
                        tags = "polity, articles, high-yield",
                        pinned = false
                    )
                )
            }
        }
    }

    // --- Preferences + Cloud Sync ---
    fun completeOnboarding(name: String, lang: AppLanguage, dailyHours: Float, theme: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(name, lang, dailyHours, theme)
            cloudSyncRepo.upsertUserProfile(
                uid = currentUserId,
                displayName = name.ifBlank { currentUserName },
                language = lang,
                themeMode = theme,
                dailyTargetHours = dailyHours,
                studyStreakDays = preferences.value.studyStreakDays,
                totalLearningMinutes = preferences.value.totalLearningMinutes
            )
        }
    }

    fun setLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            prefsRepo.setLanguage(lang)
            pushCurrentProfileToCloud()
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefsRepo.setThemeMode(mode)
            pushCurrentProfileToCloud()
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch { prefsRepo.setFontScale(scale) }
    }

    fun setDailyTargetHours(hours: Float) {
        viewModelScope.launch {
            prefsRepo.setDailyTargetHours(hours)
            pushCurrentProfileToCloud()
        }
    }

    fun updateNotificationPrefs(
        daily: Boolean,
        revision: Boolean,
        fact: Boolean,
        vocab: Boolean,
        reminderTime: String,
        quietHours: String
    ) {
        viewModelScope.launch {
            prefsRepo.updateNotificationPrefs(daily, revision, fact, vocab, reminderTime, quietHours)
        }
    }

    // --- Syllabus & Smart Revision (Local + Cloud Sync) ---
    fun toggleTopicCompleted(topicId: String, subjectId: String) {
        viewModelScope.launch {
            val current = db.topicProgressDao().getById(topicId)
            val now = System.currentTimeMillis()
            val newCompleted = !(current?.completed ?: false)
            val nextRev = if (newCompleted) now + 3L * 24 * 60 * 60 * 1000 else current?.nextRevisionMillis ?: 0L
            val updated = (current ?: TopicProgressEntity(topicId = topicId, subjectId = subjectId)).copy(
                completed = newCompleted,
                lastRevisedMillis = now,
                revisionCount = (current?.revisionCount ?: 0) + if (newCompleted) 1 else 0,
                confidenceScore = if (newCompleted) max(75, current?.confidenceScore ?: 75) else 45,
                nextRevisionMillis = nextRev
            )
            db.topicProgressDao().upsert(updated)
            if (newCompleted) {
                prefsRepo.logStudyMinutes(20)
            }
            cloudSyncRepo.syncTopicProgress(
                uid = currentUserId,
                topicId = updated.topicId,
                subjectId = updated.subjectId,
                completed = updated.completed,
                bookmarked = updated.bookmarked,
                revisionCount = updated.revisionCount,
                confidenceScore = updated.confidenceScore,
                nextRevisionMillis = updated.nextRevisionMillis
            )
        }
    }

    fun toggleTopicBookmarked(topicId: String, subjectId: String) {
        viewModelScope.launch {
            val current = db.topicProgressDao().getById(topicId)
            val updated = (current ?: TopicProgressEntity(topicId = topicId, subjectId = subjectId)).copy(
                bookmarked = !(current?.bookmarked ?: false)
            )
            db.topicProgressDao().upsert(updated)
            cloudSyncRepo.syncTopicProgress(
                uid = currentUserId,
                topicId = updated.topicId,
                subjectId = updated.subjectId,
                completed = updated.completed,
                bookmarked = updated.bookmarked,
                revisionCount = updated.revisionCount,
                confidenceScore = updated.confidenceScore,
                nextRevisionMillis = updated.nextRevisionMillis
            )
        }
    }

    fun recordTopicRevision(topicId: String, subjectId: String, highConfidence: Boolean) {
        viewModelScope.launch {
            val current = db.topicProgressDao().getById(topicId)
            val now = System.currentTimeMillis()
            val prevCount = current?.revisionCount ?: 0
            val intervalDays = if (highConfidence) {
                when (prevCount) {
                    0 -> 3
                    1 -> 7
                    else -> 14
                }
            } else {
                1
            }
            val updated = (current ?: TopicProgressEntity(topicId = topicId, subjectId = subjectId)).copy(
                completed = true,
                lastRevisedMillis = now,
                revisionCount = prevCount + 1,
                confidenceScore = if (highConfidence) 90 else 45,
                nextRevisionMillis = now + intervalDays * 24L * 60 * 60 * 1000
            )
            db.topicProgressDao().upsert(updated)
            prefsRepo.logStudyMinutes(10)
            cloudSyncRepo.syncTopicProgress(
                uid = currentUserId,
                topicId = updated.topicId,
                subjectId = updated.subjectId,
                completed = updated.completed,
                bookmarked = updated.bookmarked,
                revisionCount = updated.revisionCount,
                confidenceScore = updated.confidenceScore,
                nextRevisionMillis = updated.nextRevisionMillis
            )
        }
    }

    // --- Mock Test Persistence (Local + Cloud Sync) ---
    fun saveMockAttempt(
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
    ) {
        viewModelScope.launch {
            val attempted = correctCount + incorrectCount
            val accuracy = if (attempted == 0) 0.0 else (correctCount * 100.0) / attempted
            db.mockTestAttemptDao().insert(
                MockTestAttemptEntity(
                    templateId = templateId,
                    title = title,
                    tier = tier,
                    timestampMillis = System.currentTimeMillis(),
                    totalQuestions = totalQuestions,
                    correctCount = correctCount,
                    incorrectCount = incorrectCount,
                    unattemptedCount = unattemptedCount,
                    score = score,
                    maxScore = maxScore,
                    accuracyPercent = accuracy,
                    durationSeconds = durationSeconds,
                    weakSubjectId = weakSubjectId
                )
            )
            prefsRepo.logStudyMinutes(max(5, durationSeconds / 60))
            cloudSyncRepo.syncMockAttempt(
                uid = currentUserId,
                templateId = templateId,
                title = title,
                tier = tier,
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                incorrectCount = incorrectCount,
                unattemptedCount = unattemptedCount,
                score = score,
                maxScore = maxScore,
                accuracyPercent = accuracy,
                durationSeconds = durationSeconds,
                weakSubjectId = weakSubjectId
            )
        }
    }

    // --- Saved Questions / Mistake Notebook ---
    fun toggleSavedQuestion(questionId: String, note: String = "") {
        viewModelScope.launch {
            val exists = savedQuestions.value.containsKey(questionId)
            if (exists) {
                db.savedQuestionDao().delete(questionId)
            } else {
                db.savedQuestionDao().upsert(
                    SavedQuestionEntity(questionId = questionId, mistakeNote = note)
                )
            }
        }
    }

    // --- Flashcards SM-2 Spaced Repetition ---
    fun recordFlashcardResponse(cardId: String, known: Boolean) {
        viewModelScope.launch {
            val existing = db.flashcardReviewDao().getById(cardId) ?: FlashcardReviewEntity(cardId = cardId)
            val newEase = if (known) (existing.easeFactor + 0.1).coerceAtMost(3.0) else (existing.easeFactor - 0.2).coerceAtLeast(1.3)
            val newInterval = if (known) {
                if (existing.knownCount == 0) 2 else (existing.intervalDays * newEase).roundToInt().coerceAtLeast(3)
            } else {
                1
            }
            val nextMillis = System.currentTimeMillis() + newInterval * 24L * 60 * 60 * 1000
            db.flashcardReviewDao().upsert(
                existing.copy(
                    knownCount = existing.knownCount + if (known) 1 else 0,
                    unknownCount = existing.unknownCount + if (!known) 1 else 0,
                    intervalDays = newInterval,
                    easeFactor = newEase,
                    nextReviewMillis = nextMillis
                )
            )
        }
    }

    fun toggleFlashcardBookmark(cardId: String) {
        viewModelScope.launch {
            val existing = db.flashcardReviewDao().getById(cardId) ?: FlashcardReviewEntity(cardId = cardId)
            db.flashcardReviewDao().upsert(existing.copy(bookmarked = !existing.bookmarked))
        }
    }

    // --- Study Planner ---
    fun addStudyTask(title: String, subjectId: String, day: String, timeLabel: String, minutes: Int, isRevision: Boolean = false) {
        if (title.isBlank()) return
        viewModelScope.launch {
            db.studyTaskDao().insert(
                StudyTaskEntity(
                    title = title.trim(),
                    subjectId = subjectId,
                    scheduledDay = day,
                    startTimeLabel = timeLabel,
                    durationMinutes = minutes.coerceIn(10, 240),
                    isRevisionTask = isRevision
                )
            )
        }
    }

    fun toggleTaskCompleted(id: Long, currentCompleted: Boolean) {
        viewModelScope.launch {
            db.studyTaskDao().setCompleted(id, !currentCompleted)
            if (!currentCompleted) {
                prefsRepo.logStudyMinutes(25)
                pushCurrentProfileToCloud()
            }
        }
    }

    fun rescheduleTask(id: Long, newDay: String) {
        viewModelScope.launch { db.studyTaskDao().reschedule(id, newDay) }
    }

    fun deleteStudyTask(id: Long) {
        viewModelScope.launch { db.studyTaskDao().deleteById(id) }
    }

    fun generateSmartStudyPlan() {
        viewModelScope.launch {
            val weakId = analytics.value.weakSubjectId
            val weakName = SscSyllabusRepository.findSubject(weakId)?.shortTitle?.en ?: "Quant"
            val targetMins = (preferences.value.dailyTargetHours * 60).roundToInt()
            val weakBlock = (targetMins * 0.40f).roundToInt().coerceAtLeast(45)
            val engBlock = (targetMins * 0.30f).roundToInt().coerceAtLeast(30)
            val revBlock = (targetMins * 0.20f).roundToInt().coerceAtLeast(25)

            db.studyTaskDao().insertAll(
                listOf(
                    StudyTaskEntity(
                        title = "Priority Focus ($weakName): Concept + 20 PYQs",
                        subjectId = weakId,
                        scheduledDay = "Today",
                        startTimeLabel = "06:30 AM",
                        durationMinutes = weakBlock
                    ),
                    StudyTaskEntity(
                        title = "Tier II English Rank Booster: Cloze + Vocab",
                        subjectId = "english",
                        scheduledDay = "Tomorrow",
                        startTimeLabel = "09:30 AM",
                        durationMinutes = engBlock
                    ),
                    StudyTaskEntity(
                        title = "Spaced Repetition: Due Topics & Flashcards",
                        subjectId = "ga",
                        scheduledDay = "Tomorrow",
                        startTimeLabel = "06:00 PM",
                        durationMinutes = revBlock,
                        isRevisionTask = true
                    ),
                    StudyTaskEntity(
                        title = "Full Timed Mock Test + Mistake Review",
                        subjectId = "reasoning",
                        scheduledDay = "Weekend",
                        startTimeLabel = "10:00 AM",
                        durationMinutes = 60
                    )
                )
            )
        }
    }

    // --- Personal Notebook (Local + Cloud Sync) ---
    fun saveNote(id: Long = 0L, title: String, body: String, category: String, tags: String, pinned: Boolean = false) {
        if (title.isBlank() && body.isBlank()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            db.noteDao().upsert(
                NoteEntity(
                    id = id,
                    title = title.trim().ifEmpty { "Untitled Note" },
                    body = body.trim(),
                    category = category,
                    tags = tags.trim(),
                    pinned = pinned,
                    updatedAtMillis = now
                )
            )
            val noteKey = if (id > 0L) "note_$id" else "note_$now"
            cloudSyncRepo.syncStudyNote(
                uid = currentUserId,
                noteKey = noteKey,
                title = title,
                body = body,
                category = category,
                tags = tags,
                pinned = pinned
            )
        }
    }

    fun deleteNote(id: Long) {
        viewModelScope.launch {
            db.noteDao().deleteById(id)
            cloudSyncRepo.deleteCloudNote(currentUserId, "note_$id")
        }
    }

    // --- DEST Typing History ---
    fun saveDestResult(
        passageTitle: String,
        wpm: Int,
        accuracyPercent: Double,
        keystrokes: Int,
        errorCount: Int,
        durationSeconds: Int
    ) {
        viewModelScope.launch {
            db.destResultDao().insert(
                DestResultEntity(
                    passageTitle = passageTitle,
                    wpm = wpm,
                    accuracyPercent = accuracyPercent,
                    keystrokes = keystrokes,
                    errorCount = errorCount,
                    durationSeconds = durationSeconds
                )
            )
            prefsRepo.logStudyMinutes(max(3, durationSeconds / 60))
        }
    }

    // --- Live Gemini AI Ecosystem ---
    fun setAiMode(mode: AiServiceMode) {
        _selectedAiMode.value = mode
    }

    fun setLearnerLevel(level: LearnerLevel) {
        _learnerLevel.value = level
    }

    fun queueAiPrompt(prompt: String, mode: AiServiceMode = AiServiceMode.TUTOR) {
        _selectedAiMode.value = mode
        _pendingAiPrompt.value = prompt
    }

    fun consumePendingAiPrompt(): String? {
        val value = _pendingAiPrompt.value
        _pendingAiPrompt.value = null
        return value
    }

    fun sendAiQuery(query: String, attachedImage: Bitmap? = null) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        if (_aiStreamState.value is AiStreamUiState.Loading || _aiStreamState.value is AiStreamUiState.Streaming) return

        val mode = _selectedAiMode.value
        val lang = preferences.value.language
        val level = _learnerLevel.value
        val weak = analytics.value.weakSubjectName
        val recentHistory = aiMessages.value.takeLast(4).map { it.role to it.messageText }

        viewModelScope.launch {
            _aiStreamState.value = AiStreamUiState.Loading
            try {
                db.aiChatDao().insert(
                    AiChatMessageEntity(
                        serviceMode = mode.name,
                        role = "user",
                        messageText = if (attachedImage != null) "[Image Attached] $trimmed" else trimmed,
                        sourcesCsv = "",
                        languageCode = lang.code
                    )
                )

                val response = aiRepository.askStreaming(
                    query = trimmed,
                    mode = mode,
                    language = lang,
                    level = level,
                    weakSubjectContext = weak,
                    conversationContext = recentHistory,
                    attachedImage = attachedImage,
                    onChunk = { partialText ->
                        _aiStreamState.value = AiStreamUiState.Streaming(partialText)
                    }
                )

                db.aiChatDao().insert(
                    AiChatMessageEntity(
                        serviceMode = mode.name,
                        role = "assistant",
                        messageText = response.answerText,
                        sourcesCsv = response.citations.joinToString("||") { "${it.title} (${it.sourceTag})" },
                        languageCode = lang.code
                    )
                )
                _aiStreamState.value = AiStreamUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Gemini AI request timed out", e)
                _aiStreamState.value = AiStreamUiState.Error(
                    "Gemini AI timed out after primary and fallback attempts. Please retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Gemini AI request failed", e)
                _aiStreamState.value = AiStreamUiState.Error(
                    e.localizedMessage ?: "Unable to reach Gemini AI. Check network or App Check status."
                )
            }
        }
    }

    fun generateStructuredMcq(subjectId: String, topicTitle: String, difficulty: Difficulty) {
        if (_isGeneratingMcq.value) return
        val lang = preferences.value.language
        viewModelScope.launch {
            _isGeneratingMcq.value = true
            _mcqError.value = null
            try {
                val question = aiRepository.generateStructuredMcq(
                    subjectId = subjectId,
                    topicTitle = topicTitle,
                    difficulty = difficulty,
                    language = lang
                )
                _generatedMcq.value = question
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "Structured MCQ generation timed out", e)
                _mcqError.value = "Question generation timed out. Please try again."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VM_TAG, "Structured MCQ generation failed", e)
                _mcqError.value = e.localizedMessage ?: "Failed to generate structured MCQ."
            } finally {
                _isGeneratingMcq.value = false
            }
        }
    }

    fun saveGeneratedMcqToCloud(question: ExamQuestion) {
        viewModelScope.launch {
            cloudSyncRepo.saveAiGeneratedQuestion(currentUserId, question)
        }
    }

    fun submitAiFeedback(serviceMode: String, queryText: String, helpful: Boolean) {
        viewModelScope.launch {
            cloudSyncRepo.submitAiFeedback(
                uid = currentUserId,
                serviceMode = serviceMode,
                queryText = queryText,
                helpful = helpful
            )
        }
    }

    fun clearAiChat() {
        viewModelScope.launch {
            db.aiChatDao().clearAll()
            _aiStreamState.value = AiStreamUiState.Idle
        }
    }

    suspend fun deleteCloudAccountData(): Result<Unit> {
        return cloudSyncRepo.deleteUserCloudProfile(currentUserId)
    }
}
