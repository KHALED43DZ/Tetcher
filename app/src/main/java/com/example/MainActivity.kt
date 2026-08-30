package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MainViewModel
import com.example.ui.components.A4PreviewScreen
import com.example.ui.components.DraftsAndTemplatesScreen
import com.example.ui.components.HeaderEditor
import com.example.ui.components.QuestionEditor
import com.example.ui.components.QuranInsertDialog
import com.example.ui.theme.IslamicEmeraldDark
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGoldDark
import com.example.ui.theme.IslamicGoldPrimary
import com.example.ui.theme.QuranExamBuilderTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            QuranExamBuilderTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ExamApp(viewModel = viewModel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExamApp(viewModel: MainViewModel) {
    val currentExam by viewModel.currentExam.collectAsStateWithLifecycle()
    val allExams by viewModel.allExams.collectAsStateWithLifecycle()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // Quran Dialog State
    var showQuranDialog by remember { mutableStateOf(false) }
    var activeQuestionIndexForQuran by remember { mutableIntStateOf(-1) }
    var initialVerseForQuran by remember { mutableStateOf("") }
    var initialRefForQuran by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "منشئ الامتحانات النموذجية",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                },
                actions = {
                    // Total Points Live Calculator Pill
                    Box(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(Color(0xFFFEF3C7), RoundedCornerShape(20.dp))
                            .border(1.dp, IslamicGoldPrimary, RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("total_score_badge")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "المجموع: ",
                                fontSize = 11.sp,
                                color = IslamicGoldDark
                            )
                            Text(
                                text = "${currentExam.totalCalculatedPoints.toInt()} / ${currentExam.header.totalScoreScale.toInt()} ن",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = IslamicGoldDark
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = IslamicEmeraldPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { viewModel.setActiveTab(0) },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    label = { Text("محرر الاختبار", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IslamicEmeraldPrimary,
                        selectedTextColor = IslamicEmeraldPrimary,
                        indicatorColor = Color(0xFFECFDF5)
                    ),
                    modifier = Modifier.testTag("tab_editor")
                )

                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { viewModel.setActiveTab(1) },
                    icon = { Icon(Icons.Default.Print, contentDescription = null) },
                    label = { Text("معاينة A4 والطباعة", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IslamicEmeraldPrimary,
                        selectedTextColor = IslamicEmeraldPrimary,
                        indicatorColor = Color(0xFFECFDF5)
                    ),
                    modifier = Modifier.testTag("tab_preview")
                )

                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { viewModel.setActiveTab(2) },
                    icon = { Icon(Icons.Default.Folder, contentDescription = null) },
                    label = { Text("المسودات والنماذج", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IslamicEmeraldPrimary,
                        selectedTextColor = IslamicEmeraldPrimary,
                        indicatorColor = Color(0xFFECFDF5)
                    ),
                    modifier = Modifier.testTag("tab_drafts")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (activeTab) {
                0 -> {
                    // Editor Screen
                    val scrollState = rememberScrollState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(scrollState)
                    ) {
                        // Exam Main Title Input
                        OutlinedTextField(
                            value = currentExam.title,
                            onValueChange = { newTitle ->
                                viewModel.updateHeader(currentExam.header)
                                // Update title directly in document
                                viewModel.updateQuestions(currentExam.questions)
                            },
                            label = { Text("عنوان ورقة الاختبار (للحفظ والأرشفة)") },
                            modifier = Modifier.fillMaxWidth().testTag("exam_main_title_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Header Editor
                        HeaderEditor(
                            header = currentExam.header,
                            onHeaderChanged = { viewModel.updateHeader(it) }
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Question Editor
                        QuestionEditor(
                            questions = currentExam.questions,
                            onQuestionsChanged = { viewModel.updateQuestions(it) },
                            onOpenQuranToolForQuestion = { index, verse, ref ->
                                activeQuestionIndexForQuran = index
                                initialVerseForQuran = verse
                                initialRefForQuran = ref
                                showQuranDialog = true
                            }
                        )

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }

                1 -> {
                    // A4 Preview & Print
                    A4PreviewScreen(
                        exam = currentExam,
                        onAutoFitCompression = { viewModel.autoFitCompression() },
                        onExportPdf = { viewModel.generatePdf() },
                        onPrintExam = { viewModel.printCurrentExam() },
                        onSharePdf = { viewModel.shareCurrentExam() }
                    )
                }

                2 -> {
                    // Saved Drafts & Curriculum Templates
                    DraftsAndTemplatesScreen(
                        examsList = allExams,
                        currentExamId = currentExam.id,
                        onSelectExam = { viewModel.selectExam(it) },
                        onNewExam = { viewModel.createNewExam() },
                        onDuplicateExam = { viewModel.duplicateExam(it) },
                        onDeleteExam = { viewModel.deleteExam(it) }
                    )
                }
            }
        }
    }

    // Quran Insertion Modal Dialog
    if (showQuranDialog) {
        QuranInsertDialog(
            initialVerse = initialVerseForQuran,
            initialRef = initialRefForQuran,
            onDismiss = { showQuranDialog = false },
            onVerseSelected = { verseText, reference ->
                showQuranDialog = false
                if (activeQuestionIndexForQuran >= 0) {
                    viewModel.updateQuranVerseForQuestion(activeQuestionIndexForQuran, verseText, reference)
                }
            }
        )
    }
}
