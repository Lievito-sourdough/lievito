package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.RecipeStep

/**
 * State holder for step input component.
 *
 * @property step The step being edited
 * @property stepNumber The step number (1-indexed)
 * @property onStepChange Callback when step changes
 * @property onDelete Callback when step is deleted
 * @property onMoveUp Callback when step moves up
 * @property onMoveDown Callback when step moves down
 */
data class StepInputState(
    val step: RecipeStep,
    val stepNumber: Int,
    val onStepChange: (RecipeStep) -> Unit,
    val onDelete: () -> Unit,
    val onMoveUp: () -> Unit,
    val onMoveDown: () -> Unit,
    val isEditable: Boolean = true
)

/**
 * Creates a StepInputState.
 *
 * @param step The step being edited
 * @param stepNumber The step number
 * @param onStepChange Callback when step changes
 * @param onDelete Callback when step is deleted
 * @param onMoveUp Callback to move step up
 * @param onMoveDown Callback to move step down
 */
@Composable
fun rememberStepInputState(
    step: RecipeStep,
    stepNumber: Int,
    onStepChange: (RecipeStep) -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit = {},
    onMoveDown: () -> Unit = {}
): StepInputState = StepInputState(
    step = step,
    stepNumber = stepNumber,
    onStepChange = onStepChange,
    onDelete = onDelete,
    onMoveUp = onMoveUp,
    onMoveDown = onMoveDown
)

/**
 * Composable for editing a single recipe step.
 *
 * TODO: Implement design
 * - Step number badge
 * - TextField for title (optional)
 * - TextField for instruction
 * - TextField for duration (minutes)
 * - Image picker for step image
 * - Delete button
 * - Reorder buttons (up/down)
 *
 * @param state The step input state
 * @param modifier Optional modifier
 */
@Composable
fun StepInput(
    state: StepInputState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Card layout
    // - Step number badge
    // - TextField for title
    // - TextField for instruction
    // - TextField for duration
    // - Button to add image
    // - IconButtons for delete/reorder
}

/**
 * Composable for managing a list of steps with add/remove/reorder.
 *
 * TODO: Implement design
 * - "Add Step" button
 * - LazyColumn of StepInput composables
 * - Drag handles for reordering
 * - Auto-numbering
 *
 * @param steps Current list of steps
 * @param onStepsChange Callback when steps list changes
 * @param modifier Optional modifier
 */
@Composable
fun StepInputList(
    steps: List<RecipeStep>,
    onStepsChange: (List<RecipeStep>) -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - LazyColumn with StepInput items
    // - "Add Step" button at bottom
    // - Reorder handles
}
