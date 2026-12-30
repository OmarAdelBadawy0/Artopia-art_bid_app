package com.example.artopia.feature.home

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.BidDto
import com.example.artopia.core.network.dto.CategoryDto
import com.example.artopia.feature.home.data.mapper.computeRemainingSeconds
import com.example.artopia.feature.home.data.mapper.formatSeconds
import com.example.artopia.feature.home.data.mapper.toAuctionItem
import com.example.artopia.feature.home.data.mapper.toBidHistory
import com.example.artopia.feature.home.data.mapper.toCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class AuctionRepositoryTest {

    @Test
    fun `CategoryDto toCategory maps properties correctly`() {
        val dto = CategoryDto(id = "paintings", name = "Paintings", displayOrder = 1)
        val domain = dto.toCategory()

        assertEquals("paintings", domain.id)
    }

    @Test
    fun `AuctionDto toAuctionItem maps categoryId directly without hardcoded lookup`() {
        val dto = AuctionDto(
            id = "auction_99",
            title = "Digital Masterpiece",
            artist = "Marcus Hale",
            currentBid = 1500.0,
            categoryId = "digital_art"
        )

        val domain = dto.toAuctionItem(isFavorite = true)

        assertEquals("auction_99", domain.id)
        assertEquals("Digital Masterpiece", domain.title)
        assertEquals("digital_art", domain.categoryId)
        assertTrue(domain.isFavorite)
    }

    @Test
    fun `AuctionDto toAuctionItem evaluates isLive false when endsAt is in the past`() {
        val pastEndsAt = Instant.now().minusSeconds(3600).toString()
        val dto = AuctionDto(
            id = "auction_past",
            title = "Expired Piece",
            artist = "Artist",
            endsAt = pastEndsAt,
            isLive = true
        )

        val domain = dto.toAuctionItem()

        assertFalse(domain.isLive)
        assertEquals(0, domain.remainingSeconds)
    }

    @Test
    fun `AuctionDto toAuctionItem preserves null categoryId when missing in database`() {
        val dto = AuctionDto(
            id = "auction_100",
            title = "Unknown Piece",
            artist = "Unknown Artist",
            categoryId = null
        )

        val domain = dto.toAuctionItem()

        assertNull(domain.categoryId)
    }

    @Test
    fun `computeRemainingSeconds calculates duration from valid future timestamp`() {
        val futureInstant = Instant.now().plusSeconds(3600).toString()
        val remainingSec = computeRemainingSeconds(futureInstant)

        assertTrue(remainingSec in 3590L..3610L)
    }

    @Test
    fun `computeRemainingSeconds returns zero for expired timestamp`() {
        val pastInstant = Instant.now().minusSeconds(100).toString()
        val remainingSec = computeRemainingSeconds(pastInstant)

        assertEquals(0L, remainingSec)
    }

    @Test
    fun `BidDto toBidHistory maps timestamp to timeAgo dynamically`() {
        val pastInstant = Instant.now().minusSeconds(120).toString()
        val dto = BidDto(
            id = "bid_1",
            auctionId = "auction_1",
            userName = "Carla Wildner",
            amount = 690.0,
            createdAt = pastInstant
        )

        val domain = dto.toBidHistory()

        assertEquals("bid_1", domain.id)
        assertEquals("Carla Wildner", domain.userName)
        assertEquals(690.0, domain.amount, 0.01)
        assertEquals("2m ago", domain.timeAgo)
    }

    @Test
    fun `formatSeconds formats countdown correctly`() {
        assertEquals("00:00", formatSeconds(0))
        assertEquals("00:30", formatSeconds(30))
        assertEquals("50:45", formatSeconds(3045))
    }
}
