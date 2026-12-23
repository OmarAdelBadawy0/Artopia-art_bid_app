package com.example.artopia.feature.auction.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class BidHistory(
    val id: String,
    val userName: String,
    val timeAgo: String,
    val amount: Double
)
