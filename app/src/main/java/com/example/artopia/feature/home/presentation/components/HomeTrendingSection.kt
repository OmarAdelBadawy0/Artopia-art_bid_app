package com.example.artopia.feature.home.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.domain.model.AuctionItem

@Composable
fun HomeTrendingSection(
    auctions: List<AuctionItem>,
    onAuctionClick: (String) -> Unit,
    onFavoriteToggle: (String) -> Unit,
    onSeeAllAuctionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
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
                modifier = Modifier.clickable(onClick = onSeeAllAuctionsClick)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (auctions.isEmpty()) {
            HomeEmptyCategoryCard()
        } else {
            val evenItems = auctions.filterIndexed { index, _ -> index % 2 == 0 }
            val oddItems = auctions.filterIndexed { index, _ -> index % 2 == 1 }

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
                            onCardClick = { onAuctionClick(auction.id) },
                            onFavoriteToggle = { onFavoriteToggle(auction.id) },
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
                            onCardClick = { onAuctionClick(auction.id) },
                            onFavoriteToggle = { onFavoriteToggle(auction.id) },
                            height = cardHeight
                        )
                    }
                }
            }
        }
    }
}
