package com.example.data.local

import android.content.Context
import android.util.JsonReader
import com.example.data.model.Ayah
import com.example.data.model.ParahInfo
import com.example.data.model.SurahInfo
import com.example.data.model.SurahWithAyahs
import java.io.InputStreamReader

class QuranAssetLoader(private val context: Context) {

    data class QuranCorpus(
        val surahs: List<SurahWithAyahs>,
        val parahs: List<ParahInfo>
    )

    fun loadCorpus(): QuranCorpus {
        val surahs = mutableListOf<SurahWithAyahs>()
        context.assets.open("quran_urdu.json").use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "surahs" -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                surahs.add(readSurah(reader))
                            }
                            reader.endArray()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }
        val parahs = buildParahIndex(surahs)
        return QuranCorpus(surahs = surahs, parahs = parahs)
    }

    fun loadWordMeaningsForSurah(surahId: Int): Map<Int, List<com.example.data.model.WordMeaning>> {
        val targetKey = surahId.toString()
        val result = mutableMapOf<Int, List<com.example.data.model.WordMeaning>>()
        context.assets.open("quran_wbw_ur.json").use { input ->
            JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    val chKey = reader.nextName()
                    if (chKey == targetKey) {
                        reader.beginObject()
                        while (reader.hasNext()) {
                            val ayahNum = reader.nextName().toIntOrNull()
                            if (ayahNum != null) {
                                val words = mutableListOf<com.example.data.model.WordMeaning>()
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    reader.beginArray()
                                    val ar = if (reader.hasNext()) reader.nextString() else ""
                                    val ur = if (reader.hasNext()) reader.nextString() else ""
                                    while (reader.hasNext()) reader.skipValue()
                                    reader.endArray()
                                    if (ar.isNotEmpty()) {
                                        words.add(com.example.data.model.WordMeaning(ar, ur))
                                    }
                                }
                                reader.endArray()
                                result[ayahNum] = words
                            } else {
                                reader.skipValue()
                            }
                        }
                        reader.endObject()
                    } else {
                        reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }
        return result
    }

    private fun readSurah(reader: JsonReader): SurahWithAyahs {
        var id = 0
        var ar = ""
        var en = ""
        var tr = ""
        var rev = ""
        val ayahs = mutableListOf<Ayah>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "id" -> id = reader.nextInt()
                "ar" -> ar = reader.nextString()
                "en" -> en = reader.nextString()
                "tr" -> tr = reader.nextString()
                "rev" -> rev = reader.nextString()
                "ayahs" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        ayahs.add(readAyah(reader, id))
                    }
                    reader.endArray()
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        val surahInfo = SurahInfo(
            id = id,
            arabicName = ar,
            englishName = en,
            englishTranslation = tr,
            revelationType = rev,
            ayahCount = ayahs.size,
            startJuz = ayahs.firstOrNull()?.juz ?: 1
        )
        return SurahWithAyahs(surah = surahInfo, ayahs = ayahs)
    }

    private fun readAyah(reader: JsonReader, surahId: Int): Ayah {
        var numberInSurah = 0
        var globalNumber = 0
        var juz = 1
        var page = 1
        var ruku = 1
        var sajda = false
        var arabicText = ""
        var urduText = ""
        var maududiText = ""

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "n" -> numberInSurah = reader.nextInt()
                "g" -> globalNumber = reader.nextInt()
                "j" -> juz = reader.nextInt()
                "p" -> page = reader.nextInt()
                "r" -> ruku = reader.nextInt()
                "s" -> sajda = reader.nextBoolean()
                "a" -> arabicText = reader.nextString()
                "u" -> urduText = reader.nextString()
                "m" -> maududiText = reader.nextString()
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        return Ayah(
            surahId = surahId,
            numberInSurah = numberInSurah,
            globalNumber = globalNumber,
            juz = juz,
            page = page,
            ruku = ruku,
            sajda = sajda,
            arabicText = arabicText,
            urduText = urduText,
            maududiUrduText = maududiText
        )
    }

    private fun buildParahIndex(surahs: List<SurahWithAyahs>): List<ParahInfo> {
        val surahMap = surahs.associateBy { it.surah.id }
        val grouped = surahs.flatMap { it.ayahs }.groupBy { it.juz }
        return (1..30).map { juzNum ->
            val ayahs = grouped[juzNum].orEmpty()
            val first = ayahs.firstOrNull()
            val startSurah = first?.let { surahMap[it.surahId]?.surah }
            val names = PARAH_NAMES[juzNum - 1]
            ParahInfo(
                number = juzNum,
                arabicName = names.first,
                transliteration = names.second,
                startSurahId = first?.surahId ?: 1,
                startSurahName = startSurah?.englishName ?: "Al-Faatiha",
                startAyahNumber = first?.numberInSurah ?: 1,
                ayahCount = ayahs.size
            )
        }
    }

    companion object {
        private val PARAH_NAMES = listOf(
            "الم" to "Alif-Laam-Meem",
            "سَيَقُولُ" to "Sayaqool",
            "تِلْكَ الرُّسُلُ" to "Tilkal Rusull",
            "لَنْ تَنَالُوا" to "Lan Tana Loo",
            "وَالْمُحْصَنَاتُ" to "Wal Mohsanat",
            "لَا يُحِبُّ اللَّهُ" to "La Yuhibbullah",
            "وَإِذَا سَمِعُوا" to "Wa Iza Samiu",
            "وَلَوْ أَنَّنَا" to "Wa Lau Annana",
            "قَالَ الْمَلَأُ" to "Qalal Malao",
            "وَاعْلَمُوا" to "Wa A'lamu",
            "يَعْتَذِرُونَ" to "Yatazeroon",
            "وَمَا مِنْ دَابَّةٍ" to "Wa Mamin Da'abat",
            "وَمَا أُبَرِّئُ" to "Wa Ma Ubrioo",
            "رُبَمَا" to "Rubama",
            "سُبْحَانَ الَّذِي" to "Subhanallazi",
            "قَالَ أَلَمْ" to "Qal Alam",
            "اقْتَرَبَ" to "Aqtarabo",
            "قَدْ أَفْلَحَ" to "Qadd Aflaha",
            "وَقَالَ الَّذِينَ" to "Wa Qalallazina",
            "أَمَّنْ خَلَقَ" to "A'man Khalaq",
            "اتْلُ مَا أُوحِيَ" to "Utlu Ma Oohi",
            "وَمَنْ يَقْنُتْ" to "Wa Manyaqnut",
            "وَمَا لِيَ" to "Wa Mali",
            "فَمَنْ أَظْلَمُ" to "Faman Azlam",
            "إِلَيْهِ يُرَدُّ" to "Elahe Yuruddo",
            "حم" to "Ha'a Meem",
            "قَالَ فَمَا خَطْبُكُمْ" to "Qala Fama Khatbukum",
            "قَدْ سَمِعَ اللَّهُ" to "Qadd Sami Allah",
            "تَبَارَكَ الَّذِي" to "Tabarakallazi",
            "عَمَّ يَتَسَاءَلُونَ" to "Amma Yatasa'aloon"
        )
    }
}
