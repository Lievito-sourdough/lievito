package com.lievito.app.feature_recipe.domain.model

import java.time.Instant

fun createRecipe(
    id: String = "recipe-test",
    author: UserRef? = null,
    name: String = "Test Recipe",
    description: String? = null,
    images: List<RecipeImage> = emptyList(),
    isOfficial: Boolean = false,
    recipeType: RecipeType = RecipeType.BREAD,
    flourType: FlourType? = null,
    prepTimeMinutes: Int? = null,
    bakeTimeMinutes: Int? = null,
    restTimeMinutes: Int? = null,
    baseYield: Int = 1,
    ingredients: List<Ingredient> = emptyList(),
    steps: List<RecipeStep> = emptyList(),
    tags: List<Tag> = emptyList(),
    rating: Float? = null
): Recipe = Recipe(
    id = id,
    author = author,
    name = name,
    description = description,
    images = images,
    isOfficial = isOfficial,
    recipeType = recipeType,
    flourType = flourType,
    prepTimeMinutes = prepTimeMinutes,
    bakeTimeMinutes = bakeTimeMinutes,
    restTimeMinutes = restTimeMinutes,
    baseYield = baseYield,
    ingredients = ingredients,
    steps = steps,
    tags = tags,
    rating = rating,
    createdAt = Instant.now(),
    updatedAt = Instant.now(),
)

fun createIngredient(
    id: String = "ing-test",
    name: String = "Test Ingredient",
    grams: Float? = null,
    milliliters: Float? = null,
    percentage: Float? = null,
    isFlexible: Boolean = false,
    displayOrder: Int = 0
): Ingredient = Ingredient(
    id = id,
    name = name,
    grams = grams,
    milliliters = milliliters,
    percentage = percentage,
    isFlexible = isFlexible,
    displayOrder = displayOrder
)

fun createStep(
    id: String = "step-test",
    stepNumber: Int = 1,
    title: String? = null,
    instruction: String = "Test instruction",
    durationMinutes: Int? = null,
    imageUrl: String? = null
): RecipeStep = RecipeStep(
    id = id,
    stepNumber = stepNumber,
    title = title,
    instruction = instruction,
    durationMinutes = durationMinutes,
    imageUrl = imageUrl
)

fun createTag(
    id: String = "tag-test",
    name: String = "Test Tag"
): Tag = Tag(
    id = id,
    name = name
)

fun createUserRef(
    userId: String = "user-test",
    username: String = "testuser",
    displayName: String = "Test User",
    avatarUrl: String? = null
): UserRef = UserRef(
    userId = userId,
    username = username,
    displayName = displayName,
    avatarUrl = avatarUrl
)

fun createRecipeImage(
    id: String = "img-test",
    imageUrl: String = "https://example.com/image.jpg",
    displayOrder: Int = 0,
    isPrimary: Boolean = false
): RecipeImage = RecipeImage(
    id = id,
    imageUrl = imageUrl,
    displayOrder = displayOrder,
    isPrimary = isPrimary
)
