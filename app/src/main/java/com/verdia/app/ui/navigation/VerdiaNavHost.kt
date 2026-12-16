package com.verdia.app.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.verdia.app.ui.screens.auth.LoginScreen
import com.verdia.app.ui.screens.auth.RegisterScreen
import com.verdia.app.ui.screens.detail.DetailScreen
import com.verdia.app.ui.screens.garden.GardenScreen
import com.verdia.app.ui.screens.home.HomeScreen
import com.verdia.app.ui.screens.light.LightMeterScreen
import com.verdia.app.ui.screens.profile.ProfileScreen
import com.verdia.app.ui.screens.stats.StatsScreen

/**
 * Grafo de navegación de la app (8 destinos) + navegación adaptativa:
 * barra inferior en móviles y NavigationRail lateral en tablets / horizontal.
 */
@Composable
fun VerdiaNavHost(
    startLoggedIn: Boolean,
    isLoggedIn: Boolean,
    widthSizeClass: WindowWidthSizeClass,
    navController: NavHostController = rememberNavController()
) {
    // El destino inicial solo se decide una vez para no reconstruir el grafo
    val startDestination: Any = remember { if (startLoggedIn) HomeRoute else LoginRoute }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    // Si la sesión se cierra (logout o cuenta borrada) volvemos al login limpiando la pila
    LaunchedEffect(isLoggedIn) {
        val inAuth = currentDestination?.let {
            it.hasRoute(LoginRoute::class) || it.hasRoute(RegisterRoute::class)
        } ?: true
        if (!isLoggedIn && !inAuth) {
            navController.navigate(LoginRoute) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    val showNavigation = TopLevelDestination.entries.any { currentDestination.isOn(it) }
    val useRail = widthSizeClass != WindowWidthSizeClass.Compact

    val navigateToTab: (TopLevelDestination) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(HomeRoute) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        // Los insets del sistema los gestiona cada pantalla con su propio Scaffold
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showNavigation && !useRail) {
                NavigationBar {
                    TopLevelDestination.entries.forEach { tab ->
                        val selected = currentDestination.isOn(tab)
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToTab(tab) },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, null) },
                            label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.fillMaxSize()) {
            if (showNavigation && useRail) {
                NavigationRail {
                    TopLevelDestination.entries.forEach { tab ->
                        val selected = currentDestination.isOn(tab)
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToTab(tab) },
                            icon = { Icon(if (selected) tab.selectedIcon else tab.unselectedIcon, null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier
                    .weight(1f)
                    .padding(padding)
                    .consumeWindowInsets(padding),
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable<LoginRoute> {
                    LoginScreen(
                        widthSizeClass = widthSizeClass,
                        onLoginSuccess = {
                            navController.navigate(HomeRoute) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        },
                        onGoToRegister = { navController.navigate(RegisterRoute) }
                    )
                }
                composable<RegisterRoute> {
                    RegisterScreen(
                        widthSizeClass = widthSizeClass,
                        onRegistered = {
                            navController.navigate(HomeRoute) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable<HomeRoute> {
                    HomeScreen(
                        onPlantClick = { id -> navController.navigate(DetailRoute(id)) }
                    )
                }
                composable<GardenRoute> {
                    GardenScreen(
                        onPlantClick = { id -> navController.navigate(DetailRoute(id)) },
                        onExplore = { navigateToTab(TopLevelDestination.HOME) }
                    )
                }
                composable<DetailRoute> {
                    DetailScreen(
                        widthSizeClass = widthSizeClass,
                        onBack = { navController.popBackStack() },
                        onMeasureLight = { id -> navController.navigate(LightMeterRoute(id)) }
                    )
                }
                composable<LightMeterRoute> {
                    LightMeterScreen(
                        onBack = { navController.popBackStack() },
                        onPlantClick = { id -> navController.navigate(DetailRoute(id)) }
                    )
                }
                composable<StatsRoute> {
                    StatsScreen(
                        onPlantClick = { id -> navController.navigate(DetailRoute(id)) }
                    )
                }
                composable<ProfileRoute> {
                    ProfileScreen()
                }
            }
        }
    }
}

private fun NavDestination?.isOn(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { tab.matches(it) } == true
