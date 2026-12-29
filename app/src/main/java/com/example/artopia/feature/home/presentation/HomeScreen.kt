package com.example.artopia.feature.home.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.R
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.home.contract.HomeIntent
import com.example.artopia.feature.home.contract.HomeTab
import com.example.artopia.feature.home.contract.HomeUiEffect
import com.example.artopia.feature.home.contract.HomeUiState
import com.example.artopia.feature.home.presentation.components.HomeAuctionCard
import com.example.artopia.feature.home.presentation.components.HomeBottomNavigation
import com.example.artopia.feature.home.presentation.components.HomeCategoryItem
import com.example.artopia.feature.home.presentation.components.HomeTopBar
import com.example.artopia.feature.list.domain.model.PaidArtwork
import com.example.artopia.feature.list.domain.model.WishlistItem
import com.example.artopia.feature.list.presentation.ListContent
import com.example.artopia.feature.list.presentation.ListScreen
import com.example.artopia.feature.list.presentation.viewmodel.ListIntent
import com.example.artopia.feature.list.presentation.viewmodel.ListUiState
import com.example.artopia.feature.list.presentation.viewmodel.ListViewModel
import com.example.artopia.feature.livebids.domain.model.LiveAuctionItem
import com.example.artopia.feature.livebids.presentation.LiveBidsContent
import com.example.artopia.feature.livebids.presentation.LiveBidsScreen
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsIntent
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsUiState
import com.example.artopia.feature.livebids.presentation.viewmodel.LiveBidsViewModel
import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.profile.presentation.ProfileContent
import com.example.artopia.feature.profile.presentation.ProfileScreen
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileIntent
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileUiState
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileViewModel
import com.example.artopia.feature.studio.presentation.StudioContent
import com.example.artopia.feature.studio.presentation.StudioScreen
import com.example.artopia.feature.studio.presentation.viewmodel.StudioIntent
import com.example.artopia.feature.studio.presentation.viewmodel.StudioUiState
import com.example.artopia.feature.studio.presentation.viewmodel.StudioViewModel
import com.example.artopia.ui.theme.ArtopiaTheme
import com.example.artopia.ui.theme.artopiaColors
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    onNavigateToAuctionDetail: (String) -> Unit = {},
    viewModel: HomeViewModel = hiltViewModel(),
    liveBidsViewModel: LiveBidsViewModel = hiltViewModel(),
    listViewModel: ListViewModel = hiltViewModel(),
    studioViewModel: StudioViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
        onIntent = { intent ->
            if (intent is HomeIntent.OnTabSelected) {
                if (intent.tab == uiState.selectedTab) {
                    // TAB RESELECTED! Trigger reload on the active feature screen
                    when (intent.tab) {
                        HomeTab.EXPLORE -> viewModel.onIntent(HomeIntent.OnReloadClicked)
                        HomeTab.LIVE_BIDS -> liveBidsViewModel.onIntent(LiveBidsIntent.OnReloadClicked)
                        HomeTab.LIST -> listViewModel.onIntent(ListIntent.OnReloadClicked)
                        HomeTab.STUDIO -> studioViewModel.onIntent(StudioIntent.OnReloadClicked)
                        HomeTab.PROFILE -> profileViewModel.onIntent(ProfileIntent.OnReloadClicked)
                    }
                } else {
                    viewModel.onIntent(intent)
                }
            } else {
                viewModel.onIntent(intent)
            }
        },
        onNavigateToAuctionDetail = onNavigateToAuctionDetail,
        liveBidsViewModel = liveBidsViewModel,
        listViewModel = listViewModel,
        studioViewModel = studioViewModel,
        profileViewModel = profileViewModel,
        modifier = modifier
    )
}

@Composable
fun HomeContainer(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
    onNavigateToAuctionDetail: (String) -> Unit = {},
    liveBidsViewModel: LiveBidsViewModel? = null,
    listViewModel: ListViewModel? = null,
    studioViewModel: StudioViewModel? = null,
    profileViewModel: ProfileViewModel? = null,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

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
            // Main Feature Screen Destination depending on Selected Tab
            Box(
                modifier = Modifier.weight(1f)
            ) {
                when (uiState.selectedTab) {
                    HomeTab.EXPLORE -> {
                        ExploreTabContent(
                            uiState = uiState,
                            onIntent = onIntent
                        )
                    }
                    HomeTab.LIVE_BIDS -> {
                        if (liveBidsViewModel != null) {
                            LiveBidsScreen(
                                onNavigateToAuctionDetail = onNavigateToAuctionDetail,
                                viewModel = liveBidsViewModel
                            )
                        } else {
                            LiveBidsScreen(
                                onNavigateToAuctionDetail = onNavigateToAuctionDetail
                            )
                        }
                    }
                    HomeTab.LIST -> {
                        if (listViewModel != null) {
                            ListScreen(
                                onNavigateToAuctionDetail = onNavigateToAuctionDetail,
                                viewModel = listViewModel
                            )
                        } else {
                            ListScreen(
                                onNavigateToAuctionDetail = onNavigateToAuctionDetail
                            )
                        }
                    }
                    HomeTab.STUDIO -> {
                        if (studioViewModel != null) {
                            StudioScreen(viewModel = studioViewModel)
                        } else {
                            StudioScreen()
                        }
                    }
                    HomeTab.PROFILE -> {
                        if (profileViewModel != null) {
                            ProfileScreen(viewModel = profileViewModel)
                        } else {
                            ProfileScreen()
                        }
                    }
                }
            }

            // Floating Bottom Navigation Bar (Visible across all feature tabs)
            HomeBottomNavigation(
                selectedTab = uiState.selectedTab,
                onTabSelected = { onIntent(HomeIntent.OnTabSelected(it)) },
                modifier = Modifier.navigationBarsPadding()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExploreTabContent(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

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
            // Top User & Action Bar
            HomeTopBar(
                userName = uiState.userName,
                userAvatarUrl = uiState.userAvatarUrl,
                unreadNotifications = uiState.unreadNotifications,
                onIntent = onIntent
            )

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
                items(
                    items = uiState.categories,
                    key = { it.id }
                ) { category ->
                    HomeCategoryItem(
                        category = category,
                        isSelected = category.id.equals(uiState.selectedCategoryId, ignoreCase = true),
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

            // Derived Filtered Auctions List
            val displayedAuctions = uiState.filteredAuctions

            if (displayedAuctions.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .border(1.dp, colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = null,
                        tint = customColors.brandGoldDark,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No auctions in this category",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try selecting another category or check back later.",
                        fontSize = 12.sp,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Dynamic Staggered Grid of Auctions
                val evenItems = displayedAuctions.filterIndexed { index, _ -> index % 2 == 0 }
                val oddItems = displayedAuctions.filterIndexed { index, _ -> index % 2 == 1 }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Left Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        evenItems.forEachIndexed { index, auction ->
                            val cardHeight = if (index == 0) 360.0 else 180.0
                            HomeAuctionCard(
                                auction = auction,
                                onCardClick = { onIntent(HomeIntent.OnAuctionClicked(auction.id)) },
                                onFavoriteToggle = { onIntent(HomeIntent.OnToggleFavorite(auction.id)) },
                                height = cardHeight
                            )
                        }
                    }

                    // Right Column
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        oddItems.forEachIndexed { index, auction ->
                            val cardHeight = if (index == 0) 180.0 else 164.0
                            HomeAuctionCard(
                                auction = auction,
                                onCardClick = { onIntent(HomeIntent.OnAuctionClicked(auction.id)) },
                                onFavoriteToggle = { onIntent(HomeIntent.OnToggleFavorite(auction.id)) },
                                height = cardHeight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Home Screen - Explore (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenExploreDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        HomeContainer(
            uiState = HomeUiState(selectedTab = HomeTab.EXPLORE),
            onIntent = {}
        )
    }
}

@Preview(name = "Home Screen - Live Bids (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenLiveBidsDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            LiveBidsContent(
                uiState = LiveBidsUiState(
                    auctions = listOf(
                        LiveAuctionItem(
                            id = "1",
                            title = "Bold Gaze",
                            artist = "Elena Rostova",
                            currentBid = 2850.0,
                            remainingTime = "00:12:45",
                            remainingSeconds = 765,
                            isLive = true,
                            isFavorite = true
                        )
                    )
                ),
                onIntent = {}
            )
            HomeBottomNavigation(
                selectedTab = HomeTab.LIVE_BIDS,
                onTabSelected = {},
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            )
        }
    }
}

@Preview(name = "Home Screen - List (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenListDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            ListContent(
                uiState = ListUiState(
                    paidArtworks = listOf(
                        PaidArtwork("1", "Golden Tide", "$1,850")
                    ),
                    wishlist = listOf(
                        WishlistItem("1", "Bold Gaze", 2850.0, isLive = true, isFavorite = true)
                    )
                ),
                onIntent = {}
            )
            HomeBottomNavigation(
                selectedTab = HomeTab.LIST,
                onTabSelected = {},
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            )
        }
    }
}

@Preview(name = "Home Screen - Studio (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenStudioDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            StudioContent(
                uiState = StudioUiState(),
                onIntent = {}
            )
            HomeBottomNavigation(
                selectedTab = HomeTab.STUDIO,
                onTabSelected = {},
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            )
        }
    }
}

@Preview(name = "Home Screen - Profile (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun HomeScreenProfileDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            ProfileContent(
                uiState = ProfileUiState(
                    profile = UserProfile("1", "Omar Adel", "@omaradel", "Art collector based in Alexandria.")
                ),
                onIntent = {}
            )
            HomeBottomNavigation(
                selectedTab = HomeTab.PROFILE,
                onTabSelected = {},
                modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding()
            )
        }
    }
}
