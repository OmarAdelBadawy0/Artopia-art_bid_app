package com.example.artopia.feature.livebids.domain.repository

import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem

interface LiveBidsRepository {
    suspend fun getLiveAuctions(): Result<List<LiveAuctionItem>>
}
