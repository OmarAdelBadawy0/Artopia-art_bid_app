package com.example.artopia.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.artopia.feature.auction.presentation.AuctionDetailScreen
import com.example.artopia.feature.auth.presentation.AuthScreen
import com.example.artopia.feature.home.presentation.HomeScreen
import com.example.artopia.feature.splashscreen.presentation.SplashScreen

@Composable
fun ArtopiaNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Splash.route,
        modifier = modifier
    ) {
        composable(AppDestination.Splash.route) {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(AppDestination.Auth.route) {
                        popUpTo(AppDestination.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppDestination.Auth.route) {
            AuthScreen(
                onNavigateToHome = {
                    navController.navigate(AppDestination.Home.route) {
                        popUpTo(AppDestination.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(AppDestination.Home.route) {
            HomeScreen(
                onNavigateToAuctionDetail = { auctionId ->
                    navController.navigate(AppDestination.AuctionDetail.createRoute(auctionId))
                }
            )
        }

        composable(
            route = AppDestination.AuctionDetail.ROUTE,
            arguments = listOf(
                navArgument("auctionId") { type = NavType.StringType }
            )
        ) {
            AuctionDetailScreen(
                onBackClicked = {
                    navController.popBackStack()
                }
            )
        }
    }
}
