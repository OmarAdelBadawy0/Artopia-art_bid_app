package com.example.artopia.feature.studio.domain.usecase

import com.example.artopia.feature.studio.domain.repository.StudioRepository
import javax.inject.Inject

class CreateAuctionFromCreationUseCase @Inject constructor(
    private val repository: StudioRepository
) {
    suspend operator fun invoke(
        creationId: String,
        startingPrice: Double,
        estimatedMin: Double,
        estimatedMax: Double,
        endsAt: String
    ): Result<Unit> {
        return repository.createAuctionFromCreation(
            creationId = creationId,
            startingPrice = startingPrice,
            estimatedMin = estimatedMin,
            estimatedMax = estimatedMax,
            endsAt = endsAt
        )
    }
}
