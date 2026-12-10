package com.illary.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.illary.app.ui.screens.auth.AuthScreen
import com.illary.app.ui.screens.detalle.DetalleScreen
import com.illary.app.ui.screens.historia.HistoriaScreen
import com.illary.app.ui.screens.inicio.InicioScreen
import com.illary.app.ui.screens.itinerario.ItinerarioScreen
import com.illary.app.ui.screens.mapa.MapaScreen
import com.illary.app.ui.screens.negocio.NegocioScreen
import com.illary.app.ui.screens.perfil.PerfilScreen

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val BOTTOM_ITEMS = listOf(
    BottomItem(Routes.INICIO, "Inicio", Icons.Rounded.Explore),
    BottomItem(Routes.MAPA, "Mapa", Icons.Rounded.Map),
    BottomItem(Routes.ITINERARIO, "Itinerario", Icons.Rounded.CalendarMonth),
    BottomItem(Routes.PERFIL, "Perfil", Icons.Rounded.Person),
)

@Composable
fun IllariNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val showBottomBar = BOTTOM_ITEMS.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    BOTTOM_ITEMS.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(Routes.INICIO) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.INICIO,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.INICIO) {
                InicioScreen(onLugarClick = { id -> navController.navigate(Routes.detalle(id)) })
            }
            composable(Routes.MAPA) { MapaScreen() }
            composable(Routes.ITINERARIO) { ItinerarioScreen() }
            composable(Routes.PERFIL) {
                PerfilScreen(onNavigateAuth = { navController.navigate(Routes.AUTH) })
            }
            composable(Routes.AUTH) {
                AuthScreen(onAuthSuccess = { navController.popBackStack() })
            }
            composable(Routes.NEGOCIO) {
                NegocioScreen()
            }
            composable(
                route = Routes.DETALLE,
                arguments = listOf(navArgument("lugarId") { type = NavType.IntType }),
            ) { entry ->
                val lugarId = entry.arguments?.getInt("lugarId") ?: return@composable
                DetalleScreen(
                    lugarId = lugarId,
                    onOpenHistoria = { id -> navController.navigate(Routes.historia(id)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                route = Routes.HISTORIA,
                arguments = listOf(navArgument("lugarId") { type = NavType.IntType }),
            ) { entry ->
                val lugarId = entry.arguments?.getInt("lugarId") ?: return@composable
                HistoriaScreen(lugarId = lugarId, onBack = { navController.popBackStack() })
            }
        }
    }
}
