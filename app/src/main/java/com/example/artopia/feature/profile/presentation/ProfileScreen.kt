package com.example.artopia.feature.profile.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.profile.domain.model.UserProfile
import com.example.artopia.feature.profile.presentation.components.EditProfileBottomSheet
import com.example.artopia.feature.profile.presentation.components.ProfileEmptyState
import com.example.artopia.feature.profile.presentation.components.ProfileHeader
import com.example.artopia.feature.profile.presentation.components.ProfileIdentity
import com.example.artopia.feature.profile.presentation.components.ProfileMenuSection
import com.example.artopia.feature.profile.presentation.components.ProfileSkeletonLoading
import com.example.artopia.feature.profile.presentation.components.ProfileStatisticsSection
import com.example.artopia.feature.profile.presentation.components.SettingsBottomSheet
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileEffect
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileIntent
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileUiState
import com.example.artopia.feature.profile.presentation.viewmodel.ProfileViewModel
import com.example.artopia.ui.theme.ArtopiaTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    isTabReselected: Boolean = false,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(isTabReselected) {
        if (isTabReselected) {
            viewModel.onIntent(ProfileIntent.OnReloadClicked)
        }
    }

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is ProfileEffect.ShowToast -> Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    ProfileContent(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile

    if (uiState.isLoading && profile == null) {
        ProfileSkeletonLoading(modifier = modifier)
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            PullToRefreshBox(
                isRefreshing = uiState.isLoading,
                onRefresh = { onIntent(ProfileIntent.OnReloadClicked) },
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    if (profile != null) {
                        ProfileHeader(
                            avatarUrl = profile.avatarUrl,
                            onEditProfileClick = { onIntent(ProfileIntent.OnOpenEditProfileSheet) }
                        )

                        ProfileIdentity(profile = profile)

                        ProfileStatisticsSection(profile = profile)

                        ProfileMenuSection(
                            onMyOrdersClick = { onIntent(ProfileIntent.OnMyOrdersClicked) },
                            onMyBidsClick = { onIntent(ProfileIntent.OnMyBidsClicked) },
                            onSettingsClick = { onIntent(ProfileIntent.OnOpenSettingsSheet) },
                            onHelpClick = { onIntent(ProfileIntent.OnHelpClicked) }
                        )
                    } else {
                        ProfileEmptyState(
                            onRetryClick = { onIntent(ProfileIntent.OnRetryClicked) }
                        )
                    }
                }
            }

            if (uiState.isEditProfileSheetVisible) {
                EditProfileBottomSheet(
                    uiState = uiState,
                    onIntent = onIntent
                )
            }

            if (uiState.isSettingsSheetVisible) {
                SettingsBottomSheet(
                    uiState = uiState,
                    onIntent = onIntent
                )
            }
        }
    }
}

@Preview(name = "Profile Content (Light)")
@Composable
private fun ProfileContentLightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        ProfileContent(
            uiState = ProfileUiState(
                profile = UserProfile(
                    id = "1",
                    name = "Omar Adel",
                    handle = "@omaradel",
                    bio = "Art collector, sculptor & painter based in Alexandria. Exploring classical forms & contemporary textures.",
                    isVerified = true,
                    artworksCount = 24,
                    followersCount = 1200,
                    bidsCount = 28
                )
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "Profile Content (Dark)")
@Composable
private fun ProfileContentDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        ProfileContent(
            uiState = ProfileUiState(
                profile = UserProfile(
                    id = "1",
                    name = "Omar Adel",
                    handle = "@omaradel",
                    bio = "Art collector, sculptor & painter based in Alexandria. Exploring classical forms & contemporary textures.",
                    isVerified = true,
                    artworksCount = 24,
                    followersCount = 1200,
                    bidsCount = 28
                )
            ),
            onIntent = {}
        )
    }
}
