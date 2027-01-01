package com.example.artopia.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.domain.usecase.LoadFavoritesUseCase
import com.example.artopia.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.artopia.domain.usecase.ToggleFavoriteUseCase
import com.example.artopia.feature.home.contract.HomeIntent
import com.example.artopia.feature.home.contract.HomeUiEffect
import com.example.artopia.feature.home.contract.HomeUiState
import com.example.artopia.feature.home.domain.usecase.GetHomeExploreUseCase
import com.example.artopia.feature.profile.domain.usecase.GetUserProfileUseCase
import com.example.artopia.ui.components.dialog.ArtopiaDialogState
import com.example.artopia.ui.components.dialog.ArtopiaDialogType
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
    private val getHomeExploreUseCase: GetHomeExploreUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val loadFavoritesUseCase: LoadFavoritesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effect = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadData()
        observeFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            loadFavoritesUseCase()
            observeFavoriteIdsUseCase().collect { favoriteIds ->
                _uiState.update { state ->
                    val updatedTrending = state.trendingAuctions.map { item ->
                        item.copy(isFavorite = item.id in favoriteIds)
                    }
                    state.copy(trendingAuctions = updatedTrending)
                }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val exploreResult = getHomeExploreUseCase()
            val profileResult = getUserProfileUseCase()

            _uiState.update { state ->
                val exploreData = exploreResult.getOrNull()
                val profile = profileResult.getOrNull()
                val favoriteIds = observeFavoriteIdsUseCase().value

                val auctionsWithFavorites = exploreData?.trendingAuctions?.map { item ->
                    item.copy(isFavorite = item.id in favoriteIds)
                } ?: state.trendingAuctions

                state.copy(
                    categories = exploreData?.categories ?: state.categories,
                    trendingAuctions = auctionsWithFavorites,
                    userName = profile?.name ?: state.userName,
                    userAvatarUrl = profile?.avatarUrl ?: state.userAvatarUrl,
                    isLoading = false
                )
            }
        }
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.OnCategorySelected -> {
                _uiState.update { state ->
                    val newCategory = if (state.selectedCategoryId == intent.categoryId) null else intent.categoryId
                    state.copy(selectedCategoryId = newCategory)
                }
            }
            is HomeIntent.OnAuctionClicked -> {
                sendEffect(HomeUiEffect.NavigateToAuctionDetail(intent.auctionId))
            }
            is HomeIntent.OnToggleFavorite -> {
                viewModelScope.launch {
                    val result = toggleFavoriteUseCase(intent.auctionId)
                    if (result.isFailure) {
                        val msg = result.exceptionOrNull()?.message ?: "Failed to update favorite"
                        showDialog("Error", msg, ArtopiaDialogType.ERROR)
                    }
                }
            }
            is HomeIntent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = intent.tab) }
            }
            HomeIntent.OnDismissDialog -> {
                _uiState.update { it.copy(dialogState = ArtopiaDialogState()) }
            }
            HomeIntent.OnNotificationClicked -> showDialog("Notifications", "You have 1 new notification.", ArtopiaDialogType.INFO)
            HomeIntent.OnSearchClicked -> showDialog("Search", "Search for masterpieces or artists.", ArtopiaDialogType.INFO)
            HomeIntent.OnSeeAllCategoriesClicked -> showDialog("Categories", "Viewing all art categories.", ArtopiaDialogType.INFO)
            HomeIntent.OnSeeAllAuctionsClicked -> showDialog("Trending Auctions", "Viewing all active auctions.", ArtopiaDialogType.INFO)
            HomeIntent.OnReloadClicked -> loadData()
        }
    }

    private fun showDialog(title: String, message: String, type: ArtopiaDialogType) {
        _uiState.update {
            it.copy(
                dialogState = ArtopiaDialogState(
                    isVisible = true,
                    title = title,
                    message = message,
                    dialogType = type,
                    primaryButtonText = "OK"
                )
            )
        }
    }

    private fun sendEffect(effect: HomeUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
