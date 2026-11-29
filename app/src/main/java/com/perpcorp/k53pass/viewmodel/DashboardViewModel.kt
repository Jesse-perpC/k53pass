package com.perpcorp.k53pass.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.perpcorp.k53pass.data.K53SignBank
import com.perpcorp.k53pass.data.ProgressSyncRepository
import com.perpcorp.k53pass.model.BookingStatus
import com.perpcorp.k53pass.model.DrivingBooking
import com.perpcorp.k53pass.model.MasteryStatus
import com.perpcorp.k53pass.model.RoadSign
import com.perpcorp.k53pass.model.SignMastery
import com.perpcorp.k53pass.model.TestAttempt
import com.perpcorp.k53pass.model.UiState
import com.perpcorp.k53pass.model.UserProfile
import com.perpcorp.k53pass.model.VehicleCode
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardSummary(
    val profile: UserProfile?,
    val selectedCode: VehicleCode,
    val attempts: List<TestAttempt>,
    val masteryMap: Map<String, SignMastery>,
    val bookings: List<DrivingBooking>,
    val examsPassedCount: Int,
    val totalTestsCount: Int,
    val rulesAccuracyPct: Int?,
    val signsAccuracyPct: Int?,
    val controlsAccuracyPct: Int?,
    val weakestSectionName: String?,
    val masteredSignsCount: Int,
    val totalSignsCount: Int
)

class DashboardViewModel(
    private val repository: ProgressSyncRepository,
    private val currentUserId: String?,
    initialDisplayName: String
) : ViewModel() {

    private val _transientMessage = MutableStateFlow<String?>(null)
    val transientMessage: StateFlow<String?> = _transientMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
        }
    }

    val dashboardState: StateFlow<UiState<DashboardSummary>> = combine(
        repository.observeProfile(currentUserId),
        repository.observeTestAttempts(currentUserId),
        repository.observeSignMastery(currentUserId),
        repository.observeBookings(currentUserId)
    ) { profile, attempts, masteryMap, bookings ->
        val selectedCode = profile?.vehicleCodeEnum() ?: VehicleCode.CODE_2
        val codeAttempts = attempts.filter { it.vehicleCodeEnum() == selectedCode }
        val statsSource = if (codeAttempts.isNotEmpty()) codeAttempts else attempts

        val rulesPct = computeAccuracyPct(
            statsSource.sumOf { it.rulesCorrect },
            statsSource.sumOf { it.rulesTotal }
        )
        val signsPct = computeAccuracyPct(
            statsSource.sumOf { it.signsCorrect },
            statsSource.sumOf { it.signsTotal }
        )
        val controlsPct = computeAccuracyPct(
            statsSource.sumOf { it.controlsCorrect },
            statsSource.sumOf { it.controlsTotal }
        )

        val weakest = listOfNotNull(
            rulesPct?.let { "Rules of the Road" to it },
            signsPct?.let { "Road Signs & Markings" to it },
            controlsPct?.let { "Vehicle Controls" to it }
        ).minByOrNull { it.second }?.takeIf { it.second < 80 }?.first

        val masteredCount = masteryMap.values.count { it.statusEnum() == MasteryStatus.MASTERED }

        UiState.Success(
            DashboardSummary(
                profile = profile,
                selectedCode = selectedCode,
                attempts = attempts,
                masteryMap = masteryMap,
                bookings = bookings,
                examsPassedCount = attempts.count { it.passed },
                totalTestsCount = attempts.size,
                rulesAccuracyPct = rulesPct,
                signsAccuracyPct = signsPct,
                controlsAccuracyPct = controlsPct,
                weakestSectionName = weakest,
                masteredSignsCount = masteredCount,
                totalSignsCount = K53SignBank.allSigns.size
            )
        ) as UiState<DashboardSummary>
    }.catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observing dashboard state", rootError)
        emit(UiState.Error(rootError.message ?: "Unable to sync K53 progress right now."))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = UiState.Loading
    )

    fun selectVehicleCode(code: VehicleCode) {
        viewModelScope.launch {
            val result = repository.updateSelectedCode(currentUserId, code)
            if (result.isFailure) {
                _transientMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: "Could not save vehicle code preference."
            }
        }
    }

    fun recordSignReview(sign: RoadSign, mastered: Boolean) {
        viewModelScope.launch {
            val result = repository.recordSignReview(currentUserId, sign, mastered)
            if (result.isFailure) {
                _transientMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: "Could not sync flashcard mastery."
            }
        }
    }

    fun deleteTestAttempt(attemptId: String) {
        viewModelScope.launch {
            val result = repository.deleteTestAttempt(currentUserId, attemptId)
            if (result.isFailure) {
                _transientMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: "Could not delete attempt."
            }
        }
    }

    fun createBooking(booking: DrivingBooking, onSaved: (DrivingBooking) -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.createBooking(currentUserId, booking)
            result.fold(
                onSuccess = { outcome ->
                    _transientMessage.value = if (outcome.savedToCloud) {
                        "Booking saved & synced! Send details to Kasi Driving School to confirm your slot."
                    } else {
                        "Booking saved on device! Use 'Send via Facebook' or 'Share' to send it to Kasi Driving School."
                    }
                    onSaved(booking.copy(id = outcome.id, status = BookingStatus.REQUESTED.wireValue))
                },
                onFailure = { error ->
                    _transientMessage.value = error.localizedMessage ?: "Could not save booking."
                }
            )
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            val result = repository.cancelBooking(currentUserId, bookingId)
            if (result.isSuccess) {
                _transientMessage.value = "Booking marked as cancelled."
            } else {
                _transientMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: "Could not cancel booking."
            }
        }
    }

    fun deleteBooking(bookingId: String) {
        viewModelScope.launch {
            val result = repository.deleteBooking(currentUserId, bookingId)
            if (result.isFailure) {
                _transientMessage.value = result.exceptionOrNull()?.localizedMessage
                    ?: "Could not remove booking."
            }
        }
    }

    fun clearMessage() {
        _transientMessage.value = null
    }

    private fun computeAccuracyPct(correct: Int, total: Int): Int? {
        if (total <= 0) return null
        return ((correct * 100.0) / total).toInt().coerceIn(0, 100)
    }

    private companion object {
        const val TAG = "DashboardVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
