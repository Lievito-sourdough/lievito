package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.Ingredient

/**
 * State holder for a single ingredient item.
 *
 * @property ingredient The ingredient to display
 * @property bakerPercentage Optional baker's percentage (flour-based)
 * @property showAsList Whether to show in list format (vs grid)
 */
data class IngredientItemState(
    val ingredient: Ingredient,
    val bakerPercentage: Float? = null,
    val showAsList: Boolean = true
)

/**
 * Creates an IngredientItemState.
 *
 * @param ingredient The ingredient to display
 * @param bakerPercentage Optional baker's percentage
 */
@Composable
fun rememberIngredientItemState(
    ingredient: Ingredient,
    bakerPercentage: Float? = null
): IngredientItemState = IngredientItemState(
    ingredient = ingredient,
    bakerPercentage = bakerPercentage
)

/**
 * Composable for displaying a single ingredient item.
 *
 * TODO: Implement design
 * - Name, amount with unit (g/ml)
 * - Baker's percentage if available
 * - Swipe to edit/delete if editable
 *
 * @param state The ingredient item state
 * @param modifier Optional modifier
 */
@Composable
fun IngredientItem(
    state: IngredientItemState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Row with name and amount
    // - Percentage badge if bakerPercentage != null
    // - Unit display (g, ml, tsp, etc.)
}

/**
 * Composable for displaying a list of ingredients.
 *
 * TODO: Implement design
 * - Section header "Ingredients"
 * - Total weight summary
 * - List of IngredientItem composables
 *
 * @param ingredients List of ingredients to display
 * @param modifier Optional modifier
 */
@Composable
fun IngredientList(
    ingredients: List<Ingredient>,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - LazyColumn or Column for ingredients
    // - Optional: group by category if ingredients have categories
}
