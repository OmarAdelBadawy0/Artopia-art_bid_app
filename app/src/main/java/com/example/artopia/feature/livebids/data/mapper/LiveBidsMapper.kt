package com.example.artopia.feature.livebids.data.mapper

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.feature.home.data.mapper.computeRemainingSeconds
import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem
import java.util.Locale

fun AuctionDto.toLiveAuctionItem(isFavorite: Boolean = false): LiveAuctionItem {
    val calculatedSeconds = computeRemainingSeconds(endsAt).toInt()
    val effectiveIsLive = isLive && calculatedSeconds > 0
    val resolvedTitle = creation?.title ?: title ?: ""
    val resolvedArtist = artist ?: "Artist"
    val effectiveBid = if (currentBid > 0.0) currentBid else startingPrice

    return LiveAuctionItem(
        id = id,
        title = resolvedTitle,
        artist = resolvedArtist,
        currentBid = effectiveBid,
        remainingTime = formatSeconds(calculatedSeconds),
        remainingSeconds = calculatedSeconds,
        endsAt = endsAt,
        isLive = effectiveIsLive,
        imageUrl = creation?.imageUrl ?: imageUrl,
        isFavorite = isFavorite
    )
}

fun formatSeconds(seconds: Int): String {
    val sec = seconds.coerceAtLeast(0)
    val h = sec / 3600
    val m = (sec % 3600) / 60
    val s = sec % 60
    return if (h > 0) {
        String.format(Locale.getDefault(), "%02dh %02dm", h, m)
    } else {
        String.format(Locale.getDefault(), "%02d:%02d", m, s)
    }
}
