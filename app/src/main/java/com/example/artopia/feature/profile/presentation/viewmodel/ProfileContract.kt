package com.example.artopia.feature.profile.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.feature.profile.domain.model.UserProfile

@Immutable
data class ProfileUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface ProfileIntent {
    data object OnRetryClicked : ProfileIntent
    data object OnEditProfileClicked : ProfileIntent
    data object OnMyOrdersClicked : ProfileIntent
    data object OnMyBidsClicked : ProfileIntent
    data object OnSettingsClicked : ProfileIntent
    data object OnHelpClicked : ProfileIntent
}

sealed interface ProfileEffect {
    data class ShowToast(val message: String) : ProfileEffect
}
