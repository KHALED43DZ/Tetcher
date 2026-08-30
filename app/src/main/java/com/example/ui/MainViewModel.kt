package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ExamDatabase
import com.example.data.model.ExamDocument
import com.example.data.model.ExamHeader
import com.example.data.model.QuestionItem
import com.example.data.repository.ExamRepository
import com.example.util.PdfExporter
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExamRepository
    val allExams: StateFlow<List<ExamDocument>>

    private val _currentExam = MutableStateFlow(ExamDocument())
    val currentExam: StateFlow<ExamDocument> = _currentExam.asStateFlow()

    private val _activeTab = MutableStateFlow(0) // 0: Editor, 1: A4 Preview, 2: Saved Drafts
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    private val _lastGeneratedPdfFile = MutableStateFlow<File?>(null)
    val lastGeneratedPdfFile: StateFlow<File?> = _lastGeneratedPdfFile.asStateFlow()

    init {
        val db = ExamDatabase.getDatabase(application)
        repository = ExamRepository(db.examDao())
        allExams = repository.allExams.let { flow ->
            val state = MutableStateFlow<List<ExamDocument>>(emptyList())
            viewModelScope.launch {
                repository.ensureDefaultTemplates()
                flow.collect { list ->
                    state.value = list
                    if (_currentExam.value.questions.isEmpty() && list.isNotEmpty()) {
                        _currentExam.value = list.first()
                    }
                }
            }
            state
        }
    }

    fun setActiveTab(tabIndex: Int) {
        _activeTab.value = tabIndex
    }

    fun updateHeader(header: ExamHeader) {
        _currentExam.value = _currentExam.value.copy(
            header = header,
            updatedAt = System.currentTimeMillis()
        )
        autoSaveCurrentExam()
    }

    fun updateQuestions(questions: List<QuestionItem>) {
        _currentExam.value = _currentExam.value.copy(
            questions = questions,
            updatedAt = System.currentTimeMillis()
        )
        autoSaveCurrentExam()
    }

    fun updateQuranVerseForQuestion(questionIndex: Int, verseText: String, refText: String) {
        val currentQuestions = _currentExam.value.questions.toMutableList()
        if (questionIndex in currentQuestions.indices) {
            val q = currentQuestions[questionIndex]
            currentQuestions[questionIndex] = q.copy(
                quranVerseSnippet = verseText,
                surahAndAyahRef = refText
            )
            updateQuestions(currentQuestions)
        }
    }

    fun autoFitCompression() {
        val currentSettings = _currentExam.value.settings
        val newScale = (currentSettings.fontSizeScale * 0.88f).coerceAtLeast(0.75f)
        _currentExam.value = _currentExam.value.copy(
            settings = currentSettings.copy(
                fontSizeScale = newScale,
                lineSpacingMultiplier = 1.0f
            ),
            updatedAt = System.currentTimeMillis()
        )
        autoSaveCurrentExam()
        viewModelScope.launch {
            _snackbarMessage.emit("تم تفعيل الضغط التلقائي لملاءمة الورقة A4 بنجاح!")
        }
    }

    fun selectExam(exam: ExamDocument) {
        _currentExam.value = exam
        _activeTab.value = 0
    }

    fun createNewExam() {
        val newDoc = ExamDocument(
            id = UUID.randomUUID().toString(),
            title = "اختبار جديد في التربية الإسلامية",
            questions = emptyList()
        )
        _currentExam.value = newDoc
        _activeTab.value = 0
        autoSaveCurrentExam()
        viewModelScope.launch {
            _snackbarMessage.emit("تم إنشاء مسودة اختبار جديدة")
        }
    }

    fun duplicateExam(exam: ExamDocument) {
        val copy = exam.copy(
            id = UUID.randomUUID().toString(),
            title = "${exam.title} (نسخة)",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.saveExam(copy)
            _snackbarMessage.emit("تم استنساخ الاختبار بنجاح")
        }
    }

    fun deleteExam(id: String) {
        viewModelScope.launch {
            repository.deleteExam(id)
            _snackbarMessage.emit("تم حذف الاختبار")
        }
    }

    private fun autoSaveCurrentExam() {
        viewModelScope.launch {
            repository.saveExam(_currentExam.value)
        }
    }

    fun generatePdf(): File? {
        val context = getApplication<Application>()
        return try {
            val file = PdfExporter.generateExamPdf(context, _currentExam.value)
            _lastGeneratedPdfFile.value = file
            viewModelScope.launch {
                _snackbarMessage.emit("تم إنشاء ملف PDF بنجاح (300DPI بالرسم العثماني)")
            }
            file
        } catch (e: Exception) {
            viewModelScope.launch {
                _snackbarMessage.emit("خطأ في تصدير PDF: ${e.localizedMessage}")
            }
            null
        }
    }

    fun printCurrentExam() {
        val context = getApplication<Application>()
        try {
            PdfExporter.printExam(context, _currentExam.value)
        } catch (e: Exception) {
            viewModelScope.launch {
                _snackbarMessage.emit("خطأ في الطباعة: ${e.localizedMessage}")
            }
        }
    }

    fun shareCurrentExam() {
        val context = getApplication<Application>()
        val file = _lastGeneratedPdfFile.value ?: generatePdf()
        if (file != null) {
            PdfExporter.sharePdf(context, file, _currentExam.value.title)
        }
    }
}
