package com.example.artopia.feature.list.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import com.example.artopia.ui.components.dialog.ArtopiaDialogState

@Immutable
data class ListUiState(
    val paidArtworks: List<PaidArtwork> = emptyList(),
    val wishlist: List<WishlistItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val dialogState: ArtopiaDialogState = ArtopiaDialogState()
)

sealed interface ListIntent {
    data object OnRetryClicked : ListIntent
    data object OnReloadClicked : ListIntent
    data object OnDismissDialog : ListIntent
    data class OnAuctionClick(val auctionId: String) : ListIntent
    data class OnToggleFavorite(val itemId: String) : ListIntent
}

sealed interface ListEffect {
    data class NavigateToDetail(val auctionId: String) : ListEffect
}
