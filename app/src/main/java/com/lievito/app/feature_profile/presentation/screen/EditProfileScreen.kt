package com.lievito.app.feature_profile.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropResult
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropUseCase
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropperDialog
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import com.lievito.app.feature_imagepicker.presentation.components.rememberCameraLauncher
import com.lievito.app.feature_imagepicker.presentation.components.rememberGalleryLauncher
import com.lievito.app.feature_profile.presentation.component.SavingOverlay
import com.lievito.app.feature_profile.presentation.contract.EditProfileEvent
import com.lievito.app.feature_profile.presentation.contract.EditProfileIntent
import com.lievito.app.feature_profile.presentation.contract.EditProfileUiState
import com.lievito.app.feature_profile.presentation.viewmodel.EditProfileViewModel

@Composable
fun EditProfileScreen(
    onBackClick: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is EditProfileIntent.NavigateBack -> onBackClick()
                is EditProfileIntent.ShowError -> {
                    // Handle error (e.g., show snackbar)
                }
            }
        }
    }

    val isActuallySaving = uiState.isSaving && !uiState.showCropper && uiState.pendingImageUri == null

    Box(modifier = Modifier.fillMaxSize()) {
        EditProfileContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier.blur(if (isActuallySaving) 12.dp else 0.dp)
        )

        if (isActuallySaving) {
            SavingOverlay()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileContent(
    uiState: EditProfileUiState,
    onEvent: (EditProfileEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val cameraLauncher = rememberCameraLauncher()
    val galleryLauncher = rememberGalleryLauncher()

    LaunchedEffect(Unit) {
        cameraLauncher.flow.collect { result ->
            if (result is Resource.Success) {
                val uri = (result.data as ImagePickerResult.Single).uri
                onEvent(EditProfileEvent.OnImageSelected(uri))
            }
        }
    }

    LaunchedEffect(Unit) {
        galleryLauncher.flow.collect { result ->
            if (result is Resource.Success) {
                val data = result.data
                if (data is ImagePickerResult.Single) {
                    onEvent(EditProfileEvent.OnImageSelected(data.uri))
                }
            }
        }
    }

    if (uiState.showImagePicker) {
        ImagePickerDialog(
            cameraState = cameraLauncher,
            galleryState = galleryLauncher,
            onDismiss = { onEvent(EditProfileEvent.OnDismissImagePicker) }
        )
    }

    if (uiState.showCropper && uiState.pendingImageUri != null) {
        ImageCropperDialog(
            sourceUri = uiState.pendingImageUri,
            useCase = ImageCropUseCase.PROFILE_PICTURE,
            onResult = { result ->
                when (result) {
                    is ImageCropResult.Success -> onEvent(EditProfileEvent.OnCropResult(result.uri))
                    is ImageCropResult.Error -> onEvent(EditProfileEvent.OnDismissCropper)
                    ImageCropResult.Cancelled -> onEvent(EditProfileEvent.OnDismissCropper)
                }
            },
            onDismiss = { onEvent(EditProfileEvent.OnDismissCropper) }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edit profile",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onEvent(EditProfileEvent.OnBackClick) }) {
                        Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "A settings page about something",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Profile Picture Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.profilePicture.isNotEmpty()) {
                        AsyncImage(
                            model = uiState.profilePicture,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_account_circle),
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = { onEvent(EditProfileEvent.OnChangePictureClick) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Text("Change picture")
                }
                Spacer(modifier = Modifier.width(8.dp))
                TextButton(onClick = { onEvent(EditProfileEvent.OnRemovePicture) }) {
                    Text("Remove", color = MaterialTheme.colorScheme.onSurface)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Input Fields
            OutlinedTextField(
                value = uiState.displayName,
                onValueChange = { onEvent(EditProfileEvent.OnDisplayNameChange(it)) },
                label = { Text("Display name") },
                supportingText = { Text("Which name is shown to others") },
                trailingIcon = {
                    IconButton(onClick = { onEvent(EditProfileEvent.OnDisplayNameChange("")) }) {
                        Icon(painter = painterResource(R.drawable.ic_cancel), contentDescription = "Clear")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.bio,
                onValueChange = { onEvent(EditProfileEvent.OnBioChange(it)) },
                label = { Text("Bio") },
                supportingText = { Text("Is shown to others, even with a private profile") },
                trailingIcon = {
                    IconButton(onClick = { onEvent(EditProfileEvent.OnBioChange("")) }) {
                        Icon(painter = painterResource(R.drawable.ic_cancel), contentDescription = "Clear")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Profile Visibility
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Profile visibility",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = uiState.isPrivate,
                        onClick = { onEvent(EditProfileEvent.OnPrivateProfileToggle(true)) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        label = { Text("Private") }
                    )
                    SegmentedButton(
                        selected = !uiState.isPrivate,
                        onClick = { onEvent(EditProfileEvent.OnPrivateProfileToggle(false)) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        label = { Text("Public") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Social Notifications
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Social notifications",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                
                val notificationOptions = listOf(
                    com.lievito.app.feature_profile.domain.model.NotificationPreference.ALL to "All",
                    com.lievito.app.feature_profile.domain.model.NotificationPreference.FOLLOWER to "Friends",
                    com.lievito.app.feature_profile.domain.model.NotificationPreference.NONE to "None"
                )
                
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    notificationOptions.forEachIndexed { index, (pref, label) ->
                        SegmentedButton(
                            selected = uiState.notificationPreference == pref,
                            onClick = { onEvent(EditProfileEvent.OnNotificationPreferenceChange(pref)) },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = notificationOptions.size),
                            label = { Text(label) }
                        )
                    }
                }
                Text(
                    text = when(uiState.notificationPreference) {
                        com.lievito.app.feature_profile.domain.model.NotificationPreference.ALL -> "Get notified about friends and viral recipes"
                        com.lievito.app.feature_profile.domain.model.NotificationPreference.FOLLOWER -> "Only get notified about friend recipes and posts"
                        com.lievito.app.feature_profile.domain.model.NotificationPreference.NONE -> "No social notifications"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onEvent(EditProfileEvent.OnBackClick) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Go back", color = MaterialTheme.colorScheme.onSurface)
                }
                Button(
                    onClick = { onEvent(EditProfileEvent.OnSaveClick) },
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isSaving
                ) {
                    Icon(painter = painterResource(R.drawable.ic_check), contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save changes")
                }
            }
        }
    }
}

@Preview
@Composable
fun EditProfileScreenPreview() {
    com.lievito.app.core.util.Preview {
        EditProfileContent(
            uiState = EditProfileUiState(
                displayName = "Morten Andreas Myrstad",
                bio = "This is a bio",
                isPrivate = true
            ),
            onEvent = {}
        )
    }
}
