package com.example.artopia.feature.livebids.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

@Immutable
data class LiveAuctionItem(
    val id: String,
    val title: String,
    val artist: String,
    val currentBid: Double,
    val remainingTime: String,
    val remainingSeconds: Int = 0,
    val isLive: Boolean = true,
    @param:DrawableRes val imageRes: Int,
    val isFavorite: Boolean = false
)
