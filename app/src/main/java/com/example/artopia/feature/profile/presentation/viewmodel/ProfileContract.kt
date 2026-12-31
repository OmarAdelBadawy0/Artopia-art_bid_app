package com.example.artopia.feature.profile.presentation.viewmodel

import androidx.compose.runtime.Immutable
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.profile.domain.model.UserProfile

@Immutable
data class ProfileUiState(
    val profile: UserProfile? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isEditProfileSheetVisible: Boolean = false,
    val editName: String = "",
    val editBio: String = "",
    val isSavingProfile: Boolean = false,
    val isSettingsSheetVisible: Boolean = false,
    val selectedTheme: AppTheme = AppTheme.SYSTEM,
    val selectedLanguage: AppLanguage = AppLanguage.SYSTEM
)

sealed interface ProfileIntent {
    data object OnRetryClicked : ProfileIntent
    data object OnReloadClicked : ProfileIntent
    data object OnOpenEditProfileSheet : ProfileIntent
    data object OnDismissEditProfileSheet : ProfileIntent
    data class OnEditNameChanged(val name: String) : ProfileIntent
    data class OnEditBioChanged(val bio: String) : ProfileIntent
    data object OnSaveProfileSubmit : ProfileIntent
    data object OnOpenSettingsSheet : ProfileIntent
    data object OnDismissSettingsSheet : ProfileIntent
    data class OnThemeSelected(val theme: AppTheme) : ProfileIntent
    data class OnLanguageSelected(val language: AppLanguage) : ProfileIntent
    data object OnMyOrdersClicked : ProfileIntent
    data object OnMyBidsClicked : ProfileIntent
    data object OnSettingsClicked : ProfileIntent
    data object OnHelpClicked : ProfileIntent
}

sealed interface ProfileEffect {
    data class ShowToast(val message: String) : ProfileEffect
}
