package com.example.forsati.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forsati.services.DemoAgentService
import com.example.forsati.services.DemoCvAssistantService
import com.example.forsati.services.DemoOpportunityRepository
import com.example.forsati.types.AppSettings
import com.example.forsati.types.ApplicationItem
import com.example.forsati.types.ApplicationStatus
import com.example.forsati.types.ChatMessage
import com.example.forsati.types.CvAnalysisResult
import com.example.forsati.types.CvDraft
import com.example.forsati.types.MessageSender
import com.example.forsati.types.Opportunity
import com.example.forsati.types.OpportunityCategory
import com.example.forsati.types.ThemePreference
import com.example.forsati.types.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ForsatiUiState(
    val opportunities: List<Opportunity> = DemoOpportunityRepository.demoOpportunities,
    val discoverQuery: String = "",
    val discoverCategory: OpportunityCategory? = null,
    val discoverRemoteOnly: Boolean = false,
    val savedIds: Set<String> = DemoOpportunityRepository.initialSavedIds,
    val applications: List<ApplicationItem> = DemoOpportunityRepository.initialApplications,
    val chatMessages: List<ChatMessage> = listOf(DemoAgentService.createWelcomeMessage()),
    val isAgentThinking: Boolean = false,
    val profile: UserProfile = DemoOpportunityRepository.initialProfile,
    val cvDraft: CvDraft = CvDraft(
        fullName = "أحمد السالم",
        targetRole = "مطور واجهات تطبيقات | مرشح لمنحة ماجستير في علوم البيانات",
        summary = "طالب هندسة برمجيات شغوف ببناء واجهات عربية متجاوبة وتطبيقات ذكية تسهّل حياة المستخدمين، مع اهتمام عملي بتحليل البيانات والتصميم الحديث.",
        skillsText = "تصميم واجهات, Kotlin و Compose, تحليل بيانات, دعم RTL, Git, كتابة تقنية",
        experienceText = "مشروع تخرج: تصميم منصة عربية لتنظيم فرص التدريب والمنح الدراسية (نموذج واجهات تفاعلي متجاوب).",
        educationText = "بكالوريوس هندسة البرمجيات – السنة الرابعة (بيانات تجريبية DEMO)"
    ),
    val cvAnalysis: CvAnalysisResult = DemoCvAssistantService.analyze(
        CvDraft(
            fullName = "أحمد السالم",
            targetRole = "مطور واجهات تطبيقات | مرشح لمنحة ماجستير في علوم البيانات",
            summary = "طالب هندسة برمجيات شغوف ببناء واجهات عربية متجاوبة وتطبيقات ذكية تسهّل حياة المستخدمين، مع اهتمام عملي بتحليل البيانات والتصميم الحديث.",
            skillsText = "تصميم واجهات, Kotlin و Compose, تحليل بيانات, دعم RTL, Git, كتابة تقنية",
            experienceText = "مشروع تخرج: تصميم منصة عربية لتنظيم فرص التدريب والمنح الدراسية (نموذج واجهات تفاعلي متجاوب).",
            educationText = "بكالوريوس هندسة البرمجيات – السنة الرابعة (بيانات تجريبية DEMO)"
        )
    ),
    val settings: AppSettings = AppSettings(),
    val statusMessage: String? = null
)

class ForsatiViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ForsatiUiState())
    val uiState: StateFlow<ForsatiUiState> = _uiState.asStateFlow()

    fun updateDiscoverQuery(query: String) {
        _uiState.update { it.copy(discoverQuery = query) }
    }

    fun selectDiscoverCategory(category: OpportunityCategory?) {
        _uiState.update { it.copy(discoverCategory = category) }
    }

    fun toggleDiscoverRemoteOnly() {
        _uiState.update { it.copy(discoverRemoteOnly = !it.discoverRemoteOnly) }
    }

    fun clearDiscoverFilters() {
        _uiState.update {
            it.copy(discoverQuery = "", discoverCategory = null, discoverRemoteOnly = false)
        }
    }

    fun toggleSaved(opportunityId: String) {
        _uiState.update { state ->
            val updated = state.savedIds.toMutableSet()
            val added = if (updated.contains(opportunityId)) {
                updated.remove(opportunityId)
                false
            } else {
                updated.add(opportunityId)
                true
            }
            state.copy(
                savedIds = updated,
                statusMessage = if (added) "تم حفظ الفرصة في قائمة المحفوظات" else "تمت إزالة الفرصة من المحفوظات"
            )
        }
    }

    fun addOrOpenApplication(opportunityId: String) {
        _uiState.update { state ->
            val exists = state.applications.any { it.opportunityId == opportunityId }
            if (exists) {
                state.copy(statusMessage = "هذه الفرصة موجودة بالفعل في متابعة الطلبات")
            } else {
                val newItem = ApplicationItem(
                    id = "app-${System.currentTimeMillis()}",
                    opportunityId = opportunityId,
                    status = ApplicationStatus.PREPARING,
                    updatedAt = "الآن (تجريبي)",
                    note = "تمت الإضافة لتجهيز المستندات ومتابعة الموعد النهائي."
                )
                state.copy(
                    applications = listOf(newItem) + state.applications,
                    statusMessage = "تمت إضافة الفرصة إلى متابعة الطلبات"
                )
            }
        }
    }

    fun updateApplicationStatus(appId: String, newStatus: ApplicationStatus) {
        _uiState.update { state ->
            state.copy(
                applications = state.applications.map {
                    if (it.id == appId) it.copy(status = newStatus, updatedAt = "الآن (تجريبي)") else it
                },
                statusMessage = "تم تحديث حالة الطلب إلى «${newStatus.labelAr}»"
            )
        }
    }

    fun updateApplicationNote(appId: String, note: String) {
        _uiState.update { state ->
            state.copy(
                applications = state.applications.map {
                    if (it.id == appId) it.copy(note = note, updatedAt = "الآن (تجريبي)") else it
                },
                statusMessage = "تم حفظ الملاحظة"
            )
        }
    }

    fun removeApplication(appId: String) {
        _uiState.update { state ->
            state.copy(
                applications = state.applications.filterNot { it.id == appId },
                statusMessage = "تم حذف الطلب من قائمة المتابعة"
            )
        }
    }

    fun sendAgentMessage(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty() || _uiState.value.isAgentThinking) return

        val userMessage = ChatMessage(
            id = "user-${System.currentTimeMillis()}",
            sender = MessageSender.USER,
            text = query,
            timestamp = "الآن"
        )

        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages + userMessage,
                isAgentThinking = true
            )
        }

        viewModelScope.launch {
            delay(850)
            val currentCatalog = _uiState.value.opportunities
            val reply = DemoAgentService.buildLocalDemoResponse(
                query = query,
                catalog = currentCatalog,
                messageId = "agent-${System.currentTimeMillis()}"
            )
            _uiState.update { state ->
                state.copy(
                    chatMessages = state.chatMessages + reply,
                    isAgentThinking = false
                )
            }
        }
    }

    fun resetAgentConversation() {
        _uiState.update {
            it.copy(
                chatMessages = listOf(DemoAgentService.createWelcomeMessage()),
                isAgentThinking = false,
                statusMessage = "تم بدء محادثة تجريبية جديدة"
            )
        }
    }

    fun updateCvDraft(updated: CvDraft) {
        _uiState.update {
            it.copy(
                cvDraft = updated,
                cvAnalysis = DemoCvAssistantService.analyze(updated)
            )
        }
    }

    fun tailorCvForOpportunity(opportunity: Opportunity) {
        _uiState.update { state ->
            val updated = state.cvDraft.copy(
                targetRole = "مرشح لـ: ${opportunity.title.substringBefore(" (نموذج")}"
            )
            state.copy(
                cvDraft = updated,
                cvAnalysis = DemoCvAssistantService.analyze(updated),
                statusMessage = "تم تحديث الهدف في مساعد السيرة الذاتية"
            )
        }
    }

    fun updateProfile(updated: UserProfile) {
        _uiState.update {
            it.copy(
                profile = updated,
                statusMessage = "تم حفظ التعديلات محلياً (تجريبي)"
            )
        }
    }

    fun setThemePreference(preference: ThemePreference) {
        _uiState.update {
            it.copy(settings = it.settings.copy(themePreference = preference))
        }
    }

    fun toggleLocalReminders() {
        _uiState.update {
            it.copy(settings = it.settings.copy(localRemindersEnabled = !it.settings.localRemindersEnabled))
        }
    }

    fun toggleDemoBadges() {
        _uiState.update {
            it.copy(settings = it.settings.copy(showDemoBadges = !it.settings.showDemoBadges))
        }
    }

    fun toggleCompactCards() {
        _uiState.update {
            it.copy(settings = it.settings.copy(compactCards = !it.settings.compactCards))
        }
    }

    fun resetDemoData() {
        _uiState.update {
            ForsatiUiState(
                settings = it.settings,
                statusMessage = "تمت إعادة ضبط البيانات التجريبية للمرحلة الأولى"
            )
        }
    }

    fun showMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun findOpportunityById(id: String): Opportunity? {
        return _uiState.value.opportunities.firstOrNull { it.id == id }
    }
}
