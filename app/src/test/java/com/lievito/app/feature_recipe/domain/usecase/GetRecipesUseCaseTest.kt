package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.model.createUserRef
import com.lievito.app.feature_recipe.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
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

class GetRecipesUseCaseTest {
    private lateinit var repository: RecipeRepository
    private lateinit var useCase: GetRecipesUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = GetRecipesUseCase(repository)
    }

    @Test
    fun `getRecipes returns list of recipes`() = runTest {
        val recipes = listOf(
            createRecipe(id = "1", name = "Sourdough"),
            createRecipe(id = "2", name = "Rye Bread")
        )
        whenever(repository.getRecipes(null)).thenReturn(flowOf(Resource.Success(recipes)))

        val result = useCase(filters = null).first()

        assertTrue(result is Resource.Success)
        assertEquals(2, (result as Resource.Success).data.size)
    }

    @Test
    fun `getRecipes returns loading then success`() = runTest {
        val recipes = listOf(createRecipe(id = "1"))
        whenever(repository.getRecipes(null)).thenReturn(
            flowOf(Resource.Loading, Resource.Success(recipes))
        )

        val results = mutableListOf<Resource<List<Recipe>>>()
        useCase(filters = null).collect { results.add(it) }

        assertTrue(results[0] is Resource.Loading)
        assertTrue(results[1] is Resource.Success)
    }

    @Test
    fun `getRecipes passes filters to repository`() = runTest {
        val filters = RecipeFilters(tags = listOf("sourdough"))
        whenever(repository.getRecipes(filters)).thenReturn(flowOf(Resource.Success(emptyList())))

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
        val officialRecipes = listOf(
            createRecipe(id = "1", name = "Official Sourdough", isOfficial = true)
        )
        whenever(repository.getRecipes(filters)).thenReturn(flowOf(Resource.Success(officialRecipes)))

        val result = useCase(filters).first()

        assertTrue(result is Resource.Success)
        assertTrue((result as Resource.Success).data.all { it.isOfficial })
    }
}
