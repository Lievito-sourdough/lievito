package com.lievito.app.feature_recipe.data.remote.mapper

import com.lievito.app.feature_recipe.data.remote.dto.IngredientDto
import com.lievito.app.feature_recipe.data.remote.dto.IngredientInsertDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeImageDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeImageInsertDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeInsertDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeStepDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeStepInsertDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeTagInsertDto
import com.lievito.app.feature_recipe.data.remote.dto.TagDto
import com.lievito.app.feature_recipe.data.remote.dto.UserRefDto
import com.lievito.app.feature_recipe.domain.model.FlourType
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeImage
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.model.UserRef
import java.time.Instant

/**
 * Extension functions for converting between DTOs and domain models
 * @see com.lievito.app.feature_recipe.data.remote.dto for DTOs
 * They are extension functions to avoid circular dependencies
 */

fun RecipeDto.toDomain(): Recipe = Recipe(
    id = id,
    author = author?.toDomain(),
    name = name,
    description = description,
    images = images.map { it.toDomain() },
    isOfficial = isOfficial,
    recipeType = RecipeType.valueOf(recipeType),
    flourType = flourType?.let { FlourType.valueOf(it) },
    prepTimeMinutes = prepTimeMinutes,
    bakeTimeMinutes = bakeTimeMinutes,
    restTimeMinutes = restTimeMinutes,
    baseYield = baseYield,
    rating = rating,
    ingredients = ingredients.map { it.toDomain() },
    steps = steps.map { it.toDomain() },
    tags = tags.map { it.toDomain() },
    createdAt = Instant.parse(createdAt),
    updatedAt = Instant.parse(updatedAt)
)

fun IngredientDto.toDomain(): Ingredient = Ingredient(
    id = id,
    name = name,
    grams = grams,
    milliliters = milliliters,
    percentage = percentage,
    isFlexible = isFlexible,
    displayOrder = displayOrder
)

fun RecipeStepDto.toDomain(): RecipeStep = RecipeStep(
    id = id,
    stepNumber = stepNumber,
    title = title,
    instruction = instruction,
    durationMinutes = durationMinutes,
    imageUrl = imageUrl
)

fun TagDto.toDomain(): Tag = Tag(
    id = id,
    name = name
)

fun UserRefDto.toDomain(): UserRef = UserRef(
    userId = userId,
    username = username,
    displayName = displayName,
    avatarUrl = avatarUrl
)

fun RecipeImageDto.toDomain(): RecipeImage = RecipeImage(
    id = id,
    imageUrl = imageUrl,
    displayOrder = displayOrder,
    isPrimary = isPrimary
)

fun Recipe.toInsertDto(userId: String): RecipeInsertDto = RecipeInsertDto(
    userId = userId,
    name = name,
    description = description,
    isOfficial = isOfficial,
    recipeType = recipeType.name,
    flourType = flourType?.name,
    prepTimeMinutes = prepTimeMinutes,
    bakeTimeMinutes = bakeTimeMinutes,
    restTimeMinutes = restTimeMinutes,
    baseYield = baseYield
)

fun Recipe.toUpdateDto(preserveUserId: String, preserveIsOfficial: Boolean): RecipeInsertDto =
    RecipeInsertDto(
        userId = preserveUserId,
        name = name,
        description = description,
        isOfficial = preserveIsOfficial,
        recipeType = recipeType.name,
        flourType = flourType?.name,
        prepTimeMinutes = prepTimeMinutes,
        bakeTimeMinutes = bakeTimeMinutes,
        restTimeMinutes = restTimeMinutes,
        baseYield = baseYield
    )

fun Ingredient.toInsertDto(recipeId: String): IngredientInsertDto = IngredientInsertDto(
    recipeId = recipeId,
    name = name,
    grams = grams,
    milliliters = milliliters,
    percentage = percentage,
    isFlexible = isFlexible,
    displayOrder = displayOrder
)

fun RecipeStep.toInsertDto(recipeId: String): RecipeStepInsertDto = RecipeStepInsertDto(
    recipeId = recipeId,
    stepNumber = stepNumber,
    title = title,
    instruction = instruction,
    durationMinutes = durationMinutes,
    imageUrl = imageUrl
)

fun Tag.toRecipeTagInsert(recipeId: String): RecipeTagInsertDto = RecipeTagInsertDto(
    recipeId = recipeId,
    tagId = id
)

fun RecipeImage.toInsertDto(recipeId: String): RecipeImageInsertDto = RecipeImageInsertDto(
    recipeId = recipeId,
    imageUrl = imageUrl,
    displayOrder = displayOrder,
    isPrimary = isPrimary
)
