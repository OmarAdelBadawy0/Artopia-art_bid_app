package com.example.artopia.feature.list.domain.usecase

import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import com.example.artopia.feature.list.domain.repository.ListRepository
import javax.inject.Inject

data class MyListsData(
    val paidArtworks: List<PaidArtwork>,
    val wishlist: List<WishlistItem>
)

class GetMyListsUseCase @Inject constructor(
    private val repository: ListRepository
) {
    suspend operator fun invoke(): Result<MyListsData> {
        val paid = repository.getPaidArtworks().getOrDefault(emptyList())
        val wish = repository.getWishlistItems().getOrDefault(emptyList())
        return Result.success(MyListsData(paid, wish))
    }
}
