package com.example.artopia.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.home.domain.usecase.GetHomeExploreUseCase
import com.example.artopia.feature.home.contract.HomeIntent
import com.example.artopia.feature.home.contract.HomeUiEffect
import com.example.artopia.feature.home.contract.HomeUiState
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
class HomeViewModel @Inject constructor(
    private val getHomeExploreUseCase: GetHomeExploreUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val exploreResult = getHomeExploreUseCase()

            _uiState.update { state ->
                val exploreData = exploreResult.getOrNull()
                state.copy(
                    categories = exploreData?.categories ?: state.categories,
                    trendingAuctions = exploreData?.trendingAuctions ?: state.trendingAuctions,
                    isLoading = false
                )
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.OnCategorySelected -> {
                _uiState.update { it.copy(selectedCategoryId = intent.categoryId) }
            }
            is HomeIntent.OnAuctionClicked -> {
                sendEffect(HomeUiEffect.NavigateToAuctionDetail(intent.auctionId))
            }
            is HomeIntent.OnToggleFavorite -> {
                _uiState.update { state ->
                    val updatedAuctions = state.trendingAuctions.map { item ->
                        if (item.id == intent.auctionId) {
                            item.copy(isFavorite = !item.isFavorite)
                        } else {
                            item
                        }
                    }
                    state.copy(trendingAuctions = updatedAuctions)
                }
            }
            is HomeIntent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = intent.tab) }
            }
            HomeIntent.OnNotificationClicked -> sendEffect(HomeUiEffect.ShowToast("Notifications"))
            HomeIntent.OnSearchClicked -> sendEffect(HomeUiEffect.ShowToast("Search"))
            HomeIntent.OnSeeAllCategoriesClicked -> sendEffect(HomeUiEffect.ShowToast("See All Categories"))
            HomeIntent.OnSeeAllAuctionsClicked -> sendEffect(HomeUiEffect.ShowToast("See All Auctions"))
        }
    }

    private fun sendEffect(effect: HomeUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
