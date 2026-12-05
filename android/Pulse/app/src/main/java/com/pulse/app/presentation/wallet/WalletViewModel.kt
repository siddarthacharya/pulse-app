package com.pulse.app.presentation.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulse.app.data.repository.PulseRepository
import com.pulse.app.data.remote.ApiErrorMessages
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WalletUiState(
    val balance: Int? = null,
    val loading: Boolean = false,
    val error: String? = null
)

class WalletViewModel(private val repository: PulseRepository) : ViewModel() {
    private val _state = MutableStateFlow(WalletUiState())
    val state: StateFlow<WalletUiState> = _state.asStateFlow()

    fun resetForLogout() {
        _state.value = WalletUiState()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching { repository.wallet() }
                .onSuccess {
                    _state.value = WalletUiState(balance = it.walletBalance)
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        loading = false,
                        error = ApiErrorMessages.from(it, "We could not load your wallet.")
                    )
                }
        }
    }

    fun topUp(amount: Int = 5) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            runCatching { repository.topUp(amount) }
                .onSuccess {
                    _state.value = WalletUiState(balance = it.walletBalance)
                }
                .onFailure {
                    _state.value = _state.value.copy(
                        loading = false,
                        error = ApiErrorMessages.from(it, "Your top-up could not be completed.")
                    )
                }
        }
    }
}
