package com.example.artopia.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.artopia.R
import com.example.artopia.feature.profile.domain.model.UserProfile
import java.util.Locale

@Composable
fun ProfileStatisticsSection(
    profile: UserProfile,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileStatItem(
            value = profile.artworksCount.toString(),
            label = stringResource(id = R.string.stat_artworks)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(colorScheme.outline.copy(alpha = 0.3f))
        )
        ProfileStatItem(
            value = formatNumber(profile.followersCount),
            label = stringResource(id = R.string.stat_followers)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(30.dp)
                .background(colorScheme.outline.copy(alpha = 0.3f))
        )
        ProfileStatItem(
            value = profile.bidsCount.toString(),
            label = stringResource(id = R.string.stat_bids)
        )
    }
}

private fun formatNumber(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format(Locale.getDefault(), "%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}
