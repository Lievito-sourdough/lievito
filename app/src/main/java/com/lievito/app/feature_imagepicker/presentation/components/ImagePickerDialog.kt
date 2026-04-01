package com.lievito.app.feature_imagepicker.presentation.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lievito.app.core.domain.model.Resource

/**
 * Image source
 */
enum class ImagePickerSource {
    CAMERA, GALLERY
}

/**
 * Dialog composable that presents Camera and Gallery options for image picking.
 * Automatically dismisses when an image is selected or on error.
 *
 * ## Usage
 * ```kotlin
 * var showDialog by remember { mutableStateOf(false) }
 * val cameraState = rememberCameraLauncher()
 * val galleryState = rememberGalleryLauncher()
 *
 * if (showDialog) {
 *     ImagePickerDialog(
 *         cameraState = cameraState,
 *         galleryState = galleryState,
 *         onDismiss = { showDialog = false }
 *     )
 * }
 *
 * Button(onClick = { showDialog = true }) {
 *     Text("Pick Image")
 * }
 *
 * // Collect results from BOTH pickers
 * LaunchedEffect(Unit) {
 *     // Handle camera results
 *     cameraState.flow.collect { result ->
 *         when (result) {
 *             is Resource.Success -> {
 *                 val uri = (result.data as ImagePickerResult.Single).uri
 *                 // handle camera image
 *             }
 *             else -> {}
 *         }
 *     }
 * }
 *
 * LaunchedEffect(Unit) {
 *     // Handle gallery results
 *     galleryState.flow.collect { result ->
 *         when (result) {
 *             is Resource.Success -> {
 *                 when (val data = result.data) {
 *                     is ImagePickerResult.Single -> {
 *                         // handle single gallery image
 *                     }
 *                     is ImagePickerResult.Multiple -> {
 *                         // handle multiple gallery images
 *                     }
 *                 }
 *             }
 *             else -> {}
 *         }
 *     }
 * }
 * ```
 *
 * @param modifier Optional modifier for the dialog
 * @param cameraState CameraPickerState from rememberCameraLauncher()
 * @param galleryState GalleryPickerState from rememberGalleryLauncher()
 * @param onDismiss Callback when dialog should be dismissed
 */
@Composable
fun ImagePickerDialog(
    modifier: Modifier = Modifier,
    cameraState: CameraPickerState,
    galleryState: GalleryPickerState,
    onDismiss: () -> Unit,
) {
    var activePicker by remember { mutableStateOf<ImagePickerSource?>(null) }

    val cameraStateValue by cameraState.flow.collectAsState(initial = null)
    val galleryStateValue by galleryState.flow.collectAsState(initial = null)

    LaunchedEffect(cameraStateValue) {
        if (activePicker == ImagePickerSource.CAMERA) {
            when (cameraStateValue) {
                is Resource.Success -> {
                    activePicker = null
                    onDismiss()
                }

                is Resource.Error -> {
                    activePicker = null
                    onDismiss()
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(galleryStateValue) {
        if (activePicker == ImagePickerSource.GALLERY) {
            when (galleryStateValue) {
                is Resource.Success -> {
                    activePicker = null
                    onDismiss()
                }

                is Resource.Error -> {
                    activePicker = null
                    onDismiss()
                }

                else -> {}
            }
        }
    }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text("Select Image") },
        text = { Text("Choose an option to pick an image") },
        confirmButton = {
            TextButton(onClick = {
                activePicker = ImagePickerSource.CAMERA
                cameraState.launch()
            }) {
                Text("Camera")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                activePicker = ImagePickerSource.GALLERY
                galleryState.launch()
            }) {
                Text("Gallery")
            }
        }
    )
}