package com.lievito.app.feature_preferences.presentation.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R.drawable.ic_arrow_back
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.feature_preferences.presentation.component.SettingsGroup
import com.lievito.app.feature_preferences.presentation.viewmodel.DebugPreferenceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugPreferenceScreen(
    onNavigateBack: () -> Unit,
    viewModel: DebugPreferenceViewModel = hiltViewModel()
) {
    val isDebugEnabled by viewModel.isDebugEnabled.collectAsState()

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { Text("Debug preferences") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            painter = painterResource(ic_arrow_back),
                            contentDescription = "Navigate back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
        ) {
            SettingsGroup(
                title = "test",
                items = listOf(
                    {
                        ListItem(
                            headlineContent = { Text("Debug Test") },
                            supportingContent = { Text("A variable that does simply nothing, am i right?") },
                            trailingContent = {
                                Switch(
                                    checked = isDebugEnabled,
                                    onCheckedChange = { viewModel.toggleDebug(it) },
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            ),
                            modifier = Modifier.clickable(
                                onClick = { viewModel.toggleDebug(!isDebugEnabled) }
                            )
                        )
                    },
                    {
                        ListItem(
                            headlineContent = { Text("test") },
                            colors = ListItemDefaults.colors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                    }
                )
            )
        }
    }
}

@PreviewLightDark
@Composable
fun DebugPreferenceScreenPreview() {
    LievitoTheme {
        DebugPreferenceScreen(onNavigateBack = {})
    }
}
