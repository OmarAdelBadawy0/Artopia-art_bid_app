package com.example.artopia.feature.auction.contract

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.home.domain.AuctionItem
import com.example.artopia.feature.home.domain.BidHistory
import com.example.artopia.feature.home.domain.sampleAuctions
import com.example.artopia.feature.home.domain.sampleBidHistory

@Immutable
data class AuctionUiState(
    val auction: AuctionItem = sampleAuctions.first(),
    val bidHistory: List<BidHistory> = sampleBidHistory,
    val isBidSheetVisible: Boolean = false,
    val customBidAmount: Double = 800.0,
    val autoBidEnabled: Boolean = false,
    val isSubmittingBid: Boolean = false,
    val bidSuccessMessage: String? = null,
    val progressFraction: Float = 0f
)

sealed interface AuctionIntent {
    data object OnOpenBidSheet : AuctionIntent
    data object OnDismissBidSheet : AuctionIntent
    data class OnSelectQuickIncrement(val amountToAdd: Double) : AuctionIntent
    data class OnToggleAutoBid(val enabled: Boolean) : AuctionIntent
    data object OnConfirmBidSubmit : AuctionIntent
    data object OnToggleFavorite : AuctionIntent
    data object OnBackClicked : AuctionIntent
    data object OnShareClicked : AuctionIntent
}

sealed interface AuctionUiEffect {
    data object NavigateBack : AuctionUiEffect
    data class ShowToast(val message: String) : AuctionUiEffect
}
