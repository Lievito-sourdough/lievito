package com.lievito.app.core.debug.presentation.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.model.UserRef
import com.lievito.app.feature_recipe.domain.usecase.CreateRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.DeleteRecipeUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetRecipesUseCase
import com.lievito.app.feature_recipe.domain.usecase.GetTagsUseCase
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID

private const val TAG = "RecipeTestScreen"

@Composable
fun RecipeTestScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCreateRecipe: () -> Unit,
    onNavigateToRecipeDetail: (String) -> Unit,
    getRecipesUseCase: GetRecipesUseCase,
    createRecipeUseCase: CreateRecipeUseCase,
    deleteRecipeUseCase: DeleteRecipeUseCase,
    getTagsUseCase: GetTagsUseCase,
    cameraState: CameraPickerState,
    galleryState: GalleryPickerState,
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var recipes by remember { mutableStateOf<List<Recipe>>(emptyList()) }
    var tags by remember { mutableStateOf<List<Tag>>(emptyList()) }
    var refreshKey by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        getTagsUseCase().collect { result ->
            when (result) {
                is Resource.Success -> {
                    tags = result.data
                    Log.d(TAG, "Loaded ${result.data.size} tags")
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to load tags: ${result.message}")
                }
                is Resource.Loading -> {}
                else -> {}
            }
        }
    }

    fun updateStatus(message: String) {
        Log.d(TAG, message)
        status = message
    }

    fun refreshRecipes() {
        refreshKey = System.currentTimeMillis()
    }

    LaunchedEffect(refreshKey) {
        isLoading = true
        getRecipesUseCase(null).collect { result ->
            isLoading = false
            when (result) {
                is Resource.Success -> {
                    recipes = result.data
                    updateStatus("Loaded ${result.data.size} recipes")
                }
                is Resource.Error -> {
                    updateStatus("Error: ${result.message}")
                }
                is Resource.Loading -> {
                    updateStatus("Loading...")
                }
                else -> {
                    updateStatus("Unknown state")
                }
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
            text = "Recipe Test Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onNavigateBack) {
            Text("Go Back")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onNavigateToCreateRecipe,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Create Own Recipe")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Test Actions",
            style = MaterialTheme.typography.titleMedium
        )

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    updateStatus("Creating recipe...")
                    
                    val sourdoughTag = tags.find { it.name.equals("Sourdough", ignoreCase = true) }
                    val testRecipe = createTestRecipe(sourdoughTag)
                    createRecipeUseCase(testRecipe).collect { result ->
                        isLoading = false
                        updateStatus(when (result) {
                            is Resource.Success -> {
                                refreshRecipes()
                                "Created recipe: ${result.data}"
                            }
                            is Resource.Error -> "Error: ${result.message}"
                            is Resource.Loading -> "Loading..."
                            else -> "Unknown state"
                        })
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Create Test Recipe (Basic Sourdough)")
        }

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    updateStatus("Creating recipe 2...")
                    
                    val ryeTag = tags.find { it.name.equals("Rye", ignoreCase = true) }
                    val testRecipe = createTestRecipe2(ryeTag)
                    createRecipeUseCase(testRecipe).collect { result ->
                        isLoading = false
                        updateStatus(when (result) {
                            is Resource.Success -> {
                                refreshRecipes()
                                "Created recipe: ${result.data}"
                            }
                            is Resource.Error -> "Error: ${result.message}"
                            is Resource.Loading -> "Loading..."
                            else -> "Unknown state"
                        })
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Create Test Recipe 2 (Rye Bread)")
        }

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    updateStatus("Fetching recipes...")
                    getRecipesUseCase(null).collect { result ->
                        isLoading = false
                        updateStatus(when (result) {
                            is Resource.Success -> "Loaded ${result.data.size} recipes"
                            is Resource.Error -> "Error: ${result.message}"
                            is Resource.Loading -> "Loading..."
                            else -> "Unknown state"
                        })
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Refresh Recipes")
        }

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    updateStatus("Filtering sourdough...")
                    getRecipesUseCase(RecipeFilters(tags = listOf("Sourdough"))).collect { result ->
                        isLoading = false
                        updateStatus(when (result) {
                            is Resource.Success -> "Found ${result.data.size} sourdough recipes"
                            is Resource.Error -> "Error: ${result.message}"
                            is Resource.Loading -> "Loading..."
                            else -> "Unknown state"
                        })
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        ) {
            Text("Filter: Sourdough")
        }

        if (recipes.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Recipes (${recipes.size}):",
                style = MaterialTheme.typography.titleMedium
            )

            recipes.take(5).forEach { recipe ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToRecipeDetail(recipe.id) }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = recipe.name,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "by: ${recipe.author?.displayName ?: "Official"} | Official: ${recipe.isOfficial}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (recipe.tags.isNotEmpty()) {
                            Text(
                                text = "Tags: ${recipe.tags.joinToString { it.name }}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(
                            text = "Ingredients: ${recipe.ingredients.size} | Steps: ${recipe.steps.size}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    deleteRecipeUseCase(recipe.id).collect { result ->
                                        when (result) {
                                            is Resource.Success -> {
                                                updateStatus("Deleted recipe")
                                                refreshRecipes()
                                            }
                                            is Resource.Error -> {
                                                isLoading = false
                                                updateStatus("Delete error: ${result.message}")
                                            }
                                            is Resource.Loading -> {
                                                updateStatus("Loading...")
                                            }
                                            else -> {
                                                isLoading = false
                                                updateStatus("Unknown state")
                                            }
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            CircularProgressIndicator()
        }

        status?.let {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = it,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun createTestRecipe(tag: Tag?): Recipe {
    return Recipe(
        id = UUID.randomUUID().toString(),
        author = UserRef(
            userId = "test-user-id",
            username = "baker_jane",
            displayName = "Jane Baker",
            avatarUrl = null
        ),
        name = "Basic Sourdough Bread",
        description = "A simple and delicious sourdough bread recipe",
        images = emptyList(),
        isOfficial = false,
        prepTimeMinutes = 30,
        bakeTimeMinutes = 45,
        restTimeMinutes = 720,
        baseYield = 2,
        ingredients = listOf(
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Bread Flour",
                grams = 500f,
                milliliters = null,
                percentage = 100f,
                isFlexible = false,
                displayOrder = 0
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Water",
                grams = null,
                milliliters = 350f,
                percentage = 70f,
                isFlexible = false,
                displayOrder = 1
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Sourdough Starter",
                grams = 100f,
                milliliters = null,
                percentage = 20f,
                isFlexible = false,
                displayOrder = 2
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Salt",
                grams = 10f,
                milliliters = null,
                percentage = 2f,
                isFlexible = false,
                displayOrder = 3
            )
        ),
        steps = listOf(
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 1,
                title = "Mix",
                instruction = "Mix flour, water, and sourdough starter until combined. Let rest for 30 minutes.",
                durationMinutes = 30,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 2,
                title = "Add Salt",
                instruction = "Add salt and knead until smooth.",
                durationMinutes = 10,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 3,
                title = "Bulk Fermentation",
                instruction = "Cover and let rise until doubled (about 4-6 hours).",
                durationMinutes = 360,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 4,
                title = "Shape",
                instruction = "Divide dough and shape into loaves.",
                durationMinutes = 15,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 5,
                title = "Final Rise",
                instruction = "Cover and let rise for 1-2 hours.",
                durationMinutes = 120,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 6,
                title = "Bake",
                instruction = "Score the top and bake at 230C for 45 minutes.",
                durationMinutes = 45,
                imageUrl = null
            )
        ),
        tags = if (tag != null) listOf(tag) else emptyList(),
        createdAt = Instant.now(),
        updatedAt = Instant.now()
    )
}

private fun createTestRecipe2(tag: Tag?): Recipe {
    return Recipe(
        id = UUID.randomUUID().toString(),
        author = UserRef(
            userId = "test-user-id",
            username = "baker_jane",
            displayName = "Jane Baker",
            avatarUrl = null
        ),
        name = "Rye Bread",
        description = "A hearty rye bread with caraway seeds",
        images = emptyList(),
        isOfficial = false,
        prepTimeMinutes = 20,
        bakeTimeMinutes = 60,
        restTimeMinutes = 480,
        baseYield = 1,
        ingredients = listOf(
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Rye Flour",
                grams = 300f,
                milliliters = null,
                percentage = 60f,
                isFlexible = false,
                displayOrder = 0
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Bread Flour",
                grams = 200f,
                milliliters = null,
                percentage = 40f,
                isFlexible = false,
                displayOrder = 1
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Water",
                grams = null,
                milliliters = 400f,
                percentage = 80f,
                isFlexible = false,
                displayOrder = 2
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Sourdough Starter",
                grams = 150f,
                milliliters = null,
                percentage = 30f,
                isFlexible = false,
                displayOrder = 3
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Salt",
                grams = 10f,
                milliliters = null,
                percentage = 2f,
                isFlexible = false,
                displayOrder = 4
            ),
            Ingredient(
                id = UUID.randomUUID().toString(),
                name = "Caraway Seeds",
                grams = null,
                milliliters = null,
                percentage = null,
                isFlexible = true,
                displayOrder = 5
            )
        ),
        steps = listOf(
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 1,
                title = "Mix Flours",
                instruction = "Combine rye flour and bread flour. Add water and sourdough starter.",
                durationMinutes = 15,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 2,
                title = "Rest",
                instruction = "Cover and let rest for 30 minutes.",
                durationMinutes = 30,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 3,
                title = "Add Salt and Seeds",
                instruction = "Add salt and caraway seeds. Mix well.",
                durationMinutes = 5,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 4,
                title = "Bulk Fermentation",
                instruction = "Let rise for 8 hours at room temperature.",
                durationMinutes = 480,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 5,
                title = "Shape and Proof",
                instruction = "Shape into loaf and proof for 1-2 hours.",
                durationMinutes = 90,
                imageUrl = null
            ),
            RecipeStep(
                id = UUID.randomUUID().toString(),
                stepNumber = 6,
                title = "Bake",
                instruction = "Bake covered for 30 min, then uncovered for 30 min at 200C.",
                durationMinutes = 60,
                imageUrl = null
            )
        ),
        tags = if (tag != null) listOf(tag) else emptyList(),
        createdAt = Instant.now(),
        updatedAt = Instant.now()
    )
}
