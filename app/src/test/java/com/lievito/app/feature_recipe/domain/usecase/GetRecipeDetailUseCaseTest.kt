package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class GetRecipeDetailUseCaseTest {
    private lateinit var repository: RecipeRepository
    private lateinit var useCase: GetRecipeDetailUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = GetRecipeDetailUseCase(repository)
    }

    @Test
    fun `getRecipeById returns recipe`() = runTest {
        val recipe = createRecipe(id = "recipe-1", name = "My Sourdough")
        whenever(repository.getRecipeById("recipe-1")).thenReturn(flowOf(Resource.Success(recipe)))

        val result = useCase("recipe-1").first()

        assertTrue(result is Resource.Success)
        assertEquals("My Sourdough", (result as Resource.Success).data?.name)
    }

    @Test
    fun `getRecipeById returns null for non-existent recipe`() = runTest {
        whenever(repository.getRecipeById("non-existent")).thenReturn(
            flowOf(Resource.Success(null))
        )

        val result = useCase("non-existent").first()

        assertTrue(result is Resource.Success)
        assertNull((result as Resource.Success).data)
    }

    @Test
    fun `getRecipeById returns error on failure`() = runTest {
        whenever(repository.getRecipeById(any())).thenReturn(
            flowOf(Resource.Error("Not found"))
        )

        val result = useCase("recipe-1").first()

        assertTrue(result is Resource.Error)
    }

    @Test
    fun `getRecipeById passes id to repository`() = runTest {
        whenever(repository.getRecipeById("recipe-123")).thenReturn(
            flowOf(Resource.Success(null))
        )

        useCase("recipe-123").first()

        verify(repository).getRecipeById("recipe-123")
    }
}
