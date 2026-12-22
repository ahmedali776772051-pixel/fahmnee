package com.example.forsati.services

import com.example.forsati.types.CvAnalysisResult
import com.example.forsati.types.CvDraft

/**
 * محلل ومساعد محلي للسيرة الذاتية (DEMO بدون AI خارجي في المرحلة الأولى).
 */
object DemoCvAssistantService {

    fun analyze(draft: CvDraft): CvAnalysisResult {
        var score = 20
        val strengths = mutableListOf<String>()
        val suggestions = mutableListOf<String>()

        if (draft.fullName.trim().length >= 4) {
            score += 10
            strengths.add("الاسم الكامل واضح ومناسب لترويسة السيرة الذاتية.")
        } else {
            suggestions.add("أضف اسمك الكامل كما ترغب أن يظهر في بداية السيرة.")
        }

        if (draft.targetRole.trim().length >= 5) {
            score += 15
            strengths.add("المسمى أو الهدف المستهدف محدد بوضوح.")
        } else {
            suggestions.add("حدد المسمى الوظيفي أو المنحة المستهدفة لتخصيص السيرة.")
        }

        val summaryWords = draft.summary.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size
        if (summaryWords >= 12) {
            score += 20
            strengths.add("الملخص المهني يعطي انطباعاً سريعاً ومفيداً للمراجع.")
        } else {
            suggestions.add("وسّع الملخص المهني ليصل إلى جملتين أو ثلاث تبرز قيمتك المضافة.")
        }

        val skillsList = draft.skillsText.split(",", "،", "\n").map { it.trim() }.filter { it.isNotBlank() }
        if (skillsList.size >= 4) {
            score += 15
            strengths.add("تحتوي السيرة على ${skillsList.size} مهارات واضحة قابلة للمطابقة.")
        } else {
            suggestions.add("أضف 4 مهارات رئيسية على الأقل مفصولة بفاصلة.")
        }

        if (draft.experienceText.trim().length >= 25) {
            score += 10
            strengths.add("قسم الخبرات والمشاريع يحتوي على تفاصيل قابلة للتقييم.")
        } else {
            suggestions.add("أضف مشروعاً أو خبرة عملية واحدة على الأقل مع ذكر النتيجة التي حققتها.")
        }

        if (draft.educationText.trim().length >= 10) {
            score += 10
            strengths.add("المؤهل الدراسي واضح ومكتمل.")
        } else {
            suggestions.add("أدرج التخصص والجامعة أو المرحلة الدراسية الحالية.")
        }

        val finalScore = score.coerceAtMost(100)
        val formattedSkills = if (skillsList.isEmpty()) "لم تُضف مهارات بعد" else skillsList.joinToString(" • ")

        val preview = buildString {
            appendLine(draft.fullName.ifBlank { "الاسم الكامل" })
            appendLine(draft.targetRole.ifBlank { "المسمى المهني المستهدف" })
            appendLine("────────────────────────")
            appendLine("الملخص المهني:")
            appendLine(draft.summary.ifBlank { "أضف ملخصاً مهنياً موجزاً." })
            appendLine()
            appendLine("المهارات:")
            appendLine(formattedSkills)
            appendLine()
            appendLine("الخبرات والمشاريع:")
            appendLine(draft.experienceText.ifBlank { "أضف خبراتك أو مشاريعك الرئيسية." })
            appendLine()
            appendLine("التعليم:")
            appendLine(draft.educationText.ifBlank { "أضف المؤهل الدراسي والتخصص." })
        }.trim()

        return CvAnalysisResult(
            score = finalScore,
            strengths = strengths,
            suggestions = suggestions,
            formattedPreview = preview
        )
    }
}
