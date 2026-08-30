package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.QuranPresetData
import com.example.data.model.QuranPasteResult
import com.example.data.model.QuranVerse
import com.example.ui.theme.IslamicEmeraldPrimary
import com.example.ui.theme.IslamicGoldDark
import com.example.ui.theme.IslamicGoldPrimary
import com.example.ui.theme.ParchmentQuranBg
import com.example.util.QuranProcessor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranInsertDialog(
    initialVerse: String = "",
    initialRef: String = "",
    onDismiss: () -> Unit,
    onVerseSelected: (verseText: String, reference: String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Search/Browse, 1: Smart Paste

    // Browse/Search state
    var searchQuery by remember { mutableStateOf("") }
    var selectedSurahFilter by remember { mutableStateOf<String?>(null) }

    // Smart Paste state
    var pastedRawText by remember { mutableStateOf(initialVerse) }
    var customRefText by remember { mutableStateOf(initialRef) }
    var pasteResult by remember {
        mutableStateOf<QuranPasteResult?>(
            if (initialVerse.isNotBlank()) QuranProcessor.cleanAndFormat(initialVerse) else null
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .fillMaxHeight(0.90f)
            .testTag("quran_insert_dialog"),
        content = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.MenuBook,
                                contentDescription = null,
                                tint = IslamicEmeraldPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "إدراج وضبط الآيات بالرسم العثماني",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = IslamicEmeraldPrimary
                                )
                                Text(
                                    text = "معالجة ذكية للتشكيل، أقواس ﴿ ﴾، والضبط التام للمصحف",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }

                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_quran_dialog")) {
                            Icon(Icons.Default.Close, contentDescription = "إغلاق")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab Row
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = IslamicEmeraldPrimary
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("مكتبة الآيات المقررة")
                                }
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("معالج النسخ واللصق الذكي")
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Content Area
                    Box(modifier = Modifier.weight(1f)) {
                        if (selectedTab == 0) {
                            // Search and Browse Library
                            QuranLibraryView(
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                selectedSurah = selectedSurahFilter,
                                onSelectSurah = { selectedSurahFilter = it },
                                onSelectVerse = { verse ->
                                    val formatted = QuranProcessor.wrapWithQuranBrackets(verse.textUthmani)
                                    val ref = "سورة ${verse.surahName}: الآية ${verse.ayahNumber}"
                                    onVerseSelected(formatted, ref)
                                }
                            )
                        } else {
                            // Smart Paste & Normalization View
                            QuranSmartPasteView(
                                rawText = pastedRawText,
                                onRawTextChange = {
                                    pastedRawText = it
                                    pasteResult = QuranProcessor.cleanAndFormat(it)
                                    if (pasteResult?.extractedSurahName != null && customRefText.isBlank()) {
                                        customRefText = "سورة ${pasteResult?.extractedSurahName}: ${pasteResult?.extractedAyahNumber ?: ""}".trim()
                                    }
                                },
                                referenceText = customRefText,
                                onReferenceTextChange = { customRefText = it },
                                pasteResult = pasteResult,
                                onApply = {
                                    val text = pasteResult?.cleanedText ?: QuranProcessor.cleanAndFormat(pastedRawText).cleanedText
                                    onVerseSelected(text, customRefText)
                                }
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
fun QuranLibraryView(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedSurah: String?,
    onSelectSurah: (String?) -> Unit,
    onSelectVerse: (QuranVerse) -> Unit
) {
    val verses = remember(searchQuery, selectedSurah) {
        QuranPresetData.sampleExamVerses.filter { verse ->
            val matchSearch = searchQuery.isBlank() ||
                    verse.textUthmani.contains(searchQuery) ||
                    verse.surahName.contains(searchQuery)
            val matchSurah = selectedSurah == null || verse.surahName == selectedSurah
            matchSearch && matchSurah
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth().testTag("quran_search_input"),
            placeholder = { Text("ابحث في الآيات أو اسم السورة (مثلاً: الحجرات، لقمان، البقرة...)") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Verses List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(verses) { verse ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelectVerse(verse) }
                        .testTag("verse_item_${verse.surahNumber}_${verse.ayahNumber}"),
                    colors = CardDefaults.cardColors(containerColor = ParchmentQuranBg),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFE2E8F0)))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "سورة ${verse.surahName} — الآية (${verse.ayahNumber})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = IslamicEmeraldPrimary
                            )

                            Button(
                                onClick = { onSelectVerse(verse) },
                                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmeraldPrimary),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("اختيار الآية", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Quranic text in Uthmani style
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(8.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "﴿ ${verse.textUthmani} ﴾",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 17.sp,
                                    lineHeight = 28.sp,
                                    color = Color(0xFF042F2E)
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuranSmartPasteView(
    rawText: String,
    onRawTextChange: (String) -> Unit,
    referenceText: String,
    onReferenceTextChange: (String) -> Unit,
    pasteResult: QuranPasteResult?,
    onApply: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
        // Raw Paste Text Field
        OutlinedTextField(
            value = rawText,
            onValueChange = onRawTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .testTag("quran_paste_input"),
            label = { Text("الصق الآية القرآنية هنا من أي مصدر") },
            placeholder = { Text("مثال: إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ فَأَصْلِحُوا بَيْنَ أَخَوَيْكُمْ (الحجرات: 10)") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Reference Input
        OutlinedTextField(
            value = referenceText,
            onValueChange = onReferenceTextChange,
            modifier = Modifier.fillMaxWidth().testTag("quran_reference_input"),
            label = { Text("مرجع الآية (السورة ورقم الآية)") },
            placeholder = { Text("سورة الحجرات: الآية 10") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Diagnostic Stats Badge
        if (pasteResult != null && rawText.isNotBlank()) {
            Surface(
                color = if (pasteResult.hasDiacritics) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (pasteResult.hasDiacritics) Icons.Default.Check else Icons.Default.FormatQuote,
                        contentDescription = null,
                        tint = if (pasteResult.hasDiacritics) IslamicEmeraldPrimary else Color.Red,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = pasteResult.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (pasteResult.hasDiacritics) IslamicEmeraldPrimary else Color(0xFF991B1B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live Preview of Cleaned Quranic Text
            Text(
                text = "المعاينة الحية بالرسم العثماني والأقواس القرآنية:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = IslamicEmeraldPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(ParchmentQuranBg, RoundedCornerShape(10.dp))
                    .border(1.2.dp, IslamicEmeraldPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
                    Text(
                        text = pasteResult.cleanedText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 18.sp,
                            lineHeight = 30.sp,
                            color = Color(0xFF042F2E)
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (referenceText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "[ $referenceText ]",
                            style = MaterialTheme.typography.labelSmall,
                            color = IslamicGoldDark,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onApply,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("apply_quran_paste_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = IslamicEmeraldPrimary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إدراج الآية المعالجة في ورقة الاختبار", fontWeight = FontWeight.Bold)
            }
        }
    }
}
