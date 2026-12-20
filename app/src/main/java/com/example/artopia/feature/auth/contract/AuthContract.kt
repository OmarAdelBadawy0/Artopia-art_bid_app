package com.example.artopia.feature.auth.contract

import androidx.compose.runtime.Immutable

enum class AuthMode {
    SIGN_IN,
    SIGN_UP
}

@Immutable
data class AuthUiState(
    val authMode: AuthMode = AuthMode.SIGN_IN,
    val signInEmail: String = "",
    val signInEmailError: String? = null,
    val signInPassword: String = "",
    val signInPasswordError: String? = null,
    val isSignInPasswordVisible: Boolean = false,
    val signUpFullName: String = "",
    val signUpFullNameError: String? = null,
    val signUpEmail: String = "",
    val signUpEmailError: String? = null,
    val signUpPassword: String = "",
    val signUpPasswordError: String? = null,
    val isSignUpPasswordVisible: Boolean = false,
    val signUpConfirmPassword: String = "",
    val signUpConfirmPasswordError: String? = null,
    val isSignUpConfirmPasswordVisible: Boolean = false,
    val termsAccepted: Boolean = false,
    val termsError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface AuthIntent {
    data class OnSwitchAuthMode(val mode: AuthMode) : AuthIntent
    data class OnSignInEmailChanged(val email: String) : AuthIntent
    data class OnSignInPasswordChanged(val password: String) : AuthIntent
    data object OnToggleSignInPasswordVisibility : AuthIntent
    data class OnSignUpFullNameChanged(val name: String) : AuthIntent
    data class OnSignUpEmailChanged(val email: String) : AuthIntent
    data class OnSignUpPasswordChanged(val password: String) : AuthIntent
    data object OnToggleSignUpPasswordVisibility : AuthIntent
    data class OnSignUpConfirmPasswordChanged(val password: String) : AuthIntent
    data object OnToggleSignUpConfirmPasswordVisibility : AuthIntent
    data class OnTermsAcceptedChanged(val accepted: Boolean) : AuthIntent
    data object OnSignInSubmit : AuthIntent
    data object OnSignUpSubmit : AuthIntent
    data object OnGoogleAuthClicked : AuthIntent
    data object OnInstagramAuthClicked : AuthIntent
    data object OnForgotPasswordClicked : AuthIntent
}

sealed interface AuthUiEffect {
    data object NavigateToHome : AuthUiEffect
    data class ShowToast(val message: String) : AuthUiEffect
}
