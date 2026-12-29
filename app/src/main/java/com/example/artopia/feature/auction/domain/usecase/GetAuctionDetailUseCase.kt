package com.example.artopia.feature.auction.domain.usecase

import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.repository.AuctionRepository
import com.example.artopia.feature.auction.domain.model.BidHistory
import javax.inject.Inject

data class AuctionDetailData(
    val auction: AuctionItem,
    val bidHistory: List<BidHistory>
)

class GetAuctionDetailUseCase @Inject constructor(
    private val auctionRepository: AuctionRepository
) {
    suspend operator fun invoke(auctionId: String): Result<AuctionDetailData> {
        val auctionResult = auctionRepository.getAuctionDetail(auctionId)
        val historyResult = auctionRepository.getBidHistory(auctionId)

        return if (auctionResult.isSuccess) {
            Result.success(
                AuctionDetailData(
                    auction = auctionResult.getOrThrow(),
                    bidHistory = historyResult.getOrDefault(emptyList())
                )
            )
        } else {
            Result.failure(auctionResult.exceptionOrNull() ?: Exception("Failed to load auction detail"))
        }
    }
}
