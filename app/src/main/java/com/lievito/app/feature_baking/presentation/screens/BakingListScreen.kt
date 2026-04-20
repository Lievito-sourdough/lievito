package com.lievito.app.feature_baking.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R.drawable.ic_arrow_back
import com.lievito.app.feature_baking.presentation.components.BakingListItem
import com.lievito.app.feature_baking.presentation.contract.BakingFilter
import com.lievito.app.feature_baking.presentation.contract.BakingListEvent
import com.lievito.app.feature_baking.presentation.contract.BakingListIntent
import com.lievito.app.feature_baking.presentation.viewmodel.BakingListViewModel

/**
 * Composable function for displaying a baking list screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BakingListScreen(
    onNavigateBack: () -> Unit,
    onOpenBaking: (bakingId: String) -> Unit,
    onStartNewBaking: (recipeId: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BakingListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is BakingListIntent.NavigateToSession -> onOpenBaking(intent.bakingId)
                is BakingListIntent.StartNewBaking -> onStartNewBaking(intent.recipeId)
            }
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("My Baking Sessions") },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Icon(painterResource(ic_arrow_back), "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = paddingValues)
        ) {
            PrimaryTabRow(selectedTabIndex = uiState.filter.ordinal, modifier = Modifier.fillMaxWidth()) {
                BakingFilter.entries.forEach { filter ->
                    Tab(
                        selected = uiState.filter == filter,
                        onClick = { viewModel.onEvent(BakingListEvent.OnFilterChanged(filter)) },
                        text = {
                            Text(
                                text = when (filter) {
                                    BakingFilter.ALL -> "All"
                                    BakingFilter.IN_PROGRESS -> "In Progress"
                                    BakingFilter.COMPLETED -> "Completed"
                                }
                            )
                        }
                    )
                }
            }

            when {
                uiState.isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.error != null -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(uiState.error ?: "Unknown error")
                    }
                }

                else -> {
                    val filtered = uiState.bakings.filter { baking ->
                        when (uiState.filter) {
                            BakingFilter.ALL -> true
                            BakingFilter.IN_PROGRESS -> !baking.isCompleted
                            BakingFilter.COMPLETED -> baking.isCompleted
                        }
                    }

                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No baking sessions yet",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(items = filtered, key = { it.id }) { baking ->
                                BakingListItem(
                                    baking = baking,
                                    recipeName = uiState.recipeNames[baking.recipeId]
                                        ?: "Loading...",
                                    onClick = { viewModel.openBaking(baking.id) },
                                    onDelete = {
                                        viewModel.onEvent(
                                            BakingListEvent.OnDeleteBaking(
                                                baking.id
                                            )
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
