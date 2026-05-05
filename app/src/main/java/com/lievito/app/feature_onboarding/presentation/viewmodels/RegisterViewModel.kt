package com.lievito.app.feature_onboarding.presentation.viewmodels

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.feature_onboarding.domain.model.AuthResult
import com.lievito.app.feature_onboarding.domain.usecase.CheckUsernameUseCase
import com.lievito.app.feature_onboarding.domain.usecase.CreateProfileUseCase
import com.lievito.app.feature_onboarding.domain.usecase.SignupUseCase
import com.lievito.app.feature_onboarding.domain.usecase.UploadProfilePictureResult
import com.lievito.app.feature_onboarding.domain.usecase.UploadProfilePictureUseCase
import com.lievito.app.feature_onboarding.domain.usecase.UsernameCheckResult
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val username: String = "",
    val displayName: String = "",
    val avatarUri: String? = null,
    val profilePictureUrl: String? = null,
    val isUploadingAvatar: Boolean = false,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val isCheckingUsername: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEmailConfirmationPending: Boolean = false
)

sealed interface RegisterUiEffect {
    data object NavigateToUsername : RegisterUiEffect
    data object NavigateToHome : RegisterUiEffect

    data class ShowSnackbar(val message: String) : RegisterUiEffect
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val signupUseCase: SignupUseCase,
    private val checkUsernameUseCase: CheckUsernameUseCase,
    private val createProfileUseCase: CreateProfileUseCase,
    private val uploadProfilePictureUseCase: UploadProfilePictureUseCase,
    private val readPreferenceUseCase: com.lievito.app.feature_preferences.domain.usecase.ReadPreferenceUseCase,
    private val supabaseClient: SupabaseClient
) : ViewModel() {

    companion object {
        private const val TAG = "RegisterViewModel"
    }

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<RegisterUiEffect>()
    val effects: SharedFlow<RegisterUiEffect> = _effects.asSharedFlow()

    private var usernameCheckJob: Job? = null
    private var userId: String? = null

    init {
        // Get userId from current session on init
        userId = supabaseClient.auth.currentSessionOrNull()?.user?.id
    }

    fun setUserId(id: String) {
        userId = id
    }

    fun onEmailChange(email: String) {
        _uiState.value = _uiState.value.copy(email = email, error = null)
    }

    fun onPasswordChange(password: String) {
        _uiState.value = _uiState.value.copy(password = password, error = null)
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.value = _uiState.value.copy(confirmPassword = confirmPassword, error = null)
    }

    fun onUsernameChange(username: String) {
        val cleanedUsername = username.replace("@", "")
        _uiState.value = _uiState.value.copy(
            username = cleanedUsername,
            usernameError = null,
            error = null
        )

        usernameCheckJob?.cancel()
        if (cleanedUsername.isNotBlank()) {
            usernameCheckJob = viewModelScope.launch {
                delay(500)
                checkUsernameAvailability(cleanedUsername)
            }
        }
    }

    fun onDisplayNameChange(displayName: String) {
        _uiState.value = _uiState.value.copy(displayName = displayName, error = null)
    }

    fun onAvatarSelected(uri: Uri?) {
        if (uri == null) {
            _uiState.value = _uiState.value.copy(avatarUri = null, profilePictureUrl = null)
            return
        }

        _uiState.value = _uiState.value.copy(avatarUri = uri.toString(), isUploadingAvatar = true)

        val currentUserId = userId ?: supabaseClient.auth.currentSessionOrNull()?.user?.id
        if (currentUserId == null) {
            _uiState.value = _uiState.value.copy(
                avatarUri = uri.toString(),
                isUploadingAvatar = false,
                error = "Session expired, please sign up again"
            )
            return
        }

        viewModelScope.launch {
            uploadProfilePictureUseCase(uri, currentUserId).collect { result ->
                when (result) {
                    is UploadProfilePictureResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isUploadingAvatar = true)
                    }

                    is UploadProfilePictureResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            profilePictureUrl = result.url,
                            isUploadingAvatar = false
                        )
                    }

                    is UploadProfilePictureResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isUploadingAvatar = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun checkUsernameAvailability(username: String) {
        if (username.isBlank()) {
            _uiState.value = _uiState.value.copy(usernameError = "Username cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isCheckingUsername = true, usernameError = null)

            checkUsernameUseCase(username).collect { result ->
                when (result) {
                    is UsernameCheckResult.Loading -> {}

                    is UsernameCheckResult.Available -> {
                        _uiState.value = _uiState.value.copy(
                            isCheckingUsername = false,
                            usernameError = null
                        )
                    }

                    is UsernameCheckResult.Taken -> {
                        _uiState.value = _uiState.value.copy(
                            isCheckingUsername = false,
                            usernameError = "Username is already taken"
                        )
                    }

                    is UsernameCheckResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isCheckingUsername = false,
                            usernameError = result.message
                        )
                    }
                }
            }
        }
    }

    fun register() {
        val email = _uiState.value.email
        val password = _uiState.value.password
        val confirmPassword = _uiState.value.confirmPassword

        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Email and password are required")
            return
        }

        if (password != confirmPassword) {
            _uiState.value = _uiState.value.copy(error = "Passwords do not match")
            return
        }

        if (password.length < 6) {
            _uiState.value = _uiState.value.copy(error = "Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            signupUseCase(email, password).collect { result ->
                when (result) {
                    is AuthResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }

                    is AuthResult.Success -> {
                        userId = result.data.userId
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        _effects.emit(RegisterUiEffect.NavigateToUsername)
                    }

                    is AuthResult.EmailConfirmationPending -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            isEmailConfirmationPending = true
                        )
                    }

                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun createProfile() {
        val username = _uiState.value.username
        val displayName = _uiState.value.displayName
        val currentUserId = userId ?: supabaseClient.auth.currentSessionOrNull()?.user?.id

        if (username.isBlank()) {
            _uiState.value = _uiState.value.copy(usernameError = "Username is required")
            return
        }

        if (displayName.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Display name is required")
            return
        }

        if (_uiState.value.usernameError != null) {
            _uiState.value = _uiState.value.copy(error = "Please choose an available username")
            return
        }

        if (currentUserId == null) {
            _uiState.value = _uiState.value.copy(error = "Session expired, please sign up again")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Get preferences from local storage
            var isPrivate = false
            var notificationPref = "ALL"

            try {
                readPreferenceUseCase("profile_visibility").collect { preference ->
                    isPrivate = preference?.value == "Private"
                }
                readPreferenceUseCase("notifications").collect { preference ->
                    notificationPref = when (preference?.value) {
                        "Everything" -> "ALL"
                        "Followers" -> "FOLLOWER"
                        "Feeding" -> "FOLLOWER" // NOTE: old UI name
                        "None" -> "NONE"
                        else -> "ALL"
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed to read preferences: ${e.message}")
            }

            createProfileUseCase(
                currentUserId,
                username,
                displayName,
                _uiState.value.profilePictureUrl,
                isPrivate,
                notificationPref
            ).collect { result ->
                when (result) {
                    is com.lievito.app.feature_onboarding.domain.usecase.CreateProfileResult.Loading -> {
                        _uiState.value = _uiState.value.copy(isLoading = true)
                    }

                    is com.lievito.app.feature_onboarding.domain.usecase.CreateProfileResult.Success -> {
                        _uiState.value = _uiState.value.copy(isLoading = false)
                        try {
                            _effects.emit(RegisterUiEffect.NavigateToHome)
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to emit navigation effect: ${e.message}", e)
                        }
                    }

                    is com.lievito.app.feature_onboarding.domain.usecase.CreateProfileResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = result.message
                        )
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearConfirmationPending() {
        _uiState.value = _uiState.value.copy(isEmailConfirmationPending = false)
    }
}
