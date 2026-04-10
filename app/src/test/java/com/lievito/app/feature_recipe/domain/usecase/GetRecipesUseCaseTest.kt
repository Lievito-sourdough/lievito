package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipePage
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class GetRecipesUseCaseTest {
    private lateinit var repository: RecipeRepository
    private lateinit var useCase: GetRecipesUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = GetRecipesUseCase(repository)
    }

    @Test
    fun `getRecipes returns RecipePage with recipes`() = runTest {
        val page = RecipePage(
            recipes = listOf(
                createRecipe(id = "1", name = "Sourdough"),
                createRecipe(id = "2", name = "Rye Bread")
            ),
            nextCursor = null
        )
        whenever(repository.getRecipes(null)).thenReturn(flowOf(Resource.Success(page)))

        val result = useCase(filters = null).first()

        assertTrue(result is Resource.Success)
        assertEquals(2, (result as Resource.Success).data.recipes.size)
    }

    @Test
    fun `getRecipes returns loading then success`() = runTest {
        val page = RecipePage(
            recipes = listOf(createRecipe(id = "1")),
            nextCursor = null
        )
        whenever(repository.getRecipes(null)).thenReturn(
            flowOf(Resource.Loading, Resource.Success(page))
        )

        val results = mutableListOf<Resource<RecipePage>>()
        useCase(filters = null).collect { results.add(it) }

        assertTrue(results[0] is Resource.Loading)
        assertTrue(results[1] is Resource.Success)
    }

    @Test
    fun `getRecipes passes filters to repository`() = runTest {
        val filters = RecipeFilters(tags = listOf("sourdough"))
        whenever(repository.getRecipes(filters)).thenReturn(flowOf(Resource.Success(RecipePage(emptyList(), null))))

        useCase(filters).first()

        verify(repository).getRecipes(filters)
    }

    @Test
    fun `getRecipes returns error on failure`() = runTest {
        whenever(repository.getRecipes(null)).thenReturn(
            flowOf(Resource.Error("Network error"))
        )

        val result = useCase(filters = null).first()

        assertTrue(result is Resource.Error)
        assertEquals("Network error", (result as Resource.Error).message)
    }

    @Test
    fun `getRecipes with official filter returns only official recipes`() = runTest {
        val filters = RecipeFilters(isOfficial = true)
        val page = RecipePage(
            recipes = listOf(
                createRecipe(id = "1", name = "Official Sourdough", isOfficial = true)
            ),
            nextCursor = null
        )
        whenever(repository.getRecipes(filters)).thenReturn(flowOf(Resource.Success(page)))

        val result = useCase(filters).first()

        assertTrue(result is Resource.Success)
        assertTrue((result as Resource.Success).data.recipes.all { it.isOfficial })
    }
}
