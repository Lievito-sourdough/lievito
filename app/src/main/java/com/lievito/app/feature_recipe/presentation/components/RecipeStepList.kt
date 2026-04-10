package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.RecipeStep

/**
 * State holder for a single recipe step item.
 *
 * @property step The step to display
 * @property stepNumber The step number (1-indexed)
 * @property isActive Whether this step is currently being viewed/edited
 */
data class RecipeStepItemState(
    val step: RecipeStep,
    val stepNumber: Int,
    val isActive: Boolean = false
)

/**
 * Creates a RecipeStepItemState.
 *
 * @param step The step to display
 * @param stepNumber The step number
 * @param isActive Whether this step is active
 */
@Composable
fun rememberRecipeStepItemState(
    step: RecipeStep,
    stepNumber: Int,
    isActive: Boolean = false
): RecipeStepItemState = RecipeStepItemState(
    step = step,
    stepNumber = stepNumber,
    isActive = isActive
)

/**
 * Composable for displaying a single recipe step.
 *
 * TODO: Implement design
 * - Step number badge/circle
 * - Step title if available
 * - Step description/instructions
 * - Optional duration/timer display
 * - Active state styling
 *
 * @param state The step item state
 * @param modifier Optional modifier
 */
@Composable
fun RecipeStepItem(
    state: RecipeStepItemState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Card or row layout
    // - Step number in circle/badge
    // - Title text if step.title != null
    // - Description text
    // - Timer button if step.duration != null
    // - Highlight if isActive
}

/**
 * Composable for displaying a list of recipe steps.
 *
 * TODO: Implement design
 * - Section header "Instructions" or "Steps"
 * - Step counter (e.g., "Step 1 of 5")
 * - List of RecipeStepItem composables
 * - Optional progress indicator
 *
 * @param steps List of recipe steps
 * @param modifier Optional modifier
 */
@Composable
fun RecipeStepList(
    steps: List<RecipeStep>,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - LazyColumn for steps
    // - Visual numbering
    // - Optional: timer integration per step
}
