package com.lievito.app.feature_baking.presentation.contract

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeStep

/**
 * Data class representing the state of the baking session screen.
 */
data class BakingSessionUiState(
    val baking: Baking? = null,
    val recipe: Recipe? = null,
    val currentStepIndex: Int = 0,
    val completedSteps: Set<Int> = emptySet(),
    val timerSeconds: Int? = null,
    val timerInitialSeconds: Int = 0,
    val isTimerRunning: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isCompleted: Boolean = false,
) {
    val currentStep: RecipeStep?
        get() = recipe?.sortedSteps?.getOrNull(currentStepIndex)

    val totalSteps: Int
        get() = recipe?.sortedSteps?.size ?: 0

    val isLastStep: Boolean
        get() = currentStepIndex >= totalSteps - 1

    val isStepCompleted: Boolean
        get() = completedSteps.contains(currentStepIndex)

    val progressPercent: Float
        get() = if (totalSteps > 0) completedSteps.size.toFloat() / totalSteps else 0f

    val isSourdough: Boolean
        get() = baking?.starterId != null

    val scaledIngredients: List<Ingredient>
        get() {
            val r = recipe ?: return emptyList()
            val b = baking ?: return r.ingredients
            if (r.baseYield == 0) return r.ingredients
            val ratio = b.portions / r.baseYield
            return r.ingredients.map { ing ->
                if (ing.isFlexible) {
                    ing
                } else {
                    ing.copy(
                        grams = ing.grams?.let { it * ratio },
                        milliliters = ing.milliliters?.let { it * ratio }
                    )
                }
            }
        }
}

/**
 * Sealed class representing the different events that can occur in the baking session screen.
 */
sealed class BakingSessionEvent {
    data object OnTimerTick : BakingSessionEvent()
    data object OnTimerComplete : BakingSessionEvent()
    data object OnNextStep : BakingSessionEvent()
    data object OnPreviousStep : BakingSessionEvent()
    data object OnCompleteBaking : BakingSessionEvent()
    data object OnCompleteStarter : BakingSessionEvent()
    data object OnViewOverview : BakingSessionEvent()
    data object OnToggleStepComplete : BakingSessionEvent()
    data class OnPortionsChanged(val portions: Float) : BakingSessionEvent()
    data class OnStartTimer(val seconds: Int) : BakingSessionEvent()
    data object OnPauseTimer : BakingSessionEvent()
    data object OnResumeTimer : BakingSessionEvent()
    data object OnResetTimer : BakingSessionEvent()
}

/**
 * Sealed class representing the different intents that can occur in the baking session screen.
 */
sealed class BakingSessionIntent {
    data object NavigateBack : BakingSessionIntent()
    data object NavigateHome : BakingSessionIntent()
    data object ShowOverview : BakingSessionIntent()
    data class NavigateToCreateStarter(val recipeId: String) : BakingSessionIntent()
}
