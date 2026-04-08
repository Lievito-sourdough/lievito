package com.lievito.app.feature_recipe.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class RecipeTest {
    @Test
    fun `recipe has required fields`() {
        val recipe = createRecipe(
            id = "recipe-1",
            name = "Basic Sourdough",
            isOfficial = true,
            author = null
        )

        assertEquals("Basic Sourdough", recipe.name)
        assertTrue(recipe.isOfficial)
        assertNull(recipe.author)
    }

    @Test
    fun `user recipe has author`() {
        val author = createUserRef(
            userId = "user-123",
            username = "baker_jane",
            displayName = "Jane Baker"
        )

        val recipe = createRecipe(
            id = "recipe-2",
            name = "My Rye Bread",
            isOfficial = false,
            author = author
        )

        assertNotNull(recipe.author)
        assertEquals("user-123", recipe.author?.userId)
        assertEquals("baker_jane", recipe.author?.username)
    }

    @Test
    fun `recipe has empty lists by default`() {
        val recipe = createRecipe()

        assertTrue(recipe.ingredients.isEmpty())
        assertTrue(recipe.steps.isEmpty())
        assertTrue(recipe.tags.isEmpty())
        assertTrue(recipe.images.isEmpty())
    }

    @Nested
    inner class TimeCalculationTests {
        @Test
        fun `totalTimeMinutes returns sum of all time fields`() {
            val recipe = createRecipe(
                prepTimeMinutes = 30,
                bakeTimeMinutes = 45,
                restTimeMinutes = 720
            )

            assertEquals(795, recipe.totalTimeMinutes)
        }

        @Test
        fun `totalTimeMinutes handles nulls`() {
            val recipe = createRecipe(
                prepTimeMinutes = 30,
                bakeTimeMinutes = null,
                restTimeMinutes = null
            )

            assertEquals(30, recipe.totalTimeMinutes)
        }

        @Test
        fun `totalTimeMinutes is zero when all null`() {
            val recipe = createRecipe()

            assertEquals(0, recipe.totalTimeMinutes)
        }
    }

    @Nested
    inner class IngredientAccessTests {
        @Test
        fun `ingredients returns the list`() {
            val flour = createIngredient(id = "1", name = "Flour", grams = 500f)
            val water = createIngredient(id = "2", name = "Water", grams = 350f)

            val recipe = createRecipe(ingredients = listOf(flour, water))

            assertEquals(2, recipe.ingredients.size)
            assertEquals("Flour", recipe.ingredients[0].name)
        }

        @Test
        fun `sortedSteps returns the list sorted by stepNumber`() {
            val step3 = createStep(id = "3", stepNumber = 3, instruction = "Bake")
            val step1 = createStep(id = "1", stepNumber = 1, instruction = "Mix")
            val step2 = createStep(id = "2", stepNumber = 2, instruction = "Knead")

            val recipe = createRecipe(steps = listOf(step3, step1, step2))

            assertEquals(3, recipe.sortedSteps.size)
            assertEquals(1, recipe.sortedSteps[0].stepNumber)
            assertEquals(2, recipe.sortedSteps[1].stepNumber)
            assertEquals(3, recipe.sortedSteps[2].stepNumber)
        }
    }

    @Nested
    inner class ImageAccessTests {
        @Test
        fun `sortedImages returns images sorted by displayOrder`() {
            val img3 = createRecipeImage(id = "3", displayOrder = 2)
            val img1 = createRecipeImage(id = "1", displayOrder = 0)
            val img2 = createRecipeImage(id = "2", displayOrder = 1)

            val recipe = createRecipe(images = listOf(img3, img1, img2))

            assertEquals(3, recipe.sortedImages.size)
            assertEquals("1", recipe.sortedImages[0].id)
            assertEquals("2", recipe.sortedImages[1].id)
            assertEquals("3", recipe.sortedImages[2].id)
        }

        @Test
        fun `primaryImage returns image marked as primary`() {
            val img1 = createRecipeImage(id = "1", isPrimary = false)
            val primaryImg = createRecipeImage(id = "2", isPrimary = true)
            val img3 = createRecipeImage(id = "3", isPrimary = false)

            val recipe = createRecipe(images = listOf(img1, primaryImg, img3))

            assertNotNull(recipe.primaryImage)
            assertEquals("2", recipe.primaryImage?.id)
            assertTrue(recipe.primaryImage?.isPrimary == true)
        }

        @Test
        fun `primaryImage returns first image when no primary is marked`() {
            val img1 = createRecipeImage(id = "1", displayOrder = 0, isPrimary = false)
            val img2 = createRecipeImage(id = "2", displayOrder = 1, isPrimary = false)

            val recipe = createRecipe(images = listOf(img1, img2))

            assertNotNull(recipe.primaryImage)
            assertEquals("1", recipe.primaryImage?.id)
        }

        @Test
        fun `primaryImage returns null when no images`() {
            val recipe = createRecipe()

            assertNull(recipe.primaryImage)
        }

        @Test
        fun `imageUrls returns list of URLs sorted by displayOrder`() {
            val img1 = createRecipeImage(id = "1", imageUrl = "https://example.com/img1.jpg", displayOrder = 0)
            val img2 = createRecipeImage(id = "2", imageUrl = "https://example.com/img2.jpg", displayOrder = 1)

            val recipe = createRecipe(images = listOf(img2, img1))

            assertEquals(2, recipe.imageUrls.size)
            assertEquals("https://example.com/img1.jpg", recipe.imageUrls[0])
            assertEquals("https://example.com/img2.jpg", recipe.imageUrls[1])
        }

        @Test
        fun `imageUrls returns empty list when no images`() {
            val recipe = createRecipe()

            assertTrue(recipe.imageUrls.isEmpty())
        }
    }
}
