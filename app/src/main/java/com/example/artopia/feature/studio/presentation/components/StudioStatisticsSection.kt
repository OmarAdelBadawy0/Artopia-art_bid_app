package com.example.artopia.feature.studio.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.People
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.artopia.R

@Composable
fun StudioStatisticsSection(
    totalArtworksCount: Int,
    totalSales: String,
    followersCount: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StatCard(
            icon = Icons.Outlined.Image,
            title = stringResource(id = R.string.total_artworks),
            value = "$totalArtworksCount Items",
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Outlined.BarChart,
            title = stringResource(id = R.string.total_sales),
            value = totalSales,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            icon = Icons.Outlined.People,
            title = stringResource(id = R.string.followers),
            value = followersCount,
            modifier = Modifier.weight(1f)
        )
    }
}
