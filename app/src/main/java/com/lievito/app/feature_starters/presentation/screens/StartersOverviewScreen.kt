package com.lievito.app.feature_starters.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.Image
import com.lievito.app.R
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.presentation.components.NewStarterCard
import com.lievito.app.feature_starters.presentation.components.StarterCard
import com.lievito.app.feature_starters.presentation.viewmodels.StartersUiState
import com.lievito.app.feature_starters.presentation.viewmodels.StartersViewModel
import io.ktor.content.TextContent


@Composable
fun OverviewScreen(
    viewModel: StartersViewModel = hiltViewModel(),
    onNavigateToDetailScreen: (String) -> Unit,
    onNavigateToCreateStarterScreen: () -> Unit,
    onNavigateToMakeStarterScreen: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OverviewScreenContent(
        uiState = uiState,
        onNavigateToDetailScreen = onNavigateToDetailScreen,
        onNavigateToCreateStarterScreen = onNavigateToCreateStarterScreen,
        onNavigateToMakeStarterScreen = onNavigateToMakeStarterScreen,
        onSetCreateStarterDialog = viewModel::setCreateStarterDialog

    )
}

@Composable
private fun OverviewScreenContent(
    uiState: StartersUiState,
    onNavigateToDetailScreen: (String) -> Unit,
    onNavigateToCreateStarterScreen: () -> Unit,
    onNavigateToMakeStarterScreen: () -> Unit,
    onSetCreateStarterDialog: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.showCreateStarterDialog) {
        AlertDialog(
            onDismissRequest = { onSetCreateStarterDialog(false) },
            title = { Text("Choose how to create your starter") },
            text = { Text("Choose an option to create your starter") },
            confirmButton = {
                TextButton(onClick = {
                    onSetCreateStarterDialog(false)
                    onNavigateToCreateStarterScreen()
                }) {
                    Text("Register starter")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onSetCreateStarterDialog(false)
                    onNavigateToMakeStarterScreen()
                }) {
                    Text("Create from recipe")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets(0.dp),
                title = { Text("Your starters") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(paddingValues)
                .padding(bottom = 34.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {

            Text(
                "See how your starters are doing. They are precious, so keep good care of them.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 16.dp),
                textAlign = TextAlign.Left
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                items = uiState.starters,
                key = { it.id }) { starter ->
                StarterCard(
                    starter = starter,
                    currentTime = uiState.currentTime,
                    onClick = { onNavigateToDetailScreen(starter.id) })
            }
            item {
                NewStarterCard(onClick = { onSetCreateStarterDialog(true) })
            }
        }
    }
    }
}