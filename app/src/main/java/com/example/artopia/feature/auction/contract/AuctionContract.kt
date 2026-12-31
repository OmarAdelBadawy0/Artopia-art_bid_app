package com.example.artopia.feature.auction.contract

import androidx.compose.runtime.Immutable
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.feature.auction.domain.model.BidHistory

@Immutable
data class AuctionUiState(
    val auction: AuctionItem? = null,
    val bidHistory: List<BidHistory> = emptyList(),
    val isBidSheetVisible: Boolean = false,
    val customBidAmount: Double = 0.0,
    val autoBidEnabled: Boolean = false,
    val isSubmittingBid: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val progressFraction: Float = 0f,
    val formattedRemainingTime: String = "00h 00m 00s",
    val remainingSeconds: Int = 0,
    val isBidExceedsMaxDialogVisible: Boolean = false,
    val maxPriceForDialog: Double = 0.0
)

sealed interface AuctionIntent {
    data object OnOpenBidSheet : AuctionIntent
    data object OnDismissBidSheet : AuctionIntent
    data class OnSelectQuickIncrement(val amountToAdd: Double) : AuctionIntent
    data class OnToggleAutoBid(val enabled: Boolean) : AuctionIntent
    data object OnConfirmBidSubmit : AuctionIntent
    data object OnBuyNowClicked : AuctionIntent
    data object OnDismissBidExceedsMaxDialog : AuctionIntent
    data object OnToggleFavorite : AuctionIntent
    data object OnBackClicked : AuctionIntent
    data object OnShareClicked : AuctionIntent
    data object OnRetryClicked : AuctionIntent
}

sealed interface AuctionUiEffect {
    data object NavigateBack : AuctionUiEffect
    data class ShowToast(val message: String) : AuctionUiEffect
}
