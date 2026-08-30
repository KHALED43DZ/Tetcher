package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.util.QuranProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `test Quran text processor cleaning and bracket wrapping`() {
        val rawInput = "إِنَّمَا الْمُؤْمِنُونَ إِخْوَةٌ (سورة الحجرات: 10)"
        val result = QuranProcessor.cleanAndFormat(rawInput)

        assertTrue(result.cleanedText.startsWith("﴿"))
        assertTrue(result.cleanedText.endsWith("﴾"))
        assertEquals("الحجرات", result.extractedSurahName)
        assertEquals(10, result.extractedAyahNumber)
    }

    @Test
    fun `test diacritics detection in Quranic text`() {
        val textWithTashkeel = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val count = QuranProcessor.countDiacritics(textWithTashkeel)
        assertTrue(count > 5)
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue(appName.isNotBlank())
    }
}
