package com.example.artopia.feature.home.data.repository

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.BidDto
import com.example.artopia.core.network.dto.CategoryDto
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.model.Category
import com.example.artopia.domain.repository.AuctionRepository
import com.example.artopia.feature.auction.domain.model.BidHistory
import com.example.artopia.feature.home.data.mapper.toAuctionItem
import com.example.artopia.feature.home.data.mapper.toBidHistory
import com.example.artopia.feature.home.data.mapper.toCategory
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class SupabaseAuctionRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuctionRepository {

    override suspend fun getCategories(): Result<List<Category>> {
        return runCatching {
            val dtos = supabaseClient.postgrest["categories"]
                .select {
                    order("display_order", Order.ASCENDING)
                }
                .decodeList<CategoryDto>()

            dtos.map { it.toCategory() }
        }
    }

    override suspend fun getTrendingAuctions(): Result<List<AuctionItem>> {
        return runCatching {
            val dtos = supabaseClient.postgrest["auctions"]
                .select {
                    filter { eq("is_live", true) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<AuctionDto>()

            dtos.map { it.toAuctionItem() }
        }
    }

    override suspend fun getAuctionDetail(auctionId: String): Result<AuctionItem> {
        return runCatching {
            val dto = supabaseClient.postgrest["auctions"]
                .select {
                    filter { eq("id", auctionId) }
                }
                .decodeSingleOrNull<AuctionDto>()
                ?: throw NoSuchElementException("Auction with id $auctionId not found")

            dto.toAuctionItem()
        }
    }

    override suspend fun getBidHistory(auctionId: String): Result<List<BidHistory>> {
        return runCatching {
            val dtos = supabaseClient.postgrest["bids"]
                .select {
                    filter { eq("auction_id", auctionId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<BidDto>()

            dtos.map { it.toBidHistory() }
        }
    }

    override suspend fun placeBid(auctionId: String, amount: Double, userName: String): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to place a bid")

            supabaseClient.postgrest.rpc(
                function = "place_bid",
                parameters = buildJsonObject {
                    put("p_auction_id", auctionId)
                    put("p_amount", amount)
                }
            )
            Unit
        }
    }

    override suspend fun buyNow(auctionId: String): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to purchase artwork")

            supabaseClient.postgrest.rpc(
                function = "buy_now",
                parameters = buildJsonObject {
                    put("p_auction_id", auctionId)
                }
            )
            Unit
        }
    }
}
