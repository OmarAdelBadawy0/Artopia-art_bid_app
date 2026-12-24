package com.example.artopia.feature.profile.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.artopia.R

@Composable
fun ProfileMenuSection(
    onMyOrdersClick: () -> Unit,
    onMyBidsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onHelpClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ProfileMenuItem(
            icon = Icons.Outlined.ShoppingBag,
            title = stringResource(id = R.string.menu_my_orders),
            subtitle = stringResource(id = R.string.menu_my_orders_sub),
            onClick = onMyOrdersClick
        )
        ProfileMenuItem(
            icon = Icons.Outlined.Gavel,
            title = stringResource(id = R.string.menu_my_bids),
            subtitle = stringResource(id = R.string.menu_my_bids_sub),
            onClick = onMyBidsClick
        )
        ProfileMenuItem(
            icon = Icons.Outlined.Settings,
            title = stringResource(id = R.string.menu_settings),
            subtitle = stringResource(id = R.string.menu_settings_sub),
            onClick = onSettingsClick
        )
        ProfileMenuItem(
            icon = Icons.Outlined.HeadsetMic,
            title = stringResource(id = R.string.menu_help),
            subtitle = stringResource(id = R.string.menu_help_sub),
            onClick = onHelpClick
        )
    }
}
