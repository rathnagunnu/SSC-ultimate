package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.model.AppLanguage
import com.example.data.model.Difficulty
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamTier
import com.example.data.model.LocalizedText
import com.example.data.model.QuestionFormat
import com.example.data.model.ThemeMode
import com.example.data.model.VerificationStatus
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

@Keep
@IgnoreExtraProperties
data class UserProfileCloud(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Aspirant",
    val languageCode: String = "en",
    val themeMode: String = "system",
    val dailyTargetHours: Double = 4.0,
    val studyStreakDays: Int = 1,
    val totalLearningMinutes: Int = 0,
    val role: String = "aspirant",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TopicProgressCloud(
    @DocumentId val id: String = "",
    val topicId: String = "",
    val subjectId: String = "",
    val completed: Boolean = false,
    val bookmarked: Boolean = false,
    val revisionCount: Int = 0,
    val confidenceScore: Int = 0,
    val nextRevisionMillis: Long = 0L,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MockAttemptCloud(
    @DocumentId val id: String = "",
    val templateId: String = "",
    val title: String = "",
    val tier: String = "",
    val totalQuestions: Int = 0,
    val correctCount: Int = 0,
    val incorrectCount: Int = 0,
    val unattemptedCount: Int = 0,
    val score: Double = 0.0,
    val maxScore: Double = 0.0,
    val accuracyPercent: Double = 0.0,
    val durationSeconds: Int = 0,
    val weakSubjectId: String = "quant",
    val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyNoteCloud(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "Personal",
    val tags: String = "",
    val pinned: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiGeneratedQuestionCloud(
    @DocumentId val id: String = "",
    val subjectId: String = "",
    val topicTitle: String = "",
    val difficulty: String = "MODERATE",
    val promptText: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val explanation: String = "",
    val aiLabeled: Boolean = true,
    val createdAt: Timestamp? = null
) {
    fun toExamQuestion(): ExamQuestion {
        val diff = Difficulty.entries.firstOrNull { it.name.equals(difficulty, ignoreCase = true) }
            ?: Difficulty.MODERATE
        val safeOptions = if (options.size == 4) {
            options.map { LocalizedText(it) }
        } else {
            listOf("Option A", "Option B", "Option C", "Option D").map { LocalizedText(it) }
        }
        return ExamQuestion(
            id = "ai_${id.ifBlank { UUID.randomUUID().toString().take(8) }}",
            subjectId = subjectId,
            chapterName = topicTitle,
            topicId = "ai_generated",
            tier = ExamTier.BOTH,
            difficulty = diff,
            format = QuestionFormat.MCQ,
            subtopicName = topicTitle,
            prompt = LocalizedText(promptText),
            options = safeOptions,
            correctIndex = correctIndex.coerceIn(0, 3),
            explanation = LocalizedText(explanation),
            whyOthersWrong = LocalizedText("Compare each distractor against the step-by-step rule above and eliminate options that violate boundary conditions."),
            formulaOrRule = LocalizedText("AI-Generated Practice Concept • $topicTitle"),
            shortcutTip = LocalizedText("Verify with boundary values or elimination before locking the answer."),
            isPyq = false,
            examYear = null,
            shift = null,
            source = "Gemini AI Practice Generator (Not Official PYQ)",
            verificationStatus = VerificationStatus.AI_GENERATED
        )
    }
}

sealed interface CloudStreamState<out T> {
    data object Loading : CloudStreamState<Nothing>
    data class Success<T>(val data: T) : CloudStreamState<T>
    data class Error(val message: String) : CloudStreamState<Nothing>
}

/**
 * Cloud Firestore sync layer targeting the provisioned named Enterprise Firestore database.
 * Strictly obeys firestore.rules validation schemas, never writes "id" into payloads,
 * and always uses FieldValue.serverTimestamp() + ServerTimestampBehavior.ESTIMATE.
 */
class CloudSyncRepository(
    databaseId: String
) {
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(databaseId)

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(uid: String): Flow<CloudStreamState<UserProfileCloud?>> =
        userDoc(uid)
            .snapshots()
            .map<DocumentSnapshot, CloudStreamState<UserProfileCloud?>> { snap ->
                val model = if (snap.exists()) {
                    snap.toObject(UserProfileCloud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
                CloudStreamState.Success(model)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.GET, "users/$uid")
                emit(CloudStreamState.Error(e.localizedMessage ?: "Cloud sync unavailable"))
            }

    fun observeAiGeneratedQuestions(uid: String): Flow<CloudStreamState<List<AiGeneratedQuestionCloud>>> =
        userDoc(uid)
            .collection("aiGeneratedQuestions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(40)
            .snapshots()
            .map<_, CloudStreamState<List<AiGeneratedQuestionCloud>>> { qs ->
                val list = qs.documents.mapNotNull { doc ->
                    doc.toObject(AiGeneratedQuestionCloud::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                CloudStreamState.Success(list)
            }
            .catch { e ->
                if (e is CancellationException) throw e
                handleFirestoreError(e, OperationType.LIST, "users/$uid/aiGeneratedQuestions")
                emit(CloudStreamState.Error(e.localizedMessage ?: "Could not load AI practice bank"))
            }

    suspend fun upsertUserProfile(
        uid: String,
        displayName: String,
        language: AppLanguage,
        themeMode: ThemeMode,
        dailyTargetHours: Float,
        studyStreakDays: Int,
        totalLearningMinutes: Int
    ): Result<Unit> {
        val path = "users/$uid"
        return try {
            val docRef = userDoc(uid)
            val snap = docRef.get().await()
            val safeName = displayName.trim().ifEmpty { "Aspirant" }.take(60)
            val safeHours = dailyTargetHours.toDouble().coerceIn(1.0, 12.0)
            val safeStreak = studyStreakDays.coerceIn(0, 3650)
            val safeMinutes = totalLearningMinutes.coerceIn(0, 10_000_000)

            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "languageCode" to language.code,
                    "themeMode" to themeMode.key,
                    "dailyTargetHours" to safeHours,
                    "studyStreakDays" to safeStreak,
                    "totalLearningMinutes" to safeMinutes,
                    "role" to "aspirant",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "displayName" to safeName,
                    "languageCode" to language.code,
                    "themeMode" to themeMode.key,
                    "dailyTargetHours" to safeHours,
                    "studyStreakDays" to safeStreak,
                    "totalLearningMinutes" to safeMinutes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncTopicProgress(
        uid: String,
        topicId: String,
        subjectId: String,
        completed: Boolean,
        bookmarked: Boolean,
        revisionCount: Int,
        confidenceScore: Int,
        nextRevisionMillis: Long
    ): Result<Unit> {
        val safeTopicId = sanitizeDocId(topicId)
        val path = "users/$uid/topicProgress/$safeTopicId"
        return try {
            val docRef = userDoc(uid).collection("topicProgress").document(safeTopicId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "topicId" to safeTopicId,
                    "subjectId" to subjectId.take(40),
                    "completed" to completed,
                    "bookmarked" to bookmarked,
                    "revisionCount" to revisionCount.coerceIn(0, 10000),
                    "confidenceScore" to confidenceScore.coerceIn(0, 100),
                    "nextRevisionMillis" to nextRevisionMillis.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "completed" to completed,
                    "bookmarked" to bookmarked,
                    "revisionCount" to revisionCount.coerceIn(0, 10000),
                    "confidenceScore" to confidenceScore.coerceIn(0, 100),
                    "nextRevisionMillis" to nextRevisionMillis.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncMockAttempt(
        uid: String,
        templateId: String,
        title: String,
        tier: String,
        totalQuestions: Int,
        correctCount: Int,
        incorrectCount: Int,
        unattemptedCount: Int,
        score: Double,
        maxScore: Double,
        accuracyPercent: Double,
        durationSeconds: Int,
        weakSubjectId: String
    ): Result<Unit> {
        val attemptId = "att_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "users/$uid/mockAttempts/$attemptId"
        return try {
            val payload = mapOf(
                "templateId" to templateId.take(80).ifBlank { "custom_test" },
                "title" to title.take(140).ifBlank { "SSC Mock Test" },
                "tier" to tier.take(40).ifBlank { "Tier I" },
                "totalQuestions" to totalQuestions.coerceIn(1, 500),
                "correctCount" to correctCount.coerceIn(0, 500),
                "incorrectCount" to incorrectCount.coerceIn(0, 500),
                "unattemptedCount" to unattemptedCount.coerceIn(0, 500),
                "score" to score.coerceIn(-500.0, 1500.0),
                "maxScore" to maxScore.coerceIn(1.0, 1500.0),
                "accuracyPercent" to accuracyPercent.coerceIn(0.0, 100.0),
                "durationSeconds" to durationSeconds.coerceIn(0, 86400),
                "weakSubjectId" to weakSubjectId.take(40).ifBlank { "quant" },
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("mockAttempts").document(attemptId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncStudyNote(
        uid: String,
        noteKey: String,
        title: String,
        body: String,
        category: String,
        tags: String,
        pinned: Boolean
    ): Result<Unit> {
        val safeNoteId = sanitizeDocId(noteKey)
        val path = "users/$uid/notes/$safeNoteId"
        val validCategory = if (category in listOf("Personal", "Formula", "Mistake", "Revision")) category else "Personal"
        return try {
            val docRef = userDoc(uid).collection("notes").document(safeNoteId)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "title" to title.trim().ifEmpty { "Untitled Note" }.take(140),
                    "body" to body.trim().take(5000),
                    "category" to validCategory,
                    "tags" to tags.trim().take(200),
                    "pinned" to pinned,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "title" to title.trim().ifEmpty { "Untitled Note" }.take(140),
                    "body" to body.trim().take(5000),
                    "category" to validCategory,
                    "tags" to tags.trim().take(200),
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudNote(uid: String, noteKey: String): Result<Unit> {
        val safeNoteId = sanitizeDocId(noteKey)
        val path = "users/$uid/notes/$safeNoteId"
        return try {
            userDoc(uid).collection("notes").document(safeNoteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun submitAiFeedback(
        uid: String,
        serviceMode: String,
        queryText: String,
        helpful: Boolean,
        comment: String = ""
    ): Result<Unit> {
        val feedbackId = "fb_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "users/$uid/aiFeedback/$feedbackId"
        return try {
            val payload = mapOf(
                "serviceMode" to serviceMode.take(40).ifBlank { "TUTOR" },
                "queryText" to queryText.trim().ifEmpty { "AI Response" }.take(1000),
                "rating" to if (helpful) "helpful" else "inaccurate",
                "comment" to comment.trim().take(500),
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("aiFeedback").document(feedbackId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAiGeneratedQuestion(
        uid: String,
        question: ExamQuestion
    ): Result<Unit> {
        val qId = "aiq_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}"
        val path = "users/$uid/aiGeneratedQuestions/$qId"
        val opts = question.options.map { it.en.trim().ifEmpty { "Option" } }
        val fourOpts = if (opts.size == 4) opts else listOf("Option A", "Option B", "Option C", "Option D")
        return try {
            val payload = mapOf(
                "subjectId" to question.subjectId.take(40).ifBlank { "quant" },
                "topicTitle" to question.chapterName.take(140).ifBlank { "General Practice" },
                "difficulty" to question.difficulty.name.take(30),
                "promptText" to question.prompt.en.trim().ifEmpty { "Practice question" }.take(1500),
                "options" to fourOpts,
                "correctIndex" to question.correctIndex.coerceIn(0, 3),
                "explanation" to question.explanation.en.trim().ifEmpty { "Step-by-step explanation." }.take(2000),
                "aiLabeled" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )
            userDoc(uid).collection("aiGeneratedQuestions").document(qId).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteUserCloudProfile(uid: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            val subcollections = listOf("topicProgress", "mockAttempts", "notes", "aiFeedback", "aiGeneratedQuestions")
            for (sub in subcollections) {
                val snap = userDoc(uid).collection(sub).limit(100).get().await()
                if (!snap.isEmpty) {
                    val batch = db.batch()
                    snap.documents.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            userDoc(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "doc_1" }.take(100)
}
