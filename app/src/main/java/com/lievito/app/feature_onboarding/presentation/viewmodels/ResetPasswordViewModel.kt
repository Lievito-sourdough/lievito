package com.lievito.app.feature_onboarding.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_onboarding.domain.usecase.ResetPasswordResult
import com.lievito.app.feature_onboarding.domain.usecase.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetPasswordUiState(
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface ResetPasswordUiEffect {
    data object NavigateToHome : ResetPasswordUiEffect
    data class ShowSnackbar(val message: String) : ResetPasswordUiEffect
}

/**
 * Viewmodel for resetting password
 */
@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResetPasswordUiState())
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<ResetPasswordUiEffect>()
    val effects: SharedFlow<ResetPasswordUiEffect> = _effects.asSharedFlow()

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = confirmPassword, error = null)
    }

    fun resetPassword() {
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        if (password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Password is required")
            return
        }

        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(error = "Password must be at least 6 characters")
            return
        }

        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(error = "Passwords do not match")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            resetPasswordUseCase(password).collect { result ->
                when (result) {
                    is ResetPasswordResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }

                    is ResetPasswordResult.Success -> {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        _effects.emit(ResetPasswordUiEffect.NavigateToHome)
                    }

                    is ResetPasswordResult.Error -> {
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
