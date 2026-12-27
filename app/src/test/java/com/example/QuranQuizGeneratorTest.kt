package com.example

import com.example.data.local.CachedAyahEntity
import com.example.data.model.QuizConfig
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizQuestionType
import com.example.domain.QuranQuizGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuranQuizGeneratorTest {

    private fun sampleSingleSurahJuz(): List<CachedAyahEntity> {
        val arabicSamples = listOf(
            "ذَٰلِكَ ٱلْكِتَٰبُ لَا رَيْبَ فِيهِ هُدًى لِّلْمُتَّقِينَ",
            "ٱلَّذِينَ يُؤْمِنُونَ بِٱلْغَيْبِ وَيُقِيمُونَ ٱلصَّلَوٰةَ وَمِمَّا رَزَقْنَٰهُمْ يُنفِقُونَ",
            "وَٱلَّذِينَ يُؤْمِنُونَ بِمَآ أُنزِلَ إِلَيْكَ وَمَآ أُنزِلَ مِن قَبْلِكَ وَبِٱلْءَاخِرَةِ هُمْ يُوقِنُونَ",
            "أُو۟لَٰٓئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ وَأُو۟لَٰٓئِكَ هُمُ ٱلْمُفْلِحُونَ",
            "إِنَّ ٱلَّذِينَ كَفَرُوا۟ سَوَآءٌ عَلَيْهِمْ ءَأَنذَرْتَهُمْ أَمْ لَمْ تُنذِرْهُمْ لَا يُؤْمِنُونَ",
            "خَتَمَ ٱللَّهُ عَلَىٰ قُلُوبِهِمْ وَعَلَىٰ سَمْعِهِمْ وَعَلَىٰٓ أَبْصَٰرِهِمْ غِشَٰوَةٌ وَلَهُمْ عَذَابٌ عَظِيمٌ",
            "وَمِنَ ٱلنَّاسِ مَن يَقُولُ ءَامَنَّا بِٱللَّهِ وَبِٱلْيَوْمِ ٱلْءَاخِرِ وَمَا هُم بِمُؤْمِنِينَ",
            "يُخَٰدِعُونَ ٱللَّهَ وَٱلَّذِينَ ءَامَنُوا۟ وَمَا يَخْدَعُونَ إِلَّآ أَنفُسَهُمْ وَمَا يَشْعُرُونَ",
        )
        val englishSamples = listOf(
            "This is the Book about which there is no doubt, a guidance for those conscious of Allah.",
            "Who believe in the unseen, establish prayer, and spend out of what We have provided for them.",
            "And who believe in what has been revealed to you and what was revealed before you, and of the Hereafter they are certain.",
            "Those are upon right guidance from their Lord, and it is those who are the successful.",
            "Indeed, those who disbelieve - it is all the same for them whether you warn them or do not warn them.",
            "Allah has set a seal upon their hearts and upon their hearing, and over their vision is a veil.",
            "And of the people are some who say, We believe in Allah and the Last Day, but they are not believers.",
            "They think to deceive Allah and those who believe, but they deceive not except themselves.",
        )
        return arabicSamples.indices.map { i ->
            CachedAyahEntity(
                globalAyahNumber = 8 + i,
                juzNumber = 1,
                surahNumber = 2,
                surahNameArabic = "سُورَةُ البَقَرَةِ",
                surahNameEnglish = "Al-Baqarah",
                surahTranslationEnglish = "The Cow",
                numberInSurah = 2 + i,
                textArabic = arabicSamples[i],
                textEnglish = englishSamples[i],
                page = 2,
            )
        }
    }

    @Test
    fun generatesAllQuestionTypesEvenForSingleSurahJuz() {
        val ayahs = sampleSingleSurahJuz()
        val config = QuizConfig(
            selectedJuz = setOf(1),
            questionCount = 5,
            enabledTypes = QuizQuestionType.entries.toSet(),
            difficulty = QuizDifficulty.HARD,
        )
        val questions = QuranQuizGenerator.generateQuiz(ayahs, config, Random(42))

        assertEquals(5, questions.size)
        questions.forEach { q ->
            assertEquals("Expected 4 unique options for ${q.type}", 4, q.options.map { it.id }.distinct().size)
            assertTrue(
                "Correct option must exist in options list for ${q.type}",
                q.options.any { it.id == q.correctOptionId },
            )
        }
    }
}
