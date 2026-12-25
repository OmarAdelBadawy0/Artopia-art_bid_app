package com.example.artopia.feature.list.domain.repository

import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem

interface ListRepository {
    suspend fun getPaidArtworks(): Result<List<PaidArtwork>>
    suspend fun getWishlistItems(): Result<List<WishlistItem>>
}
