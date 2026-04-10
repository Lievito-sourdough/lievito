package com.lievito.app.feature_recipe.presentation.screens

import android.content.Intent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.presentation.components.IngredientList
import com.lievito.app.feature_recipe.presentation.components.RecipeAuthorChip
import com.lievito.app.feature_recipe.presentation.components.RecipeStepList
import com.lievito.app.feature_recipe.presentation.components.RecipeTagsFilter
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeAuthorChipState
import com.lievito.app.feature_recipe.presentation.components.rememberRecipeTagsFilterState
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailIntent
import com.lievito.app.feature_recipe.presentation.viewmodel.RecipeDetailViewModel

/**
 * Screen for displaying full recipe details.
 *
 * TODO: Implement actual design
 * - Recipe title and metadata
 * - Pull-to-refresh
 *
 * @param viewModel The ViewModel for this screen
 * @param onBackClick Callback when back is clicked
 * @param onEditClick Callback when edit is clicked
 * @param modifier Optional modifier
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RecipeDetailScreen(
    viewModel: RecipeDetailViewModel,
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is RecipeDetailIntent.NavigateBack -> onBackClick()
                is RecipeDetailIntent.NavigateToEdit -> onEditClick(intent.recipeId)
                is RecipeDetailIntent.NavigateToAuthorProfile -> {
                    // TODO: Navigate to author profile
                }
                is RecipeDetailIntent.ShareRecipe -> {
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "Check out this recipe: ${intent.recipe.name}")
                        type = "text/plain"
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share recipe"))
                }
                is RecipeDetailIntent.DeleteConfirmed -> onBackClick()
            }
        }
    }

    val recipe = uiState.recipe

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(recipe?.name ?: "Recipe") },
                navigationIcon = {
                    TextButton(onClick = { viewModel.onEvent(RecipeDetailEvent.OnBackClick) }) {
                        Text("<") // TODO: Replace with back arrow icon
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.onEvent(RecipeDetailEvent.OnEditClick) }) {
                        Text("Edit")
                    }
                    TextButton(onClick = { viewModel.onEvent(RecipeDetailEvent.OnDeleteClick) }) {
                        Text("Del")
                    }
                    TextButton(onClick = { viewModel.onEvent(RecipeDetailEvent.OnShareClick) }) {
                        Text("Share")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && recipe == null -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null && recipe == null -> {
                    Text(
                        text = uiState.error ?: "Error loading recipe",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                recipe != null -> {
                    RecipeDetailContent(
                        recipe = recipe,
                        currentImageIndex = uiState.currentImageIndex,
                        onImagePageChanged = { viewModel.onEvent(RecipeDetailEvent.OnImagePageChanged(it)) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RecipeDetailContent(
    recipe: Recipe,
    currentImageIndex: Int,
    onImagePageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState())
    ) {
        // Image carousel using HorizontalPager
        if (recipe.images.isNotEmpty()) {
            val pagerState = rememberPagerState(
                initialPage = currentImageIndex,
                pageCount = { recipe.images.size }
            )
            
            LaunchedEffect(pagerState.currentPage) {
                onImagePageChanged(pagerState.currentPage)
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) { page ->
                // TODO: Load image with Coil/AsyncImage
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Image ${page + 1}")
                }
            }

            if (recipe.images.size > 1) {
                TabRow(
                    selectedTabIndex = pagerState.currentPage
                ) {
                    repeat(recipe.images.size) { index ->
                        Tab(
                            selected = pagerState.currentPage == index,
                            onClick = { /* pager handles this */ },
                            text = null
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Recipe title
        Text(
            text = recipe.name,
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Author chip
        recipe.author?.let { author ->
            val authorState = rememberRecipeAuthorChipState(
                author = author,
                onClick = { /* TODO: Navigate to author profile */ }
            )
            RecipeAuthorChip(
                state = authorState,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tags filter (for display)
        if (recipe.tags.isNotEmpty()) {
            val tagsFilterState = rememberRecipeTagsFilterState(
                availableTags = recipe.tags,
                selectedTags = emptySet(),
                onTagToggle = { }
            )
            RecipeTagsFilter(
                state = tagsFilterState,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Description
        recipe.description?.let { description ->
            Text(
                text = description,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Time info
        if (recipe.totalTimeMinutes > 0) {
            Text(
                text = "Total time: ${recipe.totalTimeMinutes} min",
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Yield
        Text(
            text = "Yield: ${recipe.baseYield}",
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Ingredients
        if (recipe.ingredients.isNotEmpty()) {
            IngredientList(
                ingredients = recipe.ingredients,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Steps
        if (recipe.steps.isNotEmpty()) {
            RecipeStepList(
                steps = recipe.steps,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
