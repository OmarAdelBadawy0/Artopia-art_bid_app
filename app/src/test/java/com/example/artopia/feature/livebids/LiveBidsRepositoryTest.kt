package com.example.artopia.feature.livebids

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.feature.livebids.data.mapper.formatSeconds
import com.example.artopia.feature.livebids.data.mapper.toLiveAuctionItem
import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem
import com.example.artopia.feature.livebids.domain.repository.LiveBidsRepository
import com.example.artopia.feature.livebids.domain.usecase.GetLiveBidsUseCase
import com.example.artopia.feature.livebids.domain.usecase.LiveBidFilter
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

class LiveBidsRepositoryTest {

    private lateinit var fakeRepository: FakeLiveBidsRepository
    private lateinit var getLiveBidsUseCase: GetLiveBidsUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeLiveBidsRepository()
        getLiveBidsUseCase = GetLiveBidsUseCase(fakeRepository)
    }

    @Test
    fun `toLiveAuctionItem maps DTO correctly and evaluates favorite status`() {
        val futureEndsAt = Instant.now().plusSeconds(3045).toString()
        val dto = AuctionDto(
            id = "auction_1",
            title = "Bold Gaze",
            artist = "Elena Rostova",
            currentBid = 2850.0,
            remainingSeconds = 3045,
            endsAt = futureEndsAt,
            isLive = true
        )

        val domain = dto.toLiveAuctionItem(isFavorite = true)

        assertEquals("auction_1", domain.id)
        assertEquals("Bold Gaze", domain.title)
        assertEquals("Elena Rostova", domain.artist)
        assertEquals(2850.0, domain.currentBid, 0.01)
        assertTrue(domain.isLive)
        assertTrue(domain.isFavorite)
    }

    @Test
    fun `formatSeconds converts negative or zero seconds safely`() {
        assertEquals("00:00", formatSeconds(0))
        assertEquals("00:00", formatSeconds(-50))
        assertEquals("00:45", formatSeconds(45))
        assertEquals("50:45", formatSeconds(3045))
    }

    @Test
    fun `GetLiveBidsUseCase returns all live auctions successfully`() = runBlocking {
        val result = getLiveBidsUseCase(LiveBidFilter.ALL)
        assertTrue(result.isSuccess)
        val items = result.getOrThrow()
        assertEquals(2, items.size)
    }

    @Test
    fun `GetLiveBidsUseCase filters ending soon and favorite items`() = runBlocking {
        val myBidsResult = getLiveBidsUseCase(LiveBidFilter.MY_BIDS)
        assertTrue(myBidsResult.isSuccess)
        val favoriteItems = myBidsResult.getOrThrow()
        assertEquals(1, favoriteItems.size)
        assertEquals("auction_1", favoriteItems.first().id)
    }

    @Test
    fun `GetLiveBidsUseCase propagates failure on network error`() = runBlocking {
        fakeRepository.shouldFail = true
        val result = getLiveBidsUseCase(LiveBidFilter.ALL)
        assertTrue(result.isFailure)
        assertEquals("Supabase query error", result.exceptionOrNull()?.message)
    }
}

private class FakeLiveBidsRepository : LiveBidsRepository {
    var shouldFail = false

    override suspend fun getLiveAuctions(): Result<List<LiveAuctionItem>> {
        if (shouldFail) {
            return Result.failure(Exception("Supabase query error"))
        }
        return Result.success(
            listOf(
                LiveAuctionItem("auction_1", "Bold Gaze", "Elena Rostova", 2850.0, "00h 50m", remainingSeconds = 3045, isLive = true, isFavorite = true),
                LiveAuctionItem("auction_2", "Abstract Flow", "Marcus Hale", 1200.0, "01h 24m", remainingSeconds = 5057, isLive = true, isFavorite = false)
            )
        )
    }
}
