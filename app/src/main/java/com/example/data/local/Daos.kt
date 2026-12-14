package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicProgressDao {
    @Query("SELECT * FROM topic_progress")
    fun observeAll(): Flow<List<TopicProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: TopicProgressEntity)

    @Query("SELECT * FROM topic_progress WHERE topicId = :topicId LIMIT 1")
    suspend fun getById(topicId: String): TopicProgressEntity?
}

@Dao
interface MockTestAttemptDao {
    @Query("SELECT * FROM mock_test_attempts ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<MockTestAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: MockTestAttemptEntity): Long
}

@Dao
interface FlashcardReviewDao {
    @Query("SELECT * FROM flashcard_reviews")
    fun observeAll(): Flow<List<FlashcardReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(review: FlashcardReviewEntity)

    @Query("SELECT * FROM flashcard_reviews WHERE cardId = :cardId LIMIT 1")
    suspend fun getById(cardId: String): FlashcardReviewEntity?
}

@Dao
interface StudyTaskDao {
    @Query("SELECT * FROM study_tasks ORDER BY completed ASC, id ASC")
    fun observeAll(): Flow<List<StudyTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: StudyTaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(tasks: List<StudyTaskEntity>)

    @Query("UPDATE study_tasks SET completed = :completed WHERE id = :id")
    suspend fun setCompleted(id: Long, completed: Boolean)

    @Query("UPDATE study_tasks SET scheduledDay = :newDay WHERE id = :id")
    suspend fun reschedule(id: Long, newDay: String)

    @Query("DELETE FROM study_tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM study_tasks")
    suspend fun count(): Int
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM personal_notes ORDER BY pinned DESC, updatedAtMillis DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity)

    @Query("DELETE FROM personal_notes WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM personal_notes")
    suspend fun count(): Int
}

@Dao
interface DestResultDao {
    @Query("SELECT * FROM dest_results ORDER BY timestampMillis DESC")
    fun observeAll(): Flow<List<DestResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: DestResultEntity)
}

@Dao
interface SavedQuestionDao {
    @Query("SELECT * FROM saved_questions ORDER BY savedAtMillis DESC")
    fun observeAll(): Flow<List<SavedQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SavedQuestionEntity)

    @Query("DELETE FROM saved_questions WHERE questionId = :questionId")
    suspend fun delete(questionId: String)
}

@Dao
interface AiChatDao {
    @Query("SELECT * FROM ai_chat_messages ORDER BY timestampMillis ASC")
    fun observeAll(): Flow<List<AiChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_messages")
    suspend fun clearAll()
}
