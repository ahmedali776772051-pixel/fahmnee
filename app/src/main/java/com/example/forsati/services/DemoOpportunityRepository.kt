package com.example.forsati.services

import com.example.forsati.types.ApplicationItem
import com.example.forsati.types.ApplicationStatus
import com.example.forsati.types.Opportunity
import com.example.forsati.types.OpportunityCategory
import com.example.forsati.types.UserProfile
import com.example.forsati.types.WorkMode

/**
 * مستودع بيانات تجريبية (DEMO) للمرحلة الأولى فقط.
 * لا يتصل بأي خادم أو قاعدة بيانات أو إنترنت.
 */
object DemoOpportunityRepository {

    val searchSuggestions: List<String> = listOf(
        "منحة ماجستير ممولة بالكامل في هندسة البيانات",
        "وظيفة مطور واجهات عن بعد بدون خبرة طويلة",
        "تدريب صيفي في الأمن السيبراني",
        "عمل حر في تصميم تجربة المستخدم UI/UX",
        "منحة بكالوريوس في الذكاء الاصطناعي"
    )

    val demoOpportunities: List<Opportunity> = listOf(
        Opportunity(
            id = "demo-sch-01",
            title = "منحة دراسات عليا في علوم البيانات والذكاء الاصطناعي (نموذج تجريبي)",
            organization = "معهد الأفق الأوروبي للأبحاث – DEMO",
            category = OpportunityCategory.SCHOLARSHIP,
            location = "ألمانيا / أوروبا",
            workMode = WorkMode.ONSITE,
            rewardLabel = "تمويل كامل + راتب شهري (DEMO)",
            deadline = "15 مارس 2027",
            postedLabel = "أُضيفت اليوم (تجريبي)",
            matchPercent = 94,
            summary = "بطاقة مثال تجريبي توضح كيف سيعرض تطبيق فرصتي AI المنح الدراسية الممولة بالكامل لدرجة الماجستير في التخصصات التقنية الحديثة مع تفاصيل الرسوم والمعيشة.",
            requirements = listOf(
                "درجة البكالوريوس في علوم الحاسب أو الهندسة أو تخصص ذي صلة.",
                "خطاب دافع يوضح الهدف البحثي والمهني.",
                "إجادة اللغة الإنجليزية بمستوى أكاديمي (IELTS 6.5 أو ما يعادله).",
                "رسالتا توصية أكاديميتان."
            ),
            benefits = listOf(
                "إعفاء كامل من الرسوم الدراسية.",
                "مخصص معيشي شهري طوال فترة الدراسة.",
                "تأمين صحي ودعم السفر الأولي.",
                "فرصة بحثية مع مختبرات متخصصة."
            ),
            applySteps = listOf(
                "تجهيز السيرة الذاتية الأكاديمية وخطاب الدافع.",
                "رفع كشف الدرجات وشهادة اللغة.",
                "مراجعة الطلب في قائمة متابعة الطلبات قبل الموعد النهائي."
            ),
            tags = listOf("ماجستير", "ذكاء اصطناعي", "ممولة بالكامل", "بيانات"),
            demoSourceName = "فهرس المنح التجريبي المحلي",
            demoSourceNote = "مثال DEMO للعرض فقط — سيتم ربط المصادر الرسمية الحية في المرحلة الثانية."
        ),
        Opportunity(
            id = "demo-job-01",
            title = "مطور تطبيقات موبايل وواجهات حديثة (نموذج تجريبي)",
            organization = "شركة مدار للحلول الرقمية – DEMO",
            category = OpportunityCategory.JOB,
            location = "عن بُعد (الشرق الأوسط)",
            workMode = WorkMode.REMOTE,
            rewardLabel = "راتب تنافسي شهري (DEMO)",
            deadline = "28 فبراير 2027",
            postedLabel = "منذ يومين (تجريبي)",
            matchPercent = 91,
            summary = "نموذج تجريبي لفرصة وظيفية مرنة تركز على بناء واجهات عربية عالية الجودة بتصميم متجاوب ودعم RTL كامل.",
            requirements = listOf(
                "خبرة عملية لا تقل عن سنة في تطوير واجهات التطبيقات أو الويب.",
                "فهم قوي لتصميم الواجهات المتجاوبة ودعم اللغة العربية RTL.",
                "القدرة على العمل ضمن فريق عن بُعد واستخدام Git."
            ),
            benefits = listOf(
                "ساعات عمل مرنة من أي مكان.",
                "ميزانية تطوير مهني ودورات سنوية.",
                "بيئة عمل تعاونية داعمة للتعلم المستمر."
            ),
            applySteps = listOf(
                "تحديث السيرة الذاتية وإضافة روابط المشاريع.",
                "إرفاق نموذج عملي يوضح جودة التصميم.",
                "تتبع مرحلة الفرز والمقابلة من صفحة الطلبات."
            ),
            tags = listOf("برمجة", "موبايل", "RTL", "عن بُعد", "واجهات"),
            demoSourceName = "فهرس الوظائف التجريبي المحلي",
            demoSourceNote = "بيانات توضيحية فقط ولا تمثل إعلان توظيف حي."
        ),
        Opportunity(
            id = "demo-int-01",
            title = "برنامج تدريب صيفي في الأمن السيبراني وتحليل المخاطر (نموذج تجريبي)",
            organization = "أكاديمية الدرع التقني – DEMO",
            category = OpportunityCategory.INTERNSHIP,
            location = "الرياض / هجين",
            workMode = WorkMode.HYBRID,
            rewardLabel = "مكافأة تدريب + شهادة (DEMO)",
            deadline = "10 أبريل 2027",
            postedLabel = "منذ 3 أيام (تجريبي)",
            matchPercent = 87,
            summary = "فرصة تدريب تجريبية لطلاب السنوات الأخيرة والخريجين الجدد لاكتساب مهارات عملية في تحليل الثغرات ومراقبة الشبكات.",
            requirements = listOf(
                "طالب جامعي أو حديث التخرج في الأمن السيبراني أو تقنية المعلومات.",
                "أساسيات الشبكات وأنظمة Linux.",
                "شغف بالتعلم العملي والالتزام بالبرنامج لمدة 10 أسابيع."
            ),
            benefits = listOf(
                "إشراف مباشر من مهندسين ذوي خبرة.",
                "مشاريع تطبيقية قابلة للإضافة للسيرة الذاتية.",
                "شهادة إتمام تدريب وإمكانية ترشيح للتوظيف."
            ),
            applySteps = listOf(
                "مراجعة متطلبات البرنامج وتجهيز السيرة.",
                "إكمال نموذج التقديم المبدئي.",
                "الاستعداد لمقابلة فنية قصيرة."
            ),
            tags = listOf("تدريب", "أمن سيبراني", "خريجين", "هجين"),
            demoSourceName = "دليل التدريب التجريبي المحلي",
            demoSourceNote = "محتوى DEMO محلي لعرض تجربة الاستخدام."
        ),
        Opportunity(
            id = "demo-rem-01",
            title = "مصمم تجربة وواجهة مستخدم UI/UX لمشاريع عربية (نموذج تجريبي)",
            organization = "استوديو نقطة للإبداع – DEMO",
            category = OpportunityCategory.REMOTE,
            location = "عن بُعد (عالمي)",
            workMode = WorkMode.REMOTE,
            rewardLabel = "عمل حر / تعاقد شهري (DEMO)",
            deadline = "مفتوح حالياً (تجريبي)",
            postedLabel = "منذ أسبوع (تجريبي)",
            matchPercent = 89,
            summary = "فرصة عمل عن بُعد تجريبية لمصمم واجهات يركز على بناء أنظمة تصميم نظيفة باللغة العربية وتجربة استخدام سلسة للهاتف والكمبيوتر.",
            requirements = listOf(
                "إتقان Figma وبناء Design Systems متكاملة.",
                "معرض أعمال يحتوي على مشروعين عربيين على الأقل.",
                "مهارة في التواصل الفعال والالتزام بالمواعيد."
            ),
            benefits = listOf(
                "حرية اختيار ساعات العمل اليومية.",
                "التعامل مع مشاريع تقنية متنوعة.",
                "إمكانية تمديد التعاقد لمشاريع طويلة المدى."
            ),
            applySteps = listOf(
                "تجهيز رابط معرض الأعمال.",
                "كتابة نبذة مختصرة عن أسلوب التصميم.",
                "متابعة حالة العرض عبر لوحة الطلبات."
            ),
            tags = listOf("تصميم", "UI/UX", "Figma", "عمل حر", "عن بُعد"),
            demoSourceName = "منصة العمل الحر التجريبية المحلية",
            demoSourceNote = "عرض تجريبي بدون اتصال بالإنترنت."
        ),
        Opportunity(
            id = "demo-sch-02",
            title = "منحة بكالوريوس التميز في هندسة البرمجيات (نموذج تجريبي)",
            organization = "مؤسسة جسور للتعليم – DEMO",
            category = OpportunityCategory.SCHOLARSHIP,
            location = "ماليزيا / آسيا",
            workMode = WorkMode.ONSITE,
            rewardLabel = "تمويل جزئي 75% (DEMO)",
            deadline = "30 مايو 2027",
            postedLabel = "منذ 4 أيام (تجريبي)",
            matchPercent = 82,
            summary = "مثال تجريبي لمنحة دراسية مخصصة للطلبة المتفوقين الراغبين بدراسة هندسة البرمجيات وعلوم الحاسب بالخارج.",
            requirements = listOf(
                "شهادة الثانوية العامة بمعدل ممتاز.",
                "مقال قصير حول مشروع أو مبادرة تطوعية.",
                "شهادة إثبات مستوى في اللغة الإنجليزية."
            ),
            benefits = listOf(
                "تغطية 75% من الرسوم الدراسية.",
                "إرشاد أكاديمي ومهني للطلبة الدوليين.",
                "أنشطة طلابية ومجتمع خريجين واسع."
            ),
            applySteps = listOf(
                "تجميع الشهادات الدراسية المترجمة.",
                "كتابة المقال التعريفي.",
                "متابعة تحديثات القبول المبدئي."
            ),
            tags = listOf("بكالوريوس", "برمجيات", "هندسة", "تمويل جزئي"),
            demoSourceName = "فهرس المنح التجريبي المحلي",
            demoSourceNote = "بيانات نموذجية لأغراض اختبار الواجهة."
        ),
        Opportunity(
            id = "demo-job-02",
            title = "محلل بيانات وتسويق رقمي (نموذج تجريبي)",
            organization = "منصة نمو للتجارة الإلكترونية – DEMO",
            category = OpportunityCategory.JOB,
            location = "دبي / هجين",
            workMode = WorkMode.HYBRID,
            rewardLabel = "دوام كامل + حوافز (DEMO)",
            deadline = "12 مارس 2027",
            postedLabel = "منذ 5 أيام (تجريبي)",
            matchPercent = 79,
            summary = "نموذج وظيفي تجريبي لمن يجيد قراءة مؤشرات الأداء وتحويل البيانات إلى توصيات عملية لنمو المنتجات الرقمية.",
            requirements = listOf(
                "إجادة Excel وSQL وأدوات لوحات المعلومات.",
                "قدرة على تحليل سلوك المستخدم وتقارير الحملات.",
                "مهارة عرض النتائج بوضوح للفريق."
            ),
            benefits = listOf(
                "عمل هجين (يومان عن بُعد أسبوعياً).",
                "تأمين طبي وحوافز أداء ربع سنوية.",
                "فرصة ترقية سريعة في فريق البيانات."
            ),
            applySteps = listOf(
                "إبراز نتائج رقمية في سيرتك الذاتية.",
                "تقديم طلب مباشر وحفظه للمتابعة.",
                "الاستعداد لاختبار تحليل بيانات مبسط."
            ),
            tags = listOf("تحليل بيانات", "تسويق", "SQL", "هجين"),
            demoSourceName = "فهرس الوظائف التجريبي المحلي",
            demoSourceNote = "بيانات تجريبية DEMO للمرحلة الأولى."
        ),
        Opportunity(
            id = "demo-int-02",
            title = "تدريب عن بُعد في إدارة المنتجات الرقمية (نموذج تجريبي)",
            organization = "مبادرة روّاد المنتج – DEMO",
            category = OpportunityCategory.INTERNSHIP,
            location = "عن بُعد بالكامل",
            workMode = WorkMode.REMOTE,
            rewardLabel = "تدريب مدفوع جزئياً (DEMO)",
            deadline = "20 أبريل 2027",
            postedLabel = "منذ 6 أيام (تجريبي)",
            matchPercent = 85,
            summary = "برنامج عملي تجريبي يدرّبك على كتابة قصص المستخدمين، تحديد الأولويات، والتنسيق بين التصميم والبرمجة.",
            requirements = listOf(
                "مهارات تنظيم وتواصل ممتازة.",
                "الاهتمام بمنتجات الويب والتطبيقات الذكية.",
                "إمكانية الالتزام 15 ساعة أسبوعياً."
            ),
            benefits = listOf(
                "جلسات توجيه أسبوعية مع مديري منتجات.",
                "بناء دراسة حالة حقيقية في ملفك المهني.",
                "مرونة كاملة في الوقت."
            ),
            applySteps = listOf(
                "صياغة رسالة تعريف مختصرة.",
                "إرسال السيرة الذاتية عبر خطوة واحدة.",
                "متابعة التقييم الأولي في لوحة التطبيق."
            ),
            tags = listOf("إدارة منتجات", "تدريب", "عن بُعد", "مبتدئين"),
            demoSourceName = "دليل التدريب التجريبي المحلي",
            demoSourceNote = "مثال تجريبي غير متصل بخادم."
        ),
        Opportunity(
            id = "demo-rem-02",
            title = "كاتب محتوى تقني وباحث فرص باللغة العربية (نموذج تجريبي)",
            organization = "شبكة مسار المعرفية – DEMO",
            category = OpportunityCategory.REMOTE,
            location = "عن بُعد (مرن)",
            workMode = WorkMode.REMOTE,
            rewardLabel = "بالقطعة / مشروع (DEMO)",
            deadline = "مفتوح حالياً (تجريبي)",
            postedLabel = "منذ أسبوعين (تجريبي)",
            matchPercent = 88,
            summary = "مهمة عمل حر تجريبية لإعداد أدلة عربية مبسطة حول المنح الدراسية وأفضل ممارسات كتابة السيرة الذاتية والمهن الرقمية.",
            requirements = listOf(
                "أسلوب كتابة عربي سلس وخالٍ من الأخطاء.",
                "قدرة على البحث والتحقق من المعلومات وتلخيصها.",
                "الالتزام بجداول التسليم الأسبوعية."
            ),
            benefits = listOf(
                "العمل بالكامل عن بُعد.",
                "مكافأة واضحة لكل دليل أو مقال.",
                "إمكانية النشر باسمك المهني."
            ),
            applySteps = listOf(
                "إرفاق نموذجين سابقين من كتاباتك.",
                "تحديد التوفر الأسبوعي.",
                "متابعة حالة القبول داخل التطبيق."
            ),
            tags = listOf("كتابة محتوى", "عمل حر", "عربي", "عن بُعد"),
            demoSourceName = "منصة العمل الحر التجريبية المحلية",
            demoSourceNote = "نموذج DEMO تجريبي فقط."
        )
    )

    val initialSavedIds: Set<String> = setOf("demo-sch-01", "demo-job-01")

    val initialApplications: List<ApplicationItem> = listOf(
        ApplicationItem(
            id = "app-demo-1",
            opportunityId = "demo-sch-01",
            status = ApplicationStatus.PREPARING,
            updatedAt = "اليوم (تجريبي)",
            note = "جارٍ مراجعة خطاب الدافع وترجمة كشف الدرجات."
        ),
        ApplicationItem(
            id = "app-demo-2",
            opportunityId = "demo-job-01",
            status = ApplicationStatus.SUBMITTED,
            updatedAt = "أمس (تجريبي)",
            note = "تم تجهيز معرض الأعمال وإضافة روابط المشاريع."
        ),
        ApplicationItem(
            id = "app-demo-3",
            opportunityId = "demo-int-01",
            status = ApplicationStatus.INTERVIEW,
            updatedAt = "منذ 3 أيام (تجريبي)",
            note = "مراجعة أساسيات الشبكات استعداداً للمقابلة."
        )
    )

    val initialProfile = UserProfile(
        fullName = "أحمد السالم (ملف تجريبي)",
        headline = "طالب هندسة برمجيات ومهتم بالذكاء الاصطناعي وتطوير التطبيقات",
        email = "demo.user@forsati.local",
        location = "العالم العربي",
        educationLevel = "بكالوريوس (سنة رابعة)",
        fieldOfStudy = "هندسة البرمجيات وعلوم الحاسب",
        experienceSummary = "مشروعات جامعية في بناء واجهات عربية متجاوبة وتحليل البيانات الأساسية.",
        careerGoal = "الحصول على منحة ماجستير ممولة أو فرصة عمل عن بُعد في تطوير المنتجات الرقمية.",
        skills = listOf("تصميم واجهات", "تحليل بيانات", "كتابة تقنية", "تطوير تطبيقات", "إدارة وقت"),
        languages = listOf("العربية (اللغة الأم)", "الإنجليزية (جيد جداً)")
    )
}
