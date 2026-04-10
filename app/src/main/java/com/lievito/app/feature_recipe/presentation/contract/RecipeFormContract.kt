package com.lievito.app.feature_recipe.presentation.contract

import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.Tag

/**
 * UI State for Create/Edit Recipe screens.
 *
 * @property recipeId Recipe ID (null for create, non-null for edit)
 * @property name Recipe name
 * @property description Recipe description
 * @property images List of recipe images
 * @property prepTimeMinutes Preparation time
 * @property bakeTimeMinutes Bake time
 * @property restTimeMinutes Rest/proof time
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
    val prepTimeMinutes: Int? = null,
    val bakeTimeMinutes: Int? = null,
    val restTimeMinutes: Int? = null,
    val baseYield: Int = 1,
    val ingredients: List<Ingredient> = emptyList(),
    val steps: List<RecipeStep> = emptyList(),
    val selectedTags: Set<String> = emptySet(),
    val availableTags: List<Tag> = emptyList(),
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val nameError: String? = null
) {
    val isEditMode: Boolean get() = recipeId != null
    val isValid: Boolean get() = name.isNotBlank() && nameError == null
}

/**
 * User events for Create/Edit Recipe screens.
 */
sealed class RecipeFormEvent {
    data class OnNameChange(val name: String) : RecipeFormEvent()
    data class OnDescriptionChange(val description: String) : RecipeFormEvent()
    data class OnPrepTimeChange(val minutes: Int?) : RecipeFormEvent()
    data class OnBakeTimeChange(val minutes: Int?) : RecipeFormEvent()
    data class OnRestTimeChange(val minutes: Int?) : RecipeFormEvent()
    data class OnYieldChange(val yield: Int) : RecipeFormEvent()
    data class OnIngredientsChange(val ingredients: List<Ingredient>) : RecipeFormEvent()
    data class OnStepsChange(val steps: List<RecipeStep>) : RecipeFormEvent()
    data class OnTagToggle(val tagId: String) : RecipeFormEvent()
    data object OnSave : RecipeFormEvent()
    data object OnCancel : RecipeFormEvent()
    data object OnAddImage : RecipeFormEvent()
    data class OnRemoveImage(val image: RecipeImage) : RecipeFormEvent()
    data class OnReorderImages(val from: Int, val to: Int) : RecipeFormEvent()
}

/**
 * Side effects/intents for Create/Edit Recipe screens.
 */
sealed class RecipeFormIntent {
    data object NavigateBack : RecipeFormIntent()
    data class SaveSuccess(val recipeId: String) : RecipeFormIntent()
    data class ShowError(val message: String) : RecipeFormIntent()
}
