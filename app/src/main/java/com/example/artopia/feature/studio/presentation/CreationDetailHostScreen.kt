package com.example.artopia.feature.studio.presentation

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.feature.studio.presentation.components.CreateAuctionBottomSheet
import com.example.artopia.feature.studio.presentation.components.UploadArtworkBottomSheet
import com.example.artopia.feature.studio.presentation.viewmodel.CreationDetailEffect
import com.example.artopia.feature.studio.presentation.viewmodel.CreationDetailIntent
import com.example.artopia.feature.studio.presentation.viewmodel.CreationDetailViewModel
import com.example.artopia.feature.studio.presentation.viewmodel.StudioIntent
import com.example.artopia.feature.studio.presentation.viewmodel.StudioUiState
import com.example.artopia.ui.components.dialog.ArtopiaDialogType
import com.example.artopia.ui.components.dialog.ArtopiaMessageDialog
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CreationDetailHostScreen(
    onBackClick: () -> Unit,
    onNavigateToAuctionDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CreationDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                CreationDetailEffect.NavigateBackToStudio -> onBackClick()
            }
        }
    }

    CreationDetailScreen(
        creation = uiState.creation,
        isLoading = uiState.isLoading,
        onBackClick = onBackClick,
        onEditClick = { viewModel.onIntent(CreationDetailIntent.OnOpenEditSheet) },
        onDeleteClick = { viewModel.onIntent(CreationDetailIntent.OnOpenDeleteConfirmation) },
        onAddToAuctionClick = {
            viewModel.onIntent(CreationDetailIntent.OnOpenCreateAuctionSheet)
        },
        onViewActiveAuctionClick = onNavigateToAuctionDetail,
        modifier = modifier
    )

    if (uiState.isDuplicateAuctionDialogVisible) {
        val activeAuctionId = uiState.creation?.activeAuctionId
        ArtopiaMessageDialog(
            title = "Auction Already Exists",
            message = "This artwork has already been listed in an auction. Each creation can only have one auction.",
            dialogType = ArtopiaDialogType.WARNING,
            primaryButtonText = if (!activeAuctionId.isNullOrBlank()) "View Existing Auction" else "OK",
            onPrimaryButtonClick = {
                viewModel.onIntent(CreationDetailIntent.OnDismissDuplicateAuctionDialog)
                if (!activeAuctionId.isNullOrBlank()) {
                    onNavigateToAuctionDetail(activeAuctionId)
                }
            },
            secondaryButtonText = if (!activeAuctionId.isNullOrBlank()) "Cancel" else null,
            onSecondaryButtonClick = {
                viewModel.onIntent(CreationDetailIntent.OnDismissDuplicateAuctionDialog)
            },
            onDismissRequest = {
                viewModel.onIntent(CreationDetailIntent.OnDismissDuplicateAuctionDialog)
            }
        )
    }

    if (uiState.dialogState.isVisible) {
        ArtopiaMessageDialog(
            title = uiState.dialogState.title,
            message = uiState.dialogState.message,
            dialogType = uiState.dialogState.dialogType,
            primaryButtonText = uiState.dialogState.primaryButtonText,
            onPrimaryButtonClick = {
                uiState.dialogState.onPrimaryClick?.invoke()
                viewModel.onIntent(CreationDetailIntent.OnDismissDialog)
            },
            secondaryButtonText = uiState.dialogState.secondaryButtonText,
            onSecondaryButtonClick = {
                uiState.dialogState.onSecondaryClick?.invoke()
                viewModel.onIntent(CreationDetailIntent.OnDismissDialog)
            },
            onDismissRequest = { viewModel.onIntent(CreationDetailIntent.OnDismissDialog) }
        )
    }

    if (uiState.isDeleteConfirmationVisible) {
        AlertDialog(
            onDismissRequest = { viewModel.onIntent(CreationDetailIntent.OnDismissDeleteConfirmation) },
            title = {
                Text(
                    text = "Delete Creation",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Are you sure you want to delete '${uiState.creation?.title}'? This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = { viewModel.onIntent(CreationDetailIntent.OnConfirmDeleteCreation) }
                ) {
                    Text(
                        text = "Delete",
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewModel.onIntent(CreationDetailIntent.OnDismissDeleteConfirmation) }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    if (uiState.isEditSheetVisible) {
        val studioState = StudioUiState(
            isUploadSheetVisible = true,
            uploadTitle = uiState.editTitle,
            uploadDescription = uiState.editDescription,
            uploadPrice = uiState.editPrice,
            uploadMedium = uiState.editMedium,
            uploadWidth = uiState.editWidth,
            uploadHeight = uiState.editHeight,
            uploadUnit = uiState.editUnit,
            uploadCategoryId = uiState.editCategoryId,
            uploadImageUrl = uiState.editImageUrl,
            uploadImageBytes = uiState.editImageBytes,
            isUploading = uiState.isSavingEdit
        )

        UploadArtworkBottomSheet(
            uiState = studioState,
            onIntent = { intent ->
                when (intent) {
                    StudioIntent.OnDismissUploadSheet -> viewModel.onIntent(CreationDetailIntent.OnDismissEditSheet)
                    is StudioIntent.OnUploadTitleChanged -> viewModel.onIntent(CreationDetailIntent.OnEditTitleChanged(intent.title))
                    is StudioIntent.OnUploadDescriptionChanged -> viewModel.onIntent(CreationDetailIntent.OnEditDescriptionChanged(intent.description))
                    is StudioIntent.OnUploadPriceChanged -> viewModel.onIntent(CreationDetailIntent.OnEditPriceChanged(intent.price))
                    is StudioIntent.OnUploadMediumChanged -> viewModel.onIntent(CreationDetailIntent.OnEditMediumChanged(intent.medium))
                    is StudioIntent.OnUploadWidthChanged -> viewModel.onIntent(CreationDetailIntent.OnEditWidthChanged(intent.width))
                    is StudioIntent.OnUploadHeightChanged -> viewModel.onIntent(CreationDetailIntent.OnEditHeightChanged(intent.height))
                    is StudioIntent.OnUploadUnitChanged -> viewModel.onIntent(CreationDetailIntent.OnEditUnitChanged(intent.unit))
                    is StudioIntent.OnUploadCategoryChanged -> viewModel.onIntent(CreationDetailIntent.OnEditCategoryChanged(intent.categoryId))
                    is StudioIntent.OnUploadImageSelected -> viewModel.onIntent(CreationDetailIntent.OnEditImageSelected(intent.url, intent.bytes))
                    StudioIntent.OnSubmitUploadCreation -> viewModel.onIntent(CreationDetailIntent.OnSubmitEditCreation)
                    else -> {}
                }
            }
        )
    }

    if (uiState.isCreateAuctionSheetVisible) {
        val studioState = StudioUiState(
            selectedCreationForAuction = uiState.creation,
            auctionStartingPrice = uiState.auctionStartingPrice,
            auctionMinEst = uiState.auctionMinEst,
            auctionMaxEst = uiState.auctionMaxEst,
            isCreatingAuction = uiState.isCreatingAuction
        )

        CreateAuctionBottomSheet(
            uiState = studioState,
            onIntent = { intent ->
                when (intent) {
                    StudioIntent.OnDismissCreateAuctionSheet -> viewModel.onIntent(CreationDetailIntent.OnDismissCreateAuctionSheet)
                    is StudioIntent.OnAuctionStartingPriceChanged -> viewModel.onIntent(CreationDetailIntent.OnAuctionStartingPriceChanged(intent.price))
                    is StudioIntent.OnAuctionMinEstChanged -> viewModel.onIntent(CreationDetailIntent.OnAuctionMinEstChanged(intent.price))
                    is StudioIntent.OnAuctionMaxEstChanged -> viewModel.onIntent(CreationDetailIntent.OnAuctionMaxEstChanged(intent.price))
                    StudioIntent.OnSubmitCreateAuction -> viewModel.onIntent(CreationDetailIntent.OnSubmitCreateAuction)
                    else -> {}
                }
            }
        )
    }
}
