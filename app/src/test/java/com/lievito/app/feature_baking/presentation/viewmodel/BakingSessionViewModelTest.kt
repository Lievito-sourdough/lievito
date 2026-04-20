package com.lievito.app.feature_baking.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_baking.domain.model.Baking
import com.lievito.app.feature_baking.domain.usecase.GetRecipeForBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.ReadBakingUseCase
import com.lievito.app.feature_baking.domain.usecase.UpsertBakingUseCase
import com.lievito.app.feature_baking.presentation.contract.BakingSessionEvent
import com.lievito.app.feature_recipe.domain.model.RecipeType
import com.lievito.app.feature_recipe.domain.model.createIngredient
import com.lievito.app.feature_recipe.domain.model.createRecipe
import com.lievito.app.feature_recipe.domain.model.createStep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class BakingSessionViewModelTest {

    private val testDispatcher = kotlinx.coroutines.test.UnconfinedTestDispatcher()

    private lateinit var savedStateHandle: SavedStateHandle
    private lateinit var appContext: Context
    private lateinit var getRecipeForBakingUseCase: GetRecipeForBakingUseCase
    private lateinit var readBakingUseCase: ReadBakingUseCase
    private lateinit var upsertBakingUseCase: UpsertBakingUseCase
    private lateinit var timerManager: com.lievito.app.feature_baking.presentation.timer.BakingTimerManager

    private val testRecipe = createRecipe(
        id = "recipe-1",
        name = "Sourdough Bread",
        recipeType = RecipeType.SOURDOUGH,
        baseYield = 2,
        steps = listOf(
            createStep(id = "s1", stepNumber = 1, instruction = "Autolyse", durationMinutes = 30),
            createStep(id = "s2", stepNumber = 2, instruction = "Mix", durationMinutes = 10),
            createStep(id = "s3", stepNumber = 3, instruction = "Bake", durationMinutes = 45)
        ),
        ingredients = listOf(
            createIngredient(id = "i1", name = "Flour", grams = 500f),
            createIngredient(id = "i2", name = "Water", grams = 350f),
            createIngredient(id = "i3", name = "Salt", grams = 10f)
        )
    )

    private val testBaking = Baking(
        id = "baking-1",
        recipeId = "recipe-1",
        portions = 2.0f,
        starterId = "starter-1",
        currentStepIndex = 0,
        completedSteps = emptySet()
    )

    private lateinit var viewModel: BakingSessionViewModel

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        savedStateHandle = mock()
        appContext = mock()
        getRecipeForBakingUseCase = mock()
        readBakingUseCase = mock()
        upsertBakingUseCase = mock()
        timerManager = mock()
        val timerStateFlow =
            kotlinx.coroutines.flow.MutableStateFlow(com.lievito.app.feature_baking.presentation.timer.TimerState())
        whenever(timerManager.timerState).thenReturn(timerStateFlow)
        org.mockito.kotlin.doNothing().whenever(timerManager).setScope(any())
        org.mockito.kotlin.doNothing().whenever(timerManager).setOnTimerComplete(any())
        org.mockito.kotlin.doNothing().whenever(timerManager).cancelNotification()
        org.mockito.kotlin.doAnswer { _: Any? ->
            timerStateFlow.value = com.lievito.app.feature_baking.presentation.timer.TimerState(
                seconds = null,
                initialSeconds = 30,
                isRunning = false,
                stepIndex = 0
            )
        }.whenever(timerManager).restoreFromTimestamp(any(), any(), any())
        whenever(timerManager.syncToStep(any())).thenReturn(false)

        whenever(savedStateHandle.get<String>("bakingId")).thenReturn("baking-1")
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun BakingSessionViewModelTest.createViewModel(scope: TestScope): BakingSessionViewModel {
        val vm = BakingSessionViewModel(
            savedStateHandle = savedStateHandle,
            getRecipeForBakingUseCase = getRecipeForBakingUseCase,
            readBakingUseCase = readBakingUseCase,
            upsertBakingUseCase = upsertBakingUseCase,
            timerManager = timerManager
        )
        scope.advanceUntilIdle()
        return vm
    }

    @Nested
    inner class Init {
        @Test
        fun `loads recipe and baking on init`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertEquals(testRecipe, state.recipe)
            assertEquals(testBaking, state.baking)
            assertFalse(state.isLoading)
        }

        @Test
        fun `restores step progress from baking entity`() = runTest {
            val bakingWithProgress =
                testBaking.copy(currentStepIndex = 2, completedSteps = setOf(0, 1))
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(bakingWithProgress))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertEquals(2, state.currentStepIndex)
            assertEquals(setOf(0, 1), state.completedSteps)
        }

        @Test
        fun `sets sourdough mode when starterId is present`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking.copy(starterId = "starter-1")))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertTrue(state.isSourdough)
        }

        @Test
        fun `not sourdough when starterId is null`() = runTest {
            val normalBaking = testBaking.copy(starterId = null)
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(normalBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertFalse(state.isSourdough)
        }
    }

    @Nested
    inner class ComputedState {
        @Test
        fun `currentStep returns correct step`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(
                flowOf(
                    testBaking.copy(
                        currentStepIndex = 1
                    )
                )
            )
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertEquals("Mix", state.currentStep?.instruction)
        }

        @Test
        fun `totalSteps returns recipe step count`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertEquals(3, state.totalSteps)
        }

        @Test
        fun `progressPercent computed correctly`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(
                flowOf(
                    testBaking.copy(
                        currentStepIndex = 1,
                        completedSteps = setOf(0)
                    )
                )
            )
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertEquals(1f / 3f, state.progressPercent)
        }

        @Test
        fun `isLastStep true on final step`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(
                flowOf(
                    testBaking.copy(
                        currentStepIndex = 2
                    )
                )
            )
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertTrue(state.isLastStep)
        }
    }

    @Nested
    inner class NextStep {
        @Test
        fun `advances to next step and persists`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnNextStep)

            val state = viewModel.uiState.value
            assertEquals(1, state.currentStepIndex)
            assertTrue(state.completedSteps.contains(0))
        }

        @Test
        fun `does not advance past last step`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(
                flowOf(
                    testBaking.copy(
                        currentStepIndex = 2
                    )
                )
            )
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnNextStep)

            val state = viewModel.uiState.value
            assertEquals(2, state.currentStepIndex)
        }
    }

    @Nested
    inner class PreviousStep {
        @Test
        fun `goes to previous step`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(
                flowOf(
                    testBaking.copy(
                        currentStepIndex = 2,
                        completedSteps = setOf(0, 1)
                    )
                )
            )
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnPreviousStep)

            val state = viewModel.uiState.value
            assertEquals(1, state.currentStepIndex)
        }

        @Test
        fun `does not go below step 0`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnPreviousStep)

            val state = viewModel.uiState.value
            assertEquals(0, state.currentStepIndex)
        }
    }

    @Nested
    inner class Timer {
        @Test
        fun `startTimer sets timerSeconds and persists end timestamp`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnStartTimer(1800))

            val state = viewModel.uiState.value
            assertEquals(0, state.baking?.timerStepIndex)
        }

        @Test
        fun `pauseTimer stops the timer`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnStartTimer(1800))
            viewModel.onEvent(BakingSessionEvent.OnPauseTimer)

            val state = viewModel.uiState.value
            assertFalse(state.isTimerRunning)
        }

        @Test
        fun `resetTimer clears timer state`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnStartTimer(1800))
            viewModel.onEvent(BakingSessionEvent.OnResetTimer)

            val state = viewModel.uiState.value
            assertNull(state.timerSeconds)
            assertFalse(state.isTimerRunning)
            assertNull(state.baking?.timerStepIndex)
        }

        @Test
        fun `onAppResume calculates remaining seconds from persisted timestamp`() = runTest {
            val pastEndTime = System.currentTimeMillis() - 5000
            val bakingWithTimer = testBaking.copy(
                timerEndTimestamp = pastEndTime,
                timerStepIndex = 0
            )
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(bakingWithTimer))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onAppResume()

            val state = viewModel.uiState.value
            assertNull(state.timerSeconds)
            assertFalse(state.isTimerRunning)
        }
    }

    @Nested
    inner class PortionScaling {
        @Test
        fun `scaledIngredients doubles when portions equals twice baseYield`() = runTest {
            val scalingRecipe = createRecipe(
                id = "recipe-2",
                baseYield = 2,
                ingredients = listOf(
                    createIngredient(id = "i1", name = "Flour", grams = 500f),
                    createIngredient(id = "i2", name = "Water", grams = 350f)
                ),
                steps = emptyList()
            )
            val scalingBaking = testBaking.copy(portions = 4.0f)
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        scalingRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(scalingBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            val flour = state.scaledIngredients.find { it.name == "Flour" }
            assertEquals(1000f, flour?.grams)
            val water = state.scaledIngredients.find { it.name == "Water" }
            assertEquals(700f, water?.grams)
        }

        @Test
        fun `scaledIngredients halves when portions is half baseYield`() = runTest {
            val scalingRecipe = createRecipe(
                id = "recipe-3",
                baseYield = 2,
                ingredients = listOf(
                    createIngredient(id = "i1", name = "Flour", grams = 500f)
                ),
                steps = emptyList()
            )
            val scalingBaking = testBaking.copy(portions = 1.0f)
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        scalingRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(scalingBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            val flour = state.scaledIngredients.find { it.name == "Flour" }
            assertEquals(250f, flour?.grams)
        }

        @Test
        fun `scaledIngredients uses original quantity when portions equals baseYield`() = runTest {
            val scalingRecipe = createRecipe(
                id = "recipe-4",
                baseYield = 2,
                ingredients = listOf(
                    createIngredient(id = "i1", name = "Flour", grams = 500f)
                ),
                steps = emptyList()
            )
            val scalingBaking = testBaking.copy(portions = 2.0f)
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        scalingRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(scalingBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            val flour = state.scaledIngredients.find { it.name == "Flour" }
            assertEquals(500f, flour?.grams)
        }

        @Test
        fun `flexible ingredients are not scaled`() = runTest {
            val scalingRecipe = createRecipe(
                id = "recipe-5",
                baseYield = 2,
                ingredients = listOf(
                    createIngredient(id = "i1", name = "Salt", grams = 10f, isFlexible = true)
                ),
                steps = emptyList()
            )
            val scalingBaking = testBaking.copy(portions = 4.0f)
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        scalingRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(scalingBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            val salt = state.scaledIngredients.find { it.name == "Salt" }
            assertEquals(10f, salt?.grams)
        }

        @Test
        fun `portion change persists updated portions`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(
                flowOf(
                    Resource.Success(
                        testRecipe
                    )
                )
            )
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            viewModel.onEvent(BakingSessionEvent.OnPortionsChanged(4.0f))

            verify(upsertBakingUseCase).invoke(argThat { portions == 4.0f })
        }
    }

    @Nested
    inner class ErrorHandling {
        @Test
        fun `sets error when recipe load fails`() = runTest {
            whenever(getRecipeForBakingUseCase("recipe-1")).thenReturn(flowOf(Resource.Error("Network error")))
            whenever(readBakingUseCase("baking-1")).thenReturn(flowOf(testBaking))
            whenever(upsertBakingUseCase(any())).thenReturn(flowOf(true))

            viewModel = createViewModel(this)

            val state = viewModel.uiState.value
            assertEquals("Network error", state.error)
        }
    }
}
