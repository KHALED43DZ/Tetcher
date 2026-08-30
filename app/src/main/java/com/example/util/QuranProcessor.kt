package com.example.util

import com.example.data.model.QuranPasteResult
import java.util.regex.Pattern

object QuranProcessor {

    // Range of Arabic diacritics & Quranic Uthmani annotation marks
    private val TASHKEEL_REGEX = Pattern.compile("[\u064B-\u065F\u0670\u06D6-\u06ED]")
    private val AYAH_NUM_BRACKETS_REGEX = Pattern.compile("[\\(\\[\\{«]([0-9٠-٩]+)[\\)\\]\\}»]")
    private val SURAH_AYAH_REF_REGEX = Pattern.compile("(?:سورة\\s+)?([\\p{IsArabic}\\s]+)[:\\s]+(?:الآية\\s+)?([0-9٠-٩]+)")

    fun cleanAndFormat(rawInput: String, autoWrapBrackets: Boolean = true): QuranPasteResult {
        if (rawInput.isBlank()) {
            return QuranPasteResult(
                cleanedText = "",
                extractedAyahNumber = null,
                extractedSurahName = null,
                hasDiacritics = false,
                diacriticsCount = 0,
                wasModified = false,
                details = "النص فارغ"
            )
        }

        var text = rawInput

        // 1. Strip HTML tags if pasted from web
        text = text.replace(Regex("<[^>]*>"), " ")
        text = text.replace("&nbsp;", " ")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")

        // 2. Remove invisible control chars, BOM, BiDi directional marks except legitimate spaces/breaks
        text = text.replace(Regex("[\uFEFF\u200B\u200E\u200F\u202A\u202B\u202C\u202D\u202E\u2066\u2067\u2068\u2069]"), "")

        // 3. Extract Surah reference if included in text (e.g. [سورة الحجرات: 10])
        var extractedSurahName: String? = null
        var extractedAyahNumber: Int? = null

        val refMatcher = SURAH_AYAH_REF_REGEX.matcher(text)
        if (refMatcher.find()) {
            extractedSurahName = refMatcher.group(1)?.trim()
            val ayahStr = refMatcher.group(2)
            extractedAyahNumber = parseArabicOrAsciiNumber(ayahStr)
        }

        // 4. Normalize ayah number markers inside verse: replace (10) or [١٠] with ornamental ayah format ﴿١٠﴾ or ﴿10﴾
        text = AYAH_NUM_BRACKETS_REGEX.matcher(text).replaceAll(" ﴿$1﴾ ")

        // 5. Normalize outer brackets to ornamental Quranic brackets: ﴿ ... ﴾
        text = text.trim()
        val startsWithBracket = text.startsWith("﴿") || text.startsWith("(") || text.startsWith("[") || text.startsWith("{") || text.startsWith("«") || text.startsWith("\"")
        val endsWithBracket = text.endsWith("﴾") || text.endsWith(")") || text.endsWith("]") || text.endsWith("}") || text.endsWith("»") || text.endsWith("\"")

        if (startsWithBracket && endsWithBracket && text.length > 2) {
            text = text.substring(1, text.length - 1).trim()
        }

        // 6. Clean multiple whitespace
        text = text.replace(Regex("\\s+"), " ").trim()

        // 7. Count Tashkeel & Diacritics
        var diacriticsCount = 0
        val tashkeelMatcher = TASHKEEL_REGEX.matcher(text)
        while (tashkeelMatcher.find()) {
            diacriticsCount++
        }

        val hasDiacritics = diacriticsCount > 0

        // 8. Auto-wrap with authentic Quranic brackets ﴿ ﴾
        val finalText = if (autoWrapBrackets && text.isNotBlank() && !text.startsWith("﴿") && !text.endsWith("﴾")) {
            "﴿ $text ﴾"
        } else {
            text
        }

        val wasModified = finalText != rawInput.trim()

        val details = buildString {
            append("تمت معالجة النص: ")
            if (hasDiacritics) {
                append("يحتوي على $diacriticsCount علامة تشكيل وضبط عثماني.")
            } else {
                append("تنبيه: النص خالٍ من التشكيل.")
            }
            if (extractedSurahName != null) {
                append(" (مرجع: $extractedSurahName)")
            }
        }

        return QuranPasteResult(
            cleanedText = finalText,
            extractedAyahNumber = extractedAyahNumber,
            extractedSurahName = extractedSurahName,
            hasDiacritics = hasDiacritics,
            diacriticsCount = diacriticsCount,
            wasModified = wasModified,
            details = details
        )
    }

    fun countDiacritics(text: String): Int {
        var count = 0
        val matcher = TASHKEEL_REGEX.matcher(text)
        while (matcher.find()) {
            count++
        }
        return count
    }

    fun wrapWithQuranBrackets(text: String): String {
        val trimmed = text.trim()
            .removePrefix("﴿").removeSuffix("﴾")
            .removePrefix("(").removeSuffix(")")
            .removePrefix("[").removeSuffix("]")
            .removePrefix("«").removeSuffix("»")
            .trim()
        return "﴿ $trimmed ﴾"
    }

    private fun parseArabicOrAsciiNumber(raw: String?): Int? {
        if (raw.isNullOrBlank()) return null
        val normalized = raw.map { ch ->
            when (ch) {
                '٠' -> '0'
                '١' -> '1'
                '٢' -> '2'
                '٣' -> '3'
                '٤' -> '4'
                '٥' -> '5'
                '٦' -> '6'
                '٧' -> '7'
                '٨' -> '8'
                '٩' -> '9'
                else -> ch
            }
        }.joinToString("")
        return normalized.toIntOrNull()
    }
}
