package com.lievito.app.feature_recipe.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RatingStars(
    rating: Float?,
    modifier: Modifier = Modifier,
    onRatingSelected: ((Int) -> Unit)? = null,
    isLoading: Boolean = false
) {
    val filledColor = MaterialTheme.colorScheme.primary
    val emptyColor = MaterialTheme.colorScheme.surfaceVariant
    val interactiveColor = MaterialTheme.colorScheme.secondary
    val displayRating = rating ?: 0f

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(5) { index ->
            val starValue = index + 1
            val color = when {
                displayRating >= starValue -> filledColor
                displayRating >= starValue - 0.5f -> filledColor
                else -> emptyColor
            }

            Text(
                text = when {
                    displayRating >= starValue -> "★"
                    displayRating >= starValue - 0.5f -> "★"
                    else -> "☆"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (onRatingSelected != null && !isLoading) interactiveColor else color,
                modifier = if (onRatingSelected != null) {
                    Modifier.clickable(enabled = !isLoading) { onRatingSelected(starValue) }
                } else Modifier
            )
        }

        if (onRatingSelected == null && rating != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = String.format("%.1f", rating),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RatingStarsSmall(
    rating: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val filledColor = MaterialTheme.colorScheme.primary
        val emptyColor = MaterialTheme.colorScheme.surfaceVariant

        repeat(5) { index ->
            val starValue = index + 1
            val color =
                if (rating >= starValue) filledColor else if (rating >= starValue - 0.5f) filledColor else emptyColor

            Text(
                text = if (rating >= starValue) "★" else if (rating >= starValue - 0.5f) "★" else "☆",
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }

        Spacer(modifier = Modifier.width(2.dp))
        Text(
            text = String.format("%.1f", rating),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
