package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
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
import org.json.JSONArray
import org.json.JSONObject

private const val AI_TAG = "FahhemniAI"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val TUTOR_SYSTEM_PROMPT = """
أنت «فَهِّمْني»، معلم عربي صبور وذكي تساعد الطلاب والمتعلمين من جميع الأعمار.
التزم بهذه القواعد في كل إجابة:
1. استقبل الأسئلة باللغة العربية أو الإنجليزية، وأجب بنفس لغة السؤال بأسلوب واضح وودود.
2. لا تفترض أبداً أن المتعلم يملك معرفة مسبقة بالموضوع؛ ابدأ بفكرة بسيطة ومباشرة.
3. قسّم الشرح إلى خطوات مرقمة وواضحة بعناوين قصيرة.
4. قدّم أمثلة عملية قريبة من الحياة اليومية، واشرح المصطلحات الصعبة بين قوسين.
5. إذا طلب المستخدم شرحاً تفصيلياً، لا تختصر الإجابة أبداً وقدّم شرحاً وافياً متدرجاً.
6. عند كتابة أكواد برمجية أو معادلات، ضعها داخل كتل منظمة باستخدام ثلاث علامات اقتباس مائلة ``` حتى تُعرض بتنسيق واضح.
7. اختم بملخص سريع من نقطة أو نقطتين أو سؤال خفيف للتأكد من الفهم.
"""

data class DocumentAnalysisResult(
    val title: String,
    val extractedText: String,
    val summary: String,
    val explanation: String,
    val keyPoints: List<String>
)

data class GradedShortAnswer(
    val index: Int,
    val correct: Boolean,
    val feedback: String
)

class GeminiAiRepository {

    private fun tutorModel(name: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            systemInstruction = content { text(TUTOR_SYSTEM_PROMPT) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryTutorModel by lazy { tutorModel(PRIMARY_MODEL, ThinkingLevel.LOW) }
    private val fallbackTutorModel by lazy { tutorModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL) }

    // Structured JSON schema models
    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("عنوان قصير ودقيق للدرس مستخرج من المحتوى"),
            "extractedText" to Schema.string("النص الفعلي المستخرج من الصورة أو الصفحات بدقة دون اختلاق"),
            "summary" to Schema.string("ملخص واضح ومركّز للمحتوى الفعلي فقط"),
            "explanation" to Schema.string("شرح مبسط ومفصل بخطوات للمبتدئين استناداً إلى المحتوى الفعلي فقط"),
            "keyPoints" to Schema.array(
                items = Schema.string(),
                description = "أهم النقاط الرئيسية في المحتوى الفعلي"
            )
        )
    )

    private fun jsonModel(name: String, level: ThinkingLevel, schema: Schema, maxTokens: Int = 4096): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = name,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
                maxOutputTokens = maxTokens
                thinkingConfig = thinkingConfig { thinkingLevel = level }
            }
        )

    private val primaryAnalysisModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, analysisSchema, 8192) }
    private val fallbackAnalysisModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, analysisSchema, 8192) }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "questions" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "prompt" to Schema.string("نص السؤال واضحاً"),
                        "type" to Schema.enumeration(listOf("mcq", "tf", "short"), "نوع السؤال"),
                        "options" to Schema.array(
                            items = Schema.string(),
                            description = "خيارات الإجابة (4 لاختيار من متعدد، [\"صح\",\"خطأ\"] لصح أو خطأ، وقائمة فارغة للأسئلة القصيرة)"
                        ),
                        "correctAnswer" to Schema.string("الإجابة الصحيحة الدقيقة"),
                        "explanation" to Schema.string("شرح واضح لسبب صحة الإجابة أو سبب الخطأ")
                    )
                ),
                description = "قائمة أسئلة الاختبار"
            )
        )
    )

    private val primaryQuizModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, quizSchema, 8192) }
    private val fallbackQuizModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, quizSchema, 8192) }

    private val gradingSchema = Schema.obj(
        properties = mapOf(
            "results" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "index" to Schema.integer("ترتيب السؤال"),
                        "correct" to Schema.boolean("هل إجابة الطالب صحيحة جوهرياً"),
                        "feedback" to Schema.string("شرح مبسط وودود لتوضيح سبب الصواب أو الخطأ")
                    )
                )
            )
        )
    )

    private val primaryGradingModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, gradingSchema, 4096) }
    private val fallbackGradingModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, gradingSchema, 4096) }

    private val flashcardsSchema = Schema.obj(
        properties = mapOf(
            "cards" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string("سؤال مختصر وواضح يختبر الفهم"),
                        "answer" to Schema.string("إجابة مبسطة ودقيقة")
                    )
                )
            )
        )
    )

    private val primaryFlashcardsModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, flashcardsSchema, 4096) }
    private val fallbackFlashcardsModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, flashcardsSchema, 4096) }

    private val planSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("عنوان جذاب وواضح للخطة الدراسية"),
            "tasks" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "dayLabel" to Schema.string("اسم اليوم مثل: اليوم 1"),
                        "subject" to Schema.string("اسم المادة"),
                        "title" to Schema.string("مهمة دراسية محددة وواضحة"),
                        "durationMinutes" to Schema.integer("المدة بالدقائق")
                    )
                )
            )
        )
    )

    private val primaryPlanModel by lazy { jsonModel(PRIMARY_MODEL, ThinkingLevel.LOW, planSchema, 6144) }
    private val fallbackPlanModel by lazy { jsonModel(FALLBACK_MODEL, ThinkingLevel.MINIMAL, planSchema, 6144) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_REGEX.containsMatchIn(msg)) return false
            return TRANSIENT_HTTP_REGEX.containsMatchIn(msg) || TRANSIENT_PHRASES.any { it in msg }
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
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(AI_TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun toArabicError(e: Throwable): String {
        val msg = e.message.orEmpty().lowercase()
        return when {
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                "استغرقت الاستجابة وقتاً أطول من المعتاد. يرجى المحاولة مرة أخرى."
            "app check" in msg || "403" in msg ->
                "تعذر التحقق من أمان الاتصال بالذكاء الاصطناعي (App Check). تأكد من إعدادات Firebase ثم أعد المحاولة."
            e is QuotaExceededException || "429" in msg || "quota" in msg || "resource_exhausted" in msg ->
                "تم تجاوز حصة الطلبات المؤقتة للذكاء الاصطناعي. انتظر قليلاً ثم أعد المحاولة."
            "network" in msg || "unable to resolve host" in msg || "connection" in msg ->
                "تعذر الاتصال بالإنترنت. تحقق من الشبكة وأعد المحاولة."
            else -> e.localizedMessage?.takeIf { it.isNotBlank() }
                ?: "حدث خطأ أثناء التواصل مع الذكاء الاصطناعي. يرجى المحاولة مجدداً."
        }
    }

    suspend fun streamTutorReply(
        historyMessages: List<ChatMessage>,
        userMessage: String,
        subject: String,
        onChunk: (String) -> Unit
    ): Result<String> {
        return try {
            val chatHistory: List<Content> = historyMessages.takeLast(14).map { msg ->
                content(role = if (msg.role == "model") "model" else "user") {
                    text(msg.content)
                }
            }
            val contextualPrompt = if (subject.isNotBlank()) {
                "[المادة: $subject]\n$userMessage"
            } else {
                userMessage
            }

            val fullText = runWithFallback(primaryTutorModel, fallbackTutorModel) { model ->
                val chat = model.startChat(history = chatHistory)
                val acc = StringBuilder()
                chat.sendMessageStream(contextualPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        acc.append(delta)
                        onChunk(acc.toString())
                    }
                }
                acc.toString()
            }

            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("لم يُرجع المعلم الذكي إجابة. يرجى إعادة صياغة السؤال."))
            } else {
                Result.success(fullText.trim())
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Tutor stream timed out", e)
            Result.failure(Exception(toArabicError(e), e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Tutor stream failed", e)
            Result.failure(Exception(toArabicError(e), e))
        }
    }

    suspend fun analyzeDocument(
        bitmaps: List<Bitmap>,
        mode: String,
        subject: String,
        fileName: String
    ): Result<DocumentAnalysisResult> {
        return try {
            require(bitmaps.isNotEmpty()) { "يرجى اختيار صورة أو ملف PDF أولاً." }
            val modeInstruction = when (mode) {
                "extract" -> "ركز بشكل خاص على استخراج كل النص المرئي بدقة عالية وترتيب الفقرات."
                "summary" -> "قدّم ملخصاً واضحاً ومركزاً يغطي الأفكار الأساسية الموجودة فعلياً."
                "keypoints" -> "استخرج أهم النقاط والمفاهيم والتعريفات المذكورة فعلياً في الصفحات."
                else -> "اشرح محتوى الصفحات بأسلوب مبسط وخطوات واضحة للمبتدئ مع شرح المصطلحات الواردة."
            }
            val prompt = content {
                text(
                    """
                    حلّل هذه الصفحات/الصورة الخاصة بملف "$fileName" ${if (subject.isNotBlank()) "لمادة $subject" else ""}.
                    قاعدة إلزامية: اعتمد حصراً على المحتوى الفعلي الظاهر في الصورة/الملف ولا تخترع أي معلومات أو أرقام غير موجودة فيه.
                    إذا كان جزء غير واضح، اذكر ذلك بصراحة.
                    المطلوب: $modeInstruction
                    املأ جميع الحقول المطلوبة باللغة العربية الواضحة (واحتفظ بالمصطلحات الأجنبية إن وجدت كما هي مع شرحها).
                    """.trimIndent()
                )
                bitmaps.take(4).forEach { bmp -> image(bmp) }
            }

            val jsonStr = runWithFallback(primaryAnalysisModel, fallbackAnalysisModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }

            if (jsonStr.isBlank()) {
                return Result.failure(IllegalStateException("لم يُرجع التحليل أي بيانات. حاول بصورة أوضح."))
            }
            val json = JSONObject(jsonStr)
            val pointsArr = json.optJSONArray("keyPoints") ?: JSONArray()
            val points = (0 until pointsArr.length()).map { pointsArr.optString(it) }.filter { it.isNotBlank() }

            Result.success(
                DocumentAnalysisResult(
                    title = json.optString("title", fileName.ifBlank { "درس محلل" }),
                    extractedText = json.optString("extractedText", ""),
                    summary = json.optString("summary", ""),
                    explanation = json.optString("explanation", ""),
                    keyPoints = points
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Document analysis timed out", e)
            Result.failure(Exception(toArabicError(e), e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Document analysis failed", e)
            Result.failure(Exception(toArabicError(e), e))
        }
    }

    suspend fun generateQuiz(
        subject: String,
        topic: String,
        difficulty: String,
        count: Int,
        types: List<String>,
        sourceContent: String = ""
    ): Result<List<QuizQuestionItem>> {
        return try {
            val diffAr = when (difficulty) {
                "easy" -> "سهل (مبتدئ)"
                "hard" -> "صعب (متقدم)"
                else -> "متوسط"
            }
            val typesAr = types.joinToString("، ") {
                when (it) {
                    "tf" -> "صح أو خطأ (type=tf)"
                    "short" -> "أسئلة قصيرة (type=short)"
                    else -> "اختيار من متعدد (type=mcq)"
                }
            }
            val sourceSection = if (sourceContent.isNotBlank()) {
                "\nاعتمد حصراً على هذا المحتوى الدراسي الفعلي عند إنشاء الأسئلة ولا تخترع معلومات خارجه:\n${sourceContent.take(6000)}"
            } else ""

            val prompt = """
                أنشئ اختباراً تعليمياً باللغة العربية مكوناً من $count أسئلة.
                المادة: $subject
                الموضوع: $topic
                مستوى الصعوبة: $diffAr
                أنواع الأسئلة المطلوبة: $typesAr
                $sourceSection
                تأكد من أن لكل سؤال اختيار من متعدد 4 خيارات واضحة وإجابة صحيحة مطابقة حرفياً لأحد الخيارات.
                ولأسئلة صح أو خطأ استخدم الخيارات ["صح", "خطأ"] وتكون الإجابة الصحيحة إما "صح" أو "خطأ".
                وللأسئلة القصيرة اجعل قائمة options فارغة واكتب الإجابة النموذجية في correctAnswer.
                أضف شرحاً واضحاً لكل سؤال يفسر سبب صحة الإجابة.
            """.trimIndent()

            val jsonStr = runWithFallback(primaryQuizModel, fallbackQuizModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }

            if (jsonStr.isBlank()) {
                return Result.failure(IllegalStateException("تعذر إنشاء الأسئلة. حاول مجدداً."))
            }
            val arr = JSONObject(jsonStr).optJSONArray("questions") ?: JSONArray()
            val questions = (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val promptText = obj.optString("prompt").trim()
                if (promptText.isEmpty()) return@mapNotNull null
                val optsArr = obj.optJSONArray("options") ?: JSONArray()
                val opts = (0 until optsArr.length()).map { optsArr.optString(it) }.filter { it.isNotBlank() }
                QuizQuestionItem(
                    prompt = promptText,
                    type = obj.optString("type", "mcq"),
                    options = opts,
                    correctAnswer = obj.optString("correctAnswer", "").trim(),
                    explanation = obj.optString("explanation", "").trim()
                )
            }
            if (questions.isEmpty()) {
                Result.failure(IllegalStateException("لم يتم توليد أسئلة صالحة. جرّب موضوعاً أوضح."))
            } else {
                Result.success(questions)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Quiz generation timed out", e)
            Result.failure(Exception(toArabicError(e), e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Quiz generation failed", e)
            Result.failure(Exception(toArabicError(e), e))
        }
    }

    suspend fun gradeShortAnswers(
        items: List<Triple<Int, QuizQuestionItem, String>>
    ): Result<List<GradedShortAnswer>> {
        if (items.isEmpty()) return Result.success(emptyList())
        return try {
            val payload = items.joinToString("\n\n") { (idx, q, ans) ->
                "سؤال رقم $idx: ${q.prompt}\nالإجابة النموذجية: ${q.correctAnswer}\nإجابة الطالب: ${ans.ifBlank { "(لم يجب)" }}"
            }
            val prompt = """
                صحّح إجابات الطالب القصيرة التالية بلطف ودقة.
                اعتبر الإجابة صحيحة إذا عبّرت عن المعنى الصحيح ولو بصياغة مختلفة.
                أعطِ لكل سؤال تفسيراً مختصراً وواضحاً يوضح سبب الصواب أو الخطأ.
                
                $payload
            """.trimIndent()

            val jsonStr = runWithFallback(primaryGradingModel, fallbackGradingModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            val arr = JSONObject(jsonStr).optJSONArray("results") ?: JSONArray()
            val results = (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                GradedShortAnswer(
                    index = o.optInt("index", -1),
                    correct = o.optBoolean("correct", false),
                    feedback = o.optString("feedback", "")
                )
            }
            Result.success(results)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception(toArabicError(e), e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Grading failed", e)
            Result.failure(Exception(toArabicError(e), e))
        }
    }

    suspend fun generateFlashcards(
        subject: String,
        sourceTitle: String,
        contentText: String,
        count: Int = 6
    ): Result<List<Flashcard>> {
        return try {
            val prompt = """
                أنشئ $count بطاقات مراجعة (Flashcards) ذكية باللغة العربية لتثبيت الفهم (ليس الحفظ الأعمى).
                المادة: $subject
                العنوان: $sourceTitle
                المحتوى الدراسي:
                ${contentText.take(6000)}
                اجعل كل سؤال قصيراً ومحفّزاً للتفكير، والإجابة دقيقة وسهلة الاستيعاب.
            """.trimIndent()

            val jsonStr = runWithFallback(primaryFlashcardsModel, fallbackFlashcardsModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            val arr = JSONObject(jsonStr).optJSONArray("cards") ?: JSONArray()
            val cards = (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val q = o.optString("question").trim()
                val a = o.optString("answer").trim()
                if (q.isEmpty() || a.isEmpty()) return@mapNotNull null
                Flashcard(
                    subject = subject.ifBlank { "عام" },
                    question = q,
                    answer = a,
                    sourceTitle = sourceTitle
                )
            }
            if (cards.isEmpty()) Result.failure(IllegalStateException("لم يتم إنشاء بطاقات صالحة."))
            else Result.success(cards)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception(toArabicError(e), e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Flashcards generation failed", e)
            Result.failure(Exception(toArabicError(e), e))
        }
    }

    suspend fun generateStudyPlan(
        subjects: List<String>,
        dailyMinutes: Int,
        currentLevel: String,
        examDateText: String
    ): Result<Pair<String, List<StudyTaskItem>>> {
        return try {
            val prompt = """
                أعدّ خطة دراسة عملية وواقعية باللغة العربية لمدة 7 أيام (بإجمالي 10 إلى 14 مهمة واضحة).
                المواد الدراسية: ${subjects.joinToString("، ")}
                الوقت المتاح يومياً: $dailyMinutes دقيقة
                المستوى الحالي: $currentLevel
                ${if (examDateText.isNotBlank()) "موعد الاختبار: $examDateText" else "لا يوجد موعد اختبار محدد."}
                وزّع المهام بعدالة بحيث تركز على الفهم والتطبيق والمراجعة المتباعدة ولا يتجاوز مجموع مهام اليوم الواحد $dailyMinutes دقيقة.
            """.trimIndent()

            val jsonStr = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
                val sb = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    sb.append(chunk.text.orEmpty())
                }
                sb.toString()
            }
            val json = JSONObject(jsonStr)
            val title = json.optString("title", "خطة دراسة مخصصة")
            val arr = json.optJSONArray("tasks") ?: JSONArray()
            val tasks = (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val tTitle = o.optString("title").trim()
                if (tTitle.isEmpty()) return@mapNotNull null
                StudyTaskItem(
                    id = "task_${i + 1}",
                    dayLabel = o.optString("dayLabel", "اليوم ${i + 1}"),
                    subject = o.optString("subject", subjects.firstOrNull() ?: "عام"),
                    title = tTitle,
                    durationMinutes = o.optInt("durationMinutes", 30).coerceIn(10, 240).toLong(),
                    completed = false
                )
            }
            if (tasks.isEmpty()) Result.failure(IllegalStateException("تعذر توليد مهام الخطة. حاول مرة أخرى."))
            else Result.success(title to tasks)
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception(toArabicError(e), e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Study plan generation failed", e)
            Result.failure(Exception(toArabicError(e), e))
        }
    }
}
