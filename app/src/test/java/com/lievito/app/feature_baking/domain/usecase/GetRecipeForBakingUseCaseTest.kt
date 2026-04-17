package com.lievito.app.feature_baking.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class GetRecipeForBakingUseCaseTest {

    private lateinit var repository: RecipeRepository
    private lateinit var useCase: GetRecipeForBakingUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = GetRecipeForBakingUseCase(repository)
    }

    @Nested
    inner class Invoke {
        @Test
        fun `returns recipe when found`() = runTest {
            val recipe = createRecipe(id = "recipe-1", name = "Sourdough Bread")
            whenever(repository.getRecipeById("recipe-1")).thenReturn(flowOf(Resource.Success(recipe)))

            val result = useCase("recipe-1").first()

            assertTrue(result is Resource.Success)
            assertEquals("Sourdough Bread", (result as Resource.Success).data?.name)
        }

        @Test
        fun `returns null when recipe not found`() = runTest {
            whenever(repository.getRecipeById("non-existent")).thenReturn(flowOf(Resource.Success(null)))

            val result = useCase("non-existent").first()

            assertTrue(result is Resource.Success)
            assertNull((result as Resource.Success).data)
        }

        @Test
        fun `returns error on failure`() = runTest {
            whenever(repository.getRecipeById("recipe-1")).thenReturn(flowOf(Resource.Error("Network error")))

            val result = useCase("recipe-1").first()

            assertTrue(result is Resource.Error)
            assertEquals("Network error", (result as Resource.Error).message)
        }

        @Test
        fun `passes recipe id to repository`() = runTest {
            whenever(repository.getRecipeById("recipe-123")).thenReturn(flowOf(Resource.Success(null)))

            useCase("recipe-123").first()

            verify(repository).getRecipeById("recipe-123")
        }
    }
}
