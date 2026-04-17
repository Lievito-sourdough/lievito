package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.repository.BakingRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DeleteBakingUseCaseTest {

    private lateinit var repository: BakingRepository
    private lateinit var deleteBakingUseCase: DeleteBakingUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        deleteBakingUseCase = DeleteBakingUseCase(repository)
    }

    @Nested
    inner class DeleteBaking {
        @Test
        fun `deleteBaking returns true on success`() = runTest {
            val bakingId = "baking-1"
            whenever(repository.deleteBaking(bakingId)).thenReturn(flowOf(true))

            val result = deleteBakingUseCase(bakingId).first()

            assertTrue(result)
            verify(repository).deleteBaking(bakingId)
        }

        @Test
        fun `deleteBaking returns false when baking not found`() = runTest {
            val bakingId = "nonexistent"
            whenever(repository.deleteBaking(bakingId)).thenReturn(flowOf(false))

            val result = deleteBakingUseCase(bakingId).first()

            assertEquals(false, result)
        }

        @Test
        fun `deleteBaking calls repository with correct id`() = runTest {
            val bakingId = "baking-42"
            whenever(repository.deleteBaking(bakingId)).thenReturn(flowOf(true))

            deleteBakingUseCase(bakingId).first()

            verify(repository).deleteBaking(bakingId)
        }
    }
}
