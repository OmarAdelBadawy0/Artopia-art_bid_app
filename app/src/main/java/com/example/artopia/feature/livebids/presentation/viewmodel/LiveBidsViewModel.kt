package com.example.artopia.feature.livebids.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.domain.usecase.LoadFavoritesUseCase
import com.example.artopia.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.artopia.domain.usecase.ToggleFavoriteUseCase
import com.example.artopia.feature.livebids.domain.usecase.GetLiveBidsUseCase
import com.example.artopia.feature.livebids.domain.usecase.LiveBidFilter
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
class LiveBidsViewModel @Inject constructor(
    private val getLiveBidsUseCase: GetLiveBidsUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val loadFavoritesUseCase: LoadFavoritesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveBidsUiState())
    val uiState: StateFlow<LiveBidsUiState> = _uiState.asStateFlow()

    private val _effect = Channel<LiveBidsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadLiveBids(LiveBidFilter.ALL)
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            loadFavoritesUseCase()
            observeFavoriteIdsUseCase().collect { favoriteIds ->
                _uiState.update { state ->
                    val updatedAuctions = state.auctions.map { item ->
                        item.copy(isFavorite = item.id in favoriteIds)
                    }
                    val filteredAuctions = if (state.selectedFilter == LiveBidFilter.MY_BIDS) {
                        updatedAuctions.filter { it.isFavorite }
                    } else {
                        updatedAuctions
                    }
                    state.copy(auctions = filteredAuctions)
                }
            }
        }
    }

    fun onIntent(intent: LiveBidsIntent) {
        when (intent) {
            is LiveBidsIntent.OnFilterSelected -> {
                _uiState.update { it.copy(selectedFilter = intent.filter) }
                loadLiveBids(intent.filter)
            }
            is LiveBidsIntent.OnAuctionClick -> {
                viewModelScope.launch { _effect.send(LiveBidsEffect.NavigateToDetail(intent.auctionId)) }
            }
            is LiveBidsIntent.OnToggleFavorite -> {
                viewModelScope.launch {
                    val result = toggleFavoriteUseCase(intent.auctionId)
                    if (result.isFailure) {
                        val msg = result.exceptionOrNull()?.message ?: "Failed to update favorite"
                        _effect.send(LiveBidsEffect.ShowToast(msg))
                    }
                }
            }
            LiveBidsIntent.OnReloadClicked -> loadLiveBids(_uiState.value.selectedFilter)
        }
    }

    private fun loadLiveBids(filter: LiveBidFilter) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = getLiveBidsUseCase(filter)
            val favoriteIds = observeFavoriteIdsUseCase().value

            val auctionsWithFavorites = result.getOrDefault(emptyList()).map { item ->
                item.copy(isFavorite = item.id in favoriteIds)
            }

            _uiState.update {
                it.copy(
                    auctions = auctionsWithFavorites,
                    isLoading = false
                )
            }
        }
    }
}
