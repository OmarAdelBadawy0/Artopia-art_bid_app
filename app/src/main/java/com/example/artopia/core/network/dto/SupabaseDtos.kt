package com.example.artopia.core.network.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String,
    @SerialName("full_name") val fullName: String,
    val email: String,
    val handle: String? = null,
    val bio: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_verified") val isVerified: Boolean = false,
    @SerialName("artworks_count") val artworksCount: Int = 0,
    @SerialName("followers_count") val followersCount: Int = 0,
    @SerialName("bids_count") val bidsCount: Int = 0,
    @SerialName("created_at") val createdAt: String? = null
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
    @SerialName("creation_id") val creationId: String? = null,
    val title: String? = null,
    val artist: String? = null,
    val year: String? = null,
    val medium: String? = null,
    @SerialName("starting_price") val startingPrice: Double = 0.0,
    @SerialName("current_bid") val currentBid: Double = 0.0,
    @SerialName("estimated_min") val estimatedMin: Double = 0.0,
    @SerialName("estimated_max") val estimatedMax: Double = 0.0,
    @SerialName("remaining_seconds") val remainingSeconds: Int = 0,
    @SerialName("ends_at") val endsAt: String? = null,
    @SerialName("is_live") val isLive: Boolean = true,
    @SerialName("image_url") val imageUrl: String? = null,
    val badge: String? = null,
    val dimensions: String? = null,
    @SerialName("ships_from") val shipsFrom: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("creation") val creation: CreationDto? = null
)

@Serializable
data class BidDto(
    val id: String? = null,
    @SerialName("auction_id") val auctionId: String,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("user_name") val userName: String,
    val amount: Double,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class OrderDto(
    val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("auction_id") val auctionId: String? = null,
    val title: String,
    val price: Double = 0.0,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class CreationDto(
    val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    val title: String,
    val description: String? = null,
    val price: Double = 0.0,
    val medium: String? = null,
    val year: String? = null,
    val dimensions: String? = null,
    @SerialName("category_id") val categoryId: String? = null,
    val status: String = "IN_REVIEW",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class FavoriteDto(
    @SerialName("user_id") val userId: String,
    @SerialName("auction_id") val auctionId: String,
    @SerialName("created_at") val createdAt: String? = null
)
