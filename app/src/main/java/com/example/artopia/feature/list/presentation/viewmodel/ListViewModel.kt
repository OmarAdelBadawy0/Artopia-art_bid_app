package com.example.artopia.feature.list.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.domain.usecase.LoadFavoritesUseCase
import com.example.artopia.domain.usecase.ObserveFavoriteIdsUseCase
import com.example.artopia.domain.usecase.ToggleFavoriteUseCase
import com.example.artopia.feature.list.domain.usecase.GetMyListsUseCase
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
class ListViewModel @Inject constructor(
    private val getMyListsUseCase: GetMyListsUseCase,
    private val observeFavoriteIdsUseCase: ObserveFavoriteIdsUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val loadFavoritesUseCase: LoadFavoritesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListUiState())
    val uiState: StateFlow<ListUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ListEffect>(Channel.BUFFERED)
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
                    val updatedWishlist = state.wishlist.filter { it.id in favoriteIds }
                    state.copy(wishlist = updatedWishlist)
                }
            }
        }
    }

    fun onIntent(intent: ListIntent) {
        when (intent) {
            ListIntent.OnRetryClicked, ListIntent.OnReloadClicked -> loadData()
            is ListIntent.OnAuctionClick -> sendEffect(ListEffect.NavigateToDetail(intent.auctionId))
            is ListIntent.OnToggleFavorite -> {
                viewModelScope.launch {
                    val result = toggleFavoriteUseCase(intent.itemId)
                    if (result.isFailure) {
                        val msg = result.exceptionOrNull()?.message ?: "Failed to update favorite"
                        showDialog("Error", msg, ArtopiaDialogType.ERROR)
                    }
                }
            }
            ListIntent.OnDismissDialog -> {
                _uiState.update { it.copy(dialogState = ArtopiaDialogState()) }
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
                    val favoriteIds = observeFavoriteIdsUseCase().value
                    val filteredWishlist = data.wishlist.filter { it.id in favoriteIds }
                    _uiState.update {
                        it.copy(
                            paidArtworks = data.paidArtworks,
                            wishlist = filteredWishlist,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to load lists"
                    _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An unexpected error occurred"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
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

    private fun sendEffect(effect: ListEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
