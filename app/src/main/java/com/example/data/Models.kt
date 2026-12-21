package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

enum class ThemeMode(val wireValue: String, val labelAr: String) {
    SYSTEM("system", "تلقائي (النظام)"),
    LIGHT("light", "نهاري"),
    DARK("dark", "ليلي");

    companion object {
        fun fromWire(raw: String?): ThemeMode =
            entries.firstOrNull { it.wireValue == raw } ?: SYSTEM
    }
}

enum class PlanTier(val wireValue: String) {
    FREE("free"),
    PRO("pro");

    companion object {
        fun fromWire(raw: String?): PlanTier =
            entries.firstOrNull { it.wireValue == raw } ?: FREE
    }
}

object PlanLimits {
    const val FREE_DAILY_AI = 15
    const val FREE_DAILY_QUIZZES = 3
    const val FREE_DAILY_ANALYSIS = 4

    const val PRO_DAILY_AI = 500
    const val PRO_DAILY_QUIZZES = 100
    const val PRO_DAILY_ANALYSIS = 100

    fun aiLimit(tier: String): Int =
        if (PlanTier.fromWire(tier) == PlanTier.PRO) PRO_DAILY_AI else FREE_DAILY_AI

    fun quizLimit(tier: String): Int =
        if (PlanTier.fromWire(tier) == PlanTier.PRO) PRO_DAILY_QUIZZES else FREE_DAILY_QUIZZES

    fun analysisLimit(tier: String): Int =
        if (PlanTier.fromWire(tier) == PlanTier.PRO) PRO_DAILY_ANALYSIS else FREE_DAILY_ANALYSIS
}

fun todayQuotaKey(): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val planTier: String = "free",
    val themeMode: String = "system",
    val languageCode: String = "ar",
    val educationLevel: String = "طالب جامعي",
    val favoriteSubjects: List<String> = emptyList(),
    val completedLessonsCount: Long = 0L,
    val streakDays: Long = 1L,
    val dailyAiCount: Long = 0L,
    val dailyQuizCount: Long = 0L,
    val dailyAnalysisCount: Long = 0L,
    val quotaDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun effectiveDailyAi(): Int = if (quotaDate == todayQuotaKey()) dailyAiCount.toInt() else 0
    fun effectiveDailyQuiz(): Int = if (quotaDate == todayQuotaKey()) dailyQuizCount.toInt() else 0
    fun effectiveDailyAnalysis(): Int = if (quotaDate == todayQuotaKey()) dailyAnalysisCount.toInt() else 0
}

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val lastMessagePreview: String = "",
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val role: String = "user",
    val content: String = "",
    val subject: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AnalyzedDocument(
    @DocumentId val id: String = "",
    val title: String = "",
    val subject: String = "",
    val sourceType: String = "image",
    val analysisMode: String = "explain",
    val extractedText: String = "",
    val summary: String = "",
    val explanation: String = "",
    val keyPoints: List<String> = emptyList(),
    val pageCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QuizQuestionItem(
    val prompt: String = "",
    val type: String = "mcq",
    val options: List<String> = emptyList(),
    val correctAnswer: String = "",
    val explanation: String = "",
    val aiFeedback: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "prompt" to prompt.take(1000),
        "type" to type,
        "options" to options.take(6),
        "correctAnswer" to correctAnswer.take(500),
        "explanation" to explanation.take(1500),
        "aiFeedback" to aiFeedback.take(1500)
    )
}

@Keep
@IgnoreExtraProperties
data class QuizRecord(
    @DocumentId val id: String = "",
    val subject: String = "",
    val topic: String = "",
    val difficulty: String = "medium",
    val questionTypes: List<String> = emptyList(),
    val questionCount: Long = 0L,
    val questions: List<QuizQuestionItem> = emptyList(),
    val userAnswers: List<String> = emptyList(),
    val score: Long = 0L,
    val percentage: Long = 0L,
    val levelLabel: String = "",
    val finished: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Flashcard(
    @DocumentId val id: String = "",
    val subject: String = "",
    val question: String = "",
    val answer: String = "",
    val sourceTitle: String = "",
    val intervalDays: Long = 0L,
    val easeFactor: Double = 2.5,
    val repetitions: Long = 0L,
    val dueDateMillis: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyTaskItem(
    val id: String = "",
    val dayLabel: String = "",
    val subject: String = "",
    val title: String = "",
    val durationMinutes: Long = 30L,
    val completed: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "dayLabel" to dayLabel.take(60),
        "subject" to subject.take(80),
        "title" to title.take(160),
        "durationMinutes" to durationMinutes.coerceIn(5L, 600L),
        "completed" to completed
    )
}

@Keep
@IgnoreExtraProperties
data class StudyPlan(
    @DocumentId val id: String = "",
    val title: String = "",
    val subjects: List<String> = emptyList(),
    val dailyMinutes: Long = 60L,
    val currentLevel: String = "متوسط",
    val examDateText: String = "",
    val tasks: List<StudyTaskItem> = emptyList(),
    val completedCount: Long = 0L,
    val totalCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivityEntry(
    @DocumentId val id: String = "",
    val kind: String = "tutor",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

/**
 * Simplified SM-2 spaced repetition algorithm.
 * quality: 1 = hard/again, 3 = good, 5 = easy.
 */
object SpacedRepetition {
    private const val DAY_MS = 86_400_000L

    data class ReviewResult(
        val intervalDays: Long,
        val easeFactor: Double,
        val repetitions: Long,
        val dueDateMillis: Long
    )

    fun compute(card: Flashcard, quality: Int, nowMillis: Long = System.currentTimeMillis()): ReviewResult {
        val q = quality.coerceIn(0, 5)
        var reps = card.repetitions
        var interval = card.intervalDays
        var ef = card.easeFactor.coerceIn(1.3, 4.0)

        if (q < 3) {
            reps = 0L
            interval = 1L
        } else {
            interval = when (reps) {
                0L -> 1L
                1L -> 3L
                else -> max(4L, (interval * ef).roundToInt().toLong())
            }
            if (q == 5) {
                interval = (interval * 1.3).roundToInt().toLong().coerceAtLeast(interval + 1L)
            }
            reps += 1L
        }

        val deltaEf = 0.1 - (5 - q) * (0.08 + (5 - q) * 0.02)
        ef = (ef + deltaEf).coerceIn(1.3, 4.0)
        interval = interval.coerceIn(1L, 3650L)

        return ReviewResult(
            intervalDays = interval,
            easeFactor = ef,
            repetitions = reps,
            dueDateMillis = nowMillis + interval * DAY_MS
        )
    }
}

val DefaultSubjects = listOf(
    "الرياضيات",
    "الفيزياء",
    "الكيمياء",
    "الأحياء",
    "اللغة العربية",
    "اللغة الإنجليزية",
    "التاريخ",
    "الجغرافيا",
    "البرمجة",
    "العلوم العامة"
)

val EducationLevels = listOf(
    "ابتدائي",
    "إعدادي / متوسط",
    "ثانوي",
    "طالب جامعي",
    "تعلّم ذاتي"
)
