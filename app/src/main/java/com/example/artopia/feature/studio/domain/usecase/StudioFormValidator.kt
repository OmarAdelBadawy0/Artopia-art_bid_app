package com.example.artopia.feature.studio.domain.usecase

import javax.inject.Inject

data class StudioFormValidationResult(
    val isValid: Boolean,
    val titleError: String? = null,
    val descriptionError: String? = null,
    val priceError: String? = null,
    val mediumError: String? = null,
    val dimensionsError: String? = null,
    val parsedPrice: Double? = null,
    val formattedDimensions: String? = null
)

class StudioFormValidator @Inject constructor() {
    operator fun invoke(
        title: String,
        description: String,
        priceStr: String,
        medium: String,
        widthStr: String,
        heightStr: String,
        unit: String
    ): StudioFormValidationResult {
        val trimmedTitle = title.trim()
        val trimmedDescription = description.trim()
        val trimmedMedium = medium.trim()
        val parsedPrice = priceStr.toDoubleOrNull()
        val parsedWidth = widthStr.toDoubleOrNull()
        val parsedHeight = heightStr.toDoubleOrNull()

        var titleError: String? = null
        var descriptionError: String? = null
        var priceError: String? = null
        var mediumError: String? = null
        var dimensionsError: String? = null

        if (trimmedTitle.isBlank()) {
            titleError = "Title is required"
        }

        if (trimmedDescription.isBlank()) {
            descriptionError = "Description is required"
        }

        if (parsedPrice == null || parsedPrice <= 0) {
            priceError = "Enter a valid positive price"
        }

        if (trimmedMedium.isBlank()) {
            mediumError = "Medium is required (e.g. Oil on Canvas)"
        }

        if (parsedWidth == null || parsedWidth <= 0 || parsedHeight == null || parsedHeight <= 0) {
            dimensionsError = "Enter valid positive dimensions"
        }

        val formattedDimensions = if (parsedWidth != null && parsedHeight != null && parsedWidth > 0 && parsedHeight > 0) {
            "${parsedWidth.toInt()} × ${parsedHeight.toInt()} $unit"
        } else null

        val isValid = titleError == null && descriptionError == null && priceError == null && mediumError == null && dimensionsError == null

        return StudioFormValidationResult(
            isValid = isValid,
            titleError = titleError,
            descriptionError = descriptionError,
            priceError = priceError,
            mediumError = mediumError,
            dimensionsError = dimensionsError,
            parsedPrice = parsedPrice,
            formattedDimensions = formattedDimensions
        )
    }
}
