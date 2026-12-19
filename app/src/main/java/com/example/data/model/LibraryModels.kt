package com.example.data.model

enum class ItemCategory(val arLabel: String, val enLabel: String) {
    FAHM("تحليل فَهْم", "Fahm Analysis"),
    BAYAN("عمل بَيَان", "Bayan Creation"),
    ISLAMIC("فائدة إسلامية", "Islamic Gem"),
    NOTE("ملاحظة شخصية", "Personal Note")
}

enum class FahmGroup(val arTitle: String, val enTitle: String) {
    COMPREHENSION("الفهم والاستيعاب", "Comprehension"),
    EXTRACTION("الاستخراج والتنظيم", "Extraction & Structure"),
    ASSESSMENT("التعلّم والتقييم", "Learning & Review")
}

enum class FahmTool(
    val id: String,
    val group: FahmGroup,
    val arTitle: String,
    val enTitle: String,
    val arSubtitle: String,
    val enSubtitle: String
) {
    SUMMARY(
        "summary", FahmGroup.COMPREHENSION,
        "التلخيص الذكي", "Smart Summary",
        "اختصار المحتوى في خلاصة مركّزة وواضحة", "Condense content into a focused summary"
    ),
    EXPLAIN(
        "explain", FahmGroup.COMPREHENSION,
        "شرح المحتوى", "Explain Content",
        "تبسيط المفاهيم الصعبة بأسلوب تعليمي سلس", "Simplify complex concepts clearly"
    ),
    MAIN_IDEAS(
        "main_ideas", FahmGroup.EXTRACTION,
        "استخراج الأفكار", "Extract Ideas",
        "إبراز المحاور والأفكار الكبرى في المستند", "Highlight core ideas and themes"
    ),
    KEY_POINTS(
        "key_points", FahmGroup.EXTRACTION,
        "النقاط المهمة", "Key Points",
        "جمع الحقائق والنتائج الجوهرية في نقاط", "Gather critical facts and takeaways"
    ),
    ORGANIZE(
        "organize", FahmGroup.EXTRACTION,
        "تنظيم المعلومات", "Organize Info",
        "إعادة هيكلة النص في محاور وعناوين متدرجة", "Structure content into clear outlines"
    ),
    QUESTIONS(
        "questions", FahmGroup.ASSESSMENT,
        "إنشاء الأسئلة", "Generate Questions",
        "توليد أسئلة فهم ومراجعة لاختبار الاستيعاب", "Create review questions to test mastery"
    )
}

enum class BayanType(val arLabel: String, val enLabel: String) {
    REFLECTION("خاطرة إيمانية", "Reflection"),
    LECTURE("محاضرة", "Lecture"),
    SPEECH("كلمة مؤثرة", "Speech"),
    ARTICLE("مقال فكري", "Article"),
    SERMON("خطبة قصيرة", "Short Khutbah"),
    STORY("قصة هادفة", "Purposeful Story")
}

enum class BayanStyle(val arLabel: String, val enLabel: String) {
    ELOQUENT("فصيح بليغ", "Eloquent"),
    MODERN("سلس معاصر", "Modern Clear"),
    INSPIRING("تربوي ملهم", "Inspiring"),
    ACADEMIC("أكاديمي رصين", "Academic"),
    EMOTIONAL("وجداني مؤثر", "Heartfelt")
}

data class AiOutput(
    val title: String,
    val content: String,
    val isPlaceholder: Boolean = true,
    val wordCount: Int = content.trim().split(Regex("\\s+")).count { it.isNotBlank() }
)

sealed interface AiResultState {
    data object Idle : AiResultState
    data class Loading(val label: String) : AiResultState
    data class Success(val output: AiOutput) : AiResultState
    data class Error(val message: String) : AiResultState
}
