package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT juzNumber FROM cached_juz_meta ORDER BY juzNumber ASC")
    fun observeCachedJuzNumbers(): Flow<List<Int>>

    @Query("SELECT * FROM cached_juz_meta ORDER BY juzNumber ASC")
    fun observeCachedJuzMeta(): Flow<List<CachedJuzMetaEntity>>

    @Query("SELECT COUNT(*) FROM cached_ayahs WHERE juzNumber = :juzNumber")
    suspend fun countAyahsForJuz(juzNumber: Int): Int

    @Query("SELECT * FROM cached_ayahs WHERE juzNumber IN (:juzNumbers) ORDER BY globalAyahNumber ASC")
    suspend fun getAyahsForJuzList(juzNumbers: List<Int>): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE juzNumber = :juzNumber ORDER BY globalAyahNumber ASC LIMIT :limit")
    suspend fun getPreviewAyahsForJuz(juzNumber: Int, limit: Int = 3): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJuzMeta(meta: CachedJuzMetaEntity)

    @Query("DELETE FROM cached_ayahs WHERE juzNumber = :juzNumber")
    suspend fun deleteAyahsForJuz(juzNumber: Int)

    @Query("DELETE FROM cached_juz_meta WHERE juzNumber = :juzNumber")
    suspend fun deleteJuzMeta(juzNumber: Int)

    @Query("SELECT * FROM quiz_attempts ORDER BY completedAtMillis DESC")
    fun observeQuizAttempts(): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizAttempt(attempt: QuizAttemptEntity): Long

    @Query("DELETE FROM quiz_attempts WHERE id = :id")
    suspend fun deleteQuizAttemptById(id: Long)

    @Query("DELETE FROM quiz_attempts")
    suspend fun clearQuizAttempts()
}
