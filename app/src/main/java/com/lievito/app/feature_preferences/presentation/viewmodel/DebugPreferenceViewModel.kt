package com.lievito.app.feature_preferences.presentation.viewmodel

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
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DebugPreferenceViewModel @Inject constructor(
    private val readPreferenceUseCase: ReadPreferenceUseCase,
    private val upsertPreferenceUseCase: UpsertPreferenceUseCase
) : ViewModel() {

    private val _isDebugEnabled = MutableStateFlow(false)
    val isDebugEnabled: StateFlow<Boolean> = _isDebugEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            readPreferenceUseCase("debug_enabled").collectLatest { preference ->
                _isDebugEnabled.value = preference?.value?.toBoolean() ?: false
            }
        }
    }

    fun toggleDebug(enabled: Boolean) {
        viewModelScope.launch {
            upsertPreferenceUseCase(Preference("debug_enabled", enabled.toString())).collectLatest { 
                // Handle success/failure if needed
            }
        }
    }
}
