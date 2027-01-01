package com.example.artopia.feature.studio.domain.repository

import com.example.artopia.feature.studio.domain.model.CreationItem

interface StudioRepository {
    suspend fun getCreations(): Result<List<CreationItem>>
    suspend fun getCreationDetail(creationId: String): Result<CreationItem>
    suspend fun uploadCreation(
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String,
        categoryId: String? = null,
        imageBytes: ByteArray? = null,
        imageUrl: String? = null
    ): Result<Unit>
    suspend fun updateCreation(
        creationId: String,
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String,
        categoryId: String? = null,
        imageBytes: ByteArray? = null,
        imageUrl: String? = null
    ): Result<Unit>
    suspend fun deleteCreation(creationId: String, imageUrl: String? = null): Result<Unit>
    suspend fun createAuctionFromCreation(
        creationId: String,
        startingPrice: Double,
        estimatedMin: Double,
        estimatedMax: Double,
        endsAt: String
    ): Result<Unit>
}
