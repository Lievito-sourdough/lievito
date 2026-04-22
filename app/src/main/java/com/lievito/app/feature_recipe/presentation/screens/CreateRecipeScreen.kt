package com.lievito.app.feature_recipe.presentation.screens

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropResult
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropperDialog
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropUseCase
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.net.toUri
import com.lievito.app.feature_recipe.domain.model.Ingredient
import com.lievito.app.feature_recipe.domain.model.RecipeStep
import com.lievito.app.feature_recipe.presentation.components.ImagesStep
import com.lievito.app.feature_recipe.presentation.components.InfoStep
import com.lievito.app.feature_recipe.presentation.components.IngredientsStep
import com.lievito.app.feature_recipe.presentation.components.PreviewStep
import com.lievito.app.feature_recipe.presentation.components.StepNavigation
import com.lievito.app.feature_recipe.presentation.components.StepProgressIndicator
import com.lievito.app.feature_recipe.presentation.components.StepsStep
import com.lievito.app.feature_recipe.presentation.components.TypeSelectionStep
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormIntent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormStep
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState
import com.lievito.app.feature_recipe.presentation.viewmodel.CreateRecipeViewModel
import kotlinx.coroutines.flow.Flow

@Composable
fun CreateRecipeScreen(
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    viewModel: CreateRecipeViewModel = hiltViewModel(),
    cameraState: CameraPickerState? = null,
    galleryState: GalleryPickerState? = null
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CreateRecipeScreenContent(
        uiState = uiState,
        onEvent = viewModel::onEvent,
        onIntent = viewModel.intent,
        onNavigateBack = onNavigateBack,
        onSaveSuccess = onSaveSuccess,
        cameraState = cameraState,
        galleryState = galleryState
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateRecipeScreenContent(
    modifier: Modifier = Modifier,
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    onIntent: Flow<RecipeFormIntent>,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (String) -> Unit,
    initialStep: Int = 0,
    cameraState: CameraPickerState? = null,
    galleryState: GalleryPickerState? = null
) {
    var currentStep by remember { mutableIntStateOf(initialStep) }
    val steps = RecipeFormStep.entries
    var showImagePicker by remember { mutableStateOf(false) }
    var imagePickerTarget by remember { mutableStateOf<ImagePickerTarget?>(null) }
    val pendingImageUris = remember { mutableStateListOf<Uri>() }
    var selectedStepIndexForImage by remember { mutableIntStateOf(-1) }
    var pendingStepImageUris by remember { mutableStateOf<Map<Int, Uri>>(emptyMap()) }

    var ingredientsValid by remember { mutableStateOf(false) }
    var stepsValid by remember { mutableStateOf(false) }
    var ingredientsMessage by remember { mutableStateOf<String?>(null) }
    var stepsMessage by remember { mutableStateOf<String?>(null) }

    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var showCropDialog by remember { mutableStateOf(false) }
    var cropSourceUri by remember { mutableStateOf<Uri?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(pendingCropUri) {
        pendingCropUri?.let { uri ->
            cropSourceUri = uri
            showCropDialog = true
        }
    }

    if (showCropDialog && cropSourceUri != null) {
        val useCase = when (imagePickerTarget) {
            ImagePickerTarget.STEP_IMAGE -> ImageCropUseCase.STEP_IMAGE
            else -> ImageCropUseCase.RECIPE_IMAGE
        }
        ImageCropperDialog(
            sourceUri = cropSourceUri!!,
            useCase = useCase,
            onResult = { result ->
                when (result) {
                    is ImageCropResult.Success -> {
                        val croppedUri = result.uri
                        when (imagePickerTarget) {
                            ImagePickerTarget.RECIPE_IMAGE -> pendingImageUris.add(croppedUri)
                            ImagePickerTarget.STEP_IMAGE -> {
                                if (selectedStepIndexForImage >= 0) {
                                    pendingStepImageUris = pendingStepImageUris + (selectedStepIndexForImage to croppedUri)
                                }
                            }
                            ImagePickerTarget.INGREDIENT_IMAGE -> {}
                            null -> pendingImageUris.add(croppedUri)
                        }
                        pendingCropUri = null
                        showImagePicker = false
                    }
                    is ImageCropResult.Error -> {
                        pendingCropUri = null
                        showImagePicker = false
                    }
                    ImageCropResult.Cancelled -> {
                        pendingCropUri = null
                        showImagePicker = false
                    }
                }
                showCropDialog = false
                cropSourceUri = null
            },
            onDismiss = {
                showCropDialog = false
                cropSourceUri = null
                pendingCropUri = null
                showImagePicker = false
            }
        )
    }

    LaunchedEffect(Unit) {
        onIntent.collect { intent ->
            when (intent) {
                is RecipeFormIntent.SaveSuccess -> onSaveSuccess(intent.recipeId)
                is RecipeFormIntent.NavigateBack -> onNavigateBack()
                is RecipeFormIntent.ShowError -> { /* Handle error */
                }
            }
        }
    }

    if (showImagePicker && cameraState != null && galleryState != null) {
        ImagePickerDialog(
            cameraState = cameraState,
            galleryState = galleryState,
            onDismiss = { showImagePicker = false }
        )
    }

    if (cameraState != null) {
        LaunchedEffect(imagePickerTarget) {
            cameraState.flow.collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val uri = (result.data as? ImagePickerResult.Single)?.uri
                        if (uri != null) {
                            pendingCropUri = uri
                        }
                        showImagePicker = false
                    }

                    is Resource.Error -> {
                        showImagePicker = false
                    }

                    else -> {}
                }
            }
        }
    }

    if (galleryState != null) {
        LaunchedEffect(imagePickerTarget) {
            galleryState.flow.collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val uri = when (val data = result.data) {
                            is ImagePickerResult.Single -> data.uri
                            is ImagePickerResult.Multiple -> data.uris.firstOrNull()
                                ?: return@collect
                        }
                        pendingCropUri = uri
                        showImagePicker = false
                    }

                    is Resource.Error -> {
                        showImagePicker = false
                    }

                    else -> {}
                }
}
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Create Recipe") }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            StepProgressIndicator(
                modifier = Modifier,
                currentStep = currentStep,
                totalSteps = steps.size,
                stepTitles = steps.map { it.title }
            )

            StepContent(
                modifier = Modifier.weight(1f),
                currentStep = currentStep,
                uiState = uiState,
                onEvent = onEvent,
                onSyncIngredients = { ingredientList ->
                    onEvent(RecipeFormEvent.OnIngredientsChange(ingredientList))
                },
                onIngredientsValidationChange = { valid, message ->
                    ingredientsValid = valid
                    ingredientsMessage = message
                },
                onSyncSteps = { stepList ->
                    val stepsWithPendingImages = stepList.mapIndexed { index, step ->
                        val pendingUri = pendingStepImageUris[index]
                        step.copy(imageUrl = pendingUri?.toString() ?: step.imageUrl)
                    }
                    onEvent(RecipeFormEvent.OnStepsChange(stepsWithPendingImages))
                    onEvent(
                        RecipeFormEvent.OnSetPendingImages(
                            pendingImageUris.toList(),
                            pendingStepImageUris
                        )
                    )
                },
                onStepsValidationChange = { valid, message ->
                    stepsValid = valid
                    stepsMessage = message
                },
                onPickStepImage = { stepIndex ->
                    selectedStepIndexForImage = stepIndex
                    imagePickerTarget = ImagePickerTarget.STEP_IMAGE
                    showImagePicker = true
                },
                pendingStepImageUris = pendingStepImageUris,
                selectedStepIndexForImage = selectedStepIndexForImage,
                onRemovePendingStepImage = { removedIndex ->
                    pendingStepImageUris = pendingStepImageUris
                        .filterKeys { it != removedIndex }
                        .mapKeys { (key, _) ->
                            if (key > removedIndex) key - 1 else key
                        }
                },
                onPickRecipeImage = {
                    imagePickerTarget = ImagePickerTarget.RECIPE_IMAGE
                    showImagePicker = true
                },
                pendingImageUris = pendingImageUris,
                onRemoveImage = { uri -> pendingImageUris.remove(uri) }
            )

            StepNavigation(
                modifier = Modifier,
                currentStep = currentStep,
                totalSteps = steps.size,
                canProceed = when (currentStep) {
                    RecipeFormStep.INFO.ordinal -> uiState.isValid
                    RecipeFormStep.INGREDIENTS.ordinal -> ingredientsValid
                    RecipeFormStep.STEPS.ordinal -> stepsValid
                    else -> true
                },
                validationMessage = when (currentStep) {
                    RecipeFormStep.INFO.ordinal -> if (!uiState.isValid) "Please enter a recipe name" else null
                    RecipeFormStep.INGREDIENTS.ordinal -> ingredientsMessage
                    RecipeFormStep.STEPS.ordinal -> stepsMessage
                    else -> null
                },
                isSaving = uiState.isSaving,
                onBack = {
                    if (currentStep > 0) {
                        currentStep--
                    } else {
                        onNavigateBack()
                    }
                },
                onNext = {
                    if (currentStep < steps.size - 1) {
                        currentStep++
                    } else {
                        onEvent(
                            RecipeFormEvent.OnSetPendingImages(
                                pendingImageUris.toList(),
                                pendingStepImageUris
                            )
                        )
                        onEvent(RecipeFormEvent.OnSave)
                    }
                },
                isLastStep = currentStep == steps.size - 1
            )
        }
    }
}

enum class ImagePickerTarget {
    RECIPE_IMAGE,
    STEP_IMAGE,
    INGREDIENT_IMAGE
}

@Composable
private fun StepContent(
    modifier: Modifier = Modifier,
    currentStep: Int,
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit,
    onSyncIngredients: (List<Ingredient>) -> Unit,
    onIngredientsValidationChange: (Boolean, String?) -> Unit,
    onSyncSteps: (List<RecipeStep>) -> Unit,
    onStepsValidationChange: (Boolean, String?) -> Unit,
    onPickStepImage: (Int) -> Unit,
    pendingStepImageUris: Map<Int, Uri>,
    selectedStepIndexForImage: Int,
    onRemovePendingStepImage: (Int) -> Unit,
    onPickRecipeImage: () -> Unit,
    pendingImageUris: List<Uri>,
    onRemoveImage: (Uri) -> Unit
) {
    Box(modifier = modifier) {
        when (currentStep) {
            RecipeFormStep.TYPE.ordinal -> TypeSelectionStep(
                modifier = Modifier,
                uiState = uiState,
                onEvent = onEvent,
                onNext = { }
            )

            RecipeFormStep.INFO.ordinal -> InfoStep(
                modifier = Modifier,
                uiState = uiState,
                onEvent = onEvent
            )

            RecipeFormStep.INGREDIENTS.ordinal -> IngredientsStep(
                modifier = Modifier,
                uiState = uiState,
                onEvent = onEvent,
                onSyncToViewModel = onSyncIngredients,
                onValidationChange = onIngredientsValidationChange
            )

            RecipeFormStep.STEPS.ordinal -> StepsStep(
                modifier = Modifier,
                uiState = uiState,
                onEvent = onEvent,
                onSyncToViewModel = onSyncSteps,
                onValidationChange = onStepsValidationChange,
                onPickStepImage = onPickStepImage,
                pendingStepImageUri = pendingStepImageUris,
                onStepImagePicked = { },
                selectedStepIndexForImage = selectedStepIndexForImage,
                onRemovePendingStepImage = onRemovePendingStepImage,
                onRemoveStepImage = onRemovePendingStepImage
            )

            RecipeFormStep.IMAGES.ordinal -> {
                ImagesStep(
                    modifier = Modifier,
                    existingImages = uiState.images,
                    onPickImage = onPickRecipeImage,
                    onRemoveExistingImage = { image ->
                        onEvent(RecipeFormEvent.OnRemoveImage(image))
                    },
                    pendingImageUris = pendingImageUris.toList(),
                    onRemovePendingImage = onRemoveImage
                )
            }

            RecipeFormStep.PREVIEW.ordinal -> PreviewStep(
                modifier = Modifier,
                uiState = uiState,
                pendingImageUris = pendingImageUris.toList(),
                pendingStepImageUris = pendingStepImageUris
            )
        }
    }
}
