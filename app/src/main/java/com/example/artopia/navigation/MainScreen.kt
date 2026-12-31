package com.example.artopia.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.artopia.feature.home.contract.HomeTab
import com.example.artopia.feature.home.presentation.HomeScreen
import com.example.artopia.feature.home.presentation.components.HomeBottomNavigation
import com.example.artopia.feature.list.presentation.ListScreen
import com.example.artopia.feature.livebids.presentation.LiveBidsScreen
import com.example.artopia.feature.profile.presentation.ProfileScreen
import com.example.artopia.feature.studio.presentation.StudioScreen

sealed class MainTabDestination(val route: String, val tab: HomeTab) {
    data object Explore : MainTabDestination("main/explore", HomeTab.EXPLORE)
    data object LiveBids : MainTabDestination("main/live_bids", HomeTab.LIVE_BIDS)
    data object List : MainTabDestination("main/list", HomeTab.LIST)
    data object Studio : MainTabDestination("main/studio", HomeTab.STUDIO)
    data object Profile : MainTabDestination("main/profile", HomeTab.PROFILE)

    companion object {
        val tabDestinations = listOf(Explore, LiveBids, List, Studio, Profile)
        fun fromRoute(route: String?): MainTabDestination =
            tabDestinations.find { it.route == route } ?: Explore
        fun fromTab(tab: HomeTab): MainTabDestination =
            tabDestinations.find { it.tab == tab } ?: Explore
    }
}

@Composable
fun MainScreen(
    onNavigateToAuctionDetail: (String) -> Unit,
    onNavigateToCreationDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val colorScheme = MaterialTheme.colorScheme
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentDestination = MainTabDestination.fromRoute(currentRoute)

    var reselectTrigger by remember { mutableStateOf<Pair<HomeTab, Long>?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                NavHost(
                    navController = navController,
                    startDestination = MainTabDestination.Explore.route,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(MainTabDestination.Explore.route) {
                        val isReselected = reselectTrigger?.first == HomeTab.EXPLORE
                        HomeScreen(
                            onNavigateToAuctionDetail = onNavigateToAuctionDetail,
                            isTabReselected = isReselected
                        )
                    }
                    composable(MainTabDestination.LiveBids.route) {
                        val isReselected = reselectTrigger?.first == HomeTab.LIVE_BIDS
                        LiveBidsScreen(
                            onNavigateToAuctionDetail = onNavigateToAuctionDetail,
                            isTabReselected = isReselected
                        )
                    }
                    composable(MainTabDestination.List.route) {
                        val isReselected = reselectTrigger?.first == HomeTab.LIST
                        ListScreen(
                            onNavigateToAuctionDetail = onNavigateToAuctionDetail,
                            isTabReselected = isReselected
                        )
                    }
                    composable(MainTabDestination.Studio.route) {
                        val isReselected = reselectTrigger?.first == HomeTab.STUDIO
                        StudioScreen(
                            onNavigateToCreationDetail = onNavigateToCreationDetail,
                            isTabReselected = isReselected
                        )
                    }
                    composable(MainTabDestination.Profile.route) {
                        val isReselected = reselectTrigger?.first == HomeTab.PROFILE
                        ProfileScreen(
                            isTabReselected = isReselected
                        )
                    }
                }
            }

            HomeBottomNavigation(
                selectedTab = currentDestination.tab,
                onTabSelected = { targetTab ->
                    val targetDestination = MainTabDestination.fromTab(targetTab)
                    if (currentDestination.tab == targetTab) {
                        // Tapped active bottom nav item -> trigger refresh on active screen
                        reselectTrigger = Pair(targetTab, System.currentTimeMillis())
                    } else {
                        navController.navigate(targetDestination.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier.navigationBarsPadding()
            )
        }
    }
}
