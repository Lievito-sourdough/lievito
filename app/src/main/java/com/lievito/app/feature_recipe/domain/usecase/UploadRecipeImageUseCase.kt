package com.lievito.app.feature_recipe.domain.usecase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.core.graphics.scale
import androidx.exifinterface.media.ExifInterface
import com.lievito.app.core.domain.model.UploadImageResult
import com.lievito.app.feature_imagepicker.domain.model.ImageConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.ByteArrayOutputStream
import java.util.UUID
import javax.inject.Inject

class UploadRecipeImageUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val context: Context
) {
    companion object {
        private const val TAG = "UploadRecipeImage"
        private const val BUCKET_NAME = "recipe-images"
    }

    operator fun invoke(uri: Uri, recipeId: String? = null): Flow<UploadImageResult> = flow {
        emit(UploadImageResult.Loading)
        try {
            Log.d(TAG, "Processing image for recipe: $recipeId")

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Cannot open image URI")

            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (originalBitmap == null) {
                throw IllegalStateException("Cannot decode image from URI")
            }

            val rotatedBitmap = rotateByExif(originalBitmap, uri)
            val bitmapToUse = if (rotatedBitmap != originalBitmap) {
                originalBitmap.recycle()
                rotatedBitmap
            } else {
                rotatedBitmap
            }

            Log.d(TAG, "Original image size: ${bitmapToUse.width}x${bitmapToUse.height}")

            val (resizedBitmap, needsRecycle) = resizeBitmap(bitmapToUse)
            Log.d(TAG, "Resized image size: ${resizedBitmap.width}x${resizedBitmap.height}")

            val webpBytes = bitmapToWebPBytes(resizedBitmap)
            Log.d(TAG, "WebP image size: ${webpBytes.size} bytes")

            val uniqueId = UUID.randomUUID().toString().take(8)
            val fileName = "${recipeId ?: UUID.randomUUID()}_$uniqueId.webp"

            supabaseClient.storage[BUCKET_NAME].upload(fileName, webpBytes) {
                upsert = true
            }

            val publicUrl = supabaseClient.storage[BUCKET_NAME].publicUrl(fileName)
            Log.d(TAG, "Uploaded to: $publicUrl")

            resizedBitmap.recycle()
            if (needsRecycle) {
                bitmapToUse.recycle()
            }

            emit(UploadImageResult.Success(publicUrl))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload image: ${e.message}", e)
            emit(UploadImageResult.Error(e.message ?: "Failed to upload image"))
        }
    }.flowOn(Dispatchers.IO)

    private fun rotateByExif(bitmap: Bitmap, uri: Uri): Bitmap {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return bitmap
            val exif = ExifInterface(inputStream)
            inputStream.close()

            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
                else -> return bitmap
            }

            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to rotate by EXIF: ${e.message}")
            bitmap
        }
    }

    private fun resizeBitmap(bitmap: Bitmap): Pair<Bitmap, Boolean> {
        val ratio = minOf(
            ImageConfig.MAX_WIDTH.toFloat() / bitmap.width,
            ImageConfig.MAX_HEIGHT.toFloat() / bitmap.height
        )

        if (ratio >= 1f) {
            return Pair(bitmap, false)
        }

        val newWidth = (bitmap.width * ratio).toInt()
        val newHeight = (bitmap.height * ratio).toInt()

        val scaledBitmap = bitmap.scale(newWidth, newHeight)
        return Pair(scaledBitmap, true)
    }

    private fun bitmapToWebPBytes(bitmap: Bitmap): ByteArray {
        val outputStream = ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        bitmap.compress(Bitmap.CompressFormat.WEBP, 100, outputStream)
        return outputStream.toByteArray()
    }
}
