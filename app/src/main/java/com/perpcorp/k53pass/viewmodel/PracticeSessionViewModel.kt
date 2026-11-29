package com.perpcorp.k53pass.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perpcorp.k53pass.data.K53QuestionBank
import com.perpcorp.k53pass.data.ProgressSyncRepository
import com.perpcorp.k53pass.model.K53Question
import com.perpcorp.k53pass.model.K53Section
import com.perpcorp.k53pass.model.PracticeMode
import com.perpcorp.k53pass.model.TestAttempt
import com.perpcorp.k53pass.model.VehicleCode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.ceil

data class SectionBreakdown(
    val section: K53Section,
    val correct: Int,
    val total: Int,
    val requiredPassMark: Int,
    val passed: Boolean
) {
    val mistakes: Int get() = (total - correct).coerceAtLeast(0)
    val allowedMistakes: Int get() = (total - requiredPassMark).coerceAtLeast(0)
}

data class PracticeResultSummary(
    val mode: PracticeMode,
    val vehicleCode: VehicleCode,
    val sectionFilter: K53Section?,
    val questions: List<K53Question>,
    val selectedAnswers: Map<String, Int>,
    val sectionBreakdowns: List<SectionBreakdown>,
    val totalCorrect: Int,
    val totalQuestions: Int,
    val overallPassed: Boolean,
    val durationSeconds: Int,
    val isSignedIn: Boolean = false,
    val isSaving: Boolean = false,
    val savedToCloud: Boolean = false,
    val savedLocally: Boolean = false,
    val saveError: String? = null
)

data class PracticeSessionUiState(
    val active: Boolean = false,
    val mode: PracticeMode = PracticeMode.QUICK_QUIZ,
    val vehicleCode: VehicleCode = VehicleCode.CODE_2,
    val sectionFilter: K53Section? = null,
    val questions: List<K53Question> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val revealedQuestions: Set<String> = emptySet(),
    val flaggedQuestionIds: Set<String> = emptySet(),
    val remainingSeconds: Int = 3600,
    val elapsedSeconds: Int = 0,
    val resultSummary: PracticeResultSummary? = null
) {
    val currentQuestion: K53Question? get() = questions.getOrNull(currentIndex)
    val answeredCount: Int get() = selectedAnswers.size
}

class PracticeSessionViewModel(
    private val repository: ProgressSyncRepository,
    private val currentUserId: String?
) : ViewModel() {

    private val _uiState = MutableStateFlow(PracticeSessionUiState())
    val uiState: StateFlow<PracticeSessionUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    fun startMockExam(code: VehicleCode) {
        val questions = K53QuestionBank.generateMockExam(code)
        startSession(
            mode = PracticeMode.MOCK_EXAM_68,
            code = code,
            sectionFilter = null,
            questions = questions,
            initialRemainingSeconds = 60 * 60
        )
    }

    fun startQuickQuiz(code: VehicleCode, section: K53Section) {
        val questions = K53QuestionBank.generateQuickQuiz(code, section)
        startSession(
            mode = PracticeMode.QUICK_QUIZ,
            code = code,
            sectionFilter = section,
            questions = questions,
            initialRemainingSeconds = 0
        )
    }

    private fun startSession(
        mode: PracticeMode,
        code: VehicleCode,
        sectionFilter: K53Section?,
        questions: List<K53Question>,
        initialRemainingSeconds: Int
    ) {
        timerJob?.cancel()
        _uiState.value = PracticeSessionUiState(
            active = true,
            mode = mode,
            vehicleCode = code,
            sectionFilter = sectionFilter,
            questions = questions,
            currentIndex = 0,
            selectedAnswers = emptyMap(),
            revealedQuestions = emptySet(),
            flaggedQuestionIds = emptySet(),
            remainingSeconds = initialRemainingSeconds,
            elapsedSeconds = 0,
            resultSummary = null
        )
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val snapshot = _uiState.value
                if (!snapshot.active || snapshot.resultSummary != null) break
                val nextElapsed = snapshot.elapsedSeconds + 1
                if (snapshot.mode == PracticeMode.MOCK_EXAM_68) {
                    val nextRemaining = (snapshot.remainingSeconds - 1).coerceAtLeast(0)
                    _uiState.update {
                        it.copy(
                            elapsedSeconds = nextElapsed,
                            remainingSeconds = nextRemaining
                        )
                    }
                    if (nextRemaining == 0) {
                        submitSession()
                        break
                    }
                } else {
                    _uiState.update { it.copy(elapsedSeconds = nextElapsed) }
                }
            }
        }
    }

    fun selectAnswer(questionId: String, optionIndex: Int) {
        _uiState.update { state ->
            // In Quick Quiz mode, once revealed, lock the answer so instant feedback stays accurate
            if (state.mode == PracticeMode.QUICK_QUIZ && questionId in state.revealedQuestions) {
                return@update state
            }
            val updatedAnswers = state.selectedAnswers.toMutableMap().apply {
                put(questionId, optionIndex)
            }
            val updatedRevealed = if (state.mode == PracticeMode.QUICK_QUIZ) {
                state.revealedQuestions + questionId
            } else {
                state.revealedQuestions
            }
            state.copy(
                selectedAnswers = updatedAnswers,
                revealedQuestions = updatedRevealed
            )
        }
    }

    fun toggleFlag(questionId: String) {
        _uiState.update { state ->
            val updated = if (questionId in state.flaggedQuestionIds) {
                state.flaggedQuestionIds - questionId
            } else {
                state.flaggedQuestionIds + questionId
            }
            state.copy(flaggedQuestionIds = updated)
        }
    }

    fun jumpToQuestion(index: Int) {
        _uiState.update { state ->
            if (index in state.questions.indices) state.copy(currentIndex = index) else state
        }
    }

    fun nextQuestion() {
        _uiState.update { state ->
            if (state.currentIndex < state.questions.lastIndex) {
                state.copy(currentIndex = state.currentIndex + 1)
            } else {
                state
            }
        }
    }

    fun previousQuestion() {
        _uiState.update { state ->
            if (state.currentIndex > 0) {
                state.copy(currentIndex = state.currentIndex - 1)
            } else {
                state
            }
        }
    }

    fun submitSession() {
        timerJob?.cancel()
        val state = _uiState.value
        if (state.questions.isEmpty() || state.resultSummary != null) return

        val breakdowns = K53Section.entries.mapNotNull { section ->
            val sectionQuestions = state.questions.filter { it.section == section }
            if (sectionQuestions.isEmpty()) {
                null
            } else {
                val correctCount = sectionQuestions.count { q ->
                    state.selectedAnswers[q.id] == q.correctIndex
                }
                val passMark = if (state.mode == PracticeMode.MOCK_EXAM_68) {
                    section.examPassMark
                } else {
                    ceil(sectionQuestions.size * 0.75).toInt()
                }
                SectionBreakdown(
                    section = section,
                    correct = correctCount,
                    total = sectionQuestions.size,
                    requiredPassMark = passMark,
                    passed = correctCount >= passMark
                )
            }
        }

        val totalCorrect = breakdowns.sumOf { it.correct }
        val totalQuestions = breakdowns.sumOf { it.total }
        val overallPassed = breakdowns.isNotEmpty() && breakdowns.all { it.passed }

        val rulesBreakdown = breakdowns.firstOrNull { it.section == K53Section.RULES }
        val signsBreakdown = breakdowns.firstOrNull { it.section == K53Section.SIGNS }
        val controlsBreakdown = breakdowns.firstOrNull { it.section == K53Section.CONTROLS }

        val initialSummary = PracticeResultSummary(
            mode = state.mode,
            vehicleCode = state.vehicleCode,
            sectionFilter = state.sectionFilter,
            questions = state.questions,
            selectedAnswers = state.selectedAnswers,
            sectionBreakdowns = breakdowns,
            totalCorrect = totalCorrect,
            totalQuestions = totalQuestions,
            overallPassed = overallPassed,
            durationSeconds = state.elapsedSeconds,
            isSignedIn = !currentUserId.isNullOrBlank(),
            isSaving = true
        )
        _uiState.update { it.copy(resultSummary = initialSummary) }

        val attempt = TestAttempt(
            userId = currentUserId.orEmpty(),
            vehicleCode = state.vehicleCode.wireValue,
            mode = state.mode.wireValue,
            sectionFilter = state.sectionFilter?.wireValue ?: "ALL",
            rulesCorrect = rulesBreakdown?.correct ?: 0,
            rulesTotal = rulesBreakdown?.total ?: 0,
            signsCorrect = signsBreakdown?.correct ?: 0,
            signsTotal = signsBreakdown?.total ?: 0,
            controlsCorrect = controlsBreakdown?.correct ?: 0,
            controlsTotal = controlsBreakdown?.total ?: 0,
            totalCorrect = totalCorrect,
            totalQuestions = totalQuestions,
            passed = overallPassed,
            durationSeconds = state.elapsedSeconds.coerceIn(0, 7200)
        )

        viewModelScope.launch {
            val result = repository.saveTestAttempt(currentUserId, attempt)
            val outcome = result.getOrNull()
            _uiState.update { latest ->
                val currentSummary = latest.resultSummary ?: return@update latest
                latest.copy(
                    resultSummary = currentSummary.copy(
                        isSaving = false,
                        savedToCloud = outcome?.savedToCloud == true,
                        savedLocally = result.isSuccess && outcome?.savedToCloud != true,
                        saveError = result.exceptionOrNull()?.localizedMessage
                    )
                )
            }
        }
    }

    fun exitSession() {
        timerJob?.cancel()
        _uiState.value = PracticeSessionUiState()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
