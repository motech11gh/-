package com.example.domain

import com.example.data.local.CachedAyahEntity
import com.example.data.model.JuzCatalog
import com.example.data.model.QuizConfig
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizOption
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizQuestionType
import kotlin.random.Random

object QuranQuizGenerator {

    private val allSurahNamesFallback: List<String> by lazy {
        JuzCatalog.all.flatMap { it.surahs }.distinct()
    }

    fun generateQuiz(
        ayahs: List<CachedAyahEntity>,
        config: QuizConfig,
        random: Random = Random.Default,
    ): List<QuizQuestion> {
        if (ayahs.size < 4) return emptyList()

        val sortedAyahs = ayahs.sortedBy { it.globalAyahNumber }
        val bySurah = sortedAyahs.groupBy { it.surahNumber }
        val byJuz = sortedAyahs.groupBy { it.juzNumber }
        val activeTypes = config.enabledTypes.ifEmpty { setOf(QuizQuestionType.NEXT_VERSE) }.toList()
        val targetCount = config.questionCount.coerceIn(1, sortedAyahs.size.coerceAtMost(30))

        // Shuffle candidate indices so multi-Juz tests cover all selected Juz evenly
        val usedGlobalIds = mutableSetOf<Int>()
        val questions = mutableListOf<QuizQuestion>()

        // Round-robin across selected Juz for balanced coverage
        val juzBuckets = byJuz.values.map { it.shuffled(random).toMutableList() }.shuffled(random)
        val candidates = mutableListOf<CachedAyahEntity>()
        var addedAny = true
        while (addedAny) {
            addedAny = false
            for (bucket in juzBuckets) {
                if (bucket.isNotEmpty()) {
                    candidates.add(bucket.removeAt(0))
                    addedAny = true
                }
            }
        }

        // Helper for finding sequential ayah inside the loaded pool
        val byGlobalNumber = sortedAyahs.associateBy { it.globalAyahNumber }

        var attempts = 0
        val maxAttempts = candidates.size * activeTypes.size + 40
        var typeCursor = 0

        while (questions.size < targetCount && attempts < maxAttempts && candidates.isNotEmpty()) {
            val ayah = candidates[attempts % candidates.size]
            attempts++
            if (ayah.globalAyahNumber in usedGlobalIds && usedGlobalIds.size < candidates.size) {
                continue
            }

            val requestedType = activeTypes[typeCursor % activeTypes.size]
            typeCursor++

            val built = when (requestedType) {
                QuizQuestionType.NEXT_VERSE -> buildNextVerseQuestion(
                    index = questions.size,
                    ayah = ayah,
                    nextAyah = byGlobalNumber[ayah.globalAyahNumber + 1],
                    allAyahs = sortedAyahs,
                    bySurah = bySurah,
                    byJuz = byJuz,
                    difficulty = config.difficulty,
                    random = random,
                )
                QuizQuestionType.PREVIOUS_VERSE -> buildPreviousVerseQuestion(
                    index = questions.size,
                    ayah = ayah,
                    prevAyah = byGlobalNumber[ayah.globalAyahNumber - 1],
                    allAyahs = sortedAyahs,
                    bySurah = bySurah,
                    byJuz = byJuz,
                    difficulty = config.difficulty,
                    random = random,
                )
                QuizQuestionType.IDENTIFY_SURAH -> buildIdentifySurahQuestion(
                    index = questions.size,
                    ayah = ayah,
                    allAyahs = sortedAyahs,
                    difficulty = config.difficulty,
                    random = random,
                )
                QuizQuestionType.FILL_BLANK -> buildFillBlankQuestion(
                    index = questions.size,
                    ayah = ayah,
                    allAyahs = sortedAyahs,
                    bySurah = bySurah,
                    byJuz = byJuz,
                    difficulty = config.difficulty,
                    random = random,
                )
                QuizQuestionType.TRANSLATION_MATCH -> buildTranslationMatchQuestion(
                    index = questions.size,
                    ayah = ayah,
                    allAyahs = sortedAyahs,
                    bySurah = bySurah,
                    byJuz = byJuz,
                    difficulty = config.difficulty,
                    random = random,
                )
            }

            if (built != null) {
                usedGlobalIds.add(ayah.globalAyahNumber)
                questions.add(built)
            }
        }

        // If some specialized type couldn't fill the full count, top up with identify-surah / meaning
        val fallbackPool = candidates.filter { it.globalAyahNumber !in usedGlobalIds }
        for (ayah in fallbackPool) {
            if (questions.size >= targetCount) break
            val built = buildIdentifySurahQuestion(
                index = questions.size,
                ayah = ayah,
                allAyahs = sortedAyahs,
                difficulty = config.difficulty,
                random = random,
            ) ?: buildTranslationMatchQuestion(
                index = questions.size,
                ayah = ayah,
                allAyahs = sortedAyahs,
                bySurah = bySurah,
                byJuz = byJuz,
                difficulty = config.difficulty,
                random = random,
            )
            if (built != null) {
                usedGlobalIds.add(ayah.globalAyahNumber)
                questions.add(built)
            }
        }

        return questions
    }

    private fun buildNextVerseQuestion(
        index: Int,
        ayah: CachedAyahEntity,
        nextAyah: CachedAyahEntity?,
        allAyahs: List<CachedAyahEntity>,
        bySurah: Map<Int, List<CachedAyahEntity>>,
        byJuz: Map<Int, List<CachedAyahEntity>>,
        difficulty: QuizDifficulty,
        random: Random,
    ): QuizQuestion? {
        if (nextAyah == null || nextAyah.surahNumber != ayah.surahNumber) return null
        if (ayah.textArabic.length < 12 || nextAyah.textArabic.length < 8) return null

        val distractors = pickDistractorAyahs(
            target = nextAyah,
            excludeIds = setOf(ayah.globalAyahNumber, nextAyah.globalAyahNumber),
            allAyahs = allAyahs,
            bySurah = bySurah,
            byJuz = byJuz,
            difficulty = difficulty,
            count = 3,
            random = random,
        )
        if (distractors.size < 3) return null

        val options = (listOf(nextAyah) + distractors).shuffled(random).map { candidate ->
            QuizOption(
                id = candidate.globalAyahNumber.toString(),
                arabicText = trimForOption(candidate.textArabic),
                englishText = if (difficulty == QuizDifficulty.EASY) {
                    trimEnglishOption(candidate.textEnglish)
                } else {
                    null
                },
            )
        }

        return QuizQuestion(
            index = index,
            type = QuizQuestionType.NEXT_VERSE,
            juzNumber = ayah.juzNumber,
            surahNumber = ayah.surahNumber,
            surahNameEnglish = ayah.surahNameEnglish,
            surahNameArabic = ayah.surahNameArabic,
            numberInSurah = ayah.numberInSurah,
            promptInstruction = "Which ayah comes immediately after this verse?",
            promptArabic = ayah.textArabic,
            promptEnglish = ayah.textEnglish,
            options = options,
            correctOptionId = nextAyah.globalAyahNumber.toString(),
            explanationArabic = nextAyah.textArabic,
            explanationEnglish = nextAyah.textEnglish,
            referenceLabel = "${ayah.surahNameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah} → ${nextAyah.numberInSurah} · Juz ${ayah.juzNumber}",
        )
    }

    private fun buildPreviousVerseQuestion(
        index: Int,
        ayah: CachedAyahEntity,
        prevAyah: CachedAyahEntity?,
        allAyahs: List<CachedAyahEntity>,
        bySurah: Map<Int, List<CachedAyahEntity>>,
        byJuz: Map<Int, List<CachedAyahEntity>>,
        difficulty: QuizDifficulty,
        random: Random,
    ): QuizQuestion? {
        if (prevAyah == null || prevAyah.surahNumber != ayah.surahNumber) return null
        if (ayah.textArabic.length < 12 || prevAyah.textArabic.length < 8) return null

        val distractors = pickDistractorAyahs(
            target = prevAyah,
            excludeIds = setOf(ayah.globalAyahNumber, prevAyah.globalAyahNumber),
            allAyahs = allAyahs,
            bySurah = bySurah,
            byJuz = byJuz,
            difficulty = difficulty,
            count = 3,
            random = random,
        )
        if (distractors.size < 3) return null

        val options = (listOf(prevAyah) + distractors).shuffled(random).map { candidate ->
            QuizOption(
                id = candidate.globalAyahNumber.toString(),
                arabicText = trimForOption(candidate.textArabic),
                englishText = if (difficulty == QuizDifficulty.EASY) {
                    trimEnglishOption(candidate.textEnglish)
                } else {
                    null
                },
            )
        }

        return QuizQuestion(
            index = index,
            type = QuizQuestionType.PREVIOUS_VERSE,
            juzNumber = ayah.juzNumber,
            surahNumber = ayah.surahNumber,
            surahNameEnglish = ayah.surahNameEnglish,
            surahNameArabic = ayah.surahNameArabic,
            numberInSurah = ayah.numberInSurah,
            promptInstruction = "Which ayah comes immediately before this verse?",
            promptArabic = ayah.textArabic,
            promptEnglish = ayah.textEnglish,
            options = options,
            correctOptionId = prevAyah.globalAyahNumber.toString(),
            explanationArabic = prevAyah.textArabic,
            explanationEnglish = prevAyah.textEnglish,
            referenceLabel = "${ayah.surahNameEnglish} ${ayah.surahNumber}:${prevAyah.numberInSurah} → ${ayah.numberInSurah} · Juz ${ayah.juzNumber}",
        )
    }

    private fun buildIdentifySurahQuestion(
        index: Int,
        ayah: CachedAyahEntity,
        allAyahs: List<CachedAyahEntity>,
        difficulty: QuizDifficulty,
        random: Random,
    ): QuizQuestion? {
        if (ayah.textArabic.length < 18) return null

        // Gather distinct Surah names from selected Juz first
        val poolSurahs = allAyahs
            .filter { it.surahNumber != ayah.surahNumber }
            .distinctBy { it.surahNumber }
            .shuffled(random)

        val optionsList = mutableListOf(
            QuizOption(
                id = "surah_${ayah.surahNameEnglish}",
                arabicText = ayah.surahNameArabic,
                englishText = ayah.surahNameEnglish,
                subtitle = if (difficulty == QuizDifficulty.EASY) ayah.surahTranslationEnglish else "Surah ${ayah.surahNumber}",
            ),
        )

        val usedEnglishNames = mutableSetOf(normalizeName(ayah.surahNameEnglish))
        for (s in poolSurahs) {
            if (optionsList.size >= 4) break
            val norm = normalizeName(s.surahNameEnglish)
            if (norm !in usedEnglishNames) {
                usedEnglishNames.add(norm)
                optionsList.add(
                    QuizOption(
                        id = "surah_${s.surahNameEnglish}",
                        arabicText = s.surahNameArabic,
                        englishText = s.surahNameEnglish,
                        subtitle = if (difficulty == QuizDifficulty.EASY) s.surahTranslationEnglish else "Surah ${s.surahNumber}",
                    ),
                )
            }
        }

        // Top up from the full 114-surah catalog for single-surah Juz (e.g., Juz 2, Juz 5)
        if (optionsList.size < 4) {
            val fallbackNames = allSurahNamesFallback.shuffled(random)
            for (name in fallbackNames) {
                if (optionsList.size >= 4) break
                val norm = normalizeName(name)
                if (norm !in usedEnglishNames) {
                    usedEnglishNames.add(norm)
                    optionsList.add(
                        QuizOption(
                            id = "surah_$name",
                            englishText = name,
                            subtitle = "Holy Quran Surah",
                        ),
                    )
                }
            }
        }

        if (optionsList.size < 4) return null

        return QuizQuestion(
            index = index,
            type = QuizQuestionType.IDENTIFY_SURAH,
            juzNumber = ayah.juzNumber,
            surahNumber = ayah.surahNumber,
            surahNameEnglish = ayah.surahNameEnglish,
            surahNameArabic = ayah.surahNameArabic,
            numberInSurah = ayah.numberInSurah,
            promptInstruction = "Which Surah does this ayah belong to?",
            promptArabic = ayah.textArabic,
            promptEnglish = ayah.textEnglish,
            options = optionsList.shuffled(random),
            correctOptionId = "surah_${ayah.surahNameEnglish}",
            explanationArabic = ayah.textArabic,
            explanationEnglish = ayah.textEnglish,
            referenceLabel = "${ayah.surahNameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah} · Juz ${ayah.juzNumber}",
        )
    }

    private fun buildFillBlankQuestion(
        index: Int,
        ayah: CachedAyahEntity,
        allAyahs: List<CachedAyahEntity>,
        bySurah: Map<Int, List<CachedAyahEntity>>,
        byJuz: Map<Int, List<CachedAyahEntity>>,
        difficulty: QuizDifficulty,
        random: Random,
    ): QuizQuestion? {
        val rawWords = ayah.textArabic.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (rawWords.size < 4) return null

        // Pick a meaningful Arabic word (avoid tiny prepositions and ayah-end markers)
        val eligibleIndices = rawWords.indices.filter { idx ->
            val bare = stripDiacritics(rawWords[idx])
            bare.length >= 3 && rawWords[idx].none { it == '۞' || it == '۩' }
        }
        if (eligibleIndices.isEmpty()) return null

        val blankIndex = eligibleIndices.random(random)
        val targetWord = rawWords[blankIndex]
        val targetBare = stripDiacritics(targetWord)

        val promptWords = rawWords.toMutableList()
        promptWords[blankIndex] = "________"
        val promptArabic = promptWords.joinToString(" ")

        // Source distractor words from same surah -> same juz -> all selected ayahs
        val sourceAyahs = when (difficulty) {
            QuizDifficulty.HARD -> (bySurah[ayah.surahNumber].orEmpty().shuffled(random) +
                byJuz[ayah.juzNumber].orEmpty().shuffled(random) +
                allAyahs.shuffled(random))
            QuizDifficulty.MEDIUM -> (byJuz[ayah.juzNumber].orEmpty().shuffled(random) +
                allAyahs.shuffled(random))
            QuizDifficulty.EASY -> allAyahs.filter { it.surahNumber != ayah.surahNumber }.shuffled(random) +
                allAyahs.shuffled(random)
        }

        val usedBare = mutableSetOf(targetBare)
        val distractorWords = mutableListOf<String>()
        for (src in sourceAyahs) {
            if (distractorWords.size >= 3) break
            val words = src.textArabic.split(Regex("\\s+")).filter { it.isNotBlank() }.shuffled(random)
            for (w in words) {
                if (w.any { it == '۞' || it == '۩' }) continue
                val bare = stripDiacritics(w)
                if (bare.length >= 3 && bare !in usedBare && kotlin.math.abs(bare.length - targetBare.length) <= 3) {
                    usedBare.add(bare)
                    distractorWords.add(w)
                    break
                }
            }
        }
        if (distractorWords.size < 3) return null

        val options = (listOf(targetWord) + distractorWords).shuffled(random).map { word ->
            QuizOption(
                id = word,
                arabicText = word,
            )
        }

        return QuizQuestion(
            index = index,
            type = QuizQuestionType.FILL_BLANK,
            juzNumber = ayah.juzNumber,
            surahNumber = ayah.surahNumber,
            surahNameEnglish = ayah.surahNameEnglish,
            surahNameArabic = ayah.surahNameArabic,
            numberInSurah = ayah.numberInSurah,
            promptInstruction = "Complete the missing word in this ayah:",
            promptArabic = promptArabic,
            promptEnglish = ayah.textEnglish,
            options = options,
            correctOptionId = targetWord,
            explanationArabic = ayah.textArabic,
            explanationEnglish = ayah.textEnglish,
            referenceLabel = "${ayah.surahNameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah} · Juz ${ayah.juzNumber}",
        )
    }

    private fun buildTranslationMatchQuestion(
        index: Int,
        ayah: CachedAyahEntity,
        allAyahs: List<CachedAyahEntity>,
        bySurah: Map<Int, List<CachedAyahEntity>>,
        byJuz: Map<Int, List<CachedAyahEntity>>,
        difficulty: QuizDifficulty,
        random: Random,
    ): QuizQuestion? {
        if (ayah.textEnglish.length < 18 || ayah.textArabic.length < 12) return null

        val distractors = pickDistractorAyahs(
            target = ayah,
            excludeIds = setOf(ayah.globalAyahNumber),
            allAyahs = allAyahs,
            bySurah = bySurah,
            byJuz = byJuz,
            difficulty = difficulty,
            count = 3,
            random = random,
            filterDistinctEnglish = true,
        )
        if (distractors.size < 3) return null

        val options = (listOf(ayah) + distractors).shuffled(random).map { candidate ->
            QuizOption(
                id = candidate.globalAyahNumber.toString(),
                englishText = trimEnglishOption(candidate.textEnglish),
            )
        }

        return QuizQuestion(
            index = index,
            type = QuizQuestionType.TRANSLATION_MATCH,
            juzNumber = ayah.juzNumber,
            surahNumber = ayah.surahNumber,
            surahNameEnglish = ayah.surahNameEnglish,
            surahNameArabic = ayah.surahNameArabic,
            numberInSurah = ayah.numberInSurah,
            promptInstruction = "Select the accurate meaning of this ayah:",
            promptArabic = ayah.textArabic,
            promptEnglish = "",
            options = options,
            correctOptionId = ayah.globalAyahNumber.toString(),
            explanationArabic = ayah.textArabic,
            explanationEnglish = ayah.textEnglish,
            referenceLabel = "${ayah.surahNameEnglish} ${ayah.surahNumber}:${ayah.numberInSurah} · Juz ${ayah.juzNumber}",
        )
    }

    private fun pickDistractorAyahs(
        target: CachedAyahEntity,
        excludeIds: Set<Int>,
        allAyahs: List<CachedAyahEntity>,
        bySurah: Map<Int, List<CachedAyahEntity>>,
        byJuz: Map<Int, List<CachedAyahEntity>>,
        difficulty: QuizDifficulty,
        count: Int,
        random: Random,
        filterDistinctEnglish: Boolean = false,
    ): List<CachedAyahEntity> {
        val orderedPools = when (difficulty) {
            QuizDifficulty.HARD -> listOf(
                bySurah[target.surahNumber].orEmpty(),
                byJuz[target.juzNumber].orEmpty(),
                allAyahs,
            )
            QuizDifficulty.MEDIUM -> listOf(
                byJuz[target.juzNumber].orEmpty(),
                allAyahs,
            )
            QuizDifficulty.EASY -> listOf(
                allAyahs.filter { it.surahNumber != target.surahNumber },
                allAyahs,
            )
        }

        val usedIds = excludeIds.toMutableSet()
        val usedTexts = mutableSetOf(stripDiacritics(target.textArabic))
        val usedEnTexts = mutableSetOf(target.textEnglish.lowercase().trim())
        val result = mutableListOf<CachedAyahEntity>()

        for (pool in orderedPools) {
            if (result.size >= count) break
            // Favor similar length so option length doesn't spoil the answer
            val sortedCandidates = pool.shuffled(random).sortedBy {
                kotlin.math.abs(it.textArabic.length - target.textArabic.length)
            }.take(30).shuffled(random)

            for (c in sortedCandidates) {
                if (result.size >= count) break
                if (c.globalAyahNumber in usedIds) continue
                val normAr = stripDiacritics(c.textArabic)
                if (normAr.length < 8 || normAr in usedTexts) continue
                if (filterDistinctEnglish) {
                    val normEn = c.textEnglish.lowercase().trim()
                    if (normEn.length < 12 || normEn in usedEnTexts) continue
                    usedEnTexts.add(normEn)
                }
                usedIds.add(c.globalAyahNumber)
                usedTexts.add(normAr)
                result.add(c)
            }
        }
        return result
    }

    private fun trimForOption(text: String, maxChars: Int = 120): String {
        val trimmed = text.trim()
        if (trimmed.length <= maxChars) return trimmed
        val cut = trimmed.lastIndexOf(' ', startIndex = maxChars)
        return (if (cut > 40) trimmed.substring(0, cut) else trimmed.substring(0, maxChars)) + " …"
    }

    private fun trimEnglishOption(text: String, maxChars: Int = 155): String {
        val trimmed = text.trim()
        if (trimmed.length <= maxChars) return trimmed
        val cut = trimmed.lastIndexOf(' ', startIndex = maxChars)
        return (if (cut > 50) trimmed.substring(0, cut) else trimmed.substring(0, maxChars)) + "…"
    }

    private fun stripDiacritics(input: String): String {
        return input
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
            .replace(Regex("[^\\u0621-\\u064A]"), "")
            .trim()
    }

    private fun normalizeName(input: String): String {
        return input.lowercase().replace(Regex("[^a-z]"), "")
    }
}
