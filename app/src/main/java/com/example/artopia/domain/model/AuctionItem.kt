package com.example.artopia.domain.model

import androidx.compose.runtime.Immutable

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
    val remainingSeconds: Int = 0,
    val endsAt: String? = null,
    val isLiveDbFlag: Boolean = true,
    val isLive: Boolean = true,
    val imageUrl: String? = null,
    val badge: String? = null,
    val dimensions: String = "",
    val shipsFrom: String = "",
    val isFavorite: Boolean = false,
    val categoryId: String? = null
)
