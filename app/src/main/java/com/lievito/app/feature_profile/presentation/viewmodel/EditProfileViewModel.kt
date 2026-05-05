package com.lievito.app.feature_profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_onboarding.domain.usecase.UploadProfilePictureResult
import com.lievito.app.feature_onboarding.domain.usecase.UploadProfilePictureUseCase
import com.lievito.app.feature_profile.data.network.source.ProfileRemoteDataSource
import com.lievito.app.feature_profile.domain.usecase.GetProfileUseCase
import com.lievito.app.feature_profile.domain.usecase.UpdateProfileUseCase
import com.lievito.app.feature_profile.presentation.contract.EditProfileEvent
import com.lievito.app.feature_profile.presentation.contract.EditProfileIntent
import com.lievito.app.feature_profile.presentation.contract.EditProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val uploadProfilePictureUseCase: UploadProfilePictureUseCase,
    private val profileRemoteDataSource: ProfileRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState: StateFlow<EditProfileUiState> = _uiState.asStateFlow()

    private val _intent = Channel<EditProfileIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private var hasLocalImageChange = false

    init {
        loadProfile()
    }

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.OnDisplayNameChange -> _uiState.update { it.copy(displayName = event.displayName) }
            is EditProfileEvent.OnBioChange -> _uiState.update { it.copy(bio = event.bio) }
            is EditProfileEvent.OnPrivateProfileToggle -> _uiState.update { it.copy(isPrivate = event.isPrivate) }
            is EditProfileEvent.OnNotificationPreferenceChange -> _uiState.update { it.copy(notificationPreference = event.preference) }
            is EditProfileEvent.OnChangePictureClick -> _uiState.update { it.copy(showImagePicker = true) }
            is EditProfileEvent.OnImageSelected -> _uiState.update { it.copy(pendingImageUri = event.uri, showImagePicker = false, showCropper = true) }
            is EditProfileEvent.OnCropResult -> {
                hasLocalImageChange = true
                _uiState.update { it.copy(profilePicture = event.uri.toString(), showCropper = false, pendingImageUri = null) }
                uploadPicture(event.uri)
            }
            is EditProfileEvent.OnDismissImagePicker -> _uiState.update { it.copy(showImagePicker = false) }
            is EditProfileEvent.OnDismissCropper -> _uiState.update { it.copy(showCropper = false, pendingImageUri = null) }
            is EditProfileEvent.OnRemovePicture -> {
                hasLocalImageChange = true
                _uiState.update { it.copy(profilePicture = "") }
            }
            is EditProfileEvent.OnSaveClick -> saveProfile()
            is EditProfileEvent.OnBackClick -> viewModelScope.launch { _intent.send(EditProfileIntent.NavigateBack) }
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val userId = profileRemoteDataSource.getCurrentUserId() ?: return@launch
                val profile = getProfileUseCase(userId)
                _uiState.update {
                    it.copy(
                        displayName = profile.displayName,
                        bio = profile.bio,
                        profilePicture = if (hasLocalImageChange) it.profilePicture else profile.profilePicture,
                        isPrivate = profile.isPrivate,
                        notificationPreference = profile.notificationPreference,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun uploadPicture(uri: android.net.Uri) {
        viewModelScope.launch {
            val userId = profileRemoteDataSource.getCurrentUserId() ?: return@launch
            uploadProfilePictureUseCase(uri, userId).collect { result ->
                when (result) {
                    is UploadProfilePictureResult.Loading -> _uiState.update { it.copy(isSaving = true) }
                    is UploadProfilePictureResult.Success -> {
                        _uiState.update { it.copy(profilePicture = "${result.url}?t=${System.currentTimeMillis()}", isSaving = false) }
                    }
                    is UploadProfilePictureResult.Error -> {
                        _uiState.update { it.copy(isSaving = false) }
                        _intent.send(EditProfileIntent.ShowError(result.message))
                    }
                }
            }
        }
    }

    private fun saveProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            try {
                val state = _uiState.value
                updateProfileUseCase(
                    displayName = state.displayName,
                    bio = state.bio,
                    isPrivate = state.isPrivate,
                    profilePictureUrl = state.profilePicture.takeIf { it.isNotEmpty() },
                    notificationPreference = state.notificationPreference
                )
                _uiState.update { it.copy(isSaving = false) }
                hasLocalImageChange = false
                _intent.send(EditProfileIntent.NavigateBack)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }
}
