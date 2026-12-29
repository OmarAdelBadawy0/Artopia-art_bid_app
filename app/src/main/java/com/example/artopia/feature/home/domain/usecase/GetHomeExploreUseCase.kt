package com.example.artopia.feature.home.domain.usecase

import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.repository.AuctionRepository
import com.example.artopia.domain.model.Category
import javax.inject.Inject

data class HomeExploreData(
    val categories: List<Category>,
    val trendingAuctions: List<AuctionItem>
)

class GetHomeExploreUseCase @Inject constructor(
    private val auctionRepository: AuctionRepository
) {
    suspend operator fun invoke(): Result<HomeExploreData> {
        val categoriesResult = auctionRepository.getCategories()
        val auctionsResult = auctionRepository.getTrendingAuctions()

        return Result.success(
            HomeExploreData(
                categories = categoriesResult.getOrDefault(emptyList()),
                trendingAuctions = auctionsResult.getOrDefault(emptyList())
            )
        )
    }
}
