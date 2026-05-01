package com.lievito.app.feature_starters.presentation.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.lievito.app.feature_starters.presentation.viewmodels.DetailsUiState
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lievito.app.core.util.Preview
import com.lievito.app.feature_starters.presentation.viewmodels.DetailsViewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.room.util.TableInfo
import androidx.room.util.copy
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.presentation.navigation.components.rememberImagePickerConfig
import com.lievito.app.core.util.copyImageToAppStorage
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog
import com.lievito.app.feature_starters.domain.model.Starter
import com.lievito.app.feature_starters.domain.model.formatLastFed

@Composable
fun DetailsScreen(
    viewModel: DetailsViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToEdit: () -> Unit,
    onNavigateToOverview: () -> Unit,
    onNavigateToFeedingHistory: () -> Unit,
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val imagePickerConfig = rememberImagePickerConfig()

    Scaffold(
    ) { innerPadding ->
        DetailsScreenContent(
            modifier = Modifier.padding(innerPadding),
            uiState = uiState,
            onNavigateBack = onNavigateBack,
            onNavigateToOverview = onNavigateToOverview,
            onNavigateToEdit = onNavigateToEdit,
            onSaveNote = viewModel::saveNote,
            onFeed = viewModel::feedStarter,
            onSetShowFeedDialog = viewModel::setShowFeedDialog,
            cameraState = imagePickerConfig.cameraState,
            galleryState = imagePickerConfig.galleryState,
            onSetImage = viewModel::setImage,
            onDeleteStarter = viewModel::deleteStarter,
            onSetShowDeleteDialog = viewModel::setShowDeleteDialog,
            onSetFeedingRatio = viewModel::setFeedingRatio,
            onNavigateToFeedingHistory = onNavigateToFeedingHistory,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DetailsScreenContent(
    modifier: Modifier = Modifier,
    uiState: DetailsUiState,
    onNavigateBack: () -> Unit,
    onNavigateToOverview: () -> Unit,
    onNavigateToEdit: () -> Unit,
    onSaveNote: (String) -> Unit,
    onSetShowFeedDialog: (Boolean) -> Unit,
    onSetFeedingRatio: (String) -> Unit,
    onFeed:()-> Unit,
    cameraState: CameraPickerState,
    galleryState: GalleryPickerState,
    onSetImage: (String?) -> Unit,
    onDeleteStarter: () -> Unit,
    onSetShowDeleteDialog: (Boolean) -> Unit,
    onNavigateToFeedingHistory: () -> Unit,
){
    var showDialog by remember { mutableStateOf(false) }
    var selectedUri by remember {mutableStateOf<Uri?>(null)}
    var isLoading by remember {mutableStateOf(false)}
    val context = LocalContext.current
    val presetRatios = listOf("1:1:1", "1:2:2", "1:5:5")

    LaunchedEffect(Unit) {
        cameraState.flow.collect{ result ->
            isLoading = result is Resource.Loading
            when(result){
                is Resource.Success -> {
                    val uri = (result.data as? ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        val localPath = copyImageToAppStorage(context, uri) ?: return@collect
                        selectedUri = uri
                        onSetImage(localPath)
                    }
                }
                else -> {}
            }
        }
    }

    LaunchedEffect(Unit){
        galleryState.flow.collect {result ->
            isLoading = result is Resource.Loading
            when (result){
                is Resource.Success -> {
                    val uri = (result.data as? ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        val localPath = copyImageToAppStorage(context, uri) ?: return@collect
                        selectedUri = uri
                        onSetImage(localPath)
                    }
                }
                else -> {}
            }
        }
    }

    if (showDialog){
        ImagePickerDialog(
            cameraState = cameraState,
            galleryState = galleryState,
            onDismiss = {showDialog = false}
        )
    }

    if (uiState.isLoading) {
        CircularProgressIndicator()
    } else {
        uiState.starter?.let { starter ->

    if(uiState.showDeleteDialog){
        AlertDialog(
            onDismissRequest = {onSetShowDeleteDialog(false)},
            title = {Text("Delete ${starter.name}?")},
            text = {Text("This can not be undone.")},
            confirmButton = {
                Button(onClick = {
                    onDeleteStarter()
                    onNavigateBack()
                }) {Text("Delete")}
            },
            dismissButton = {
                TextButton(onClick = {onSetShowDeleteDialog(false)}) {Text("Cancel") }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding( bottom = 34.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        TopAppBar(
            title = { Text(uiState.starter?.name ?: "Details") },
            navigationIcon = {
                IconButton(onClick = onNavigateToOverview) {
                    Icon(painter = painterResource(R.drawable.ic_arrow_back), contentDescription = "back")
                }
            },
            actions = {
                var expanded by remember { mutableStateOf(false) }
                IconButton(onClick = { expanded = true }) {
                    Icon(painter= painterResource(R.drawable.ic_more_vertical), contentDescription = "menu")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Delete") },
                        onClick = {
                            expanded = false
                            onSetShowDeleteDialog(true)
                        }
                    )
                    DropdownMenuItem(
                        text = {Text("Edit")},
                        onClick = {
                            expanded = false
                            onNavigateToEdit()
                        }
                    )
                }
            },
        )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .aspectRatio(2f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { showDialog = true }

                ) {
                    if (starter.imageUrl != null) {
                        AsyncImage(
                            model = starter.imageUrl,
                            contentDescription = "starter picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    else{
                        Icon(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = "Add picture",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.Center))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
/*
                Text(
                    starter.name,
                    modifier = Modifier.padding(top = 16.dp, bottom = 16.dp),
                    style = MaterialTheme.typography.headlineLarge
                ) */

                Button(onClick = {onSetShowFeedDialog(true) }, shape = RoundedCornerShape(8.dp)) {
                    Text(text = "Feed now")
                }

        TextButton(
            shape = RoundedCornerShape(8.dp),
            onClick = onNavigateToFeedingHistory,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("See all feedings")
        }

                if(uiState.showFeedDialog){
                    var customRatio by remember { mutableStateOf("") }
                    AlertDialog(
                        onDismissRequest = { onSetShowFeedDialog(false) },
                        title = { Text("Feed ${starter.name}") },
                        text = {
                            Column{
                                Text("Feed with ratio ${uiState.feedRatio}")
                                val options2 = listOf("1:1:1", "1:2:2", "1:5:5", "Custom")
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    options2.forEach {label ->
                                        FilterChip(
                                            selected = if (label == "Custom") uiState.isCustomRatio
                                            else uiState.feedRatio == label && !uiState.isCustomRatio,
                                            onClick = {onSetFeedingRatio(label)},
                                            label ={Text(label) }
                                        )
                                    }
                                }
                                if(uiState.isCustomRatio){
                                    OutlinedTextField(
                                        value = if (presetRatios.contains(uiState.feedRatio)) "" else uiState.feedRatio,
                                        onValueChange = { onSetFeedingRatio(it) },
                                        label = {Text("Enter ratio (e.g 1:3:3)")},
                                        singleLine = true,
                                    )
                                }
                            }
                        },
                        confirmButton = {Button(onClick = {onFeed()}) {Text("Feed")} },
                        dismissButton = {TextButton(onClick = {onSetShowFeedDialog(false)}) {Text("Cancel")} }
                    )
                }

                Text(
                    "Stats", style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Left
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(100.dp)
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Last fed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = starter.formatLastFed(System.currentTimeMillis()),
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(100.dp)
                            .weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total times fed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = uiState.feedings.size.toString(),
                                style = MaterialTheme.typography.headlineSmall,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(
                    "Details", style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Left
                )
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp))
                {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Flour type", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(120.dp))
                            Text(starter.flourType, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Default ratio", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(120.dp))
                            Text(starter.defaultRatio, style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Text("Status", style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(120.dp))
                            Text(starter.status, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Notifications", style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )
        Card(colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth())
        {
            Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Time",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.width(120.dp)
                    )
                    Text(
                        if (starter.reminderHour != null && starter.reminderMinute != null)
                            "%02d:%02d".format(starter.reminderHour, starter.reminderMinute)
                        else "Not set",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (starter.status == "Active") {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Frequency",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.width(120.dp)
                        )
                        Text("Once a day", style = MaterialTheme.typography.bodyMedium)
                    }
                } else if (starter.status == "Refrigerated") {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "On day",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.width(120.dp)
                        )

                        //val selectedDays = starter.reminderDays?.split(",")?.toSet() ?: emptySet()

                        if (starter.reminderDays.isNullOrEmpty()) {
                            Text("Not set", style = MaterialTheme.typography.bodyMedium)
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                FilterChip(
                                    selected = true,
                                    onClick = {},
                                    enabled = false,
                                    label = { Text(starter.reminderDays) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        disabledSelectedContainerColor = MaterialTheme.colorScheme.primary,
                                        disabledLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Text(
                    "Notes", style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Left
                )

                var text by remember { mutableStateOf(starter.note) }
                OutlinedTextField(
                    value = text,
                    onValueChange = {text = it},
                    modifier = Modifier.fillMaxWidth()
                )

                TextButton(
                    onClick = {onSaveNote(text)},
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.End)
                    ){Text("Save")}
            }
        }
    }
}
