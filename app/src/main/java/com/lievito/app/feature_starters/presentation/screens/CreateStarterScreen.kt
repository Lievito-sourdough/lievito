package com.lievito.app.feature_starters.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.lievito.app.R
import com.lievito.app.core.domain.model.Resource
import com.lievito.app.core.presentation.navigation.components.rememberImagePickerConfig
import com.lievito.app.core.util.copyImageToAppStorage
import com.lievito.app.feature_imagepicker.presentation.components.CameraPickerState
import com.lievito.app.feature_imagepicker.presentation.components.GalleryPickerState
import com.lievito.app.feature_imagepicker.domain.model.ImagePickerResult
import com.lievito.app.feature_imagepicker.presentation.components.ImagePickerDialog

import com.lievito.app.feature_starters.presentation.viewmodels.CreateStarterUiState
import com.lievito.app.feature_starters.presentation.viewmodels.CreateStarterViewModel
import android.Manifest
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.lievito.app.feature_starters.presentation.viewmodels.CreateStarterIntent


@Composable
fun CreateStarterScreen(
    viewModel: CreateStarterViewModel = hiltViewModel(),
    starterId: String? = null,
    initialRecipeId: String? = null,
    onNavigateBack: () -> Unit,
    onNavigateToDetails: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val imagePickerConfig = rememberImagePickerConfig()


    LaunchedEffect(starterId) {
        if (starterId != null) {
            viewModel.loadStarter(starterId)
        }
    }

    LaunchedEffect(initialRecipeId) {
        if (initialRecipeId != null) {
            viewModel.loadFromRecipe(initialRecipeId)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.intent.collect { intent ->
            when (intent) {
                is CreateStarterIntent.NavigateToDetails -> onNavigateToDetails(intent.starterId)
            }
        }
    }

    CreateStarterScreenContent(
        uiState = uiState,
        cameraState = imagePickerConfig.cameraState,
        galleryState = imagePickerConfig.galleryState,
        onSetFlourType = viewModel::setFlourType,
        onSetDefaultRatio = viewModel::setDefaultRatio,
        onSetStatus = viewModel::setStatus,
        onSetImage = viewModel::setImage,
        onSetNotificationTime = viewModel::setNotificationTime,
        onCreateStarter = viewModel::createStarter,
        onNavigateBack = onNavigateBack,
        onSetReminderDay = viewModel::setReminderDay
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateStarterScreenContent(
    uiState: CreateStarterUiState,
    cameraState: CameraPickerState,
    galleryState: GalleryPickerState,
    onSetFlourType: (String) -> Unit = {},
    onSetDefaultRatio: (String) -> Unit = {},
    onSetStatus: (String) -> Unit = {},
    onSetImage: (String?) -> Unit = {},
    onSetNotificationTime: (Int, Int) -> Unit = { _, _ -> },
    onCreateStarter: (name: String, imageUri: String?, note: String) -> Unit = { _, _, _ -> },
    onNavigateBack: () -> Unit = {},
    onSetReminderDay: (String) -> Unit = {},
) {
    val presetRatios = listOf("1:1:1", "1:2:2", "1:5:5")
    var showTimePicker by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current

    var isEditing by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current


    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            // Her kan du evt. vise en Snackbar om at de ikke får varsler
        }
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(uiState.name, uiState.note) {
        if (name.isEmpty()) name = uiState.name
        if (note.isEmpty()) note = uiState.note
    }
    LaunchedEffect(Unit) {
        cameraState.flow.collect { result ->
            isLoading = result is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    val uri = (result.data as? ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        var localPath = copyImageToAppStorage(context, uri)
                        selectedUri = uri
                        onSetImage(localPath)
                        showDialog = false
                    }
                }

                else -> {}
            }
        }
    }

    LaunchedEffect(Unit) {
        galleryState.flow.collect { result ->
            isLoading = result is Resource.Loading
            when (result) {
                is Resource.Success -> {
                    val uri = (result.data as? ImagePickerResult.Single)?.uri
                    if (uri != null) {
                        var localPath = copyImageToAppStorage(context, uri)
                        selectedUri = uri
                        onSetImage(localPath)
                        showDialog = false
                    }
                }

                else -> {}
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

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = uiState.reminderHour ?: 8,
            initialMinute = uiState.reminderMinute ?: 0
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Set reminder time") },
            text = { TimePicker(state = timePickerState) },
            confirmButton = {
                Button(onClick = {
                    onSetNotificationTime(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(top = 16.dp, bottom = 34.dp, start = 16.dp, end = 16.dp)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    isEditing = false
                })
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(2f)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.onSurfaceVariant)
                .clickable { showDialog = true }

        ) {

            if (selectedUri != null) {
                AsyncImage(
                    model = selectedUri,
                    contentDescription = "starter picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else if (uiState.imageUrl != null) {
                AsyncImage(
                    model = uiState.imageUrl,
                    contentDescription = "starter picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = "Add picture",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (isEditing) {
            TextField(
                value = name,
                onValueChange = { name = it },
                textStyle = MaterialTheme.typography.headlineLarge,
                singleLine = true,
                keyboardActions = KeyboardActions(onDone = { isEditing = false }),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Done,
                    capitalization = KeyboardCapitalization.Words
                ),
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 16.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .padding(top = 16.dp, bottom = 16.dp)
                    .clickable { isEditing = true },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = name.ifEmpty { "New Starter" },
                    modifier = Modifier
                        .padding(top = 16.dp, bottom = 16.dp)
                        .clickable { isEditing = true },
                    style = MaterialTheme.typography.headlineLarge,
                    color = if (name.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Text(
            "Details", style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Flour type",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )

        val options = listOf("White", "Whole wheat", "Rye", "Gluten free", "Mix")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            maxItemsInEachRow = 3
        ) {
            options.forEach { label ->
                FilterChip(
                    selected = uiState.flourType == label,
                    onClick = { onSetFlourType(label) },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Default ratio",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )

        val options2 = listOf("1:1:1", "1:2:2", "1:5:5", "Custom")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options2.forEach { label ->
                FilterChip(
                    selected = if (label == "Custom") uiState.isCustomRatio
                    else uiState.defaultRatio == label && !uiState.isCustomRatio,
                    onClick = { onSetDefaultRatio(label) },
                    label = { Text(label) }
                )
            }
            if (uiState.isCustomRatio) {
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = if (presetRatios.contains(uiState.defaultRatio)) "" else uiState.defaultRatio,
                    onValueChange = { onSetDefaultRatio(it) },
                    label = { Text("Custom ratio (e.g. 1:3:3)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Status",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )

        val options3 = listOf("Active", "Refrigerated", "Dormant")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options3.forEach { label ->
                FilterChip(
                    selected = uiState.status == label,
                    onClick = { onSetStatus(label) },
                    label = { Text(label) }
                )
            }
        }

        if (uiState.status == "Active" || uiState.status == "Refrigerated") {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_info),
                        contentDescription = "info",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (uiState.status == "Active")
                            "A starter kept at room temperature is considered active and should be fed once a day"
                        else
                            "A starter kept in the refrigerator should be fed once a week",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        if (uiState.status == "Refrigerated") {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Reminder day",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )

            val days =
                listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
            //var selectedDays by remember { mutableStateOf(uiState.reminderDays) }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            ) {
                days.forEach { day ->
                    FilterChip(
                        selected = uiState.reminderDays?.contains(day) == true,
                        onClick = {
                            onSetReminderDay(day)
                        },
                        label = { Text(day) }
                    )
                }
            }
        }

        if (uiState.status == "Active" || uiState.status == "Refrigerated") {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Notification time",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )

            OutlinedButton(
                onClick = { showTimePicker = true }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_alarm),
                        contentDescription = "notification time",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (uiState.reminderHour != null)
                            "Reminder set to %02d:%02d".format(
                                uiState.reminderHour,
                                uiState.reminderMinute
                            )
                        else "Set reminder"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Notes", style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Left
        )

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                capitalization = KeyboardCapitalization.Sentences
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onCreateStarter(name, uiState.imageUrl, note)
            }
        ) {
            Text("Save")
        }
    }
}