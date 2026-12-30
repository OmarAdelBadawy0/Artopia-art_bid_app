package com.example.artopia.feature.studio.data.repository

import com.example.artopia.core.network.dto.CreationDto
import com.example.artopia.feature.studio.data.mapper.toCreationItem
import com.example.artopia.feature.studio.data.storage.ArtworkStorageDataSource
import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.feature.studio.domain.repository.StudioRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import java.util.UUID
import javax.inject.Inject

class SupabaseStudioRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val storageDataSource: ArtworkStorageDataSource
) : StudioRepository {

    override suspend fun getCreations(): Result<List<CreationItem>> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to view studio creations")

            val dtos = supabaseClient.postgrest["creations"]
                .select {
                    filter { eq("user_id", user.id) }
                }
                .decodeList<CreationDto>()

            dtos.mapIndexed { idx, dto ->
                dto.toCreationItem(fallbackIndex = idx)
            }
        }
    }

    override suspend fun uploadCreation(
        title: String,
        price: Double,
        imageBytes: ByteArray?,
        imageUrl: String?
    ): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to upload artwork")

            val creationId = UUID.randomUUID().toString()
            var finalImageUrl = imageUrl

            if (imageBytes != null && imageBytes.isNotEmpty()) {
                finalImageUrl = storageDataSource.uploadArtworkImage(user.id, creationId, imageBytes)
            }

            try {
                supabaseClient.postgrest["creations"].insert(
                    CreationDto(
                        id = creationId,
                        userId = user.id,
                        title = title,
                        price = price,
                        status = "IN_REVIEW",
                        imageUrl = finalImageUrl
                    )
                )
            } catch (e: Exception) {
                if (imageBytes != null && imageBytes.isNotEmpty()) {
                    storageDataSource.deleteArtworkImage(user.id, creationId)
                }
                throw e
            }
        }
    }

    override suspend fun createAuctionFromCreation(
        creationId: String,
        startingPrice: Double,
        estimatedMin: Double,
        estimatedMax: Double,
        endsAt: String
    ): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to create an auction")

            supabaseClient.postgrest.rpc(
                function = "create_auction_from_creation",
                parameters = mapOf(
                    "p_creation_id" to creationId,
                    "p_starting_price" to startingPrice,
                    "p_estimated_min" to estimatedMin,
                    "p_estimated_max" to estimatedMax,
                    "p_ends_at" to endsAt
                )
            )
            Unit
        }
    }
}
