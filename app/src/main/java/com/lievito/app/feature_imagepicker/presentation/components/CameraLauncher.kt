package com.lievito.app.feature_imagepicker.presentation.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.domain.usecase.CameraPickerUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * State holder for camera picker functionality.
 *
 * @property flow Flow that emits Resource<ImagePickerResult> - collect to handle results
 * @property launch Lambda to trigger camera capture
 */
data class CameraPickerState(
    val flow: Flow<Resource<ImagePickerResult>>,
    val launch: () -> Unit
)

/**
 * Composable that provides camera capture functionality.
 * Returns a CameraPickerState that exposes a Flow for collecting results and a launch function.
 *
 * ## Usage
 * ```kotlin
 * val cameraState = rememberCameraLauncher()
 *
 * LaunchedEffect(Unit) {
 *     cameraState.flow.collect { result ->
 *         when (result) {
 *             is Resource.Loading -> { /* show loading */ }
 *             is Resource.Success -> {
 *                 val uri = (result.data as ImagePickerResult.Single).uri
 *                 // handle image URI
 *             }
 *             is Resource.Error -> { /* show error */ }
 *         }
 *     }
 * }
 *
 * Button(onClick = { cameraState.launch() }) {
 *     Text("Take Photo")
 * }
 * ```
 *
 * @return CameraPickerState with flow for results and launch callback
 */
@Composable
fun rememberCameraLauncher(replay: Int = 0): CameraPickerState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var capturedUri by remember { mutableStateOf<Uri?>(null) }
    var useCase by remember { mutableStateOf<CameraPickerUseCase?>(null) }
    var pendingLaunch by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            pendingLaunch?.invoke()
        } else {
            scope.launch {
                useCase?.onPickerCancelled()
            }
        }
        pendingLaunch = null
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        scope.launch {
            useCase?.let { uc ->
                if (success && capturedUri != null) {
                    uc.onImageCaptured(capturedUri!!)
                } else {
                    uc.onPickerCancelled()
                }
            }
        }
    }
    useCase = remember(cameraLauncher, replay) {
        CameraPickerUseCase(
            cameraLauncher = cameraLauncher,
            replay = replay
        )
    }

    return CameraPickerState(
        flow = useCase!!(),
        launch = {
            val hasCameraPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED

            if (hasCameraPermission) {
                val uri = createImageUri(context)
                capturedUri = uri
                if (uri != null) {
                    scope.launch { useCase!!.launch(uri) }
                }
            } else {
                pendingLaunch = {
                    val uri = createImageUri(context)
                    capturedUri = uri
                    if (uri != null) {
                        scope.launch { useCase!!.launch(uri) }
                    }
                }
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    )
}