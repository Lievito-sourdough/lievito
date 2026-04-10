package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Composable for empty state when no recipes are found.
 *
 * TODO: Implement design
 * - Illustration or icon
 * - Message text
 * - Optional action button (e.g., "Create your first recipe")
 *
 * @param modifier Optional modifier
 */
@Composable
fun RecipeListEmpty(
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Column with centered content
    // - Icon or illustration
    // - "No recipes found" text
    // - Optional: "Create Recipe" button
}

/**
 * Composable for loading state while fetching recipes.
 *
 * TODO: Implement design
 * - Loading indicator (CircularProgressIndicator)
 * - Optional skeleton loading for cards
 *
 * @param modifier Optional modifier
 */
@Composable
fun RecipeListLoading(
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Centered CircularProgressIndicator
    // - Or: LazyColumn with shimmer/skeleton cards
}

/**
 * Composable for error state when fetching recipes fails.
 *
 * TODO: Implement design
 * - Error icon
 * - Error message
 * - Retry button
 *
 * @param message Error message to display
 * @param onRetry Callback to retry
 * @param modifier Optional modifier
 */
@Composable
fun RecipeListError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Column with error icon/message
    // - Retry button
}
