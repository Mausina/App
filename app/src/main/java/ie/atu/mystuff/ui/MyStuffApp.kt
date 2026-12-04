package ie.atu.mystuff.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ie.atu.mystuff.R
import ie.atu.mystuff.ui.navigation.Routes
import ie.atu.mystuff.ui.screens.AddEditItemScreen
import ie.atu.mystuff.ui.screens.CameraScreen
import ie.atu.mystuff.ui.screens.ItemDetailScreen
import ie.atu.mystuff.ui.screens.ItemsListScreen
import ie.atu.mystuff.ui.screens.PortfolioScreen
import ie.atu.mystuff.ui.screens.SettingsScreen

private data class BottomItem(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
)

private val bottomItems = listOf(
    BottomItem(Routes.ITEMS, R.string.nav_items, Icons.AutoMirrored.Filled.List),
    BottomItem(Routes.PORTFOLIO, R.string.nav_portfolio, Icons.Default.ShoppingCart),
    BottomItem(Routes.SETTINGS, R.string.nav_settings, Icons.Default.Settings)
)

@Composable
fun MyStuffApp(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val destinationHierarchy = currentDestination?.hierarchy?.toList() ?: emptyList()

    // The bar is shown only on the three main screens
    val showBottomBar = destinationHierarchy.any { destination ->
        bottomItems.any { it.route == destination.route }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomItems.forEach { item ->
                        val selected = destinationHierarchy.any { it.route == item.route }
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(navController, item.route) },
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.ITEMS,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Routes.ITEMS) {
                ItemsListScreen(
                    contentPadding = innerPadding,
                    onItemClick = { itemId -> navController.navigate(Routes.itemDetail(itemId)) },
                    onAddClick = { navController.navigate(Routes.ADD_ITEM) }
                )
            }
            composable(Routes.PORTFOLIO) {
                PortfolioScreen(contentPadding = innerPadding)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(contentPadding = innerPadding)
            }
            composable(
                route = Routes.ITEM_DETAIL,
                arguments = listOf(navArgument(Routes.ARG_ITEM_ID) { type = NavType.LongType })
            ) { entry ->
                val itemId = entry.arguments?.getLong(Routes.ARG_ITEM_ID) ?: 0L
                ItemDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEditClick = { navController.navigate(Routes.editItem(itemId)) }
                )
            }
            composable(Routes.ADD_ITEM) { entry ->
                AddEditItemScreen(
                    newPhotoPath = entry.photoFromCamera(),
                    onBack = { navController.popBackStack() },
                    onCameraClick = { navController.navigate(Routes.CAMERA) }
                )
            }
            composable(
                route = Routes.EDIT_ITEM,
                arguments = listOf(navArgument(Routes.ARG_ITEM_ID) { type = NavType.LongType })
            ) { entry ->
                AddEditItemScreen(
                    newPhotoPath = entry.photoFromCamera(),
                    onBack = { navController.popBackStack() },
                    onCameraClick = { navController.navigate(Routes.CAMERA) }
                )
            }
            composable(Routes.CAMERA) {
                CameraScreen(
                    onBack = { navController.popBackStack() },
                    onPhotoTaken = { path ->
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set(Routes.RESULT_PHOTO_PATH, path)
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

// The camera screen leaves the path of the new photo in the entry of the form screen
@Composable
private fun NavBackStackEntry.photoFromCamera(): String? {
    val path by savedStateHandle
        .getStateFlow<String?>(Routes.RESULT_PHOTO_PATH, null)
        .collectAsStateWithLifecycle()
    return path
}

// Switches tabs without stacking copies of the screens
private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
