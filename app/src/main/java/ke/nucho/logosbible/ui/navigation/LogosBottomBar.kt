package ke.nucho.logosbible.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

private data class NavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@Composable
fun LogosBottomBar(
    navController: NavController,
    currentRoute: String
) {
    val gold      = Color(0xFFC9A84C)
    val bg2       = Color(0xFF13110D)
    val textMuted = Color(0xFF5A5244)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val activeRoute = navBackStackEntry?.destination?.route ?: currentRoute

    val items = listOf(
        NavItem("Home",      Icons.Default.Home,                 Screen.Home.route),
        NavItem("Books",     Icons.AutoMirrored.Filled.MenuBook, Screen.Books.route),
        NavItem("Search",    Icons.Default.Search,               Screen.Search.route),
        NavItem("Bookmarks", Icons.Default.Bookmark,             Screen.Bookmarks.route),
    )

    NavigationBar(
        containerColor = bg2,
        tonalElevation = 0.dp
    ) {
        items.forEach { item ->
            val selected = activeRoute == item.route

            NavigationBarItem(
                selected = selected,
                enabled  = true,
                onClick  = {
                    if (item.route == Screen.Home.route) {
                        // Home: always pop back cleanly, no saved state
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = false
                                saveState = false
                            }
                            launchSingleTop = true
                            restoreState    = false
                        }
                    } else {
                        // Other tabs: preserve state as normal
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) {
                                inclusive = false
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                },
                icon  = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = gold,
                    selectedTextColor   = gold,
                    unselectedIconColor = textMuted,
                    unselectedTextColor = textMuted,
                    indicatorColor      = Color(0xFF242018)
                )
            )
        }
    }
}