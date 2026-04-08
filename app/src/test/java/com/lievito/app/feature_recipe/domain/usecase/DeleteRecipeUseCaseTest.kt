package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class DeleteRecipeUseCaseTest {
    private lateinit var repository: RecipeRepository
    private lateinit var useCase: DeleteRecipeUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = DeleteRecipeUseCase(repository)
    }

    @Nested
    inner class SuccessTests {
        @Test
        fun `deleteRecipe returns true on success`() = runTest {
            whenever(repository.deleteRecipe("recipe-1")).thenReturn(flowOf(Resource.Success(true)))

            val result = useCase("recipe-1").first()

            assertTrue(result is Resource.Success)
            assertTrue((result as Resource.Success).data)
        }

        @Test
        fun `deleteRecipe passes id to repository`() = runTest {
            whenever(repository.deleteRecipe("recipe-123")).thenReturn(flowOf(Resource.Success(true)))

            useCase("recipe-123").first()

            verify(repository).deleteRecipe("recipe-123")
        }
    }

    @Nested
    inner class ErrorTests {
        @Test
        fun `deleteRecipe returns error on failure`() = runTest {
            whenever(repository.deleteRecipe(any())).thenReturn(
                flowOf(Resource.Error("Delete failed"))
            )

            val result = useCase("recipe-1").first()

            assertTrue(result is Resource.Error)
        }

        @Test
        fun `deleteRecipe returns error when not authorized`() = runTest {
            whenever(repository.deleteRecipe(any())).thenReturn(
                flowOf(Resource.Error("Not authorized to delete this recipe"))
            )

            val result = useCase("recipe-1").first()

            assertTrue(result is Resource.Error)
            assertTrue((result as Resource.Error).message.contains("Not authorized"))
        }
    }
}
