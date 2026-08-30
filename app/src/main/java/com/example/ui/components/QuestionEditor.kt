package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MatchingPair
import com.example.data.model.McqOption
import com.example.data.model.QuestionItem
import com.example.data.model.QuestionType
import com.example.data.model.RubricCriterion
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGoldDark
import com.example.ui.theme.IslamicGoldPrimary
import com.example.ui.theme.ParchmentQuranBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionEditor(
    questions: List<QuestionItem>,
    onQuestionsChanged: (List<QuestionItem>) -> Unit,
    onOpenQuranToolForQuestion: (questionIndex: Int, currentVerse: String, currentRef: String) -> Unit
) {
    var showAddTypeSheet by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        // Section Header with Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FormatListNumbered,
                    contentDescription = null,
                    tint = IslamicEmeraldPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "بنود وأسئلة ورقة الاختبار (${questions.size} وضعيات)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IslamicEmeraldPrimary
                )
            }

            Button(
                onClick = { showAddTypeSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmeraldPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("add_question_btn")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("إضافة وضعية جديدة", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (questions.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = IslamicGoldPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "لا توجد أسئلة مضافة حتى الآن",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "انقر على زر 'إضافة وضعية جديدة' لاختيار نوع السؤال وإدراج الآيات القرآنية",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            questions.forEachIndexed { index, question ->
                QuestionCard(
                    question = question,
                    index = index,
                    totalQuestions = questions.size,
                    onUpdate = { updated ->
                        val newList = questions.toMutableList()
                        newList[index] = updated
                        onQuestionsChanged(newList)
                    },
                    onDelete = {
                        val newList = questions.toMutableList()
                        newList.removeAt(index)
                        onQuestionsChanged(newList)
                    },
                    onMoveUp = {
                        if (index > 0) {
                            val newList = questions.toMutableList()
                            val temp = newList[index]
                            newList[index] = newList[index - 1]
                            newList[index - 1] = temp
                            onQuestionsChanged(newList)
                        }
                    },
                    onMoveDown = {
                        if (index < questions.size - 1) {
                            val newList = questions.toMutableList()
                            val temp = newList[index]
                            newList[index] = newList[index + 1]
                            newList[index + 1] = temp
                            onQuestionsChanged(newList)
                        }
                    },
                    onOpenQuranTool = {
                        onOpenQuranToolForQuestion(index, question.quranVerseSnippet, question.surahAndAyahRef)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Modal Sheet to select Question Type
    if (showAddTypeSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            onDismissRequest = { showAddTypeSheet = false },
            sheetState = sheetState
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp)) {
                Text(
                    text = "اختر نوع السؤال / الوضعية التربوية:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = IslamicEmeraldPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                QuestionType.values().forEach { qType ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                showAddTypeSheet = false
                                val defaultTitle = when (qType) {
                                    QuestionType.QURAN_ANALYSIS -> "الوضعية الأولى: (السند القرآني)"
                                    QuestionType.MATCHING -> "الوضعية الثانية: (الربط والوصل)"
                                    QuestionType.MULTIPLE_CHOICE -> "أسئلة الاختيار من متعدد"
                                    QuestionType.INTEGRATED_SITUATION -> "الوضعية الإدماجية المركبة"
                                    QuestionType.FILL_BLANKS -> "أكمل الفراغات بالكلمات المناسبة"
                                    QuestionType.TRUE_FALSE -> "أجب بصحيح أو خطأ مع تصحيح الخطأ"
                                    QuestionType.SHORT_ANSWER -> "الأسئلة المباشرة والمفاهيم"
                                }
                                val newQuestion = QuestionItem(
                                    type = qType,
                                    title = defaultTitle,
                                    points = if (qType == QuestionType.INTEGRATED_SITUATION) 8f else 6f,
                                    subQuestions = if (qType == QuestionType.QURAN_ANALYSIS) {
                                        listOf("1. استظهر الآية الكريمة كتابةً مع الضبط بالشكل.", "2. اشرح المفردات واستخرج حكماً شرعياً.")
                                    } else listOf()
                                )
                                onQuestionsChanged(questions + newQuestion)
                            }
                            .testTag("select_type_${qType.name}"),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (qType) {
                                    QuestionType.QURAN_ANALYSIS -> Icons.Default.MenuBook
                                    QuestionType.MATCHING -> Icons.Default.SwapHoriz
                                    QuestionType.MULTIPLE_CHOICE -> Icons.Default.CheckCircle
                                    QuestionType.INTEGRATED_SITUATION -> Icons.Default.AutoAwesome
                                    else -> Icons.Default.FormatListNumbered
                                },
                                contentDescription = null,
                                tint = IslamicEmeraldPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = qType.titleAr, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: QuestionItem,
    index: Int,
    totalQuestions: Int,
    onUpdate: (QuestionItem) -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onOpenQuranTool: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("question_card_$index"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFE2E8F0)))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Card Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .background(IslamicEmeraldPrimary, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = question.type.titleAr,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Points Badge / Editor
                    Surface(
                        color = Color(0xFFFEF3C7),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(0.8.dp, IslamicGoldPrimary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${question.points.toInt()} ن",
                                fontWeight = FontWeight.Bold,
                                color = IslamicGoldDark,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Action icons: Move up, down, delete
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (index > 0) {
                        IconButton(onClick = onMoveUp, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "تحريك لأعلى", modifier = Modifier.size(18.dp))
                        }
                    }
                    if (index < totalQuestions - 1) {
                        IconButton(onClick = onMoveDown, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "تحريك لأسفل", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp).testTag("delete_question_$index")) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title & Points fields
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = question.title,
                    onValueChange = { onUpdate(question.copy(title = it)) },
                    modifier = Modifier.weight(1f).testTag("q_title_input_$index"),
                    label = { Text("عنوان الوضعية") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                OutlinedTextField(
                    value = question.points.toString().replace(".0", ""),
                    onValueChange = {
                        val parsed = it.toFloatOrNull() ?: 0f
                        onUpdate(question.copy(points = parsed))
                    },
                    modifier = Modifier.width(90.dp).testTag("q_points_input_$index"),
                    label = { Text("العلامة") },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Instruction field
            OutlinedTextField(
                value = question.instruction,
                onValueChange = { onUpdate(question.copy(instruction = it)) },
                modifier = Modifier.fillMaxWidth().testTag("q_instruction_input_$index"),
                label = { Text("السياق / التعليمة العامة") },
                placeholder = { Text("مثال: قال الله تعالى في سورة الحجرات:") },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Quran Snippet Box if QURAN_ANALYSIS or if custom verse present
            if (question.type == QuestionType.QURAN_ANALYSIS || question.quranVerseSnippet.isNotBlank()) {
                Surface(
                    color = ParchmentQuranBg,
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IslamicEmeraldPrimary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "السند القرآني (بالرسم العثماني):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = IslamicEmeraldPrimary
                            )

                            Button(
                                onClick = onOpenQuranTool,
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmeraldPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp).testTag("open_quran_tool_$index")
                            ) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إدراج / تعديل الآية", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        if (question.quranVerseSnippet.isNotBlank()) {
                            Text(
                                text = question.quranVerseSnippet,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 16.sp,
                                    lineHeight = 26.sp,
                                    color = Color(0xFF042F2E)
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (question.surahAndAyahRef.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "[ ${question.surahAndAyahRef} ]",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IslamicGoldDark,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Text(
                                text = "انقر على 'إدراج / تعديل الآية' لاختيار آية أو لصقها مع الضبط التلقائي.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Sub Questions (Tasks)
            SubQuestionsEditor(
                subQuestions = question.subQuestions,
                onSubQuestionsChanged = { onUpdate(question.copy(subQuestions = it)) }
            )

            // Matching Pairs Editor
            if (question.type == QuestionType.MATCHING) {
                Spacer(modifier = Modifier.height(8.dp))
                MatchingPairsEditor(
                    pairs = question.matchingPairs,
                    onPairsChanged = { onUpdate(question.copy(matchingPairs = it)) }
                )
            }

            // MCQ Options Editor
            if (question.type == QuestionType.MULTIPLE_CHOICE) {
                Spacer(modifier = Modifier.height(8.dp))
                McqOptionsEditor(
                    options = question.mcqOptions,
                    onOptionsChanged = { onUpdate(question.copy(mcqOptions = it)) }
                )
            }

            // Rubric Criteria Editor (for Integrated Situations)
            if (question.type == QuestionType.INTEGRATED_SITUATION) {
                Spacer(modifier = Modifier.height(8.dp))
                RubricCriteriaEditor(
                    criteria = question.rubricCriteria,
                    onCriteriaChanged = { onUpdate(question.copy(rubricCriteria = it)) }
                )
            }
        }
    }
}

@Composable
fun SubQuestionsEditor(
    subQuestions: List<String>,
    onSubQuestionsChanged: (List<String>) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "التعليمات والأسئلة الفرعية:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )

            TextButton(
                onClick = {
                    val nextNum = subQuestions.size + 1
                    onSubQuestionsChanged(subQuestions + "$nextNum. ")
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text("إضافة تعليمة", fontSize = 12.sp)
            }
        }

        subQuestions.forEachIndexed { i, sub ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = sub,
                    onValueChange = { newSub ->
                        val updated = subQuestions.toMutableList()
                        updated[i] = newSub
                        onSubQuestionsChanged(updated)
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )

                IconButton(
                    onClick = {
                        val updated = subQuestions.toMutableList()
                        updated.removeAt(i)
                        onSubQuestionsChanged(updated)
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.RemoveCircleOutline, contentDescription = "حذف", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
fun MatchingPairsEditor(
    pairs: List<MatchingPair>,
    onPairsChanged: (List<MatchingPair>) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "عناصر الربط والوصل (المصطلح ومفهومه):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = { onPairsChanged(pairs + MatchingPair()) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("إضافة سطر ربط", fontSize = 11.sp)
                }
            }

            pairs.forEachIndexed { i, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = pair.rightText,
                        onValueChange = { newRight ->
                            val updated = pairs.toMutableList()
                            updated[i] = pair.copy(rightText = newRight)
                            onPairsChanged(updated)
                        },
                        label = { Text("المصطلح (الطرف الأيمن)") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp)
                    )

                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = IslamicEmeraldPrimary)

                    OutlinedTextField(
                        value = pair.leftText,
                        onValueChange = { newLeft ->
                            val updated = pairs.toMutableList()
                            updated[i] = pair.copy(leftText = newLeft)
                            onPairsChanged(updated)
                        },
                        label = { Text("التعريف (الطرف الأيسر)") },
                        modifier = Modifier.weight(1.5f),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp)
                    )

                    IconButton(
                        onClick = {
                            val updated = pairs.toMutableList()
                            updated.removeAt(i)
                            onPairsChanged(updated)
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun McqOptionsEditor(
    options: List<McqOption>,
    onOptionsChanged: (List<McqOption>) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "خيارات الإجابة (QCM):",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = { onOptionsChanged(options + McqOption()) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("إضافة خيار", fontSize = 11.sp)
                }
            }

            options.forEachIndexed { i, opt ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = opt.isCorrect,
                        onCheckedChange = { checked ->
                            val updated = options.toMutableList()
                            updated[i] = opt.copy(isCorrect = checked)
                            onOptionsChanged(updated)
                        },
                        colors = CheckboxDefaults.colors(checkedColor = IslamicEmeraldPrimary)
                    )

                    OutlinedTextField(
                        value = opt.text,
                        onValueChange = { newText ->
                            val updated = options.toMutableList()
                            updated[i] = opt.copy(text = newText)
                            onOptionsChanged(updated)
                        },
                        label = { Text("الخيار ${i + 1}") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp)
                    )

                    IconButton(
                        onClick = {
                            val updated = options.toMutableList()
                            updated.removeAt(i)
                            onOptionsChanged(updated)
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun RubricCriteriaEditor(
    criteria: List<RubricCriterion>,
    onCriteriaChanged: (List<RubricCriterion>) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "شبكة ومعايير تقويم الوضعية الإدماجية:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )

                TextButton(
                    onClick = { onCriteriaChanged(criteria + RubricCriterion(name = "معيار جديد", indicators = "", maxPoints = 1f)) }
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("إضافة معيار", fontSize = 11.sp)
                }
            }

            criteria.forEachIndexed { i, crit ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = crit.name,
                        onValueChange = { newName ->
                            val updated = criteria.toMutableList()
                            updated[i] = crit.copy(name = newName)
                            onCriteriaChanged(updated)
                        },
                        label = { Text("المعيار") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp)
                    )

                    OutlinedTextField(
                        value = crit.indicators,
                        onValueChange = { newInd ->
                            val updated = criteria.toMutableList()
                            updated[i] = crit.copy(indicators = newInd)
                            onCriteriaChanged(updated)
                        },
                        label = { Text("المؤشرات") },
                        modifier = Modifier.weight(2f),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp)
                    )

                    OutlinedTextField(
                        value = crit.maxPoints.toString().replace(".0", ""),
                        onValueChange = {
                            val pts = it.toFloatOrNull() ?: 1f
                            val updated = criteria.toMutableList()
                            updated[i] = crit.copy(maxPoints = pts)
                            onCriteriaChanged(updated)
                        },
                        label = { Text("النقاط") },
                        modifier = Modifier.width(65.dp),
                        singleLine = true,
                        shape = RoundedCornerShape(6.dp)
                    )

                    IconButton(
                        onClick = {
                            val updated = criteria.toMutableList()
                            updated.removeAt(i)
                            onCriteriaChanged(updated)
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
