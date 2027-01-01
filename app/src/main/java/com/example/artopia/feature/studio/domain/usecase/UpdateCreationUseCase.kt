package com.example.artopia.feature.studio.domain.usecase

import com.example.artopia.feature.studio.domain.repository.StudioRepository
import javax.inject.Inject

class UpdateCreationUseCase @Inject constructor(
    private val repository: StudioRepository
) {
    suspend operator fun invoke(
        creationId: String,
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String = "2025",
        categoryId: String? = null,
        imageBytes: ByteArray? = null,
        imageUrl: String? = null
    ): Result<Unit> {
        return repository.updateCreation(
            creationId = creationId,
            title = title,
            description = description,
            price = price,
            medium = medium,
            dimensions = dimensions,
            year = year,
            categoryId = categoryId,
            imageBytes = imageBytes,
            imageUrl = imageUrl
        )
    }
}
