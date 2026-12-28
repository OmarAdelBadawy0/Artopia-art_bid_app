package com.example.artopia.feature.livebids.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem
import com.example.artopia.feature.livebids.domain.usecase.LiveBidFilter

@Immutable
data class LiveBidsUiState(
    val auctions: List<LiveAuctionItem> = emptyList(),
    val selectedFilter: LiveBidFilter = LiveBidFilter.ALL,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface LiveBidsIntent {
    data class OnFilterSelected(val filter: LiveBidFilter) : LiveBidsIntent
    data class OnAuctionClick(val auctionId: String) : LiveBidsIntent
    data class OnToggleFavorite(val auctionId: String) : LiveBidsIntent
    data object OnReloadClicked : LiveBidsIntent
}

sealed interface LiveBidsEffect {
    data class NavigateToDetail(val auctionId: String) : LiveBidsEffect
    data class ShowToast(val message: String) : LiveBidsEffect
}
