package com.lievito.app.feature_imagepicker.presentation.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.exifinterface.media.ExifInterface
import com.tanishranjan.cropkit.CropDefaults
import com.tanishranjan.cropkit.CropShape
import com.tanishranjan.cropkit.ImageCropper
import com.tanishranjan.cropkit.rememberCropController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

enum class CropShapeEnum {
    RECTANGLE,
    CIRCLE
}

enum class CropAspectRatio {
    FREE,
    SQUARE
}

sealed class ImageCropResult {
    data class Success(val uri: Uri, val bitmap: Bitmap?) : ImageCropResult()
    data class Error(val message: String) : ImageCropResult()
    data object Cancelled : ImageCropResult()
}

data class ImageCropperOptions(
    val cropShape: CropShapeEnum = CropShapeEnum.RECTANGLE,
    val compressionQuality: Int = 90
)

enum class ImageCropUseCase {
    PROFILE_PICTURE,
    RECIPE_IMAGE,
    STEP_IMAGE,
    POST_IMAGE
}

fun getCropperOptionsForUseCase(useCase: ImageCropUseCase): ImageCropperOptions {
    return when (useCase) {
        ImageCropUseCase.PROFILE_PICTURE -> ImageCropperOptions(
            cropShape = CropShapeEnum.CIRCLE,
            compressionQuality = 95
        )

        ImageCropUseCase.RECIPE_IMAGE -> ImageCropperOptions(
            cropShape = CropShapeEnum.RECTANGLE,
            compressionQuality = 85
        )

        ImageCropUseCase.STEP_IMAGE -> ImageCropperOptions(
            cropShape = CropShapeEnum.RECTANGLE,
            compressionQuality = 85
        )

        ImageCropUseCase.POST_IMAGE -> ImageCropperOptions(
            cropShape = CropShapeEnum.RECTANGLE,
            compressionQuality = 85
        )
    }
}

/**
 * Shows a dialog for cropping images with resize, rotate, and flip capabilities.
 *
 * ## Usage
 * ```kotlin
 * var showCropDialog by remember { mutableStateOf(false) }
 * var cropSourceUri by remember { mutableStateOf<Uri?>(null) }
 *
 * LaunchedEffect(pendingImageUri) {
 *     pendingImageUri?.let { uri ->
 *         cropSourceUri = uri.toUri()
 *         showCropDialog = true
 *     }
 * }
 *
 * if (showCropDialog && cropSourceUri != null) {
 *     ImageCropperDialog(
 *         sourceUri = cropSourceUri!!,
 *         useCase = ImageCropUseCase.POST_IMAGE,
 *         onResult = { result ->
 *             when (result) {
 *                 is ImageCropResult.Success -> {
 *                     // Use result.uri (cropped image)
 *                 }
 *                 is ImageCropResult.Error -> {
 *                     // Show error
 *                 }
 *                 ImageCropResult.Cancelled -> {
 *                     // User cancelled
 *                 }
 *             }
 *             showCropDialog = false
 *             cropSourceUri = null
 *         },
 *         onDismiss = {
 *             showCropDialog = false
 *             cropSourceUri = null
 *         }
 *     )
 * }
 * ```
 *
 * @param sourceUri The URI of the image to crop
 * @param useCase The use case determining crop options (profile, recipe, step, post)
 * @param onResult Callback with the crop result
 * @param onDismiss Callback when dialog is dismissed
 */
@Composable
fun ImageCropperDialog(
    sourceUri: Uri,
    useCase: ImageCropUseCase,
    onResult: (ImageCropResult) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val options = getCropperOptionsForUseCase(useCase)
    
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    
    var cropBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(sourceUri) {
        isLoading = true
        try {
            bitmap = loadBitmapWithExifRotation(context, sourceUri)
            isLoading = false
        } catch (e: Exception) {
            error = "Failed to load image: ${e.message}"
            isLoading = false
        }
    }

    LaunchedEffect(cropBitmap) {
        cropBitmap?.let { bmp ->
            try {
                val savedUri = saveBitmapToCache(context, bmp, options.compressionQuality)
                onResult(ImageCropResult.Success(savedUri, bmp))
            } catch (e: Exception) {
                onResult(ImageCropResult.Error("Failed to save image: ${e.message}"))
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator()
                }
                error != null -> {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = error ?: "Unknown error")
                        Button(onClick = onDismiss) {
                            Text("Close")
                        }
                    }
                }
                bitmap != null -> {
                    CropContent(
                        bitmap = bitmap!!,
                        options = options,
                        onCrop = { croppedBmp ->
                            cropBitmap = croppedBmp
                        },
                        onCancel = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun CropContent(
    bitmap: Bitmap,
    options: ImageCropperOptions,
    onCrop: (Bitmap) -> Unit,
    onCancel: () -> Unit
) {
    val isCircle = options.cropShape == CropShapeEnum.CIRCLE
    
    val cropShape = when (options.cropShape) {
        CropShapeEnum.RECTANGLE -> CropShape.FreeForm
        CropShapeEnum.CIRCLE -> CropShape.AspectRatio(com.tanishranjan.cropkit.CropRatio.SQUARE)
    }

    val gridLinesType = if (isCircle) {
        com.tanishranjan.cropkit.GridLinesType.GRID_AND_CIRCLE
    } else {
        com.tanishranjan.cropkit.GridLinesType.GRID
    }

    val cropController = rememberCropController(
        bitmap = bitmap,
        cropOptions = CropDefaults.cropOptions(
            cropShape = cropShape,
            gridLinesType = gridLinesType
        )
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ImageCropper(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            cropController = cropController
        )

        Button(
            onClick = {
                val croppedBitmap = cropController.crop()
                onCrop(croppedBitmap)
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("Crop")
        }

        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text("Cancel")
        }
    }
}

private suspend fun loadBitmapWithExifRotation(context: Context, uri: Uri): Bitmap = withContext(Dispatchers.IO) {
    val inputStream = context.contentResolver.openInputStream(uri)
        ?: throw IllegalArgumentException("Cannot open URI: $uri")

    val bitmap = BitmapFactory.decodeStream(inputStream)
    inputStream.close()

    if (bitmap == null) {
        throw IllegalArgumentException("Cannot decode bitmap from URI: $uri")
    }

    try {
        val exifStream = context.contentResolver.openInputStream(uri)
        val exif = ExifInterface(exifStream!!)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )
        exifStream.close()

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
        }

        if (orientation != ExifInterface.ORIENTATION_NORMAL) {
            val rotatedBitmap = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )
            if (rotatedBitmap != bitmap) {
                bitmap.recycle()
            }
            rotatedBitmap
        } else {
            bitmap
        }
    } catch (e: Exception) {
        bitmap
    }
}

private fun saveBitmapToCache(
    context: Context,
    bitmap: Bitmap,
    quality: Int
): Uri {
    val file = File(context.cacheDir, "crop_${UUID.randomUUID()}.jpg")

    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
    }

    return Uri.fromFile(file)
}