package com.example.artopia.feature.list.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem

@Immutable
data class ListUiState(
    val paidArtworks: List<PaidArtwork> = emptyList(),
    val wishlist: List<WishlistItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ListIntent {
    data object OnRetryClicked : ListIntent
    data object OnReloadClicked : ListIntent
    data class OnAuctionClick(val auctionId: String) : ListIntent
    data class OnToggleFavorite(val itemId: String) : ListIntent
}

sealed interface ListEffect {
    data class NavigateToDetail(val auctionId: String) : ListEffect
    data class ShowToast(val message: String) : ListEffect
}
