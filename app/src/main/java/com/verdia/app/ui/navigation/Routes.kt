package com.verdia.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Yard
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Yard
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import kotlinx.serialization.Serializable

/*
 * Destinos de Navigation Compose con rutas type-safe (kotlinx.serialization).
 * Los parámetros viajan como propiedades de la data class y se recuperan
 * en el ViewModel con SavedStateHandle.toRoute<T>().
 */

@Serializable object LoginRoute
@Serializable object RegisterRoute
@Serializable object HomeRoute
@Serializable object GardenRoute
@Serializable object StatsRoute
@Serializable object ProfileRoute

/** Detalle de una planta: recibe su id. */
@Serializable data class DetailRoute(val plantId: Long)

/** Luxómetro: opcionalmente recibe una planta para comparar (-1 = ninguna). */
@Serializable data class LightMeterRoute(val plantId: Long = NO_PLANT) {
    companion object { const val NO_PLANT = -1L }
}

/** Destinos de primer nivel que aparecen en la barra / rail de navegación. */
enum class TopLevelDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val route: Any,
    val matches: (NavDestination) -> Boolean
) {
    HOME("Inicio", Icons.Filled.Home, Icons.Outlined.Home, HomeRoute, { it.hasRoute<HomeRoute>() }),
    GARDEN("Mi jardín", Icons.Filled.Yard, Icons.Outlined.Yard, GardenRoute, { it.hasRoute<GardenRoute>() }),
    LIGHT("Luz", Icons.Filled.LightMode, Icons.Outlined.LightMode, LightMeterRoute(), { it.hasRoute<LightMeterRoute>() }),
    STATS("Estadísticas", Icons.Filled.BarChart, Icons.Outlined.BarChart, StatsRoute, { it.hasRoute<StatsRoute>() }),
    PROFILE("Perfil", Icons.Filled.Person, Icons.Outlined.Person, ProfileRoute, { it.hasRoute<ProfileRoute>() })
}
