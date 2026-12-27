package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cached_ayahs",
    indices = [
        Index(value = ["juzNumber"]),
        Index(value = ["surahNumber", "numberInSurah"]),
    ],
)
data class CachedAyahEntity(
    @PrimaryKey val globalAyahNumber: Int,
    val juzNumber: Int,
    val surahNumber: Int,
    val surahNameArabic: String,
    val surahNameEnglish: String,
    val surahTranslationEnglish: String,
    val numberInSurah: Int,
    val textArabic: String,
    val textEnglish: String,
    val page: Int,
)

@Entity(tableName = "cached_juz_meta")
data class CachedJuzMetaEntity(
    @PrimaryKey val juzNumber: Int,
    val ayahCount: Int,
    val downloadedAtMillis: Long,
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val juzNumbersCsv: String,
    val difficultyName: String,
    val questionTypesCsv: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val percentage: Int,
    val durationSeconds: Int,
    val completedAtMillis: Long,
)
