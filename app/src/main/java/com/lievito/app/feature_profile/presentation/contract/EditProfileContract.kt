package com.lievito.app.feature_profile.presentation.contract

data class EditProfileUiState(
    val displayName: String = "",
    val bio: String = "",
    val profilePicture: String = "",
    val isPrivate: Boolean = false,
    val notificationPreference: com.lievito.app.feature_profile.domain.model.NotificationPreference = com.lievito.app.feature_profile.domain.model.NotificationPreference.ALL,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val pendingImageUri: android.net.Uri? = null,
    val showImagePicker: Boolean = false,
    val showCropper: Boolean = false
)

sealed class EditProfileEvent {
    data class OnDisplayNameChange(val displayName: String) : EditProfileEvent()
    data class OnBioChange(val bio: String) : EditProfileEvent()
    data class OnPrivateProfileToggle(val isPrivate: Boolean) : EditProfileEvent()
    data class OnNotificationPreferenceChange(val preference: com.lievito.app.feature_profile.domain.model.NotificationPreference) : EditProfileEvent()
    data object OnChangePictureClick : EditProfileEvent()
    data class OnImageSelected(val uri: android.net.Uri) : EditProfileEvent()
    data class OnCropResult(val uri: android.net.Uri) : EditProfileEvent()
    data object OnDismissImagePicker : EditProfileEvent()
    data object OnDismissCropper : EditProfileEvent()
    data object OnRemovePicture : EditProfileEvent()
    data object OnSaveClick : EditProfileEvent()
    data object OnBackClick : EditProfileEvent()
}

sealed class EditProfileIntent {
    object NavigateBack : EditProfileIntent()
    data class ShowError(val message: String) : EditProfileIntent()
}
