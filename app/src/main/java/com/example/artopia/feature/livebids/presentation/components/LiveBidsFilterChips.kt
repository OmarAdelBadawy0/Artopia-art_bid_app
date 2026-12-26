package com.example.artopia.feature.livebids.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.artopia.R
import com.example.artopia.feature.livebids.domain.usecase.LiveBidFilter

@Composable
fun LiveBidsFilterChips(
    selectedFilter: LiveBidFilter,
    onFilterSelected: (LiveBidFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilterChip(
            label = stringResource(id = R.string.filter_all),
            isSelected = selectedFilter == LiveBidFilter.ALL,
            onClick = { onFilterSelected(LiveBidFilter.ALL) }
        )
        FilterChip(
            label = stringResource(id = R.string.filter_ending_soon),
            isSelected = selectedFilter == LiveBidFilter.ENDING_SOON,
            onClick = { onFilterSelected(LiveBidFilter.ENDING_SOON) }
        )
        FilterChip(
            label = stringResource(id = R.string.filter_my_bids),
            isSelected = selectedFilter == LiveBidFilter.MY_BIDS,
            onClick = { onFilterSelected(LiveBidFilter.MY_BIDS) }
        )
    }
}
