package com.lievito.app.core.presentation.navigation.components

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.lievito.app.R
import com.lievito.app.core.presentation.navigation.Screen

data class BottomTab(
    val route: String?,
    val label: String,
    val iconRes: Int
)

val bottomNavRoutes = setOf(
    "post_feed",
    "starters_list",
    "recipe_list",
    "baking_list",
    "profile/me",
    "profile/",
)

val bottomTabs = listOf(
    BottomTab("post_feed", "Feed", R.drawable.ic_comment),
    BottomTab("recipe_list", "Recipes", R.drawable.ic_menu_book),
    BottomTab("starters_list", "Starters", R.drawable.ic_star_outlined),
    BottomTab("baking_list", "Baking", R.drawable.ic_alarm),
    BottomTab(Screen.Profile.ME, "Profile", R.drawable.ic_account_circle),
)

@Composable
fun LievitoNavigationBar(
    navController: NavHostController
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        bottomTabs.forEach { item ->
            val selected = currentDestination?.hierarchy?.any { dest ->
                item.route?.let { route -> dest.route?.startsWith(route) } ?: false
            } == true

            NavigationBarItem(
                selected = selected,
                onClick = {
                    item.route?.let { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.iconRes),
                        contentDescription = item.label
                    )
                },
                label = { Text(item.label) }
            )
        }
    }
}

