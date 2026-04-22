package com.lievito.app.feature_preferences.presentation.component

import android.graphics.pdf.models.ListItem
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * A group of settings wrapped for border radius purposes
 *
 * @param title Title text
 * @param items Composables that gets applied border radius
 *
 * ### Usage
 * ```kt
 *SettingsGroup(
 *  title = "test",
 *  items = listOf(
 *      {
 *          ListItem(
 *              headlineContent = { Text("Debug Test") },
 *              supportingContent = { Text("A variable that does simply nothing") },
 *              trailingContent = {
 *                  Switch(
 *                      true,
 *                      null
 *                  )
 *              },
 *              colors = ListItemDefaults.colors(
 *                  containerColor = MaterialTheme.colorScheme.surfaceContainer,
 *              )
 *          )
 *      },
 *      {
 *          ListItem(
 *              headlineContent = { Text("test") },
 *              colors = ListItemDefaults.colors(
 *                  containerColor = MaterialTheme.colorScheme.surfaceContainer
 *              )
 *          )
 *      },
 *      {
 *          ListItem(
 *              headlineContent = { Text("test") },
 *              colors = ListItemDefaults.colors(
 *                  containerColor = MaterialTheme.colorScheme.surfaceContainer
 *              )
 *          )
 *      },
 *      {
 *          ListItem(
 *              headlineContent = { Text("test") },
 *              colors = ListItemDefaults.colors(
 *                  containerColor = MaterialTheme.colorScheme.surfaceContainer
 *              )
 *          )
 *      }
 *  )
 *)
 * ```
 */
@Composable
fun SettingsGroup(
    title: String? = null,
    items: List<@Composable () -> Unit>
) {
    Column(
        modifier = Modifier.padding(16.dp)
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 16.dp, bottom = 8.dp)
            )
        }

        Surface(
            color = Color.Transparent,
        ) {
            Column {
                items.forEachIndexed { index, item ->
                    val shape = when {
                        items.size == 1 -> RoundedCornerShape(24.dp)
                        index == 0 -> RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
                        index == items.lastIndex -> RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp, topStart = 8.dp, topEnd = 8.dp)
                        else -> RoundedCornerShape(8.dp)
                    }

                    Surface(shape = shape) {
                        item()
                    }

                    if (index < items.lastIndex) {
                        HorizontalDivider(
                            thickness = 2.dp,
                            color = Color.Transparent
                        )
                    }
                }
            }
        }
    }
}

@Composable
@Preview
fun SettingsGroupPreview() {
    com.lievito.app.core.util.Preview {
        SettingsGroup(
            title = "Test",
            items = listOf(
                {
                    ListItem(
                        headlineContent = { Text("Debug Test") },
                        supportingContent = { Text("A variable that does simply nothing") },
                        trailingContent = {
                            Switch(
                                true,
                                null
                            )
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        )
                    )
                },
                {
                    ListItem(
                        headlineContent = { Text("Debug Test") },
                        supportingContent = { Text("A variable that does simply nothing") },
                        colors = ListItemDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        )
                    )
                },
            )
        )
    }

}