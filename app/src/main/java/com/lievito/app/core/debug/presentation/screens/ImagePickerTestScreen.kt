package com.lievito.app.core.debug.presentation.screens

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog

@Composable
fun ImagePickerTestScreen(
    onNavigateBack: () -> Unit,
    cameraState: CameraPickerState,
    galleryState: GalleryPickerState,
) {
    var showDialog by remember { mutableStateOf(false) }
    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var lastResult by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        cameraState.flow.collect { result ->
            isLoading = result is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    lastResult = "Camera: Success"
                    val uri = (result.data as? ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        selectedUris = listOf(uri)
                    }
                }
                is Resource.Error -> {
                    lastResult = "Camera: ${result.message}"
                }
                is Resource.Loading -> {
                    lastResult = "Camera: Loading..."
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        galleryState.flow.collect { result ->
            isLoading = result is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    lastResult = "Gallery: Success"
                    when (val data = result.data) {
                        is ImagePickerResult.Single -> {
                            selectedUris = listOf(data.uri)
                        }
                        is ImagePickerResult.Multiple -> {
                            selectedUris = data.uris
                        }
                    }
                }
                is Resource.Error -> {
                    lastResult = "Gallery: ${result.message}"
                }
                is Resource.Loading -> {
                    lastResult = "Gallery: Loading..."
                }
            }
        }
    }

    if (showDialog) {
        ImagePickerDialog(
            cameraState = cameraState,
            galleryState = galleryState,
            onDismiss = { showDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Image Picker Test Screen",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onNavigateBack) {
            Text("Go Back")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Test Individual Pickers",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { cameraState.launch() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Camera")
            }

            Button(
                onClick = { galleryState.launch() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Gallery")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open ImagePickerDialog")
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else if (lastResult != null) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Last Result:",
                        style = MaterialTheme.typography.labelMedium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = lastResult ?: "")
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (selectedUris.isNotEmpty()) {
            Text(
                text = "Selected Images (${selectedUris.size}):",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(selectedUris) { uri ->
                    ImagePreview(
                        uri = uri,
                        modifier = Modifier
                            .size(120.dp)
                            .clip(MaterialTheme.shapes.medium)
                    )
                }
            }
        }
    }
}

@Composable
private fun ImagePreview(
    uri: Uri,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = uri,
        contentDescription = null,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline),
        contentScale = ContentScale.Crop
    )
}