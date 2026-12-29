package com.example.artopia.feature.studio.domain.usecase

import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.feature.studio.domain.model.CreationStatus
import com.example.artopia.feature.studio.domain.repository.StudioRepository
import javax.inject.Inject

data class StudioData(
    val totalArtworksCount: Int,
    val totalSalesAmount: Double?,
    val followersCount: Int?,
    val creations: List<CreationItem>
)

class GetStudioDataUseCase @Inject constructor(
    private val studioRepository: StudioRepository
) {
    suspend operator fun invoke(): Result<StudioData> {
        val result = studioRepository.getCreations()
        return result.map { creations ->
            val soldItems = creations.filter { it.status == CreationStatus.SOLD }
            val totalSales = if (soldItems.isEmpty()) {
                0.0
            } else {
                soldItems.mapNotNull { parsePrice(it.price) }.sum()
            }

            StudioData(
                totalArtworksCount = creations.size,
                totalSalesAmount = totalSales,
                followersCount = null,
                creations = creations
            )
        }
    }

    private fun parsePrice(priceStr: String): Double? {
        val cleaned = priceStr.replace("$", "").replace(",", "").trim()
        return cleaned.toDoubleOrNull()
    }
}
