package com.example.artopia.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.feature.home.contract.HomeTab
import com.example.artopia.ui.theme.artopiaClickable
import com.example.artopia.ui.theme.artopiaColors

@Composable
fun HomeBottomNavigation(
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .shadow(elevation = 12.dp, shape = RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(colorScheme.surfaceVariant.copy(alpha = 0.95f))
            .padding(vertical = 10.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavItem(
                tab = HomeTab.EXPLORE,
                selected = selectedTab == HomeTab.EXPLORE,
                icon = Icons.Outlined.Explore,
                labelRes = R.string.nav_explore,
                onClick = { onTabSelected(HomeTab.EXPLORE) }
            )
            NavItem(
                tab = HomeTab.LIVE_BIDS,
                selected = selectedTab == HomeTab.LIVE_BIDS,
                icon = Icons.Outlined.Gavel,
                labelRes = R.string.nav_live_bids,
                onClick = { onTabSelected(HomeTab.LIVE_BIDS) }
            )
            NavItem(
                tab = HomeTab.LIST,
                selected = selectedTab == HomeTab.LIST,
                icon = Icons.AutoMirrored.Outlined.FormatListBulleted,
                labelRes = R.string.nav_list,
                onClick = { onTabSelected(HomeTab.LIST) }
            )
            NavItem(
                tab = HomeTab.STUDIO,
                selected = selectedTab == HomeTab.STUDIO,
                icon = Icons.Outlined.Palette,
                labelRes = R.string.nav_studio,
                onClick = { onTabSelected(HomeTab.STUDIO) }
            )
            NavItem(
                tab = HomeTab.PROFILE,
                selected = selectedTab == HomeTab.PROFILE,
                icon = Icons.Outlined.Person,
                labelRes = R.string.nav_profile,
                onClick = { onTabSelected(HomeTab.PROFILE) }
            )
        }
    }
}

@Composable
private fun NavItem(
    tab: HomeTab,
    selected: Boolean,
    icon: ImageVector,
    labelRes: Int,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

    val activeColor = customColors.brandGoldDark
    val inactiveColor = colorScheme.onSurfaceVariant.copy(alpha = 0.7f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(CircleShape)
            .artopiaClickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (selected) activeColor.copy(alpha = 0.15f) else androidx.compose.ui.graphics.Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(id = labelRes),
                tint = if (selected) activeColor else inactiveColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = stringResource(id = labelRes),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) activeColor else inactiveColor
        )
    }
}
