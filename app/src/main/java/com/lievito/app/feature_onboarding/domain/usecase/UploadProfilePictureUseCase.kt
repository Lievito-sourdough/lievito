package com.lievito.app.feature_onboarding.domain.usecase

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
import javax.inject.Inject
import androidx.core.graphics.scale

/**
 * Use Case for uploading profile picture
 */
class UploadProfilePictureUseCase @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val context: Context
) {
    companion object {
        private const val TAG = "UploadProfilePictureUseCase"
        private const val BUCKET_NAME = "avatars"
        private const val FILE_NAME = "avatar.webp"
    }

    operator fun invoke(uri: Uri, userId: String): Flow<UploadProfilePictureResult> = flow {
        emit(UploadProfilePictureResult.Loading)
        try {
            Log.d(TAG, "Processing image for userId: $userId")

            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException("Cannot open image URI")

            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            if (originalBitmap == null) {
                throw IllegalStateException("Cannot decode image from URI")
            }

            Log.d(TAG, "Original image size: ${originalBitmap.width}x${originalBitmap.height}")

            val resizedBitmap = resizeBitmap(originalBitmap)
            Log.d(TAG, "Resized image size: ${resizedBitmap.width}x${resizedBitmap.height}")

            val webpBytes = bitmapToWebPBytes(resizedBitmap)
            Log.d(TAG, "WebP image size: ${webpBytes.size} bytes")

            // Use folder structure: {userId}/avatar.webp for RLS policy
            val filePath = "$userId/$FILE_NAME"

            supabaseClient.storage[BUCKET_NAME].upload(filePath, webpBytes) {
                upsert = true
            }

            val publicUrl = supabaseClient.storage[BUCKET_NAME].publicUrl(filePath)
            Log.d(TAG, "Uploaded to: $publicUrl")

            resizedBitmap.recycle()
            originalBitmap.recycle()

            emit(UploadProfilePictureResult.Success(publicUrl))
        } catch (e: Exception) {
            Log.e(TAG, "Failed to upload profile picture: ${e.message}", e)
            emit(UploadProfilePictureResult.Error(e.message ?: "Failed to upload image"))
        }
    }.flowOn(Dispatchers.IO)

    private fun resizeBitmap(bitmap: Bitmap): Bitmap {
        val ratio = minOf(
            ImageConfig.MAX_WIDTH.toFloat() / bitmap.width,
            ImageConfig.MAX_HEIGHT.toFloat() / bitmap.height
        )

        if (ratio >= 1) {
            return bitmap
        }

        val newWidth = (bitmap.width * ratio).toInt()
        val newHeight = (bitmap.height * ratio).toInt()

        return bitmap.scale(newWidth, newHeight)
    }

    private fun bitmapToWebPBytes(bitmap: Bitmap): ByteArray {
        val outputStream = ByteArrayOutputStream()
        @Suppress("DEPRECATION")
        bitmap.compress(Bitmap.CompressFormat.WEBP, 100, outputStream)
        return outputStream.toByteArray()
    }
}

sealed class UploadProfilePictureResult {
    object Loading : UploadProfilePictureResult()
    data class Success(val url: String) : UploadProfilePictureResult()
    data class Error(val message: String) : UploadProfilePictureResult()
}