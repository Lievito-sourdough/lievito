package com.lievito.app.core.debug.presentation.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.model.UserRef
import com.lievito.app.feature_recipe.domain.usecase.CreateRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_recipe.domain.usecase.UploadImageResult
import com.lievito.app.feature_recipe.domain.usecase.UploadRecipeImageUseCase
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID

private const val TAG = "CreateRecipeScreen"

// TODO: will be removed
@Composable
fun CreateRecipeScreen(
    onNavigateBack: () -> Unit,
    createRecipeUseCase: CreateRecipeUseCase,
    getTagsUseCase: GetTagsUseCase,
    uploadImageUseCase: UploadRecipeImageUseCase,
    currentUser: UserRef?,
    cameraState: CameraPickerState,
    galleryState: GalleryPickerState,
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var availableTags by remember { mutableStateOf<List<Tag>>(emptyList()) }

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var prepTime by remember { mutableStateOf("") }
    var bakeTime by remember { mutableStateOf("") }
    var restTime by remember { mutableStateOf("") }
    var baseYield by remember { mutableStateOf("1") }
    var recipeImageUri by remember { mutableStateOf<Uri?>(null) }

    val ingredients = remember { mutableStateListOf<IngredientInput>() }
    val steps = remember { mutableStateListOf<StepInput>() }
    val selectedTags = remember { mutableStateListOf<Tag>() }

    var showImagePicker by remember { mutableStateOf(false) }
    var addingIngredient by remember { mutableStateOf(false) }
    var addingStep by remember { mutableStateOf(false) }
    var selectedIngredientIndex by remember { mutableStateOf(-1) }
    var selectedStepIndex by remember { mutableStateOf(-1) }

    LaunchedEffect(Unit) {
        getTagsUseCase().collect { result ->
            when (result) {
                is Resource.Success -> availableTags = result.data
                else -> {}
            }
        }
    }

    if (showImagePicker) {
        ImagePickerDialog(
            cameraState = cameraState,
            galleryState = galleryState,
            onDismiss = { showImagePicker = false }
        )
    }

    LaunchedEffect(Unit) {
        cameraState.flow.collect { result ->
            when (result) {
                is Resource.Success -> {
                    val uri =
                        (result.data as? com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        if (selectedIngredientIndex >= 0) {
                            ingredients[selectedIngredientIndex] =
                                ingredients[selectedIngredientIndex].copy(imageUri = uri)
                        } else if (selectedStepIndex >= 0) {
                            steps[selectedStepIndex] = steps[selectedStepIndex].copy(imageUri = uri)
                        } else {
                            recipeImageUri = uri
                        }
                    }
                    showImagePicker = false
                }

                is Resource.Error -> status = "Image error: ${result.message}"
                else -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        galleryState.flow.collect { result ->
            when (result) {
                is Resource.Success -> {
                    val uri =
                        (result.data as? com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        if (selectedIngredientIndex >= 0) {
                            ingredients[selectedIngredientIndex] =
                                ingredients[selectedIngredientIndex].copy(imageUri = uri)
                        } else if (selectedStepIndex >= 0) {
                            steps[selectedStepIndex] = steps[selectedStepIndex].copy(imageUri = uri)
                        } else {
                            recipeImageUri = uri
                        }
                    }
                    showImagePicker = false
                }

                is Resource.Error -> status = "Image error: ${result.message}"
                else -> {}
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Create Recipe",
            style = MaterialTheme.typography.headlineMedium
        )

        Button(onClick = onNavigateBack) {
            Text("Back")
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Recipe Name *") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 4
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(1.dp, MaterialTheme.colorScheme.outline)
                .clickable {
                    selectedIngredientIndex = -1
                    selectedStepIndex = -1
                    showImagePicker = true
                },
            contentAlignment = Alignment.Center
        ) {
            if (recipeImageUri != null) {
                AsyncImage(
                    model = recipeImageUri,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Text("Add Recipe Image")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = prepTime,
                onValueChange = { prepTime = it.filter { c -> c.isDigit() } },
                label = { Text("Prep (min)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedTextField(
                value = bakeTime,
                onValueChange = { bakeTime = it.filter { c -> c.isDigit() } },
                label = { Text("Bake (min)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
            OutlinedTextField(
                value = restTime,
                onValueChange = { restTime = it.filter { c -> c.isDigit() } },
                label = { Text("Rest (min)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }

        OutlinedTextField(
            value = baseYield,
            onValueChange = { baseYield = it.filter { c -> c.isDigit() } },
            label = { Text("Yield (loaves)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        Text("Tags", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableTags.take(5).forEach { tag ->
                val isSelected = selectedTags.contains(tag)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (isSelected) selectedTags.remove(tag) else selectedTags.add(tag)
                    },
                    labelContent = { Text(tag.name) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ingredients (${ingredients.size})", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = {
                ingredients.add(IngredientInput())
            }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Add")
            }
        }

        ingredients.forEachIndexed { index, ingredient ->
            IngredientCard(
                ingredient = ingredient,
                onUpdate = { updated -> ingredients[index] = updated },
                onRemove = { ingredients.removeAt(index) },
                onPickImage = {
                    selectedIngredientIndex = index
                    selectedStepIndex = -1
                    showImagePicker = true
                }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Steps (${steps.size})", style = MaterialTheme.typography.titleMedium)
            TextButton(onClick = {
                steps.add(StepInput())
            }) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Add")
            }
        }

        steps.forEachIndexed { index, step ->
            StepCard(
                step = step,
                stepIndex = index,
                onUpdate = { updated -> steps[index] = updated },
                onRemove = { steps.removeAt(index) },
                onPickImage = {
                    selectedStepIndex = index
                    selectedIngredientIndex = -1
                    showImagePicker = true
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }

        status?.let {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(it, modifier = Modifier.padding(12.dp))
            }
        }

        Button(
            onClick = {
                scope.launch {
                    if (name.isBlank()) {
                        status = "Recipe name is required"
                        return@launch
                    }

                    isLoading = true
                    status = "Uploading images..."

                    val recipeImageUrl = recipeImageUri?.let { uri ->
                        val result = uploadImageUseCase(uri, null).firstOrNull()
                        when (result) {
                            is UploadImageResult.Success -> result.url
                            is UploadImageResult.Error -> {
                                status = "Image upload error: ${result.message}"
                                null
                            }

                            else -> null
                        }
                    }

                    val stepImageUrls = coroutineScope {
                        steps.map { step ->
                            async {
                                step.imageUri?.let { uri ->
                                    val result = uploadImageUseCase(uri, null).firstOrNull()
                                    when (result) {
                                        is UploadImageResult.Success -> result.url
                                        is UploadImageResult.Error -> {
                                            status = "Step image upload error: ${result.message}"
                                            null
                                        }

                                        else -> null
                                    }
                                }
                            }
                        }.awaitAll()
                    }

                    status = "Creating recipe..."

                    val recipeId = UUID.randomUUID().toString()

                    val recipeImages = recipeImageUrl?.let { url ->
                        listOf(
                            RecipeImage(
                                id = UUID.randomUUID().toString(),
                                recipeId = recipeId,
                                imageUrl = url,
                                displayOrder = 0,
                                isPrimary = true
                            )
                        )
                    } ?: emptyList()

                    val recipe = Recipe(
                        id = recipeId,
                        author = currentUser,
                        name = name,
                        description = description.ifBlank { null },
                        images = recipeImages,
                        isOfficial = false,
                        prepTimeMinutes = prepTime.toIntOrNull(),
                        bakeTimeMinutes = bakeTime.toIntOrNull(),
                        restTimeMinutes = restTime.toIntOrNull(),
                        baseYield = baseYield.toIntOrNull() ?: 1,
                        ingredients = ingredients.mapIndexed { index, input ->
                            Ingredient(
                                id = UUID.randomUUID().toString(),
                                name = input.name,
                                grams = input.grams?.toFloatOrNull(),
                                milliliters = input.milliliters?.toFloatOrNull(),
                                percentage = input.percentage?.toFloatOrNull(),
                                isFlexible = input.isFlexible,
                                displayOrder = index
                            )
                        },
                        steps = steps.mapIndexed { index, input ->
                            RecipeStep(
                                id = UUID.randomUUID().toString(),
                                stepNumber = index + 1,
                                title = input.title.ifBlank { null },
                                instruction = input.instruction,
                                durationMinutes = input.duration?.toIntOrNull(),
                                imageUrl = stepImageUrls.getOrNull(index)
                            )
                        },
                        tags = selectedTags.toList(),
                        createdAt = Instant.now(),
                        updatedAt = Instant.now()
                    )

                    createRecipeUseCase(recipe).collect { result ->
                        isLoading = false
                        status = when (result) {
                            is Resource.Success -> {
                                onNavigateBack()
                                null
                            }

                            is Resource.Error -> "Error: ${result.message}"
                            else -> null
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading && name.isNotBlank()
        ) {
            Text("Create Recipe")
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun FilterChip(
    selected: Boolean,
    onClick: () -> Unit,
    labelContent: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        labelContent()
    }
}

private data class IngredientInput(
    val name: String = "",
    val grams: String = "",
    val milliliters: String = "",
    val percentage: String = "",
    val isFlexible: Boolean = false,
    val imageUri: Uri? = null
)

@Composable
private fun IngredientCard(
    ingredient: IngredientInput,
    onUpdate: (IngredientInput) -> Unit,
    onRemove: () -> Unit,
    onPickImage: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ingredient", style = MaterialTheme.typography.labelMedium)
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Remove")
                }
            }

            OutlinedTextField(
                value = ingredient.name,
                onValueChange = { onUpdate(ingredient.copy(name = it)) },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ingredient.grams,
                    onValueChange = { onUpdate(ingredient.copy(grams = it.filter { c -> c.isDigit() || c == '.' })) },
                    label = { Text("Grams") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ingredient.milliliters,
                    onValueChange = { onUpdate(ingredient.copy(milliliters = it.filter { c -> c.isDigit() || c == '.' })) },
                    label = { Text("mL") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = ingredient.percentage,
                onValueChange = { onUpdate(ingredient.copy(percentage = it.filter { c -> c.isDigit() || c == '.' })) },
                label = { Text("Baker's %") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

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

private data class StepInput(
    val title: String = "",
    val instruction: String = "",
    val duration: String = "",
    val imageUri: Uri? = null
)

@Composable
private fun StepCard(
    step: StepInput,
    stepIndex: Int,
    onUpdate: (StepInput) -> Unit,
    onRemove: () -> Unit,
    onPickImage: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Step ${stepIndex + 1}", style = MaterialTheme.typography.labelMedium)
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Remove")
                }
            }

            OutlinedTextField(
                value = step.title,
                onValueChange = { onUpdate(step.copy(title = it)) },
                label = { Text("Title (optional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = step.instruction,
                onValueChange = { onUpdate(step.copy(instruction = it)) },
                label = { Text("Instructions *") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                maxLines = 4
            )

            Spacer(modifier = Modifier.height(4.dp))

            OutlinedTextField(
                value = step.duration,
                onValueChange = { onUpdate(step.copy(duration = it.filter { c -> c.isDigit() })) },
                label = { Text("Duration (minutes)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.small)
                    .clickable(onClick = onPickImage),
                contentAlignment = Alignment.Center
            ) {
                if (step.imageUri != null) {
                    AsyncImage(
                        model = step.imageUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Step Image", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
