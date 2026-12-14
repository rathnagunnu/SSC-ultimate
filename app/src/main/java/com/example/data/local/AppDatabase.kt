package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TopicProgressEntity::class,
        MockTestAttemptEntity::class,
        FlashcardReviewEntity::class,
        StudyTaskEntity::class,
        NoteEntity::class,
        DestResultEntity::class,
        SavedQuestionEntity::class,
        AiChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun topicProgressDao(): TopicProgressDao
    abstract fun mockTestAttemptDao(): MockTestAttemptDao
    abstract fun flashcardReviewDao(): FlashcardReviewDao
    abstract fun studyTaskDao(): StudyTaskDao
    abstract fun noteDao(): NoteDao
    abstract fun destResultDao(): DestResultDao
    abstract fun savedQuestionDao(): SavedQuestionDao
    abstract fun aiChatDao(): AiChatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ssc_cgl_ultimate_offline.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
