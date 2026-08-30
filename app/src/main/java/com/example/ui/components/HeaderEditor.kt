package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExamHeader
import com.example.data.model.HeaderPreset
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGoldDark
import com.example.ui.theme.IslamicGoldPrimary

@Composable
fun HeaderEditor(
    header: ExamHeader,
    onHeaderChanged: (ExamHeader) -> Unit
) {
    var expandedPresets by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("header_editor_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFE2E8F0)))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Title and Preset selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccountBalance,
                        contentDescription = null,
                        tint = IslamicEmeraldPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "الرأسية الإدارية والتربوية للاختبار",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = IslamicEmeraldPrimary
                    )
                }

                // Preset Dropdown
                Box {
                    OutlinedButton(
                        onClick = { expandedPresets = true },
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("header_preset_btn")
                    ) {
                        Text(header.preset.country, fontSize = 12.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ExpandMore, contentDescription = null)
                    }

                    DropdownMenu(
                        expanded = expandedPresets,
                        onDismissRequest = { expandedPresets = false }
                    ) {
                        HeaderPreset.values().forEach { preset ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(preset.country, fontWeight = FontWeight.Bold)
                                        Text(preset.titleAr, fontSize = 11.sp, color = Color.Gray)
                                    }
                                },
                                onClick = {
                                    expandedPresets = false
                                    val updated = when (preset) {
                                        HeaderPreset.ALGERIA -> header.copy(
                                            ministry = "الجمهورية الجزائرية الديمقراطية الشعبية\nوزارة التربية الوطنية",
                                            directorate = "مديرية التربية لولاية الجزائر",
                                            levelGrade = "السنة الرابعة متوسط (4AM)",
                                            preset = preset
                                        )
                                        HeaderPreset.SAUDI -> header.copy(
                                            ministry = "المملكة العربية السعودية\nوزارة التعليم",
                                            directorate = "الإدارة العامة للتعليم بمنطقة الرياض",
                                            levelGrade = "الصف الثالث المتوسط",
                                            preset = preset
                                        )
                                        HeaderPreset.EGYPT -> header.copy(
                                            ministry = "جمهورية مصر العربية\nوزارة التربية والتعليم والتعليم الفني",
                                            directorate = "مديرية التربية والتعليم بمحافظة القاهرة",
                                            levelGrade = "الصف الثالث الإعدادي",
                                            preset = preset
                                        )
                                        HeaderPreset.MOROCCO -> header.copy(
                                            ministry = "المملكة المغربية\nوزارة التربية الوطنية والتعليم الأولي والرياضة",
                                            directorate = "الأكاديمية الجهوية للتربية والتكوين",
                                            levelGrade = "السنة الثالثة من سلك الثانوي الإعدادي",
                                            preset = preset
                                        )
                                        HeaderPreset.GENERAL -> header.copy(
                                            ministry = "إدارة الشؤون التعليمية والتربوية",
                                            directorate = "قسم المواد الشرعية والإسلامية",
                                            levelGrade = "المرحلة المتوسطة / الإعدادية",
                                            preset = preset
                                        )
                                    }
                                    onHeaderChanged(updated)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Inputs grid
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = header.ministry,
                    onValueChange = { onHeaderChanged(header.copy(ministry = it)) },
                    modifier = Modifier.weight(1f).testTag("header_ministry_input"),
                    label = { Text("الوزارة والدولة") },
                    singleLine = false,
                    maxLines = 2,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header.directorate,
                    onValueChange = { onHeaderChanged(header.copy(directorate = it)) },
                    modifier = Modifier.weight(1f).testTag("header_directorate_input"),
                    label = { Text("مديرية التربية / المنطقة") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = header.schoolName,
                    onValueChange = { onHeaderChanged(header.copy(schoolName = it)) },
                    modifier = Modifier.weight(1f).testTag("header_school_input"),
                    label = { Text("اسم المؤسسة التعليمية") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header.subject,
                    onValueChange = { onHeaderChanged(header.copy(subject = it)) },
                    modifier = Modifier.weight(1f).testTag("header_subject_input"),
                    label = { Text("المادة") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = header.levelGrade,
                    onValueChange = { onHeaderChanged(header.copy(levelGrade = it)) },
                    modifier = Modifier.weight(1f).testTag("header_level_input"),
                    label = { Text("المستوى / القسم") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header.term,
                    onValueChange = { onHeaderChanged(header.copy(term = it)) },
                    modifier = Modifier.weight(1f).testTag("header_term_input"),
                    label = { Text("عنوان الاختبار (الفصل)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = header.academicYear,
                    onValueChange = { onHeaderChanged(header.copy(academicYear = it)) },
                    modifier = Modifier.weight(1f).testTag("header_year_input"),
                    label = { Text("السنة الدراسية") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = header.duration,
                    onValueChange = { onHeaderChanged(header.copy(duration = it)) },
                    modifier = Modifier.weight(1f).testTag("header_duration_input"),
                    label = { Text("المدة الزمنية") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = header.examCodeOrGroup,
                onValueChange = { onHeaderChanged(header.copy(examCodeOrGroup = it)) },
                modifier = Modifier.fillMaxWidth().testTag("header_student_bar_input"),
                label = { Text("شريط بيانات التلميذ (الاسم واللقب والقسم)") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Miniature Preview Box
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFF8FAFC),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "معاينة رأسية ورقة الامتحان:",
                        style = MaterialTheme.typography.labelSmall,
                        color = IslamicGoldDark,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${header.ministry.replace("\n", " - ")}\n${header.schoolName}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFECFDF5), RoundedCornerShape(4.dp))
                                .border(0.8.dp, IslamicEmeraldPrimary, RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${header.term}\n${header.subject} - ${header.levelGrade}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = IslamicEmeraldPrimary,
                                textAlign = TextAlign.Center
                            )
                        }

                        Text(
                            text = "السنة: ${header.academicYear}\nالمدة: ${header.duration}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.8f)
                        )
                    }
                }
            }
        }
    }
}
