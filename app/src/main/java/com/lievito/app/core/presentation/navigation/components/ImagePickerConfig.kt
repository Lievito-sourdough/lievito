package com.lievito.app.core.presentation.navigation.components

import androidx.compose.runtime.Composable
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.presentation.components.rememberCameraLauncher
import com.lievito.app.feature_imagepicker.presentation.components.rememberGalleryLauncher

data class ImagePickerConfig(
    val cameraState: CameraPickerState,
    val galleryState: GalleryPickerState
)

@Composable
fun rememberImagePickerConfig(): ImagePickerConfig {
    return ImagePickerConfig(
        cameraState = rememberCameraLauncher(),
        galleryState = rememberGalleryLauncher()
    )
}
