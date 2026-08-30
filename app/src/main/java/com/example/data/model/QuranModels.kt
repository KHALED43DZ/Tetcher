package com.example.data.model

data class QuranVerse(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val textUthmani: String,
    val juzNumber: Int = 1
)

data class SurahMeta(
    val number: Int,
    val nameAr: String,
    val totalVerses: Int,
    val revelationType: String // "مكية" or "مدنية"
)

data class QuranPasteResult(
    val cleanedText: String,
    val extractedAyahNumber: Int?,
    val extractedSurahName: String?,
    val hasDiacritics: Boolean,
    val diacriticsCount: Int,
    val wasModified: Boolean,
    val details: String
)
