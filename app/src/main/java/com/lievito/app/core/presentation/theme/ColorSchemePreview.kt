package com.lievito.app.core.presentation.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true, widthDp = 1200, heightDp = 1800)
@Composable
fun PreviewColorScheme() {
    LievitoTheme {
        ColorSchemePreview()
    }
}

@Composable
private fun ColorSchemePreview() {
    val c = MaterialTheme.colorScheme

    val colorItems = listOf(
        "primary" to (c.primary to c.onPrimary),
        "onPrimary" to (c.onPrimary to c.primary),
        "primaryContainer" to (c.primaryContainer to c.onPrimaryContainer),
        "onPrimaryContainer" to (c.onPrimaryContainer to c.primaryContainer),
        "inversePrimary" to (c.inversePrimary to c.onSurface),

        "secondary" to (c.secondary to c.onSecondary),
        "onSecondary" to (c.onSecondary to c.secondary),
        "secondaryContainer" to (c.secondaryContainer to c.onSecondaryContainer),
        "onSecondaryContainer" to (c.onSecondaryContainer to c.secondaryContainer),

        "tertiary" to (c.tertiary to c.onTertiary),
        "onTertiary" to (c.onTertiary to c.tertiary),
        "tertiaryContainer" to (c.tertiaryContainer to c.onTertiaryContainer),
        "onTertiaryContainer" to (c.onTertiaryContainer to c.tertiaryContainer),

        "background" to (c.background to c.onBackground),
        "onBackground" to (c.onBackground to c.background),

        "surface" to (c.surface to c.onSurface),
        "onSurface" to (c.onSurface to c.surface),
        "surfaceVariant" to (c.surfaceVariant to c.onSurfaceVariant),
        "onSurfaceVariant" to (c.onSurfaceVariant to c.surfaceVariant),
        "surfaceTint" to (c.surfaceTint to c.onSurface),

        "surfaceContainerLowest" to (c.surfaceContainerLowest to c.onSurface),
        "surfaceContainerLow" to (c.surfaceContainerLow to c.onSurface),
        "surfaceContainer" to (c.surfaceContainer to c.onSurface),
        "surfaceContainerHigh" to (c.surfaceContainerHigh to c.onSurface),
        "surfaceContainerHighest" to (c.surfaceContainerHighest to c.onSurface),
        "surfaceBright" to (c.surfaceBright to c.onSurface),
        "surfaceDim" to (c.surfaceDim to c.onSurface),

        "inverseSurface" to (c.inverseSurface to c.inverseOnSurface),
        "inverseOnSurface" to (c.inverseOnSurface to c.inverseSurface),

        "error" to (c.error to c.onError),
        "onError" to (c.onError to c.error),
        "errorContainer" to (c.errorContainer to c.onErrorContainer),
        "onErrorContainer" to (c.onErrorContainer to c.errorContainer),

        "outline" to (c.outline to c.surface),
        "outlineVariant" to (c.outlineVariant to c.surface),
        "scrim" to (c.scrim to c.onSurface),

        "primaryFixed" to (c.primaryFixed to c.onPrimaryFixed),
        "primaryFixedDim" to (c.primaryFixedDim to c.onPrimaryFixedVariant),
        "onPrimaryFixed" to (c.onPrimaryFixed to c.primaryFixed),
        "onPrimaryFixedVariant" to (c.onPrimaryFixedVariant to c.primaryFixedDim),

        "secondaryFixed" to (c.secondaryFixed to c.onSecondaryFixed),
        "secondaryFixedDim" to (c.secondaryFixedDim to c.onSecondaryFixedVariant),
        "onSecondaryFixed" to (c.onSecondaryFixed to c.secondaryFixed),
        "onSecondaryFixedVariant" to (c.onSecondaryFixedVariant to c.secondaryFixedDim),

        "tertiaryFixed" to (c.tertiaryFixed to c.onTertiaryFixed),
        "tertiaryFixedDim" to (c.tertiaryFixedDim to c.onTertiaryFixedVariant),
        "onTertiaryFixed" to (c.onTertiaryFixed to c.tertiaryFixed),
        "onTertiaryFixedVariant" to (c.onTertiaryFixedVariant to c.tertiaryFixedDim)
    )

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 180.dp),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(colorItems) { (name, colors) ->
            ColorCard(
                name = name,
                background = colors.first,
                content = colors.second
            )
        }
    }
}

@Composable
private fun ColorCard(
    name: String,
    background: Color,
    content: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(min = 96.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = name,
                color = content,
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = background.toArgb().toHexString(),
                color = content,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun Int.toHexString(): String {
    return String.format("#%08X", this)
}
