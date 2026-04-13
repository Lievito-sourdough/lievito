package com.lievito.app.feature_recipe.presentation.contract

import android.net.Uri
import com.lievito.app.feature_recipe.domain.model.FlourType
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.model.StepType
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.model.UserRef

enum class RecipeFormStep(val title: String) {
    TYPE("Recipe Type"),
    INFO("Basic Info"),
    INGREDIENTS("Ingredients"),
    STEPS("Steps"),
    IMAGES("Images"),
    PREVIEW("Preview")
}

/**
 * UI State for Create/Edit Recipe screens.
 *
 * @property recipeId Recipe ID (null for create, non-null for edit)
 * @property name Recipe name
 * @property description Recipe description
 * @property images List of recipe images
 * @property recipeType Type of recipe (STARTER, SOURDOUGH, BREAD)
 * @property flourType Type of flour used in recipe
 * @property baseYield Yield count
 * @property ingredients List of ingredients
 * @property steps List of steps
 * @property selectedTags Selected tag IDs
 * @property availableTags All available tags
 * @property isLoading Whether saving is in progress
 * @property isSaving Whether save is in progress
 * @property error Error message if any
 * @property nameError Validation error for name
 */
data class RecipeFormUiState(
    val recipeId: String? = null,
    val name: String = "",
    val description: String = "",
    val images: List<RecipeImage> = emptyList(),
    val recipeType: RecipeType = RecipeType.BREAD,
    val flourType: FlourType? = null,
    val baseYield: Int = 1,
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<RecipeStep> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val availableTags: List<Tag> = emptyList(),
    val author: UserRef? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val nameError: String? = null
) {
    val isEditMode: Boolean get() = recipeId != null
    val isValid: Boolean get() = name.isNotBlank() && nameError == null

    val calculatedPrepTime: Int
        get() = steps.filter { it.stepType == StepType.PREP }.sumOf { it.durationMinutes ?: 0 }

    val calculatedFermentTime: Int
        get() = steps.filter { it.stepType == StepType.FERMENT }.sumOf { it.durationMinutes ?: 0 }

    val calculatedBakeTime: Int
        get() = steps.filter { it.stepType == StepType.BAKE }.sumOf { it.durationMinutes ?: 0 }

    val calculatedTotalTime: Int
        get() = steps.sumOf { it.durationMinutes ?: 0 }

    val showYieldField: Boolean
        get() = recipeType != RecipeType.STARTER

    val showFlourTypeField: Boolean
        get() = recipeType != RecipeType.STARTER

    val showBakeField: Boolean
        get() = recipeType == RecipeType.SOURDOUGH || recipeType == RecipeType.BREAD

    val hasAtLeastOneIngredient: Boolean
        get() = ingredients.any { it.name.isNotBlank() }

    val hasAtLeastOneStep: Boolean
        get() = steps.any { it.instruction.isNotBlank() }

    val isTypeSelected: Boolean
        get() = true // Recipe type is always selected (defaults to BREAD)
}

/**
 * User events for Create/Edit Recipe screens.
 */
sealed class RecipeFormEvent {
    data class OnNameChange(val name: String) : RecipeFormEvent()
    data class OnDescriptionChange(val description: String) : RecipeFormEvent()
    data class OnRecipeTypeChange(val recipeType: RecipeType) : RecipeFormEvent()
    data class OnFlourTypeChange(val flourType: FlourType?) : RecipeFormEvent()
    data class OnYieldChange(val yield: Int) : RecipeFormEvent()
    data class OnIngredientsChange(val ingredients: List<Ingredient>) : RecipeFormEvent()
    data class OnStepsChange(val steps: List<RecipeStep>) : RecipeFormEvent()
    data class OnTagToggle(val tagId: String) : RecipeFormEvent()
    data object OnSave : RecipeFormEvent()
    data object OnCancel : RecipeFormEvent()
    data object OnAddImage : RecipeFormEvent()
    data class OnRemoveImage(val image: RecipeImage) : RecipeFormEvent()
    data class OnReorderImages(val from: Int, val to: Int) : RecipeFormEvent()
    data class OnSetPendingImages(val images: List<Uri>, val stepImages: Map<Int, Uri> = emptyMap()) : RecipeFormEvent()
}

/**
 * Side effects/intents for Create/Edit Recipe screens.
 */
sealed class RecipeFormIntent {
    data object NavigateBack : RecipeFormIntent()
    data class SaveSuccess(val recipeId: String) : RecipeFormIntent()
    data class ShowError(val message: String) : RecipeFormIntent()
}
