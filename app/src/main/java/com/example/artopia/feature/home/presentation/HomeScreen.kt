package com.example.artopia.feature.home.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.artopia.R
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.home.contract.HomeIntent
import com.example.artopia.feature.home.contract.HomeUiEffect
import com.example.artopia.feature.home.contract.HomeUiState
import com.example.artopia.feature.home.presentation.components.HomeAuctionCard
import com.example.artopia.feature.home.presentation.components.HomeBottomNavigation
import com.example.artopia.feature.home.presentation.components.HomeCategoryItem
import com.example.artopia.feature.home.presentation.components.HomeTopBar
import com.example.artopia.ui.theme.ArtopiaTheme
import com.example.artopia.ui.theme.artopiaColors
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToAuctionDetail: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HomeUiEffect.NavigateToAuctionDetail -> onNavigateToAuctionDetail(effect.auctionId)
                is HomeUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    HomeContainer(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun HomeContainer(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top User & Action Bar
            HomeTopBar(
                userName = uiState.userName,
                unreadNotifications = uiState.unreadNotifications,
                onIntent = onIntent
            )

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 80.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Hero Headline "Find your next masterpiece"
                Text(
                    text = stringResource(id = R.string.find_your_next_masterpiece),
                    fontSize = 36.sp,
                    lineHeight = 44.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Categories Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.categories),
                        fontSize = 22.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )

                    Text(
                        text = stringResource(id = R.string.see_all),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { onIntent(HomeIntent.OnSeeAllCategoriesClicked) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Horizontal Categories List
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(horizontal = 24.dp)
                ) {
                    items(uiState.categories) { category ->
                        HomeCategoryItem(
                            category = category,
                            isSelected = category.id == uiState.selectedCategoryId,
                            onClick = { onIntent(HomeIntent.OnCategorySelected(category.id)) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Trending Auctions Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(id = R.string.trending_auctions),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onBackground
                    )

                    Text(
                        text = stringResource(id = R.string.see_all_simple),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.clickable { onIntent(HomeIntent.OnSeeAllAuctionsClicked) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Staggered Grid of Auctions (Card 1 on left column, Cards 2 & 3 on right column)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column (Bold Gaze - Tall Card)
                    val leftAuction = uiState.trendingAuctions.getOrNull(1) ?: uiState.trendingAuctions.firstOrNull()
                    if (leftAuction != null) {
                        HomeAuctionCard(
                            auction = leftAuction,
                            onCardClick = { onIntent(HomeIntent.OnAuctionClicked(leftAuction.id)) },
                            onFavoriteToggle = { onIntent(HomeIntent.OnToggleFavorite(leftAuction.id)) },
                            height = 360.0,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Right Column (Dreamscape Harmony & Mona Grace)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val rightAuction1 = uiState.trendingAuctions.getOrNull(2)
                        if (rightAuction1 != null) {
                            HomeAuctionCard(
                                auction = rightAuction1,
                                onCardClick = { onIntent(HomeIntent.OnAuctionClicked(rightAuction1.id)) },
                                onFavoriteToggle = { onIntent(HomeIntent.OnToggleFavorite(rightAuction1.id)) },
                                height = 180.0
                            )
                        }

                        val rightAuction2 = uiState.trendingAuctions.getOrNull(3) ?: uiState.trendingAuctions.firstOrNull()
                        if (rightAuction2 != null) {
                            HomeAuctionCard(
                                auction = rightAuction2,
                                onCardClick = { onIntent(HomeIntent.OnAuctionClicked(rightAuction2.id)) },
                                onFavoriteToggle = { onIntent(HomeIntent.OnToggleFavorite(rightAuction2.id)) },
                                height = 164.0
                            )
                        }
                    }
                }
            }

            // Floating Bottom Navigation
            HomeBottomNavigation(
                selectedTab = uiState.selectedTab,
                onTabSelected = { onIntent(HomeIntent.OnTabSelected(it)) },
                modifier = Modifier.navigationBarsPadding()
            )
        }
    }
}

@Preview(name = "Home Screen (Light)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        HomeContainer(
            uiState = HomeUiState(),
            onIntent = {}
        )
    }
}

@Preview(name = "Home Screen (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        HomeContainer(
            uiState = HomeUiState(),
            onIntent = {}
        )
    }
}

@Preview(name = "Home Screen (Arabic RTL)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenArabicPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT, appLanguage = AppLanguage.ARABIC) {
        HomeContainer(
            uiState = HomeUiState(),
            onIntent = {}
        )
    }
}
