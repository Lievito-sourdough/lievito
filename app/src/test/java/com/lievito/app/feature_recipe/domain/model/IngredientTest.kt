package com.lievito.app.feature_recipe.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class IngredientTest {
    @Test
    fun `ingredient with grams has absolute weight`() {
        val ingredient = createIngredient(
            id = "ing-1",
            name = "Bread Flour",
            grams = 500f
        )

        assertEquals(500f, ingredient.grams)
        assertFalse(ingredient.isFlexible)
    }

    @Test
    fun `liquid ingredient has milliliters`() {
        val ingredient = createIngredient(
            id = "ing-2",
            name = "Water",
            milliliters = 350f
        )

        assertEquals(350f, ingredient.milliliters)
        assertNull(ingredient.grams)
    }

    @Test
    fun `flexible ingredient has no numeric value`() {
        val ingredient = createIngredient(
            id = "ing-3",
            name = "Salt",
            grams = null,
            milliliters = null,
            isFlexible = true
        )

        assertNull(ingredient.grams)
        assertNull(ingredient.milliliters)
        assertTrue(ingredient.isFlexible)
    }

    @Test
    fun `ingredient can have grams and percentage`() {
        val ingredient = createIngredient(
            id = "ing-4",
            name = "Bread Flour",
            grams = 500f,
            percentage = 100f
        )

        assertEquals(500f, ingredient.grams)
        assertEquals(100f, ingredient.percentage)
    }

    @Test
    fun `ingredients are sortable by displayOrder`() {
        val ingredients = listOf(
            createIngredient(id = "1", name = "Water", displayOrder = 3),
            createIngredient(id = "2", name = "Flour", displayOrder = 0),
            createIngredient(id = "3", name = "Salt", displayOrder = 1)
        )

        val sorted = ingredients.sortedBy { it.displayOrder }

        assertEquals("Flour", sorted[0].name)
        assertEquals("Salt", sorted[1].name)
        assertEquals("Water", sorted[2].name)
    }
}
