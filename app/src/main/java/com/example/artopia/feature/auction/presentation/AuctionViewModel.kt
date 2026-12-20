package com.example.artopia.feature.auction.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.core.data.repository.AuctionRepository
import com.example.artopia.feature.auction.contract.AuctionIntent
import com.example.artopia.feature.auction.contract.AuctionUiEffect
import com.example.artopia.feature.auction.contract.AuctionUiState
import com.example.artopia.feature.auction.domain.usecase.CalculateBidProgressUseCase
import com.example.artopia.feature.home.domain.BidHistory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuctionViewModel @Inject constructor(
    private val auctionRepository: AuctionRepository,
    private val calculateBidProgressUseCase: CalculateBidProgressUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AuctionUiState().let { state ->
            state.copy(
                progressFraction = calculateBidProgressUseCase(
                    currentBid = state.auction.currentBid,
                    minBid = state.auction.estimatedMin,
                    maxBid = state.auction.estimatedMax
                )
            )
        }
    )
    val uiState: StateFlow<AuctionUiState> = _uiState.asStateFlow()

    private val _effect = Channel<AuctionUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: AuctionIntent) {
        when (intent) {
            AuctionIntent.OnOpenBidSheet -> _uiState.update { it.copy(isBidSheetVisible = true) }
            AuctionIntent.OnDismissBidSheet -> _uiState.update { it.copy(isBidSheetVisible = false) }
            is AuctionIntent.OnSelectQuickIncrement -> {
                _uiState.update { it.copy(customBidAmount = it.customBidAmount + intent.amountToAdd) }
            }
            is AuctionIntent.OnToggleAutoBid -> _uiState.update { it.copy(autoBidEnabled = intent.enabled) }
            AuctionIntent.OnConfirmBidSubmit -> handleConfirmBidSubmit()
            AuctionIntent.OnToggleFavorite -> {
                _uiState.update { it.copy(auction = it.auction.copy(isFavorite = !it.auction.isFavorite)) }
            }
            AuctionIntent.OnBackClicked -> sendEffect(AuctionUiEffect.NavigateBack)
            AuctionIntent.OnShareClicked -> sendEffect(AuctionUiEffect.ShowToast("Share artwork"))
        }
    }

    private fun handleConfirmBidSubmit() {
        val state = _uiState.value
        val newBidAmount = state.customBidAmount

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingBid = true) }

            // Send bid to Supabase
            auctionRepository.placeBid(state.auction.id, newBidAmount, "Alex Nova")
            delay(500)

            val newBid = BidHistory(
                id = System.currentTimeMillis().toString(),
                userName = "Alex Nova (You)",
                timeAgo = "1s",
                amount = newBidAmount
            )

            val updatedHistory = listOf(newBid) + state.bidHistory
            val updatedAuction = state.auction.copy(currentBid = newBidAmount)
            val newProgress = calculateBidProgressUseCase(
                currentBid = updatedAuction.currentBid,
                minBid = updatedAuction.estimatedMin,
                maxBid = updatedAuction.estimatedMax
            )

            _uiState.update {
                it.copy(
                    auction = updatedAuction,
                    bidHistory = updatedHistory,
                    progressFraction = newProgress,
                    isSubmittingBid = false,
                    isBidSheetVisible = false
                )
            }
            _effect.send(AuctionUiEffect.ShowToast("Bid placed successfully!"))
        }
    }

    private fun sendEffect(effect: AuctionUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
