package com.lievito.app.feature_profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_preferences.domain.model.Preference
import com.lievito.app.feature_preferences.domain.repository.PreferenceRepository
import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.domain.usecase.DeleteAccountUseCase
import com.lievito.app.feature_profile.domain.usecase.GetProfileUseCase
import com.lievito.app.feature_profile.domain.usecase.UpdateProfileUseCase
import com.lievito.app.feature_profile.presentation.contract.NotificationPreference
import com.lievito.app.feature_profile.presentation.contract.SettingsEvent
import com.lievito.app.feature_profile.presentation.contract.SettingsIntent
import com.lievito.app.feature_profile.presentation.contract.SettingsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferenceRepository: PreferenceRepository,
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
    private val profileRemoteDataSource: ProfileRemoteDataSource,
    private val supabaseClient: SupabaseClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _intent = Channel<SettingsIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private val PREF_KEY_NOTIFICATIONS = "social_notifications"

    init {
        loadSettings()
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.OnNotificationPreferenceChange -> updateNotificationPreference(event.preference)
            is SettingsEvent.OnPrivateProfileToggle -> updateVisibility(event.isPrivate)
            is SettingsEvent.OnDeleteAccountClick -> _uiState.update { it.copy(showDeleteConfirmation = true) }
            is SettingsEvent.OnConfirmDeleteAccount -> deleteAccount()
            is SettingsEvent.OnDismissDeleteDialog -> _uiState.update { it.copy(showDeleteConfirmation = false) }
            is SettingsEvent.OnLogoutClick -> logout()
            is SettingsEvent.OnBackClick -> viewModelScope.launch { _intent.send(SettingsIntent.NavigateBack) }
        }
    }

    private fun loadSettings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // Load notification pref
                val userId = profileRemoteDataSource.getCurrentUserId() ?: return@launch
                val profile = getProfileUseCase(userId)
                
                // Map from Domain to Settings preference
                val notificationPref = when(profile.notificationPreference) {
                    com.lievito.app.feature_profile.domain.model.NotificationPreference.ALL -> NotificationPreference.ALL
                    com.lievito.app.feature_profile.domain.model.NotificationPreference.FOLLOWER -> NotificationPreference.FRIENDS
                    com.lievito.app.feature_profile.domain.model.NotificationPreference.NONE -> NotificationPreference.NONE
                }

                _uiState.update {
                    it.copy(
                        notificationPreference = notificationPref,
                        isPrivateProfile = profile.isPrivate,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun updateNotificationPreference(preference: NotificationPreference) {
        viewModelScope.launch {
            try {
                val userId = profileRemoteDataSource.getCurrentUserId() ?: return@launch
                val profile = getProfileUseCase(userId)
                
                // Map from Settings NotificationPreference to Domain NotificationPreference
                val domainPreference = when(preference) {
                    NotificationPreference.ALL -> com.lievito.app.feature_profile.domain.model.NotificationPreference.ALL
                    NotificationPreference.FRIENDS -> com.lievito.app.feature_profile.domain.model.NotificationPreference.FOLLOWER
                    NotificationPreference.NONE -> com.lievito.app.feature_profile.domain.model.NotificationPreference.NONE
                }

                updateProfileUseCase(
                    displayName = profile.displayName,
                    bio = profile.bio,
                    isPrivate = profile.isPrivate,
                    profilePictureUrl = profile.profilePicture,
                    notificationPreference = domainPreference
                )
                
                // Also update local preference if needed by other parts of the app
                preferenceRepository.upsertPreference(Preference(PREF_KEY_NOTIFICATIONS, preference.name)).collect {}
                
                _uiState.update { state -> state.copy(notificationPreference = preference) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun updateVisibility(isPrivate: Boolean) {
        viewModelScope.launch {
            try {
                val userId = profileRemoteDataSource.getCurrentUserId() ?: return@launch
                val profile = getProfileUseCase(userId)
                updateProfileUseCase(
                    displayName = profile.displayName,
                    bio = profile.bio,
                    isPrivate = isPrivate,
                    profilePictureUrl = profile.profilePicture,
                    notificationPreference = profile.notificationPreference
                )
                _uiState.update { it.copy(isPrivateProfile = isPrivate) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    private fun deleteAccount() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showDeleteConfirmation = false) }
            try {
                deleteAccountUseCase()
                _intent.send(SettingsIntent.NavigateToLogin)
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            supabaseClient.auth.signOut()
            _intent.send(SettingsIntent.NavigateToLogin)
        }
    }
}
