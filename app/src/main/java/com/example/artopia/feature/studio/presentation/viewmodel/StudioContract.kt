package com.example.artopia.feature.studio.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.domain.model.Category
import com.example.artopia.feature.home.contract.defaultCategories
import com.example.artopia.feature.studio.domain.model.CreationItem
import com.example.artopia.ui.components.dialog.ArtopiaDialogState

@Immutable
data class StudioUiState(
    val totalArtworksCount: Int = 0,
    val totalSalesFormatted: String = "$0",
    val followersFormatted: String = "0",
    val creations: List<CreationItem> = emptyList(),
    val categories: List<Category> = defaultCategories,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isUploadSheetVisible: Boolean = false,
    val uploadTitle: String = "",
    val uploadDescription: String = "",
    val uploadPrice: String = "",
    val uploadMedium: String = "",
    val uploadWidth: String = "",
    val uploadHeight: String = "",
    val uploadUnit: String = "cm",
    val uploadCategoryId: String? = "paintings",
    val uploadImageUrl: String? = null,
    val uploadImageBytes: ByteArray? = null,
    val isUploading: Boolean = false,
    val uploadTitleError: String? = null,
    val uploadDescriptionError: String? = null,
    val uploadPriceError: String? = null,
    val uploadMediumError: String? = null,
    val uploadDimensionsError: String? = null,
    val uploadCategoryError: String? = null,
    val isCreateAuctionSheetVisible: Boolean = false,
    val selectedCreationForAuction: CreationItem? = null,
    val auctionStartingPrice: String = "",
    val auctionMinEst: String = "",
    val auctionMaxEst: String = "",
    val isCreatingAuction: Boolean = false,
    val dialogState: ArtopiaDialogState = ArtopiaDialogState()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StudioUiState) return false

        if (totalArtworksCount != other.totalArtworksCount) return false
        if (totalSalesFormatted != other.totalSalesFormatted) return false
        if (followersFormatted != other.followersFormatted) return false
        if (creations != other.creations) return false
        if (categories != other.categories) return false
        if (isLoading != other.isLoading) return false
        if (errorMessage != other.errorMessage) return false
        if (isUploadSheetVisible != other.isUploadSheetVisible) return false
        if (uploadTitle != other.uploadTitle) return false
        if (uploadDescription != other.uploadDescription) return false
        if (uploadPrice != other.uploadPrice) return false
        if (uploadMedium != other.uploadMedium) return false
        if (uploadWidth != other.uploadWidth) return false
        if (uploadHeight != other.uploadHeight) return false
        if (uploadUnit != other.uploadUnit) return false
        if (uploadCategoryId != other.uploadCategoryId) return false
        if (uploadImageUrl != other.uploadImageUrl) return false
        if (uploadImageBytes != null) {
            if (other.uploadImageBytes == null) return false
            if (!uploadImageBytes.contentEquals(other.uploadImageBytes)) return false
        } else if (other.uploadImageBytes != null) return false
        if (isUploading != other.isUploading) return false
        if (uploadTitleError != other.uploadTitleError) return false
        if (uploadDescriptionError != other.uploadDescriptionError) return false
        if (uploadPriceError != other.uploadPriceError) return false
        if (uploadMediumError != other.uploadMediumError) return false
        if (uploadDimensionsError != other.uploadDimensionsError) return false
        if (uploadCategoryError != other.uploadCategoryError) return false
        if (isCreateAuctionSheetVisible != other.isCreateAuctionSheetVisible) return false
        if (selectedCreationForAuction != other.selectedCreationForAuction) return false
        if (auctionStartingPrice != other.auctionStartingPrice) return false
        if (auctionMinEst != other.auctionMinEst) return false
        if (auctionMaxEst != other.auctionMaxEst) return false
        if (isCreatingAuction != other.isCreatingAuction) return false
        if (dialogState != other.dialogState) return false

        return true
    }

    override fun hashCode(): Int {
        var result = totalArtworksCount
        result = 31 * result + totalSalesFormatted.hashCode()
        result = 31 * result + followersFormatted.hashCode()
        result = 31 * result + creations.hashCode()
        result = 31 * result + categories.hashCode()
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + (errorMessage?.hashCode() ?: 0)
        result = 31 * result + isUploadSheetVisible.hashCode()
        result = 31 * result + uploadTitle.hashCode()
        result = 31 * result + uploadDescription.hashCode()
        result = 31 * result + uploadPrice.hashCode()
        result = 31 * result + uploadMedium.hashCode()
        result = 31 * result + uploadWidth.hashCode()
        result = 31 * result + uploadHeight.hashCode()
        result = 31 * result + uploadUnit.hashCode()
        result = 31 * result + (uploadCategoryId?.hashCode() ?: 0)
        result = 31 * result + (uploadImageUrl?.hashCode() ?: 0)
        result = 31 * result + (uploadImageBytes?.contentHashCode() ?: 0)
        result = 31 * result + isUploading.hashCode()
        result = 31 * result + (uploadTitleError?.hashCode() ?: 0)
        result = 31 * result + (uploadDescriptionError?.hashCode() ?: 0)
        result = 31 * result + (uploadPriceError?.hashCode() ?: 0)
        result = 31 * result + (uploadMediumError?.hashCode() ?: 0)
        result = 31 * result + (uploadDimensionsError?.hashCode() ?: 0)
        result = 31 * result + (uploadCategoryError?.hashCode() ?: 0)
        result = 31 * result + isCreateAuctionSheetVisible.hashCode()
        result = 31 * result + (selectedCreationForAuction?.hashCode() ?: 0)
        result = 31 * result + auctionStartingPrice.hashCode()
        result = 31 * result + auctionMinEst.hashCode()
        result = 31 * result + auctionMaxEst.hashCode()
        result = 31 * result + isCreatingAuction.hashCode()
        result = 31 * result + dialogState.hashCode()
        return result
    }
}

sealed interface StudioIntent {
    data object OnUploadArtworkClicked : StudioIntent
    data object OnDismissUploadSheet : StudioIntent
    data class OnUploadTitleChanged(val title: String) : StudioIntent
    data class OnUploadDescriptionChanged(val description: String) : StudioIntent
    data class OnUploadPriceChanged(val price: String) : StudioIntent
    data class OnUploadMediumChanged(val medium: String) : StudioIntent
    data class OnUploadWidthChanged(val width: String) : StudioIntent
    data class OnUploadHeightChanged(val height: String) : StudioIntent
    data class OnUploadUnitChanged(val unit: String) : StudioIntent
    data class OnUploadCategoryChanged(val categoryId: String) : StudioIntent
    data class OnUploadImageSelected(val url: String?, val bytes: ByteArray?) : StudioIntent
    data object OnSubmitUploadCreation : StudioIntent
    data class OnOpenCreateAuctionSheet(val creation: CreationItem) : StudioIntent
    data object OnDismissCreateAuctionSheet : StudioIntent
    data object OnDismissDialog : StudioIntent
    data class OnAuctionStartingPriceChanged(val price: String) : StudioIntent
    data class OnAuctionMinEstChanged(val price: String) : StudioIntent
    data class OnAuctionMaxEstChanged(val price: String) : StudioIntent
    data object OnSubmitCreateAuction : StudioIntent
    data object OnSeeAllClicked : StudioIntent
    data object OnRetryClicked : StudioIntent
    data object OnReloadClicked : StudioIntent
    data class OnCreationClicked(val creationId: String) : StudioIntent
}

sealed interface StudioEffect {
    data class NavigateToDetail(val creationId: String) : StudioEffect
}
