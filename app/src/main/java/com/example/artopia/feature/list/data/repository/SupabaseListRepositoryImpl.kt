package com.example.artopia.feature.list.data.repository

import com.example.artopia.core.network.dto.AuctionDto
import com.example.artopia.core.network.dto.FavoriteDto
import com.example.artopia.core.network.dto.OrderDto
import com.example.artopia.feature.list.data.mapper.toPaidArtwork
import com.example.artopia.feature.list.data.mapper.toWishlistItem
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import com.example.artopia.feature.list.domain.repository.ListRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import javax.inject.Inject

class SupabaseListRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : ListRepository {

    override suspend fun getPaidArtworks(): Result<List<PaidArtwork>> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to view orders")

            val dtos = supabaseClient.postgrest["orders"]
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeList<OrderDto>()

            dtos.mapIndexed { idx, dto ->
                dto.toPaidArtwork(fallbackIndex = idx)
            }
        }
    }

    override suspend fun getWishlistItems(): Result<List<WishlistItem>> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to view wishlist")

            val favoriteDtos = supabaseClient.postgrest["favorites"]
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeList<FavoriteDto>()

            val favoriteIds = favoriteDtos.map { it.auctionId }
            if (favoriteIds.isEmpty()) return@runCatching emptyList()

            val dtos = supabaseClient.postgrest["auctions"]
                .select {
                    filter { isIn("id", favoriteIds) }
                }
                .decodeList<AuctionDto>()

            dtos.map { dto ->
                dto.toWishlistItem(isFavorite = true)
            }
        }
    }
}
