package com.example.artopia.domain.model

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable

@Immutable
data class Category(
    val id: String,
    @param:StringRes val nameRes: Int,
    val imageUrl: String? = null
)
