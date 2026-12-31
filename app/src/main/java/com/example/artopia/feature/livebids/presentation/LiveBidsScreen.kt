package com.example.artopia.feature.livebids.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.livebids.domain.usecase.LiveBidFilter
import com.example.artopia.feature.livebids.presentation.components.LiveAuctionCard
import com.example.artopia.feature.livebids.presentation.components.LiveBidsHeader
import com.example.artopia.feature.livebids.presentation.components.LiveBidsSkeletonLoading
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsEffect
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsIntent
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsUiState
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsViewModel
import com.example.artopia.ui.theme.ArtopiaTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun LiveBidsScreen(
    onNavigateToAuctionDetail: (String) -> Unit,
    modifier: Modifier = Modifier,
    isTabReselected: Boolean = false,
    viewModel: LiveBidsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(isTabReselected) {
        if (isTabReselected) {
            viewModel.onIntent(LiveBidsIntent.OnReloadClicked)
        }
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is LiveBidsEffect.NavigateToDetail -> onNavigateToAuctionDetail(effect.auctionId)
                is LiveBidsEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    LiveBidsContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveBidsContent(
    uiState: LiveBidsUiState,
    onIntent: (LiveBidsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.isLoading) {
        LiveBidsSkeletonLoading(modifier = modifier)
    } else {
        PullToRefreshBox(
            isRefreshing = uiState.isLoading,
            onRefresh = { onIntent(LiveBidsIntent.OnReloadClicked) },
            modifier = modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    LiveBidsHeader(
                        selectedFilter = uiState.selectedFilter,
                        onFilterSelected = { onIntent(LiveBidsIntent.OnFilterSelected(it)) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(
                    items = uiState.auctions,
                    key = { it.id }
                ) { auction ->
                    LiveAuctionCard(
                        auction = auction,
                        onClick = { onIntent(LiveBidsIntent.OnAuctionClick(auction.id)) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }
}

@Preview(name = "Live Bids Content (Light)")
@Composable
private fun LiveBidsContentLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        LiveBidsContent(
            uiState = LiveBidsUiState(selectedFilter = LiveBidFilter.ALL),
            onIntent = {}
        )
    }
}

@Preview(name = "Live Bids Content (Dark)")
@Composable
private fun LiveBidsContentDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        LiveBidsContent(
            uiState = LiveBidsUiState(selectedFilter = LiveBidFilter.ALL),
            onIntent = {}
        )
    }
}
