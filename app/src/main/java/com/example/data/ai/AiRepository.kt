package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.content.SscQuestionBank
import com.example.data.content.SscSyllabusRepository
import com.example.data.model.AiServiceMode
import com.example.data.model.AppLanguage
import com.example.data.model.Difficulty
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamTier
import com.example.data.model.LearnerLevel
import com.example.data.model.LocalizedText
import com.example.data.model.QuestionFormat
import com.example.data.model.VerificationStatus
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val AI_TAG = "FirebaseAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class RagCitation(
    val title: String,
    val sourceTag: String,
    val snippet: String
)

data class AiTutorResponse(
    val answerText: String,
    val citations: List<RagCitation>,
    val isFromCache: Boolean = false
)

sealed interface AiStreamUiState {
    data object Idle : AiStreamUiState
    data object Loading : AiStreamUiState
    data class Streaming(val text: String) : AiStreamUiState
    data class Success(val text: String) : AiStreamUiState
    data class Error(val message: String) : AiStreamUiState
}

/**
 * Provider-independent AI abstraction layer backed by Firebase AI Logic (Gemini).
 */
interface AiRepository {
    val isLiveCloudAiEnabled: Boolean

    suspend fun askStreaming(
        query: String,
        mode: AiServiceMode,
        language: AppLanguage,
        level: LearnerLevel = LearnerLevel.INTERMEDIATE,
        weakSubjectContext: String? = null,
        conversationContext: List<Pair<String, String>> = emptyList(),
        attachedImage: Bitmap? = null,
        onChunk: (String) -> Unit
    ): AiTutorResponse

    suspend fun generateStructuredMcq(
        subjectId: String,
        topicTitle: String,
        difficulty: Difficulty,
        language: AppLanguage
    ): ExamQuestion
}

/**
 * Local Retrieval-Augmented Generation (RAG) retriever over verified
 * SSC CGL syllabus lessons and verified PYQ explanations.
 */
object LocalRagRetriever {
    fun retrieve(query: String, language: AppLanguage, maxResults: Int = 3): List<RagCitation> {
        val tokens = query.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 }
            .toSet()

        val scored = mutableListOf<Pair<Int, RagCitation>>()

        for (topic in SscSyllabusRepository.allTopics) {
            val haystack = buildString {
                append(topic.title.en).append(' ')
                append(topic.detailedExplanation.en).append(' ')
                append(topic.formulaeAndRules.joinToString(" ") { it.en }).append(' ')
                append(topic.shortcutsAndTricks.joinToString(" ") { it.en })
            }.lowercase()
            val score = tokens.count { haystack.contains(it) }
            if (score > 0) {
                scored += score to RagCitation(
                    title = topic.title.get(language),
                    sourceTag = "Verified Syllabus • ${topic.syllabusVersionTag}",
                    snippet = topic.simpleExplanation.get(language)
                )
            }
        }

        for (q in SscQuestionBank.questions) {
            val haystack = "${q.chapterName} ${q.prompt.en} ${q.explanation.en}".lowercase()
            val score = tokens.count { haystack.contains(it) }
            if (score > 0) {
                val badge = if (q.isPyq) {
                    "Verified PYQ (${q.examYear ?: "Official"})"
                } else {
                    "Curated Practice Explanation"
                }
                scored += score to RagCitation(
                    title = "${q.chapterName}: ${q.prompt.get(language).take(68)}...",
                    sourceTag = badge,
                    snippet = q.explanation.get(language)
                )
            }
        }

        return scored.sortedByDescending { it.first }
            .map { it.second }
            .distinctBy { it.title }
            .take(maxResults)
    }
}

/**
 * Production Firebase AI Logic implementation using:
 * - Primary model: gemini-4-hydrogen (ThinkingLevel.LOW)
 * - Fallback model: gemini-3.5-flash-lite (ThinkingLevel.MINIMAL)
 * - Split timeouts (25s primary / 35s fallback) with transient-only failover
 * - Structured JSON Schema.obj(...) for AI MCQ generation
 * - Multimodal image+text Vision input for photo math/reasoning solving
 * - Local RAG grounding & in-memory response cache
 */
class FirebaseAiRepository : AiRepository {
    override val isLiveCloudAiEnabled: Boolean = true

    private val responseCache = object : LinkedHashMap<String, AiTutorResponse>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AiTutorResponse>?): Boolean =
            size > 30
    }

    private val systemPrompt = content {
        text(
            """
            You are SSC CGL Ultimate AI Tutor — an expert, encouraging Indian competitive exam mentor for SSC CGL Tier I & Tier II (Quant, Reasoning, English, General Awareness, Computer Knowledge, Statistics, Finance & Economics, and DEST).
            STRICT RULES:
            1. Always answer in the exact language requested (English, Telugu, or Hindi).
            2. Ground your explanations in standard SSC CGL concepts and any verified RAG context provided.
            3. NEVER fabricate official SSC notifications, exam dates, cutoff numbers, or claim a newly generated question is an official Previous Year Question (PYQ).
            4. Structure math & reasoning solutions cleanly with: (a) Concept / Formula, (b) Step-by-Step Solution, (c) Exam Shortcut (<30s trick), and (d) Common Negative-Marking Trap to avoid.
            5. Keep formatting crisp and readable on mobile screens without noisy markdown clutter.
            """.trimIndent()
        )
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                temperature = 0.4f
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createGeneralModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGeneralModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val mcqSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "promptText" to Schema.string("Complete SSC CGL style exam question stem in the requested language"),
                "optionA" to Schema.string("Option A text"),
                "optionB" to Schema.string("Option B text"),
                "optionC" to Schema.string("Option C text"),
                "optionD" to Schema.string("Option D text"),
                "correctIndex" to Schema.integer("0 for A, 1 for B, 2 for C, 3 for D"),
                "stepByStepExplanation" to Schema.string("Detailed step-by-step solution"),
                "whyOthersWrong" to Schema.string("Brief explanation of why the three distractors are incorrect"),
                "formulaOrRule" to Schema.string("Core formula or grammar/concept rule used"),
                "shortcutTip" to Schema.string("Under-30-second SSC exam shortcut")
            )
        )
    }

    private fun createStructuredMcqModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = mcqSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryMcqModel by lazy {
        createStructuredMcqModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackMcqModel by lazy {
        createStructuredMcqModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(AI_TAG, "Primary Gemini model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    override suspend fun askStreaming(
        query: String,
        mode: AiServiceMode,
        language: AppLanguage,
        level: LearnerLevel,
        weakSubjectContext: String?,
        conversationContext: List<Pair<String, String>>,
        attachedImage: Bitmap?,
        onChunk: (String) -> Unit
    ): AiTutorResponse {
        val cacheKey = if (attachedImage == null && conversationContext.isEmpty()) {
            "${mode.name}|${language.code}|${level.name}|${query.trim().lowercase()}"
        } else {
            null
        }
        if (cacheKey != null) {
            responseCache[cacheKey]?.let { cached ->
                onChunk(cached.answerText)
                return cached.copy(isFromCache = true)
            }
        }

        val citations = LocalRagRetriever.retrieve(query, language)
        val promptString = buildString {
            appendLine("Target Language: ${language.nativeName} (${language.name})")
            appendLine("Active AI Tool Mode: ${mode.label.en} (${mode.description.en})")
            appendLine("Learner Level: ${level.label.en}")
            if (!weakSubjectContext.isNullOrBlank()) {
                appendLine("Student's Current Weak Subject: $weakSubjectContext")
            }
            if (citations.isNotEmpty()) {
                appendLine("\nVerified SSC CGL Syllabus / PYQ Context (RAG):")
                citations.forEachIndexed { idx, c ->
                    appendLine("${idx + 1}. ${c.title} [${c.sourceTag}]: ${c.snippet}")
                }
            }
            if (conversationContext.isNotEmpty()) {
                appendLine("\nRecent Conversation Context:")
                conversationContext.takeLast(4).forEach { (role, text) ->
                    appendLine("$role: ${text.take(320)}")
                }
            }
            appendLine("\nStudent Query:")
            appendLine(query)
            if (attachedImage != null) {
                appendLine("\nAn image of the question/problem is attached. Read the problem accurately from the image first, then solve it step-by-step with formula and shortcut.")
            }
        }

        val safeBitmap = attachedImage?.let { downscaleForGemini(it) }
        val requestContent = content {
            if (safeBitmap != null) {
                image(safeBitmap)
            }
            text(promptString)
        }

        val fullText = runWithFallback(primaryModel, fallbackModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                    onChunk(sb.toString())
                }
            }
            sb.toString().trim()
        }

        if (fullText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response. Please try again.")
        }

        val result = AiTutorResponse(answerText = fullText, citations = citations, isFromCache = false)
        if (cacheKey != null) {
            responseCache[cacheKey] = result
        }
        return result
    }

    override suspend fun generateStructuredMcq(
        subjectId: String,
        topicTitle: String,
        difficulty: Difficulty,
        language: AppLanguage
    ): ExamQuestion {
        val subjectName = SscSyllabusRepository.findSubject(subjectId)?.title?.en ?: subjectId
        val prompt = """
            Generate ONE original, accurate, exam-standard SSC CGL practice multiple-choice question.
            Subject: $subjectName
            Topic: $topicTitle
            Difficulty Level: ${difficulty.normalizedFiveLevel().label.en}
            Language for ALL text fields: ${language.nativeName} (${language.name})
            Rules:
            - Make sure exactly ONE option (correctIndex 0..3) is mathematically/factually indisputable.
            - Never claim this is an official PYQ.
            - Provide crisp step-by-step explanation, why the other 3 options are wrong, core formula/rule, and an exam shortcut.
        """.trimIndent()

        val rawJson = runWithFallback(primaryMcqModel, fallbackMcqModel) { model ->
            val sb = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    sb.append(delta)
                }
            }
            sb.toString().trim()
        }

        val obj = JSONObject(rawJson)
        val promptText = obj.getString("promptText")
        val opts = listOf(
            obj.getString("optionA"),
            obj.getString("optionB"),
            obj.getString("optionC"),
            obj.getString("optionD")
        )
        val correctIndex = obj.getInt("correctIndex").coerceIn(0, 3)
        val explanation = obj.getString("stepByStepExplanation")
        val whyOthersWrong = obj.optString("whyOthersWrong", "Other options fail the core rule derived above.")
        val formulaOrRule = obj.optString("formulaOrRule", "Standard $topicTitle rule")
        val shortcutTip = obj.optString("shortcutTip", "Verify via boundary elimination.")

        return ExamQuestion(
            id = "ai_${UUID.randomUUID().toString().take(8)}",
            subjectId = subjectId,
            chapterName = topicTitle,
            topicId = "ai_generated",
            tier = ExamTier.BOTH,
            difficulty = difficulty.normalizedFiveLevel(),
            format = QuestionFormat.MCQ,
            subtopicName = topicTitle,
            prompt = LocalizedText(promptText),
            options = opts.map { LocalizedText(it) },
            correctIndex = correctIndex,
            explanation = LocalizedText(explanation),
            whyOthersWrong = LocalizedText(whyOthersWrong),
            formulaOrRule = LocalizedText(formulaOrRule),
            shortcutTip = LocalizedText(shortcutTip),
            isPyq = false,
            examYear = null,
            shift = null,
            source = "Gemini AI Practice Generator (Not Official PYQ)",
            verificationStatus = VerificationStatus.AI_GENERATED
        )
    }

    private fun downscaleForGemini(src: Bitmap, maxEdge: Int = 1280): Bitmap {
        val width = src.width
        val height = src.height
        if (width <= maxEdge && height <= maxEdge) return src
        val scale = maxEdge.toFloat() / maxOf(width, height).toFloat()
        val newW = (width * scale).toInt().coerceAtLeast(1)
        val newH = (height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }
}
