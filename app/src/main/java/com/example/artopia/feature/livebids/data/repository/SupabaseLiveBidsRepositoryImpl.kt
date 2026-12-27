package com.example.artopia.feature.livebids.data.repository

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.FavoriteDto
import com.example.artopia.feature.livebids.data.mapper.toLiveAuctionItem
import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem
import com.example.artopia.feature.livebids.domain.repository.LiveBidsRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseLiveBidsRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : LiveBidsRepository {

    override suspend fun getLiveAuctions(): Result<List<LiveAuctionItem>> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()

            val favoriteIds = if (user != null) {
                runCatching {
                    supabaseClient.postgrest["favorites"]
                        .select {
                            filter { eq("user_id", user.id) }
                        }
                        .decodeList<FavoriteDto>()
                        .map { it.auctionId }
                        .toSet()
                }.getOrDefault(emptySet())
            } else {
                emptySet()
            }

            val dtos = supabaseClient.postgrest["auctions"]
                .select {
                    filter { eq("is_live", true) }
                }
                .decodeList<AuctionDto>()

            dtos.map { dto ->
                dto.toLiveAuctionItem(isFavorite = dto.id in favoriteIds)
            }
        }
    }
}
