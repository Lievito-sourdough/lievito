package com.lievito.app.feature_onboarding.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.usecase.ReadPreferenceUseCase
import com.lievito.app.feature_preferences.domain.usecase.UpsertPreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PreferencesUiState(
    val isLoading: Boolean = false,
    val visibility: String = "",
    val notifications: String = ""
)

sealed interface PreferencesAction {
    data class SetVisibility(val visibility: String) : PreferencesAction
    data class SetNotifications(val notifications: String) : PreferencesAction
}

@HiltViewModel
class PreferencesViewModel @Inject constructor(
    private val readPreferenceUseCase: ReadPreferenceUseCase,
    private val upsertPreferenceUseCase: UpsertPreferenceUseCase
) : ViewModel(){
    private val _uiState = MutableStateFlow(PreferencesUiState())
    val uiState: StateFlow<PreferencesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            readPreferenceUseCase("profile_visibility").collectLatest { preference ->
                _uiState.update {it.copy(visibility = preference?.value ?: "Friends")}
            }
        }
        viewModelScope.launch {
            readPreferenceUseCase("notifications").collectLatest { preference ->
                _uiState.update { it.copy(notifications = preference?.value ?: "Followers") }
            }
        }
    }

    fun onAction(action: PreferencesAction) {
        when (action) {
            is PreferencesAction.SetVisibility -> {
                _uiState.update {it.copy(visibility = action.visibility)}
                viewModelScope.launch { upsertPreferenceUseCase(
                    Preference("profile_visibility", action.visibility)
                    ).collectLatest { }
                }
            }
            is PreferencesAction.SetNotifications -> {
                _uiState.update {it.copy(notifications = action.notifications)}
                viewModelScope.launch { upsertPreferenceUseCase(
                    Preference("notifications", action.notifications)
                    ).collectLatest { }
                }
            }
        }
    }
}