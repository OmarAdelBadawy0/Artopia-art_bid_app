package com.example.artopia.feature.home.contract

import androidx.compose.runtime.Immutable
import com.example.artopia.R
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.domain.model.Category
import com.example.artopia.ui.components.dialog.ArtopiaDialogState

enum class HomeTab {
    EXPLORE,
    LIVE_BIDS,
    LIST,
    STUDIO,
    PROFILE
}

val defaultCategories = listOf(
    Category("paintings", R.string.category_paintings),
    Category("sculptures", R.string.category_sculptures),
    Category("digital_art", R.string.category_digital_art),
    Category("crafts", R.string.category_crafts),
    Category("photography", R.string.category_photography)
)

@Immutable
data class HomeUiState(
    val userName: String = "Alex Nova",
    val userAvatarUrl: String? = null,
    val unreadNotifications: Int = 1,
    val categories: List<Category> = defaultCategories,
    val selectedCategoryId: String? = null,
    val trendingAuctions: List<AuctionItem> = emptyList(),
    val selectedTab: HomeTab = HomeTab.EXPLORE,
    val isLoading: Boolean = false,
    val dialogState: ArtopiaDialogState = ArtopiaDialogState()
) {
    val filteredAuctions: List<AuctionItem>
        get() = if (selectedCategoryId.isNullOrBlank()) {
            trendingAuctions
        } else {
            trendingAuctions.filter { auction ->
                auction.categoryId.equals(selectedCategoryId, ignoreCase = true)
            }
        }
}

sealed interface HomeIntent {
    data class OnCategorySelected(val categoryId: String) : HomeIntent
    data class OnAuctionClicked(val auctionId: String) : HomeIntent
    data class OnToggleFavorite(val auctionId: String) : HomeIntent
    data class OnTabSelected(val tab: HomeTab) : HomeIntent
    data object OnNotificationClicked : HomeIntent
    data object OnSearchClicked : HomeIntent
    data object OnSeeAllCategoriesClicked : HomeIntent
    data object OnSeeAllAuctionsClicked : HomeIntent
    data object OnReloadClicked : HomeIntent
    data object OnDismissDialog : HomeIntent
}

sealed interface HomeUiEffect {
    data class NavigateToAuctionDetail(val auctionId: String) : HomeUiEffect
}
