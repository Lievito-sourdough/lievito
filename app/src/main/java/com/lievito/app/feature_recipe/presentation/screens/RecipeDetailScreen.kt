package com.lievito.app.feature_recipe.presentation.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.lievito.app.R
import com.lievito.app.R.drawable.ic_arrow_back
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.presentation.components.InteractiveRatingStars
import com.lievito.app.feature_recipe.presentation.components.RecipeDetailHeader
import com.lievito.app.feature_recipe.presentation.components.displayName
import com.lievito.app.feature_recipe.presentation.contract.RatingState
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeDetailIntent
import com.lievito.app.feature_recipe.presentation.viewmodel.RecipeDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    modifier: Modifier = Modifier,
    viewModel: RecipeDetailViewModel,
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onBakeClick: (String) -> Unit,
    onBakeSourdough: ((String) -> Unit)? = null,
    onBrowseRecipes: ((RecipeType) -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showRatingSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(showRatingSnackbar) {
        if (showRatingSnackbar) {
            snackbarHostState.showSnackbar("Rating submitted!")
            showRatingSnackbar = false
        }
    }

    fun onRatingSubmit(rating: Int) {
        viewModel.onEvent(RecipeDetailEvent.OnRatingSelected(rating))
        showRatingSnackbar = true
    }

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is RecipeDetailIntent.NavigateBack -> onBackClick()
                is RecipeDetailIntent.NavigateToEdit -> onEditClick(intent.recipeId)
                is RecipeDetailIntent.NavigateToAuthorProfile -> {}
                is RecipeDetailIntent.ShareRecipe -> {
                    uiState.recipe?.let { recipe ->
                        // TODO: Update to use https://lievito.app/recipe/{id} once hosting is set up for App Links
                        val shareUrl = "lievito://recipe/${recipe.id}"
                        val shareText =
                            "Check out this ${recipe.recipeType.displayName()} recipe: ${recipe.name}\n$shareUrl"
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Share Recipe")
                        shareIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(shareIntent)
                    }
                }

                is RecipeDetailIntent.DeleteConfirmed -> onBackClick()
            }
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(uiState.recipe?.name ?: "Recipe") },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.onEvent(RecipeDetailEvent.OnBackClick) },
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            painter = painterResource(ic_arrow_back),
                            contentDescription = "Navigate back"
                        )
                    }
                },
                actions = {
                    uiState.recipe?.let { recipe ->
                        TextButton(
                            onClick = { viewModel.onEvent(RecipeDetailEvent.OnShareClick) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_share),
                                contentDescription = "Share recipe",
                            )
                        }
                    }
                    if (viewModel.isCurrentUserAuthor) {
                        TextButton(
                            onClick = { viewModel.onEvent(RecipeDetailEvent.OnEditClick) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = "Edit recipe",
                            )
                        }
                        TextButton(
                            onClick = { viewModel.onEvent(RecipeDetailEvent.OnDeleteClick) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                painter= painterResource(R.drawable.ic_delete),
                                tint= MaterialTheme.colorScheme.error,
                                contentDescription = "Delete recipe",
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            uiState.recipe?.let { recipe ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 0.dp)
                ) {
                    if (onBrowseRecipes != null) {
                        OutlinedButton(
                            onClick = { onBrowseRecipes(recipe.recipeType) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Browse ${recipe.recipeType.displayName()} recipes")
                        }
                    }
                    Button(
                        onClick = {
                            when (recipe.recipeType) {
                                RecipeType.SOURDOUGH -> {
                                    onBakeSourdough?.invoke(recipe.id) ?: onBakeClick(recipe.id)
                                }

                                RecipeType.STARTER -> {}
                                RecipeType.BREAD -> {
                                    onBakeClick(recipe.id)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when (recipe.recipeType) {
                                RecipeType.STARTER -> "Create starter"
                                RecipeType.SOURDOUGH -> "Bake sourdough"
                                RecipeType.BREAD -> "Bake bread"
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        val currentRecipe = uiState.recipe
        val currentError = uiState.error
        val currentImageIndex = uiState.currentImageIndex

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading && currentRecipe == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                currentError != null && currentRecipe == null -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = currentError,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        TextButton(onClick = { viewModel.onEvent(RecipeDetailEvent.OnBackClick) }) {
                            Text("Go Back")
                        }
                    }
                }

                currentRecipe != null -> {
                    val ratingValue = when (val state = uiState.ratingState) {
                        is RatingState.Rated -> state.value
                        else -> null
                    }
                    val isRatingLoading = uiState.ratingState is RatingState.Loading

                    RecipeDetailHeader(
                        recipe = currentRecipe,
                        currentImageIndex = currentImageIndex,
                        onImagePageChanged = {
                            viewModel.onEvent(RecipeDetailEvent.OnImagePageChanged(it))
                        },
                        onRatingSelected = if (!viewModel.isCurrentUserAuthor) {
                            { rating -> onRatingSubmit(rating) }
                        } else null,
                        isRatingLoading = isRatingLoading
                    )
                }
            }
        }
    }

    if (uiState.showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { viewModel.onEvent(RecipeDetailEvent.OnCancelDelete) },
            title = { Text("Delete Recipe") },
            text = { Text("Are you sure you want to delete this recipe? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onEvent(RecipeDetailEvent.OnConfirmDelete) }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onEvent(RecipeDetailEvent.OnCancelDelete) }) {
                    Text("Cancel")
                }
            }
        )
    }
}
