package com.example.artopia.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.auth.contract.AuthIntent
import com.example.artopia.feature.auth.contract.AuthMode
import com.example.artopia.feature.auth.contract.AuthUiEffect
import com.example.artopia.feature.auth.contract.AuthUiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effect = Channel<AuthUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.OnSwitchAuthMode -> _uiState.update { it.copy(authMode = intent.mode, errorMessage = null) }
            is AuthIntent.OnSignInEmailChanged -> _uiState.update { it.copy(signInEmail = intent.email) }
            is AuthIntent.OnSignInPasswordChanged -> _uiState.update { it.copy(signInPassword = intent.password) }
            AuthIntent.OnToggleSignInPasswordVisibility -> _uiState.update { it.copy(isSignInPasswordVisible = !it.isSignInPasswordVisible) }
            is AuthIntent.OnSignUpFullNameChanged -> _uiState.update { it.copy(signUpFullName = intent.name) }
            is AuthIntent.OnSignUpEmailChanged -> _uiState.update { it.copy(signUpEmail = intent.email) }
            is AuthIntent.OnSignUpPasswordChanged -> _uiState.update { it.copy(signUpPassword = intent.password) }
            AuthIntent.OnToggleSignUpPasswordVisibility -> _uiState.update { it.copy(isSignUpPasswordVisible = !it.isSignUpPasswordVisible) }
            is AuthIntent.OnSignUpConfirmPasswordChanged -> _uiState.update { it.copy(signUpConfirmPassword = intent.password) }
            AuthIntent.OnToggleSignUpConfirmPasswordVisibility -> _uiState.update { it.copy(isSignUpConfirmPasswordVisible = !it.isSignUpConfirmPasswordVisible) }
            is AuthIntent.OnTermsAcceptedChanged -> _uiState.update { it.copy(termsAccepted = intent.accepted) }
            AuthIntent.OnSignInSubmit -> handleSignInSubmit()
            AuthIntent.OnSignUpSubmit -> handleSignUpSubmit()
            AuthIntent.OnGoogleAuthClicked -> sendEffect(AuthUiEffect.ShowToast("Google Sign In clicked"))
            AuthIntent.OnInstagramAuthClicked -> sendEffect(AuthUiEffect.ShowToast("Instagram Sign In clicked"))
            AuthIntent.OnForgotPasswordClicked -> sendEffect(AuthUiEffect.ShowToast("Forgot Password clicked"))
        }
    }

    private fun handleSignInSubmit() {
        val state = _uiState.value
        if (state.signInEmail.isBlank() || state.signInPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all fields") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            delay(1000)
            _uiState.update { it.copy(isLoading = false) }
            _effect.send(AuthUiEffect.NavigateToHome)
        }
    }

    private fun handleSignUpSubmit() {
        val state = _uiState.value
        if (state.signUpFullName.isBlank() || state.signUpEmail.isBlank() || state.signUpPassword.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please fill in all required fields") }
            return
        }
        if (state.signUpPassword != state.signUpConfirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match") }
            return
        }
        if (!state.termsAccepted) {
            _uiState.update { it.copy(errorMessage = "Please accept Terms & Privacy Policy") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            delay(1000)
            _uiState.update { it.copy(isLoading = false) }
            _effect.send(AuthUiEffect.NavigateToHome)
        }
    }

    private fun sendEffect(effect: AuthUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
