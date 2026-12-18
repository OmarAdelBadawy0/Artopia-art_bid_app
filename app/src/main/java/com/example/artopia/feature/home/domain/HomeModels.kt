package com.example.artopia.feature.home.domain

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.artopia.R

enum class HomeTab {
    EXPLORE,
    LIVE_BIDS,
    LIST,
    STUDIO,
    PROFILE
}

@Immutable
data class Category(
    val id: String,
    @param:StringRes val nameRes: Int,
    @param:DrawableRes val imageRes: Int
)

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

val sampleCategories = listOf(
    Category("1", R.string.category_paintings, R.drawable.onboarding_art_1_portrait),
    Category("2", R.string.category_sculptures, R.drawable.onboarding_art_2_sculpture),
    Category("3", R.string.category_digital_art, R.drawable.onboarding_art_3_abstract),
    Category("4", R.string.category_crafts, R.drawable.onboarding_art_2_sculpture),
    Category("5", R.string.category_photography, R.drawable.onboarding_art_1_portrait)
)

val sampleAuctions = listOf(
    AuctionItem(
        id = "golden-tide",
        title = "Golden Tide",
        artist = "Elena Marquez",
        year = "2025",
        medium = "Original 1/1 Oil on Linen",
        currentBid = 700.0,
        estimatedMin = 800.0,
        estimatedMax = 1200.0,
        remainingTime = "50:45",
        isLive = true,
        imageRes = R.drawable.onboarding_art_1_portrait,
        isFavorite = true
    ),
    AuctionItem(
        id = "bold-gaze",
        title = "Bold Gaze",
        artist = "Elena Rostova",
        year = "2024",
        medium = "Oil on Canvas",
        currentBid = 1850.0,
        estimatedMin = 1500.0,
        estimatedMax = 2200.0,
        remainingTime = "2h 15m",
        isLive = true,
        imageRes = R.drawable.onboarding_art_3_abstract,
        isFavorite = true
    ),
    AuctionItem(
        id = "dreamscape-harmony",
        title = "Dreamscape Harmony",
        artist = "Arif Rahiman",
        year = "2025",
        medium = "Stained Glass & Canvas",
        currentBid = 1200.0,
        estimatedMin = 1000.0,
        estimatedMax = 1500.0,
        remainingTime = "5h 32m",
        isLive = true,
        imageRes = R.drawable.onboarding_art_3_abstract,
        isFavorite = true
    ),
    AuctionItem(
        id = "mona-grace",
        title = "Mona Grace",
        artist = "Leetiarde",
        year = "2023",
        medium = "Renaissance Oil Replica",
        currentBid = 950.0,
        estimatedMin = 800.0,
        estimatedMax = 1300.0,
        remainingTime = "8h 10m",
        isLive = false,
        imageRes = R.drawable.onboarding_art_1_portrait,
        isFavorite = false
    )
)

val sampleBidHistory = listOf(
    BidHistory("1", "Carla Wildner", "20s", 690.0),
    BidHistory("2", "Carmen Beltran", "22s", 600.0),
    BidHistory("3", "Jason Anderson", "30s", 560.0),
    BidHistory("4", "Olivia Martinez", "35s", 520.0)
)
