package com.example.data.model

enum class QuizQuestionType(
    val label: String,
    val shortLabel: String,
    val description: String,
) {
    NEXT_VERSE(
        label = "Next Verse",
        shortLabel = "Next",
        description = "Continue from the given ayah",
    ),
    PREVIOUS_VERSE(
        label = "Previous Verse",
        shortLabel = "Prev",
        description = "Recall the ayah before it",
    ),
    IDENTIFY_SURAH(
        label = "Identify Surah",
        shortLabel = "Surah",
        description = "Match the verse to its Surah",
    ),
    FILL_BLANK(
        label = "Fill the Word",
        shortLabel = "Blank",
        description = "Complete the missing Arabic word",
    ),
    TRANSLATION_MATCH(
        label = "Verse Meaning",
        shortLabel = "Meaning",
        description = "Choose the Sahih Int'l translation",
    ),
}

enum class QuizDifficulty(
    val label: String,
    val description: String,
    val showTranslationByDefault: Boolean,
) {
    EASY(
        label = "Easy",
        description = "Translation shown & broad distractors",
        showTranslationByDefault = true,
    ),
    MEDIUM(
        label = "Medium",
        description = "Arabic focus, optional hint toggle",
        showTranslationByDefault = false,
    ),
    HARD(
        label = "Hifz",
        description = "Strict same-Surah options when possible",
        showTranslationByDefault = false,
    ),
}

data class QuizConfig(
    val selectedJuz: Set<Int> = setOf(30),
    val questionCount: Int = 10,
    val enabledTypes: Set<QuizQuestionType> = setOf(
        QuizQuestionType.NEXT_VERSE,
        QuizQuestionType.IDENTIFY_SURAH,
        QuizQuestionType.FILL_BLANK,
        QuizQuestionType.TRANSLATION_MATCH,
    ),
    val difficulty: QuizDifficulty = QuizDifficulty.MEDIUM,
)

data class QuizOption(
    val id: String,
    val arabicText: String? = null,
    val englishText: String? = null,
    val subtitle: String? = null,
)

data class QuizQuestion(
    val index: Int,
    val type: QuizQuestionType,
    val juzNumber: Int,
    val surahNumber: Int,
    val surahNameEnglish: String,
    val surahNameArabic: String,
    val numberInSurah: Int,
    val promptInstruction: String,
    val promptArabic: String,
    val promptEnglish: String,
    val options: List<QuizOption>,
    val correctOptionId: String,
    val explanationArabic: String,
    val explanationEnglish: String,
    val referenceLabel: String,
)

data class QuizAnswerRecord(
    val question: QuizQuestion,
    val selectedOptionId: String,
    val isCorrect: Boolean,
)

data class QuizResultSummary(
    val selectedJuz: List<Int>,
    val difficulty: QuizDifficulty,
    val records: List<QuizAnswerRecord>,
    val durationSeconds: Int,
    val completedAtMillis: Long,
) {
    val totalQuestions: Int get() = records.size
    val correctCount: Int get() = records.count { it.isCorrect }
    val percentage: Int
        get() = if (totalQuestions == 0) 0 else ((correctCount * 100f) / totalQuestions).toInt()
}
