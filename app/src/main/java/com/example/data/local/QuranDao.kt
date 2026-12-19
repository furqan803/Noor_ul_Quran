package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    // Ayah Bookmarks
    @Query("SELECT * FROM bookmarks ORDER BY createdAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT globalNumber FROM bookmarks")
    fun observeBookmarkedIds(): Flow<List<Int>>

    @Query("SELECT * FROM bookmarks")
    suspend fun getAllBookmarksOnce(): List<BookmarkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE globalNumber = :globalNumber")
    suspend fun deleteBookmark(globalNumber: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE globalNumber = :globalNumber)")
    suspend fun isBookmarked(globalNumber: Int): Boolean

    // Surah Bookmarks
    @Query("SELECT * FROM surah_bookmarks ORDER BY createdAt DESC")
    fun observeSurahBookmarks(): Flow<List<SurahBookmarkEntity>>

    @Query("SELECT surahId FROM surah_bookmarks")
    fun observeSurahBookmarkIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahBookmark(surahBookmark: SurahBookmarkEntity)

    @Query("DELETE FROM surah_bookmarks WHERE surahId = :surahId")
    suspend fun deleteSurahBookmark(surahId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM surah_bookmarks WHERE surahId = :surahId)")
    suspend fun isSurahBookmarked(surahId: Int): Boolean

    // Personal Notes
    @Query("SELECT * FROM ayah_notes ORDER BY updatedAt DESC")
    fun observeNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM ayah_notes")
    suspend fun getAllNotesOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Query("DELETE FROM ayah_notes WHERE globalNumber = :globalNumber")
    suspend fun deleteNote(globalNumber: Int)

    // Collections
    @Query("SELECT * FROM collections ORDER BY createdAt DESC")
    fun observeCollections(): Flow<List<CollectionEntity>>

    @Query("SELECT * FROM collections")
    suspend fun getAllCollectionsOnce(): List<CollectionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity): Long

    @Query("DELETE FROM collections WHERE id = :collectionId")
    suspend fun deleteCollection(collectionId: Long)

    @Query("DELETE FROM collection_items WHERE collectionId = :collectionId")
    suspend fun deleteItemsForCollection(collectionId: Long)

    @Query("SELECT * FROM collection_items ORDER BY addedAt DESC")
    fun observeAllCollectionItems(): Flow<List<CollectionItemEntity>>

    @Query("SELECT * FROM collection_items")
    suspend fun getAllCollectionItemsOnce(): List<CollectionItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollectionItem(item: CollectionItemEntity)

    @Query("DELETE FROM collection_items WHERE collectionId = :collectionId AND globalNumber = :globalNumber")
    suspend fun deleteCollectionItem(collectionId: Long, globalNumber: Int)

    // Reading Progress
    @Query("SELECT * FROM reading_progress WHERE id = 1")
    fun observeReadingProgress(): Flow<ReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)
}
