package com.lievito.app.feature_recipe.data.remote.mapper

import com.lievito.app.feature_recipe.data.remote.dto.IngredientDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeImageDto
import com.lievito.app.feature_recipe.data.remote.dto.RecipeStepDto
import com.lievito.app.feature_recipe.data.remote.dto.TagDto
import com.lievito.app.feature_recipe.data.remote.dto.UserRefDto
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.domain.model.Tag
import com.lievito.app.feature_recipe.domain.model.UserRef
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import java.time.Instant

class RecipeMapperTest {

    @Test
    fun `RecipeDto toDomain maps correctly`() {
        val dto = RecipeDto(
            id = "recipe-1",
            userId = "user-1",
            name = "Sourdough",
            description = "A basic sourdough",
            isOfficial = true,
            prepTimeMinutes = 30,
            bakeTimeMinutes = 45,
            restTimeMinutes = 720,
            baseYield = 2,
            createdAt = "2024-01-01T12:00:00Z",
            updatedAt = "2024-01-01T12:00:00Z",
            ingredients = listOf(
                IngredientDto("ing-1", "recipe-1", "Flour", 500f, null, 100f, false, 0)
            ),
            steps = listOf(
                RecipeStepDto("step-1", "recipe-1", 1, "Mix", "Mix flour and water", 10, null)
            ),
            tags = listOf(TagDto("tag-1", "Sourdough")),
            images = listOf(RecipeImageDto("img-1", "recipe-1", "https://example.com/image.jpg", 0, true)),
            author = UserRefDto("user-1", "baker", "Jane Baker", null)
        )

        val domain = dto.toDomain()

        assertEquals("recipe-1", domain.id)
        assertEquals("Sourdough", domain.name)
        assertEquals("A basic sourdough", domain.description)
        assertTrue(domain.isOfficial)
        assertEquals(30, domain.prepTimeMinutes)
        assertEquals(45, domain.bakeTimeMinutes)
        assertEquals(720, domain.restTimeMinutes)
        assertEquals(2, domain.baseYield)
        assertEquals(1, domain.ingredients.size)
        assertEquals(1, domain.steps.size)
        assertEquals(1, domain.tags.size)
        assertEquals(1, domain.images.size)
        assertEquals("https://example.com/image.jpg", domain.images[0].imageUrl)
        assertTrue(domain.images[0].isPrimary)
        assertNotNull(domain.author)
    }

    @Test
    fun `IngredientDto toDomain maps correctly`() {
        val dto = IngredientDto(
            id = "ing-1",
            recipeId = "recipe-1",
            name = "Bread Flour",
            grams = 500f,
            milliliters = null,
            percentage = 100f,
            isFlexible = false,
            displayOrder = 0
        )

        val domain = dto.toDomain()

        assertEquals("ing-1", domain.id)
        assertEquals("Bread Flour", domain.name)
        assertEquals(500f, domain.grams)
        assertNull(domain.milliliters)
        assertEquals(100f, domain.percentage)
        assertFalse(domain.isFlexible)
        assertEquals(0, domain.displayOrder)
    }

    @Test
    fun `IngredientDto with milliliters maps correctly`() {
        val dto = IngredientDto(
            id = "ing-2",
            recipeId = "recipe-1",
            name = "Water",
            grams = null,
            milliliters = 350f,
            percentage = 70f,
            isFlexible = false,
            displayOrder = 1
        )

        val domain = dto.toDomain()

        assertNull(domain.grams)
        assertEquals(350f, domain.milliliters)
    }

    @Test
    fun `RecipeStepDto toDomain maps correctly`() {
        val dto = RecipeStepDto(
            id = "step-1",
            recipeId = "recipe-1",
            stepNumber = 1,
            title = "Mix",
            instruction = "Mix all ingredients",
            durationMinutes = 10,
            imageUrl = "https://example.com/step1.jpg"
        )

        val domain = dto.toDomain()

        assertEquals("step-1", domain.id)
        assertEquals(1, domain.stepNumber)
        assertEquals("Mix", domain.title)
        assertEquals("Mix all ingredients", domain.instruction)
        assertEquals(10, domain.durationMinutes)
        assertEquals("https://example.com/step1.jpg", domain.imageUrl)
    }

    @Test
    fun `RecipeStepDto without optional fields maps correctly`() {
        val dto = RecipeStepDto(
            id = "step-2",
            recipeId = "recipe-1",
            stepNumber = 2,
            title = null,
            instruction = "Knead the dough",
            durationMinutes = null,
            imageUrl = null
        )

        val domain = dto.toDomain()

        assertNull(domain.title)
        assertNull(domain.durationMinutes)
        assertNull(domain.imageUrl)
    }

    @Test
    fun `TagDto toDomain maps correctly`() {
        val dto = TagDto(
            id = "tag-1",
            name = "Sourdough"
        )

        val domain = dto.toDomain()

        assertEquals("tag-1", domain.id)
        assertEquals("Sourdough", domain.name)
    }

    @Test
    fun `UserRefDto toDomain maps correctly`() {
        val dto = UserRefDto(
            userId = "user-1",
            username = "baker_jane",
            displayName = "Jane Baker",
            avatarUrl = "https://example.com/avatar.jpg"
        )

        val domain = dto.toDomain()

        assertEquals("user-1", domain.userId)
        assertEquals("baker_jane", domain.username)
        assertEquals("Jane Baker", domain.displayName)
        assertEquals("https://example.com/avatar.jpg", domain.avatarUrl)
    }

    @Test
    fun `RecipeDto with empty collections maps correctly`() {
        val dto = RecipeDto(
            id = "recipe-2",
            userId = null,
            name = "Simple Bread",
            description = null,
            isOfficial = false,
            prepTimeMinutes = null,
            bakeTimeMinutes = null,
            restTimeMinutes = null,
            baseYield = 1,
            createdAt = "2024-01-01T12:00:00Z",
            updatedAt = "2024-01-01T12:00:00Z",
            ingredients = emptyList(),
            steps = emptyList(),
            tags = emptyList(),
            images = emptyList(),
            author = null
        )

        val domain = dto.toDomain()

        assertEquals("Simple Bread", domain.name)
        assertNull(domain.description)
        assertFalse(domain.isOfficial)
        assertNull(domain.prepTimeMinutes)
        assertTrue(domain.ingredients.isEmpty())
        assertTrue(domain.steps.isEmpty())
        assertTrue(domain.tags.isEmpty())
        assertTrue(domain.images.isEmpty())
        assertNull(domain.author)
    }

    @Test
    fun `RecipeImageDto toDomain maps correctly`() {
        val dto = RecipeImageDto(
            id = "img-1",
            recipeId = "recipe-1",
            imageUrl = "https://example.com/bread.jpg",
            displayOrder = 2,
            isPrimary = true
        )

        val domain = dto.toDomain()

        assertEquals("img-1", domain.id)
        assertEquals("recipe-1", domain.recipeId)
        assertEquals("https://example.com/bread.jpg", domain.imageUrl)
        assertEquals(2, domain.displayOrder)
        assertTrue(domain.isPrimary)
    }

    @Test
    fun `RecipeDto with multiple images maps correctly`() {
        val dto = RecipeDto(
            id = "recipe-1",
            userId = "user-1",
            name = "Gallery Bread",
            description = null,
            isOfficial = false,
            prepTimeMinutes = null,
            bakeTimeMinutes = null,
            restTimeMinutes = null,
            baseYield = 1,
            createdAt = "2024-01-01T12:00:00Z",
            updatedAt = "2024-01-01T12:00:00Z",
            ingredients = emptyList(),
            steps = emptyList(),
            tags = emptyList(),
            images = listOf(
                RecipeImageDto("img-2", "recipe-1", "https://example.com/crumb.jpg", 1, false),
                RecipeImageDto("img-1", "recipe-1", "https://example.com/loaf.jpg", 0, true)
            ),
            author = null
        )

        val domain = dto.toDomain()

        assertEquals(2, domain.images.size)
        assertEquals("https://example.com/loaf.jpg", domain.primaryImage?.imageUrl)
        assertTrue(domain.primaryImage?.isPrimary == true)
    }
}
