package com.lievito.app.feature_onboarding.presentation.screens

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.presentation.theme.DisplayMediumEmphasized
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropResult
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropperDialog
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropUseCase
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import com.lievito.app.feature_imagepicker.presentation.components.rememberCameraLauncher
import com.lievito.app.feature_imagepicker.presentation.components.rememberGalleryLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.net.toUri
import com.lievito.app.feature_onboarding.presentation.components.EditableAvatar
import com.lievito.app.feature_onboarding.presentation.components.LabeledCredentialField
import com.lievito.app.feature_onboarding.presentation.components.OnboardingScreenLayout
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterUiEffect
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterUiState
import com.lievito.app.feature_onboarding.presentation.viewmodels.RegisterViewModel

private class RegisterUsernameUiStateProvider : PreviewParameterProvider<RegisterUiState> {
    private val uiStates = listOf(
        RegisterUiState()
    )
    override val values = uiStates.asSequence()
}

@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter(RegisterUsernameUiStateProvider::class) uiState: RegisterUiState
) {
    Preview {
        RegisterUsernameScreenContent(
            uiState = uiState,
            onCreateProfile = {},
            onUsernameChange = {},
            onDisplayNameChange = {},
            onEditAvatar = {}
        )
    }
}

@Composable
fun RegisterUsernameScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showImagePicker by remember { mutableStateOf(false) }
    var pendingAvatarUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val cameraState = rememberCameraLauncher()

    val galleryState = rememberGalleryLauncher()

    val context = androidx.compose.ui.platform.LocalContext.current
    var showCropDialog by remember { mutableStateOf(false) }
    var cropSourceUri by remember { mutableStateOf<android.net.Uri?>(null) }

    LaunchedEffect(pendingAvatarUri) {
        pendingAvatarUri?.let { uri ->
            cropSourceUri = uri
            showCropDialog = true
        }
    }

    if (showCropDialog && cropSourceUri != null) {
        ImageCropperDialog(
            sourceUri = cropSourceUri!!,
            useCase = ImageCropUseCase.PROFILE_PICTURE,
            onResult = { result ->
                when (result) {
                    is ImageCropResult.Success -> {
                        viewModel.onAvatarSelected(result.uri)
                        pendingAvatarUri = null
                    }
                    is ImageCropResult.Error -> {
                        pendingAvatarUri = null
                    }
                    ImageCropResult.Cancelled -> {
                        pendingAvatarUri = null
                    }
                }
                showCropDialog = false
                cropSourceUri = null
            },
            onDismiss = {
                showCropDialog = false
                cropSourceUri = null
                pendingAvatarUri = null
            }
        )
    }

    LaunchedEffect(galleryState.flow) {
        galleryState.flow.collect { result ->
            when (result) {
                is Resource.Loading -> { /* handled by viewmodel state */ }
                is Resource.Success -> {
                    when (val data = result.data) {
                        is ImagePickerResult.Single -> {
                            pendingAvatarUri = data.uri
                        }
                        is ImagePickerResult.Multiple -> {
                            data.uris.firstOrNull()?.let { pendingAvatarUri = it }
                        }
                    }
                }
                is Resource.Error -> { /* handled by viewmodel state */ }
            }
        }
    }

    LaunchedEffect(cameraState.flow) {
        cameraState.flow.collect { result ->
            when (result) {
                is Resource.Loading -> { /* handled by viewmodel state */ }
                is Resource.Success -> {
                    when (val data = result.data) {
                        is ImagePickerResult.Single -> {
                            pendingAvatarUri = data.uri
                        }
                        is ImagePickerResult.Multiple -> {
                            data.uris.firstOrNull()?.let { pendingAvatarUri = it }
                        }
                    }
                }
                is Resource.Error -> { /* handled by viewmodel state */ }
            }
        }
    }

    LaunchedEffect(viewModel) {
        try {
            viewModel.effects.collect { effect ->
                when (effect) {
                    RegisterUiEffect.NavigateToHome -> onNavigateToHome()
                    RegisterUiEffect.NavigateToUsername -> { /* Handled by nav */ }
                    is RegisterUiEffect.ShowSnackbar -> { /* Show snackbar //TODO: */
                    }
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("RegisterUsernameScreen", "Effect collection error: ${e.message}", e)
        }
    }

    RegisterUsernameScreenContent(
        uiState = uiState,
        onCreateProfile = viewModel::createProfile,
        onUsernameChange = viewModel::onUsernameChange,
        onDisplayNameChange = viewModel::onDisplayNameChange,
        onEditAvatar = { showImagePicker = true }
    )

    if (showImagePicker) {
        ImagePickerDialog(
            cameraState = cameraState,
            galleryState = galleryState,
            onDismiss = { showImagePicker = false }
        )
    }
}

@Composable
private fun RegisterUsernameScreenContent(
    uiState: RegisterUiState,
    onCreateProfile: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onDisplayNameChange: (String) -> Unit,
    onEditAvatar: () -> Unit
) {
    OnboardingScreenLayout(
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.isLoading || uiState.isCheckingUsername) {
                    CircularProgressIndicator()
                } else {
                    Button(
                        onClick = onCreateProfile,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = uiState.username.isNotBlank() && 
                                 uiState.displayName.isNotBlank() &&
                                 uiState.usernameError == null
                    ) {
                        Text("Complete Profile")
                    }
                }
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Create your profile",
                style = DisplayMediumEmphasized,
            )
            Text(
                "Choose a username and display name to complete your profile",
                style = MaterialTheme.typography.bodyMedium,
            )
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {


                EditableAvatar(
                    modifier = Modifier.padding(top = 24.dp),
                    avatarUri = uiState.avatarUri,
                    isLoading = uiState.isUploadingAvatar,
                    onEditClick = onEditAvatar,
                    size = 130.dp
                )

                LabeledCredentialField(
                    modifier = Modifier.padding(top = 24.dp),
                    value = uiState.username,
                    onValueChange = onUsernameChange,
                    label = { Text("Username:", style = MaterialTheme.typography.labelMedium) },
                    placeholder = { Text("username") },
                    prefix = { Text("@") },
                    supportingText = { 
                        if (uiState.isCheckingUsername) {
                            Text("Checking...")
                        } else {
                            Text("Your unique handle")
                        }
                    },
                    enabled = !uiState.isLoading,
                    isError = uiState.usernameError != null
                )

                uiState.usernameError?.let { error ->
                    Text(
                        text = error,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                LabeledCredentialField(
                    modifier = Modifier.padding(top = 16.dp),
                    value = uiState.displayName,
                    onValueChange = onDisplayNameChange,
                    label = { Text("Display name:", style = MaterialTheme.typography.labelMedium) },
                    enabled = !uiState.isLoading,
                )

                uiState.error?.let { error ->
                    Text(
                        text = error,
                        color = Color.Red,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            Spacer(Modifier.weight(1f, fill = false))
            }

    }
}
