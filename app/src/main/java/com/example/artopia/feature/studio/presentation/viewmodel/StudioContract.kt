package com.example.artopia.feature.studio.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.studio.domain.model.CreationItem

@Immutable
data class StudioUiState(
    val totalArtworksCount: Int = 0,
    val totalSalesFormatted: String = "$0",
    val followersFormatted: String = "0",
    val creations: List<CreationItem> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isUploadSheetVisible: Boolean = false,
    val uploadTitle: String = "",
    val uploadPrice: String = "",
    val uploadImageUrl: String? = null,
    val uploadImageBytes: ByteArray? = null,
    val isUploading: Boolean = false,
    val uploadTitleError: String? = null,
    val uploadPriceError: String? = null
)

sealed interface StudioIntent {
    data object OnUploadArtworkClicked : StudioIntent
    data object OnDismissUploadSheet : StudioIntent
    data class OnUploadTitleChanged(val title: String) : StudioIntent
    data class OnUploadPriceChanged(val price: String) : StudioIntent
    data class OnUploadImageSelected(val url: String?, val bytes: ByteArray?) : StudioIntent
    data object OnSubmitUploadCreation : StudioIntent
    data object OnSeeAllClicked : StudioIntent
    data object OnRetryClicked : StudioIntent
    data object OnReloadClicked : StudioIntent
    data class OnCreationClicked(val creationId: String) : StudioIntent
}

sealed interface StudioEffect {
    data class NavigateToDetail(val creationId: String) : StudioEffect
    data class ShowToast(val message: String) : StudioEffect
}
