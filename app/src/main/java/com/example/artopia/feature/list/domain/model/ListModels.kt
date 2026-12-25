package com.example.artopia.feature.list.domain.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable

@Immutable
data class PaidArtwork(
    val id: String,
    val title: String,
    val price: String,
    @param:DrawableRes val imageRes: Int
)

@Immutable
data class WishlistItem(
    val id: String,
    val title: String,
    val currentBid: Double,
    val isLive: Boolean = true,
    @param:DrawableRes val imageRes: Int,
    val isFavorite: Boolean = true
)
