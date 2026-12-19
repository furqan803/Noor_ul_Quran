package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val globalNumber: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val arabicSnippet: String,
    val urduSnippet: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "surah_bookmarks")
data class SurahBookmarkEntity(
    @PrimaryKey val surahId: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val ayahCount: Int,
    val revelationType: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ayah_notes")
data class NoteEntity(
    @PrimaryKey val globalNumber: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameEn: String,
    val noteText: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "collection_items",
    primaryKeys = ["collectionId", "globalNumber"]
)
data class CollectionItemEntity(
    val collectionId: Long,
    val globalNumber: Int,
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameEn: String,
    val arabicSnippet: String,
    val urduSnippet: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val id: Int = 1,
    val surahId: Int,
    val ayahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val juzNumber: Int,
    val updatedAt: Long = System.currentTimeMillis()
)
