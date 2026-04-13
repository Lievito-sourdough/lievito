package com.lievito.app.feature_recipe.domain.model

enum class StepType(val displayName: String) {
    PREP("Prep"),
    FERMENT("Ferment"),
    BAKE("Bake"),
    OTHER("Other")
}

/**
 * Data class for a recipe step.
 * @param id unique identifier for the step
 * @param stepNumber order of the step in the recipe
 * @param title optional title for the step
 * @param instruction instruction for the step
 * @param durationMinutes optional time estimate for the step
 * @param imageUrl optional visual aid for the step
 * @param stepType type of step for time calculation
 */
data class RecipeStep(
    val id: String,
    val stepNumber: Int,
    val title: String?,
    val instruction: String,
    val durationMinutes: Int?,
    val imageUrl: String?,
    val stepType: StepType = StepType.OTHER
)
