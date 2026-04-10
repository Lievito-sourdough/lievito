package com.lievito.app.feature_recipe.presentation.components

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lievito.app.feature_recipe.domain.model.RecipeImage

/**
 * State holder for image upload component.
 *
 * @property images Current list of images
 * @property onImagesChange Callback when images list changes
 * @property onPickFromGallery Callback to pick from gallery
 * @property onTakePhoto Callback to take photo
 */
data class ImageUploadState(
    val images: List<RecipeImage> = emptyList(),
    val onImagesChange: (List<RecipeImage>) -> Unit,
    val onPickFromGallery: () -> Unit,
    val onTakePhoto: () -> Unit,
    val isLoading: Boolean = false
)

/**
 * Creates an ImageUploadState.
 *
 * @param images Current list of images
 * @param onImagesChange Callback when images list changes
 * @param onPickFromGallery Callback to pick from gallery
 * @param onTakePhoto Callback to take photo
 */
@Composable
fun rememberImageUploadState(
    images: List<RecipeImage> = emptyList(),
    onImagesChange: (List<RecipeImage>) -> Unit,
    onPickFromGallery: () -> Unit,
    onTakePhoto: () -> Unit
): ImageUploadState = ImageUploadState(
    images = images,
    onImagesChange = onImagesChange,
    onPickFromGallery = onPickFromGallery,
    onTakePhoto = onTakePhoto
)

/**
 * Composable for uploading and managing recipe images.
 *
 * TODO: Implement design
 * - Grid of uploaded images
 * - "Add Image" button with camera/gallery options
 * - Delete image button on each
 * - Set as primary image option
 * - Drag to reorder
 * - Loading indicator when uploading
 *
 * @param state The image upload state
 * @param modifier Optional modifier
 */
@Composable
fun ImageUpload(
    state: ImageUploadState,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - LazyGrid of images
    // - Add button (shows dialog for camera/gallery)
    // - Delete/primary buttons on each image
    // - Loading overlay
}

/**
 * Composable for displaying a single uploaded image with actions.
 *
 * TODO: Implement design
 * - Image thumbnail
 * - Delete button
 * - Set as primary button
 * - Drag handle for reorder
 *
 * @param image The image to display
 * @param onDelete Callback to delete image
 * @param onSetPrimary Callback to set as primary
 * @param modifier Optional modifier
 */
@Composable
fun ImageUploadItem(
    image: RecipeImage,
    onDelete: () -> Unit,
    onSetPrimary: () -> Unit,
    modifier: Modifier = Modifier
) {
    // TODO: Implement design
    // - Card with AsyncImage
    // - Primary badge if isPrimary
    // - IconButtons for delete/setPrimary
}
