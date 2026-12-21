package com.example.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AnalyzedDocument
import com.example.data.ChatMessage
import com.example.data.Conversation
import com.example.data.FahhemniRepository
import com.example.data.GeminiAiRepository
import com.example.data.UiState
import com.example.data.friendlyArabicFirestoreError
import com.example.util.DocumentProcessor
import com.example.util.LoadedDocumentMedia
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class TutorAndDocsViewModel(
    private val repo: FahhemniRepository,
    private val aiRepo: GeminiAiRepository
) : ViewModel() {

    // --- Smart Tutor ---

    val conversationsState: StateFlow<UiState<List<Conversation>>> = repo.observeConversations()
        .map<List<Conversation>, UiState<List<Conversation>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error(friendlyArabicFirestoreError(fsErr ?: error)))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    val messagesState: StateFlow<List<ChatMessage>> = _activeConversationId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList())
            else repo.observeMessages(id).catch { emit(emptyList()) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _streamingReply = MutableStateFlow<String?>(null)
    val streamingReply: StateFlow<String?> = _streamingReply.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()

    private val _selectedSubject = MutableStateFlow("")
    val selectedSubject: StateFlow<String> = _selectedSubject.asStateFlow()

    fun selectSubject(subject: String) {
        _selectedSubject.value = subject
    }

    fun selectConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
        _tutorError.value = null
        _streamingReply.value = null
    }

    fun startNewConversation() {
        _activeConversationId.value = null
        _tutorError.value = null
        _streamingReply.value = null
    }

    fun clearTutorError() {
        _tutorError.value = null
    }

    fun sendMessage(text: String, canUseAi: Boolean) {
        val cleanText = text.trim()
        if (cleanText.isEmpty() || _isSending.value) return
        if (!canUseAi) {
            _tutorError.value = "وصلت إلى الحد اليومي لأسئلة الباقة المجانية. يمكنك المتابعة غداً أو استعراض الباقة الاحترافية."
            return
        }

        viewModelScope.launch {
            _isSending.value = true
            _tutorError.value = null
            _streamingReply.value = ""

            val subject = _selectedSubject.value
            val currentHistory = messagesState.value.toList()

            val convId = _activeConversationId.value ?: run {
                val created = repo.createConversation(
                    title = cleanText.take(60),
                    subject = subject
                )
                created.getOrElse { err ->
                    _tutorError.value = friendlyArabicFirestoreError(err)
                    _isSending.value = false
                    _streamingReply.value = null
                    return@launch
                }.also { newId ->
                    _activeConversationId.value = newId
                    repo.logActivity("tutor", cleanText.take(80), if (subject.isNotBlank()) "المعلم الذكي — $subject" else "محادثة مع المعلم الذكي")
                }
            }

            repo.addMessage(convId, "user", cleanText, subject).onFailure { err ->
                _tutorError.value = friendlyArabicFirestoreError(err)
                _isSending.value = false
                _streamingReply.value = null
                return@launch
            }

            aiRepo.streamTutorReply(
                historyMessages = currentHistory,
                userMessage = cleanText,
                subject = subject,
                onChunk = { partial -> _streamingReply.value = partial }
            ).onSuccess { fullReply ->
                repo.addMessage(convId, "model", fullReply, subject)
                repo.incrementQuota("dailyAiCount")
                _streamingReply.value = null
            }.onFailure { err ->
                _streamingReply.value = null
                _tutorError.value = err.message ?: "تعذر الحصول على إجابة من المعلم الذكي."
            }

            _isSending.value = false
        }
    }

    fun deleteConversation(convId: String) {
        viewModelScope.launch {
            if (_activeConversationId.value == convId) {
                _activeConversationId.value = null
            }
            repo.deleteConversation(convId)
        }
    }

    // --- Document & Image Analyzer ---

    val documentsState: StateFlow<UiState<List<AnalyzedDocument>>> = repo.observeDocuments()
        .map<List<AnalyzedDocument>, UiState<List<AnalyzedDocument>>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            emit(UiState.Error(friendlyArabicFirestoreError(fsErr ?: error)))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _loadedMedia = MutableStateFlow<LoadedDocumentMedia?>(null)
    val loadedMedia: StateFlow<LoadedDocumentMedia?> = _loadedMedia.asStateFlow()

    private val _analysisState = MutableStateFlow<UiState<AnalyzedDocument>?>(null)
    val analysisState: StateFlow<UiState<AnalyzedDocument>?> = _analysisState.asStateFlow()

    private val _mediaLoading = MutableStateFlow(false)
    val mediaLoading: StateFlow<Boolean> = _mediaLoading.asStateFlow()

    fun loadImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            _mediaLoading.value = true
            _analysisState.value = null
            val res = withContext(Dispatchers.IO) {
                DocumentProcessor.loadImageBitmap(context.applicationContext, uri)
            }
            res.onSuccess { _loadedMedia.value = it }
                .onFailure { _analysisState.value = UiState.Error(it.message ?: "تعذر تحميل الصورة.") }
            _mediaLoading.value = false
        }
    }

    fun loadPdf(context: Context, uri: Uri) {
        viewModelScope.launch {
            _mediaLoading.value = true
            _analysisState.value = null
            val res = withContext(Dispatchers.IO) {
                DocumentProcessor.loadPdfBitmaps(context.applicationContext, uri)
            }
            res.onSuccess { _loadedMedia.value = it }
                .onFailure { _analysisState.value = UiState.Error(it.message ?: "تعذر قراءة ملف PDF.") }
            _mediaLoading.value = false
        }
    }

    fun clearLoadedMedia() {
        _loadedMedia.value = null
        _analysisState.value = null
    }

    fun openSavedDocument(doc: AnalyzedDocument) {
        _analysisState.value = UiState.Success(doc)
    }

    fun analyzeCurrentMedia(mode: String, subject: String, canUseAnalysis: Boolean) {
        val media = _loadedMedia.value
        if (media == null || media.bitmaps.isEmpty()) {
            _analysisState.value = UiState.Error("اختر صورة أو ملف PDF أولاً قبل بدء التحليل.")
            return
        }
        if (!canUseAnalysis) {
            _analysisState.value = UiState.Error("وصلت إلى الحد اليومي لتحليل الملفات في الباقة المجانية.")
            return
        }
        viewModelScope.launch {
            _analysisState.value = UiState.Loading
            aiRepo.analyzeDocument(
                bitmaps = media.bitmaps,
                mode = mode,
                subject = subject,
                fileName = media.fileName
            ).onSuccess { result ->
                val doc = AnalyzedDocument(
                    title = result.title.ifBlank { media.fileName },
                    subject = subject,
                    sourceType = media.sourceType,
                    analysisMode = mode,
                    extractedText = result.extractedText,
                    summary = result.summary,
                    explanation = result.explanation,
                    keyPoints = result.keyPoints,
                    pageCount = media.totalPages.toLong()
                )
                repo.saveDocument(doc)
                repo.incrementQuota("dailyAnalysisCount", incrementLessons = true)
                _analysisState.value = UiState.Success(doc)
            }.onFailure { err ->
                _analysisState.value = UiState.Error(err.message ?: "تعذر تحليل المحتوى.")
            }
        }
    }

    fun deleteDocument(docId: String) {
        viewModelScope.launch {
            repo.deleteDocument(docId)
        }
    }
}
