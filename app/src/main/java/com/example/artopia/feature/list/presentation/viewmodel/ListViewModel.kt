package com.example.artopia.feature.list.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.list.domain.usecase.GetMyListsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ListViewModel @Inject constructor(
    private val getMyListsUseCase: GetMyListsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListUiState())
    val uiState: StateFlow<ListUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ListEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadData()
    }

    fun onIntent(intent: ListIntent) {
        when (intent) {
            ListIntent.OnRetryClicked -> loadData()
            is ListIntent.OnAuctionClick -> sendEffect(ListEffect.NavigateToDetail(intent.auctionId))
            is ListIntent.OnToggleFavorite -> {
                _uiState.update { state ->
                    val updatedWishlist = state.wishlist.map { item ->
                        if (item.id == intent.itemId) {
                            item.copy(isFavorite = !item.isFavorite)
                        } else {
                            item
                        }
                    }
                    state.copy(wishlist = updatedWishlist)
                }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = getMyListsUseCase()
                if (result.isSuccess) {
                    val data = result.getOrThrow()
                    _uiState.update {
                        it.copy(
                            paidArtworks = data.paidArtworks,
                            wishlist = data.wishlist,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to load lists"
                    _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                    sendEffect(ListEffect.ShowToast(msg))
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An unexpected error occurred"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                sendEffect(ListEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun sendEffect(effect: ListEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
