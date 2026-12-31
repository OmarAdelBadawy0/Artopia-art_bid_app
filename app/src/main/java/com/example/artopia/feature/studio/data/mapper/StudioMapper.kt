package com.example.artopia.feature.studio.data.mapper

import com.example.artopia.core.network.dto.CreationDto
import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.feature.studio.domain.model.CreationStatus
import java.util.Locale

fun CreationDto.toCreationItem(fallbackIndex: Int = 0): CreationItem {
    val mappedStatus = when (status.uppercase()) {
        "PUBLISHED" -> CreationStatus.PUBLISHED
        "SOLD" -> CreationStatus.SOLD
        "IN_REVIEW" -> CreationStatus.IN_REVIEW
        "REJECTED" -> CreationStatus.REJECTED
        else -> CreationStatus.DRAFT
    }

    val formattedPrice = String.format(Locale.getDefault(), "$%,.0f", price)

    return CreationItem(
        id = id ?: fallbackIndex.toString(),
        title = title,
        price = formattedPrice,
        status = mappedStatus,
        imageUrl = imageUrl,
        description = description ?: "",
        medium = medium ?: "",
        dimensions = dimensions ?: "",
        year = year ?: "",
        categoryId = categoryId
    )
}
