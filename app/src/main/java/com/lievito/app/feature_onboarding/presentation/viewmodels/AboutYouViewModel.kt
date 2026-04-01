package com.lievito.app.feature_onboarding.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.usecase.ReadPreferenceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.lievito.app.feature_preferences.domain.usecase.UpsertPreferenceUseCase
import kotlinx.coroutines.flow.collectLatest


data class AboutYouUiState(
    val isLoading: Boolean = false,
    val hasStarter: Boolean = false,
    val experience: String = "Intermediate"
)

sealed interface AboutYouAction {
    data class SetHasStarter(val hasStarter: Boolean) : AboutYouAction
    data class SetExperience(val experience: String) : AboutYouAction
}

@HiltViewModel
class AboutYouViewModel @Inject constructor(
    private val readPreferenceUseCase: ReadPreferenceUseCase,
    private val upsertPreferenceUseCase: UpsertPreferenceUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(AboutYouUiState())
    val uiState: StateFlow<AboutYouUiState> = _uiState.asStateFlow()


    init {
        viewModelScope.launch {
            readPreferenceUseCase("has_starter").collectLatest { preference ->
                _uiState.update { it.copy(hasStarter = preference?.value?.toBoolean() ?: false) }
            }
        }
        viewModelScope.launch {
            readPreferenceUseCase("experience").collectLatest { preference ->
                _uiState.update { it.copy(experience = preference?.value ?: "Intermediate") }
            }
        }
    }
    fun onAction(action: AboutYouAction) {
        when (action) {
            is AboutYouAction.SetHasStarter -> {
                _uiState.update { it.copy(hasStarter = action.hasStarter) }
                viewModelScope.launch {
                    upsertPreferenceUseCase(
                        Preference("has_starter", action.hasStarter.toString())
                    ).collectLatest {}
                }
            }

            is AboutYouAction.SetExperience -> {
                _uiState.update { it.copy(experience = action.experience) }
                viewModelScope.launch {
                    upsertPreferenceUseCase(
                        Preference("experience", action.experience)
                    ).collectLatest { }
                }
            }
        }
    }
}