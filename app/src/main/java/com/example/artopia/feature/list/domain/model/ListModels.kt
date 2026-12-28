package com.example.artopia.feature.list.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class PaidArtwork(
    val id: String,
    val title: String,
    val price: String,
    val imageUrl: String? = null
)

@Immutable
data class WishlistItem(
    val id: String,
    val title: String,
    val currentBid: Double,
    val isLive: Boolean = true,
    val endsAt: String? = null,
    val imageUrl: String? = null,
    val isFavorite: Boolean = true
)
