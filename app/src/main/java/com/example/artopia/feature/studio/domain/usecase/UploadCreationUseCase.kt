package com.example.artopia.feature.studio.domain.usecase

import com.example.artopia.feature.studio.domain.repository.StudioRepository
import javax.inject.Inject

class UploadCreationUseCase @Inject constructor(
    private val repository: StudioRepository
) {
    suspend operator fun invoke(
        title: String,
        description: String,
        price: Double,
        medium: String,
        dimensions: String,
        year: String = "2025",
        imageBytes: ByteArray? = null,
        imageUrl: String? = null
    ): Result<Unit> {
        return repository.uploadCreation(
            title = title,
            description = description,
            price = price,
            medium = medium,
            dimensions = dimensions,
            year = year,
            imageBytes = imageBytes,
            imageUrl = imageUrl
        )
    }
}
