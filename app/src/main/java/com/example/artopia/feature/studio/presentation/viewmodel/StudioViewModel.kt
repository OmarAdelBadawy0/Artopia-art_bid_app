package com.example.artopia.feature.studio.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.studio.domain.usecase.GetStudioDataUseCase
import com.example.artopia.feature.studio.domain.usecase.UploadCreationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class StudioViewModel @Inject constructor(
    private val getStudioDataUseCase: GetStudioDataUseCase,
    private val uploadCreationUseCase: UploadCreationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val _effect = Channel<StudioEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadData()
    }

    fun onIntent(intent: StudioIntent) {
        when (intent) {
            StudioIntent.OnUploadArtworkClicked -> {
                _uiState.update {
                    it.copy(
                        isUploadSheetVisible = true,
                        uploadTitle = "",
                        uploadPrice = "",
                        uploadImageUrl = null,
                        uploadImageBytes = null,
                        uploadTitleError = null,
                        uploadPriceError = null
                    )
                }
            }
            StudioIntent.OnDismissUploadSheet -> {
                _uiState.update { it.copy(isUploadSheetVisible = false) }
            }
            is StudioIntent.OnUploadTitleChanged -> {
                _uiState.update { it.copy(uploadTitle = intent.title, uploadTitleError = null) }
            }
            is StudioIntent.OnUploadPriceChanged -> {
                _uiState.update { it.copy(uploadPrice = intent.price, uploadPriceError = null) }
            }
            is StudioIntent.OnUploadImageSelected -> {
                _uiState.update { it.copy(uploadImageUrl = intent.url, uploadImageBytes = intent.bytes) }
            }
            StudioIntent.OnSubmitUploadCreation -> handleSubmitUploadCreation()
            StudioIntent.OnSeeAllClicked -> sendEffect(StudioEffect.ShowToast("See All Creations"))
            StudioIntent.OnRetryClicked, StudioIntent.OnReloadClicked -> loadData()
            is StudioIntent.OnCreationClicked -> sendEffect(StudioEffect.NavigateToDetail(intent.creationId))
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = getStudioDataUseCase()
                result.fold(
                    onSuccess = { data ->
                        _uiState.update {
                            it.copy(
                                totalArtworksCount = data.totalArtworksCount,
                                totalSalesFormatted = formatCurrency(data.totalSalesAmount),
                                followersFormatted = formatFollowers(data.followersCount),
                                creations = data.creations,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    },
                    onFailure = { throwable ->
                        val msg = throwable.message ?: "Failed to load studio data"
                        _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                        sendEffect(StudioEffect.ShowToast(msg))
                    }
                )
            } catch (e: Exception) {
                val msg = e.message ?: "An unexpected error occurred"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                sendEffect(StudioEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun handleSubmitUploadCreation() {
        val state = _uiState.value
        val title = state.uploadTitle.trim()
        val priceDouble = state.uploadPrice.toDoubleOrNull()

        var hasError = false
        var titleError: String? = null
        var priceError: String? = null

        if (title.isBlank()) {
            titleError = "Title is required"
            hasError = true
        }

        if (priceDouble == null || priceDouble <= 0) {
            priceError = "Enter a valid positive price"
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    uploadTitleError = titleError,
                    uploadPriceError = priceError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            try {
                val result = uploadCreationUseCase(
                    title = title,
                    price = priceDouble!!,
                    imageBytes = state.uploadImageBytes,
                    imageUrl = state.uploadImageUrl
                )

                if (result.isSuccess) {
                    _uiState.update { it.copy(isUploadSheetVisible = false, isUploading = false) }
                    sendEffect(StudioEffect.ShowToast("Artwork submitted for review!"))
                    loadData()
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Upload failed"
                    sendEffect(StudioEffect.ShowToast(msg))
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred during upload"
                sendEffect(StudioEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isUploading = false) }
            }
        }
    }

    private fun formatCurrency(amount: Double?): String {
        if (amount == null) return "$0"
        return String.format(Locale.getDefault(), "$%,.0f", amount)
    }

    private fun formatFollowers(count: Int?): String {
        if (count == null) return "0"
        return when {
            count >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", count / 1_000_000.0)
            count >= 1_000 -> String.format(Locale.getDefault(), "%.1fK", count / 1_000.0)
            else -> count.toString()
        }
    }

    private fun sendEffect(effect: StudioEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
