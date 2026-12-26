package com.example.artopia.feature.list.data.mapper

import com.example.artopia.R
import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.OrderDto
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import java.util.Locale

fun OrderDto.toPaidArtwork(fallbackIndex: Int = 0): PaidArtwork {
    val formattedPrice = String.format(Locale.getDefault(), "$%,.0f", price)

    return PaidArtwork(
        id = id ?: fallbackIndex.toString(),
        title = title,
        price = formattedPrice,
        imageRes = R.drawable.onboarding_art_1_portrait
    )
}

fun AuctionDto.toWishlistItem(isFavorite: Boolean = true): WishlistItem {
    return WishlistItem(
        id = id,
        title = title,
        currentBid = currentBid,
        isLive = isLive,
        imageRes = R.drawable.onboarding_art_3_abstract,
        isFavorite = isFavorite
    )
}
