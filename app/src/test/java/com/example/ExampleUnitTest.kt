package com.example

import com.example.data.local.PrayerTimeCalculator
import com.example.data.model.ReadingTheme
import com.example.data.model.WordMeaning
import com.example.data.update.AppUpdateManager
import com.example.ui.components.formatMillis
import com.example.ui.components.mergeEmptyWordMeanings
import com.example.ui.components.toArabicDigits
import com.example.ui.screens.highlightQuery
import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class ExampleUnitTest {

    @Test
    fun `arabic digits conversion handles multi-digit numbers`() {
        assertEquals("١", 1.toArabicDigits())
        assertEquals("١١٤", 114.toArabicDigits())
        assertEquals("٢٨٦", 286.toArabicDigits())
    }

    @Test
    fun `formatMillis renders mm ss properly`() {
        assertEquals("00:00", formatMillis(0))
        assertEquals("00:03", formatMillis(3500))
        assertEquals("01:05", formatMillis(65_000))
    }

    @Test
    fun `mergeEmptyWordMeanings attaches empty Urdu words to neighbor`() {
        val input = listOf(
            WordMeaning("بِسْمِ", ""),
            WordMeaning("ٱللَّهِ", "اللہ کے نام سے"),
            WordMeaning("ٱلرَّحْمَٰنِ", "بڑا مہربان")
        )
        val merged = mergeEmptyWordMeanings(input)
        assertEquals(2, merged.size)
        assertEquals("بِسْمِ ٱللَّهِ", merged[0].arabic)
        assertEquals("اللہ کے نام سے", merged[0].urdu)
    }

    @Test
    fun `highlightQuery creates span styles for every match`() {
        val annotated = highlightQuery("اور صبر اور نماز سے مدد لو، صبر کرو", "صبر", Color.Yellow)
        assertEquals(2, annotated.spanStyles.size)
    }

    @Test
    fun `prayer calculator computes 5 prayers for Multan`() {
        val schedule = PrayerTimeCalculator.computeSchedule("multan")
        assertEquals("Multan", schedule.city.name)
        assertEquals(5, schedule.entries.size)
        assertTrue(schedule.activeIndex in 0..4)
        assertTrue(schedule.remainingLabel.isNotBlank())
    }

    @Test
    fun `six reading themes default to classic green and include all modes`() {
        assertEquals(6, ReadingTheme.entries.size)
        assertEquals(ReadingTheme.CLASSIC_GREEN, ReadingTheme.entries.first())
    }

    @Test
    fun `github repo is configured for in-app updates`() {
        assertEquals("furqan803/Noor_ul_Quran", BuildConfig.GITHUB_REPO)
    }

    @Test
    fun `bundled offline Quran JSON has all 114 surahs and 6236 ayahs`() {
        val assetsDir = listOf(
            File("src/main/assets"),
            File("app/src/main/assets")
        ).first { it.exists() }

        val quranRoot = JSONObject(File(assetsDir, "quran_urdu.json").readText(Charsets.UTF_8))
        val surahs = quranRoot.getJSONArray("surahs")
        assertEquals(114, surahs.length())

        var totalAyahs = 0
        for (i in 0 until surahs.length()) {
            val ayahs = surahs.getJSONObject(i).getJSONArray("ayahs")
            totalAyahs += ayahs.length()
        }
        assertEquals(6236, totalAyahs)

        val wbwRoot = JSONObject(File(assetsDir, "quran_wbw_ur.json").readText(Charsets.UTF_8))
        assertEquals(114, wbwRoot.length())
        assertEquals(7, wbwRoot.getJSONObject("1").length())
    }

    @Test
    fun `bundled Arabic and Urdu fonts are full non-subset TTFs`() {
        val fontDir = listOf(
            File("src/main/res/font"),
            File("app/src/main/res/font")
        ).first { it.exists() }

        val scheherazade = File(fontDir, "scheherazade_new.ttf")
        val gulzar = File(fontDir, "gulzar.ttf")
        val nastaliq = File(fontDir, "noto_nastaliq_urdu.ttf")

        assertTrue("scheherazade_new.ttf missing or subsetted", scheherazade.length() > 200_000)
        assertTrue("gulzar.ttf missing or subsetted", gulzar.length() > 200_000)
        assertTrue("noto_nastaliq_urdu.ttf missing or subsetted", nastaliq.length() > 200_000)
    }

    @Test
    fun `update version comparison handles semantic version bumps`() {
        assertTrue(AppUpdateManager.isRemoteNewer("v1.0.1", "1.0.0"))
        assertTrue(AppUpdateManager.isRemoteNewer("1.1.0", "1.0.9"))
        assertTrue(AppUpdateManager.isRemoteNewer("2.0.0", "1.9.9"))
        assertEquals(false, AppUpdateManager.isRemoteNewer("v1.0.0", "1.0.0"))
        assertEquals(false, AppUpdateManager.isRemoteNewer("1.0.0", "1.0.1"))
    }
}
