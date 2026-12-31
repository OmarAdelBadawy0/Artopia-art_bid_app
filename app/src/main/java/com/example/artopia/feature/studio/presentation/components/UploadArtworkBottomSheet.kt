package com.example.artopia.feature.studio.presentation.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.feature.studio.presentation.viewmodel.StudioIntent
import com.example.artopia.feature.studio.presentation.viewmodel.StudioUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadArtworkBottomSheet(
    uiState: StudioUiState,
    onIntent: (StudioIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme
    val context = LocalContext.current

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            onIntent(StudioIntent.OnUploadImageSelected(uri.toString(), bytes))
        }
    }

    ModalBottomSheet(
        onDismissRequest = { onIntent(StudioIntent.OnDismissUploadSheet) },
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp, top = 8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.upload_new_artwork_title),
                fontSize = 24.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Photo Picker / Image Preview Component
            StudioImagePickerBox(
                imageUrl = uiState.uploadImageUrl,
                onPickImageClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onRemoveImageClick = {
                    onIntent(StudioIntent.OnUploadImageSelected(null, null))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Category Selection Component
            if (uiState.categories.isNotEmpty()) {
                StudioCategorySelector(
                    categories = uiState.categories,
                    selectedCategoryId = uiState.uploadCategoryId,
                    onCategorySelected = { onIntent(StudioIntent.OnUploadCategoryChanged(it)) }
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Artwork Title Field Component
            StudioTitleInputField(
                title = uiState.uploadTitle,
                onTitleChanged = { onIntent(StudioIntent.OnUploadTitleChanged(it)) },
                errorMessage = uiState.uploadTitleError
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Artwork Description Field Component
            StudioDescriptionInputField(
                description = uiState.uploadDescription,
                onDescriptionChanged = { onIntent(StudioIntent.OnUploadDescriptionChanged(it)) },
                errorMessage = uiState.uploadDescriptionError
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Artwork Medium Field Component
            StudioMediumInputField(
                medium = uiState.uploadMedium,
                onMediumChanged = { onIntent(StudioIntent.OnUploadMediumChanged(it)) },
                errorMessage = uiState.uploadMediumError
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Artwork Dimensions Field Component
            StudioDimensionsInputField(
                width = uiState.uploadWidth,
                onWidthChanged = { onIntent(StudioIntent.OnUploadWidthChanged(it)) },
                height = uiState.uploadHeight,
                onHeightChanged = { onIntent(StudioIntent.OnUploadHeightChanged(it)) },
                unit = uiState.uploadUnit,
                onUnitChanged = { onIntent(StudioIntent.OnUploadUnitChanged(it)) },
                errorMessage = uiState.uploadDimensionsError
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Artwork Price Field Component
            StudioPriceInputField(
                price = uiState.uploadPrice,
                onPriceChanged = { onIntent(StudioIntent.OnUploadPriceChanged(it)) },
                errorMessage = uiState.uploadPriceError
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Action Buttons Component
            StudioFormActionButtons(
                isUploading = uiState.isUploading,
                onCancelClick = { onIntent(StudioIntent.OnDismissUploadSheet) },
                onSubmitClick = { onIntent(StudioIntent.OnSubmitUploadCreation) }
            )
        }
    }
}
