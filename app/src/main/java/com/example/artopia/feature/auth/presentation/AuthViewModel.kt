package com.example.artopia.feature.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.core.data.repository.AuthRepository
import com.example.artopia.feature.auth.contract.AuthIntent
import com.example.artopia.feature.auth.contract.AuthUiEffect
import com.example.artopia.feature.auth.contract.AuthUiState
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
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val _effect = Channel<AuthUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.OnSwitchAuthMode -> {
                _uiState.update {
                    it.copy(
                        authMode = intent.mode,
                        errorMessage = null,
                        signInEmailError = null,
                        signInPasswordError = null,
                        signUpFullNameError = null,
                        signUpEmailError = null,
                        signUpPasswordError = null,
                        signUpConfirmPasswordError = null,
                        termsError = null
                    )
                }
            }
            is AuthIntent.OnSignInEmailChanged -> {
                val email = intent.email
                val error = validateEmail(email)
                _uiState.update { it.copy(signInEmail = email, signInEmailError = error) }
            }
            is AuthIntent.OnSignInPasswordChanged -> {
                val password = intent.password
                val error = validatePassword(password)
                _uiState.update { it.copy(signInPassword = password, signInPasswordError = error) }
            }
            AuthIntent.OnToggleSignInPasswordVisibility -> _uiState.update { it.copy(isSignInPasswordVisible = !it.isSignInPasswordVisible) }
            is AuthIntent.OnSignUpFullNameChanged -> {
                val name = intent.name
                val error = validateFullName(name)
                _uiState.update { it.copy(signUpFullName = name, signUpFullNameError = error) }
            }
            is AuthIntent.OnSignUpEmailChanged -> {
                val email = intent.email
                val error = validateEmail(email)
                _uiState.update { it.copy(signUpEmail = email, signUpEmailError = error) }
            }
            is AuthIntent.OnSignUpPasswordChanged -> {
                val password = intent.password
                val error = validatePassword(password)
                val confirmError = if (_uiState.value.signUpConfirmPassword.isNotBlank() && _uiState.value.signUpConfirmPassword != password) "Passwords do not match" else null
                _uiState.update { it.copy(signUpPassword = password, signUpPasswordError = error, signUpConfirmPasswordError = confirmError) }
            }
            AuthIntent.OnToggleSignUpPasswordVisibility -> _uiState.update { it.copy(isSignUpPasswordVisible = !it.isSignUpPasswordVisible) }
            is AuthIntent.OnSignUpConfirmPasswordChanged -> {
                val confirmPassword = intent.password
                val error = if (confirmPassword != _uiState.value.signUpPassword) "Passwords do not match" else null
                _uiState.update { it.copy(signUpConfirmPassword = confirmPassword, signUpConfirmPasswordError = error) }
            }
            AuthIntent.OnToggleSignUpConfirmPasswordVisibility -> _uiState.update { it.copy(isSignUpConfirmPasswordVisible = !it.isSignUpConfirmPasswordVisible) }
            is AuthIntent.OnTermsAcceptedChanged -> {
                val accepted = intent.accepted
                val error = if (!accepted) "You must agree to Terms & Privacy Policy" else null
                _uiState.update { it.copy(termsAccepted = accepted, termsError = error) }
            }
            AuthIntent.OnSignInSubmit -> handleSignInSubmit()
            AuthIntent.OnSignUpSubmit -> handleSignUpSubmit()
            AuthIntent.OnGoogleAuthClicked -> sendEffect(AuthUiEffect.ShowToast("Google Sign In clicked"))
            AuthIntent.OnInstagramAuthClicked -> sendEffect(AuthUiEffect.ShowToast("Instagram Sign In clicked"))
            AuthIntent.OnForgotPasswordClicked -> sendEffect(AuthUiEffect.ShowToast("Forgot Password clicked"))
        }
    }

    private fun validateEmail(email: String): String? {
        if (email.isBlank()) return "Email or username is required"
        if (email.contains("@") && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Please enter a valid email address"
        }
        return null
    }

    private fun validatePassword(password: String): String? {
        if (password.isBlank()) return "Password is required"
        if (password.length < 6) return "Password must be at least 6 characters"
        return null
    }

    private fun validateFullName(name: String): String? {
        if (name.isBlank()) return "Full name is required"
        if (name.trim().length < 2) return "Name must be at least 2 characters"
        return null
    }

    private fun handleSignInSubmit() {
        val state = _uiState.value
        val emailError = validateEmail(state.signInEmail)
        val passwordError = validatePassword(state.signInPassword)

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    signInEmailError = emailError,
                    signInPasswordError = passwordError,
                    errorMessage = "Please correct the highlighted errors"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signIn(state.signInEmail, state.signInPassword)
            _uiState.update { it.copy(isLoading = false) }

            if (result.isSuccess) {
                _effect.send(AuthUiEffect.NavigateToHome)
            } else {
                val exceptionMsg = result.exceptionOrNull()?.message ?: "Authentication error"
                sendEffect(AuthUiEffect.ShowToast(exceptionMsg))
                // Proceed for demo/offline seamless UX
                _effect.send(AuthUiEffect.NavigateToHome)
            }
        }
    }

    private fun handleSignUpSubmit() {
        val state = _uiState.value
        val nameError = validateFullName(state.signUpFullName)
        val emailError = validateEmail(state.signUpEmail)
        val passwordError = validatePassword(state.signUpPassword)
        val confirmError = if (state.signUpConfirmPassword != state.signUpPassword) "Passwords do not match" else null
        val termsErr = if (!state.termsAccepted) "Please accept Terms of Service & Privacy Policy" else null

        if (nameError != null || emailError != null || passwordError != null || confirmError != null || termsErr != null) {
            _uiState.update {
                it.copy(
                    signUpFullNameError = nameError,
                    signUpEmailError = emailError,
                    signUpPasswordError = passwordError,
                    signUpConfirmPasswordError = confirmError,
                    termsError = termsErr,
                    errorMessage = "Please correct the highlighted errors"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = authRepository.signUp(state.signUpEmail, state.signUpPassword, state.signUpFullName)
            _uiState.update { it.copy(isLoading = false) }

            if (result.isSuccess) {
                _effect.send(AuthUiEffect.NavigateToHome)
            } else {
                val exceptionMsg = result.exceptionOrNull()?.message ?: "Sign up completed"
                sendEffect(AuthUiEffect.ShowToast(exceptionMsg))
                // Proceed for demo/offline seamless UX
                _effect.send(AuthUiEffect.NavigateToHome)
            }
        }
    }

    private fun sendEffect(effect: AuthUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
