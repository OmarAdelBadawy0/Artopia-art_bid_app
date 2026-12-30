package com.example.artopia.feature.auction.domain.usecase

import com.example.artopia.domain.repository.AuctionRepository
import javax.inject.Inject

class PlaceBidUseCase @Inject constructor(
    private val auctionRepository: AuctionRepository
) {
    suspend operator fun invoke(auctionId: String, amount: Double, userName: String): Result<Unit> {
        return auctionRepository.placeBid(auctionId, amount, userName)
    }
}
