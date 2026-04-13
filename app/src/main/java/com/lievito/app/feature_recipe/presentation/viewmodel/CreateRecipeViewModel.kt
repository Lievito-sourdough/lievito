package com.lievito.app.feature_recipe.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.domain.model.UploadImageResult
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.usecase.CreateRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetCurrentUserProfileUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_recipe.domain.usecase.UploadRecipeImageUseCase
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CreateRecipeViewModel @Inject constructor(
    private val createRecipeUseCase: CreateRecipeUseCase,
    private val getTagsUseCase: GetTagsUseCase,
    private val uploadImageUseCase: UploadRecipeImageUseCase,
    private val getCurrentUserProfileUseCase: GetCurrentUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeFormUiState())
    val uiState: StateFlow<RecipeFormUiState> = _uiState.asStateFlow()

    private val _intent = Channel<RecipeFormIntent>(Channel.BUFFERED)
    val intent = _intent.receiveAsFlow()

    private var pendingImageUris: List<Uri> = emptyList()
    private var pendingStepImageUris: Map<Int, Uri> = emptyMap()

    init {
        loadTags()
        loadCurrentUser()
    }

    fun onEvent(event: RecipeFormEvent) {
        when (event) {
            is RecipeFormEvent.OnNameChange -> {
                _uiState.update { it.copy(name = event.name, nameError = null) }
            }

            is RecipeFormEvent.OnDescriptionChange -> {
                _uiState.update { it.copy(description = event.description) }
            }

            is RecipeFormEvent.OnRecipeTypeChange -> {
                _uiState.update { it.copy(recipeType = event.recipeType) }
            }

            is RecipeFormEvent.OnFlourTypeChange -> {
                _uiState.update { it.copy(flourType = event.flourType) }
            }

            is RecipeFormEvent.OnYieldChange -> {
                _uiState.update { it.copy(baseYield = event.yield) }
            }

            is RecipeFormEvent.OnIngredientsChange -> {
                _uiState.update { it.copy(ingredients = event.ingredients) }
            }

            is RecipeFormEvent.OnStepsChange -> {
                _uiState.update { it.copy(steps = event.steps) }
            }

            is RecipeFormEvent.OnTagToggle -> {
                val currentTags = _uiState.value.selectedTags.toMutableSet()
                if (currentTags.contains(event.tagId)) {
                    currentTags.remove(event.tagId)
                } else {
                    currentTags.add(event.tagId)
                }
                _uiState.update { it.copy(selectedTags = currentTags) }
            }

            is RecipeFormEvent.OnSave -> {
                saveRecipe()
            }

            is RecipeFormEvent.OnSetPendingImages -> {
                pendingImageUris = event.images
                pendingStepImageUris = event.stepImages
            }

            is RecipeFormEvent.OnCancel -> {
                viewModelScope.launch {
                    _intent.send(RecipeFormIntent.NavigateBack)
                }
            }

            is RecipeFormEvent.OnAddImage -> {
                // Image picking is handled in the screen, not the ViewModel
            }

            is RecipeFormEvent.OnRemoveImage -> {
                _uiState.update {
                    it.copy(images = it.images.filter { img -> img != event.image })
                }
            }

            is RecipeFormEvent.OnReorderImages -> {
                val images = _uiState.value.images.toMutableList()
                val item = images.removeAt(event.from)
                images.add(event.to, item)
                _uiState.update { it.copy(images = images) }
            }
        }
    }

    private fun saveRecipe() {
        val state = _uiState.value
        val recipeId = UUID.randomUUID().toString()

        if (state.name.isBlank()) {
            _uiState.update { it.copy(nameError = "Name is required") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }

            val tags = state.availableTags.filter { it.id in state.selectedTags }

            val uploadedImages = pendingImageUris.map { uri ->
                async {
                    var finalResult: UploadImageResult = UploadImageResult.Error("Upload failed")
                    uploadImageUseCase(uri, recipeId).collect { result ->
                        finalResult = result
                    }
                    when (val result = finalResult) {
                        is UploadImageResult.Success -> {
                            RecipeImage(
                                id = UUID.randomUUID().toString(),
                                imageUrl = result.url,
                                displayOrder = state.images.size + pendingImageUris.indexOf(uri),
                                isPrimary = state.images.isEmpty() && pendingImageUris.indexOf(uri) == 0
                            )
                        }

                        is UploadImageResult.Error -> {
                            _uiState.update { it.copy(error = "Failed to upload image: ${result.message}") }
                            null
                        }

                        else -> null
                    }
                }
            }.awaitAll().filterNotNull()

            val uploadedStepImages = pendingStepImageUris.mapValues { (_, uri) ->
                async {
                    var finalResult: UploadImageResult = UploadImageResult.Error("Upload failed")
                    uploadImageUseCase(uri, recipeId).collect { result ->
                        finalResult = result
                    }
                    when (val result = finalResult) {
                        is UploadImageResult.Success -> result.url
                        is UploadImageResult.Error -> {
                            _uiState.update { it.copy(error = "Failed to upload step image: ${result.message}") }
                            null
                        }

                        else -> null
                    }
                }.await()
            }

            val allImages = state.images + uploadedImages

            val stepsWithImages = state.steps.mapIndexed { index, step ->
                step.copy(imageUrl = uploadedStepImages[index])
            }

            val recipe = Recipe(
                id = recipeId,
                author = state.author,
                name = state.name,
                description = state.description.takeIf { it.isNotBlank() },
                images = allImages,
                isOfficial = false,
                recipeType = state.recipeType,
                flourType = state.flourType,
                prepTimeMinutes = state.calculatedPrepTime.takeIf { it > 0 },
                bakeTimeMinutes = state.calculatedBakeTime.takeIf { it > 0 },
                restTimeMinutes = state.calculatedRestTime.takeIf { it > 0 },
                baseYield = state.baseYield,
                rating = null,
                ingredients = state.ingredients,
                steps = stepsWithImages,
                tags = tags,
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )

            pendingImageUris = emptyList()
            pendingStepImageUris = emptyMap()

            createRecipeUseCase(recipe).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update { it.copy(isSaving = false) }
                        _intent.send(RecipeFormIntent.SaveSuccess(result.data))
                    }

                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(isSaving = false, error = result.message)
                        }
                    }

                    is Resource.Loading -> {}
                }
            }
        }
    }

    private fun loadTags() {
        viewModelScope.launch {
            getTagsUseCase().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(availableTags = result.data) }
                }
            }
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            getCurrentUserProfileUseCase().collect { result ->
                if (result is Resource.Success) {
                    _uiState.update { it.copy(author = result.data) }
                }
            }
        }
    }
}
