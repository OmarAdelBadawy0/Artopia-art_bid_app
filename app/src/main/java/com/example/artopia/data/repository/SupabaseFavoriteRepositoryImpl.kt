package com.example.artopia.data.repository

import com.example.artopia.core.network.dto.FavoriteDto
import com.example.artopia.domain.repository.FavoriteRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseFavoriteRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : FavoriteRepository {

    private val _favoriteAuctionIds = MutableStateFlow<Set<String>>(emptySet())
    override val favoriteAuctionIds: StateFlow<Set<String>> = _favoriteAuctionIds.asStateFlow()

    override suspend fun loadFavorites(): Result<Set<String>> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: return@runCatching emptySet()

            val dtos = supabaseClient.postgrest["favorites"]
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeList<FavoriteDto>()

            val ids = dtos.map { it.auctionId }.toSet()
            _favoriteAuctionIds.value = ids
            ids
        }
    }

    override suspend fun toggleFavorite(auctionId: String): Result<Boolean> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to favorite items")

            val currentSet = _favoriteAuctionIds.value
            val isCurrentlyFavorite = auctionId in currentSet
            val newIsFavorite = !isCurrentlyFavorite

            // Optimistic UI state update
            val newSet = if (isCurrentlyFavorite) {
                currentSet - auctionId
            } else {
                currentSet + auctionId
            }
            _favoriteAuctionIds.value = newSet

            try {
                if (isCurrentlyFavorite) {
                    supabaseClient.postgrest["favorites"].delete {
                        filter {
                            eq("user_id", user.id)
                            eq("auction_id", auctionId)
                        }
                    }
                } else {
                    supabaseClient.postgrest["favorites"].upsert(
                        FavoriteDto(userId = user.id, auctionId = auctionId)
                    )
                }
                newIsFavorite
            } catch (e: Exception) {
                // Rollback on network failure
                _favoriteAuctionIds.value = currentSet
                throw e
            }
        }
    }
}
