package com.example.artopia.feature.list.data.mapper

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.OrderDto
import com.example.artopia.feature.home.data.mapper.computeRemainingSeconds
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import java.util.Locale

fun OrderDto.toPaidArtwork(fallbackIndex: Int = 0): PaidArtwork {
    val formattedPrice = String.format(Locale.getDefault(), "$%,.0f", price)

    return PaidArtwork(
        id = id ?: fallbackIndex.toString(),
        title = title,
        price = formattedPrice,
        imageUrl = imageUrl
    )
}

fun AuctionDto.toWishlistItem(isFavorite: Boolean = true): WishlistItem {
    val calculatedSeconds = computeRemainingSeconds(endsAt).toInt()
    val effectiveIsLive = isLive && calculatedSeconds > 0
    val resolvedTitle = creation?.title ?: title ?: ""

    return WishlistItem(
        id = id,
        title = resolvedTitle,
        currentBid = currentBid,
        isLive = effectiveIsLive,
        endsAt = endsAt,
        imageUrl = creation?.imageUrl ?: imageUrl,
        isFavorite = isFavorite
    )
}
