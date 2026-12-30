package com.example.artopia.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface FavoriteRepository {
    val favoriteAuctionIds: StateFlow<Set<String>>
    suspend fun loadFavorites(): Result<Set<String>>
    suspend fun toggleFavorite(auctionId: String): Result<Boolean>
}
