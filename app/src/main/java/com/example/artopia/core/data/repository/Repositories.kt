package com.example.artopia.core.data.repository

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.BidDto
import com.example.artopia.core.network.dto.CategoryDto
import com.example.artopia.core.network.dto.ProfileDto
import com.example.artopia.feature.home.domain.AuctionItem
import com.example.artopia.feature.home.domain.BidHistory
import com.example.artopia.feature.home.domain.Category
import com.example.artopia.feature.home.domain.sampleAuctions
import com.example.artopia.feature.home.domain.sampleBidHistory
import com.example.artopia.feature.home.domain.sampleCategories
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

interface AuthRepository {
    suspend fun signUp(email: String, password: String, fullName: String): Result<Unit>
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun signOut()
}

class SupabaseAuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override suspend fun signUp(email: String, password: String, fullName: String): Result<Unit> {
        return runCatching {
            supabaseClient.auth.signUpWith(Email) {
                this.email = email
                this.password = password
            }

            val user = supabaseClient.auth.currentUserOrNull()
            if (user != null) {
                supabaseClient.postgrest["profiles"].insert(
                    ProfileDto(
                        id = user.id,
                        fullName = fullName,
                        email = email
                    )
                )
            }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<Unit> {
        return runCatching {
            supabaseClient.auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        }
    }

    override suspend fun signOut() {
        runCatching {
            supabaseClient.auth.signOut()
        }
    }
}

interface AuctionRepository {
    suspend fun getCategories(): Result<List<Category>>
    suspend fun getTrendingAuctions(): Result<List<AuctionItem>>
    suspend fun getAuctionDetail(auctionId: String): Result<AuctionItem>
    suspend fun getBidHistory(auctionId: String): Result<List<BidHistory>>
    suspend fun placeBid(auctionId: String, amount: Double, userName: String): Result<Unit>
}

class SupabaseAuctionRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuctionRepository {

    override suspend fun getCategories(): Result<List<Category>> {
        return Result.success(
            runCatching {
                val dtos = supabaseClient.postgrest["categories"]
                    .select()
                    .decodeList<CategoryDto>()

                if (dtos.isEmpty()) {
                    sampleCategories
                } else {
                    dtos.map { dto ->
                        Category(
                            id = dto.id,
                            nameRes = sampleCategories.find { it.id == dto.id }?.nameRes ?: sampleCategories.first().nameRes,
                            imageRes = sampleCategories.find { it.id == dto.id }?.imageRes ?: sampleCategories.first().imageRes
                        )
                    }
                }
            }.getOrDefault(sampleCategories)
        )
    }

    override suspend fun getTrendingAuctions(): Result<List<AuctionItem>> {
        return Result.success(
            runCatching {
                val dtos = supabaseClient.postgrest["auctions"]
                    .select()
                    .decodeList<AuctionDto>()

                if (dtos.isEmpty()) {
                    sampleAuctions
                } else {
                    dtos.map { dto ->
                        AuctionItem(
                            id = dto.id,
                            title = dto.title,
                            artist = dto.artist,
                            year = dto.year ?: "2025",
                            medium = dto.medium ?: "Original 1/1 Oil on Linen",
                            currentBid = dto.currentBid,
                            estimatedMin = dto.estimatedMin,
                            estimatedMax = dto.estimatedMax,
                            remainingTime = formatSeconds(dto.remainingSeconds),
                            isLive = dto.isLive,
                            imageRes = sampleAuctions.find { it.id == dto.id }?.imageRes ?: sampleAuctions.first().imageRes,
                            badge = dto.badge,
                            dimensions = dto.dimensions,
                            shipsFrom = dto.shipsFrom
                        )
                    }
                }
            }.getOrDefault(sampleAuctions)
        )
    }

    override suspend fun getAuctionDetail(auctionId: String): Result<AuctionItem> {
        return Result.success(
            runCatching {
                val dto = supabaseClient.postgrest["auctions"]
                    .select {
                        filter { eq("id", auctionId) }
                    }
                    .decodeSingle<AuctionDto>()

                AuctionItem(
                    id = dto.id,
                    title = dto.title,
                    artist = dto.artist,
                    year = dto.year ?: "2025",
                    medium = dto.medium ?: "Original 1/1 Oil on Linen",
                    currentBid = dto.currentBid,
                    estimatedMin = dto.estimatedMin,
                    estimatedMax = dto.estimatedMax,
                    remainingTime = formatSeconds(dto.remainingSeconds),
                    isLive = dto.isLive,
                    imageRes = sampleAuctions.find { it.id == dto.id }?.imageRes ?: sampleAuctions.first().imageRes,
                    badge = dto.badge,
                    dimensions = dto.dimensions,
                    shipsFrom = dto.shipsFrom
                )
            }.getOrDefault(sampleAuctions.find { it.id == auctionId } ?: sampleAuctions.first())
        )
    }

    override suspend fun getBidHistory(auctionId: String): Result<List<BidHistory>> {
        return Result.success(
            runCatching {
                val dtos = supabaseClient.postgrest["bids"]
                    .select {
                        filter { eq("auction_id", auctionId) }
                    }
                    .decodeList<BidDto>()

                if (dtos.isEmpty()) {
                    sampleBidHistory
                } else {
                    dtos.mapIndexed { idx, dto ->
                        BidHistory(
                            id = dto.id ?: idx.toString(),
                            userName = dto.userName,
                            timeAgo = "1s",
                            amount = dto.amount
                        )
                    }
                }
            }.getOrDefault(sampleBidHistory)
        )
    }

    override suspend fun placeBid(auctionId: String, amount: Double, userName: String): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()

            supabaseClient.postgrest["bids"].insert(
                BidDto(
                    auctionId = auctionId,
                    userId = user?.id,
                    userName = userName,
                    amount = amount
                )
            )

            supabaseClient.postgrest["auctions"].update(
                mapOf("current_bid" to amount)
            ) {
                filter { eq("id", auctionId) }
            }
        }
    }

    private fun formatSeconds(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return if (h > 0) "${h}h ${m}m" else "${m}:${s}"
    }
}
