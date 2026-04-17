package com.lievito.app.feature_baking.domain.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class BakingTest {

    @Nested
    inner class Fields {
        @Test
        fun `Baking holds all fields correctly`() {
            val baking = Baking(
                id = "baking-1",
                recipeId = "recipe-1",
                portions = 2.5f,
                starterId = "starter-1",
                currentStepIndex = 3,
                completedSteps = setOf(0, 1, 2),
                timerEndTimestamp = 1700000000000L,
                timerStepIndex = 2
            )

            assertEquals("baking-1", baking.id)
            assertEquals("recipe-1", baking.recipeId)
            assertEquals(2.5f, baking.portions)
            assertEquals("starter-1", baking.starterId)
            assertEquals(3, baking.currentStepIndex)
            assertEquals(setOf(0, 1, 2), baking.completedSteps)
            assertEquals(1700000000000L, baking.timerEndTimestamp)
            assertEquals(2, baking.timerStepIndex)
        }

        @Test
        fun `Baking defaults currentStepIndex to zero`() {
            val baking = Baking(
                id = "baking-2",
                recipeId = "recipe-1",
                portions = 1.0f,
                starterId = null
            )

            assertEquals(0, baking.currentStepIndex)
        }

        @Test
        fun `Baking defaults completedSteps to empty set`() {
            val baking = Baking(
                id = "baking-3",
                recipeId = "recipe-1",
                portions = 1.0f,
                starterId = null
            )

            assertEquals(emptySet<Int>(), baking.completedSteps)
        }

        @Test
        fun `Baking defaults timer fields to null`() {
            val baking = Baking(
                id = "baking-4",
                recipeId = "recipe-1",
                portions = 1.0f,
                starterId = null
            )

            assertEquals(null, baking.timerEndTimestamp)
            assertEquals(null, baking.timerStepIndex)
        }
    }

    @Nested
    inner class Copy {
        @Test
        fun `copy creates new instance with updated currentStepIndex`() {
            val original = Baking(
                id = "baking-1",
                recipeId = "recipe-1",
                portions = 1.0f,
                starterId = null,
                currentStepIndex = 0,
                completedSteps = emptySet()
            )
            val updated = original.copy(currentStepIndex = 2, completedSteps = setOf(0, 1))

            assertEquals(0, original.currentStepIndex)
            assertEquals(2, updated.currentStepIndex)
            assertEquals(emptySet<Int>(), original.completedSteps)
            assertEquals(setOf(0, 1) as Set<Int>, updated.completedSteps)
        }

        @Test
        fun `copy updates timer fields`() {
            val original = Baking(
                id = "baking-1",
                recipeId = "recipe-1",
                portions = 1.0f,
                starterId = null
            )
            val endTime = System.currentTimeMillis() + 30 * 60 * 1000
            val updated = original.copy(timerEndTimestamp = endTime, timerStepIndex = 3)

            assertEquals(null, original.timerEndTimestamp)
            assertEquals(endTime, updated.timerEndTimestamp)
            assertEquals(3, updated.timerStepIndex)
        }
    }
}
