package com.lievito.app.feature_imagepicker.domain.model

import android.net.Uri

/**
 * Sealed class representing the result of image picking.
 * Either a Single URI, or a list of URIS
 */
sealed class ImagePickerResult {
    data class Single(val uri: Uri) : ImagePickerResult()
    data class Multiple(val uris: List<Uri>) : ImagePickerResult()
}
