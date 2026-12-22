package com.example.forsati.services

import com.example.forsati.types.ChatMessage
import com.example.forsati.types.ChatSource
import com.example.forsati.types.MessageSender
import com.example.forsati.types.Opportunity
import com.example.forsati.types.OpportunityCategory

/**
 * خدمة محلية تجريبية (DEMO) للوكيل الذكي في المرحلة الأولى.
 * لا تتصل بالإنترنت ولا تستخدم أي مفتاح API أو نموذج ذكاء اصطناعي خارجي.
 */
object DemoAgentService {

    val examplePrompts: List<String> = listOf(
        "ابحث لي عن منح ماجستير ممولة بالكامل",
        "أريد وظائف أو عمل حر عن بُعد",
        "هل توجد فرص تدريب في الأمن السيبراني أو المنتجات؟",
        "أفضل فرص تناسب مصمم UI/UX أو مطور"
    )

    fun createWelcomeMessage(): ChatMessage = ChatMessage(
        id = "agent-welcome",
        sender = MessageSender.AGENT,
        text = "أهلاً بك في وكيل فرصتي AI! هذه واجهة محادثة تجريبية للمرحلة الأولى تعمل محلياً على بيانات DEMO فقط (غير متصلة بالإنترنت حالياً).\n\nجرّب كتابة نوع الفرصة التي تبحث عنها وسأرشّح لك البطاقات المطابقة من الفهرس التجريبي مع توضيح مصادرها.",
        timestamp = "الآن",
        isWelcome = true
    )

    fun buildLocalDemoResponse(
        query: String,
        catalog: List<Opportunity>,
        messageId: String
    ): ChatMessage {
        val q = query.trim().lowercase()

        val matched = when {
            q.contains("منح") || q.contains("ماجستير") || q.contains("بكالوريوس") || q.contains("دراس") -> {
                catalog.filter { it.category == OpportunityCategory.SCHOLARSHIP }
            }
            q.contains("تدريب") || q.contains("أمن") || q.contains("سيبران") || q.contains("صيف") -> {
                catalog.filter {
                    it.category == OpportunityCategory.INTERNSHIP ||
                        it.title.contains("أمن") ||
                        it.tags.any { tag -> tag.contains("تدريب") }
                }
            }
            q.contains("عن بعد") || q.contains("عن بُعد") || q.contains("عمل حر") || q.contains("ريموت") || q.contains("تصميم") || q.contains("ui") -> {
                catalog.filter {
                    it.category == OpportunityCategory.REMOTE ||
                        it.workMode == com.example.forsati.types.WorkMode.REMOTE
                }
            }
            q.contains("وظيف") || q.contains("مطور") || q.contains("برمج") || q.contains("بيانات") -> {
                catalog.filter {
                    it.category == OpportunityCategory.JOB ||
                        it.title.contains("بيانات") ||
                        it.tags.any { tag -> tag.contains("برمجة") || tag.contains("بيانات") }
                }
            }
            else -> {
                val keywordHits = catalog.filter { opp ->
                    opp.title.lowercase().contains(q) ||
                        opp.summary.lowercase().contains(q) ||
                        opp.tags.any { it.lowercase().contains(q) }
                }
                if (keywordHits.isNotEmpty()) keywordHits else catalog.take(3)
            }
        }.take(3)

        val responseText = if (matched.isNotEmpty()) {
            "عرضت لك ${matched.size} نتائج مطابقة لطلبك «$query» من الفهرس التجريبي المحلي (DEMO). هذا البحث غير متصل بالإنترنت في المرحلة الأولى."
        } else {
            "لم أجد تطابقاً مباشراً في بيانات DEMO المحلية الحالية. سيتم تفعيل البحث الحي عبر الإنترنت في المرحلة الثانية."
        }

        val sources = matched.map { opp ->
            ChatSource(
                title = opp.demoSourceName,
                label = "DEMO محلي",
                note = opp.demoSourceNote
            )
        }.distinctBy { it.title }

        return ChatMessage(
            id = messageId,
            sender = MessageSender.AGENT,
            text = responseText,
            timestamp = "الآن",
            results = matched,
            sources = sources
        )
    }
}
