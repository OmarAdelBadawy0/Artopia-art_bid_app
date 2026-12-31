package com.example.artopia.navigation

sealed class AppDestination(val route: String) {
    data object Splash : AppDestination("splash")
    data object Auth : AppDestination("auth")
    data object Main : AppDestination("main")
    data class AuctionDetail(val auctionId: String = "golden-tide") : AppDestination("auction/{auctionId}") {
        companion object {
            const val ROUTE = "auction/{auctionId}"
            fun createRoute(auctionId: String) = "auction/$auctionId"
        }
    }
    data class CreationDetail(val creationId: String = "") : AppDestination("creation/{creationId}") {
        companion object {
            const val ROUTE = "creation/{creationId}"
            fun createRoute(creationId: String) = "creation/$creationId"
        }
    }
}
