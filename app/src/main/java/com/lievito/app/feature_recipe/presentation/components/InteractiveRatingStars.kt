package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

@Composable
fun InteractiveRatingStars(
    currentRating: Int?,
    onRatingSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    val filledColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            val starValue = index + 1
            val isSelected = currentRating != null && starValue <= currentRating

            Text(
                text = if (isSelected) "★" else "☆",
                style = MaterialTheme.typography.titleLarge,
                color = if (isSelected) filledColor else emptyColor,
                modifier = Modifier
                    .clickable(
                        enabled = !isLoading,
                        role = Role.Button,
                        onClick = { onRatingSelected(starValue) }
                    )
            )
        }
    }
}