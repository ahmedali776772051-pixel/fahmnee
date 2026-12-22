package com.example.forsati.types

enum class OpportunityCategory(val labelAr: String, val shortLabel: String) {
    SCHOLARSHIP("منح دراسية", "منح"),
    JOB("وظائف", "وظائف"),
    INTERNSHIP("تدريب", "تدريب"),
    REMOTE("عمل عن بعد", "عن بُعد")
}

enum class WorkMode(val labelAr: String) {
    REMOTE("عن بُعد"),
    HYBRID("هجين"),
    ONSITE("حضوري")
}

data class Opportunity(
    val id: String,
    val title: String,
    val organization: String,
    val category: OpportunityCategory,
    val location: String,
    val workMode: WorkMode,
    val rewardLabel: String,
    val deadline: String,
    val postedLabel: String,
    val matchPercent: Int,
    val summary: String,
    val requirements: List<String>,
    val benefits: List<String>,
    val applySteps: List<String>,
    val tags: List<String>,
    val demoSourceName: String,
    val demoSourceNote: String
)

enum class ApplicationStatus(val labelAr: String, val stepIndex: Int, val progress: Float) {
    DRAFT("مسودة", 0, 0.2f),
    PREPARING("قيد التجهيز", 1, 0.45f),
    SUBMITTED("تم التقديم", 2, 0.7f),
    INTERVIEW("مقابلة", 3, 0.88f),
    ACCEPTED("مقبول", 4, 1.0f),
    REJECTED("غير مقبول", 4, 1.0f)
}

data class ApplicationItem(
    val id: String,
    val opportunityId: String,
    val status: ApplicationStatus,
    val updatedAt: String,
    val note: String
)

enum class MessageSender { USER, AGENT }

data class ChatSource(
    val title: String,
    val label: String,
    val note: String
)

data class ChatMessage(
    val id: String,
    val sender: MessageSender,
    val text: String,
    val timestamp: String,
    val results: List<Opportunity> = emptyList(),
    val sources: List<ChatSource> = emptyList(),
    val isWelcome: Boolean = false
)

data class UserProfile(
    val fullName: String,
    val headline: String,
    val email: String,
    val location: String,
    val educationLevel: String,
    val fieldOfStudy: String,
    val experienceSummary: String,
    val careerGoal: String,
    val skills: List<String>,
    val languages: List<String>
)

data class CvDraft(
    val fullName: String,
    val targetRole: String,
    val summary: String,
    val skillsText: String,
    val experienceText: String,
    val educationText: String
)

data class CvAnalysisResult(
    val score: Int,
    val strengths: List<String>,
    val suggestions: List<String>,
    val formattedPreview: String
)

enum class ThemePreference(val labelAr: String) {
    LIGHT("فاتح"),
    DARK("داكن"),
    SYSTEM("حسب النظام")
}

data class AppSettings(
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val localRemindersEnabled: Boolean = true,
    val showDemoBadges: Boolean = true,
    val compactCards: Boolean = false
)

sealed interface ScreenUiState<out T> {
    data object Loading : ScreenUiState<Nothing>
    data class Success<T>(val data: T) : ScreenUiState<T>
    data class Error(val message: String) : ScreenUiState<Nothing>
}
