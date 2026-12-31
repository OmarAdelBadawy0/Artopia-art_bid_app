package com.example.artopia.feature.auction.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.artopia.domain.usecase.ToggleFavoriteUseCase
import com.example.artopia.feature.auction.contract.AuctionIntent
import com.example.artopia.feature.auction.contract.AuctionUiEffect
import com.example.artopia.feature.auction.contract.AuctionUiState
import com.example.artopia.feature.auction.domain.usecase.BuyNowUseCase
import com.example.artopia.feature.auction.domain.usecase.CalculateBidProgressUseCase
import com.example.artopia.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.example.artopia.feature.auction.domain.usecase.PlaceBidUseCase
import com.example.artopia.feature.home.data.mapper.computeRemainingSeconds
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AuctionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val placeBidUseCase: PlaceBidUseCase,
    private val buyNowUseCase: BuyNowUseCase,
    private val calculateBidProgressUseCase: CalculateBidProgressUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase
) : ViewModel() {

    private val auctionId: String = savedStateHandle.get<String>("auctionId") ?: "golden-tide"

    private val _uiState = MutableStateFlow(AuctionUiState())
    val uiState: StateFlow<AuctionUiState> = _uiState.asStateFlow()

    private val _effect = Channel<AuctionUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadAuctionDetail()
        observeFavorites()
        startCountdownTimer()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            observeFavoriteIdsUseCase().collect { favoriteIds ->
                _uiState.update { state ->
                    state.auction?.let { current ->
                        state.copy(auction = current.copy(isFavorite = current.id in favoriteIds))
                    } ?: state
                }
            }
        }
    }

    fun onIntent(intent: AuctionIntent) {
        when (intent) {
            AuctionIntent.OnOpenBidSheet -> _uiState.update { it.copy(isBidSheetVisible = true) }
            AuctionIntent.OnDismissBidSheet -> _uiState.update { it.copy(isBidSheetVisible = false) }
            is AuctionIntent.OnSelectQuickIncrement -> {
                _uiState.update { it.copy(customBidAmount = it.customBidAmount + intent.amountToAdd) }
            }
            is AuctionIntent.OnToggleAutoBid -> _uiState.update { it.copy(autoBidEnabled = intent.enabled) }
            AuctionIntent.OnConfirmBidSubmit -> handleConfirmBidSubmit()
            AuctionIntent.OnBuyNowClicked -> handleBuyNowSubmit()
            AuctionIntent.OnDismissBidExceedsMaxDialog -> {
                _uiState.update { it.copy(isBidExceedsMaxDialogVisible = false) }
            }
            AuctionIntent.OnToggleFavorite -> {
                val currentAuction = _uiState.value.auction ?: return
                viewModelScope.launch {
                    val result = toggleFavoriteUseCase(currentAuction.id)
                    if (result.isFailure) {
                        val msg = result.exceptionOrNull()?.message ?: "Failed to update favorite"
                        sendEffect(AuctionUiEffect.ShowToast(msg))
                    }
                }
            }
            AuctionIntent.OnBackClicked -> sendEffect(AuctionUiEffect.NavigateBack)
            AuctionIntent.OnShareClicked -> sendEffect(AuctionUiEffect.ShowToast("Share artwork"))
            AuctionIntent.OnRetryClicked -> loadAuctionDetail()
        }
    }

    private fun loadAuctionDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = getAuctionDetailUseCase(auctionId)
                if (result.isSuccess) {
                    val data = result.getOrThrow()
                    val auction = data.auction
                    val favoriteIds = observeFavoriteIdsUseCase().value
                    val isFav = auction.id in favoriteIds
                    val sec = computeRemainingSeconds(auction.endsAt).toInt()
                    val progress = calculateBidProgressUseCase(
                        currentBid = auction.currentBid,
                        minBid = auction.estimatedMin,
                        maxBid = auction.estimatedMax
                    )
                    _uiState.update {
                        it.copy(
                            auction = auction.copy(
                                remainingSeconds = sec,
                                isLive = auction.isLiveDbFlag && sec > 0,
                                isFavorite = isFav
                            ),
                            bidHistory = data.bidHistory,
                            customBidAmount = auction.currentBid + 50.0,
                            progressFraction = progress,
                            remainingSeconds = sec,
                            formattedRemainingTime = formatCountdownSeconds(sec),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Auction not found"
                    _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Failed to load auction"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun startCountdownTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    val auction = state.auction
                    val endsAtStr = auction?.endsAt
                    val newSec = if (!endsAtStr.isNullOrBlank()) {
                        computeRemainingSeconds(endsAtStr).toInt()
                    } else if (state.remainingSeconds > 0) {
                        state.remainingSeconds - 1
                    } else {
                        0
                    }

                    val updatedAuction = auction?.copy(
                        remainingSeconds = newSec,
                        remainingTime = formatCountdownSeconds(newSec),
                        isLive = auction.isLiveDbFlag && newSec > 0
                    )

                    state.copy(
                        auction = updatedAuction,
                        remainingSeconds = newSec,
                        formattedRemainingTime = formatCountdownSeconds(newSec)
                    )
                }
            }
        }
    }

    private fun handleConfirmBidSubmit() {
        val state = _uiState.value
        val auction = state.auction ?: return

        if (!auction.isLive || state.remainingSeconds <= 0) {
            sendEffect(AuctionUiEffect.ShowToast("Auction has expired"))
            return
        }

        val newBidAmount = state.customBidAmount

        if (auction.estimatedMax > 0 && newBidAmount > auction.estimatedMax) {
            _uiState.update {
                it.copy(
                    isBidExceedsMaxDialogVisible = true,
                    maxPriceForDialog = auction.estimatedMax,
                    isBidSheetVisible = false
                )
            }
            return
        }

        if (newBidAmount <= auction.currentBid) {
            sendEffect(AuctionUiEffect.ShowToast("Bid amount must be higher than current bid"))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingBid = true) }
            try {
                val result = placeBidUseCase(auction.id, newBidAmount, "User")
                if (result.isSuccess) {
                    _uiState.update {
                        val updatedAuction = auction.copy(currentBid = newBidAmount)
                        val newProgress = calculateBidProgressUseCase(
                            currentBid = newBidAmount,
                            minBid = auction.estimatedMin,
                            maxBid = auction.estimatedMax
                        )
                        it.copy(
                            auction = updatedAuction,
                            progressFraction = newProgress,
                            isSubmittingBid = false,
                            isBidSheetVisible = false
                        )
                    }
                    sendEffect(AuctionUiEffect.ShowToast("Bid placed successfully!"))
                    loadAuctionDetail()
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to place bid"
                    sendEffect(AuctionUiEffect.ShowToast(msg))
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred while placing bid"
                sendEffect(AuctionUiEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isSubmittingBid = false) }
            }
        }
    }

    private fun handleBuyNowSubmit() {
        val state = _uiState.value
        val auction = state.auction ?: return

        if (!auction.isLive || state.remainingSeconds <= 0) {
            sendEffect(AuctionUiEffect.ShowToast("Auction is no longer active"))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingBid = true) }
            try {
                val result = buyNowUseCase(auction.id)
                if (result.isSuccess) {
                    _uiState.update { it.copy(isBidExceedsMaxDialogVisible = false) }
                    sendEffect(AuctionUiEffect.ShowToast("Congratulations! Artwork purchased via Buy Now!"))
                    loadAuctionDetail()
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Buy Now purchase failed"
                    sendEffect(AuctionUiEffect.ShowToast(msg))
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred during Buy Now purchase"
                sendEffect(AuctionUiEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isSubmittingBid = false) }
            }
        }
    }

    private fun formatCountdownSeconds(totalSeconds: Int): String {
        val sec = totalSeconds.coerceAtLeast(0)
        val h = sec / 3600
        val m = (sec % 3600) / 60
        val s = sec % 60
        return String.format(Locale.getDefault(), "%02dh %02dm %02ds", h, m, s)
    }

    private fun sendEffect(effect: AuctionUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
