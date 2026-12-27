package com.example.data

import com.example.data.local.CachedAyahEntity
import com.example.data.local.CachedJuzMetaEntity
import com.example.data.local.QuranDao
import com.example.data.local.QuizAttemptEntity
import com.example.data.model.QuizResultSummary
import com.example.data.remote.AlQuranCloudApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class QuranRepository(
    private val dao: QuranDao,
    private val api: AlQuranCloudApi = AlQuranCloudApi.create(),
) {
    val cachedJuzNumbers: Flow<Set<Int>> = dao.observeCachedJuzNumbers().map { it.toSet() }
    val quizHistory: Flow<List<QuizAttemptEntity>> = dao.observeQuizAttempts()

    suspend fun ensureJuzLoaded(
        juzNumbers: Collection<Int>,
        onProgress: ((completed: Int, total: Int) -> Unit)? = null,
    ): List<CachedAyahEntity> = withContext(Dispatchers.IO) {
        val uniqueSorted = juzNumbers.filter { it in 1..30 }.distinct().sorted()
        if (uniqueSorted.isEmpty()) return@withContext emptyList()

        val missing = uniqueSorted.filter { dao.countAyahsForJuz(it) == 0 }
        var completed = uniqueSorted.size - missing.size
        onProgress?.invoke(completed, uniqueSorted.size)

        if (missing.isNotEmpty()) {
            // Download in small parallel batches of 3 to avoid overwhelming the public API
            missing.chunked(3).forEach { batch ->
                coroutineScope {
                    batch.map { juzNum ->
                        async {
                            downloadAndCacheJuz(juzNum)
                        }
                    }.awaitAll()
                }
                completed += batch.size
                onProgress?.invoke(completed, uniqueSorted.size)
            }
        }

        dao.getAyahsForJuzList(uniqueSorted)
    }

    suspend fun downloadAndCacheJuz(juzNumber: Int): List<CachedAyahEntity> =
        withContext(Dispatchers.IO) {
            val (arabicResp, englishResp) = coroutineScope {
                val arabicDeferred = async {
                    api.getJuz(juzNumber, AlQuranCloudApi.EDITION_UTHMANI)
                }
                val englishDeferred = async {
                    api.getJuz(juzNumber, AlQuranCloudApi.EDITION_ENGLISH)
                }
                arabicDeferred.await() to englishDeferred.await()
            }

            val englishMap = englishResp.data.ayahs.associateBy { it.number }
            val merged = arabicResp.data.ayahs.map { dto ->
                val enText = englishMap[dto.number]?.text.orEmpty()
                CachedAyahEntity(
                    globalAyahNumber = dto.number,
                    juzNumber = juzNumber,
                    surahNumber = dto.surah.number,
                    surahNameArabic = dto.surah.name,
                    surahNameEnglish = dto.surah.englishName,
                    surahTranslationEnglish = dto.surah.englishNameTranslation,
                    numberInSurah = dto.numberInSurah,
                    textArabic = cleanBismillahPrefix(dto.text, dto.surah.number, dto.numberInSurah),
                    textEnglish = enText.trim(),
                    page = dto.page,
                )
            }

            if (merged.isNotEmpty()) {
                dao.insertAyahs(merged)
                dao.insertJuzMeta(
                    CachedJuzMetaEntity(
                        juzNumber = juzNumber,
                        ayahCount = merged.size,
                        downloadedAtMillis = System.currentTimeMillis(),
                    ),
                )
            }
            merged
        }

    suspend fun getPreviewAyahs(juzNumber: Int, fetchIfMissing: Boolean = true): List<CachedAyahEntity> =
        withContext(Dispatchers.IO) {
            val local = dao.getPreviewAyahsForJuz(juzNumber, limit = 3)
            if (local.isNotEmpty() || !fetchIfMissing) return@withContext local
            downloadAndCacheJuz(juzNumber).take(3)
        }

    suspend fun removeCachedJuz(juzNumber: Int) = withContext(Dispatchers.IO) {
        dao.deleteAyahsForJuz(juzNumber)
        dao.deleteJuzMeta(juzNumber)
    }

    suspend fun saveQuizResult(summary: QuizResultSummary) = withContext(Dispatchers.IO) {
        val typesCsv = summary.records
            .map { it.question.type.name }
            .distinct()
            .joinToString(",")
        dao.insertQuizAttempt(
            QuizAttemptEntity(
                juzNumbersCsv = summary.selectedJuz.sorted().joinToString(","),
                difficultyName = summary.difficulty.name,
                questionTypesCsv = typesCsv,
                totalQuestions = summary.totalQuestions,
                correctCount = summary.correctCount,
                percentage = summary.percentage,
                durationSeconds = summary.durationSeconds,
                completedAtMillis = summary.completedAtMillis,
            ),
        )
    }

    suspend fun deleteHistoryItem(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteQuizAttemptById(id)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        dao.clearQuizAttempts()
    }

    /**
     * Al-Quran Cloud prepends Bismillah to ayah 1 of surahs (except Al-Fatihah & At-Tawbah)
     * in some editions. Stripping the duplicate opening prefix keeps ayah 1 crisp for quizzes.
     */
    private fun cleanBismillahPrefix(text: String, surahNumber: Int, numberInSurah: Int): String {
        val trimmed = text.trim()
        if (surahNumber == 1 || surahNumber == 9 || numberInSurah != 1) return trimmed
        val prefixes = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ",
            "﻿بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
        )
        for (prefix in prefixes) {
            if (trimmed.startsWith(prefix)) {
                return trimmed.removePrefix(prefix).trim()
            }
        }
        return trimmed
    }
}
