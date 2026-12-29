package com.example.artopia.feature.studio.domain.repository

import com.example.artopia.feature.studio.domain.model.CreationItem

interface StudioRepository {
    suspend fun getCreations(): Result<List<CreationItem>>
    suspend fun uploadCreation(
        title: String,
        price: Double,
        imageBytes: ByteArray? = null,
        imageUrl: String? = null
    ): Result<Unit>
}
