package com.example.artopia.feature.studio.domain.usecase

import com.example.artopia.feature.studio.domain.repository.StudioRepository
import javax.inject.Inject

class UploadCreationUseCase @Inject constructor(
    private val repository: StudioRepository
) {
    suspend operator fun invoke(
        title: String,
        price: Double,
        imageBytes: ByteArray? = null,
        imageUrl: String? = null
    ): Result<Unit> {
        return repository.uploadCreation(title, price, imageBytes, imageUrl)
    }
}
