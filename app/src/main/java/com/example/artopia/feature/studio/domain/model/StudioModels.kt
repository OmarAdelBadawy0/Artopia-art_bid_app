package com.example.artopia.feature.studio.domain.model

import androidx.compose.runtime.Immutable

enum class CreationStatus {
    PUBLISHED,
    SOLD,
    IN_REVIEW,
    REJECTED,
    DRAFT
}

@Immutable
data class CreationItem(
    val id: String,
    val title: String,
    val price: String,
    val status: CreationStatus,
    val imageUrl: String? = null,
    val description: String = "",
    val medium: String = "",
    val dimensions: String = "",
    val year: String = "",
    val categoryId: String? = null,
    val activeAuctionId: String? = null
)
