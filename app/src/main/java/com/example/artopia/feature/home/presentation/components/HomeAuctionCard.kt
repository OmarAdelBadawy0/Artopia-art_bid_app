package com.example.artopia.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.artopia.R
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.domain.model.AuctionItem
import com.example.artopia.ui.theme.ArtopiaTheme
import com.example.artopia.ui.theme.artopiaClickable

@Composable
fun HomeAuctionCard(
    auction: AuctionItem,
    onCardClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    modifier: Modifier = Modifier,
    height: Double = 260.0
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(RoundedCornerShape(24.dp))
            .artopiaClickable(onClick = onCardClick)
    ) {
        // Background Artwork Image
        if (!auction.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(auction.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = auction.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF28231E))
            )
        }

        // Gradient overlay for contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.35f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Top Badges (Live Auction pill + Favorite heart button with zero overlap)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (auction.isLive) {
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE53935))
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(id = R.string.live_auction),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Spacer(modifier = Modifier.weight(1f, fill = false))
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Favorite Button (compact 26.dp circle container with 16.dp icon)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .artopiaClickable(onClick = onFavoriteToggle),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (auction.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Favorite",
                    tint = if (auction.isFavorite) Color(0xFFE53935) else Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Bottom Content (Title, Artist, Price & Time)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = auction.title,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = auction.artist,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.8f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${auction.currentBid.toInt()}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                if (auction.remainingTime.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = auction.remainingTime,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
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

@Preview(name = "Home Auction Card (Light)")
@Composable
private fun HomeAuctionCardLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            HomeAuctionCard(
                auction = previewAuction,
                onCardClick = {},
                onFavoriteToggle = {}
            )
        }
    }
}

@Preview(name = "Home Auction Card (Dark)")
@Composable
private fun HomeAuctionCardDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        Box(modifier = Modifier.padding(16.dp)) {
            HomeAuctionCard(
                auction = previewAuction,
                onCardClick = {},
                onFavoriteToggle = {}
            )
        }
    }
}

@Preview(name = "Home Auction Card (Non-Live)")
@Composable
private fun HomeAuctionCardNonLivePreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        Box(modifier = Modifier.padding(16.dp)) {
            HomeAuctionCard(
                auction = previewAuction.copy(isLive = false),
                onCardClick = {},
                onFavoriteToggle = {}
            )
        }
    }
}
