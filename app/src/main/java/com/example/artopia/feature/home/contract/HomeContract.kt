package com.example.artopia.feature.home.contract

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.home.domain.AuctionItem
import com.example.artopia.feature.home.domain.Category
import com.example.artopia.feature.home.domain.HomeTab
import com.example.artopia.feature.home.domain.sampleAuctions
import com.example.artopia.feature.home.domain.sampleCategories

@Immutable
data class HomeUiState(
    val userName: String = "Alex Nova",
    val unreadNotifications: Int = 1,
    val categories: List<Category> = sampleCategories,
    val selectedCategoryId: String? = "1",
    val trendingAuctions: List<AuctionItem> = sampleAuctions,
    val selectedTab: HomeTab = HomeTab.EXPLORE,
    val isLoading: Boolean = false
)

sealed interface HomeIntent {
    data class OnCategorySelected(val categoryId: String) : HomeIntent
    data class OnAuctionClicked(val auctionId: String) : HomeIntent
    data class OnToggleFavorite(val auctionId: String) : HomeIntent
    data class OnTabSelected(val tab: HomeTab) : HomeIntent
    data object OnNotificationClicked : HomeIntent
    data object OnSearchClicked : HomeIntent
    data object OnSeeAllCategoriesClicked : HomeIntent
    data object OnSeeAllAuctionsClicked : HomeIntent
}

sealed interface HomeUiEffect {
    data class NavigateToAuctionDetail(val auctionId: String) : HomeUiEffect
    data class ShowToast(val message: String) : HomeUiEffect
}
