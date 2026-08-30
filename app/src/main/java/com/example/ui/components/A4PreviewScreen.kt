package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExamDocument
import com.example.data.model.QuestionItem
import com.example.data.model.QuestionType
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGoldDark
import com.example.ui.theme.IslamicGoldPrimary
import com.example.ui.theme.ParchmentQuranBg

@Composable
fun A4PreviewScreen(
    exam: ExamDocument,
    onAutoFitCompression: () -> Unit,
    onExportPdf: () -> Unit,
    onPrintExam: () -> Unit,
    onSharePdf: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Page Capacity Estimation: A4 capacity calculation
    val estimatedHeightUnits = remember(exam) {
        var total = 140f // Base Header + Footer + Margin
        for (q in exam.questions) {
            total += 45f // Base question header & title
            if (q.instruction.isNotBlank()) total += (q.instruction.length / 40 + 1) * 16f
            if (q.quranVerseSnippet.isNotBlank()) total += (q.quranVerseSnippet.length / 35 + 1) * 26f + 30f
            total += q.subQuestions.size * 20f
            total += q.matchingPairs.size * 22f
            total += q.mcqOptions.size * 18f
            total += q.rubricCriteria.size * 26f
        }
        total * exam.settings.fontSizeScale
    }

    val maxSinglePageUnits = 680f
    val capacityPercent = (estimatedHeightUnits / maxSinglePageUnits).coerceIn(0.1f, 2.0f)
    val isOverflowing = capacityPercent > 1.0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
            .testTag("a4_preview_screen")
    ) {
        // Status & Capacity Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isOverflowing) Color(0xFFFFFBEB) else Color(0xFFECFDF5)
            ),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(
                    if (isOverflowing) IslamicGoldPrimary else IslamicEmeraldPrimary
                )
            )
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isOverflowing) Icons.Default.Warning else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (isOverflowing) IslamicGoldDark else IslamicEmeraldPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = if (isOverflowing) "تنبيه: حجم الاختبار يتجاوز صفحة واحدة A4 (${(capacityPercent * 100).toInt()}%)"
                                else "سعة ورقة A4 مثالية (${(capacityPercent * 100).toInt()}%) — صفحة واحدة",
                                fontWeight = FontWeight.Bold,
                                color = if (isOverflowing) IslamicGoldDark else IslamicEmeraldPrimary,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isOverflowing) "قد ينتقل جزء من الأسئلة لصفحة ثانية، يمكنك استخدام الضغط التلقائي."
                                else "جاهز للتصدير والطباعة بدقة 300DPI والرسم العثماني المعتمد.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.DarkGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = (capacityPercent / 1.0f).coerceIn(0f, 1f),
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = if (isOverflowing) Color(0xFFE11D48) else IslamicEmeraldPrimary,
                    trackColor = Color(0xFFE2E8F0)
                )

                if (isOverflowing) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onAutoFitCompression,
                        colors = ButtonDefaults.buttonColors(containerColor = IslamicGoldDark),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().testTag("auto_fit_compression_btn")
                    ) {
                        Icon(Icons.Default.Compress, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("الضغط التلقائي للخطوط والمسافات (Auto-Fit 1 Page)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onExportPdf,
                modifier = Modifier.weight(1f).height(48.dp).testTag("export_pdf_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmeraldPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تصدير PDF", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onPrintExam,
                modifier = Modifier.weight(1f).height(48.dp).testTag("print_exam_btn"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(20.dp), tint = IslamicEmeraldPrimary)
                Spacer(modifier = Modifier.width(6.dp))
                Text("طباعة مباشرة", fontWeight = FontWeight.Bold, color = IslamicEmeraldPrimary)
            }

            IconButton(
                onClick = onSharePdf,
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
                    .testTag("share_pdf_btn")
            ) {
                Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = IslamicEmeraldPrimary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simulated A4 Sheet Rendering Container
        Text(
            text = "معاينة الورقة الامتحانية (محاكاة طباعة A4):",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = IslamicEmeraldPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        // A4 Paper Container (Aspect Ratio 1 : 1.414)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(4.dp))
                .border(1.5.dp, Color(0xFF064E3B), RoundedCornerShape(4.dp))
                .background(Color.White)
                .testTag("simulated_a4_sheet"),
            color = Color.White,
            shape = RoundedCornerShape(4.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                // Inner Double Frame
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(0.8.dp, IslamicGoldPrimary, RoundedCornerShape(2.dp))
                        .padding(12.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Header
                        SimulatedHeader(exam)

                        Spacer(modifier = Modifier.height(8.dp))

                        // Student Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF9FAFB), RoundedCornerShape(4.dp))
                                .border(0.6.dp, Color(0xFFE5E7EB), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = exam.header.examCodeOrGroup,
                                fontSize = 10.sp,
                                color = Color.DarkGray
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Questions
                        exam.questions.forEachIndexed { index, question ->
                            SimulatedQuestion(question, index + 1)
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Footer
                        Divider(color = Color(0xFFE5E7EB), thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = exam.settings.pageNumberingText, fontSize = 9.sp, color = Color.Gray)
                            Text(
                                text = exam.settings.footerMessage,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.DarkGray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun SimulatedHeader(exam: ExamDocument) {
    val header = exam.header
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Right
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = header.ministry,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = IslamicEmeraldPrimary,
                lineHeight = 13.sp
            )
            if (header.directorate.isNotBlank()) {
                Text(text = header.directorate, fontSize = 8.5.sp, color = Color.DarkGray)
            }
            if (header.schoolName.isNotBlank()) {
                Text(text = header.schoolName, fontSize = 8.5.sp, color = Color.DarkGray)
            }
        }

        // Center Box
        Box(
            modifier = Modifier
                .background(Color(0xFFF0FDF4), RoundedCornerShape(4.dp))
                .border(0.8.dp, Color(0xFF059669), RoundedCornerShape(4.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = header.term, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = IslamicEmeraldPrimary)
                Text(text = "مادة: ${header.subject}", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(text = header.levelGrade, fontSize = 9.sp, color = Color.DarkGray)
            }
        }

        // Left
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
            Text(text = "السنة: ${header.academicYear}", fontSize = 8.5.sp, color = Color.DarkGray)
            Text(text = "المدة: ${header.duration}", fontSize = 8.5.sp, color = Color.DarkGray)
            Text(text = "العلامة: / ${header.totalScoreScale.toInt()} ن", fontSize = 8.5.sp, fontWeight = FontWeight.Bold)
        }
    }

    Spacer(modifier = Modifier.height(6.dp))
    Divider(color = IslamicEmeraldPrimary, thickness = 1.2.dp)
}

@Composable
fun SimulatedQuestion(question: QuestionItem, index: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Title & points
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = question.title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = IslamicEmeraldPrimary
            )

            Box(
                modifier = Modifier
                    .background(Color(0xFFFEF3C7), RoundedCornerShape(3.dp))
                    .border(0.6.dp, IslamicGoldPrimary, RoundedCornerShape(3.dp))
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            ) {
                Text(
                    text = "${question.points.toInt()} ن",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = IslamicGoldDark
                )
            }
        }

        if (question.instruction.isNotBlank()) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(text = question.instruction, fontSize = 10.sp, color = Color.DarkGray)
        }

        // Quran Verse
        if (question.quranVerseSnippet.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ParchmentQuranBg, RoundedCornerShape(4.dp))
                    .border(0.8.dp, Color(0xFF059669), RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = question.quranVerseSnippet,
                        fontFamily = FontFamily.Serif,
                        fontSize = 12.sp,
                        lineHeight = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF042F2E),
                        textAlign = TextAlign.Center
                    )
                    if (question.surahAndAyahRef.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "[ ${question.surahAndAyahRef} ]",
                            fontSize = 8.5.sp,
                            color = IslamicGoldDark
                        )
                    }
                }
            }
        }

        // Sub questions
        if (question.subQuestions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            question.subQuestions.forEach { sub ->
                Text(text = sub, fontSize = 9.5.sp, color = Color.Black, modifier = Modifier.padding(vertical = 1.dp))
            }
        }

        // Matching items
        if (question.type == QuestionType.MATCHING && question.matchingPairs.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            question.matchingPairs.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "●  ${pair.rightText}", fontSize = 9.sp, color = Color.DarkGray, modifier = Modifier.weight(1f))
                    Text(text = "●  ${pair.leftText}", fontSize = 9.sp, color = Color.DarkGray, modifier = Modifier.weight(1.5f))
                }
            }
        }

        // MCQ options
        if (question.type == QuestionType.MULTIPLE_CHOICE && question.mcqOptions.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            question.mcqOptions.forEach { opt ->
                Text(text = "❑  ${opt.text}", fontSize = 9.sp, color = Color.DarkGray)
            }
        }

        // Rubric Criteria Table
        if (question.type == QuestionType.INTEGRATED_SITUATION && question.rubricCriteria.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                border = androidx.compose.foundation.BorderStroke(0.6.dp, Color(0xFF9CA3AF)),
                shape = RoundedCornerShape(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    // Header row
                    Row(
                        modifier = Modifier.fillMaxWidth().background(Color(0xFFF3F4F6)).padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "المعيار", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Text(text = "المؤشرات وعناصر الإجابة", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                        Text(text = "العلامة", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(40.dp))
                    }
                    question.rubricCriteria.forEach { crit ->
                        Divider(color = Color(0xFFE5E7EB), thickness = 0.5.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = crit.name, fontSize = 8.sp, modifier = Modifier.weight(1f))
                            Text(text = crit.indicators, fontSize = 8.sp, modifier = Modifier.weight(2f))
                            Text(text = "${crit.maxPoints.toInt()} ن", fontSize = 8.sp, modifier = Modifier.width(40.dp))
                        }
                    }
                }
            }
        }
    }
}
