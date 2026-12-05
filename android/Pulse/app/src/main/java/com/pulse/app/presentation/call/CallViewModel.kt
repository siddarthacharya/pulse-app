
package com.pulse.app.presentation.call

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.app.data.repository.PulseRepository
import com.pulse.app.data.remote.ApiErrorMessages
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CallUiState(
    val callId: String? = null,
    val status: String = "idle",
    val elapsedSeconds: Int = 0,
    val balance: Int? = null,
    val loading: Boolean = false,
    val error: String? = null,
    val endReason: String? = null
)

class CallViewModel(
    private val repository: PulseRepository
) : ViewModel() {

    private val _state = MutableStateFlow(CallUiState())
    val state: StateFlow<CallUiState> = _state.asStateFlow()

    private var heartbeatJob: Job? = null
    private var timerJob: Job? = null

    // Start a new call
    fun startCall(listenerId: String = "listener-asha") {

        // Prevent double taps and multiple active calls
        if (_state.value.loading ||
            _state.value.status == "active"
        ) return

        stopCallTimers()

        viewModelScope.launch {

            // Reset the previous call state
            _state.value = CallUiState(
                status = "connecting",
                loading = true
            )

            runCatching {
                repository.startCall(listenerId)
            }.onSuccess { response ->

                val call = response.call

                _state.value = CallUiState(
                    callId = call.id,
                    status = call.status,
                    elapsedSeconds = call.elapsedSeconds,
                    balance = call.walletBalance,
                    endReason = call.endReason
                )

                if (call.status == "active") {
                    startTimer()
                    startHeartbeats(call.id)
                }

            }.onFailure { error ->

                _state.value = CallUiState(
                    status = "idle",
                    loading = false,
                    error = ApiErrorMessages.from(error, "We could not start the call. Please try again.")
                )
            }
        }
    }

    // Display timer: update every second
    private fun startTimer() {
        timerJob?.cancel()

        timerJob = viewModelScope.launch {

            while (_state.value.status == "active") {

                delay(1000)

                if (_state.value.status == "active") {
                    _state.value = _state.value.copy(
                        elapsedSeconds =
                            _state.value.elapsedSeconds + 1
                    )
                }
            }
        }
    }

    // Backend heartbeat: every 15 seconds
    private fun startHeartbeats(callId: String) {
        heartbeatJob?.cancel()

        heartbeatJob = viewModelScope.launch {

            while (_state.value.status == "active") {

                delay(15_000)

                if (_state.value.status != "active") break

                runCatching {
                    repository.heartbeat(callId)
                }.onSuccess { response ->

                    val call = response.call

                    _state.value = _state.value.copy(
                        status = call.status,
                        elapsedSeconds = call.elapsedSeconds,
                        balance = call.walletBalance,
                        endReason = call.endReason,
                        error = null
                    )

                    // Server ended the call
                    if (call.status != "active") {
                        stopCallTimers()
                        break
                    }

                }.onFailure { error ->

                    _state.value = _state.value.copy(
                        error = error.message
                            ?: "Connection interrupted. We will retry on the next update."
                    )
                }
            }
        }
    }

    // End the current call
    fun endCall() {

        val id = _state.value.callId ?: return

        if (_state.value.loading ||
            _state.value.status != "active"
        ) return

        stopCallTimers()

        viewModelScope.launch {

            _state.value = _state.value.copy(
                loading = true,
                error = null
            )

            runCatching {
                repository.endCall(id)
            }.onSuccess { response ->

                val call = response.call

                _state.value = _state.value.copy(
                    status = call.status,
                    elapsedSeconds = call.elapsedSeconds,
                    balance = call.walletBalance,
                    endReason = call.endReason,
                    loading = false
                )

            }.onFailure { error ->

                _state.value = _state.value.copy(
                    loading = false,
                    error = ApiErrorMessages.from(error, "We could not end the call. Please try again.")
                )
            }
        }
    }

    // Stop timer and heartbeat jobs
    private fun stopCallTimers() {
        timerJob?.cancel()
        heartbeatJob?.cancel()

        timerJob = null
        heartbeatJob = null
    }

    override fun onCleared() {
        stopCallTimers()
        super.onCleared()
    }
}
