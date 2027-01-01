package com.example.artopia.feature.home.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.artopia.feature.home.contract.HomeIntent
import com.example.artopia.feature.home.contract.HomeUiEffect
import com.example.artopia.feature.home.contract.HomeUiState
import com.example.artopia.feature.home.presentation.components.HomeCategoriesSection
import com.example.artopia.feature.home.presentation.components.HomeHeroSection
import com.example.artopia.feature.home.presentation.components.HomeSkeletonLoading
import com.example.artopia.feature.home.presentation.components.HomeTopBar
import com.example.artopia.feature.home.presentation.components.HomeTrendingSection
import com.example.artopia.ui.components.dialog.ArtopiaMessageDialog
import com.example.artopia.ui.theme.ArtopiaTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToAuctionDetail: (String) -> Unit = {},
    isTabReselected: Boolean = false,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(isTabReselected) {
        if (isTabReselected) {
            viewModel.onIntent(HomeIntent.OnReloadClicked)
        }
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeUiEffect.NavigateToAuctionDetail -> onNavigateToAuctionDetail(effect.auctionId)
            }
        }
    }

    HomeContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        HomeSkeletonLoading(modifier = modifier)
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onIntent(HomeIntent.OnReloadClicked) },
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 80.dp)
                ) {
                    // Top User & Action Bar Component
                    HomeTopBar(
                        userName = uiState.userName,
                        userAvatarUrl = uiState.userAvatarUrl,
                        unreadNotifications = uiState.unreadNotifications,
                        onIntent = onIntent
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Hero Headline Component
                    HomeHeroSection()

                    Spacer(modifier = Modifier.height(28.dp))

                    // Categories Header & Horizontal List Component
                    HomeCategoriesSection(
                        categories = uiState.categories,
                        selectedCategoryId = uiState.selectedCategoryId,
                        onCategorySelected = { onIntent(HomeIntent.OnCategorySelected(it)) },
                        onSeeAllCategoriesClick = { onIntent(HomeIntent.OnSeeAllCategoriesClicked) }
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    // Trending Auctions Header & Staggered Grid Component
                    HomeTrendingSection(
                        auctions = uiState.filteredAuctions,
                        onAuctionClick = { onIntent(HomeIntent.OnAuctionClicked(it)) },
                        onFavoriteToggle = { onIntent(HomeIntent.OnToggleFavorite(it)) },
                        onSeeAllAuctionsClick = { onIntent(HomeIntent.OnSeeAllAuctionsClicked) }
                    )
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
                        onIntent(HomeIntent.OnDismissDialog)
                    },
                    secondaryButtonText = uiState.dialogState.secondaryButtonText,
                    onSecondaryButtonClick = {
                        uiState.dialogState.onSecondaryClick?.invoke()
                        onIntent(HomeIntent.OnDismissDialog)
                    },
                    onDismissRequest = { onIntent(HomeIntent.OnDismissDialog) }
                )
            }
        }
    }
}

@Preview(name = "Home Screen - Explore (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenExploreDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        HomeContent(
            uiState = HomeUiState(),
            onIntent = {}
        )
    }
}
