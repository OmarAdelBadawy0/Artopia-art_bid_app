package com.example.artopia.feature.studio.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.studio.domain.usecase.CreateAuctionFromCreationUseCase
import com.example.artopia.feature.studio.domain.usecase.GetStudioDataUseCase
import com.example.artopia.feature.studio.domain.usecase.StudioFormValidator
import com.example.artopia.feature.studio.domain.usecase.UploadCreationUseCase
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
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class StudioViewModel @Inject constructor(
    private val getStudioDataUseCase: GetStudioDataUseCase,
    private val uploadCreationUseCase: UploadCreationUseCase,
    private val createAuctionFromCreationUseCase: CreateAuctionFromCreationUseCase,
    private val studioFormValidator: StudioFormValidator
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
                        uploadDescription = "",
                        uploadPrice = "",
                        uploadMedium = "",
                        uploadWidth = "",
                        uploadHeight = "",
                        uploadUnit = "cm",
                        uploadImageUrl = null,
                        uploadImageBytes = null,
                        uploadTitleError = null,
                        uploadDescriptionError = null,
                        uploadPriceError = null,
                        uploadMediumError = null,
                        uploadDimensionsError = null
                    )
                }
            }
            StudioIntent.OnDismissUploadSheet -> {
                _uiState.update { it.copy(isUploadSheetVisible = false) }
            }
            StudioIntent.OnDismissDialog -> {
                _uiState.update { it.copy(dialogState = ArtopiaDialogState()) }
            }
            is StudioIntent.OnUploadTitleChanged -> {
                _uiState.update { it.copy(uploadTitle = intent.title, uploadTitleError = null) }
            }
            is StudioIntent.OnUploadDescriptionChanged -> {
                _uiState.update { it.copy(uploadDescription = intent.description, uploadDescriptionError = null) }
            }
            is StudioIntent.OnUploadPriceChanged -> {
                _uiState.update { it.copy(uploadPrice = intent.price, uploadPriceError = null) }
            }
            is StudioIntent.OnUploadMediumChanged -> {
                _uiState.update { it.copy(uploadMedium = intent.medium, uploadMediumError = null) }
            }
            is StudioIntent.OnUploadWidthChanged -> {
                _uiState.update { it.copy(uploadWidth = intent.width, uploadDimensionsError = null) }
            }
            is StudioIntent.OnUploadHeightChanged -> {
                _uiState.update { it.copy(uploadHeight = intent.height, uploadDimensionsError = null) }
            }
            is StudioIntent.OnUploadUnitChanged -> {
                _uiState.update { it.copy(uploadUnit = intent.unit) }
            }
            is StudioIntent.OnUploadCategoryChanged -> {
                _uiState.update { it.copy(uploadCategoryId = intent.categoryId, uploadCategoryError = null) }
            }
            is StudioIntent.OnUploadImageSelected -> {
                _uiState.update { it.copy(uploadImageUrl = intent.url, uploadImageBytes = intent.bytes) }
            }
            StudioIntent.OnSubmitUploadCreation -> handleSubmitUploadCreation()
            is StudioIntent.OnOpenCreateAuctionSheet -> {
                _uiState.update {
                    it.copy(
                        isCreateAuctionSheetVisible = true,
                        selectedCreationForAuction = intent.creation,
                        auctionStartingPrice = "",
                        auctionMinEst = "",
                        auctionMaxEst = ""
                    )
                }
            }
            StudioIntent.OnDismissCreateAuctionSheet -> {
                _uiState.update { it.copy(isCreateAuctionSheetVisible = false) }
            }
            is StudioIntent.OnAuctionStartingPriceChanged -> {
                _uiState.update { it.copy(auctionStartingPrice = intent.price) }
            }
            is StudioIntent.OnAuctionMinEstChanged -> {
                _uiState.update { it.copy(auctionMinEst = intent.price) }
            }
            is StudioIntent.OnAuctionMaxEstChanged -> {
                _uiState.update { it.copy(auctionMaxEst = intent.price) }
            }
            StudioIntent.OnSubmitCreateAuction -> handleSubmitCreateAuction()
            StudioIntent.OnSeeAllClicked -> showDialog("My Creations", "Viewing all portfolio creations.", ArtopiaDialogType.INFO)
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
                    }
                )
            } catch (e: Exception) {
                val msg = e.message ?: "An unexpected error occurred"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun handleSubmitUploadCreation() {
        val state = _uiState.value
        val validation = studioFormValidator(
            title = state.uploadTitle,
            description = state.uploadDescription,
            priceStr = state.uploadPrice,
            medium = state.uploadMedium,
            widthStr = state.uploadWidth,
            heightStr = state.uploadHeight,
            unit = state.uploadUnit
        )

        if (!validation.isValid) {
            _uiState.update {
                it.copy(
                    uploadTitleError = validation.titleError,
                    uploadDescriptionError = validation.descriptionError,
                    uploadPriceError = validation.priceError,
                    uploadMediumError = validation.mediumError,
                    uploadDimensionsError = validation.dimensionsError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true) }
            try {
                val result = uploadCreationUseCase(
                    title = state.uploadTitle.trim(),
                    description = state.uploadDescription.trim(),
                    price = validation.parsedPrice!!,
                    medium = state.uploadMedium.trim(),
                    dimensions = validation.formattedDimensions ?: "${state.uploadWidth} × ${state.uploadHeight} ${state.uploadUnit}",
                    imageBytes = state.uploadImageBytes,
                    imageUrl = state.uploadImageUrl
                )

                if (result.isSuccess) {
                    _uiState.update { it.copy(isUploadSheetVisible = false, isUploading = false) }
                    showDialog("Submission Successful", "Artwork submitted for review!", ArtopiaDialogType.SUCCESS)
                    loadData()
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Upload failed"
                    showDialog("Upload Failed", msg, ArtopiaDialogType.ERROR)
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred during upload"
                showDialog("Error", msg, ArtopiaDialogType.ERROR)
            } finally {
                _uiState.update { it.copy(isUploading = false) }
            }
        }
    }

    private fun handleSubmitCreateAuction() {
        val state = _uiState.value
        val creation = state.selectedCreationForAuction ?: return
        val startingPrice = state.auctionStartingPrice.toDoubleOrNull() ?: 100.0
        val minEst = state.auctionMinEst.toDoubleOrNull() ?: (startingPrice * 1.2)
        val maxEst = state.auctionMaxEst.toDoubleOrNull() ?: (startingPrice * 2.0)
        val endsAt = Instant.now().plusSeconds(86400).toString()

        viewModelScope.launch {
            _uiState.update { it.copy(isCreatingAuction = true) }
            try {
                val result = createAuctionFromCreationUseCase(
                    creationId = creation.id,
                    startingPrice = startingPrice,
                    estimatedMin = minEst,
                    estimatedMax = maxEst,
                    endsAt = endsAt
                )

                if (result.isSuccess) {
                    _uiState.update { it.copy(isCreateAuctionSheetVisible = false, isCreatingAuction = false) }
                    showDialog("Auction Created", "Your auction is now live!", ArtopiaDialogType.SUCCESS)
                    loadData()
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to create auction"
                    if (isDuplicateAuctionError(msg)) {
                        _uiState.update { it.copy(isCreateAuctionSheetVisible = false) }
                        showDialog(
                            title = "Auction Already Exists",
                            message = "This artwork has already been listed in an auction. Each creation can only have one auction.",
                            type = ArtopiaDialogType.WARNING
                        )
                    } else {
                        showDialog("Auction Creation Failed", msg, ArtopiaDialogType.ERROR)
                    }
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred"
                if (isDuplicateAuctionError(msg)) {
                    _uiState.update { it.copy(isCreateAuctionSheetVisible = false) }
                    showDialog(
                        title = "Auction Already Exists",
                        message = "This artwork has already been listed in an auction. Each creation can only have one auction.",
                        type = ArtopiaDialogType.WARNING
                    )
                } else {
                    showDialog("Error", msg, ArtopiaDialogType.ERROR)
                }
            } finally {
                _uiState.update { it.copy(isCreatingAuction = false) }
            }
        }
    }

    private fun isDuplicateAuctionError(msg: String?): Boolean {
        if (msg == null) return false
        return msg.contains("auction already exists", ignoreCase = true) ||
               msg.contains("unique constraint", ignoreCase = true) ||
               msg.contains("unique_creation_id", ignoreCase = true)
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
