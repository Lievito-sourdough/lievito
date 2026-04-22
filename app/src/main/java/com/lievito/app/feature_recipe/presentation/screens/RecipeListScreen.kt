package com.lievito.app.feature_recipe.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.R.drawable.ic_add
import com.lievito.app.R.drawable.ic_arrow_back
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.presentation.components.RecipeCard
import com.lievito.app.feature_recipe.presentation.components.RecipeListError
import com.lievito.app.feature_recipe.presentation.components.RecipeSearchBar
import com.lievito.app.feature_recipe.presentation.components.RecipeTagsFilter
import com.lievito.app.feature_recipe.presentation.components.RecipeTypeFilter
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeCardState
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeTagsFilterState
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeTypeFilterState
import com.lievito.app.feature_recipe.presentation.contract.RecipeListEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeListUiState
import com.lievito.app.feature_recipe.presentation.contract.RecipeSortOrder
import com.lievito.app.feature_recipe.presentation.viewmodel.RecipeListViewModel
import java.time.Instant

private fun createPreviewRecipe(
    id: String = "preview-id",
    name: String = "Preview Recipe",
    recipeType: RecipeType = RecipeType.BREAD
): Recipe = Recipe(
    id = id,
    author = null,
    name = name,
    description = null,
    images = emptyList(),
    isOfficial = false,
    recipeType = recipeType,
    flourType = null,
    prepTimeMinutes = null,
    bakeTimeMinutes = null,
    restTimeMinutes = null,
    baseYield = 1,
    rating = null,
    ingredients = emptyList(),
    steps = emptyList(),
    tags = emptyList(),
    createdAt = Instant.now(),
    updatedAt = Instant.now()
)

private class RecipeListUiStateProvider :
    androidx.compose.ui.tooling.preview.PreviewParameterProvider<RecipeListUiState> {
    override val values: Sequence<RecipeListUiState> = sequenceOf(
        RecipeListUiState(),
        RecipeListUiState(isLoading = true),
        RecipeListUiState(
            recipes = listOf(
                createPreviewRecipe(
                    id = "1",
                    name = "Sourdough Bread",
                    recipeType = RecipeType.SOURDOUGH
                ),
                createPreviewRecipe(id = "2", name = "Rye Bread", recipeType = RecipeType.BREAD)
            ),
            filters = RecipeFilters()
        ),
        RecipeListUiState(error = "Failed to load recipes"),
        RecipeListUiState(
            recipes = listOf(
                createPreviewRecipe(id = "1", name = "My Starter", recipeType = RecipeType.STARTER)
            ),
            filters = RecipeFilters(recipeType = RecipeType.STARTER),
            availableTags = listOf(Tag("1", "Whole Grain"), Tag("2", "Sourdough"))
        )
    )
}

@androidx.compose.ui.tooling.preview.PreviewLightDark
@Composable
private fun PreviewStates(
    @androidx.compose.ui.tooling.preview.PreviewParameter(RecipeListUiStateProvider::class) uiState: RecipeListUiState
) {
    com.lievito.app.core.util.Preview {
        RecipeListScreenContent(
            uiState = uiState,
            onRecipeClick = {},
            onCreateClick = {},
            onEvent = {}
        )
    }
}

@Composable
fun RecipeListScreen(
    onRecipeClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    onBackClick: (() -> Unit)? = null,
    initialRecipeType: RecipeType? = null,
    onBakeClick: ((String) -> Unit)? = null,
    viewModel: RecipeListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(initialRecipeType) {
        initialRecipeType?.let {
            viewModel.onEvent(RecipeListEvent.OnRecipeTypeToggle(it))
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is RecipeListIntent.NavigateToDetail -> onRecipeClick(intent.recipeId)
                is RecipeListIntent.NavigateToCreate -> onCreateClick()
            }
        }
    }

    RecipeListScreenContent(
        uiState = uiState,
        onRecipeClick = { viewModel.onEvent(RecipeListEvent.OnRecipeClick(it)) },
        onCreateClick = { viewModel.onEvent(RecipeListEvent.OnCreateClick) },
        onEvent = viewModel::onEvent,
        onBackClick = onBackClick,
        onBakeClick = onBakeClick,
        isCurrentUserAuthor = { viewModel.isCurrentUserAuthor(it) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeListScreenContent(
    modifier: Modifier = Modifier,
    uiState: RecipeListUiState,
    onRecipeClick: (String) -> Unit,
    onCreateClick: () -> Unit,
    onEvent: (RecipeListEvent) -> Unit,
    onBackClick: (() -> Unit)? = null,
    isCurrentUserAuthor: ((String?) -> Boolean)? = null,
    onBakeClick: ((String) -> Unit)? = null,
) {
    val searchQuery = uiState.filters.searchQuery ?: ""

    val tagsFilterState = rememberRecipeTagsFilterState(
        availableTags = uiState.availableTags,
        selectedTags = uiState.filters.tags.toSet(),
        onTagToggle = { tagId ->
            onEvent(RecipeListEvent.OnTagToggle(tagId))
        }
    )

    val typeFilterState = rememberRecipeTypeFilterState(
        selectedType = uiState.filters.recipeType,
        onTypeToggle = { type ->
            onEvent(RecipeListEvent.OnRecipeTypeToggle(type))
        }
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
            onEvent(RecipeListEvent.OnLoadMore)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Recipes") },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(
                            onClick = onBackClick,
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
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateClick) {
                Icon(
                    painter = painterResource(ic_add),
                    contentDescription = "Create recipe"
                )
            }
        }
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onEvent(RecipeListEvent.OnRefresh) },
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(
                    ) {
                        RecipeSearchBar(
                            query = searchQuery,
                            onQueryChange = { onEvent(RecipeListEvent.OnSearchQueryChange(it)) },
                            onSearch = { onEvent(RecipeListEvent.OnSearchQueryChange(searchQuery)) }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.sortOrder == RecipeSortOrder.NEWEST,
                                onClick = {
                                    onEvent(
                                        RecipeListEvent.OnSortOrderChange(
                                            RecipeSortOrder.NEWEST
                                        )
                                    )
                                },
                                label = { Text("Newest") }
                            )
                            FilterChip(
                                selected = uiState.sortOrder == RecipeSortOrder.POPULAR,
                                onClick = {
                                    onEvent(
                                        RecipeListEvent.OnSortOrderChange(
                                            RecipeSortOrder.POPULAR
                                        )
                                    )
                                },
                                label = { Text("Popular") }
                            )
                        }

                        RecipeTypeFilter(state = typeFilterState)
                        RecipeTagsFilter(state = tagsFilterState)
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }

                if (uiState.error != null) {
                    item {
                        RecipeListError(
                            message = uiState.error,
                            onRetry = { onEvent(RecipeListEvent.OnRefresh) }
                        )
                    }
                } else if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                } else if (uiState.recipes.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No recipes found",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(
                        items = uiState.recipes,
                        key = { it.id }
                    ) { recipe ->
                        val isAuthor = isCurrentUserAuthor?.invoke(recipe.author?.userId) ?: false
                        val cardState = rememberRecipeCardState(
                            recipe = recipe,
                            isCurrentUserAuthor = isAuthor,
                            onClick = { onRecipeClick(recipe.id) },
                            onFavoriteClick = { /* TODO: Toggle favorite */ },
                            onBakeClick = { onBakeClick?.invoke(recipe.id) }
                        )
                        RecipeCard(state = cardState)
                    }
                }

                if (uiState.isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
