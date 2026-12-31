package com.example.artopia.feature.profile.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.SettingsSuggest
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.artopia.R
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileIntent
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileUiState
import com.example.artopia.ui.theme.artopiaClickable
import com.example.artopia.ui.theme.artopiaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    uiState: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colorScheme = MaterialTheme.colorScheme

    ModalBottomSheet(
        onDismissRequest = { onIntent(ProfileIntent.OnDismissSettingsSheet) },
        sheetState = sheetState,
        containerColor = colorScheme.surface,
        contentColor = colorScheme.onSurface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp, top = 8.dp)
        ) {
            Text(
                text = stringResource(id = R.string.menu_settings),
                fontSize = 24.sp,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Section 1: App Theme
            Text(
                text = "App Theme",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            ThemeOptionItem(
                label = "System Default",
                icon = Icons.Outlined.SettingsSuggest,
                isSelected = uiState.selectedTheme == AppTheme.SYSTEM,
                onClick = { onIntent(ProfileIntent.OnThemeSelected(AppTheme.SYSTEM)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            ThemeOptionItem(
                label = "Light Theme",
                icon = Icons.Outlined.LightMode,
                isSelected = uiState.selectedTheme == AppTheme.LIGHT,
                onClick = { onIntent(ProfileIntent.OnThemeSelected(AppTheme.LIGHT)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            ThemeOptionItem(
                label = "Dark Theme",
                icon = Icons.Outlined.DarkMode,
                isSelected = uiState.selectedTheme == AppTheme.DARK,
                onClick = { onIntent(ProfileIntent.OnThemeSelected(AppTheme.DARK)) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: App Language
            Text(
                text = "Language / اللغة",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            LanguageOptionItem(
                label = "English (US)",
                icon = Icons.Outlined.Language,
                isSelected = uiState.selectedLanguage == AppLanguage.ENGLISH,
                onClick = { onIntent(ProfileIntent.OnLanguageSelected(AppLanguage.ENGLISH)) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            LanguageOptionItem(
                label = "العربية (Arabic)",
                icon = Icons.Outlined.Language,
                isSelected = uiState.selectedLanguage == AppLanguage.ARABIC,
                onClick = { onIntent(ProfileIntent.OnLanguageSelected(AppLanguage.ARABIC)) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ThemeOptionItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) customColors.brandGold.copy(alpha = 0.15f) else colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(1.dp, if (isSelected) customColors.brandGold else colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .artopiaClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) customColors.brandGoldDark else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = colorScheme.onSurface
            )
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = customColors.brandGoldDark,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LanguageOptionItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val customColors = MaterialTheme.artopiaColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) customColors.brandGold.copy(alpha = 0.15f) else colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(1.dp, if (isSelected) customColors.brandGold else colorScheme.outline.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .artopiaClickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) customColors.brandGoldDark else colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = colorScheme.onSurface
            )
        }

        if (isSelected) {
            Icon(
                imageVector = Icons.Outlined.Check,
                contentDescription = null,
                tint = customColors.brandGoldDark,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
