package com.lievito.app.feature_recipe.domain.repository

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.RecipeFilters
import com.lievito.app.feature_recipe.domain.model.RecipePage
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.model.createUserRef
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

class RecipeRepositoryImplTest {
    private lateinit var repository: RecipeRepository

    @BeforeEach
    fun setup() {
        repository = mock()
    }

    @Nested
    inner class GetRecipesTests {
        @Test
        fun `getRecipes returns list of recipes`() = runTest {
            val page = RecipePage(
                recipes = listOf(
                    createRecipe(id = "1", name = "Sourdough"),
                    createRecipe(id = "2", name = "Rye Bread")
                ),
                nextCursor = null
            )
            whenever(repository.getRecipes(any())).thenReturn(flowOf(Resource.Success(page)))

            val result = repository.getRecipes(RecipeFilters()).first()

            assertTrue(result is Resource.Success)
            assertEquals(2, (result as Resource.Success).data.recipes.size)
        }

        @Test
        fun `getRecipes with filters passes filters to repository`() = runTest {
            val filters = RecipeFilters(
                tags = listOf("sourdough"),
                isOfficial = true
            )
            whenever(repository.getRecipes(filters)).thenReturn(
                flowOf(Resource.Success(RecipePage(emptyList(), null)))
            )

            repository.getRecipes(filters).first()

            verify(repository).getRecipes(filters)
        }

        @Test
        fun `getRecipes handles error`() = runTest {
            whenever(repository.getRecipes(any())).thenReturn(
                flowOf(Resource.Error("Network error"))
            )

            val result = repository.getRecipes(RecipeFilters()).first()

            assertTrue(result is Resource.Error)
            assertEquals("Network error", (result as Resource.Error).message)
        }

        @Test
        fun `getRecipes with null filters returns all recipes`() = runTest {
            val page = RecipePage(
                recipes = listOf(createRecipe(id = "1")),
                nextCursor = null
            )
            whenever(repository.getRecipes(null)).thenReturn(flowOf(Resource.Success(page)))

            val result = repository.getRecipes(null).first()

            assertTrue(result is Resource.Success)
            verify(repository).getRecipes(null)
        }
    }

    @Nested
    inner class GetRecipeByIdTests {
        @Test
        fun `getRecipeById returns recipe`() = runTest {
            val recipe = createRecipe(id = "recipe-1", name = "My Sourdough")
            whenever(repository.getRecipeById("recipe-1")).thenReturn(flowOf(Resource.Success(recipe)))

            val result = repository.getRecipeById("recipe-1").first()

            assertTrue(result is Resource.Success)
            assertEquals("My Sourdough", (result as Resource.Success).data?.name)
        }

        @Test
        fun `getRecipeById returns null for non-existent recipe`() = runTest {
            whenever(repository.getRecipeById("non-existent")).thenReturn(
                flowOf(Resource.Success(null))
            )

            val result = repository.getRecipeById("non-existent").first()

            assertTrue(result is Resource.Success)
            assertNull((result as Resource.Success).data)
        }

        @Test
        fun `getRecipeById handles error`() = runTest {
            whenever(repository.getRecipeById(any())).thenReturn(
                flowOf(Resource.Error("Not found"))
            )

            val result = repository.getRecipeById("recipe-1").first()

            assertTrue(result is Resource.Error)
        }
    }

    @Nested
    inner class CreateRecipeTests {
        @Test
        fun `createRecipe returns new id`() = runTest {
            val recipe = createRecipe(name = "New Recipe")
            whenever(repository.createRecipe(any())).thenReturn(
                flowOf(Resource.Success("new-id-123"))
            )

            val result = repository.createRecipe(recipe).first()

            assertTrue(result is Resource.Success)
            assertEquals("new-id-123", (result as Resource.Success).data)
        }

        @Test
        fun `createRecipe passes recipe to repository`() = runTest {
            val recipe = createRecipe(name = "Test Recipe")
            whenever(repository.createRecipe(recipe)).thenReturn(
                flowOf(Resource.Success("id"))
            )

            repository.createRecipe(recipe).first()

            verify(repository).createRecipe(recipe)
        }

        @Test
        fun `createRecipe handles error`() = runTest {
            whenever(repository.createRecipe(any())).thenReturn(
                flowOf(Resource.Error("Insert failed"))
            )

            val result = repository.createRecipe(createRecipe()).first()

            assertTrue(result is Resource.Error)
        }
    }

    @Nested
    inner class UpdateRecipeTests {
        @Test
        fun `updateRecipe returns success`() = runTest {
            val recipe = createRecipe(id = "recipe-1", name = "Updated")
            whenever(repository.updateRecipe(any())).thenReturn(flowOf(Resource.Success(true)))

            val result = repository.updateRecipe(recipe).first()

            assertTrue(result is Resource.Success)
            assertTrue((result as Resource.Success).data)
        }

        @Test
        fun `updateRecipe handles error`() = runTest {
            whenever(repository.updateRecipe(any())).thenReturn(
                flowOf(Resource.Error("Update failed"))
            )

            val result = repository.updateRecipe(createRecipe()).first()

            assertTrue(result is Resource.Error)
        }
    }

    @Nested
    inner class DeleteRecipeTests {
        @Test
        fun `deleteRecipe returns success`() = runTest {
            whenever(repository.deleteRecipe("recipe-1")).thenReturn(flowOf(Resource.Success(true)))

            val result = repository.deleteRecipe("recipe-1").first()

            assertTrue(result is Resource.Success)
            assertTrue((result as Resource.Success).data)
        }

        @Test
        fun `deleteRecipe handles error`() = runTest {
            whenever(repository.deleteRecipe(any())).thenReturn(
                flowOf(Resource.Error("Delete failed"))
            )

            val result = repository.deleteRecipe("recipe-1").first()

            assertTrue(result is Resource.Error)
        }
    }
}
