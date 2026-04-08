package com.lievito.app.feature_recipe.domain.usecase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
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
import androidx.core.graphics.scale

/**
 * Use case for uploading a recipe image to Supabase Storage.
 *
 */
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

            Log.d(TAG, "Original image size: ${originalBitmap.width}x${originalBitmap.height}")

            val (resizedBitmap, needsOriginalRecycle) = resizeBitmap(originalBitmap)
            Log.d(TAG, "Resized image size: ${resizedBitmap.width}x${resizedBitmap.height}")

            val webpBytes = bitmapToWebPBytes(resizedBitmap)
            Log.d(TAG, "WebP image size: ${webpBytes.size} bytes")

            val fileName = "${recipeId ?: UUID.randomUUID()}.webp"
            val filePath = fileName

            supabaseClient.storage[BUCKET_NAME].upload(filePath, webpBytes) {
                upsert = true
            }

            val publicUrl = supabaseClient.storage[BUCKET_NAME].publicUrl(filePath)
            Log.d(TAG, "Uploaded to: $publicUrl")

            resizedBitmap.recycle()
            if (needsOriginalRecycle) {
                originalBitmap.recycle()
            }

            emit(UploadImageResult.Success(publicUrl))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload image: ${e.message}", e)
            emit(UploadImageResult.Error(e.message ?: "Failed to upload image"))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Resizes the given bitmap if it exceeds the maximum dimensions specified in [ImageConfig].
     */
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

    /**
     * Converts the given bitmap to WebP bytes with quality=100.
     */
    private fun bitmapToWebPBytes(bitmap: Bitmap): ByteArray {
        val outputStream = ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        bitmap.compress(Bitmap.CompressFormat.WEBP, 100, outputStream)
        return outputStream.toByteArray()
    }
}

/**
 * Sealed class representing the result of an image upload.
 * // TODO: shouldnt live here relaly
 */
sealed class UploadImageResult {
    object Loading : UploadImageResult()
    data class Success(val url: String) : UploadImageResult()
    data class Error(val message: String) : UploadImageResult()
}
