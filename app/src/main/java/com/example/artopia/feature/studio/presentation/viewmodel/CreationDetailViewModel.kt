package com.example.artopia.feature.studio.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.studio.domain.usecase.CreateAuctionFromCreationUseCase
import com.example.artopia.feature.studio.domain.usecase.DeleteCreationUseCase
import com.example.artopia.feature.studio.domain.usecase.GetCreationDetailUseCase
import com.example.artopia.feature.studio.domain.usecase.UpdateCreationUseCase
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
import javax.inject.Inject

@HiltViewModel
class CreationDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCreationDetailUseCase: GetCreationDetailUseCase,
    private val createAuctionFromCreationUseCase: CreateAuctionFromCreationUseCase,
    private val updateCreationUseCase: UpdateCreationUseCase,
    private val deleteCreationUseCase: DeleteCreationUseCase
) : ViewModel() {

    private val creationId: String = savedStateHandle.get<String>("creationId") ?: ""

    private val _uiState = MutableStateFlow(CreationDetailUiState())
    val uiState: StateFlow<CreationDetailUiState> = _uiState.asStateFlow()

    private val _effect = Channel<CreationDetailEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadCreationDetail()
    }

    fun onIntent(intent: CreationDetailIntent) {
        when (intent) {
            CreationDetailIntent.OnRetryClicked, CreationDetailIntent.OnReloadClicked -> loadCreationDetail()
            CreationDetailIntent.OnOpenDeleteConfirmation -> {
                val creation = _uiState.value.creation
                if (creation?.activeAuctionId != null) {
                    _uiState.update { it.copy(isDuplicateAuctionDialogVisible = true) }
                } else {
                    _uiState.update { it.copy(isDeleteConfirmationVisible = true) }
                }
            }
            CreationDetailIntent.OnDismissDeleteConfirmation -> {
                _uiState.update { it.copy(isDeleteConfirmationVisible = false) }
            }
            CreationDetailIntent.OnDismissDuplicateAuctionDialog -> {
                _uiState.update { it.copy(isDuplicateAuctionDialogVisible = false) }
            }
            CreationDetailIntent.OnDismissDialog -> {
                _uiState.update { it.copy(dialogState = ArtopiaDialogState()) }
            }
            CreationDetailIntent.OnConfirmDeleteCreation -> handleDeleteCreation()
            CreationDetailIntent.OnOpenEditSheet -> {
                val creation = _uiState.value.creation
                if (creation != null) {
                    _uiState.update {
                        it.copy(
                            isEditSheetVisible = true,
                            editTitle = creation.title,
                            editDescription = creation.description,
                            editPrice = creation.price.replace("[^0-9.]".toRegex(), ""),
                            editMedium = creation.medium,
                            editCategoryId = creation.categoryId,
                            editImageUrl = creation.imageUrl,
                            editImageBytes = null
                        )
                    }
                }
            }
            CreationDetailIntent.OnDismissEditSheet -> {
                _uiState.update { it.copy(isEditSheetVisible = false) }
            }
            is CreationDetailIntent.OnEditTitleChanged -> _uiState.update { it.copy(editTitle = intent.title) }
            is CreationDetailIntent.OnEditDescriptionChanged -> _uiState.update { it.copy(editDescription = intent.description) }
            is CreationDetailIntent.OnEditPriceChanged -> _uiState.update { it.copy(editPrice = intent.price) }
            is CreationDetailIntent.OnEditMediumChanged -> _uiState.update { it.copy(editMedium = intent.medium) }
            is CreationDetailIntent.OnEditWidthChanged -> _uiState.update { it.copy(editWidth = intent.width) }
            is CreationDetailIntent.OnEditHeightChanged -> _uiState.update { it.copy(editHeight = intent.height) }
            is CreationDetailIntent.OnEditUnitChanged -> _uiState.update { it.copy(editUnit = intent.unit) }
            is CreationDetailIntent.OnEditCategoryChanged -> _uiState.update { it.copy(editCategoryId = intent.categoryId) }
            is CreationDetailIntent.OnEditImageSelected -> _uiState.update { it.copy(editImageUrl = intent.url, editImageBytes = intent.bytes) }
            CreationDetailIntent.OnSubmitEditCreation -> handleSubmitEditCreation()
            CreationDetailIntent.OnOpenCreateAuctionSheet -> {
                val creation = _uiState.value.creation
                if (creation != null) {
                    if (creation.activeAuctionId != null) {
                        _uiState.update { it.copy(isDuplicateAuctionDialogVisible = true) }
                    } else {
                        _uiState.update {
                            it.copy(
                                isCreateAuctionSheetVisible = true,
                                auctionStartingPrice = "",
                                auctionMinEst = "",
                                auctionMaxEst = ""
                            )
                        }
                    }
                }
            }
            CreationDetailIntent.OnDismissCreateAuctionSheet -> {
                _uiState.update { it.copy(isCreateAuctionSheetVisible = false) }
            }
            is CreationDetailIntent.OnAuctionStartingPriceChanged -> {
                _uiState.update { it.copy(auctionStartingPrice = intent.price) }
            }
            is CreationDetailIntent.OnAuctionMinEstChanged -> {
                _uiState.update { it.copy(auctionMinEst = intent.price) }
            }
            is CreationDetailIntent.OnAuctionMaxEstChanged -> {
                _uiState.update { it.copy(auctionMaxEst = intent.price) }
            }
            CreationDetailIntent.OnSubmitCreateAuction -> handleSubmitCreateAuction()
        }
    }

    private fun loadCreationDetail() {
        if (creationId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = getCreationDetailUseCase(creationId)
                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            creation = result.getOrNull(),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Creation not found"
                    _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                }
            } catch (e: Exception) {
                val msg = e.message ?: "Failed to load creation detail"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun handleDeleteCreation() {
        val creation = _uiState.value.creation ?: return
        if (creation.activeAuctionId != null) {
            _uiState.update { it.copy(isDuplicateAuctionDialogVisible = true, isDeleteConfirmationVisible = false) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingCreation = true, isDeleteConfirmationVisible = false) }
            try {
                val result = deleteCreationUseCase(creation.id, creation.imageUrl)
                if (result.isSuccess) {
                    showDialog("Creation Deleted", "Artwork was deleted successfully.", ArtopiaDialogType.SUCCESS)
                    sendEffect(CreationDetailEffect.NavigateBackToStudio)
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to delete creation"
                    showDialog("Delete Failed", msg, ArtopiaDialogType.ERROR)
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred while deleting creation"
                showDialog("Error", msg, ArtopiaDialogType.ERROR)
            } finally {
                _uiState.update { it.copy(isDeletingCreation = false) }
            }
        }
    }

    private fun handleSubmitEditCreation() {
        val state = _uiState.value
        val creation = state.creation ?: return
        val priceDouble = state.editPrice.toDoubleOrNull() ?: 100.0
        val dimensions = if (state.editWidth.isNotBlank() && state.editHeight.isNotBlank()) {
            "${state.editWidth} × ${state.editHeight} ${state.editUnit}"
        } else {
            creation.dimensions
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingEdit = true) }
            try {
                val result = updateCreationUseCase(
                    creationId = creation.id,
                    title = state.editTitle.ifBlank { creation.title },
                    description = state.editDescription.ifBlank { creation.description },
                    price = priceDouble,
                    medium = state.editMedium.ifBlank { creation.medium },
                    dimensions = dimensions,
                    year = creation.year.ifBlank { "2025" },
                    categoryId = state.editCategoryId ?: creation.categoryId,
                    imageBytes = state.editImageBytes,
                    imageUrl = state.editImageUrl
                )

                if (result.isSuccess) {
                    _uiState.update { it.copy(isEditSheetVisible = false, isSavingEdit = false) }
                    showDialog("Artwork Updated", "Creation details updated successfully!", ArtopiaDialogType.SUCCESS)
                    loadCreationDetail()
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to update creation"
                    showDialog("Update Failed", msg, ArtopiaDialogType.ERROR)
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred while updating"
                showDialog("Error", msg, ArtopiaDialogType.ERROR)
            } finally {
                _uiState.update { it.copy(isSavingEdit = false) }
            }
        }
    }

    private fun handleSubmitCreateAuction() {
        val state = _uiState.value
        val creation = state.creation ?: return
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
                    loadCreationDetail()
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

    private fun sendEffect(effect: CreationDetailEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
