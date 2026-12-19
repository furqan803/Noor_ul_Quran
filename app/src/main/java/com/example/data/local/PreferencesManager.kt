package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderViewMode
import com.example.data.model.ReadingTheme
import com.example.data.model.ReciterOption
import com.example.data.model.UrduFontChoice
import com.example.data.model.UrduTranslator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.readerPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "aasan_quran_reader_prefs"
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val URDU_FONT_SIZE = floatPreferencesKey("urdu_font_size")
        val SHOW_URDU = booleanPreferencesKey("show_urdu_translation")
        val READING_THEME = stringPreferencesKey("reading_theme")
        val URDU_TRANSLATOR = stringPreferencesKey("urdu_translator")
        val URDU_FONT = stringPreferencesKey("urdu_font_choice")
        val READER_VIEW_MODE = stringPreferencesKey("reader_view_mode")
        val RECITER_ID = stringPreferencesKey("selected_reciter_id")
        val PLAY_URDU_AUDIO = booleanPreferencesKey("play_urdu_audio_after_ayah")
        val PRAYER_CITY_KEY = stringPreferencesKey("prayer_city_key")
    }

    val settingsFlow: Flow<ReaderSettings> = context.readerPrefsDataStore.data.map { prefs ->
        val savedTheme = prefs[Keys.READING_THEME]
        val theme = when (savedTheme) {
            "EMERALD_PARCHMENT", "WARM_TERRACOTTA" -> ReadingTheme.CLASSIC_GREEN
            "WARM_SEPIA" -> ReadingTheme.SEPIA
            "NIGHT_GOLD" -> ReadingTheme.DARK_CHARCOAL
            else -> ReadingTheme.entries.firstOrNull { it.name == savedTheme }
                ?: ReadingTheme.CLASSIC_GREEN
        }

        val translator = UrduTranslator.entries.firstOrNull {
            it.name == (prefs[Keys.URDU_TRANSLATOR] ?: UrduTranslator.JALANDHRY.name)
        } ?: UrduTranslator.JALANDHRY

        val urduFont = UrduFontChoice.entries.firstOrNull {
            it.name == (prefs[Keys.URDU_FONT] ?: UrduFontChoice.GULZAR.name)
        } ?: UrduFontChoice.GULZAR

        val savedModeName = prefs[Keys.READER_VIEW_MODE]
        val viewMode = when (savedModeName) {
            "SIMPLE_TRANSLATION" -> ReaderViewMode.TRANSLATION
            "COMPARE" -> ReaderViewMode.DUAL_URDU
            else -> ReaderViewMode.entries.firstOrNull { it.name == savedModeName }
                ?: ReaderViewMode.WORD_BY_WORD
        }

        ReaderSettings(
            arabicFontSizeSp = (prefs[Keys.ARABIC_FONT_SIZE] ?: 28f).coerceIn(20f, 44f),
            urduFontSizeSp = (prefs[Keys.URDU_FONT_SIZE] ?: 18f).coerceIn(13f, 28f),
            showUrduTranslation = prefs[Keys.SHOW_URDU] ?: true,
            readingTheme = theme,
            urduTranslator = translator,
            urduFontChoice = urduFont,
            readerViewMode = viewMode,
            selectedReciterId = prefs[Keys.RECITER_ID] ?: ReciterOption.ALL.first().id,
            playUrduAudioAfterAyah = prefs[Keys.PLAY_URDU_AUDIO] ?: false,
            prayerCityKey = prefs[Keys.PRAYER_CITY_KEY] ?: "multan"
        )
    }

    suspend fun setArabicFontSize(sizeSp: Float) {
        context.readerPrefsDataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(20f, 44f) }
    }

    suspend fun setUrduFontSize(sizeSp: Float) {
        context.readerPrefsDataStore.edit { it[Keys.URDU_FONT_SIZE] = sizeSp.coerceIn(13f, 28f) }
    }

    suspend fun setShowUrduTranslation(show: Boolean) {
        context.readerPrefsDataStore.edit { it[Keys.SHOW_URDU] = show }
    }

    suspend fun setReadingTheme(theme: ReadingTheme) {
        context.readerPrefsDataStore.edit { it[Keys.READING_THEME] = theme.name }
    }

    suspend fun setUrduTranslator(translator: UrduTranslator) {
        context.readerPrefsDataStore.edit { it[Keys.URDU_TRANSLATOR] = translator.name }
    }

    suspend fun setUrduFontChoice(fontChoice: UrduFontChoice) {
        context.readerPrefsDataStore.edit { it[Keys.URDU_FONT] = fontChoice.name }
    }

    suspend fun setReaderViewMode(mode: ReaderViewMode) {
        context.readerPrefsDataStore.edit { it[Keys.READER_VIEW_MODE] = mode.name }
    }

    suspend fun setSelectedReciterId(reciterId: String) {
        context.readerPrefsDataStore.edit { it[Keys.RECITER_ID] = reciterId }
    }

    suspend fun setPlayUrduAudioAfterAyah(play: Boolean) {
        context.readerPrefsDataStore.edit { it[Keys.PLAY_URDU_AUDIO] = play }
    }

    suspend fun setPrayerCityKey(cityKey: String) {
        context.readerPrefsDataStore.edit { it[Keys.PRAYER_CITY_KEY] = cityKey }
    }
}
