package com.example.artopia.feature.auction.domain.usecase

import javax.inject.Inject

class CalculateBidProgressUseCase @Inject constructor() {
    operator fun invoke(currentBid: Double, minBid: Double, maxBid: Double): Float {
        val minPrice = minBid.toFloat()
        val maxPrice = maxBid.toFloat()
        val currentPrice = currentBid.toFloat()
        val range = (maxPrice - minPrice).coerceAtLeast(1f)
        return ((currentPrice - minPrice) / range).coerceIn(0f, 1f)
    }
}
