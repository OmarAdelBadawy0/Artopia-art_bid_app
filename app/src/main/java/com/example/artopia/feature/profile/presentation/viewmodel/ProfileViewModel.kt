package com.example.artopia.feature.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.core.preferences.UserPreferencesRepository
import com.example.artopia.feature.profile.domain.usecase.GetUserProfileUseCase
import com.example.artopia.feature.profile.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _effect = Channel<ProfileEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadData()
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            userPreferencesRepository.userThemeFlow.collect { theme ->
                _uiState.update { it.copy(selectedTheme = theme) }
            }
        }
        viewModelScope.launch {
            userPreferencesRepository.userLanguageFlow.collect { language ->
                _uiState.update { it.copy(selectedLanguage = language) }
            }
        }
    }

    fun onIntent(intent: ProfileIntent) {
        when (intent) {
            ProfileIntent.OnRetryClicked, ProfileIntent.OnReloadClicked -> loadData()
            ProfileIntent.OnOpenEditProfileSheet -> {
                val currentProfile = _uiState.value.profile
                _uiState.update {
                    it.copy(
                        isEditProfileSheetVisible = true,
                        editName = currentProfile?.name ?: "",
                        editBio = currentProfile?.bio ?: ""
                    )
                }
            }
            ProfileIntent.OnDismissEditProfileSheet -> {
                _uiState.update { it.copy(isEditProfileSheetVisible = false) }
            }
            is ProfileIntent.OnEditNameChanged -> {
                _uiState.update { it.copy(editName = intent.name) }
            }
            is ProfileIntent.OnEditBioChanged -> {
                _uiState.update { it.copy(editBio = intent.bio) }
            }
            ProfileIntent.OnSaveProfileSubmit -> handleSaveProfileSubmit()
            ProfileIntent.OnSettingsClicked, ProfileIntent.OnOpenSettingsSheet -> {
                _uiState.update { it.copy(isSettingsSheetVisible = true) }
            }
            ProfileIntent.OnDismissSettingsSheet -> {
                _uiState.update { it.copy(isSettingsSheetVisible = false) }
            }
            is ProfileIntent.OnThemeSelected -> {
                viewModelScope.launch {
                    userPreferencesRepository.setTheme(intent.theme)
                }
            }
            is ProfileIntent.OnLanguageSelected -> {
                viewModelScope.launch {
                    userPreferencesRepository.setLanguage(intent.language)
                }
            }
            ProfileIntent.OnMyOrdersClicked -> sendEffect(ProfileEffect.ShowToast("My Orders"))
            ProfileIntent.OnMyBidsClicked -> sendEffect(ProfileEffect.ShowToast("My Bids"))
            ProfileIntent.OnHelpClicked -> sendEffect(ProfileEffect.ShowToast("Help & Support"))
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val result = getUserProfileUseCase()
                if (result.isSuccess) {
                    _uiState.update {
                        it.copy(
                            profile = result.getOrNull(),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to load profile"
                    _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                    sendEffect(ProfileEffect.ShowToast(msg))
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An unexpected error occurred"
                _uiState.update { it.copy(errorMessage = msg, isLoading = false) }
                sendEffect(ProfileEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun handleSaveProfileSubmit() {
        val state = _uiState.value
        val nameToSave = state.editName.trim()
        val bioToSave = state.editBio.trim()

        if (nameToSave.isBlank()) {
            sendEffect(ProfileEffect.ShowToast("Name cannot be empty"))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingProfile = true) }
            try {
                val result = updateProfileUseCase(nameToSave, bioToSave)
                if (result.isSuccess) {
                    _uiState.update { current ->
                        current.copy(
                            profile = current.profile?.copy(name = nameToSave, bio = bioToSave),
                            isEditProfileSheetVisible = false,
                            isSavingProfile = false
                        )
                    }
                    sendEffect(ProfileEffect.ShowToast("Profile updated successfully!"))
                } else {
                    val msg = result.exceptionOrNull()?.message ?: "Failed to update profile"
                    sendEffect(ProfileEffect.ShowToast(msg))
                }
            } catch (e: Exception) {
                val msg = e.message ?: "An error occurred while updating profile"
                sendEffect(ProfileEffect.ShowToast(msg))
            } finally {
                _uiState.update { it.copy(isSavingProfile = false) }
            }
        }
    }

    private fun sendEffect(effect: ProfileEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
