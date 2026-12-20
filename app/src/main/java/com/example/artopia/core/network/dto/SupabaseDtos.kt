package com.example.artopia.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val email: String,
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class CategoryDto(
    val id: String,
    val name: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("display_order") val displayOrder: Int = 0
)

@Serializable
data class AuctionDto(
    val id: String,
    val title: String,
    val artist: String,
    val year: String? = null,
    val medium: String? = null,
    @SerialName("current_bid") val currentBid: Double = 0.0,
    @SerialName("estimated_min") val estimatedMin: Double = 0.0,
    @SerialName("estimated_max") val estimatedMax: Double = 0.0,
    @SerialName("remaining_seconds") val remainingSeconds: Int = 3045,
    @SerialName("is_live") val isLive: Boolean = true,
    @SerialName("image_url") val imageUrl: String? = null,
    val badge: String? = null,
    val dimensions: String = "120 × 90 cm",
    @SerialName("ships_from") val shipsFrom: String = "Madrid",
    @SerialName("category_id") val categoryId: String? = null
)

@Serializable
data class BidDto(
    val id: String? = null,
    @SerialName("auction_id") val auctionId: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("user_name") val userName: String,
    val amount: Double
)
