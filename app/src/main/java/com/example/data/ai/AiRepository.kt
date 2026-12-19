package com.example.data.ai

import com.example.data.model.AiOutput
import com.example.data.model.BayanStyle
import com.example.data.model.BayanType
import com.example.data.model.FahmTool
import kotlinx.coroutines.delay

/**
 * Single AI boundary for all generative and analytical operations in Wijhah.
 *
 * Currently backed by [PlaceholderAiRepository] because Firebase setup was declined.
 * When Firebase AI Logic is enabled, replace the binding with a FirebaseAiRepository
 * implementation calling `Firebase.ai` without changing any ViewModel or UI code.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun analyzeDocument(
        documentTitle: String,
        documentText: String,
        tool: FahmTool
    ): AiOutput

    suspend fun generateBayanContent(
        topic: String,
        type: BayanType,
        style: BayanStyle,
        targetWordCount: Int,
        notes: String
    ): AiOutput
}

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override suspend fun analyzeDocument(
        documentTitle: String,
        documentText: String,
        tool: FahmTool
    ): AiOutput {
        delay(650)
        val cleanTitle = documentTitle.ifBlank { "مستند بدون عنوان" }
        val wordCount = documentText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val previewExcerpt = documentText
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .take(3)
            .joinToString(" ")
            .take(180)
            .ifBlank { "لم يتم إدراج نص كافٍ للعرض." }

        val noticeHeader = "⚠ نتيجة تجريبية مؤقتة (Placeholder)\nيتطلب التحليل الفعلي بالذكاء الاصطناعي تفعيل Firebase AI Logic في المشروع.\n────────────────────\n\n"

        val body = when (tool) {
            FahmTool.SUMMARY -> """
                ${noticeHeader}■ خلاصة مقترحة لملف: $cleanTitle
                • حجم النص المُدخَل: $wordCount كلمة تقريباً.
                • مقتطف من بداية المحتوى: «$previewExcerpt»

                هذا نموذج توضيحي لشكل التلخيص الذكي الذي يجمع الفكرة الجامعة للنص، ويربط مقدماته بنتائجه بأسلوب موجز وواضح يساعد على المراجعة السريعة قبل الدراسة أو المشاركة.
                • الفكرة المحورية: يظهر من سياق النص تركيزه على عرض مفهوم أو قضية محددة وتوضيح أبعادها.
                • التوصية: بعد تفعيل Firebase، سيقوم نموذج Gemini بقراءة كامل المحتوى وإنتاج ملخص دقيق ومخصص له.
            """.trimIndent()

            FahmTool.EXPLAIN -> """
                ${noticeHeader}■ شرح مبسّط لمحتوى: $cleanTitle
                • عدد الكلمات المرفقة: $wordCount كلمة.
                • مطلع النص: «$previewExcerpt»

                نموذج الشرح التفاعلي يعيد صياغة المفاهيم المعقّدة بأسلوب تعليمي متدرج:
                1. التعريف الأساسي: تقديم معنى كل مصطلح رئيسي بلغة عربية سهلة.
                2. الربط بالواقع: ضرب أمثلة عملية تقرّب المعنى إلى الذهن.
                3. الخلاصة التربوية: تثبيت الدرس المستفاد في جملة جامعة يسهل تذكّرها.
            """.trimIndent()

            FahmTool.MAIN_IDEAS -> """
                ${noticeHeader}■ الأفكار الرئيسية (نموذج تجريبي) — $cleanTitle
                1. المحور الأول: بناء الفكرة المركزية وتحديد الغاية الأساسية من النص.
                2. المحور الثاني: تفصيل الدوافع والمعطيات التي يدور حولها المحتوى المستورد ($wordCount كلمة).
                3. المحور الثالث: استخلاص الأثر العملي والتطبيقات الممكنة في الحياة اليومية.
                4. المحور الرابع: القيم التوجيهية التي تربط المعرفة بالسلوك النافع.

                مقتطف مرجعي من النص: «$previewExcerpt»
            """.trimIndent()

            FahmTool.KEY_POINTS -> """
                ${noticeHeader}■ النقاط المهمة (نموذج تجريبي) — $cleanTitle
                • [1] تحديد الفكرة الافتتاحية المقتبسة: «$previewExcerpt».
                • [2] إبراز أهم المصطلحات والعلاقات المنهجية داخل النص.
                • [3] التمييز بين الحقائق الأساسية والأمثلة التوضيحية.
                • [4] صياغة خطوات عملية قابلة للتنفيذ والحفظ في المكتبة.
                • [5] إجمالي الكلمات التي جرى فحصها محلياً: $wordCount كلمة.
            """.trimIndent()

            FahmTool.ORGANIZE -> """
                ${noticeHeader}■ إعادة تنظيم المعلومات (هيكل مقترح) — $cleanTitle
                أولاً: المقدمة والتمهيد
                  — عرض السياق العام للوثيقة ($wordCount كلمة).
                  — مطلع النص: «$previewExcerpt».

                ثانياً: المحاور التفصيلية
                  — أ) المفاهيم الأساسية والتعريفات.
                  — ب) الأدلة والأمثلة والتفاصيل الداعمة.
                  — ج) الإشكالات أو الأسئلة التي يعالجها النص.

                ثالثاً: الخاتمة والتطبيقات
                  — خلاصة مركّزة وأبرز التوصيات العملية.
            """.trimIndent()

            FahmTool.QUESTIONS -> """
                ${noticeHeader}■ أسئلة فهم ومراجعة (نموذج تجريبي) — $cleanTitle
                1. ما الفكرة المحورية التي افتُتح بها المستند بناءً على مطلعه: «$previewExcerpt»؟
                2. ما أبرز المحاور الفرعية التي يمكن تقسيم النص ($wordCount كلمة) إليها؟
                3. اذكر نقطتين عمليتين يمكن تطبيقهما من قراءتك لهذا المحتوى.
                4. كيف تلخّص الرسالة الأساسية للوثيقة في جملتين فقط؟
                5. سؤال تأمّلي: ما الذي تضيفه هذه القراءة إلى معرفتك أو ممارستك اليومية؟
            """.trimIndent()
        }

        return AiOutput(
            title = "${tool.arTitle} — $cleanTitle",
            content = body,
            isPlaceholder = true
        )
    }

    override suspend fun generateBayanContent(
        topic: String,
        type: BayanType,
        style: BayanStyle,
        targetWordCount: Int,
        notes: String
    ): AiOutput {
        delay(750)
        val safeTarget = targetWordCount.coerceIn(100, 2000)
        val cleanTopic = topic.trim().ifBlank { "السكينة والطمأنينة في زحام الحياة" }
        val extraNote = notes.trim().takeIf { it.isNotEmpty() }

        val noticeHeader = "⚠ مسودة تجريبية مؤقتة (Placeholder)\nيتطلب التوليد الفعلي بالذكاء الاصطناعي تفعيل Firebase AI Logic للاتصال بـ Gemini.\n────────────────────\n\n"

        val baseSections = mutableListOf(
            "بسم الله الرحمن الرحيم، والحمد لله الذي بنعمته تتم الصالحات.",
            "■ $cleanTopic",
            "النَّوْع: ${type.arLabel}  |  الأُسْلُوب: ${style.arLabel}  |  الطول المطلوب: $safeTarget كلمة",
            "",
            "في مسار الحياة المتسارع، تظل حاجة الإنسان إلى وقفةٍ صادقة مع نفسه أعظم من كل صخب؛ ولعلّ الحديث عن «$cleanTopic» يفتح لنا باباً واسعاً من التأمل الهادئ والنظر البصير. فالكلمة الطيبة حين تصدر عن صدقٍ وتُصاغ بأسلوبٍ ${style.arLabel}، تصل إلى القلب قبل أن تبلغ الأذن، وتغرس في الروح طمأنينةً تستمدّ نورها من الإيمان والعمل الصالح.",
            "",
            "إن القيمة الحقيقية لموضوع «$cleanTopic» لا تقف عند حدود التنظير فحسب، بل تتجلى في تفاصيل يومنا: في إحسان النية عند البدء، وفي الإتقان أثناء العمل، وفي حفظ التوازن بين مسؤوليات الدنيا ومقاصد الآخرة. وقد علّمنا الهدي النبوي أن قليلَ الخير الدائم أبقى أثراً وأعظم بركةً من كثيرٍ منقطع، وأن وجهة الإنسان الصالحة تبدأ بخطوة واعية يتبعها ثباتٌ وتوكّل."
        )

        if (extraNote != null) {
            baseSections.add("")
            baseSections.add("■ توجيهاتك المُدرجة للربط:")
            baseSections.add("«$extraNote»")
        }

        val reflectionParagraph = "ومتى ما تأمّلنا في أبعاد هذه المعاني وجدنا أنها تدعونا إلى الرفق بأنفسنا وبالناس، وإلى استثمار الوقت فيما ينفع، وإلى جعل الذكر والتفكّر زاداً يومياً يجدّد العزيمة ويهذّب السلوك. فالقلوب المطمئنة هي الأقدر على البناء والعطاء ونشر الخير حيثما حلّت."

        // Expand gently to illustrate the selected word budget while remaining crisp & readable
        val targetRepeats = when {
            safeTarget >= 1200 -> 3
            safeTarget >= 600 -> 2
            else -> 1
        }
        repeat(targetRepeats) { idx ->
            baseSections.add("")
            baseSections.add("• محور تأمّلي (${idx + 1}): $reflectionParagraph")
        }

        baseSections.add("")
        baseSections.add("خاتمة:")
        baseSections.add("نسأل الله تعالى أن يجعلنا ممن يستمعون القول فيتّبعون أحسنه، وأن يبارك في خطواتنا ويثبّت قلوبنا على الخير والهدى. «إيمانٌ يرافقك، وخيرٌ يوجّهك.»")

        val text = noticeHeader + baseSections.joinToString("\n")
        return AiOutput(
            title = "${type.arLabel}: $cleanTopic",
            content = text,
            isPlaceholder = true
        )
    }
}
