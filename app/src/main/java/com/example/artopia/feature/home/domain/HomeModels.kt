package com.example.artopia.feature.home.domain

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.artopia.R

@Immutable
data class AuctionItem(
    val id: String,
    val title: String,
    val artist: String,
    val year: String,
    val medium: String,
    val currentBid: Double,
    val estimatedMin: Double,
    val estimatedMax: Double,
    val remainingTime: String,
    val isLive: Boolean = true,
    @param:DrawableRes val imageRes: Int,
    val badge: String? = null,
    val dimensions: String = "120 × 90 cm",
    val shipsFrom: String = "Madrid",
    val isFavorite: Boolean = false
)

@Immutable
data class BidHistory(
    val id: String,
    val userName: String,
    val timeAgo: String,
    val amount: Double
)

@Immutable
data class PaidArtwork(
    val id: String,
    val title: String,
    val price: String,
    @param:DrawableRes val imageRes: Int
)

enum class CreationStatus {
    PUBLISHED,
    SOLD,
    IN_REVIEW,
    DRAFT
}

@Immutable
data class CreationItem(
    val id: String,
    val title: String,
    val price: String,
    val status: CreationStatus,
    @param:DrawableRes val imageRes: Int
)