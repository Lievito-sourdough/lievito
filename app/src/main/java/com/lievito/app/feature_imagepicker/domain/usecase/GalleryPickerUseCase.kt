package com.lievito.app.feature_imagepicker.domain.usecase

import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Usecase for picking image(s) from the gallery.
 * @param galleryLauncher Gallerylauncher instance
 */
class GalleryPickerUseCase(
    private val galleryLauncher: ActivityResultLauncher<PickVisualMediaRequest>,
    replay: Int = 1
) {
    private val _flow = MutableSharedFlow<Resource<ImagePickerResult>>(replay = replay)

    operator fun invoke(): Flow<Resource<ImagePickerResult>> = _flow.asSharedFlow()

    suspend fun launch() {
        _flow.emit(Resource.Loading)
        galleryLauncher.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
    }

    suspend fun onImageSelected(uri: Uri) {
        _flow.emit(Resource.Success(ImagePickerResult.Single(uri)))
    }

    suspend fun onMultipleImagesSelected(uris: List<Uri>) {
        _flow.emit(Resource.Success(ImagePickerResult.Multiple(uris)))
    }

    suspend fun onPickerCancelled() {
        _flow.emit(Resource.Error("Picker cancelled"))
    }
}