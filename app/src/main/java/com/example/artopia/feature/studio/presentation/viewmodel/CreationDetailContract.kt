package com.example.artopia.feature.studio.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.ui.components.dialog.ArtopiaDialogState

@Immutable
data class CreationDetailUiState(
    val creation: CreationItem? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isCreateAuctionSheetVisible: Boolean = false,
    val isDeleteConfirmationVisible: Boolean = false,
    val isDeletingCreation: Boolean = false,
    val isEditSheetVisible: Boolean = false,
    val isDuplicateAuctionDialogVisible: Boolean = false,
    val editTitle: String = "",
    val editDescription: String = "",
    val editPrice: String = "",
    val editMedium: String = "",
    val editWidth: String = "",
    val editHeight: String = "",
    val editUnit: String = "cm",
    val editCategoryId: String? = null,
    val editImageUrl: String? = null,
    val editImageBytes: ByteArray? = null,
    val isSavingEdit: Boolean = false,
    val auctionStartingPrice: String = "",
    val auctionMinEst: String = "",
    val auctionMaxEst: String = "",
    val isCreatingAuction: Boolean = false,
    val dialogState: ArtopiaDialogState = ArtopiaDialogState()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CreationDetailUiState) return false

        if (creation != other.creation) return false
        if (isLoading != other.isLoading) return false
        if (errorMessage != other.errorMessage) return false
        if (isCreateAuctionSheetVisible != other.isCreateAuctionSheetVisible) return false
        if (isDeleteConfirmationVisible != other.isDeleteConfirmationVisible) return false
        if (isDeletingCreation != other.isDeletingCreation) return false
        if (isEditSheetVisible != other.isEditSheetVisible) return false
        if (isDuplicateAuctionDialogVisible != other.isDuplicateAuctionDialogVisible) return false
        if (editTitle != other.editTitle) return false
        if (editDescription != other.editDescription) return false
        if (editPrice != other.editPrice) return false
        if (editMedium != other.editMedium) return false
        if (editWidth != other.editWidth) return false
        if (editHeight != other.editHeight) return false
        if (editUnit != other.editUnit) return false
        if (editCategoryId != other.editCategoryId) return false
        if (editImageUrl != other.editImageUrl) return false
        if (editImageBytes != null) {
            if (other.editImageBytes == null) return false
            if (!editImageBytes.contentEquals(other.editImageBytes)) return false
        } else if (other.editImageBytes != null) return false
        if (isSavingEdit != other.isSavingEdit) return false
        if (auctionStartingPrice != other.auctionStartingPrice) return false
        if (auctionMinEst != other.auctionMinEst) return false
        if (auctionMaxEst != other.auctionMaxEst) return false
        if (isCreatingAuction != other.isCreatingAuction) return false
        if (dialogState != other.dialogState) return false

        return true
    }

    override fun hashCode(): Int {
        var result = creation?.hashCode() ?: 0
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + isCreateAuctionSheetVisible.hashCode()
        result = 31 * result + isDeleteConfirmationVisible.hashCode()
        result = 31 * result + isDeletingCreation.hashCode()
        result = 31 * result + isEditSheetVisible.hashCode()
        result = 31 * result + isDuplicateAuctionDialogVisible.hashCode()
        result = 31 * result + editTitle.hashCode()
        result = 31 * result + editDescription.hashCode()
        result = 31 * result + editPrice.hashCode()
        result = 31 * result + editMedium.hashCode()
        result = 31 * result + editWidth.hashCode()
        result = 31 * result + editHeight.hashCode()
        result = 31 * result + editUnit.hashCode()
        result = 31 * result + (editCategoryId?.hashCode() ?: 0)
        result = 31 * result + (editImageUrl?.hashCode() ?: 0)
        result = 31 * result + (editImageBytes?.contentHashCode() ?: 0)
        result = 31 * result + isSavingEdit.hashCode()
        result = 31 * result + auctionStartingPrice.hashCode()
        result = 31 * result + auctionMinEst.hashCode()
        result = 31 * result + auctionMaxEst.hashCode()
        result = 31 * result + isCreatingAuction.hashCode()
        result = 31 * result + dialogState.hashCode()
        return result
    }
}

sealed interface CreationDetailIntent {
    data object OnRetryClicked : CreationDetailIntent
    data object OnReloadClicked : CreationDetailIntent
    data object OnOpenDeleteConfirmation : CreationDetailIntent
    data object OnDismissDeleteConfirmation : CreationDetailIntent
    data object OnConfirmDeleteCreation : CreationDetailIntent
    data object OnOpenEditSheet : CreationDetailIntent
    data object OnDismissEditSheet : CreationDetailIntent
    data object OnDismissDuplicateAuctionDialog : CreationDetailIntent
    data object OnDismissDialog : CreationDetailIntent
    data class OnEditTitleChanged(val title: String) : CreationDetailIntent
    data class OnEditDescriptionChanged(val description: String) : CreationDetailIntent
    data class OnEditPriceChanged(val price: String) : CreationDetailIntent
    data class OnEditMediumChanged(val medium: String) : CreationDetailIntent
    data class OnEditWidthChanged(val width: String) : CreationDetailIntent
    data class OnEditHeightChanged(val height: String) : CreationDetailIntent
    data class OnEditUnitChanged(val unit: String) : CreationDetailIntent
    data class OnEditCategoryChanged(val categoryId: String) : CreationDetailIntent
    data class OnEditImageSelected(val url: String?, val bytes: ByteArray?) : CreationDetailIntent
    data object OnSubmitEditCreation : CreationDetailIntent
    data object OnOpenCreateAuctionSheet : CreationDetailIntent
    data object OnDismissCreateAuctionSheet : CreationDetailIntent
    data class OnAuctionStartingPriceChanged(val price: String) : CreationDetailIntent
    data class OnAuctionMinEstChanged(val price: String) : CreationDetailIntent
    data class OnAuctionMaxEstChanged(val price: String) : CreationDetailIntent
    data object OnSubmitCreateAuction : CreationDetailIntent
}

sealed interface CreationDetailEffect {
    data object NavigateBackToStudio : CreationDetailEffect
}
