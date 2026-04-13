package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormEvent
import com.lievito.app.feature_recipe.presentation.contract.RecipeFormUiState

@Composable
fun InfoStep(
    modifier: Modifier = Modifier,
    uiState: RecipeFormUiState,
    onEvent: (RecipeFormEvent) -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Basic Info",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Give your recipe a name and description",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = uiState.name,
            onValueChange = { onEvent(RecipeFormEvent.OnNameChange(it)) },
            label = { Text("Recipe Name *") },
            isError = uiState.nameError != null,
            supportingText = uiState.nameError?.let { { Text(it) } },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = uiState.description,
            onValueChange = { onEvent(RecipeFormEvent.OnDescriptionChange(it)) },
            label = { Text("Description (optional)") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )

        if (uiState.showFlourTypeField) {
            Spacer(modifier = Modifier.height(16.dp))
            FlourTypeDropdown(
                selectedType = uiState.flourType,
                onTypeSelected = { onEvent(RecipeFormEvent.OnFlourTypeChange(it)) }
            )
        }

        if (uiState.showYieldField) {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = if (uiState.baseYield > 0) uiState.baseYield.toString() else "",
                onValueChange = {
                    it.toIntOrNull()?.let { yield -> onEvent(RecipeFormEvent.OnYieldChange(yield)) }
                },
                label = { Text("Yield (loaves)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )
        }
    }
}
