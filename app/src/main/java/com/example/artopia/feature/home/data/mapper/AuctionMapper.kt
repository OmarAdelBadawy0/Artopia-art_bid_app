package com.example.artopia.feature.home.data.mapper

import com.example.artopia.R
import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.BidDto
import com.example.artopia.core.network.dto.CategoryDto
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.model.Category
import com.example.artopia.feature.auction.domain.model.BidHistory
import java.time.Duration
import java.time.Instant
import java.util.Locale

fun CategoryDto.toCategory(): Category {
    return Category(
        id = id,
        nameRes = getCategoryNameResource(id),
        imageUrl = imageUrl
    )
}

fun AuctionDto.toAuctionItem(isFavorite: Boolean = false): AuctionItem {
    val calculatedSeconds = computeRemainingSeconds(endsAt).toInt()
    val effectiveIsLive = isLive && calculatedSeconds > 0

    val resolvedTitle = creation?.title ?: title ?: ""
    val resolvedArtist = artist ?: "Artist"
    val resolvedYear = creation?.year ?: year ?: ""
    val resolvedMedium = creation?.medium ?: medium ?: ""
    val resolvedImageUrl = creation?.imageUrl ?: imageUrl
    val resolvedDimensions = creation?.dimensions ?: dimensions ?: ""
    val resolvedCategoryId = creation?.categoryId ?: categoryId

    val effectiveBid = if (currentBid > 0.0) currentBid else startingPrice

    return AuctionItem(
        id = id,
        title = resolvedTitle,
        artist = resolvedArtist,
        year = resolvedYear,
        medium = resolvedMedium,
        currentBid = effectiveBid,
        estimatedMin = estimatedMin,
        estimatedMax = estimatedMax,
        remainingTime = formatSeconds(calculatedSeconds),
        remainingSeconds = calculatedSeconds,
        endsAt = endsAt,
        isLiveDbFlag = isLive,
        isLive = effectiveIsLive,
        imageUrl = resolvedImageUrl,
        badge = badge,
        dimensions = resolvedDimensions,
        shipsFrom = shipsFrom ?: "",
        isFavorite = isFavorite,
        categoryId = resolvedCategoryId
    )
}

fun BidDto.toBidHistory(): BidHistory {
    return BidHistory(
        id = id ?: System.currentTimeMillis().toString(),
        userName = userName,
        timeAgo = calculateTimeAgo(createdAt),
        amount = amount
    )
}

fun computeRemainingSeconds(endsAtStr: String?): Long {
    if (endsAtStr.isNullOrBlank()) return 0L
    return try {
        val targetInstant = Instant.parse(endsAtStr)
        val currentInstant = Instant.now()
        val diffSec = Duration.between(currentInstant, targetInstant).seconds
        diffSec.coerceAtLeast(0L)
    } catch (_: Exception) {
        0L
    }
}

fun calculateTimeAgo(createdAt: String?): String {
    if (createdAt.isNullOrBlank()) return "just now"
    return try {
        val createdInstant = Instant.parse(createdAt)
        val diffSec = Duration.between(createdInstant, Instant.now()).seconds.coerceAtLeast(0)
        when {
            diffSec < 60 -> "${diffSec}s ago"
            diffSec < 3600 -> "${diffSec / 60}m ago"
            else -> "${diffSec / 3600}h ago"
        }
    } catch (_: Exception) {
        "just now"
    }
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

private fun getCategoryNameResource(id: String): Int {
    return when (id.lowercase()) {
        "paintings" -> R.string.category_paintings
        "sculptures" -> R.string.category_sculptures
        "digital_art" -> R.string.category_digital_art
        "crafts" -> R.string.category_crafts
        "photography" -> R.string.category_photography
        else -> R.string.category_paintings
    }
}
