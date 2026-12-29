package com.example.artopia.feature.livebids.domain.usecase

import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem
import com.example.artopia.feature.livebids.domain.repository.LiveBidsRepository
import javax.inject.Inject

enum class LiveBidFilter { ALL, ENDING_SOON, MY_BIDS }

class GetLiveBidsUseCase @Inject constructor(
    private val repository: LiveBidsRepository
) {
    suspend operator fun invoke(filter: LiveBidFilter = LiveBidFilter.ALL): Result<List<LiveAuctionItem>> {
        val result = repository.getLiveAuctions()
        return result.map { list ->
            val liveList = list.filter { it.isLive }
            when (filter) {
                LiveBidFilter.ALL -> liveList
                LiveBidFilter.ENDING_SOON -> liveList.sortedBy { it.remainingSeconds }
                LiveBidFilter.MY_BIDS -> liveList.filter { it.isFavorite }
            }
        }
    }
}
