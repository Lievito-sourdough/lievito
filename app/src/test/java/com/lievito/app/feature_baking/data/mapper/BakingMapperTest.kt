package com.lievito.app.feature_baking.data.mapper

import com.lievito.app.feature_baking.data.local.entity.BakingEntity
import com.lievito.app.feature_baking.domain.model.Baking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class BakingMapperTest {

    @Nested
    inner class ToDomain {
        @Test
        fun `maps all fields including new ones`() {
            val entity = BakingEntity(
                id = "baking-1",
                recipeId = "recipe-1",
                portions = 2.0f,
                starterId = "starter-1",
                currentStepIndex = 3,
                completedSteps = "0,1,2",
                timerEndTimestamp = 1700000000000L,
                timerStepIndex = 2
            )

            val result = entity.toDomain()

            assertEquals("baking-1", result.id)
            assertEquals("recipe-1", result.recipeId)
            assertEquals(2.0f, result.portions)
            assertEquals("starter-1", result.starterId)
            assertEquals(3, result.currentStepIndex)
            assertEquals(setOf(0, 1, 2), result.completedSteps)
            assertEquals(1700000000000L, result.timerEndTimestamp)
            assertEquals(2, result.timerStepIndex)
        }

        @Test
        fun `maps defaults for new fields when empty string`() {
            val entity = BakingEntity(
                id = "baking-2",
                recipeId = null,
                portions = 1.0f,
                starterId = null
            )

            val result = entity.toDomain()

            assertEquals(0, result.currentStepIndex)
            assertEquals(emptySet<Int>(), result.completedSteps)
            assertEquals(null, result.timerEndTimestamp)
            assertEquals(null, result.timerStepIndex)
        }
    }

    @Nested
    inner class ToEntity {
        @Test
        fun `maps all fields including new ones`() {
            val domain = Baking(
                id = "baking-1",
                recipeId = "recipe-1",
                portions = 2.0f,
                starterId = "starter-1",
                currentStepIndex = 3,
                completedSteps = setOf(0, 1, 2),
                timerEndTimestamp = 1700000000000L,
                timerStepIndex = 2
            )

            val result = domain.toEntity()

            assertEquals("baking-1", result.id)
            assertEquals("recipe-1", result.recipeId)
            assertEquals(2.0f, result.portions)
            assertEquals("starter-1", result.starterId)
            assertEquals(3, result.currentStepIndex)
            assertEquals("0,1,2", result.completedSteps)
            assertEquals(1700000000000L, result.timerEndTimestamp)
            assertEquals(2, result.timerStepIndex)
        }

        @Test
        fun `maps defaults for new fields when empty set`() {
            val domain = Baking(
                id = "baking-2",
                recipeId = null,
                portions = 1.0f,
                starterId = null
            )

            val result = domain.toEntity()

            assertEquals(0, result.currentStepIndex)
            assertEquals("", result.completedSteps)
            assertEquals(null, result.timerEndTimestamp)
            assertEquals(null, result.timerStepIndex)
        }
    }

    @Test
    fun `toDomain and toEntity are reversible with new fields`() {
        val original = Baking(
            id = "baking-1",
            recipeId = "recipe-1",
            portions = 2.5f,
            starterId = "starter-1",
            currentStepIndex = 3,
            completedSteps = setOf(0, 1, 2),
            timerEndTimestamp = 1700000000000L,
            timerStepIndex = 2
        )

        val entity = original.toEntity()
        val restored = entity.toDomain()

        assertEquals(original, restored)
    }
}
