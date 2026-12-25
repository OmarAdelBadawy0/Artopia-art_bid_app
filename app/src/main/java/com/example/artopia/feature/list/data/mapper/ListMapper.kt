package com.example.artopia.feature.list.data.mapper

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.OrderDto
import com.example.artopia.data.repository.domainSampleAuctions
import com.example.artopia.data.repository.domainSamplePaidArtworks
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import java.util.Locale

fun OrderDto.toPaidArtwork(fallbackIndex: Int = 0): PaidArtwork {
    val fallbackImage = domainSamplePaidArtworks.getOrNull(fallbackIndex)?.imageRes
        ?: domainSamplePaidArtworks.firstOrNull()?.imageRes
        ?: com.example.artopia.R.drawable.onboarding_art_1_portrait

    val formattedPrice = String.format(Locale.getDefault(), "$%,.0f", price)

    return PaidArtwork(
        id = id ?: fallbackIndex.toString(),
        title = title,
        price = formattedPrice,
        imageRes = fallbackImage
    )
}

fun AuctionDto.toWishlistItem(isFavorite: Boolean = true): WishlistItem {
    val fallbackImage = domainSampleAuctions.find { it.id == id }?.imageRes
        ?: domainSampleAuctions.firstOrNull()?.imageRes
        ?: com.example.artopia.R.drawable.onboarding_art_1_portrait

    return WishlistItem(
        id = id,
        title = title,
        currentBid = currentBid,
        isLive = isLive,
        imageRes = fallbackImage,
        isFavorite = isFavorite
    )
}
