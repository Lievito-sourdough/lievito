package com.lievito.app.feature_profile.presentation.screen

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R
import com.lievito.app.feature_preferences.presentation.component.SettingsGroup
import com.lievito.app.feature_profile.presentation.contract.NotificationPreference
import com.lievito.app.feature_profile.presentation.contract.SettingsEvent
import com.lievito.app.feature_profile.presentation.contract.SettingsIntent
import com.lievito.app.feature_profile.presentation.contract.SettingsUiState
import com.lievito.app.feature_profile.presentation.viewmodel.SettingsViewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onPrivacySettingsClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is SettingsIntent.NavigateBack -> onBackClick()
                is SettingsIntent.NavigateToLogin -> onLogout()
                is SettingsIntent.NavigateToEditProfile -> onEditProfileClick()
                is SettingsIntent.NavigateToPrivacy -> onPrivacySettingsClick()
            }
        }
    }

    SettingsContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onEditProfileClick = onEditProfileClick,
        onPrivacySettingsClick = onPrivacySettingsClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    uiState: SettingsUiState,
    onEvent: (SettingsEvent) -> Unit,
    onEditProfileClick: () -> Unit,
    onPrivacySettingsClick: () -> Unit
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
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings page",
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
                title = "Social notifications",
                items = listOf(
                    {
                        NotificationItem(
                            title = "All notifications",
                            subtitle = "Get notified about friends and viral recipes",
                            selected = uiState.notificationPreference == NotificationPreference.ALL,
                            onClick = { onEvent(SettingsEvent.OnNotificationPreferenceChange(NotificationPreference.ALL)) }
                        )
                    },
                    {
                        NotificationItem(
                            title = "From friends",
                            subtitle = "Only get notified about friend recipes and..",
                            selected = uiState.notificationPreference == NotificationPreference.FRIENDS,
                            onClick = { onEvent(SettingsEvent.OnNotificationPreferenceChange(NotificationPreference.FRIENDS)) }
                        )
                    },
                    {
                        NotificationItem(
                            title = "None",
                            subtitle = "",
                            selected = uiState.notificationPreference == NotificationPreference.NONE,
                            onClick = { onEvent(SettingsEvent.OnNotificationPreferenceChange(NotificationPreference.NONE)) }
                        )
                    }
                )
            )

            SettingsGroup(
                title = "Profile settings",
                items = listOf(
                    {
                        NavigationItem(
                            title = "Edit profile",
                            subtitle = "Change profile picture, name or bio",
                            onClick = onEditProfileClick
                        )
                    },
                    {
                        NavigationItem(
                            title = "Privacy settings",
                            subtitle = "Change visibility, request data deletion or..",
                            onClick = onPrivacySettingsClick
                        )
                    },
                    {
                        LogoutItem(onClick = { onEvent(SettingsEvent.OnLogoutClick) })
                    },
                    {
                        DeleteAccountItem(onClick = { onEvent(SettingsEvent.OnDeleteAccountClick) })
                    }
                )
            )
        }
    }
}

@Composable
fun NotificationItem(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Bold) },
        supportingContent = if (subtitle.isNotEmpty()) { { Text(subtitle) } } else null,
        leadingContent = {
            RadioButton(selected = selected, onClick = onClick)
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
fun NavigationItem(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    ListItem(
        headlineContent = { Text(title, fontWeight = FontWeight.Bold) },
        supportingContent = { Text(subtitle) },
        trailingContent = {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_forward),
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp).size(16.dp)
                )
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
fun LogoutItem(onClick: () -> Unit) {
    ListItem(
        headlineContent = { Text("Log out", fontWeight = FontWeight.Bold) },
        supportingContent = { Text("Click here to log out, easy as that :D") },
        trailingContent = {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_star_outlined),
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp).size(16.dp)
                )
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier.clickable { onClick() }
    )
}

@Composable
fun DeleteAccountItem(onClick: () -> Unit) {
    ListItem(
        headlineContent = {
            Text(
                "Delete account",
                color = MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold
            )
        },
        supportingContent = {
            Text(
                "This action is irreversible",
                color = MaterialTheme.colorScheme.error
            )
        },
        trailingContent = {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(8.dp).size(16.dp)
                )
            }
        },
        colors = ListItemDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        modifier = Modifier.clickable { onClick() }
    )
}

@Preview
@Composable
fun SettingsScreenPreview() {
    com.lievito.app.core.util.Preview {
        SettingsContent(
            uiState = SettingsUiState(),
            onEvent = {},
            onEditProfileClick = {},
            onPrivacySettingsClick = {}
        )
    }
}
