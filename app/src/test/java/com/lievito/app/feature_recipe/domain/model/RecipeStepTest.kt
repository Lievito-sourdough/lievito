package com.lievito.app.feature_recipe.domain.model

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RecipeStepTest {
    @Test
    fun `step has required fields`() {
        val step = createStep(
            id = "step-1",
            stepNumber = 1,
            title = "Mix flour and water",
            instruction = "Combine bread flour and water in a large bowl."
        )

        assertEquals(1, step.stepNumber)
        assertEquals("Mix flour and water", step.title)
        assertNotNull(step.instruction)
        assertTrue(step.instruction.isNotBlank())
    }

    @Test
    fun `step can have duration and image`() {
        val step = createStep(
            id = "step-2",
            stepNumber = 2,
            title = "Bulk fermentation",
            instruction = "Let the dough rise until doubled.",
            durationMinutes = 240,
            imageUrl = "https://storage.example.com/step2.jpg"
        )

        assertEquals(240, step.durationMinutes)
        assertEquals("https://storage.example.com/step2.jpg", step.imageUrl)
    }

    @Test
    fun `step without title is valid`() {
        val step = createStep(
            id = "step-3",
            stepNumber = 3,
            title = null,
            instruction = "Continue kneading."
        )

        assertNull(step.title)
    }

    @Test
    fun `steps are sortable by stepNumber`() {
        val steps = listOf(
            createStep(id = "3", stepNumber = 3),
            createStep(id = "1", stepNumber = 1),
            createStep(id = "2", stepNumber = 2)
        )

        val sorted = steps.sortedBy { it.stepNumber }

        assertEquals(1, sorted[0].stepNumber)
        assertEquals(2, sorted[1].stepNumber)
        assertEquals(3, sorted[2].stepNumber)
    }
}
