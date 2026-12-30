package com.example.artopia.feature.list.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.feature.list.domain.model.PaidArtwork

@Composable
fun PaidArtworksSection(
    paidArtworks: List<PaidArtwork>,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.paid_artworks),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(id = R.string.subtitle_paid_artworks),
            fontSize = 13.sp,
            color = colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (paidArtworks.isEmpty()) {
            EmptyStateCard(
                icon = Icons.Outlined.ShoppingBag,
                title = stringResource(id = R.string.empty_paid_artworks_title),
                subtitle = stringResource(id = R.string.empty_paid_artworks_sub)
            )
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = paidArtworks,
                    key = { it.id }
                ) { item ->
                    PaidArtworkCard(item = item)
                }
            }
        }
    }
}
