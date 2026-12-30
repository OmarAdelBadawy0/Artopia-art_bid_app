package com.example.artopia.feature.studio.domain.usecase

import javax.inject.Inject

data class StudioFormValidationResult(
    val isValid: Boolean,
    val titleError: String? = null,
    val priceError: String? = null,
    val parsedPrice: Double? = null
)

class StudioFormValidator @Inject constructor() {
    operator fun invoke(title: String, priceStr: String): StudioFormValidationResult {
        val trimmedTitle = title.trim()
        val parsedPrice = priceStr.toDoubleOrNull()

        var titleError: String? = null
        var priceError: String? = null

        if (trimmedTitle.isBlank()) {
            titleError = "Title is required"
        }

        if (parsedPrice == null || parsedPrice <= 0) {
            priceError = "Enter a valid positive price"
        }

        val isValid = titleError == null && priceError == null

        return StudioFormValidationResult(
            isValid = isValid,
            titleError = titleError,
            priceError = priceError,
            parsedPrice = parsedPrice
        )
    }
}
