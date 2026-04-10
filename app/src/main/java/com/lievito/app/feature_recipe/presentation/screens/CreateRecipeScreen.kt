package com.lievito.app.feature_recipe.presentation.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.presentation.components.ImageUpload
import com.lievito.app.feature_recipe.presentation.components.IngredientInputList
import com.lievito.app.feature_recipe.presentation.components.StepInputList
import com.lievito.app.feature_recipe.presentation.components.TagSelector
import com.lievito.app.feature_recipe.presentation.components.rememberImageUploadState
import com.lievito.app.feature_recipe.presentation.components.rememberTagSelectorState
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import com.lievito.app.feature_recipe.presentation.viewmodel.CreateRecipeViewModel

/**
 * Screen for creating a new recipe.
 *
 * TODO: Implement actual design
 * - Form fields for all recipe properties
 * - Image upload section
 * - Ingredients editor
 * - Steps editor
 * - Tag selector
 * - Save/Cancel buttons
 *
 * @param viewModel The ViewModel for this screen
 * @param onNavigateBack Callback when navigation back
 * @param onSaveSuccess Callback when recipe is saved successfully
 * @param modifier Optional modifier
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecipeScreen(
    viewModel: CreateRecipeViewModel,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is RecipeFormIntent.NavigateBack -> onNavigateBack()
                is RecipeFormIntent.SaveSuccess -> onSaveSuccess(intent.recipeId)
                is RecipeFormIntent.ShowError -> {
                    // TODO: Show error snackbar
                }
            }
        }
    }

    RecipeFormScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        title = "Create Recipe",
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RecipeFormScreen(
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    title: String,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(title) }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Name
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = { onEvent(RecipeFormEvent.OnNameChange(it)) },
                    label = { Text("Recipe Name") },
                    isError = uiState.nameError != null,
                    supportingText = uiState.nameError?.let { { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Description
                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = { onEvent(RecipeFormEvent.OnDescriptionChange(it)) },
                    label = { Text("Description") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Time fields
                TimeFields(
                    prepTime = uiState.prepTimeMinutes,
                    bakeTime = uiState.bakeTimeMinutes,
                    restTime = uiState.restTimeMinutes,
                    onPrepTimeChange = { onEvent(RecipeFormEvent.OnPrepTimeChange(it)) },
                    onBakeTimeChange = { onEvent(RecipeFormEvent.OnBakeTimeChange(it)) },
                    onRestTimeChange = { onEvent(RecipeFormEvent.OnRestTimeChange(it)) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Yield
                OutlinedTextField(
                    value = uiState.baseYield.toString(),
                    onValueChange = { it.toIntOrNull()?.let { yield -> onEvent(RecipeFormEvent.OnYieldChange(yield)) } },
                    label = { Text("Yield") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Images
                Text(
                    text = "Images",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                val imageUploadState = rememberImageUploadState(
                    images = uiState.images,
                    onImagesChange = { /* TODO */ },
                    onPickFromGallery = { /* TODO */ },
                    onTakePhoto = { /* TODO */ }
                )
                ImageUpload(state = imageUploadState)

                Spacer(modifier = Modifier.height(24.dp))

                // Tags
                Text(
                    text = "Tags",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                val tagSelectorState = com.lievito.app.feature_recipe.presentation.components.rememberTagSelectorState(
                    availableTags = uiState.availableTags,
                    selectedTags = uiState.selectedTags,
                    onTagToggle = { onEvent(RecipeFormEvent.OnTagToggle(it)) }
                )
                TagSelector(state = tagSelectorState)

                Spacer(modifier = Modifier.height(24.dp))

                // Ingredients
                Text(
                    text = "Ingredients",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                IngredientInputList(
                    ingredients = uiState.ingredients,
                    onIngredientsChange = { onEvent(RecipeFormEvent.OnIngredientsChange(it)) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Steps
                Text(
                    text = "Steps",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                StepInputList(
                    steps = uiState.steps,
                    onStepsChange = { onEvent(RecipeFormEvent.OnStepsChange(it)) }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Error message
                uiState.error?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Save button
                Button(
                    onClick = { onEvent(RecipeFormEvent.OnSave) },
                    enabled = !uiState.isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    } else {
                        Text("Save Recipe")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TimeFields(
    prepTime: Int?,
    bakeTime: Int?,
    restTime: Int?,
    onPrepTimeChange: (Int?) -> Unit,
    onBakeTimeChange: (Int?) -> Unit,
    onRestTimeChange: (Int?) -> Unit
) {
    OutlinedTextField(
        value = prepTime?.toString() ?: "",
        onValueChange = { onPrepTimeChange(it.toIntOrNull()) },
        label = { Text("Prep Time (min)") },
        modifier = Modifier.fillMaxWidth()
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    OutlinedTextField(
        value = bakeTime?.toString() ?: "",
        onValueChange = { onBakeTimeChange(it.toIntOrNull()) },
        label = { Text("Bake Time (min)") },
        modifier = Modifier.fillMaxWidth()
    )
    
    Spacer(modifier = Modifier.height(8.dp))
    
    OutlinedTextField(
        value = restTime?.toString() ?: "",
        onValueChange = { onRestTimeChange(it.toIntOrNull()) },
        label = { Text("Rest/Proof Time (min)") },
        modifier = Modifier.fillMaxWidth()
    )
}
