package com.lievito.app.feature_posts.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.presentation.theme.LievitoTheme
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import com.lievito.app.feature_imagepicker.presentation.components.rememberCameraLauncher
import com.lievito.app.feature_imagepicker.presentation.components.rememberGalleryLauncher
import com.lievito.app.feature_posts.presentation.viewmodel.NewPostState
import com.lievito.app.feature_posts.presentation.viewmodel.NewPostViewModel

@Composable
fun NewPostScreen(
    viewModel: NewPostViewModel = hiltViewModel(),
    onNavigateBack: (shouldRefresh: Boolean) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var imagePickerIndex by remember { mutableStateOf<Int?>(null) }
    var showImagePicker by remember { mutableStateOf(false) }

    val cameraState = rememberCameraLauncher()
    val galleryState = rememberGalleryLauncher()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetSuccess()
            onNavigateBack(true)
        }
    }

    LaunchedEffect(Unit) {
        cameraState.flow.collect { result ->
            if (result is Resource.Success) {
                val uri = (result.data as ImagePickerResult.Single).uri.toString()
                val index = imagePickerIndex
                if (index != null) {
                    viewModel.replaceImage(index, uri)
                } else {
                    viewModel.addImages(listOf(uri))
                }
                imagePickerIndex = null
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
                val index = imagePickerIndex
                if (index != null && uris.isNotEmpty()) {
                    viewModel.replaceImage(index, uris.first())
                } else {
                    viewModel.addImages(uris)
                }
                imagePickerIndex = null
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
                    .padding(16.dp),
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
            contentPadding = PaddingValues(bottom = 24.dp)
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
                                    val currentItem = visibleItems.find { it.key == imageUrl } ?: return@detectDragGestures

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
                                        val newIndex = (targetItem.index - 1).coerceIn(uiState.post.images.indices)
                                        val oldIndex = (currentItem.index - 1).coerceIn(uiState.post.images.indices)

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
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Black),
                    border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 1.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_comment), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("New image", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun PostImageItem(
    imageUrl: String,
    onRemove: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
    handleModifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .aspectRatio(1.6f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFD9D9D9))
        ) {
            if (imageUrl.isNotEmpty()) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.size(40.dp),
                    onClick = onRemove
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_cancel),
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.width(56.dp).height(40.dp),
                    onClick = onEdit
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_comment),
                            contentDescription = "Edit",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = handleModifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(20.dp).height(2.dp).background(MaterialTheme.colorScheme.onPrimaryContainer))
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.width(20.dp).height(2.dp).background(MaterialTheme.colorScheme.onPrimaryContainer))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NewPostScreenPreview() {
    LievitoTheme {
        NewPostScreenContent(uiState = NewPostState())
    }
}
