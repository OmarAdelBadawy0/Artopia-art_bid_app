package com.example.artopia.feature.home.contract

import androidx.compose.runtime.Immutable
import com.example.artopia.data.repository.domainSampleAuctions
import com.example.artopia.data.repository.domainSampleCategories
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.model.Category

enum class HomeTab {
    EXPLORE,
    LIVE_BIDS,
    LIST,
    STUDIO,
    PROFILE
}

@Immutable
data class HomeUiState(
    val userName: String = "Alex Nova",
    val unreadNotifications: Int = 1,
    val categories: List<Category> = domainSampleCategories,
    val selectedCategoryId: String? = "1",
    val trendingAuctions: List<AuctionItem> = domainSampleAuctions,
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
