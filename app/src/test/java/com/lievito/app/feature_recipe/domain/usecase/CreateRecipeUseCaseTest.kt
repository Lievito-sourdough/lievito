package com.lievito.app.feature_recipe.domain.usecase

import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_recipe.domain.model.Recipe
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.model.createUserRef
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

class CreateRecipeUseCaseTest {
    private lateinit var repository: RecipeRepository
    private lateinit var useCase: CreateRecipeUseCase

    @BeforeEach
    fun setup() {
        repository = mock()
        useCase = CreateRecipeUseCase(repository)
    }

    @Nested
    inner class SuccessTests {
        @Test
        fun `createRecipe returns new id on success`() = runTest {
            val recipe = createRecipe(name = "New Sourdough")
            whenever(repository.createRecipe(any())).thenReturn(
                flowOf(Resource.Success("new-id-123"))
            )

            val result = useCase(recipe).first()

            assertTrue(result is Resource.Success)
            assertEquals("new-id-123", (result as Resource.Success).data)
        }

        @Test
        fun `createRecipe passes recipe to repository`() = runTest {
            val recipe = createRecipe(name = "Test Recipe")
            whenever(repository.createRecipe(recipe)).thenReturn(
                flowOf(Resource.Success("id"))
            )

            useCase(recipe).first()

            verify(repository).createRecipe(recipe)
        }

        @Test
        fun `createRecipe returns loading then success`() = runTest {
            val recipe = createRecipe()
            whenever(repository.createRecipe(any())).thenReturn(
                flowOf(Resource.Loading, Resource.Success("id"))
            )

            val results = mutableListOf<Resource<String>>()
            useCase(recipe).collect { results.add(it) }

            assertTrue(results[0] is Resource.Loading)
            assertTrue(results[1] is Resource.Success)
        }
    }

    @Nested
    inner class ErrorTests {
        @Test
        fun `createRecipe returns error on failure`() = runTest {
            val recipe = createRecipe()
            whenever(repository.createRecipe(any())).thenReturn(
                flowOf(Resource.Error("Insert failed"))
            )

            val result = useCase(recipe).first()

            assertTrue(result is Resource.Error)
            assertEquals("Insert failed", (result as Resource.Error).message)
        }
    }
}
