package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lievito.app.feature_recipe.domain.model.FlourType
import com.lievito.app.feature_recipe.domain.model.RecipeType

fun RecipeType.displayName(): String = when (this) {
    RecipeType.STARTER -> "Starter"
    RecipeType.SOURDOUGH -> "Sourdough"
    RecipeType.BREAD -> "Bread"
}

fun FlourType.displayName(): String = when (this) {
    FlourType.ALL_PURPOSE -> "All Purpose"
    FlourType.BREAD_FLOUR -> "Bread Flour"
    FlourType.WHOLE_WHEAT -> "Whole Wheat"
    FlourType.RYE -> "Rye"
    FlourType.TIPO_00 -> "Tipo 00"
    FlourType.SEMOLINA -> "Semolina"
    FlourType.SPELT -> "Spelt"
    FlourType.EINKORN -> "Einkorn"
    FlourType.OTHER -> "Other"
}

@Composable
fun TimeChip(
    modifier: Modifier = Modifier,
    label: String,
    minutes: Int,
    highlight: Boolean = false
) {
    Column(
        modifier = modifier
            .background(
                if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                MaterialTheme.shapes.small
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${minutes}min",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TimeChipsRow(
    modifier: Modifier = Modifier,
    prepMinutes: Int?,
    restMinutes: Int?,
    bakeMinutes: Int?,
    totalMinutes: Int
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        prepMinutes?.takeIf { it > 0 }?.let {
            TimeChip(label = "Prep", minutes = it)
        }
        restMinutes?.takeIf { it > 0 }?.let {
            TimeChip(label = "Rest", minutes = it)
        }
        bakeMinutes?.takeIf { it > 0 }?.let {
            TimeChip(label = "Bake", minutes = it)
        }
        if (totalMinutes > 0) {
            TimeChip(label = "Total", minutes = totalMinutes, highlight = true)
        }
    }
}
