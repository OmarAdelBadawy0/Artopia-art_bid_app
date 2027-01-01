package com.example.artopia.feature.studio.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.studio.presentation.components.CreateAuctionBottomSheet
import com.example.artopia.feature.studio.presentation.components.MyCreationsSection
import com.example.artopia.feature.studio.presentation.components.StudioHeader
import com.example.artopia.feature.studio.presentation.components.StudioSkeletonLoading
import com.example.artopia.feature.studio.presentation.components.StudioStatisticsSection
import com.example.artopia.feature.studio.presentation.components.UploadArtworkBottomSheet
import com.example.artopia.feature.studio.presentation.components.UploadArtworkCard
import com.example.artopia.feature.studio.presentation.viewmodel.StudioEffect
import com.example.artopia.feature.studio.presentation.viewmodel.StudioIntent
import com.example.artopia.feature.studio.presentation.viewmodel.StudioUiState
import com.example.artopia.feature.studio.presentation.viewmodel.StudioViewModel
import com.example.artopia.ui.components.dialog.ArtopiaMessageDialog
import com.example.artopia.ui.theme.ArtopiaTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun StudioScreen(
    modifier: Modifier = Modifier,
    onNavigateToCreationDetail: (String) -> Unit = {},
    isTabReselected: Boolean = false,
    viewModel: StudioViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isTabReselected) {
        if (isTabReselected) {
            viewModel.onIntent(StudioIntent.OnReloadClicked)
        }
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is StudioEffect.NavigateToDetail -> onNavigateToCreationDetail(effect.creationId)
            }
        }
    }

    StudioContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        onCreationClick = onNavigateToCreationDetail,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioContent(
    uiState: StudioUiState,
    onIntent: (StudioIntent) -> Unit,
    onCreationClick: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        StudioSkeletonLoading(modifier = modifier)
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onIntent(StudioIntent.OnReloadClicked) },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        StudioHeader()
                    }

                    item {
                        UploadArtworkCard(
                            onClick = { onIntent(StudioIntent.OnUploadArtworkClicked) }
                        )
                    }

                    item {
                        StudioStatisticsSection(
                            totalArtworksCount = uiState.totalArtworksCount,
                            totalSales = uiState.totalSalesFormatted,
                            followersCount = uiState.followersFormatted
                        )
                    }

                    item {
                        MyCreationsSection(
                            creations = uiState.creations,
                            onSeeAllClick = { onIntent(StudioIntent.OnSeeAllClicked) },
                            onCreationClick = onCreationClick
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            if (uiState.isUploadSheetVisible) {
                UploadArtworkBottomSheet(
                    uiState = uiState,
                    onIntent = onIntent
                )
            }

            if (uiState.isCreateAuctionSheetVisible) {
                CreateAuctionBottomSheet(
                    uiState = uiState,
                    onIntent = onIntent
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
                        onIntent(StudioIntent.OnDismissDialog)
                    },
                    secondaryButtonText = uiState.dialogState.secondaryButtonText,
                    onSecondaryButtonClick = {
                        uiState.dialogState.onSecondaryClick?.invoke()
                        onIntent(StudioIntent.OnDismissDialog)
                    },
                    onDismissRequest = { onIntent(StudioIntent.OnDismissDialog) }
                )
            }
        }
    }
}

@Preview(name = "Studio Content (Light)")
@Composable
private fun StudioContentLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        StudioContent(
            uiState = StudioUiState(),
            onIntent = {}
        )
    }
}

@Preview(name = "Studio Content (Dark)")
@Composable
private fun StudioContentDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        StudioContent(
            uiState = StudioUiState(),
            onIntent = {}
        )
    }
}
