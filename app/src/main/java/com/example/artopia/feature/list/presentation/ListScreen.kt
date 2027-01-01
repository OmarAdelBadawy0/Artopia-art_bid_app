package com.example.artopia.feature.list.presentation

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
import com.example.artopia.feature.list.presentation.components.ListHeader
import com.example.artopia.feature.list.presentation.components.ListSkeletonLoading
import com.example.artopia.feature.list.presentation.components.PaidArtworksSection
import com.example.artopia.feature.list.presentation.components.WishlistSection
import com.example.artopia.feature.list.presentation.viewmodel.ListEffect
import com.example.artopia.feature.list.presentation.viewmodel.ListIntent
import com.example.artopia.feature.list.presentation.viewmodel.ListUiState
import com.example.artopia.feature.list.presentation.viewmodel.ListViewModel
import com.example.artopia.ui.components.dialog.ArtopiaMessageDialog
import com.example.artopia.ui.theme.ArtopiaTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ListScreen(
    onNavigateToAuctionDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    isTabReselected: Boolean = false,
    viewModel: ListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isTabReselected) {
        if (isTabReselected) {
            viewModel.onIntent(ListIntent.OnReloadClicked)
        }
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is ListEffect.NavigateToDetail -> onNavigateToAuctionDetail(effect.auctionId)
            }
        }
    }

    ListContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListContent(
    uiState: ListUiState,
    onIntent: (ListIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        ListSkeletonLoading(modifier = modifier)
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onIntent(ListIntent.OnReloadClicked) },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        ListHeader()
                    }

                    item {
                        PaidArtworksSection(paidArtworks = uiState.paidArtworks)
                    }

                    item {
                        WishlistSection(
                            wishlist = uiState.wishlist,
                            onAuctionClick = { onIntent(ListIntent.OnAuctionClick(it)) },
                            onFavoriteToggle = { onIntent(ListIntent.OnToggleFavorite(it)) }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }

            if (uiState.dialogState.isVisible) {
                ArtopiaMessageDialog(
                    title = uiState.dialogState.title,
                    message = uiState.dialogState.message,
                    dialogType = uiState.dialogState.dialogType,
                    primaryButtonText = uiState.dialogState.primaryButtonText,
                    onPrimaryButtonClick = {
                        uiState.dialogState.onPrimaryClick?.invoke()
                        onIntent(ListIntent.OnDismissDialog)
                    },
                    secondaryButtonText = uiState.dialogState.secondaryButtonText,
                    onSecondaryButtonClick = {
                        uiState.dialogState.onSecondaryClick?.invoke()
                        onIntent(ListIntent.OnDismissDialog)
                    },
                    onDismissRequest = { onIntent(ListIntent.OnDismissDialog) }
                )
            }
        }
    }
}

@Preview(name = "List Content (Light)")
@Composable
private fun ListContentLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        ListContent(
            uiState = ListUiState(),
            onIntent = {}
        )
    }
}

@Preview(name = "List Content (Dark)")
@Composable
private fun ListContentDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        ListContent(
            uiState = ListUiState(),
            onIntent = {}
        )
    }
}
