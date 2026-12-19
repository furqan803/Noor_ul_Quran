package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.BookmarkEntity
import com.example.data.local.CollectionEntity
import com.example.data.local.CollectionItemEntity
import com.example.data.local.NoteEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.QuranAssetLoader
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.SurahBookmarkEntity
import com.example.data.model.Ayah
import com.example.data.model.ParahInfo
import com.example.data.model.ReaderSettings
import com.example.data.model.ReaderViewMode
import com.example.data.model.ReadingTheme
import com.example.data.model.SearchResult
import com.example.data.model.SearchScope
import com.example.data.model.SurahInfo
import com.example.data.model.SurahWithAyahs
import com.example.data.model.UrduTranslator
import com.example.data.model.WordMeaning
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class QuranRepository(context: Context) {

    private val appContext = context.applicationContext
    private val dao = AppDatabase.getInstance(appContext).quranDao()
    private val prefs = PreferencesManager(appContext)
    private val loader = QuranAssetLoader(appContext)

    private val corpusMutex = Mutex()
    @Volatile
    private var cachedCorpus: QuranAssetLoader.QuranCorpus? = null

    private suspend fun getCorpus(): QuranAssetLoader.QuranCorpus {
        cachedCorpus?.let { return it }
        return corpusMutex.withLock {
            cachedCorpus ?: withContext(Dispatchers.IO) {
                loader.loadCorpus().also { cachedCorpus = it }
            }
        }
    }

    suspend fun getAllSurahs(): List<SurahInfo> {
        return getCorpus().surahs.map { it.surah }
    }

    suspend fun getAllParahs(): List<ParahInfo> {
        return getCorpus().parahs
    }

    suspend fun getSurahWithAyahs(surahId: Int): SurahWithAyahs? {
        return getCorpus().surahs.firstOrNull { it.surah.id == surahId }
    }

    private val wbwCache = ConcurrentHashMap<Int, Map<Int, List<WordMeaning>>>()

    suspend fun getWordMeaningsForSurah(surahId: Int): Map<Int, List<WordMeaning>> {
        wbwCache[surahId]?.let { return it }
        return withContext(Dispatchers.IO) {
            val loaded = loader.loadWordMeaningsForSurah(surahId)
            wbwCache[surahId] = loaded
            loaded
        }
    }

    suspend fun getParahSections(parahNumber: Int): List<SurahWithAyahs> {
        val corpus = getCorpus()
        return corpus.surahs.mapNotNull { surahWithAyahs ->
            val matchingAyahs = surahWithAyahs.ayahs.filter { it.juz == parahNumber }
            if (matchingAyahs.isEmpty()) null
            else SurahWithAyahs(surah = surahWithAyahs.surah, ayahs = matchingAyahs)
        }
    }

    suspend fun searchQuran(
        query: String,
        scope: SearchScope = SearchScope.ALL,
        limit: Int = 120
    ): List<SearchResult> {
        val trimmed = query.trim()
        if (trimmed.length < 2) return emptyList()
        val corpus = getCorpus()
        return withContext(Dispatchers.Default) {
            val normalizedQuery = stripArabicDiacritics(trimmed).lowercase()
            val results = mutableListOf<SearchResult>()
            for (item in corpus.surahs) {
                for (ayah in item.ayahs) {
                    val matchesUrdu = scope != SearchScope.ARABIC && (
                        ayah.urduText.contains(trimmed, ignoreCase = true) ||
                            ayah.maududiUrduText.contains(trimmed, ignoreCase = true)
                        )
                    val matchesArabic = scope != SearchScope.URDU && (
                        ayah.arabicText.contains(trimmed) ||
                            stripArabicDiacritics(ayah.arabicText).lowercase().contains(normalizedQuery)
                        )
                    if (matchesUrdu || matchesArabic) {
                        results.add(SearchResult(surah = item.surah, ayah = ayah))
                        if (results.size >= limit) return@withContext results
                    }
                }
            }
            results
        }
    }

    // Ayah Bookmarks
    val bookmarks: Flow<List<BookmarkEntity>> = dao.observeBookmarks()
    val bookmarkedGlobalNumbers: Flow<Set<Int>> = dao.observeBookmarkedIds().map { it.toSet() }

    // Surah Bookmarks
    val surahBookmarks: Flow<List<SurahBookmarkEntity>> = dao.observeSurahBookmarks()
    val bookmarkedSurahIds: Flow<Set<Int>> = dao.observeSurahBookmarkIds().map { it.toSet() }

    // Notes & Collections
    val notes: Flow<List<NoteEntity>> = dao.observeNotes()
    val collections: Flow<List<CollectionEntity>> = dao.observeCollections()
    val collectionItems: Flow<List<CollectionItemEntity>> = dao.observeAllCollectionItems()

    // Progress & Preferences
    val readingProgress: Flow<ReadingProgressEntity?> = dao.observeReadingProgress()
    val readerSettings: Flow<ReaderSettings> = prefs.settingsFlow

    suspend fun toggleBookmark(surah: SurahInfo, ayah: Ayah): Boolean {
        return withContext(Dispatchers.IO) {
            if (dao.isBookmarked(ayah.globalNumber)) {
                dao.deleteBookmark(ayah.globalNumber)
                false
            } else {
                dao.insertBookmark(
                    BookmarkEntity(
                        globalNumber = ayah.globalNumber,
                        surahId = surah.id,
                        ayahNumber = ayah.numberInSurah,
                        surahNameAr = surah.arabicName,
                        surahNameEn = surah.englishName,
                        arabicSnippet = ayah.arabicText,
                        urduSnippet = ayah.urduText
                    )
                )
                true
            }
        }
    }

    suspend fun removeBookmark(globalNumber: Int) {
        withContext(Dispatchers.IO) { dao.deleteBookmark(globalNumber) }
    }

    suspend fun toggleSurahBookmark(surah: SurahInfo): Boolean {
        return withContext(Dispatchers.IO) {
            if (dao.isSurahBookmarked(surah.id)) {
                dao.deleteSurahBookmark(surah.id)
                false
            } else {
                dao.insertSurahBookmark(
                    SurahBookmarkEntity(
                        surahId = surah.id,
                        surahNameAr = surah.arabicName,
                        surahNameEn = surah.englishName,
                        ayahCount = surah.ayahCount,
                        revelationType = surah.revelationType
                    )
                )
                true
            }
        }
    }

    suspend fun removeSurahBookmark(surahId: Int) {
        withContext(Dispatchers.IO) { dao.deleteSurahBookmark(surahId) }
    }

    suspend fun saveNote(surah: SurahInfo, ayah: Ayah, noteText: String) {
        withContext(Dispatchers.IO) {
            val cleaned = noteText.trim()
            if (cleaned.isEmpty()) {
                dao.deleteNote(ayah.globalNumber)
            } else {
                dao.upsertNote(
                    NoteEntity(
                        globalNumber = ayah.globalNumber,
                        surahId = surah.id,
                        ayahNumber = ayah.numberInSurah,
                        surahNameEn = surah.englishName,
                        noteText = cleaned
                    )
                )
            }
        }
    }

    suspend fun deleteNote(globalNumber: Int) {
        withContext(Dispatchers.IO) { dao.deleteNote(globalNumber) }
    }

    suspend fun createCollection(name: String, description: String = ""): Long {
        return withContext(Dispatchers.IO) {
            dao.insertCollection(
                CollectionEntity(
                    name = name.trim(),
                    description = description.trim()
                )
            )
        }
    }

    suspend fun deleteCollection(collectionId: Long) {
        withContext(Dispatchers.IO) {
            dao.deleteItemsForCollection(collectionId)
            dao.deleteCollection(collectionId)
        }
    }

    suspend fun addAyahToCollection(collectionId: Long, surah: SurahInfo, ayah: Ayah) {
        withContext(Dispatchers.IO) {
            dao.insertCollectionItem(
                CollectionItemEntity(
                    collectionId = collectionId,
                    globalNumber = ayah.globalNumber,
                    surahId = surah.id,
                    ayahNumber = ayah.numberInSurah,
                    surahNameEn = surah.englishName,
                    arabicSnippet = ayah.arabicText,
                    urduSnippet = ayah.urduText
                )
            )
        }
    }

    suspend fun removeAyahFromCollection(collectionId: Long, globalNumber: Int) {
        withContext(Dispatchers.IO) {
            dao.deleteCollectionItem(collectionId, globalNumber)
        }
    }

    suspend fun saveReadingProgress(surah: SurahInfo, ayah: Ayah) {
        withContext(Dispatchers.IO) {
            dao.upsertReadingProgress(
                ReadingProgressEntity(
                    surahId = surah.id,
                    ayahNumber = ayah.numberInSurah,
                    surahNameAr = surah.arabicName,
                    surahNameEn = surah.englishName,
                    juzNumber = ayah.juz
                )
            )
        }
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val root = JSONObject()
        root.put("app", "NoorUlQuran")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())

        val bArr = JSONArray()
        dao.getAllBookmarksOnce().forEach { b ->
            bArr.put(JSONObject().apply {
                put("globalNumber", b.globalNumber)
                put("surahId", b.surahId)
                put("ayahNumber", b.ayahNumber)
                put("surahNameAr", b.surahNameAr)
                put("surahNameEn", b.surahNameEn)
                put("arabicSnippet", b.arabicSnippet)
                put("urduSnippet", b.urduSnippet)
                put("createdAt", b.createdAt)
            })
        }
        root.put("bookmarks", bArr)

        val nArr = JSONArray()
        dao.getAllNotesOnce().forEach { n ->
            nArr.put(JSONObject().apply {
                put("globalNumber", n.globalNumber)
                put("surahId", n.surahId)
                put("ayahNumber", n.ayahNumber)
                put("surahNameEn", n.surahNameEn)
                put("noteText", n.noteText)
                put("updatedAt", n.updatedAt)
            })
        }
        root.put("notes", nArr)

        val cArr = JSONArray()
        val itemsByCol = dao.getAllCollectionItemsOnce().groupBy { it.collectionId }
        dao.getAllCollectionsOnce().forEach { c ->
            val colObj = JSONObject().apply {
                put("name", c.name)
                put("description", c.description)
                val itemsArr = JSONArray()
                itemsByCol[c.id].orEmpty().forEach { item ->
                    itemsArr.put(JSONObject().apply {
                        put("globalNumber", item.globalNumber)
                        put("surahId", item.surahId)
                        put("ayahNumber", item.ayahNumber)
                        put("surahNameEn", item.surahNameEn)
                        put("arabicSnippet", item.arabicSnippet)
                        put("urduSnippet", item.urduSnippet)
                    })
                }
                put("items", itemsArr)
            }
            cArr.put(colObj)
        }
        root.put("collections", cArr)
        root.toString(2)
    }

    suspend fun importBackupJson(jsonString: String): Int = withContext(Dispatchers.IO) {
        val root = JSONObject(jsonString)
        var restoredCount = 0

        val bArr = root.optJSONArray("bookmarks")
        if (bArr != null) {
            for (i in 0 until bArr.length()) {
                val obj = bArr.getJSONObject(i)
                dao.insertBookmark(
                    BookmarkEntity(
                        globalNumber = obj.getInt("globalNumber"),
                        surahId = obj.getInt("surahId"),
                        ayahNumber = obj.getInt("ayahNumber"),
                        surahNameAr = obj.optString("surahNameAr"),
                        surahNameEn = obj.optString("surahNameEn"),
                        arabicSnippet = obj.optString("arabicSnippet"),
                        urduSnippet = obj.optString("urduSnippet"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
                restoredCount++
            }
        }

        val nArr = root.optJSONArray("notes")
        if (nArr != null) {
            for (i in 0 until nArr.length()) {
                val obj = nArr.getJSONObject(i)
                dao.upsertNote(
                    NoteEntity(
                        globalNumber = obj.getInt("globalNumber"),
                        surahId = obj.getInt("surahId"),
                        ayahNumber = obj.getInt("ayahNumber"),
                        surahNameEn = obj.optString("surahNameEn"),
                        noteText = obj.getString("noteText"),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
                restoredCount++
            }
        }

        val cArr = root.optJSONArray("collections")
        if (cArr != null) {
            for (i in 0 until cArr.length()) {
                val colObj = cArr.getJSONObject(i)
                val colId = dao.insertCollection(
                    CollectionEntity(
                        name = colObj.getString("name"),
                        description = colObj.optString("description")
                    )
                )
                val items = colObj.optJSONArray("items")
                if (items != null) {
                    for (j in 0 until items.length()) {
                        val item = items.getJSONObject(j)
                        dao.insertCollectionItem(
                            CollectionItemEntity(
                                collectionId = colId,
                                globalNumber = item.getInt("globalNumber"),
                                surahId = item.getInt("surahId"),
                                ayahNumber = item.getInt("ayahNumber"),
                                surahNameEn = item.optString("surahNameEn"),
                                arabicSnippet = item.optString("arabicSnippet"),
                                urduSnippet = item.optString("urduSnippet")
                            )
                        )
                    }
                }
                restoredCount++
            }
        }
        restoredCount
    }

    suspend fun setArabicFontSize(sizeSp: Float) = prefs.setArabicFontSize(sizeSp)
    suspend fun setUrduFontSize(sizeSp: Float) = prefs.setUrduFontSize(sizeSp)
    suspend fun setShowUrduTranslation(show: Boolean) = prefs.setShowUrduTranslation(show)
    suspend fun setReadingTheme(theme: ReadingTheme) = prefs.setReadingTheme(theme)
    suspend fun setUrduTranslator(translator: UrduTranslator) = prefs.setUrduTranslator(translator)
    suspend fun setUrduFontChoice(fontChoice: com.example.data.model.UrduFontChoice) = prefs.setUrduFontChoice(fontChoice)
    suspend fun setReaderViewMode(mode: ReaderViewMode) = prefs.setReaderViewMode(mode)
    suspend fun setSelectedReciterId(reciterId: String) = prefs.setSelectedReciterId(reciterId)
    suspend fun setPlayUrduAudioAfterAyah(play: Boolean) = prefs.setPlayUrduAudioAfterAyah(play)
    suspend fun setPrayerCityKey(cityKey: String) = prefs.setPrayerCityKey(cityKey)

    private fun stripArabicDiacritics(input: String): String {
        return input.replace(ARABIC_DIACRITICS_REGEX, "")
    }

    companion object {
        private val ARABIC_DIACRITICS_REGEX = Regex("[\\u0610-\\u061A\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")

        @Volatile
        private var INSTANCE: QuranRepository? = null

        fun getInstance(context: Context): QuranRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: QuranRepository(context).also { INSTANCE = it }
            }
        }
    }
}
