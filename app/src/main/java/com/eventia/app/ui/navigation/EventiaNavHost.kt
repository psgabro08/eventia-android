package com.eventia.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.eventia.app.ui.auth.LoginScreen
import com.eventia.app.ui.auth.RegisterScreen
import com.eventia.app.ui.auth.SplashScreen
import com.eventia.app.ui.events.EventDetailScreen
import com.eventia.app.ui.events.EventsCatalogScreen
import com.eventia.app.ui.profile.ProfileScreen
import com.eventia.app.ui.profile.SavedEventsScreen
import com.eventia.app.ui.venues.VenueDetailScreen
import com.eventia.app.ui.venues.VenuesListScreen

private data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun EventiaNavHost() {
    val rootNavController = rememberNavController()

    NavHost(
        navController = rootNavController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToMain = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    rootNavController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    rootNavController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    rootNavController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    rootNavController.popBackStack()
                }
            )
        }

        composable(Screen.Main.route) {
            MainScaffold(rootNavController = rootNavController)
        }

        composable(
            route = Screen.EventDetail.route,
            arguments = listOf(navArgument("eventId") { type = NavType.IntType })
        ) { backStackEntry ->
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: return@composable
            EventDetailScreen(
                eventId = eventId,
                onNavigateBack = { rootNavController.popBackStack() },
                onNavigateToVenue = { venueId ->
                    rootNavController.navigate(Screen.VenueDetail.createRoute(venueId))
                }
            )
        }

        composable(
            route = Screen.VenueDetail.route,
            arguments = listOf(navArgument("venueId") { type = NavType.IntType })
        ) { backStackEntry ->
            val venueId = backStackEntry.arguments?.getInt("venueId") ?: return@composable
            VenueDetailScreen(
                venueId = venueId,
                onNavigateBack = { rootNavController.popBackStack() },
                onEventClick = { eventId ->
                    rootNavController.navigate(Screen.EventDetail.createRoute(eventId))
                }
            )
        }
    }
}

@Composable
private fun MainScaffold(rootNavController: NavHostController) {
    val bottomNavController = rememberNavController()
    val navItems = listOf(
        BottomNavItem(Screen.Events, "Eventos", Icons.Filled.Event, Icons.Outlined.Event),
        BottomNavItem(Screen.Venues, "Sedes", Icons.Filled.LocationCity, Icons.Outlined.LocationCity),
        BottomNavItem(Screen.Saved, "Agenda", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
        BottomNavItem(Screen.Profile, "Perfil", Icons.Filled.Person, Icons.Outlined.Person)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                navItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            bottomNavController.navigate(item.screen.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = Screen.Events.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Events.route) {
                EventsCatalogScreen(
                    onEventClick = { eventId ->
                        rootNavController.navigate(Screen.EventDetail.createRoute(eventId))
                    }
                )
            }
            composable(Screen.Venues.route) {
                VenuesListScreen(
                    onVenueClick = { venueId ->
                        rootNavController.navigate(Screen.VenueDetail.createRoute(venueId))
                    }
                )
            }
            composable(Screen.Saved.route) {
                SavedEventsScreen(
                    onEventClick = { eventId ->
                        rootNavController.navigate(Screen.EventDetail.createRoute(eventId))
                    }
                )
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onLoggedOut = {
                        rootNavController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Main.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}