package com.example.artopia.feature.auction.presentation

import android.widget.Toast
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.artopia.R
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.auction.contract.AuctionIntent
import com.example.artopia.feature.auction.contract.AuctionUiEffect
import com.example.artopia.feature.auction.contract.AuctionUiState
import com.example.artopia.feature.auction.presentation.components.BidBottomSheet
import com.example.artopia.feature.home.domain.BidHistory
import com.example.artopia.ui.theme.ArtopiaTheme
import com.example.artopia.ui.theme.artopiaColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AuctionDetailScreen(
    modifier: Modifier = Modifier,
    onBackClicked: () -> Unit = {},
    viewModel: AuctionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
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

    AuctionDetailContainer(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@Composable
fun AuctionDetailContainer(
    uiState: AuctionUiState,
    onIntent: (AuctionIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors
    val auction = uiState.auction

    // Live Countdown Timer (hh:mm:ss)
    var remainingSeconds by remember(auction.remainingTime) {
        mutableIntStateOf(parseRemainingSeconds(auction.remainingTime))
    }

    LaunchedEffect(remainingSeconds) {
        if (remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        }
    }

    val liveFormattedTime = formatCountdownSeconds(remainingSeconds)

    // Range Slider Progress from ViewModel's progressFraction
    val animatedProgressFraction by animateFloatAsState(
        targetValue = uiState.progressFraction,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "BidProgressFraction"
    )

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
            // Top Navigation Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onIntent(AuctionIntent.OnBackClicked) },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(id = R.string.nav_back_desc),
                        tint = colorScheme.onSurface
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconButton(
                        onClick = { onIntent(AuctionIntent.OnShareClicked) },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = stringResource(id = R.string.share_desc),
                            tint = colorScheme.onSurface
                        )
                    }

                    IconButton(
                        onClick = { },
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreHoriz,
                            contentDescription = stringResource(id = R.string.options_desc),
                            tint = colorScheme.onSurface
                        )
                    }
                }
            }

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 90.dp)
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Framed Artwork Main View
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        .border(6.dp, customColors.brandGold, RoundedCornerShape(20.dp))
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = auction.imageRes),
                        contentDescription = auction.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Live Auction Red Pill Badge with hh:mm:ss Countdown
                if (auction.isLive) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f))
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.error)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(id = R.string.live_auction).uppercase() + "  ·  " + liveFormattedTime,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Title & Details
                Text(
                    text = auction.title,
                    fontSize = 32.sp,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${auction.artist}  ·  ${auction.year}  ·  ${auction.medium}",
                    fontSize = 14.sp,
                    color = colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Estimate vs Current Bid Card (Interactive Range Slider from Start Price to Buyout Price)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.45f))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(id = R.string.start_price_label),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$${auction.estimatedMin.toInt()}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onSurface
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(id = R.string.current_bid_label),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$${auction.currentBid.toInt()}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = customColors.brandGoldDark
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = stringResource(id = R.string.buyout_price_label),
                                fontSize = 12.sp,
                                color = colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$${auction.estimatedMax.toInt()}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = customColors.brandGold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Interactive Animated Range Slider Track
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        val widthPx = constraints.maxWidth.toFloat()
                        val thumbSizeDp = 16.dp
                        val thumbRadiusPx = with(LocalDensity.current) { (thumbSizeDp / 2).toPx() }
                        val activeWidthFraction = animatedProgressFraction.coerceIn(0.01f, 1f)

                        // Track Background
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(colorScheme.onSurface.copy(alpha = 0.15f))
                        )

                        // Active Golden Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(activeWidthFraction)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(customColors.brandGold, customColors.brandGoldDark)
                                    )
                                )
                        )

                        // Golden Thumb Circle moving dynamically to current bid
                        val thumbOffsetPx = (widthPx * animatedProgressFraction - thumbRadiusPx).coerceIn(0f, widthPx - thumbRadiusPx * 2)

                        Box(
                            modifier = Modifier
                                .offset { IntOffset(thumbOffsetPx.roundToInt(), 0) }
                                .size(thumbSizeDp)
                                .clip(CircleShape)
                                .background(customColors.brandGold)
                                .border(2.dp, colorScheme.surface, CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Recent Bids List
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    uiState.bidHistory.forEach { bid ->
                        BidHistoryRow(bid = bid)
                    }
                }
            }

            // Bottom Action Bar ("Place your Bid" + Current Price)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(elevation = 10.dp, shape = RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .background(colorScheme.surfaceVariant.copy(alpha = 0.95f))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .shadow(elevation = 4.dp, shape = RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = customColors.goldenButtonGradient
                                )
                            )
                            .clickable { onIntent(AuctionIntent.OnOpenBidSheet) }
                            .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(id = R.string.place_your_bid_btn),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = "$${auction.currentBid.toInt()}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )
                }
            }
        }

        // Place Your Bid Modal Bottom Sheet
        if (uiState.isBidSheetVisible) {
            BidBottomSheet(
                uiState = uiState,
                onIntent = onIntent
            )
        }
    }
}

private fun parseRemainingSeconds(timeStr: String): Int {
    if (timeStr.isBlank()) return 3045

    if (timeStr.contains(":")) {
        val parts = timeStr.split(":").mapNotNull { it.trim().toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> 3045
        }
    }

    var totalSec = 0
    val hourMatch = Regex("(\\d+)\\s*h").find(timeStr)
    val minMatch = Regex("(\\d+)\\s*m").find(timeStr)
    val secMatch = Regex("(\\d+)\\s*s").find(timeStr)

    if (hourMatch != null) totalSec += (hourMatch.groupValues[1].toIntOrNull() ?: 0) * 3600
    if (minMatch != null) totalSec += (minMatch.groupValues[1].toIntOrNull() ?: 0) * 60
    if (secMatch != null) totalSec += (secMatch.groupValues[1].toIntOrNull() ?: 0)

    return if (totalSec > 0) totalSec else 3045
}

private fun formatCountdownSeconds(totalSeconds: Int): String {
    val sec = totalSeconds.coerceAtLeast(0)
    val h = sec / 3600
    val m = (sec % 3600) / 60
    val s = sec % 60
    return String.format(Locale.getDefault(), "%02dh %02dm %02ds", h, m, s)
}

@Composable
private fun BidHistoryRow(bid: BidHistory) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(colorScheme.surfaceVariant.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = bid.userName.take(1),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            val youText = stringResource(id = R.string.you_suffix)
            val displayName = if (bid.userName.contains("(You)")) {
                bid.userName.replace("(You)", youText)
            } else {
                bid.userName
            }

            Text(
                text = "$displayName  ·  ${bid.timeAgo}",
                fontSize = 14.sp,
                color = colorScheme.onSurfaceVariant
            )
        }

        Text(
            text = "$${bid.amount.toInt()}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onSurface
        )
    }
}

@Preview(name = "Auction Detail Screen (Light)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun AuctionDetailLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        AuctionDetailContainer(
            uiState = AuctionUiState(),
            onIntent = {}
        )
    }
}

@Preview(name = "Auction Detail Screen (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun AuctionDetailDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        AuctionDetailContainer(
            uiState = AuctionUiState(),
            onIntent = {}
        )
    }
}
