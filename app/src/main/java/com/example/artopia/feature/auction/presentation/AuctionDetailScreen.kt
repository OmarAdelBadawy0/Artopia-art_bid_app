package com.example.artopia.feature.auction.presentation

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.feature.auction.contract.AuctionIntent
import com.example.artopia.feature.auction.contract.AuctionUiEffect
import com.example.artopia.feature.auction.contract.AuctionUiState
import com.example.artopia.feature.auction.presentation.components.ArtworkSection
import com.example.artopia.feature.auction.presentation.components.AuctionBottomActionBar
import com.example.artopia.feature.auction.presentation.components.AuctionCountdownPill
import com.example.artopia.feature.auction.presentation.components.AuctionDetailSkeletonLoading
import com.example.artopia.feature.auction.presentation.components.AuctionDetailTopBar
import com.example.artopia.feature.auction.presentation.components.BidBottomSheet
import com.example.artopia.feature.auction.presentation.components.BidHistorySection
import com.example.artopia.feature.auction.presentation.components.BidProgressCard
import com.example.artopia.ui.components.dialog.ArtopiaDialogType
import com.example.artopia.ui.components.dialog.ArtopiaMessageDialog
import com.example.artopia.ui.theme.ArtopiaTheme
import com.example.artopia.ui.theme.artopiaColors
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AuctionDetailScreen(
    modifier: Modifier = Modifier,
    onBackClicked: () -> Unit = {},
    viewModel: AuctionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                AuctionUiEffect.NavigateBack -> onBackClicked()
                is AuctionUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AuctionDetailContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun AuctionDetailContent(
    uiState: AuctionUiState,
    onIntent: (AuctionIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors
    val auction = uiState.auction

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
            // Top Navigation Bar Component
            AuctionDetailTopBar(
                onBackClick = { onIntent(AuctionIntent.OnBackClicked) },
                onShareClick = { onIntent(AuctionIntent.OnShareClicked) }
            )

            if (uiState.isLoading && auction == null) {
                AuctionDetailSkeletonLoading(modifier = Modifier.weight(1f))
            } else if (auction == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ErrorOutline,
                            contentDescription = null,
                            tint = customColors.brandGoldDark,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = uiState.errorMessage ?: "Auction Not Found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = customColors.goldenButtonGradient
                                    )
                                )
                                .clickable { onIntent(AuctionIntent.OnRetryClicked) }
                                .padding(horizontal = 24.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Retry",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            } else {
                // Scrollable Main Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 90.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Framed Artwork Main View & Metadata Component
                    ArtworkSection(auction = auction)

                    Spacer(modifier = Modifier.height(18.dp))

                    // Live Auction Red Pill Badge with Countdown Component
                    if (auction.isLive) {
                        AuctionCountdownPill(
                            formattedTime = uiState.formattedRemainingTime,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Estimate vs Current Bid Range Slider Card Component
                    BidProgressCard(
                        auction = auction,
                        progressFraction = uiState.progressFraction
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Recent Bid History List Component
                    BidHistorySection(bidHistory = uiState.bidHistory)
                }

                // Bottom Action Bar Component ("Place your Bid" + Price)
                AuctionBottomActionBar(
                    currentBid = auction.currentBid,
                    onPlaceBidClick = { onIntent(AuctionIntent.OnOpenBidSheet) }
                )
            }
        }

        // Place Your Bid Modal Bottom Sheet
        if (uiState.isBidSheetVisible && auction != null) {
            BidBottomSheet(
                uiState = uiState,
                onIntent = onIntent
            )
        }

        // Situation A Dialog: Bid Exceeds Maximum Price
        if (uiState.isBidExceedsMaxDialogVisible) {
            ArtopiaMessageDialog(
                title = "Maximum Price Reached",
                message = "Your bid exceeds the maximum auction price of $${uiState.maxPriceForDialog.toInt()}. Use the Buy Now option to purchase this artwork.",
                dialogType = ArtopiaDialogType.AUCTION,
                primaryButtonText = "Buy Now",
                onPrimaryButtonClick = { onIntent(AuctionIntent.OnBuyNowClicked) },
                secondaryButtonText = "Cancel",
                onSecondaryButtonClick = { onIntent(AuctionIntent.OnDismissBidExceedsMaxDialog) },
                onDismissRequest = { onIntent(AuctionIntent.OnDismissBidExceedsMaxDialog) }
            )
        }
    }
}

private val previewAuction = AuctionItem(
    id = "golden-tide",
    title = "Golden Tide",
    artist = "Elena Marquez",
    year = "2025",
    medium = "Original 1/1 Oil on Linen",
    currentBid = 700.0,
    estimatedMin = 800.0,
    estimatedMax = 1200.0,
    remainingTime = "50:45",
    remainingSeconds = 3045,
    isLive = true,
    isFavorite = true,
    categoryId = "paintings"
)

@Preview(name = "Auction Detail Content (Light)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun AuctionDetailContentLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        AuctionDetailContent(
            uiState = AuctionUiState(auction = previewAuction),
            onIntent = {}
        )
    }
}

@Preview(name = "Auction Detail Content (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun AuctionDetailContentDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        AuctionDetailContent(
            uiState = AuctionUiState(auction = previewAuction),
            onIntent = {}
        )
    }
}
