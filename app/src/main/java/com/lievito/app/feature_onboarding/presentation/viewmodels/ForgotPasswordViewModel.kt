package com.lievito.app.feature_onboarding.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_onboarding.domain.usecase.ForgotPasswordResult
import com.lievito.app.feature_onboarding.domain.usecase.ForgotPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEmailSent: Boolean = false
)

sealed interface ForgotPasswordUiEffect {
    data object NavigateBack : ForgotPasswordUiEffect
    data class ShowSnackbar(val message: String) : ForgotPasswordUiEffect
}

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val forgotPasswordUseCase: ForgotPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ForgotPasswordUiEffect>()
    val effects: SharedFlow<ForgotPasswordUiEffect> = _effects.asSharedFlow()

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun sendResetEmail() {
        val email = _uiState.value.email

        if (email.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email is required")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            forgotPasswordUseCase(email).collect { result ->
                when (result) {
                    is ForgotPasswordResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }

                    is ForgotPasswordResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isEmailSent = true
                        )
                    }

                    is ForgotPasswordResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }
}
