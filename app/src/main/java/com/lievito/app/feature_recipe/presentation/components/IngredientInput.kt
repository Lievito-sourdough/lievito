package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.Ingredient

/**
 * State holder for ingredient input component.
 *
 * @property ingredient The ingredient being edited (null for new)
 * @property onIngredientChange Callback when ingredient changes
 * @property onDelete Callback when ingredient is deleted
 * @property onMoveUp Callback when ingredient moves up
 * @property onMoveDown Callback when ingredient moves down
 */
data class IngredientInputState(
    val ingredient: Ingredient?,
    val onIngredientChange: (Ingredient) -> Unit,
    val onDelete: () -> Unit,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit,
    val isEditable: Boolean = true
)

/**
 * Creates an IngredientInputState.
 *
 * @param ingredient The ingredient being edited
 * @param onIngredientChange Callback when ingredient changes
 * @param onDelete Callback when ingredient is deleted
 * @param onMoveUp Callback to move ingredient up
 * @param onMoveDown Callback to move ingredient down
 */
@Composable
fun rememberIngredientInputState(
    ingredient: Ingredient,
    onIngredientChange: (Ingredient) -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {}
): IngredientInputState = IngredientInputState(
    ingredient = ingredient,
    onIngredientChange = onIngredientChange,
    onDelete = onDelete,
    onMoveUp = onMoveUp,
    onMoveDown = onMoveDown
)

/**
 * Composable for editing a single ingredient.
 *
 * TODO: Implement design
 * - TextField for name
 * - TextField for amount (grams)
 * - TextField for amount (ml)
 * - TextField for percentage
 * - Checkbox for isFlexible
 * - Delete button
 * - Reorder buttons (up/down)
 *
 * @param state The ingredient input state
 * @param modifier Optional modifier
 */
@Composable
fun IngredientInput(
    state: IngredientInputState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Row or Card layout
    // - TextField for name
    // - TextField for grams
    // - TextField for ml
    // - TextField for percentage
    // - Switch for isFlexible
    // - IconButtons for delete/reorder
}

/**
 * Composable for managing a list of ingredients with add/remove/reorder.
 *
 * TODO: Implement design
 * - "Add Ingredient" button
 * - LazyColumn of IngredientInput composables
 * - Drag handles for reordering
 * - Delete confirmation
 *
 * @param ingredients Current list of ingredients
 * @param onIngredientsChange Callback when ingredients list changes
 * @param modifier Optional modifier
 */
@Composable
fun IngredientInputList(
    ingredients: List<Ingredient>,
    onIngredientsChange: (List<Ingredient>) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - LazyColumn with IngredientInput items
    // - "Add Ingredient" button at bottom
    // - Reorder handles
}
