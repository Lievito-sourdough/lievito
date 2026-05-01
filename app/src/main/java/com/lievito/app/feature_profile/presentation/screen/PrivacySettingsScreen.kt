package com.lievito.app.feature_profile.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.blur
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R
import com.lievito.app.feature_preferences.presentation.component.SettingsGroup
import com.lievito.app.feature_profile.presentation.component.SavingOverlay
import com.lievito.app.feature_profile.presentation.contract.SettingsEvent
import com.lievito.app.feature_profile.presentation.contract.SettingsIntent
import com.lievito.app.feature_profile.presentation.contract.SettingsUiState
import com.lievito.app.feature_profile.presentation.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsScreen(
    onBackClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is SettingsIntent.NavigateBack -> onBackClick()
                is SettingsIntent.NavigateToLogin -> onLogout()
                else -> {}
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PrivacySettingsContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier.blur(if (uiState.isLoading) 12.dp else 0.dp)
        )

        if (uiState.isLoading) {
            SavingOverlay()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySettingsContent(
    uiState: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { onEvent(SettingsEvent.OnDismissDeleteDialog) },
            title = { Text("Delete Account") },
            text = { Text("Are you sure you want to delete your account? This action is irreversible.") },
            confirmButton = {
                TextButton(onClick = { onEvent(SettingsEvent.OnConfirmDeleteAccount) }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(SettingsEvent.OnDismissDeleteDialog) }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Privacy settings",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { onEvent(SettingsEvent.OnBackClick) }) {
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
        ) {
            SettingsGroup(
                title = "Profile Visibility",
                items = listOf(
                    {
                        VisibilityItem(
                            title = "Public",
                            subtitle = "Everything is visible to everyone",
                            selected = !uiState.isPrivateProfile,
                            onClick = { onEvent(SettingsEvent.OnPrivateProfileToggle(false)) }
                        )
                    },
                    {
                        VisibilityItem(
                            title = "Private",
                            subtitle = "Accounts followed see you content",
                            selected = uiState.isPrivateProfile,
                            onClick = { onEvent(SettingsEvent.OnPrivateProfileToggle(true)) }
                        )
                    }
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            TextButton(
                onClick = { onEvent(SettingsEvent.OnDeleteAccountClick) },
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text("Delete account", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun VisibilityItem(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Bold) },
        supportingContent = { Text(subtitle) },
        leadingContent = {
            RadioButton(selected = selected, onClick = onClick)
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier.clickable { onClick() }
    )
}

@Preview
@Composable
fun PrivacySettingsScreenPreview() {
    com.lievito.app.core.util.Preview {
        PrivacySettingsContent(
            uiState = SettingsUiState(),
            onEvent = {}
        )
    }
}
