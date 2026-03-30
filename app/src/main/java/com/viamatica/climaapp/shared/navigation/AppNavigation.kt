package com.viamatica.climaapp.shared.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.viamatica.climaapp.modules.home.screen.HomeScreen
import com.viamatica.climaapp.modules.no_conection.screen.NoConnectionScreen
import com.viamatica.climaapp.modules.splash.screen.SplashScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutes.INITIAL_ROUTE,
        modifier = modifier
    ) {
        composable(AppRoutes.SPLASH) {
            SplashScreen(
                onTimeout = {
                    navController.navigate(AppRoutes.HOME) {
                        popUpTo(AppRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(AppRoutes.HOME) {
            HomeScreen()
        }

        composable(AppRoutes.NOT_FOUND) {
            NoConnectionScreen()
        }
    }
}