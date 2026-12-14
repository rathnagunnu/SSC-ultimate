package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topic_progress")
data class TopicProgressEntity(
    @PrimaryKey val topicId: String,
    val subjectId: String,
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    val lastRevisedMillis: Long = 0L,
    val revisionCount: Int = 0,
    val confidenceScore: Int = 50,
    val nextRevisionMillis: Long = 0L
)

@Entity(tableName = "mock_test_attempts")
data class MockTestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val templateId: String,
    val title: String,
    val tier: String,
    val timestampMillis: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val score: Double,
    val maxScore: Double,
    val accuracyPercent: Double,
    val durationSeconds: Int,
    val weakSubjectId: String
)

@Entity(tableName = "flashcard_reviews")
data class FlashcardReviewEntity(
    @PrimaryKey val cardId: String,
    val knownCount: Int = 0,
    val unknownCount: Int = 0,
    val intervalDays: Int = 1,
    val easeFactor: Double = 2.5,
    val nextReviewMillis: Long = 0L,
    val bookmarked: Boolean = false
)

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectId: String,
    val scheduledDay: String,
    val startTimeLabel: String,
    val durationMinutes: Int,
    val completed: Boolean = false,
    val isRevisionTask: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "personal_notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String,
    val tags: String,
    val pinned: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "dest_results")
data class DestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val passageTitle: String,
    val wpm: Int,
    val accuracyPercent: Double,
    val keystrokes: Int,
    val errorCount: Int,
    val durationSeconds: Int,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_questions")
data class SavedQuestionEntity(
    @PrimaryKey val questionId: String,
    val mistakeNote: String = "",
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_chat_messages")
data class AiChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceMode: String,
    val role: String,
    val messageText: String,
    val sourcesCsv: String,
    val languageCode: String,
    val timestampMillis: Long = System.currentTimeMillis()
)
