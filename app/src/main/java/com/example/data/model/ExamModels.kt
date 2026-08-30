package com.example.data.model

import java.util.UUID

enum class QuestionType(val titleAr: String, val iconName: String) {
    QURAN_ANALYSIS("سند قرآني وتحليل نصوص", "MenuBook"),
    MULTIPLE_CHOICE("اختيار من متعدد (QCM)", "CheckCircle"),
    MATCHING("الربط والوصل بسهم", "SwapHoriz"),
    FILL_BLANKS("أكمل الفراغات / الآيات", "FormatQuote"),
    INTEGRATED_SITUATION("وضعية إدماجية مركبة", "Assignment"),
    TRUE_FALSE("صحيح أم خطأ مع التعليل", "FactCheck"),
    SHORT_ANSWER("أسئلة مقالية وشرح مصطلحات", "EditNote")
}

enum class HeaderPreset(val titleAr: String, val country: String) {
    ALGERIA("الجمهورية الجزائرية الديمقراطية الشعبية - وزارة التربية الوطنية", "الجزائر"),
    SAUDI("المملكة العربية السعودية - وزارة التعليم", "السعودية"),
    EGYPT("جمهورية مصر العربية - وزارة التربية والتعليم", "مصر"),
    MOROCCO("المملكة المغربية - وزارة التربية الوطنية والتعليم الأولي", "المغرب"),
    GENERAL("إدارة التعليم والشؤون الإسلامية - المؤسسة التعليمية", "عام")
}

data class ExamHeader(
    val ministry: String = "الجمهورية الجزائرية الديمقراطية الشعبية\nوزارة التربية الوطنية",
    val directorate: String = "مديرية التربية لولاية الجزائر وسط",
    val schoolName: String = "متوسطة النور النموذجية",
    val subject: String = "التربية الإسلامية",
    val levelGrade: String = "السنة الرابعة متوسط (4AM)",
    val academicYear: String = "2025 / 2026",
    val term: String = "اختبار الفصل الأول",
    val duration: String = "ساعة ونصف",
    val totalScoreScale: Float = 20f,
    val examCodeOrGroup: String = "اللقب والاسم: ....................................... الفوج: ....",
    val preset: HeaderPreset = HeaderPreset.ALGERIA
)

data class MatchingPair(
    val id: String = UUID.randomUUID().toString(),
    val rightText: String = "", // Term / Concept (in Arabic RTL right side)
    val leftText: String = ""   // Definition / Match (left side)
)

data class McqOption(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "",
    val isCorrect: Boolean = false
)

data class RubricCriterion(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val indicators: String = "",
    val maxPoints: Float = 1.0f
)

data class QuestionItem(
    val id: String = UUID.randomUUID().toString(),
    val type: QuestionType = QuestionType.QURAN_ANALYSIS,
    val title: String = "الوضعية الأولى",
    val instruction: String = "",
    val quranVerseSnippet: String = "", // Full Uthmani verse with brackets ﴿ ﴾
    val surahAndAyahRef: String = "",   // e.g. "سورة الحجرات: الآية 10"
    val points: Float = 6f,
    val subQuestions: List<String> = emptyList(),
    val mcqOptions: List<McqOption> = emptyList(),
    val matchingPairs: List<MatchingPair> = emptyList(),
    val blanksTextWithMarkers: String = "", // text with [...] blanks
    val rubricCriteria: List<RubricCriterion> = emptyList(),
    val notesForTeacher: String = ""
)

data class ExamSettings(
    val showWatermark: Boolean = false,
    val watermarkText: String = "اختبار رسمي",
    val showBorderFrame: Boolean = true,
    val showPointBadges: Boolean = true,
    val fontSizeScale: Float = 1.0f, // for auto-fit compression (e.g. 0.85f - 1.0f)
    val lineSpacingMultiplier: Float = 1.0f,
    val footerMessage: String = "« وقل ربي زدني علماً » — بالتوفيق والنجاح للجميع",
    val pageNumberingText: String = "الصفحة 1 / 1"
)

data class ExamDocument(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "اختبار الفصل الأول في مادة التربية الإسلامية",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val header: ExamHeader = ExamHeader(),
    val questions: List<QuestionItem> = emptyList(),
    val settings: ExamSettings = ExamSettings()
) {
    val totalCalculatedPoints: Float
        get() = questions.sumOf { it.points.toDouble() }.toFloat()
}
