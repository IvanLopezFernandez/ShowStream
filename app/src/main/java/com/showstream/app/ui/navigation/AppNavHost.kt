package com.showstream.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.showstream.app.ui.detail.ShowDetailScreen
import com.showstream.app.ui.list.ShowListScreen
import com.showstream.app.ui.login.LoginScreen
import com.showstream.app.ui.register.RegisterScreen
import com.showstream.app.ui.splash.SplashScreen

/** Rutas de navegación de la app. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login?registered={registered}"
    const val REGISTER = "register"
    const val LIST = "list"
    const val DETAIL = "detail/{showId}"

    fun login(registered: Boolean = false) = "login?registered=$registered"
    fun detail(showId: Int) = "detail/$showId"
}

/**
 * Grafo de navegación.
 * Clave del backstack: cuando cambiamos de "zona" (splash → login → lista, o logout)
 * usamos popUpTo(graph.id) { inclusive = true }, que vacía la pila entera.
 * Así el botón atrás no puede devolver al splash, al login tras entrar,
 * ni a la lista tras cerrar sesión.
 */
@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {

    // Navega a una ruta borrando todo lo anterior de la pila
    fun navigateClearingStack(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {

        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashFinished = { isLoggedIn ->
                    navigateClearingStack(if (isLoggedIn) Routes.LIST else Routes.login())
                }
            )
        }

        composable(
            route = Routes.LOGIN,
            arguments = listOf(navArgument("registered") {
                type = NavType.BoolType
                defaultValue = false
            })
        ) { backStackEntry ->
            LoginScreen(
                showRegisteredMessage = backStackEntry.arguments?.getBoolean("registered") ?: false,
                onLoginSuccess = { navigateClearingStack(Routes.LIST) },
                onRegisterClick = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navigateClearingStack(Routes.login(registered = true)) },
                onBack = { navController.navigateUp() }
            )
        }

        composable(Routes.LIST) {
            ShowListScreen(
                onShowClick = { showId -> navController.navigate(Routes.detail(showId)) },
                onLoggedOut = { navigateClearingStack(Routes.login()) }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("showId") { type = NavType.IntType })
        ) {
            ShowDetailScreen(onBack = { navController.navigateUp() })
        }
    }
}
