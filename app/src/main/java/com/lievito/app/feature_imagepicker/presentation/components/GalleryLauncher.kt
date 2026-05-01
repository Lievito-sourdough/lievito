package com.lievito.app.feature_imagepicker.presentation.components

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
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
import com.lievito.app.feature_imagepicker.domain.usecase.GalleryPickerUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * State holder for gallery picker functionality.
 *
 * @property flow Flow that emits Resource<ImagePickerResult> - collect to handle results
 * @property launch Lambda to trigger gallery picker
 */
data class GalleryPickerState(
    val flow: Flow<Resource<ImagePickerResult>>,
    val launch: () -> Unit
)

/**
 * Composable that provides gallery image selection functionality.
 * Returns a GalleryPickerState that exposes a Flow for collecting results and a launch function.
 *
 * ## Usage
 * ```kotlin
 * val galleryState = rememberGalleryLauncher()
 *
 * LaunchedEffect(Unit) {
 *     galleryState.flow.collect { result ->
 *         when (result) {
 *             is Resource.Loading -> { /* show loading */ }
 *             is Resource.Success -> {
 *                 when (val data = result.data) {
 *                     is ImagePickerResult.Single -> {
 *                         val uri = data.uri
 *                         // handle single image
 *                     }
 *                     is ImagePickerResult.Multiple -> {
 *                         val uris = data.uris
 *                         // handle multiple images
 *                     }
 *                 }
 *             }
 *             is Resource.Error -> { /* show error */ }
 *         }
 *     }
 * }
 *
 * Button(onClick = { galleryState.launch() }) {
 *     Text("Select Images")
 * }
 * ```
 *
 * @return GalleryPickerState with flow for results and launch callback
 */
@Composable
fun rememberGalleryLauncher(replay: Int = 0): GalleryPickerState {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var useCase by remember { mutableStateOf<GalleryPickerUseCase?>(null) }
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

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris: List<Uri>? ->
        scope.launch {
            useCase?.let { uc ->
                if (!uris.isNullOrEmpty()) {
                    if (uris.size > 1) {
                        uc.onMultipleImagesSelected(uris)
                    } else {
                        uc.onImageSelected(uris.first())
                    }
                } else {
                    uc.onPickerCancelled()
                }
            }
        }
    }

    useCase = remember(galleryLauncher, replay) {
        GalleryPickerUseCase(
            galleryLauncher = galleryLauncher,
            replay = replay
        )
    }

    return GalleryPickerState(
        flow = useCase!!(),
        launch = {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }

            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED

            if (hasPermission) {
                scope.launch { useCase!!.launch() }
            } else {
                pendingLaunch = {
                    scope.launch { useCase!!.launch() }
                }
                permissionLauncher.launch(permission)
            }
        }
    )
}