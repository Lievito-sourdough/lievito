package com.lievito.app.feature_recipe.presentation.components

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.lievito.app.R.drawable.ic_delete
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.StepType
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import java.util.UUID
import androidx.core.net.toUri

@Composable
fun IngredientsStep(
    modifier: Modifier = Modifier,
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    onSyncToViewModel: (List<Ingredient>) -> Unit,
    onValidationChange: (Boolean, String?) -> Unit
) {
    var initialized by remember { mutableStateOf(false) }
    val ingredients = remember { mutableStateListOf<IngredientInput>() }

    LaunchedEffect(uiState.ingredients) {
        if (!initialized && uiState.ingredients.isNotEmpty()) {
            ingredients.clear()
            ingredients.addAll(uiState.ingredients.map { ingredient ->
                IngredientInput(
                    name = ingredient.name,
                    grams = ingredient.grams?.toString() ?: "",
                    milliliters = ingredient.milliliters?.toString() ?: "",
                    percentage = ingredient.percentage?.toString() ?: "",
                    isFlexible = ingredient.isFlexible
                )
            })
            initialized = true
        }
    }

    LaunchedEffect(ingredients.toList()) {
        val hasValidIngredient = ingredients.any { ingredient ->
            ingredient.name.isNotBlank() &&
                    (ingredient.grams.isNotBlank() || ingredient.milliliters.isNotBlank())
        }
        val message = when {
            ingredients.isEmpty() -> null
            !hasValidIngredient -> "Each ingredient needs a name and either grams or ml"
            else -> null
        }
        onValidationChange(hasValidIngredient, message)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ingredients",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(onClick = {
                ingredients.add(IngredientInput())
                syncIngredients(ingredients, onSyncToViewModel)
            }) {
                Text("+ Add")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add your ingredients with weights for accurate baker's percentages",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (ingredients.isEmpty()) {
            Text(
                text = "No ingredients added yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ingredients.forEachIndexed { index, ingredient ->
            IngredientCard(
                ingredient = ingredient,
                onUpdate = { updated ->
                    ingredients[index] = updated
                    syncIngredients(ingredients, onSyncToViewModel)
                },
                onRemove = {
                    ingredients.removeAt(index)
                    syncIngredients(ingredients, onSyncToViewModel)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun syncIngredients(
    ingredients: List<IngredientInput>,
    onSyncToViewModel: (List<Ingredient>) -> Unit
) {
    val ingredientList = ingredients.mapIndexed { index, input ->
        Ingredient(
            id = UUID.randomUUID().toString(),
            name = input.name,
            grams = input.grams.toFloatOrNull(),
            milliliters = input.milliliters.toFloatOrNull(),
            percentage = input.percentage.toFloatOrNull(),
            isFlexible = input.isFlexible,
            displayOrder = index
        )
    }
    onSyncToViewModel(ingredientList)
}

@Composable
fun IngredientCard(
    ingredient: IngredientInput,
    onUpdate: (IngredientInput) -> Unit,
    onRemove: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ingredient", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(
                        painter = painterResource(ic_delete),
                        contentDescription = "Remove ingredient",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = ingredient.name,
                onValueChange = { onUpdate(ingredient.copy(name = it)) },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ingredient.grams,
                    onValueChange = {
                        val newMilliliters = if (it.isNotBlank()) "" else ingredient.milliliters
                        onUpdate(ingredient.copy(grams = it, milliliters = newMilliliters))
                    },
                    label = { Text("Grams") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = ingredient.milliliters.isBlank()
                )
                OutlinedTextField(
                    value = ingredient.milliliters,
                    onValueChange = {
                        val newGrams = if (it.isNotBlank()) "" else ingredient.grams
                        onUpdate(ingredient.copy(grams = newGrams, milliliters = it))
                    },
                    label = { Text("mL") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = ingredient.grams.isBlank()
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = ingredient.percentage,
                onValueChange = { onUpdate(ingredient.copy(percentage = it)) },
                label = { Text("Baker's %") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = ingredient.isFlexible,
                    onCheckedChange = { onUpdate(ingredient.copy(isFlexible = it)) }
                )
                Text("Flexible (pinch, to taste)")
            }
        }
    }
}

@Composable
fun StepsStep(
    modifier: Modifier = Modifier,
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    onSyncToViewModel: (List<RecipeStep>) -> Unit,
    onValidationChange: (Boolean, String?) -> Unit,
    onPickStepImage: (Int) -> Unit,
    pendingStepImageUri: Map<Int, Uri>,
    onStepImagePicked: () -> Unit,
    selectedStepIndexForImage: Int,
    onRemovePendingStepImage: (Int) -> Unit = {},
    onRemoveStepImage: (Int) -> Unit = {}
) {
    var initialized by remember { mutableStateOf(false) }
    val steps = remember { mutableStateListOf<StepInput>() }

    LaunchedEffect(uiState.steps, pendingStepImageUri) {
        if (uiState.steps.isNotEmpty()) {
            if (!initialized) {
                steps.clear()
                steps.addAll(uiState.steps.map { step ->
                    StepInput(
                        title = step.title ?: "",
                        instruction = step.instruction,
                        duration = step.durationMinutes?.toString() ?: "",
                        stepType = step.stepType,
                        imageUri = step.imageUrl?.toUri()
                    )
                })
                initialized = true
            }

            pendingStepImageUri.forEach { (stepIndex, uri) ->
                if (stepIndex in steps.indices) {
                    steps[stepIndex] = steps[stepIndex].copy(imageUri = uri)
                }
            }
        }
    }

    LaunchedEffect(steps.toList()) {
        val hasValidStep = steps.isNotEmpty() && steps.all { it.instruction.isNotBlank() }
        val message = when {
            steps.isEmpty() -> null
            !hasValidStep -> "All steps need instructions filled"
            else -> null
        }
        onValidationChange(hasValidStep, message)
    }

    val calculatedTotalTime = steps.sumOf { it.duration.toIntOrNull() ?: 0 }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Steps",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (calculatedTotalTime > 0) {
                    Text(
                        text = "Total: ${calculatedTotalTime} min",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            OutlinedButton(onClick = {
                steps.add(StepInput())
                syncSteps(steps, onSyncToViewModel)
            }) {
                Text("+ Add")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Add your steps with times. The type helps calculate prep, rest, and bake times.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (steps.isEmpty()) {
            Text(
                text = "No steps added yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        steps.forEachIndexed { index, step ->
            StepCard(
                step = step,
                stepIndex = index,
                onUpdate = { updated ->
                    steps[index] = updated
                    syncSteps(steps, onSyncToViewModel)
                },
                onRemove = {
                    onRemovePendingStepImage(index)
                    steps.removeAt(index)
                    syncSteps(steps, onSyncToViewModel)
                },
                onPickImage = { onPickStepImage(index) },
                onRemoveImage = {
                    onRemovePendingStepImage(index)
                    steps[index] = steps[index].copy(imageUri = null)
                    syncSteps(steps, onSyncToViewModel)
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun syncSteps(steps: List<StepInput>, onSyncToViewModel: (List<RecipeStep>) -> Unit) {
    val recipeSteps = steps.mapIndexed { i, input ->
        RecipeStep(
            id = UUID.randomUUID().toString(),
            stepNumber = i + 1,
            title = input.title.ifBlank { null },
            instruction = input.instruction,
            durationMinutes = input.duration.toIntOrNull(),
            imageUrl = input.imageUri?.toString(),
            stepType = input.stepType
        )
    }
    onSyncToViewModel(recipeSteps)
}

@Composable
fun StepCard(
    step: StepInput,
    stepIndex: Int,
    onUpdate: (StepInput) -> Unit,
    onRemove: () -> Unit,
    onPickImage: () -> Unit,
    onRemoveImage: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Step ${stepIndex + 1}", style = MaterialTheme.typography.labelMedium)
                OutlinedButton(
                    onClick = onRemove,
                    modifier = Modifier.height(28.dp)
                ) {
                    Icon(
                        painter = painterResource(ic_delete),
                        contentDescription = "Remove step",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (step.imageUri != null) {
                Box {
                    AsyncImage(
                        model = step.imageUri,
                        contentDescription = "Step image",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(MaterialTheme.shapes.small),
                        contentScale = ContentScale.Crop
                    )
                    IconButton(
                        onClick = onRemoveImage,
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Icon(
                            painter = painterResource(ic_delete),
                            contentDescription = "Remove image",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = onPickImage,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (step.imageUri != null) "Change Image" else "Add Image")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = step.title,
                onValueChange = { onUpdate(step.copy(title = it)) },
                label = { Text("Title (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = step.instruction,
                onValueChange = { onUpdate(step.copy(instruction = it)) },
                label = { Text("Instructions *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = step.duration,
                onValueChange = { onUpdate(step.copy(duration = it)) },
                label = { Text("Duration (min)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            StepTypeDropdown(
                selectedType = step.stepType,
                onTypeSelected = { newType -> onUpdate(step.copy(stepType = newType)) }
            )
        }
    }
}
