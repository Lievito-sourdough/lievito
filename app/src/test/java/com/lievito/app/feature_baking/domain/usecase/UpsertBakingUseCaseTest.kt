package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class UpsertBakingUseCaseTest {

    private lateinit var repository: BakingRepository
    private lateinit var upsertBakingUseCase: UpsertBakingUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        upsertBakingUseCase = UpsertBakingUseCase(repository)
    }

    @Nested
    inner class UpsertBaking {
        @Test
        fun `upsertBaking returns true on success`() = runTest {
            val baking = Baking(
                id = "baking-1",
                recipeId = "recipe-1",
                portions = 2.0f,
                starterId = "starter-1"
            )
            whenever(repository.upsertBaking(any())).thenReturn(flowOf(true))

            val result = upsertBakingUseCase(baking).first()

            assertTrue(result)
            verify(repository).upsertBaking(baking)
        }

        @Test
        fun `upsertBaking returns false on failure`() = runTest {
            val baking = Baking(
                id = "baking-2",
                recipeId = null,
                portions = 1.0f,
                starterId = null
            )
            whenever(repository.upsertBaking(any())).thenReturn(flowOf(false))

            val result = upsertBakingUseCase(baking).first()

            assertEquals(false, result)
        }

        @Test
        fun `upsertBaking delegates to repository`() = runTest {
            val baking = Baking(
                id = "baking-3",
                recipeId = "recipe-2",
                portions = 3.5f,
                starterId = "starter-2"
            )
            whenever(repository.upsertBaking(baking)).thenReturn(flowOf(true))

            upsertBakingUseCase(baking).first()

            verify(repository).upsertBaking(baking)
        }
    }
}
