package com.example.artopia.feature.livebids.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class LiveAuctionItem(
    val id: String,
    val title: String,
    val artist: String,
    val currentBid: Double,
    val remainingTime: String,
    val remainingSeconds: Int = 0,
    val endsAt: String? = null,
    val isLive: Boolean = true,
    val imageUrl: String? = null,
    val isFavorite: Boolean = false
)
