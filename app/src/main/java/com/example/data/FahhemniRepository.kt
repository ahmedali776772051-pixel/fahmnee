package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FahhemniRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("يجب تسجيل الدخول بحساب Google قبل الوصول إلى البيانات.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    private fun <T> Flow<T>.handleStreamErrors(uid: String, operation: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, operation, path)
            }
            throw error
        }

    // --- Profile ---

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val path = "users/$uid"
        return try {
            val ref = userDoc(uid)
            val snap = ref.get().await()
            val today = todayQuotaKey()
            if (!snap.exists()) {
                val payload = mutableMapOf<String, Any?>(
                    "displayName" to (user.displayName?.trim()?.take(80)?.ifBlank { null } ?: "متعلّم فَهِّمْني"),
                    "email" to (user.email?.trim()?.take(160) ?: ""),
                    "photoUrl" to user.photoUrl?.toString()?.take(500),
                    "planTier" to "free",
                    "themeMode" to "system",
                    "languageCode" to "ar",
                    "educationLevel" to "طالب جامعي",
                    "favoriteSubjects" to emptyList<String>(),
                    "completedLessonsCount" to 0L,
                    "streakDays" to 1L,
                    "dailyAiCount" to 0L,
                    "dailyQuizCount" to 0L,
                    "dailyAnalysisCount" to 0L,
                    "quotaDate" to today,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(payload).await()
            } else {
                val existingDate = snap.getString("quotaDate") ?: ""
                if (existingDate != today) {
                    ref.update(
                        mapOf(
                            "quotaDate" to today,
                            "dailyAiCount" to 0L,
                            "dailyQuizCount" to 0L,
                            "dailyAnalysisCount" to 0L,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snap ->
                    if (!snap.exists()) null
                    else snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleStreamErrors(uid, OperationType.GET, path)
        )
    }

    suspend fun updateProfile(
        displayName: String,
        educationLevel: String,
        favoriteSubjects: List<String>
    ): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "الاسم لا يمكن أن يكون فارغاً." }
            userDoc(uid).update(
                mapOf(
                    "displayName" to cleanName,
                    "educationLevel" to educationLevel.trim().take(60),
                    "favoriteSubjects" to favoriteSubjects.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(12),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateThemeMode(mode: ThemeMode): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            userDoc(uid).update(
                mapOf(
                    "themeMode" to mode.wireValue,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun incrementQuota(field: String, incrementLessons: Boolean = false): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            path = "users/$uid"
            val ref = userDoc(uid)
            val snap = ref.get().await()
            val today = todayQuotaKey()
            val existingDate = snap.getString("quotaDate") ?: ""
            val updates = mutableMapOf<String, Any>(
                "quotaDate" to today,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingDate != today) {
                updates["dailyAiCount"] = if (field == "dailyAiCount") 1L else 0L
                updates["dailyQuizCount"] = if (field == "dailyQuizCount") 1L else 0L
                updates["dailyAnalysisCount"] = if (field == "dailyAnalysisCount") 1L else 0L
            } else {
                updates[field] = FieldValue.increment(1L)
            }
            if (incrementLessons) {
                updates["completedLessonsCount"] = FieldValue.increment(1L)
            }
            ref.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Activities ---

    fun observeActivities(limit: Long = 10L): Flow<List<ActivityEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/activities"
        emitAll(
            userDoc(uid).collection("activities")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit)
                .snapshots()
                .map { snap -> snap.toObjects(ActivityEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun logActivity(kind: String, title: String, subtitle: String): Result<Unit> {
        var path = "users/unknown/activities"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("activities").document()
            path = ref.path
            ref.set(
                mapOf(
                    "kind" to kind,
                    "title" to title.trim().take(160).ifEmpty { "نشاط تعليمي" },
                    "subtitle" to subtitle.trim().take(200),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Conversations & Messages ---

    fun observeConversations(): Flow<List<Conversation>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/conversations"
        emitAll(
            userDoc(uid).collection("conversations")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/conversations/$conversationId/messages"
        emitAll(
            userDoc(uid).collection("conversations").document(conversationId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun createConversation(title: String, subject: String): Result<String> {
        var path = "users/unknown/conversations"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("conversations").document()
            path = ref.path
            ref.set(
                mapOf(
                    "title" to title.trim().take(120).ifEmpty { "محادثة جديدة" },
                    "subject" to subject.trim().take(60),
                    "lastMessagePreview" to "",
                    "messageCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMessage(
        conversationId: String,
        role: String,
        content: String,
        subject: String
    ): Result<Unit> {
        var path = "users/unknown/conversations/$conversationId/messages"
        return try {
            val uid = requireUserId()
            val convRef = userDoc(uid).collection("conversations").document(conversationId)
            val msgRef = convRef.collection("messages").document()
            path = msgRef.path
            val safeContent = content.trim().take(20000)
            require(safeContent.isNotEmpty())
            val msgPayload = mutableMapOf<String, Any?>(
                "role" to role,
                "content" to safeContent,
                "subject" to subject.trim().take(60).ifEmpty { null },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            msgRef.set(msgPayload).await()
            convRef.update(
                mapOf(
                    "lastMessagePreview" to safeContent.replace("\n", " ").take(180),
                    "messageCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(conversationId: String): Result<Unit> {
        var path = "users/unknown/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            val convRef = userDoc(uid).collection("conversations").document(conversationId)
            path = convRef.path
            val msgs = convRef.collection("messages").get().await()
            for (doc in msgs.documents) {
                doc.reference.delete().await()
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Analyzed Documents ---

    fun observeDocuments(): Flow<List<AnalyzedDocument>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/documents"
        emitAll(
            userDoc(uid).collection("documents")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(AnalyzedDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveDocument(doc: AnalyzedDocument): Result<String> {
        var path = "users/unknown/documents"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("documents").document()
            path = ref.path
            val payload = mutableMapOf<String, Any?>(
                "title" to doc.title.trim().take(160).ifEmpty { "درس محلل" },
                "subject" to doc.subject.trim().take(60).ifEmpty { null },
                "sourceType" to if (doc.sourceType == "pdf") "pdf" else "image",
                "analysisMode" to doc.analysisMode.trim().take(40).ifEmpty { "explain" },
                "extractedText" to doc.extractedText.take(20000),
                "summary" to doc.summary.take(10000),
                "explanation" to doc.explanation.take(20000),
                "keyPoints" to doc.keyPoints.map { it.take(400) }.take(30),
                "pageCount" to doc.pageCount.coerceIn(0L, 500L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            logActivity("document", doc.title.take(160), "تحليل ${if (doc.sourceType == "pdf") "ملف PDF" else "صورة"}")
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDocument(docId: String): Result<Unit> {
        var path = "users/unknown/documents/$docId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("documents").document(docId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Quizzes ---

    fun observeQuizzes(): Flow<List<QuizRecord>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/quizzes"
        emitAll(
            userDoc(uid).collection("quizzes")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(QuizRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveQuiz(quiz: QuizRecord): Result<String> {
        var path = "users/unknown/quizzes"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("quizzes").document()
            path = ref.path
            val safeQuestions = quiz.questions.take(20)
            val payload = mapOf(
                "subject" to quiz.subject.trim().take(80).ifEmpty { "عام" },
                "topic" to quiz.topic.trim().take(160).ifEmpty { "مراجعة عامة" },
                "difficulty" to when (quiz.difficulty) {
                    "easy", "hard" -> quiz.difficulty
                    else -> "medium"
                },
                "questionTypes" to quiz.questionTypes.take(5),
                "questionCount" to safeQuestions.size.coerceIn(1, 20).toLong(),
                "questions" to safeQuestions.map { it.toMap() },
                "userAnswers" to quiz.userAnswers.take(20).map { it.take(1000) },
                "score" to quiz.score.coerceIn(0L, 20L),
                "percentage" to quiz.percentage.coerceIn(0L, 100L),
                "levelLabel" to quiz.levelLabel.take(60),
                "finished" to quiz.finished,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            if (quiz.finished) {
                logActivity("quiz", "اختبار ${quiz.topic.take(80)}", "النتيجة: ${quiz.percentage}% — ${quiz.levelLabel}")
            }
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteQuiz(quizId: String): Result<Unit> {
        var path = "users/unknown/quizzes/$quizId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("quizzes").document(quizId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Flashcards ---

    fun observeFlashcards(): Flow<List<Flashcard>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/flashcards"
        emitAll(
            userDoc(uid).collection("flashcards")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(Flashcard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun addFlashcards(cards: List<Flashcard>): Result<Int> {
        var path = "users/unknown/flashcards"
        return try {
            val uid = requireUserId()
            var added = 0
            val now = System.currentTimeMillis()
            for (card in cards.take(25)) {
                val q = card.question.trim().take(1000)
                val a = card.answer.trim().take(4000)
                if (q.isEmpty() || a.isEmpty()) continue
                val ref = userDoc(uid).collection("flashcards").document()
                path = ref.path
                ref.set(
                    mapOf(
                        "subject" to card.subject.trim().take(80).ifEmpty { "عام" },
                        "question" to q,
                        "answer" to a,
                        "sourceTitle" to card.sourceTitle.trim().take(160),
                        "intervalDays" to 0L,
                        "easeFactor" to 2.5,
                        "repetitions" to 0L,
                        "dueDateMillis" to now,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                added++
            }
            if (added > 0) {
                logActivity("flashcard", "بطاقات مراجعة جديدة", "تمت إضافة $added بطاقة لمادة ${cards.first().subject}")
            }
            Result.success(added)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewFlashcard(card: Flashcard, quality: Int): Result<Unit> {
        var path = "users/unknown/flashcards/${card.id}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("flashcards").document(card.id)
            path = ref.path
            val result = SpacedRepetition.compute(card, quality)
            ref.update(
                mapOf(
                    "intervalDays" to result.intervalDays,
                    "easeFactor" to result.easeFactor,
                    "repetitions" to result.repetitions,
                    "dueDateMillis" to result.dueDateMillis,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteFlashcard(cardId: String): Result<Unit> {
        var path = "users/unknown/flashcards/$cardId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("flashcards").document(cardId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Study Plans ---

    fun observeStudyPlans(): Flow<List<StudyPlan>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/studyPlans"
        emitAll(
            userDoc(uid).collection("studyPlans")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(StudyPlan::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .handleStreamErrors(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveStudyPlan(plan: StudyPlan): Result<String> {
        var path = "users/unknown/studyPlans"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("studyPlans").document()
            path = ref.path
            val safeTasks = plan.tasks.take(60)
            val completed = safeTasks.count { it.completed }.toLong()
            ref.set(
                mapOf(
                    "title" to plan.title.trim().take(140).ifEmpty { "خطتي الدراسية" },
                    "subjects" to plan.subjects.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(12),
                    "dailyMinutes" to plan.dailyMinutes.coerceIn(10L, 600L),
                    "currentLevel" to plan.currentLevel.trim().take(60).ifEmpty { "متوسط" },
                    "examDateText" to plan.examDateText.trim().take(40),
                    "tasks" to safeTasks.map { it.toMap() },
                    "completedCount" to completed,
                    "totalCount" to safeTasks.size.toLong(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logActivity("plan", plan.title.take(120), "${safeTasks.size} مهام دراسية موزعة بذكاء")
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePlanTasks(planId: String, tasks: List<StudyTaskItem>): Result<Unit> {
        var path = "users/unknown/studyPlans/$planId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("studyPlans").document(planId)
            path = ref.path
            val safeTasks = tasks.take(60)
            val completed = safeTasks.count { it.completed }.toLong()
            ref.update(
                mapOf(
                    "tasks" to safeTasks.map { it.toMap() },
                    "completedCount" to completed,
                    "totalCount" to safeTasks.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyPlan(planId: String): Result<Unit> {
        var path = "users/unknown/studyPlans/$planId"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid).collection("studyPlans").document(planId)
            path = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Account Deletion (Owner Data Cleanup) ---

    suspend fun deleteAllUserData(): Result<Unit> {
        var path = "users/unknown"
        return try {
            val uid = requireUserId()
            val uRef = userDoc(uid)
            path = uRef.path

            val convs = uRef.collection("conversations").get().await()
            for (conv in convs.documents) {
                val msgs = conv.reference.collection("messages").get().await()
                for (m in msgs.documents) m.reference.delete().await()
                conv.reference.delete().await()
            }
            for (sub in listOf("documents", "quizzes", "flashcards", "studyPlans", "activities")) {
                val docs = uRef.collection(sub).get().await()
                for (d in docs.documents) d.reference.delete().await()
            }
            uRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
