package com.example.data.repository

import com.example.data.local.ExamDao
import com.example.data.local.ExamEntity
import com.example.data.model.ExamDocument
import com.example.data.model.ExamHeader
import com.example.data.model.ExamSettings
import com.example.data.model.HeaderPreset
import com.example.data.model.MatchingPair
import com.example.data.model.McqOption
import com.example.data.model.QuestionItem
import com.example.data.model.QuestionType
import com.example.data.model.RubricCriterion
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExamRepository(private val examDao: ExamDao) {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(ExamDocument::class.java)

    val allExams: Flow<List<ExamDocument>> = examDao.getAllExams().map { entities ->
        entities.mapNotNull { entity ->
            try {
                adapter.fromJson(entity.jsonContent)
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun getExamById(id: String): ExamDocument? {
        val entity = examDao.getExamById(id) ?: return null
        return try {
            adapter.fromJson(entity.jsonContent)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveExam(exam: ExamDocument, isTemplate: Boolean = false) {
        val json = adapter.toJson(exam)
        val entity = ExamEntity(
            id = exam.id,
            title = exam.title,
            subject = exam.header.subject,
            levelGrade = exam.header.levelGrade,
            totalScore = exam.totalCalculatedPoints,
            questionsCount = exam.questions.size,
            jsonContent = json,
            createdAt = exam.createdAt,
            updatedAt = System.currentTimeMillis(),
            isTemplate = isTemplate
        )
        examDao.insertExam(entity)
    }

    suspend fun deleteExam(id: String) {
        examDao.deleteExamById(id)
    }

    suspend fun ensureDefaultTemplates() {
        if (examDao.getCount() == 0) {
            saveExam(createDefaultTemplateIslamicStudies(), isTemplate = true)
            saveExam(createDefaultTemplateHighSchool(), isTemplate = true)
        }
    }

    private fun createDefaultTemplateIslamicStudies(): ExamDocument {
        return ExamDocument(
            id = "template_4am_islamic",
            title = "اختبار الفصل الأول - التربية الإسلامية (نموذج شهادة التعليم المتوسط)",
            header = ExamHeader(
                ministry = "الجمهورية الجزائرية الديمقراطية الشعبية\nوزارة التربية الوطنية",
                directorate = "مديرية التربية لولاية الجزائر وسط",
                schoolName = "متوسطة الفضيلة النموذجية",
                subject = "التربية الإسلامية",
                levelGrade = "المستوى: الرابعة متوسط",
                academicYear = "2025 / 2026",
                term = "اختبار الفصل الأول",
                duration = "ساعة ونصف",
                totalScoreScale = 20f,
                examCodeOrGroup = "اللقب والاسم: ....................................... القسم: 4م1",
                preset = HeaderPreset.ALGERIA
            ),
            questions = listOf(
                QuestionItem(
                    id = "q1",
                    type = QuestionType.QURAN_ANALYSIS,
                    title = "الوضعية الأولى: (06 نقاط)",
                    instruction = "قال الله تعالى في سورة الحجرات:",
                    quranVerseSnippet = "﴿ إِنَّمَا ٱلۡمُؤۡمِنُونَ إِخۡوَةٞ فَأَصۡلِحُواْ بَيۡنَ أَخَوَيۡكُمۡۚ وَٱتَّقُواْ ٱللَّهَ لَعَلَّكُمۡ تُرۡحَمُونَ ﴾",
                    surahAndAyahRef = "سورة الحجرات، الآية: 10",
                    points = 6.0f,
                    subQuestions = listOf(
                        "1. استظهر الآية الكريمة كتابةً مع الضبط التام بالشكل.",
                        "2. اشرح المفردات التالية: (أخَوَيْكُمْ - وَٱتَّقُواْ ٱللَّهَ).",
                        "3. استخرج من الآية قاعدة من قواعد المعاملات الأخوية بين المؤمنين."
                    )
                ),
                QuestionItem(
                    id = "q2",
                    type = QuestionType.MATCHING,
                    title = "الوضعية الثانية: (06 نقاط)",
                    instruction = "صِل بسهم بين المصطلح الشرعي ومفهومه المناسب:",
                    points = 6.0f,
                    matchingPairs = listOf(
                        MatchingPair(rightText = "العقيدة الإسلامية", leftText = "التصديق الجازم بالله وملائكته وكتبه ورسله واليوم الآخر والقدر"),
                        MatchingPair(rightText = "الأخوة الإيمانية", leftText = "رابطة روحية وثيقة تجمع بين المسلمين قائمة على التناصح والمحبة"),
                        MatchingPair(rightText = "الصلح بين المتخاصمين", leftText = "السعي لإزالة الخلاف وإشاعة الألفة والمودة بين الإخوة")
                    )
                ),
                QuestionItem(
                    id = "q3",
                    type = QuestionType.INTEGRATED_SITUATION,
                    title = "الوضعية الإدماجية: (08 نقاط)",
                    instruction = "السياق: لاحظت شجاراً وخصاماً بين زميلين لك في القسم امتد لعدة أيام، مما أثر سلباً على جو الدراسة.\nالسند: قال النبي ﷺ: «لا يَحِلُّ لِمُسْلِمٍ أَنْ يَهْجُرَ أَخاهُ فَوْقَ ثَلاثِ لَيالٍ».",
                    points = 8.0f,
                    subQuestions = listOf(
                        "التعليمة: حرّر فقرة لا تقل عن 10 أسطر تبيّن فيها:",
                        "1. خطورة الخصام والهجران في المجتمع المسلم.",
                        "2. فضائل ومقاصد الإصلاح بين المتخاصمين مستشهداً بما تحفظه من القرآن والحديث.",
                        "3. الخطوات العملية التي اتبعتها للتوفيق بين زميلَيك."
                    ),
                    rubricCriteria = listOf(
                        RubricCriterion(name = "الوجاهة (الملاءمة)", indicators = "التقيد بالموضوع وعدد الأسطر (10 أسطر)", maxPoints = 2.0f),
                        RubricCriterion(name = "الاستعمال السليم للأدوات", indicators = "توظيف المفاهيم الشرعية والاستشهاد الصحيح بالنصوص", maxPoints = 3.0f),
                        RubricCriterion(name = "الانسجام والترتيب", indicators = "تسلسل الأفكار والمنطقية وتماسك الفقرة", maxPoints = 2.0f),
                        RubricCriterion(name = "الإتقان والتمايز", indicators = "سلامة اللغة وجمال الخط والتقديم المنظم", maxPoints = 1.0f)
                    )
                )
            ),
            settings = ExamSettings(
                showBorderFrame = true,
                showPointBadges = true,
                footerMessage = "« وقل ربي زدني علماً » — بالتوفيق والنجاح للجميع",
                pageNumberingText = "الصفحة 1 / 1"
            )
        )
    }

    private fun createDefaultTemplateHighSchool(): ExamDocument {
        return ExamDocument(
            id = "template_secondary_sharia",
            title = "اختبار مادة العلوم الإسلامية - المرحلة الثانوية",
            header = ExamHeader(
                ministry = "وزارة التربية الوطنية والتعليم",
                directorate = "مديرية التعليم الثانوي",
                schoolName = "ثانوية المتفوقين",
                subject = "العلوم الإسلامية",
                levelGrade = "السنة الثانية ثانوي (جميع الشعب)",
                academicYear = "2025 / 2026",
                term = "اختبار الفصل الأول",
                duration = "ساعتان",
                totalScoreScale = 20f,
                examCodeOrGroup = "الاسم واللقب: ....................................... القسم: .......",
                preset = HeaderPreset.ALGERIA
            ),
            questions = listOf(
                QuestionItem(
                    id = "qs1",
                    type = QuestionType.QURAN_ANALYSIS,
                    title = "الجزء الأول: السند الشرعي (12 نقطة)",
                    instruction = "تأمل قوله تعالى في سورة لقمان:",
                    quranVerseSnippet = "﴿ وَإِذۡ قَالَ لُقۡمَٰنُ لِٱبۡنِهِۦ وَهُوَ يَعِظُهُۥ يَٰبُنَيَّ لَا تُشۡرِكۡ بِٱللَّهِۖ إِنَّ ٱلشِّرۡكَ لَظُلۡمٌ عَظِيمٞ ﴿١٣﴾ وَوَصَّيۡنَا ٱلۡإِنسَٰنَ بِوَٰلِدَيۡهِ حَمَلَتۡهُ أُمُّهُۥ وَهۡنًا عَلَىٰ وَهۡنٖ ﴾",
                    surahAndAyahRef = "سورة لقمان: 13-14",
                    points = 12.0f,
                    subQuestions = listOf(
                        "1. استخرج من الآيتين أسلوب التربية الإيمانية الذي اتبعه لقمان الحكيم مع ابنه.",
                        "2. بيّن العلة في اقتران حق الوالدين بتوحيد الله عز وجل في القرآن الكريم.",
                        "3. استنبط ثلاث فوائد وأحكام شرعية مستفادة من النص القرآني."
                    )
                ),
                QuestionItem(
                    id = "qs2",
                    type = QuestionType.MULTIPLE_CHOICE,
                    title = "الجزء الثاني: أسئلة الفهم والتطبيق (08 نقاط)",
                    instruction = "اختر الإجابة الصحيحة لكل من الأسئلة التالية:",
                    points = 8.0f,
                    mcqOptions = listOf(
                        McqOption(text = "التوحيد في اللغة يعني: إفراد الشيء وجعله واحداً لا شريك له.", isCorrect = true),
                        McqOption(text = "مقاصد الشريعة الضرورية عددها خمسة مقاصد كلية.", isCorrect = true),
                        McqOption(text = "بر الوالدين من الواجبات العينية في جميع الأحوال ما لم يأمرا بشرك.", isCorrect = true)
                    )
                )
            ),
            settings = ExamSettings(
                showBorderFrame = true,
                showPointBadges = true,
                footerMessage = "انتهى الموضوع — تمنياتنا لكم بالسداد",
                pageNumberingText = "الصفحة 1 / 1"
            )
        )
    }
}
