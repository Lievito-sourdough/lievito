package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.repository.BakingRepository
import kotlinx.coroutines.flow.Flow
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

class ReadBakingUseCaseTest {

    private lateinit var repository: BakingRepository
    private lateinit var readBakingUseCase: ReadBakingUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        readBakingUseCase = ReadBakingUseCase(repository)
    }

    @Nested
    inner class ReadBaking {
        @Test
        fun `readBaking returns baking when found`() = runTest {
            val bakingId = "baking-1"
            val expectedBaking = Baking(
                id = bakingId,
                recipeId = "recipe-1",
                portions = 2.0f,
                starterId = "starter-1"
            )
            whenever(repository.readPreference(bakingId)).thenReturn(flowOf(expectedBaking))

            val result = readBakingUseCase(bakingId).first()

            assertEquals(expectedBaking, result)
            verify(repository).readPreference(bakingId)
        }

        @Test
        fun `readBaking returns null when not found`() = runTest {
            val bakingId = "nonexistent"
            whenever(repository.readPreference(bakingId)).thenReturn(flowOf(null))

            val result = readBakingUseCase(bakingId).first()

            assertNull(result)
            verify(repository).readPreference(bakingId)
        }

        @Test
        fun `readBaking calls repository with correct id`() = runTest {
            val bakingId = "baking-42"
            whenever(repository.readPreference(bakingId)).thenReturn(flowOf(null))

            readBakingUseCase(bakingId).first()

            verify(repository).readPreference(bakingId)
        }
    }
}
