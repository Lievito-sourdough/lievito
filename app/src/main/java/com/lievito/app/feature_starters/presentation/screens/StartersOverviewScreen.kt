package com.lievito.app.feature_starters.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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


private class StartersUiStateProvider: PreviewParameterProvider<StartersUiState> {
    private val uiStates = listOf(
        StartersUiState(
            starters = listOf( /*
                Starter(
                    id = "1",
                    name = "Min første starter",
                    imageUrl = "",
                    lastTimeFed = System.currentTimeMillis() - (3_600_000L / 10), // Matet for 30 min siden
                    feedInterval = 12,
                    flourType = "Rye",
                    defaultRatio = "1:2:2",
                    status = "active",
                    note = ""

                ),
                Starter(
                    id = "2",
                    name = "Min andre starter",
                    imageUrl = "",
                    lastTimeFed = System.currentTimeMillis() - (3_600_000L * 5),
                    feedInterval = 8,
                    flourType = "Whole wheate",
                    defaultRatio = "1:5:5",
                    status = "active",
                    note = ""
                ) */
            )
        )
    )
    override val values = uiStates.asSequence()
}

@PreviewLightDark
@Composable
private fun PreviewStates(
    @PreviewParameter(StartersUiStateProvider::class) uiState: StartersUiState
){
    Preview{
        OverviewScreenContent(
            uiState = uiState,
            onNavigateToDetailScreen = {},
            onNavigateToCreateStarterScreen = {}
        )
    }
}

@Composable
fun OverviewScreen(
    viewModel: StartersViewModel = hiltViewModel(),
    onNavigateToDetailScreen: (String) -> Unit,
    onNavigateToCreateStarterScreen: () -> Unit
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OverviewScreenContent(
        uiState = uiState,
        onNavigateToDetailScreen = onNavigateToDetailScreen,
        onNavigateToCreateStarterScreen = onNavigateToCreateStarterScreen
    )
}

@Composable
private fun OverviewScreenContent(
    uiState: StartersUiState,
    onNavigateToDetailScreen: (String) -> Unit,
    onNavigateToCreateStarterScreen: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(top = 16.dp, bottom = 34.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }){
                Column() {
                    Text(
                        "Your starters",
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 62.dp, bottom = 16.dp),
                        textAlign = TextAlign.Left
                    )

                    Text(
                        "See your starters and how they are doing. They are precious, so keep good care of them.",
                        modifier = Modifier
                            .fillMaxWidth(),
                        textAlign = TextAlign.Left
                    )
                }
            }

            items(
                items = uiState.starters,
                key = {it.id}) { starter ->
                StarterCard( starter = starter, currentTime = uiState.currentTime, onClick = { onNavigateToDetailScreen(starter.id) })
            }
            item {
                NewStarterCard(onClick = onNavigateToCreateStarterScreen)
            }
        }
    }
}