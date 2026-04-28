package com.lievito.app.feature_recipe.data.repository

import android.util.Log
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.data.remote.dto.IngredientDto
import com.lievito.app.feature_recipe.data.remote.dto.ProfileDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeImageDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeStepDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeTagDto
import com.lievito.app.feature_recipe.data.remote.dto.TagDto
import com.lievito.app.feature_recipe.data.remote.dto.UserRefDto
import com.lievito.app.feature_recipe.data.remote.mapper.toDomain
import com.lievito.app.feature_recipe.data.remote.mapper.toInsertDto
import com.lievito.app.feature_recipe.data.remote.mapper.toRecipeTagInsert
import com.lievito.app.feature_recipe.data.remote.mapper.toUpdateDto
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipePage
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Implementation of RecipeRepository using Supabase/Postgrest with caching and pagination.
 * @see RecipeRepository for more information.
 */
class RecipeRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : RecipeRepository {

    companion object {
        private const val TAG = "RecipeRepository"
    }

    private val cache = RecipeCache(ttlMillis = 60_000L)

    /**
     * Fetches recipes with cursor-based pagination and in-memory caching.
     * Returns cached data if available and not expired.
     */
    override suspend fun getRecipes(filters: RecipeFilters?): Flow<Resource<RecipePage>> = flow {
        emit(Resource.Loading)
        try {
            if (filters?.cursor == null) {
                val cached = cache.get(filters)
                if (cached != null) {
                    Log.d(TAG, "Returning cached recipes: ${cached.recipes.size}")
                    emit(
                        Resource.Success(
                            RecipePage(
                                recipes = cached.recipes,
                                nextCursor = cached.nextCursor
                            )
                        )
                    )
                    return@flow
                }
            }

            Log.d(TAG, "Fetching recipes with filters: $filters")

            val limit = filters?.limit ?: 20
            val cursor = filters?.cursor
            val recipeType = filters?.recipeType
            val authorId = filters?.authorId

            val query = supabaseClient.postgrest["recipes"].select {
                if (cursor != null) {
                    filter { gt("id", cursor) }
                }
                if (recipeType != null) {
                    filter { eq("recipe_type", recipeType.name) }
                }
                if (authorId != null) {
                    filter { eq("user_id", authorId) }
                }
                limit((limit + 1).toLong())
            }

            val recipeDtos = query.decodeList<RecipeDto>()
            val hasMore = recipeDtos.size > limit
            val pageRecipes = if (hasMore) recipeDtos.dropLast(1) else recipeDtos
            val nextCursor = if (hasMore && pageRecipes.isNotEmpty()) {
                pageRecipes.last().id
            } else null

            Log.d(TAG, "Fetched ${pageRecipes.size} recipes (hasMore: $hasMore)")

            if (cursor == null && pageRecipes.isNotEmpty()) {
                // Fetch authors, images, and tags for list view (but not full related data like ingredients/steps)
                val allAuthors = batchFetchAuthorProfiles(pageRecipes.mapNotNull { it.userId })
                val allImages = batchFetchImages(pageRecipes.map { it.id })
                val allTags = batchFetchTags(pageRecipes.map { it.id })

                val recipesWithRelated = pageRecipes.map { dto ->
                    dto.copy(
                        ingredients = emptyList(),
                        steps = emptyList(),
                        tags = allTags[dto.id] ?: emptyList(),
                        images = allImages[dto.id] ?: emptyList(),
                        author = dto.userId?.let { allAuthors[it] }
                    ).toDomain()
                }

                val filteredRecipes = recipesWithRelated.filter { recipe ->
                    var matches = true

                    filters?.let { f ->
                        f.isOfficial?.let { isOfficial ->
                            matches = recipe.isOfficial == isOfficial
                        }
                        val searchQuery = f.searchQuery
                        if (searchQuery != null) {
                            matches =
                                matches && recipe.name.contains(searchQuery, ignoreCase = true)
                        }
                        val filterTags = f.tags
                        if (filterTags.isNotEmpty()) {
                            matches = matches && recipe.tags.any { tag ->
                                filterTags.contains(tag.id)
                            }
                        }
                    }

                    matches
                }

                cache.set(filteredRecipes, filters, nextCursor)

                Log.d(TAG, "Returning ${filteredRecipes.size} recipes with caching")
                emit(
                    Resource.Success(
                        RecipePage(
                            recipes = filteredRecipes,
                            nextCursor = nextCursor
                        )
                    )
                )
            } else if (pageRecipes.isNotEmpty()) {
                // Paginated case: still fetch authors and images
                val allAuthors = batchFetchAuthorProfiles(pageRecipes.mapNotNull { it.userId })
                val allImages = batchFetchImages(pageRecipes.map { it.id })

                val paginatedRecipes = pageRecipes.map { dto ->
                    dto.copy(
                        ingredients = emptyList(),
                        steps = emptyList(),
                        tags = emptyList(),
                        images = allImages[dto.id] ?: emptyList(),
                        author = dto.userId?.let { allAuthors[it] }
                    ).toDomain()
                }

                emit(
                    Resource.Success(
                        RecipePage(
                            recipes = paginatedRecipes,
                            nextCursor = nextCursor
                        )
                    )
                )
            } else {
                emit(
                    Resource.Success(
                        RecipePage(
                            recipes = emptyList(),
                            nextCursor = nextCursor
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get recipes: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to get recipes"))
        }
    }

    /**
     * Fetches related data for multiple recipes in single query.
     */
    private suspend fun batchFetchIngredients(recipeIds: List<String>): Map<String, List<IngredientDto>> {
        if (recipeIds.isEmpty()) return emptyMap()
        return try {
            Log.d(TAG, "batchFetchIngredients: querying recipe_ingredients with ids: $recipeIds")
            val allIngredients = recipeIds.flatMap { recipeId ->
                try {
                    supabaseClient.postgrest["recipe_ingredients"]
                        .select { filter { eq("recipe_id", recipeId) } }
                        .decodeList<IngredientDto>()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to fetch ingredients for recipe $recipeId: ${e.message}")
                    emptyList()
                }
            }
            Log.d(TAG, "batchFetchIngredients: decoded ${allIngredients.size} ingredients")
            val grouped = allIngredients.groupBy { it.recipeId }
            grouped.ifEmpty {
                recipeIds.associateWith { emptyList() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to batch fetch ingredients: ${e.message}")
            recipeIds.associateWith { emptyList() }
        }
    }

    /**
     * Fetches related steps for multiple recipes in single query.
     */
    private suspend fun batchFetchSteps(recipeIds: List<String>): Map<String, List<RecipeStepDto>> {
        if (recipeIds.isEmpty()) return emptyMap()
        return try {
            Log.d(TAG, "batchFetchSteps: querying recipe_steps with ids: $recipeIds")
            val allSteps = recipeIds.flatMap { recipeId ->
                try {
                    supabaseClient.postgrest["recipe_steps"]
                        .select { filter { eq("recipe_id", recipeId) } }
                        .decodeList<RecipeStepDto>()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to fetch steps for recipe $recipeId: ${e.message}")
                    emptyList()
                }
            }
            Log.d(TAG, "batchFetchSteps: decoded ${allSteps.size} steps")
            val grouped = allSteps.groupBy { it.recipeId }
            grouped.ifEmpty {
                recipeIds.associateWith { emptyList() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to batch fetch steps: ${e.message}")
            recipeIds.associateWith { emptyList() }
        }
    }

    /**
     * Fetches related tags for multiple recipes in single query.
     */
    private suspend fun batchFetchTags(recipeIds: List<String>): Map<String, List<TagDto>> {
        if (recipeIds.isEmpty()) return emptyMap()
        return try {
            Log.d(TAG, "batchFetchTags: querying recipe_tags with ids: $recipeIds")
            val allRecipeTags = recipeIds.flatMap { recipeId ->
                try {
                    supabaseClient.postgrest["recipe_tags"]
                        .select { filter { eq("recipe_id", recipeId) } }
                        .decodeList<RecipeTagDto>()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to fetch recipe_tags for recipe $recipeId: ${e.message}")
                    emptyList()
                }
            }

            if (allRecipeTags.isEmpty()) {
                return recipeIds.associateWith { emptyList() }
            }

            val tagIds = allRecipeTags.map { it.tagId }.distinct()
            val tagsById = tagIds.mapNotNull { tagId ->
                try {
                    supabaseClient.postgrest["tags"]
                        .select { filter { eq("id", tagId) } }
                        .decodeSingleOrNull<TagDto>()?.let { tagId to it }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to fetch tag $tagId: ${e.message}")
                    null
                }
            }.toMap()

            val grouped = allRecipeTags.groupBy { it.recipeId }.mapValues { (_, rts) ->
                rts.mapNotNull { tagsById[it.tagId] }
            }
            grouped.ifEmpty {
                recipeIds.associateWith { emptyList() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to batch fetch tags: ${e.message}")
            recipeIds.associateWith { emptyList() }
        }
    }

    /**
     * Fetches related images for multiple recipes in single query.
     */
    private suspend fun batchFetchImages(recipeIds: List<String>): Map<String, List<RecipeImageDto>> {
        if (recipeIds.isEmpty()) return emptyMap()
        return try {
            Log.d(TAG, "batchFetchImages: querying recipe_images with ids: $recipeIds")
            val allImages = recipeIds.flatMap { recipeId ->
                try {
                    supabaseClient.postgrest["recipe_images"]
                        .select { filter { eq("recipe_id", recipeId) } }
                        .decodeList<RecipeImageDto>()
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to fetch images for recipe $recipeId: ${e.message}")
                    emptyList()
                }
            }
            val grouped = allImages.groupBy { it.recipeId }
            grouped.ifEmpty {
                recipeIds.associateWith { emptyList() }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to batch fetch images: ${e.message}")
            recipeIds.associateWith { emptyList() }
        }
    }

    /**
     * Fetches related profiles for multiple users in single query.
     */
    private suspend fun batchFetchAuthorProfiles(userIds: List<String>): Map<String, UserRefDto> {
        if (userIds.isEmpty()) return emptyMap()
        return try {
            Log.d(TAG, "batchFetchAuthorProfiles: querying profiles with ids: $userIds")
            val profiles = userIds.mapNotNull { userId ->
                try {
                    supabaseClient.postgrest["profiles"]
                        .select { filter { eq("user_id", userId) } }
                        .decodeSingleOrNull<ProfileDto>()?.let { profile ->
                            profile.userId to UserRefDto(
                                userId = profile.userId,
                                username = profile.username,
                                displayName = profile.displayName,
                                avatarUrl = profile.profilePicture
                            )
                        }
                } catch (e: Exception) {
                    Log.w(TAG, "Failed to fetch profile for user $userId: ${e.message}")
                    null
                }
            }.toMap()
            profiles
        } catch (e: Exception) {
            Log.w(TAG, "Failed to batch fetch profiles: ${e.message}")
            emptyMap()
        }
    }

    /**
     * Fetches a single recipe by id.
     */
    override suspend fun getRecipeById(id: String): Flow<Resource<Recipe?>> = flow {
        emit(Resource.Loading)
        try {
            Log.d(TAG, "Fetching recipe with id: $id")
            val response = supabaseClient.postgrest["recipes"]
                .select { filter { eq("id", id) } }
            val dto = response.decodeSingleOrNull<RecipeDto>()
            Log.d(TAG, "Recipe dto: $dto")

            if (dto == null) {
                Log.d(TAG, "Recipe not found")
                emit(Resource.Success(null))
                return@flow
            }

            Log.d(TAG, "Fetching related data for recipe: $id")
            val ingredients = batchFetchIngredients(listOf(id))[id] ?: emptyList()
            Log.d(TAG, "Fetched ${ingredients.size} ingredients")
            val steps = batchFetchSteps(listOf(id))[id] ?: emptyList()
            Log.d(TAG, "Fetched ${steps.size} steps")
            val tags = batchFetchTags(listOf(id))[id] ?: emptyList()
            Log.d(TAG, "Fetched ${tags.size} tags")
            val images = batchFetchImages(listOf(id))[id] ?: emptyList()
            Log.d(TAG, "Fetched ${images.size} images")
            val author = dto.userId?.let { batchFetchAuthorProfiles(listOf(it))[it] }
            Log.d(TAG, "Fetched author: $author")

            val recipe = dto.copy(
                ingredients = ingredients,
                steps = steps,
                tags = tags,
                images = images,
                author = author
            ).toDomain()

            Log.d(
                TAG,
                "Returning recipe: ${recipe.name} with ${recipe.ingredients.size} ingredients, ${recipe.steps.size} steps, rating: ${recipe.rating}"
            )
            emit(Resource.Success(recipe))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get recipe $id: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to get recipe"))
        }
    }

    /**
     * Creates a new recipe.
     */
    override suspend fun createRecipe(recipe: Recipe): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        try {
            val userId = supabaseClient.auth.currentSessionOrNull()?.user?.id
                ?: throw IllegalStateException("User not authenticated")

            Log.d(TAG, "Creating recipe: ${recipe.name} for user: $userId")

            val recipeData = recipe.toInsertDto(userId)
            Log.d(TAG, "Inserting recipe data...")

            val insertResponse = supabaseClient.postgrest["recipes"].insert(recipeData) {
                select()
            }.decodeSingle<RecipeDto>()

            val newRecipeId = insertResponse.id
            Log.d(TAG, "Recipe inserted with id: $newRecipeId")

            try {
                Log.d(TAG, "Inserting ${recipe.ingredients.size} ingredients...")
                recipe.ingredients.forEach { ingredient ->
                    val ingredientData = ingredient.toInsertDto(newRecipeId)
                    supabaseClient.postgrest["recipe_ingredients"].insert(ingredientData)
                }

                Log.d(TAG, "Inserting ${recipe.steps.size} steps...")
                recipe.steps.forEach { step ->
                    val stepData = step.toInsertDto(newRecipeId)
                    Log.d(TAG, "Inserting step: ${step.stepNumber} - ${step.title}")
                    supabaseClient.postgrest["recipe_steps"].insert(stepData)
                }

                Log.d(TAG, "Inserting ${recipe.tags.size} tags...")
                recipe.tags.forEach { tag ->
                    val tagData = tag.toRecipeTagInsert(newRecipeId)
                    supabaseClient.postgrest["recipe_tags"].insert(tagData)
                }

                Log.d(TAG, "Inserting ${recipe.images.size} images...")
                recipe.images.forEach { image ->
                    val imageData = image.toInsertDto(newRecipeId)
                    supabaseClient.postgrest["recipe_images"].insert(imageData)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Failed to insert related data, cleaning up recipe: ${e.message}")
                supabaseClient.postgrest["recipes"].delete {
                    filter { eq("id", newRecipeId) }
                }
                throw e
            }

            Log.d(TAG, "Recipe created successfully with id: $newRecipeId")
            cache.invalidate()
            emit(Resource.Success(newRecipeId))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to create recipe: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to create recipe"))
        }
    }

    /**
     * Updates an existing recipe.
     */
    override suspend fun updateRecipe(recipe: Recipe): Flow<Resource<Boolean>> = flow {
        emit(Resource.Loading)
        try {
            val currentUserId = supabaseClient.auth.currentSessionOrNull()?.user?.id

            if (currentUserId == null) {
                emit(Resource.Error("User not authenticated"))
                return@flow
            }

            val existingRecipeResponse = supabaseClient.postgrest["recipes"]
                .select { filter { eq("id", recipe.id) } }
            val existingRecipe = existingRecipeResponse.decodeSingleOrNull<RecipeDto>()

            if (existingRecipe == null) {
                emit(Resource.Error("Recipe not found"))
                return@flow
            }

            if (existingRecipe.userId != currentUserId) {
                emit(Resource.Error("Not authorized to update this recipe"))
                return@flow
            }

            val recipeData = recipe.toUpdateDto(
                preserveUserId = existingRecipe.userId,
                preserveIsOfficial = existingRecipe.isOfficial
            )

            supabaseClient.postgrest["recipes"].update(recipeData) {
                filter { eq("id", recipe.id) }
            }

            withContext(Dispatchers.IO) {
                supabaseClient.postgrest["recipe_ingredients"].delete {
                    filter { eq("recipe_id", recipe.id) }
                }
                recipe.ingredients.forEach { ingredient ->
                    val ingredientData = ingredient.toInsertDto(recipe.id)
                    supabaseClient.postgrest["recipe_ingredients"].insert(ingredientData)
                }

                supabaseClient.postgrest["recipe_steps"].delete {
                    filter { eq("recipe_id", recipe.id) }
                }
                recipe.steps.forEach { step ->
                    val stepData = step.toInsertDto(recipe.id)
                    supabaseClient.postgrest["recipe_steps"].insert(stepData)
                }

                supabaseClient.postgrest["recipe_tags"].delete {
                    filter { eq("recipe_id", recipe.id) }
                }
                recipe.tags.forEach { tag ->
                    val tagData = tag.toRecipeTagInsert(recipe.id)
                    supabaseClient.postgrest["recipe_tags"].insert(tagData)
                }

                supabaseClient.postgrest["recipe_images"].delete {
                    filter { eq("recipe_id", recipe.id) }
                }
                recipe.images.forEach { image ->
                    val imageData = image.toInsertDto(recipe.id)
                    supabaseClient.postgrest["recipe_images"].insert(imageData)
                }
            }

            cache.invalidate()
            emit(Resource.Success(true))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to update recipe: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to update recipe"))
        }
    }

    /**
     * Deletes a recipe.
     */
    override suspend fun deleteRecipe(id: String): Flow<Resource<Boolean>> = flow {
        emit(Resource.Loading)
        try {
            val currentUserId = supabaseClient.auth.currentSessionOrNull()?.user?.id

            if (currentUserId == null) {
                emit(Resource.Error("User not authenticated"))
                return@flow
            }

            val existingRecipeResponse = supabaseClient.postgrest["recipes"]
                .select { filter { eq("id", id) } }
            val existingRecipe = existingRecipeResponse.decodeSingleOrNull<RecipeDto>()

            if (existingRecipe == null) {
                emit(Resource.Error("Recipe not found"))
                return@flow
            }

            if (existingRecipe.userId != currentUserId) {
                emit(Resource.Error("Not authorized to delete this recipe"))
                return@flow
            }

            Log.d(TAG, "Deleting recipe: $id")
            supabaseClient.postgrest["recipes"].delete {
                filter { eq("id", id) }
            }
            cache.invalidate()
            Log.d(TAG, "Recipe deleted successfully: $id")
            emit(Resource.Success(true))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to delete recipe $id: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to delete recipe"))
        }
    }

    /**
     * Fetches all tags.
     */
    override suspend fun getTags(): Flow<Resource<List<Tag>>> = flow {
        emit(Resource.Loading)
        try {
            Log.d(TAG, "Fetching tags")
            val response = supabaseClient.postgrest["tags"].select()
            val tagDtos = response.decodeList<TagDto>()
            Log.d(TAG, "Fetched ${tagDtos.size} tags: ${tagDtos.map { it.name }}")

            val tags = tagDtos.map { Tag(id = it.id, name = it.name) }
            emit(Resource.Success(tags))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get tags: ${e.message}", e)
            emit(Resource.Error(e.message ?: "Failed to get tags"))
        }
    }
}
