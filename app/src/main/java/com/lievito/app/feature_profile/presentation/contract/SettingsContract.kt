package com.lievito.app.feature_profile.presentation.contract

enum class NotificationPreference {
    ALL, FRIENDS, NONE
}

data class SettingsUiState(
    val notificationPreference: NotificationPreference = NotificationPreference.ALL,
    val isPrivateProfile: Boolean = false,
    val isLoading: Boolean = false,
    val showDeleteConfirmation: Boolean = false,
    val error: String? = null
)

sealed class SettingsEvent {
    data class OnNotificationPreferenceChange(val preference: NotificationPreference) : SettingsEvent()
    data class OnPrivateProfileToggle(val isPrivate: Boolean) : SettingsEvent()
    object OnDeleteAccountClick : SettingsEvent()
    object OnConfirmDeleteAccount : SettingsEvent()
    object OnDismissDeleteDialog : SettingsEvent()
    object OnLogoutClick : SettingsEvent()
    object OnBackClick : SettingsEvent()
}

sealed class SettingsIntent {
    object NavigateBack : SettingsIntent()
    object NavigateToLogin : SettingsIntent()
    object NavigateToEditProfile : SettingsIntent()
    object NavigateToPrivacy : SettingsIntent()
}
