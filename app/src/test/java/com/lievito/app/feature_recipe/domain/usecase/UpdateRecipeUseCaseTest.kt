package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.createRecipe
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

class UpdateRecipeUseCaseTest {
    private lateinit var repository: RecipeRepository
    private lateinit var useCase: UpdateRecipeUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = UpdateRecipeUseCase(repository)
    }

    @Nested
    inner class SuccessTests {
        @Test
        fun `updateRecipe returns true on success`() = runTest {
            val recipe = createRecipe(id = "recipe-1", name = "Updated")
            whenever(repository.updateRecipe(any())).thenReturn(flowOf(Resource.Success(true)))

            val result = useCase(recipe).first()

            assertTrue(result is Resource.Success)
            assertTrue((result as Resource.Success).data)
        }

        @Test
        fun `updateRecipe passes recipe to repository`() = runTest {
            val recipe = createRecipe(id = "recipe-1")
            whenever(repository.updateRecipe(recipe)).thenReturn(flowOf(Resource.Success(true)))

            useCase(recipe).first()

            verify(repository).updateRecipe(recipe)
        }
    }

    @Nested
    inner class ErrorTests {
        @Test
        fun `updateRecipe returns error on failure`() = runTest {
            val recipe = createRecipe()
            whenever(repository.updateRecipe(any())).thenReturn(
                flowOf(Resource.Error("Update failed"))
            )

            val result = useCase(recipe).first()

            assertTrue(result is Resource.Error)
        }

        @Test
        fun `updateRecipe returns error when not authorized`() = runTest {
            val recipe = createRecipe()
            whenever(repository.updateRecipe(any())).thenReturn(
                flowOf(Resource.Error("Not authorized to update this recipe"))
            )

            val result = useCase(recipe).first()

            assertTrue(result is Resource.Error)
            assertTrue((result as Resource.Error).message.contains("Not authorized"))
        }
    }
}
