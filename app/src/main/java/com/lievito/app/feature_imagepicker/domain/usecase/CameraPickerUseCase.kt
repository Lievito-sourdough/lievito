package com.lievito.app.feature_imagepicker.domain.usecase

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Usecase for picking a single image from the camera.
 * @param cameraLauncher Cameralauncher instance
 */
class CameraPickerUseCase(
    private val cameraLauncher: ActivityResultLauncher<Uri>,
    replay: Int = 1
) {
    private val _flow = MutableSharedFlow<Resource<ImagePickerResult>>(replay = replay)

    operator fun invoke(): Flow<Resource<ImagePickerResult>> = _flow.asSharedFlow()

    suspend fun launch(captureUri: Uri) {
        _flow.emit(Resource.Loading)
        cameraLauncher.launch(captureUri)
    }

    suspend fun onImageCaptured(uri: Uri) {
        _flow.emit(Resource.Success(ImagePickerResult.Single(uri)))
    }

    suspend fun onPickerCancelled() {
        _flow.emit(Resource.Error("Picker cancelled"))
    }
}