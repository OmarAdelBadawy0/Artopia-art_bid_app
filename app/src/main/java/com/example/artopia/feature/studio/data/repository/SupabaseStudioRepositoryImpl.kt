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
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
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

    override suspend fun getCreationDetail(creationId: String): Result<CreationItem> {
        return runCatching {
            val dto = supabaseClient.postgrest["creations"]
                .select {
                    filter { eq("id", creationId) }
                }
                .decodeSingleOrNull<CreationDto>()
                ?: throw NoSuchElementException("Creation with id $creationId not found")

            dto.toCreationItem()
        }
    }

    override suspend fun uploadCreation(
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String,
        categoryId: String?,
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
                        description = description,
                        price = price,
                        medium = medium,
                        year = year,
                        dimensions = dimensions,
                        categoryId = categoryId,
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

    override suspend fun updateCreation(
        creationId: String,
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String,
        categoryId: String?,
        imageBytes: ByteArray?,
        imageUrl: String?
    ): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to update creation")

            var finalImageUrl = imageUrl

            if (imageBytes != null && imageBytes.isNotEmpty()) {
                finalImageUrl = storageDataSource.uploadArtworkImage(user.id, creationId, imageBytes)
            }

            supabaseClient.postgrest["creations"].update(
                buildJsonObject {
                    put("title", title)
                    put("description", description)
                    put("price", price)
                    put("medium", medium)
                    put("dimensions", dimensions)
                    put("year", year)
                    if (categoryId != null) {
                        put("category_id", categoryId)
                    }
                    if (finalImageUrl != null) {
                        put("image_url", finalImageUrl)
                    }
                }
            ) {
                filter { eq("id", creationId) }
            }
            Unit
        }
    }

    override suspend fun deleteCreation(creationId: String, imageUrl: String?): Result<Unit> {
        return runCatching {
            val user = supabaseClient.auth.currentUserOrNull()
                ?: throw IllegalStateException("User must be authenticated to delete creation")

            supabaseClient.postgrest["creations"].delete {
                filter {
                    eq("id", creationId)
                    eq("user_id", user.id)
                }
            }

            if (!imageUrl.isNullOrBlank()) {
                storageDataSource.deleteArtworkImage(user.id, creationId)
            }
            Unit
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
                parameters = buildJsonObject {
                    put("p_creation_id", creationId)
                    put("p_starting_price", startingPrice)
                    put("p_estimated_min", estimatedMin)
                    put("p_estimated_max", estimatedMax)
                    put("p_ends_at", endsAt)
                }
            )
            Unit
        }
    }
}
