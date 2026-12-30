package com.example.artopia.domain.usecase

import com.example.artopia.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(auctionId: String): Result<Boolean> {
        return favoriteRepository.toggleFavorite(auctionId)
    }
}

class ObserveFavoriteIdsUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    operator fun invoke(): StateFlow<Set<String>> {
        return favoriteRepository.favoriteAuctionIds
    }
}

class LoadFavoritesUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) {
    suspend operator fun invoke(): Result<Set<String>> {
        return favoriteRepository.loadFavorites()
    }
}
