package com.lievito.app.feature_posts.presentation.screen

import android.util.Log
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.net.toUri
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.lievito.app.R
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropResult
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropperDialog
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import com.lievito.app.feature_imagepicker.presentation.components.ImageCropUseCase
import com.lievito.app.feature_imagepicker.presentation.components.rememberCameraLauncher
import com.lievito.app.feature_imagepicker.presentation.components.rememberGalleryLauncher
import com.lievito.app.feature_posts.domain.model.Post
import com.lievito.app.feature_posts.domain.model.User
import com.lievito.app.feature_posts.presentation.component.PostImageItem
import com.lievito.app.feature_posts.presentation.viewmodel.NewPostState
import com.lievito.app.feature_posts.presentation.viewmodel.NewPostViewModel
import kotlinx.coroutines.launch

@Composable
fun NewPostScreen(
    viewModel: NewPostViewModel = hiltViewModel(),
    onNavigateBack: (shouldRefresh: Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var imagePickerIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var showImagePicker by rememberSaveable { mutableStateOf(false) }
    var pendingImageUris by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var pendingImageIndex by rememberSaveable { mutableIntStateOf(0) }

    val cameraState = rememberCameraLauncher(replay = 1)
    val galleryState = rememberGalleryLauncher(replay = 1)

    val context = androidx.compose.ui.platform.LocalContext.current

    val showCropDialog = pendingImageUris.isNotEmpty()
    val cropSourceUri = pendingImageUris.getOrNull(pendingImageIndex)?.toUri()

    if (showCropDialog && cropSourceUri != null) {
        ImageCropperDialog(
            sourceUri = cropSourceUri!!,
            useCase = ImageCropUseCase.POST_IMAGE,
            onResult = { result ->
                when (result) {
                    is ImageCropResult.Success -> {
                        val croppedUri = result.uri.toString()
                        val replaceIndex = imagePickerIndex
                        if (replaceIndex != null) {
                            viewModel.replaceImage(replaceIndex, croppedUri)
                        } else {
                            viewModel.addImages(listOf(croppedUri))
                        }
                    }

                    is ImageCropResult.Error -> {
                        Log.e("NewPostScreen", "Crop error: ${result.message}")
                    }

                    ImageCropResult.Cancelled -> {
                    }
                }
                pendingImageIndex++
                if (pendingImageIndex >= pendingImageUris.size) {
                    pendingImageUris = emptyList()
                    pendingImageIndex = 0
                    imagePickerIndex = null

                }
            },
            onDismiss = {
                pendingImageUris = emptyList()
                pendingImageIndex = 0
                imagePickerIndex = null
            }
        )
    }

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetSuccess()
            onNavigateBack(true)
        }
    }

    LaunchedEffect(Unit) {
        cameraState.flow.collect { result ->
            Log.d("NewPostScreen", "Camera result: $result")
            if (result is Resource.Success) {
                val uri = (result.data as ImagePickerResult.Single).uri.toString()
                Log.d("NewPostScreen", "Camera result URI: $uri")
                pendingImageUris = listOf(uri)
                showImagePicker = false
            }
        }
    }

    LaunchedEffect(Unit) {
        galleryState.flow.collect { result ->
            if (result is Resource.Success) {
                val uris = when (val data = result.data) {
                    is ImagePickerResult.Single -> listOf(data.uri.toString())
                    is ImagePickerResult.Multiple -> data.uris.map { it.toString() }
                }
                pendingImageUris = uris
                showImagePicker = false
            }
        }
    }

    if (showImagePicker) {
        ImagePickerDialog(
            cameraState = cameraState,
            galleryState = galleryState,
            onDismiss = {
                showImagePicker = false
                imagePickerIndex = null
            }
        )
    }

    NewPostScreenContent(
        uiState = uiState,
        onTitleChange = viewModel::onTitleChange,
        onContentChange = viewModel::onContentChange,
        onSaveClick = viewModel::savePost,
        onDeleteClick = viewModel::deletePost,
        onBackClick = { onNavigateBack(false) },
        onAddImageClick = {
            imagePickerIndex = null
            showImagePicker = true
        },
        onEditImageClick = { index ->
            imagePickerIndex = index
            showImagePicker = true
        },
        onRemoveImage = viewModel::removeImage,
        onMoveImage = viewModel::moveImage
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPostScreenContent(
    uiState: NewPostState,
    onTitleChange: (String) -> Unit = {},
    onContentChange: (String) -> Unit = {},
    onSaveClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onBackClick: () -> Unit = {},
    onAddImageClick: () -> Unit = {},
    onEditImageClick: (Int) -> Unit = {},
    onRemoveImage: (Int) -> Unit = {},
    onMoveImage: (Int, Int) -> Unit = { _, _ -> }
) {
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isNewPost) "New Post" else "Edit Post") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick,
                        colors = IconButtonDefaults.filledTonalIconButtonColors()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = "Back",
                        )
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                    .navigationBarsPadding(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isUploading
                ) {
                    if (uiState.isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(if (uiState.isNewPost) "Create Post" else "Save")
                    }
                }
                if (!uiState.isNewPost) {
                    OutlinedButton(
                        onClick = onDeleteClick,
                        modifier = Modifier.weight(0.4f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Delete")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
        ) {
            item {
                Column(modifier = Modifier.padding(bottom = 32.dp)) {
                    TextField(
                        value = uiState.post.title,
                        onValueChange = onTitleChange,
                        placeholder = { Text("Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                        ),
                        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextField(
                        value = uiState.post.content,
                        onValueChange = onContentChange,
                        placeholder = { Text("Content") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                        ),
                        textStyle = MaterialTheme.typography.bodyLarge,
                    )
                }
            }

            itemsIndexed(uiState.post.images, key = { _, url -> url }) { index, imageUrl ->
                var draggedDistance by remember { mutableFloatStateOf(0f) }
                var isDragging by remember { mutableStateOf(false) }
                var initialIndex by remember { mutableIntStateOf(index) }
                var currentIndex by remember { mutableIntStateOf(index) }

                PostImageItem(
                    imageUrl = imageUrl,
                    onRemove = { onRemoveImage(index) },
                    onEdit = { onEditImageClick(index) },
                    modifier = Modifier
                        .animateItem()
                        .zIndex(if (isDragging) 1f else 0f)
                        .graphicsLayer {
                            translationY = draggedDistance
                            scaleX = if (isDragging) 1.05f else 1f
                            scaleY = if (isDragging) 1.05f else 1f
                        },
                    handleModifier = Modifier
                        .pointerInput(imageUrl) {
                            detectDragGestures(
                                onDragStart = {
                                    isDragging = true
                                    initialIndex = index
                                    currentIndex = index
                                },
                                onDragEnd = {
                                    if (currentIndex != initialIndex) {
                                        onMoveImage(initialIndex, currentIndex)
                                    }
                                    isDragging = false
                                    draggedDistance = 0f
                                },
                                onDragCancel = {
                                    isDragging = false
                                    draggedDistance = 0f
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    draggedDistance += dragAmount.y

                                    val layoutInfo = lazyListState.layoutInfo
                                    val visibleItems = layoutInfo.visibleItemsInfo

                                    // 1. Find the item currently being dragged
                                    val currentItem = visibleItems.find { it.key == imageUrl }
                                        ?: return@detectDragGestures

                                    // 2. Calculate the "Center" point of where the item is being held
                                    val currentOffset = currentItem.offset + draggedDistance
                                    val currentCenter = currentOffset + (currentItem.size / 2)

                                    // 3. Find a target item that our "Center" is currently hovering over
                                    val targetItem = visibleItems.find { item ->
                                        // IMPORTANT: item.index 0 is your Header. Skip it.
                                        if (item.index == 0 || item.key == imageUrl) return@find false

                                        currentCenter.toInt() in item.offset..(item.offset + item.size)
                                    }

                                    if (targetItem != null) {
                                        // Convert LazyColumn index back to List index
                                        val newIndex =
                                            (targetItem.index - 1).coerceIn(uiState.post.images.indices)
                                        val oldIndex =
                                            (currentItem.index - 1).coerceIn(uiState.post.images.indices)

                                        if (oldIndex != newIndex) {
                                            // Calculate how much to snap the draggedDistance
                                            // so the item doesn't "jump" visually when the list reorders
                                            draggedDistance += currentItem.offset - targetItem.offset
                                            onMoveImage(oldIndex, newIndex)
                                        }
                                    }

                                    // 4. Auto-scroll logic
                                    val topEdge = 100.dp.toPx()
                                    val bottomEdge = layoutInfo.viewportSize.height - 100.dp.toPx()
                                    if (currentCenter < topEdge) {
                                        coroutineScope.launch { lazyListState.scrollBy(-15f) }
                                    } else if (currentCenter > bottomEdge) {
                                        coroutineScope.launch { lazyListState.scrollBy(15f) }
                                    }
                                }
                            )
                        }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onAddImageClick,
                    shape = RoundedCornerShape(24.dp),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 1.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.ic_comment),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("New image", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NewPostScreenPreview() {
    LievitoTheme {
        NewPostScreenContent(
            uiState = NewPostState(
                post = Post(
                    id = "1",
                    title = "Title",
                    content = "My first post!",
                    createdAt = "",
                    updatedAt = "",
                    author = User("hello", "ok", "ok", ""),
                    commentsCount = 0,
                    likesCount = 0,
                    images = listOf("1", "2"),
                    isLikedByMe = false,
                )
            )
        )
    }
}
