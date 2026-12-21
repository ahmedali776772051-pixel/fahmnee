package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ActivityEntry
import com.example.data.FahhemniRepository
import com.example.data.Flashcard
import com.example.data.GeminiAiRepository
import com.example.data.PlanLimits
import com.example.data.QuizQuestionItem
import com.example.data.QuizRecord
import com.example.data.StudyPlan
import com.example.data.StudyTaskItem
import com.example.data.ThemeMode
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.friendlyArabicFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppDataViewModel(
    private val repo: FahhemniRepository,
    private val aiRepo: GeminiAiRepository
) : ViewModel() {

    private fun <T> Flow<T>.toUiState(initial: UiState<T> = UiState.Loading): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                emit(UiState.Error(friendlyArabicFirestoreError(fsErr ?: error)))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val profileState: StateFlow<UiState<UserProfile?>> = repo.observeUserProfile().toUiState()
    val activitiesState: StateFlow<UiState<List<ActivityEntry>>> = repo.observeActivities(10L).toUiState()
    val quizzesState: StateFlow<UiState<List<QuizRecord>>> = repo.observeQuizzes().toUiState()
    val flashcardsState: StateFlow<UiState<List<Flashcard>>> = repo.observeFlashcards().toUiState()
    val studyPlansState: StateFlow<UiState<List<StudyPlan>>> = repo.observeStudyPlans().toUiState()

    // Local instant theme override while Firestore updates
    private val _themeOverride = MutableStateFlow<ThemeMode?>(null)
    val themeOverride: StateFlow<ThemeMode?> = _themeOverride.asStateFlow()

    // Quiz session state
    private val _quizGenerationState = MutableStateFlow<UiState<QuizRecord>?>(null)
    val quizGenerationState: StateFlow<UiState<QuizRecord>?> = _quizGenerationState.asStateFlow()

    private val _gradingInProgress = MutableStateFlow(false)
    val gradingInProgress: StateFlow<Boolean> = _gradingInProgress.asStateFlow()

    private val _flashcardGenState = MutableStateFlow<UiState<Int>?>(null)
    val flashcardGenState: StateFlow<UiState<Int>?> = _flashcardGenState.asStateFlow()

    private val _planGenState = MutableStateFlow<UiState<String>?>(null)
    val planGenState: StateFlow<UiState<String>?> = _planGenState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    init {
        Firebase.auth.currentUser?.let { user ->
            viewModelScope.launch {
                repo.ensureUserProfile(user)
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun currentProfile(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun canUseAi(): Boolean {
        val p = currentProfile() ?: return true
        return p.effectiveDailyAi() < PlanLimits.aiLimit(p.planTier)
    }

    fun canUseQuiz(): Boolean {
        val p = currentProfile() ?: return true
        return p.effectiveDailyQuiz() < PlanLimits.quizLimit(p.planTier)
    }

    fun canUseAnalysis(): Boolean {
        val p = currentProfile() ?: return true
        return p.effectiveDailyAnalysis() < PlanLimits.analysisLimit(p.planTier)
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeOverride.value = mode
        viewModelScope.launch {
            repo.updateThemeMode(mode).onFailure {
                _snackbarMessage.value = friendlyArabicFirestoreError(it)
            }
        }
    }

    fun updateProfile(displayName: String, level: String, subjects: List<String>, onDone: () -> Unit = {}) {
        if (displayName.isBlank()) {
            _snackbarMessage.value = "يرجى إدخال اسم صحيح."
            return
        }
        viewModelScope.launch {
            repo.updateProfile(displayName, level, subjects)
                .onSuccess {
                    _snackbarMessage.value = "تم تحديث ملفك الشخصي بنجاح."
                    onDone()
                }
                .onFailure {
                    _snackbarMessage.value = friendlyArabicFirestoreError(it)
                }
        }
    }

    // --- Quiz Actions ---

    fun clearActiveQuiz() {
        _quizGenerationState.value = null
    }

    fun openSavedQuiz(quiz: QuizRecord) {
        _quizGenerationState.value = UiState.Success(quiz)
    }

    fun generateQuiz(
        subject: String,
        topic: String,
        difficulty: String,
        count: Int,
        types: List<String>,
        sourceContent: String = ""
    ) {
        if (topic.isBlank()) {
            _snackbarMessage.value = "يرجى كتابة موضوع الاختبار أولاً."
            return
        }
        if (types.isEmpty()) {
            _snackbarMessage.value = "اختر نوعاً واحداً على الأقل للأسئلة."
            return
        }
        if (!canUseQuiz()) {
            _quizGenerationState.value = UiState.Error(
                "وصلت إلى الحد اليومي للاختبارات في الباقة المجانية. تتجدد الحصة غداً."
            )
            return
        }
        viewModelScope.launch {
            _quizGenerationState.value = UiState.Loading
            aiRepo.generateQuiz(
                subject = subject.ifBlank { "عام" },
                topic = topic.trim(),
                difficulty = difficulty,
                count = count.coerceIn(1, 15),
                types = types,
                sourceContent = sourceContent
            ).onSuccess { questions ->
                repo.incrementQuota("dailyQuizCount")
                val draft = QuizRecord(
                    subject = subject.ifBlank { "عام" },
                    topic = topic.trim(),
                    difficulty = difficulty,
                    questionTypes = types,
                    questionCount = questions.size.toLong(),
                    questions = questions,
                    userAnswers = List(questions.size) { "" },
                    finished = false
                )
                _quizGenerationState.value = UiState.Success(draft)
            }.onFailure { err ->
                _quizGenerationState.value = UiState.Error(err.message ?: "تعذر إنشاء الاختبار.")
            }
        }
    }

    fun submitQuiz(quiz: QuizRecord, answers: List<String>) {
        viewModelScope.launch {
            _gradingInProgress.value = true
            val safeAnswers = quiz.questions.indices.map { i -> answers.getOrNull(i).orEmpty().trim() }
            val shortItems = quiz.questions.mapIndexedNotNull { idx, q ->
                if (q.type == "short") Triple(idx, q, safeAnswers[idx]) else null
            }

            val aiFeedbackMap = mutableMapOf<Int, Pair<Boolean, String>>()
            if (shortItems.isNotEmpty()) {
                aiRepo.gradeShortAnswers(shortItems).onSuccess { gradedList ->
                    gradedList.forEach { g -> aiFeedbackMap[g.index] = g.correct to g.feedback }
                }
            }

            var correctCount = 0
            val enrichedQuestions: List<QuizQuestionItem> = quiz.questions.mapIndexed { idx, q ->
                val ans = safeAnswers[idx]
                when (q.type) {
                    "short" -> {
                        val graded = aiFeedbackMap[idx]
                        val isRight = graded?.first
                            ?: (ans.isNotBlank() && ans.contains(q.correctAnswer.take(6), ignoreCase = true))
                        if (isRight) correctCount++
                        q.copy(aiFeedback = graded?.second ?: if (isRight) "إجابة موفقة!" else "راجع الإجابة النموذجية.")
                    }
                    else -> {
                        val isRight = ans.equals(q.correctAnswer.trim(), ignoreCase = true)
                        if (isRight) correctCount++
                        q.copy(aiFeedback = if (isRight) "إجابة صحيحة!" else q.explanation)
                    }
                }
            }

            val total = enrichedQuestions.size.coerceAtLeast(1)
            val percentage = ((correctCount.toDouble() / total.toDouble()) * 100.0).toInt().coerceIn(0, 100)
            val levelLabel = when {
                percentage >= 90 -> "ممتاز"
                percentage >= 75 -> "جيد جداً"
                percentage >= 55 -> "متوسط"
                else -> "مبتدئ — يحتاج مراجعة"
            }

            val finishedQuiz = quiz.copy(
                questions = enrichedQuestions,
                userAnswers = safeAnswers,
                score = correctCount.toLong(),
                percentage = percentage.toLong(),
                levelLabel = levelLabel,
                finished = true
            )

            _quizGenerationState.value = UiState.Success(finishedQuiz)
            _gradingInProgress.value = false

            repo.saveQuiz(finishedQuiz)
                .onSuccess {
                    repo.incrementQuota("dailyAiCount", incrementLessons = true)
                }
                .onFailure {
                    _snackbarMessage.value = friendlyArabicFirestoreError(it)
                }
        }
    }

    fun deleteQuiz(quizId: String) {
        viewModelScope.launch {
            repo.deleteQuiz(quizId).onFailure {
                _snackbarMessage.value = friendlyArabicFirestoreError(it)
            }
        }
    }

    // --- Flashcards ---

    fun clearFlashcardGenState() {
        _flashcardGenState.value = null
    }

    fun addManualFlashcard(subject: String, question: String, answer: String, onDone: () -> Unit = {}) {
        if (question.isBlank() || answer.isBlank()) {
            _snackbarMessage.value = "يرجى كتابة السؤال والإجابة معاً."
            return
        }
        viewModelScope.launch {
            repo.addFlashcards(
                listOf(Flashcard(subject = subject.ifBlank { "عام" }, question = question, answer = answer, sourceTitle = "إضافة يدوية"))
            ).onSuccess {
                _snackbarMessage.value = "تم حفظ البطاقة بنجاح."
                onDone()
            }.onFailure {
                _snackbarMessage.value = friendlyArabicFirestoreError(it)
            }
        }
    }

    fun generateFlashcardsFromText(subject: String, sourceTitle: String, content: String, count: Int = 6) {
        if (content.isBlank()) {
            _snackbarMessage.value = "أدخل نص الدرس أو ملخصه لإنشاء البطاقات."
            return
        }
        if (!canUseAi()) {
            _flashcardGenState.value = UiState.Error("وصلت إلى الحد اليومي للباقة المجانية.")
            return
        }
        viewModelScope.launch {
            _flashcardGenState.value = UiState.Loading
            aiRepo.generateFlashcards(
                subject = subject.ifBlank { "عام" },
                sourceTitle = sourceTitle.ifBlank { "ملخص درس" },
                contentText = content,
                count = count.coerceIn(3, 12)
            ).onSuccess { generated ->
                repo.addFlashcards(generated).onSuccess { added ->
                    repo.incrementQuota("dailyAiCount")
                    _flashcardGenState.value = UiState.Success(added)
                    _snackbarMessage.value = "تم إنشاء $added بطاقات مراجعة وحفظها."
                }.onFailure {
                    _flashcardGenState.value = UiState.Error(friendlyArabicFirestoreError(it))
                }
            }.onFailure { err ->
                _flashcardGenState.value = UiState.Error(err.message ?: "تعذر إنشاء البطاقات.")
            }
        }
    }

    fun reviewFlashcard(card: Flashcard, quality: Int) {
        viewModelScope.launch {
            repo.reviewFlashcard(card, quality)
                .onSuccess {
                    val label = when (quality) {
                        1 -> "ستُعرض مجدداً غداً لتثبيتها."
                        3 -> "ممتاز! جُدولت للمراجعة القادمة."
                        else -> "رائع! زاد الفاصل الزمني للمراجعة."
                    }
                    _snackbarMessage.value = label
                }
                .onFailure {
                    _snackbarMessage.value = friendlyArabicFirestoreError(it)
                }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            repo.deleteFlashcard(cardId).onFailure {
                _snackbarMessage.value = friendlyArabicFirestoreError(it)
            }
        }
    }

    // --- Study Plans ---

    fun clearPlanGenState() {
        _planGenState.value = null
    }

    fun generateStudyPlan(subjects: List<String>, dailyMinutes: Int, level: String, examDateText: String) {
        val cleanSubjects = subjects.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanSubjects.isEmpty()) {
            _snackbarMessage.value = "اختر مادة دراسية واحدة على الأقل."
            return
        }
        if (!canUseAi()) {
            _planGenState.value = UiState.Error("وصلت إلى الحد اليومي للباقة المجانية.")
            return
        }
        viewModelScope.launch {
            _planGenState.value = UiState.Loading
            aiRepo.generateStudyPlan(cleanSubjects, dailyMinutes.coerceIn(15, 480), level, examDateText)
                .onSuccess { (title, tasks) ->
                    val plan = StudyPlan(
                        title = title,
                        subjects = cleanSubjects,
                        dailyMinutes = dailyMinutes.toLong(),
                        currentLevel = level,
                        examDateText = examDateText,
                        tasks = tasks,
                        completedCount = 0L,
                        totalCount = tasks.size.toLong()
                    )
                    repo.saveStudyPlan(plan).onSuccess {
                        repo.incrementQuota("dailyAiCount")
                        _planGenState.value = UiState.Success(title)
                        _snackbarMessage.value = "تم إعداد خطتك الدراسية الذكية بنجاح!"
                    }.onFailure {
                        _planGenState.value = UiState.Error(friendlyArabicFirestoreError(it))
                    }
                }
                .onFailure { err ->
                    _planGenState.value = UiState.Error(err.message ?: "تعذر إنشاء الخطة الدراسية.")
                }
        }
    }

    fun toggleTaskCompleted(plan: StudyPlan, taskId: String) {
        val updated = plan.tasks.map { t ->
            if (t.id == taskId) t.copy(completed = !t.completed) else t
        }
        viewModelScope.launch {
            repo.updatePlanTasks(plan.id, updated).onFailure {
                _snackbarMessage.value = friendlyArabicFirestoreError(it)
            }
        }
    }

    fun updateTask(plan: StudyPlan, updatedTask: StudyTaskItem) {
        val updated = plan.tasks.map { t ->
            if (t.id == updatedTask.id) updatedTask else t
        }
        viewModelScope.launch {
            repo.updatePlanTasks(plan.id, updated)
                .onSuccess { _snackbarMessage.value = "تم تعديل المهمة." }
                .onFailure { _snackbarMessage.value = friendlyArabicFirestoreError(it) }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            repo.deleteStudyPlan(planId).onFailure {
                _snackbarMessage.value = friendlyArabicFirestoreError(it)
            }
        }
    }

    fun deleteAccount(onComplete: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repo.deleteAllUserData().onFailure {
                onError(friendlyArabicFirestoreError(it))
                return@launch
            }
            val user = Firebase.auth.currentUser
            if (user != null) {
                try {
                    user.delete().addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            onComplete()
                        } else {
                            // Even if Firebase requires recent re-auth for user.delete(), sign out cleanly
                            Firebase.auth.signOut()
                            onComplete()
                        }
                    }
                } catch (_: Exception) {
                    Firebase.auth.signOut()
                    onComplete()
                }
            } else {
                onComplete()
            }
        }
    }
}
