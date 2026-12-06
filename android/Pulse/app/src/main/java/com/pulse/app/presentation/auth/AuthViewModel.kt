package com.pulse.app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.app.data.repository.PulseRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import retrofit2.HttpException

data class AuthUiState(
    val phone: String = "",
    val otp: String = "",
    val devOtp: String? = null,
    val otpRequested: Boolean = false,
    val resendCooldownSeconds: Int = 0,
    val loading: Boolean = false,
    val authenticated: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repository: PulseRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private var cooldownJob: Job? = null

    fun resetAfterLogout() {
        cooldownJob?.cancel()
        _state.value = AuthUiState()
    }

    fun updatePhone(value: String) {
        // The +91 prefix is displayed separately in LoginScreen, so store only
        // the 10-digit local mobile number here.
        val digits = value.filter(Char::isDigit)
        // Also handle Android autofill/paste values that already include 91.
        val localNumber = if (digits.length == 12 && digits.startsWith("91")) {
            digits.drop(2)
        } else {
            digits
        }
        _state.value = _state.value.copy(
            phone = localNumber.take(10),
            error = null
        )
    }

    fun updateOtp(value: String) {
        _state.value = _state.value.copy(
            otp = value.filter(Char::isDigit).take(6),
            error = null
        )
    }

    private fun normalizedPhone(input: String): String {
        // Login accepts exactly 10 local digits; add India's country code once.
        val digits = input.filter(Char::isDigit)
        return if (digits.length == 10) "+91$digits" else ""
    }

    fun requestOtp() {
        if (_state.value.loading) return

        val phone = normalizedPhone(_state.value.phone)
        if (phone.isBlank()) {
            _state.value = _state.value.copy(
                error = "Enter a valid 10-digit mobile number."
            )
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching { repository.requestOtp(phone) }
                .onSuccess { response ->
                    _state.value = _state.value.copy(
                        otp = "",
                        loading = false,
                        otpRequested = true,
                        devOtp = response.dev_otp,
                        error = null
                    )
                    startResendCooldown()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        loading = false,
                        error = friendlyError(error, "We couldn't send your verification code.")
                    )
                }
        }
    }

    fun resendOtp() {
        val current = _state.value
        if (!current.otpRequested || current.loading ||
            current.resendCooldownSeconds > 0
        ) return

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)

            runCatching { repository.requestOtp(normalizedPhone(current.phone)) }
                .onSuccess { response ->
                    _state.value = _state.value.copy(
                        otp = "",
                        devOtp = response.dev_otp,
                        loading = false,
                        error = null
                    )
                    startResendCooldown()
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        loading = false,
                        error = friendlyError(error, "We couldn't resend your code. Please try again.")
                    )
                }
        }
    }

    private fun startResendCooldown() {
        cooldownJob?.cancel()
        cooldownJob = viewModelScope.launch {
            for (seconds in 30 downTo 1) {
                _state.value = _state.value.copy(resendCooldownSeconds = seconds)
                delay(1000)
            }
            _state.value = _state.value.copy(resendCooldownSeconds = 0)
        }
    }

    fun verifyOtp() {
        val current = _state.value
        if (!current.otpRequested) {
            _state.value = current.copy(error = "Request a verification code first.")
            return
        }
        if (current.otp.length != 6) {
            _state.value = current.copy(error = "Enter all 6 digits of your verification code.")
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching { repository.verifyOtp(normalizedPhone(current.phone), current.otp) }
                .onSuccess {
                    _state.value = _state.value.copy(
                        loading = false, authenticated = true, error = null
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        loading = false,
                        error = friendlyError(error, "We couldn't verify that code.")
                    )
                }
        }
    }

    private fun friendlyError(error: Throwable, fallback: String): String {
        if (error is IOException) return "Connection problem. Check your internet and try again."
        if (error is HttpException) {
            val body = try {
                error.response()?.errorBody()?.string().orEmpty()
            } catch (_: Exception) { "" }

            val serverMessage = try {
                org.json.JSONObject(body).optString("error").ifBlank {
                    org.json.JSONObject(body).optString("message")
                }
            } catch (_: Exception) { "" }

            val message = serverMessage.lowercase()
            return when {
                message.contains("invalid") && message.contains("phone") ->
                    "Enter a valid phone number."
                message.contains("otp") && (message.contains("expired") || message.contains("expire")) ->
                    "Your code has expired. Request a new one."
                message.contains("otp") && (message.contains("invalid") || message.contains("incorrect")) ->
                    "That code doesn't match. Check it and try again."
                message.contains("otp") && message.contains("not requested") ->
                    "Request a verification code first."
                error.code() == 400 -> "Some details look incorrect. Check them and try again."
                error.code() == 401 -> "Your session has expired. Please sign in again."
                error.code() == 409 -> "A request is already being processed. Please wait and try again."
                error.code() == 429 -> "Too many attempts. Please wait before requesting another code."
                error.code() >= 500 -> "Pulse is temporarily unavailable. Please try again shortly."
                else -> fallback
            }
        }
        return fallback
    }

    override fun onCleared() {
        cooldownJob?.cancel()
        super.onCleared()
    }
}
