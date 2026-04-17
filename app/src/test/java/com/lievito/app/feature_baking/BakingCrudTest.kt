package com.lievito.app.feature_baking

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import com.lievito.app.feature_baking.domain.usecase.DeleteBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.ReadBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.UpsertBakingUseCase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class BakingCrudTest {

    private lateinit var repository: BakingRepository
    private lateinit var upsertUseCase: UpsertBakingUseCase
    private lateinit var deleteUseCase: DeleteBakingUseCase
    private lateinit var readUseCase: ReadBakingUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        upsertUseCase = UpsertBakingUseCase(repository)
        deleteUseCase = DeleteBakingUseCase(repository)
        readUseCase = ReadBakingUseCase(repository)
    }

    private fun testBaking(
        id: String = "baking-1",
        currentStepIndex: Int = 0,
        completedSteps: Set<Int> = emptySet(),
        timerEndTimestamp: Long? = null,
        timerStepIndex: Int? = null
    ) = Baking(
        id = id,
        recipeId = "recipe-1",
        portions = 2.0f,
        starterId = "starter-1",
        currentStepIndex = currentStepIndex,
        completedSteps = completedSteps,
        timerEndTimestamp = timerEndTimestamp,
        timerStepIndex = timerStepIndex
    )

    @Nested
    inner class Create {
        @Test
        fun `Upsert returns success`() = runTest {
            whenever(repository.upsertBaking(any())).thenReturn(flowOf(true))
            val result = upsertUseCase(testBaking()).first()
            assertTrue(result)
            verify(repository).upsertBaking(testBaking())
        }

        @Test
        fun `Upsert returns failure`() = runTest {
            whenever(repository.upsertBaking(any())).thenReturn(flowOf(false))
            val result = upsertUseCase(testBaking()).first()
            assertEquals(false, result)
        }
    }

    @Nested
    inner class Read {
        @Test
        fun `Read returns baking when exists`() = runTest {
            val baking = testBaking()
            whenever(repository.readPreference(baking.id)).thenReturn(flowOf(baking))
            val result = readUseCase(baking.id).first()
            assertEquals(baking, result)
        }

        @Test
        fun `Read returns null when not exists`() = runTest {
            whenever(repository.readPreference("nonexistent")).thenReturn(flowOf(null))
            val result = readUseCase("nonexistent").first()
            assertNull(result)
        }
    }

    @Nested
    inner class Update {
        @Test
        fun `Update step progress succeeds`() = runTest {
            val original = testBaking()
            val updated = original.copy(currentStepIndex = 2, completedSteps = setOf(0, 1))
            whenever(repository.upsertBaking(updated)).thenReturn(flowOf(true))

            val result = upsertUseCase(updated).first()

            assertTrue(result)
        }

        @Test
        fun `Update timer persists end timestamp and step`() = runTest {
            val original = testBaking()
            val endTime = System.currentTimeMillis() + 30 * 60 * 1000
            val updated = original.copy(timerEndTimestamp = endTime, timerStepIndex = 3)
            whenever(repository.upsertBaking(updated)).thenReturn(flowOf(true))

            val result = upsertUseCase(updated).first()

            assertTrue(result)
        }
    }

    @Nested
    inner class Delete {
        @Test
        fun `Delete returns success`() = runTest {
            val bakingId = testBaking().id
            whenever(repository.deleteBaking(bakingId)).thenReturn(flowOf(true))
            val result = deleteUseCase(bakingId).first()
            assertTrue(result)
        }

        @Test
        fun `Delete returns false when not found`() = runTest {
            whenever(repository.deleteBaking("nonexistent")).thenReturn(flowOf(false))
            val result = deleteUseCase("nonexistent").first()
            assertEquals(false, result)
        }

        @Test
        fun `Delete confirms repository call`() = runTest {
            val bakingId = "baking-to-delete"
            whenever(repository.deleteBaking(bakingId)).thenReturn(flowOf(true))
            deleteUseCase(bakingId).first()
            verify(repository).deleteBaking(bakingId)
        }
    }
}
