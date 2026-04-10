package com.lievito.app.feature_recipe.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.presentation.components.RecipeCard
import com.lievito.app.feature_recipe.presentation.components.RecipeListEmpty
import com.lievito.app.feature_recipe.presentation.components.RecipeListError
import com.lievito.app.feature_recipe.presentation.components.RecipeListLoading
import com.lievito.app.feature_recipe.presentation.components.RecipeSearchBar
import com.lievito.app.feature_recipe.presentation.components.RecipeTagsFilter
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeCardState
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeSearchBarState
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeTagsFilterState
import com.lievito.app.feature_recipe.presentation.contract.RecipeListEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListIntent
import com.lievito.app.feature_recipe.presentation.viewmodel.RecipeListViewModel

/**
 * Screen for displaying a list of recipes with search and filtering.
 *
 * TODO: Implement actual design
 * - AppBar with title "Recipes"
 * - Pull-to-refresh
 *
 * @param viewModel The ViewModel for this screen
 * @param onRecipeClick Callback when a recipe is clicked
 * @param onCreateClick Callback when create button is clicked
 * @param modifier Optional modifier
 */
@Composable
fun RecipeListScreen(
    viewModel: RecipeListViewModel,
    onRecipeClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is RecipeListIntent.NavigateToDetail -> onRecipeClick(intent.recipeId)
                is RecipeListIntent.NavigateToCreate -> onCreateClick()
            }
        }
    }

    val searchBarState = rememberRecipeSearchBarState(
        initialQuery = uiState.filters.searchQuery ?: "",
        onQueryChange = { viewModel.onEvent(RecipeListEvent.OnSearchQueryChange(it)) }
    )

    val tagsFilterState = rememberRecipeTagsFilterState(
        availableTags = uiState.availableTags,
        selectedTags = uiState.filters.tags.toSet(),
        onTagToggle = { viewModel.onEvent(RecipeListEvent.OnTagToggle(it)) }
    )

    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val lastVisibleItem = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = listState.layoutInfo.totalItemsCount
            lastVisibleItem >= totalItems - 3 && uiState.hasMore && !uiState.isLoadingMore
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            viewModel.onEvent(RecipeListEvent.OnLoadMore)
        }
    }

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.onEvent(RecipeListEvent.OnCreateClick) }
            ) {
                Text("+") // TODO: Replace with Add icon
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && uiState.recipes.isEmpty() -> {
                    RecipeListLoading()
                }
                uiState.error != null && uiState.recipes.isEmpty() -> {
                    RecipeListError(
                        message = uiState.error ?: "Unknown error",
                        onRetry = { viewModel.onEvent(RecipeListEvent.OnRefresh) }
                    )
                }
                uiState.recipes.isEmpty() -> {
                    RecipeListEmpty()
                }
                else -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            RecipeSearchBar(state = searchBarState)
                        }

                        item {
                            RecipeTagsFilter(state = tagsFilterState)
                        }

                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        items(
                            items = uiState.recipes,
                            key = { it.id }
                        ) { recipe ->
                            val cardState = rememberRecipeCardState(
                                recipe = recipe,
                                onClick = { viewModel.onEvent(RecipeListEvent.OnRecipeClick(recipe.id)) },
                                onFavoriteClick = { /* TODO: Toggle favorite */ }
                            )
                            RecipeCard(state = cardState)
                        }

                        if (uiState.isLoadingMore) {
                            item {
                                RecipeListLoading()
                            }
                        }
                    }
                }
            }
        }
    }
}
