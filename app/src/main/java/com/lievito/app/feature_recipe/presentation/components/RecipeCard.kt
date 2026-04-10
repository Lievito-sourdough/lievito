package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.Recipe

/**
 * State holder for recipe card component.
 *
 * @property recipe The recipe to display
 * @property onClick Callback when card is clicked
 * @property onFavoriteClick Callback when favorite button is clicked
 */
data class RecipeCardState(
    val recipe: Recipe,
    val onClick: () -> Unit,
    val onFavoriteClick: () -> Unit
)

/**
 * Creates a RecipeCardState.
 *
 * @param recipe The recipe to display
 * @param onClick Callback when card is clicked
 * @param onFavoriteClick Callback when favorite button is clicked
 */
@Composable
fun rememberRecipeCardState(
    recipe: Recipe,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
): RecipeCardState = RecipeCardState(
    recipe = recipe,
    onClick = onClick,
    onFavoriteClick = onFavoriteClick
)

/**
 * Composable for displaying a recipe card in a list.
 *
 * TODO: Implement actual design
 * - Card layout with image, title, author, tags
 * - Favorite button
 * - Swipe actions if applicable
 *
 * @param state The recipe card state from rememberRecipeCardState()
 * @param modifier Optional modifier
 */
@Composable
fun RecipeCard(
    state: RecipeCardState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Card with rounded corners
    // - Image (first image or placeholder)
    // - Title and description
    // - Author chip
    // - Tags row
    // - Favorite icon button
}
