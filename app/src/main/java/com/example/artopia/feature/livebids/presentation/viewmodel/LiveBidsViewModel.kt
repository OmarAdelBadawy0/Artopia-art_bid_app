package com.example.artopia.feature.livebids.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
    private val getLiveBidsUseCase: GetLiveBidsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LiveBidsUiState())
    val uiState: StateFlow<LiveBidsUiState> = _uiState.asStateFlow()

    private val _effect = Channel<LiveBidsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadLiveBids(LiveBidFilter.ALL)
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
        }
    }

    private fun loadLiveBids(filter: LiveBidFilter) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = getLiveBidsUseCase(filter)
            _uiState.update {
                it.copy(
                    auctions = result.getOrDefault(emptyList()),
                    isLoading = false
                )
            }
        }
    }
}
