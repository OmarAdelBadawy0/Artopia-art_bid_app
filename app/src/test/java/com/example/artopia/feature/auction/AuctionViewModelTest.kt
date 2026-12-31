package com.example.artopia.feature.auction

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.BidDto
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.repository.AuctionRepository
import com.example.artopia.feature.auction.domain.model.BidHistory
import com.example.artopia.feature.auction.domain.usecase.BuyNowUseCase
import com.example.artopia.feature.auction.domain.usecase.CalculateBidProgressUseCase
import com.example.artopia.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.example.artopia.feature.auction.domain.usecase.PlaceBidUseCase
import com.example.artopia.feature.home.data.mapper.toAuctionItem
import com.example.artopia.feature.home.data.mapper.toBidHistory
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AuctionViewModelTest {

    private lateinit var fakeRepository: FakeAuctionDetailRepository
    private lateinit var getAuctionDetailUseCase: GetAuctionDetailUseCase
    private lateinit var placeBidUseCase: PlaceBidUseCase
    private lateinit var buyNowUseCase: BuyNowUseCase
    private lateinit var calculateBidProgressUseCase: CalculateBidProgressUseCase

    @Before
    fun setUp() {
        fakeRepository = FakeAuctionDetailRepository()
        getAuctionDetailUseCase = GetAuctionDetailUseCase(fakeRepository)
        placeBidUseCase = PlaceBidUseCase(fakeRepository)
        buyNowUseCase = BuyNowUseCase(fakeRepository)
        calculateBidProgressUseCase = CalculateBidProgressUseCase()
    }

    @Test
    fun `AuctionDto toAuctionItem maps properties directly without hardcoded lookup`() {
        val dto = AuctionDto(
            id = "golden-tide",
            title = "Golden Tide",
            artist = "Elena Marquez",
            currentBid = 700.0,
            estimatedMin = 800.0,
            estimatedMax = 1200.0,
            categoryId = "paintings"
        )

        val item = dto.toAuctionItem(isFavorite = true)

        assertEquals("golden-tide", item.id)
        assertEquals("Golden Tide", item.title)
        assertEquals("paintings", item.categoryId)
        assertTrue(item.isFavorite)
    }

    @Test
    fun `BidDto toBidHistory maps UUID and amount correctly`() {
        val dto = BidDto(
            id = "bid_uuid_123",
            auctionId = "golden-tide",
            userName = "Carla Wildner",
            amount = 750.0,
            createdAt = "2025-01-01T12:00:00Z"
        )

        val domain = dto.toBidHistory()

        assertEquals("bid_uuid_123", domain.id)
        assertEquals("Carla Wildner", domain.userName)
        assertEquals(750.0, domain.amount, 0.01)
    }

    @Test
    fun `GetAuctionDetailUseCase loads auction detail successfully`() = runBlocking {
        val result = getAuctionDetailUseCase("golden-tide")
        assertTrue(result.isSuccess)
        val data = result.getOrThrow()
        assertEquals("Golden Tide", data.auction.title)
        assertEquals(1, data.bidHistory.size)
    }

    @Test
    fun `PlaceBidUseCase places bid successfully`() = runBlocking {
        val result = placeBidUseCase("golden-tide", 800.0, "User")
        assertTrue(result.isSuccess)
    }

    @Test
    fun `BuyNowUseCase purchases artwork via Buy Now successfully`() = runBlocking {
        val result = buyNowUseCase("golden-tide")
        assertTrue(result.isSuccess)
    }
}

private class FakeAuctionDetailRepository : AuctionRepository {
    var shouldFail = false

    override suspend fun getCategories(): Result<List<com.example.artopia.domain.model.Category>> {
        return Result.success(emptyList())
    }

    override suspend fun getTrendingAuctions(): Result<List<AuctionItem>> {
        return Result.success(emptyList())
    }

    override suspend fun getAuctionDetail(auctionId: String): Result<AuctionItem> {
        if (shouldFail) {
            return Result.failure(NoSuchElementException("Auction not found"))
        }
        return Result.success(
            AuctionItem(
                id = auctionId,
                title = "Golden Tide",
                artist = "Elena Marquez",
                year = "2025",
                medium = "Oil on Linen",
                currentBid = 700.0,
                estimatedMin = 800.0,
                estimatedMax = 1200.0,
                remainingTime = "50:45",
                remainingSeconds = 3045,
                isLive = true,
                categoryId = "paintings"
            )
        )
    }

    override suspend fun getBidHistory(auctionId: String): Result<List<BidHistory>> {
        return Result.success(
            listOf(
                BidHistory("bid_1", "Carla Wildner", "20s ago", 690.0)
            )
        )
    }

    override suspend fun placeBid(auctionId: String, amount: Double, userName: String): Result<Unit> {
        return Result.success(Unit)
    }

    override suspend fun buyNow(auctionId: String): Result<Unit> {
        return Result.success(Unit)
    }
}
