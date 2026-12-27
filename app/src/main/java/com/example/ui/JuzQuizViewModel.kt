package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuranRepository
import com.example.data.local.CachedAyahEntity
import com.example.data.local.QuranDatabase
import com.example.data.local.QuizAttemptEntity
import com.example.data.model.JuzCatalog
import com.example.data.model.JuzInfo
import com.example.data.model.QuizAnswerRecord
import com.example.data.model.QuizConfig
import com.example.data.model.QuizDifficulty
import com.example.data.model.QuizQuestion
import com.example.data.model.QuizQuestionType
import com.example.data.model.QuizResultSummary
import com.example.domain.QuranQuizGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface QuizSessionState {
    data object Idle : QuizSessionState
    data class Loading(val completed: Int, val total: Int) : QuizSessionState
    data class Active(
        val questions: List<QuizQuestion>,
        val currentIndex: Int = 0,
        val selectedOptionId: String? = null,
        val records: List<QuizAnswerRecord> = emptyList(),
        val showTranslationHint: Boolean = false,
        val streak: Int = 0,
        val bestStreak: Int = 0,
        val startedAtMillis: Long = System.currentTimeMillis(),
    ) : QuizSessionState {
        val currentQuestion: QuizQuestion get() = questions[currentIndex]
        val isAnswered: Boolean get() = selectedOptionId != null
        val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
    }

    data class Error(val message: String) : QuizSessionState
}

data class JuzPreviewState(
    val juzInfo: JuzInfo,
    val isLoading: Boolean = false,
    val previewAyahs: List<CachedAyahEntity> = emptyList(),
    val errorMessage: String? = null,
)

class JuzQuizViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QuranDatabase.getInstance(application)
    private val repository = QuranRepository(database.quranDao())

    val cachedJuzNumbers: StateFlow<Set<Int>> = repository.cachedJuzNumbers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet(),
    )

    val quizHistory: StateFlow<List<QuizAttemptEntity>> = repository.quizHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    private val _selectedJuz = MutableStateFlow(setOf(30))
    val selectedJuz: StateFlow<Set<Int>> = _selectedJuz.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _quizConfig = MutableStateFlow(QuizConfig(selectedJuz = setOf(30)))
    val quizConfig: StateFlow<QuizConfig> = _quizConfig.asStateFlow()

    private val _downloadingJuz = MutableStateFlow<Set<Int>>(emptySet())
    val downloadingJuz: StateFlow<Set<Int>> = _downloadingJuz.asStateFlow()

    private val _previewState = MutableStateFlow<JuzPreviewState?>(null)
    val previewState: StateFlow<JuzPreviewState?> = _previewState.asStateFlow()

    private val _quizSession = MutableStateFlow<QuizSessionState>(QuizSessionState.Idle)
    val quizSession: StateFlow<QuizSessionState> = _quizSession.asStateFlow()

    private val _lastResult = MutableStateFlow<QuizResultSummary?>(null)
    val lastResult: StateFlow<QuizResultSummary?> = _lastResult.asStateFlow()

    fun toggleJuz(juzNumber: Int) {
        _selectedJuz.update { current ->
            val updated = if (juzNumber in current) current - juzNumber else current + juzNumber
            _quizConfig.update { it.copy(selectedJuz = updated) }
            updated
        }
    }

    fun applyPreset(juzNumbers: Set<Int>) {
        _selectedJuz.value = juzNumbers
        _quizConfig.update { it.copy(selectedJuz = juzNumbers) }
    }

    fun selectAllJuz() {
        applyPreset((1..30).toSet())
    }

    fun clearSelection() {
        applyPreset(emptySet())
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setQuestionCount(count: Int) {
        _quizConfig.update { it.copy(questionCount = count) }
    }

    fun setDifficulty(difficulty: QuizDifficulty) {
        _quizConfig.update { it.copy(difficulty = difficulty) }
    }

    fun toggleQuestionType(type: QuizQuestionType) {
        _quizConfig.update { cfg ->
            val next = if (type in cfg.enabledTypes) {
                if (cfg.enabledTypes.size > 1) cfg.enabledTypes - type else cfg.enabledTypes
            } else {
                cfg.enabledTypes + type
            }
            cfg.copy(enabledTypes = next)
        }
    }

    fun openJuzPreview(juzNumber: Int) {
        val info = JuzCatalog.byNumber(juzNumber)
        _previewState.value = JuzPreviewState(juzInfo = info, isLoading = true)
        viewModelScope.launch {
            runCatching {
                repository.getPreviewAyahs(juzNumber, fetchIfMissing = true)
            }.onSuccess { ayahs ->
                _previewState.update { current ->
                    if (current?.juzInfo?.number == juzNumber) {
                        current.copy(isLoading = false, previewAyahs = ayahs, errorMessage = null)
                    } else current
                }
            }.onFailure {
                _previewState.update { current ->
                    if (current?.juzInfo?.number == juzNumber) {
                        current.copy(
                            isLoading = false,
                            errorMessage = "Could not load opening verses. Connect to internet and try again.",
                        )
                    } else current
                }
            }
        }
    }

    fun dismissJuzPreview() {
        _previewState.value = null
    }

    fun downloadJuzForOffline(juzNumber: Int) {
        if (juzNumber in _downloadingJuz.value) return
        _downloadingJuz.update { it + juzNumber }
        viewModelScope.launch {
            runCatching {
                repository.downloadAndCacheJuz(juzNumber)
            }.onSuccess { ayahs ->
                _previewState.update { current ->
                    if (current?.juzInfo?.number == juzNumber && current.previewAyahs.isEmpty()) {
                        current.copy(previewAyahs = ayahs.take(3), errorMessage = null)
                    } else current
                }
            }
            _downloadingJuz.update { it - juzNumber }
        }
    }

    fun removeOfflineJuz(juzNumber: Int) {
        viewModelScope.launch {
            repository.removeCachedJuz(juzNumber)
        }
    }

    fun generateAndStartQuiz(onReady: (() -> Unit)? = null) {
        val selection = _selectedJuz.value
        if (selection.isEmpty()) return

        val config = _quizConfig.value.copy(selectedJuz = selection)
        _quizSession.value = QuizSessionState.Loading(completed = 0, total = selection.size)

        viewModelScope.launch {
            runCatching {
                val ayahs = repository.ensureJuzLoaded(selection) { done, total ->
                    _quizSession.value = QuizSessionState.Loading(completed = done, total = total)
                }
                val questions = QuranQuizGenerator.generateQuiz(ayahs, config)
                if (questions.isEmpty()) {
                    throw IllegalStateException("Not enough verses to generate questions for this selection.")
                }
                questions
            }.onSuccess { questions ->
                _quizSession.value = QuizSessionState.Active(
                    questions = questions,
                    currentIndex = 0,
                    showTranslationHint = config.difficulty.showTranslationByDefault,
                    startedAtMillis = System.currentTimeMillis(),
                )
                onReady?.invoke()
            }.onFailure { err ->
                _quizSession.value = QuizSessionState.Error(
                    err.message ?: "Could not load Juz verses. Check your internet connection and retry.",
                )
            }
        }
    }

    fun replayFromHistory(attempt: QuizAttemptEntity, onReady: () -> Unit) {
        val juzSet = attempt.juzNumbersCsv
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..30 }
            .toSet()
        if (juzSet.isEmpty()) return

        val difficulty = runCatching { QuizDifficulty.valueOf(attempt.difficultyName) }
            .getOrDefault(QuizDifficulty.MEDIUM)
        val types = attempt.questionTypesCsv
            .split(",")
            .mapNotNull { raw -> runCatching { QuizQuestionType.valueOf(raw.trim()) }.getOrNull() }
            .toSet()
            .ifEmpty { _quizConfig.value.enabledTypes }

        _selectedJuz.value = juzSet
        _quizConfig.value = QuizConfig(
            selectedJuz = juzSet,
            questionCount = attempt.totalQuestions.coerceIn(5, 20),
            enabledTypes = types,
            difficulty = difficulty,
        )
        onReady()
        generateAndStartQuiz()
    }

    fun selectAnswer(optionId: String) {
        _quizSession.update { state ->
            if (state !is QuizSessionState.Active || state.isAnswered) return@update state
            val q = state.currentQuestion
            val correct = optionId == q.correctOptionId
            val nextStreak = if (correct) state.streak + 1 else 0
            val nextBest = maxOf(state.bestStreak, nextStreak)
            val record = QuizAnswerRecord(
                question = q,
                selectedOptionId = optionId,
                isCorrect = correct,
            )
            state.copy(
                selectedOptionId = optionId,
                records = state.records + record,
                streak = nextStreak,
                bestStreak = nextBest,
            )
        }
    }

    fun toggleTranslationHint() {
        _quizSession.update { state ->
            if (state is QuizSessionState.Active) {
                state.copy(showTranslationHint = !state.showTranslationHint)
            } else state
        }
    }

    fun nextQuestionOrFinish(onFinished: () -> Unit) {
        val current = _quizSession.value as? QuizSessionState.Active ?: return
        if (!current.isAnswered) return

        if (current.isLastQuestion) {
            val now = System.currentTimeMillis()
            val durationSec = ((now - current.startedAtMillis) / 1000L).toInt().coerceAtLeast(1)
            val summary = QuizResultSummary(
                selectedJuz = _quizConfig.value.selectedJuz.sorted(),
                difficulty = _quizConfig.value.difficulty,
                records = current.records,
                durationSeconds = durationSec,
                completedAtMillis = now,
            )
            _lastResult.value = summary
            viewModelScope.launch {
                repository.saveQuizResult(summary)
            }
            onFinished()
        } else {
            _quizSession.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedOptionId = null,
                showTranslationHint = _quizConfig.value.difficulty.showTranslationByDefault,
            )
        }
    }

    fun retakeMissed(onReady: () -> Unit) {
        val missed = _lastResult.value?.records?.filter { !it.isCorrect }?.mapIndexed { idx, rec ->
            rec.question.copy(
                index = idx,
                options = rec.question.options.shuffled(),
            )
        }.orEmpty()
        if (missed.isEmpty()) return

        _quizSession.value = QuizSessionState.Active(
            questions = missed,
            currentIndex = 0,
            showTranslationHint = _quizConfig.value.difficulty.showTranslationByDefault,
            startedAtMillis = System.currentTimeMillis(),
        )
        onReady()
    }

    fun resetQuizSession() {
        _quizSession.value = QuizSessionState.Idle
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }
}
