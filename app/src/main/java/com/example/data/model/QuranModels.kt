package com.example.data.model

enum class ReadingTheme(val label: String, val isDark: Boolean) {
    CLASSIC_GREEN("Green", false),
    ROYAL_BLUE("Blue", false),
    DARK_CHARCOAL("Dark", true),
    DUSK_BLUE("Dusk", true),
    NIGHT_OLED("Night", true),
    SEPIA("Sepia", false)
}

enum class UrduTranslator(val label: String, val urduLabel: String) {
    JALANDHRY("Fateh M. Jalandhri", "فتح محمد جالندھری"),
    MAUDUDI("Abul A'ala Maududi", "ابوالاعلیٰ مودودی")
}

enum class UrduFontChoice(val label: String) {
    GULZAR("Gulzar"),
    NOTO_NASTALIQ("Nastaliq"),
    SCHEHERAZADE("Naskh")
}

enum class ReaderViewMode(val label: String) {
    WORD_BY_WORD("Word by Word"),
    TRANSLATION("Translation"),
    MUSHAF("Mushaf"),
    DUAL_URDU("Dual Urdu")
}

enum class SearchScope(val label: String) {
    ALL("All"),
    URDU("Urdu"),
    ARABIC("Arabic")
}

data class WordMeaning(
    val arabic: String,
    val urdu: String
)

data class ReciterOption(
    val id: String,
    val name: String,
    val bitrate: Int
) {
    fun audioUrl(globalAyahNumber: Int): String =
        "https://cdn.islamic.network/quran/audio/$bitrate/$id/$globalAyahNumber.mp3"

    companion object {
        val ALL = listOf(
            ReciterOption("ar.alafasy", "Mishary Rashid Alafasy", 128),
            ReciterOption("ar.abdulbasitmurattal", "Abdul Basit (Murattal)", 192),
            ReciterOption("ar.husary", "Mahmoud Khalil Al-Husary", 128),
            ReciterOption("ar.minshawi", "Mohamed Siddiq Al-Minshawi", 128)
        )

        fun byId(id: String): ReciterOption =
            ALL.firstOrNull { it.id == id } ?: ALL.first()
    }
}

data class Ayah(
    val surahId: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val juz: Int,
    val page: Int,
    val ruku: Int,
    val sajda: Boolean,
    val arabicText: String,
    val urduText: String,
    val maududiUrduText: String
) {
    fun translationFor(translator: UrduTranslator): String = when (translator) {
        UrduTranslator.JALANDHRY -> urduText
        UrduTranslator.MAUDUDI -> maududiUrduText.ifBlank { urduText }
    }
}

data class SurahInfo(
    val id: Int,
    val arabicName: String,
    val englishName: String,
    val englishTranslation: String,
    val revelationType: String,
    val ayahCount: Int,
    val startJuz: Int
) {
    val cleanArabicName: String
        get() = arabicName
            .removePrefix("سُورَةُ ")
            .removePrefix("سورة ")
            .trim()

    val urduRevelationLabel: String
        get() = if (revelationType.equals("Meccan", ignoreCase = true)) "مکی" else "مدنی"
}

data class SurahWithAyahs(
    val surah: SurahInfo,
    val ayahs: List<Ayah>
)

data class ParahInfo(
    val number: Int,
    val arabicName: String,
    val transliteration: String,
    val startSurahId: Int,
    val startSurahName: String,
    val startAyahNumber: Int,
    val ayahCount: Int
)

data class SearchResult(
    val surah: SurahInfo,
    val ayah: Ayah
)

data class ReaderSettings(
    val arabicFontSizeSp: Float = 28f,
    val urduFontSizeSp: Float = 18f,
    val showUrduTranslation: Boolean = true,
    val readingTheme: ReadingTheme = ReadingTheme.CLASSIC_GREEN,
    val urduTranslator: UrduTranslator = UrduTranslator.JALANDHRY,
    val urduFontChoice: UrduFontChoice = UrduFontChoice.GULZAR,
    val readerViewMode: ReaderViewMode = ReaderViewMode.WORD_BY_WORD,
    val selectedReciterId: String = ReciterOption.ALL.first().id,
    val playUrduAudioAfterAyah: Boolean = false,
    val prayerCityKey: String = "multan"
)
