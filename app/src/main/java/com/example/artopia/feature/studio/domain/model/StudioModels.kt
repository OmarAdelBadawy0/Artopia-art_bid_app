package com.example.artopia.feature.studio.domain.model

import androidx.compose.runtime.Immutable

enum class CreationStatus {
    PUBLISHED,
    SOLD,
    IN_REVIEW,
    DRAFT
}

@Immutable
data class CreationItem(
    val id: String,
    val title: String,
    val price: String,
    val status: CreationStatus,
    val imageUrl: String? = null
)
