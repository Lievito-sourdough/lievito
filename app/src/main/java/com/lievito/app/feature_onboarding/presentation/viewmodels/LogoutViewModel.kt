package com.lievito.app.feature_onboarding.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_onboarding.domain.model.AuthResult
import com.lievito.app.feature_onboarding.domain.usecase.LoginUseCase
import com.lievito.app.feature_onboarding.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LogoutUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
)

sealed interface LogoutUiEffect {
    data object NavigateToWelcome : LogoutUiEffect

    // TODO: snackbar
    data class ShowSnackbar(val message: String) : LogoutUiEffect
}

/**
 * Viewmodel for logout
 */
@HiltViewModel
class LogoutViewModel @Inject constructor(
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LogoutUiState())
    val uiState: StateFlow<LogoutUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<LogoutUiEffect>()
    val effects: SharedFlow<LogoutUiEffect> = _effects.asSharedFlow()

    fun logout() {
        viewModelScope.launch {
            logoutUseCase().collect { result ->
                when (result) {
                    is AuthResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }

                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        _effects.emit(LogoutUiEffect.NavigateToWelcome)
                    }

                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }

                    else -> {}
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}