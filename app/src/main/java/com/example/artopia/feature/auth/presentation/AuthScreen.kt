package com.example.artopia.feature.auth.presentation

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.artopia.R
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.auth.contract.AuthIntent
import com.example.artopia.feature.auth.contract.AuthMode
import com.example.artopia.feature.auth.contract.AuthUiEffect
import com.example.artopia.feature.auth.contract.AuthUiState
import com.example.artopia.ui.theme.ArtopiaTheme
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AuthScreen(
    modifier: Modifier = Modifier,
    onNavigateToHome: () -> Unit = {},
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                AuthUiEffect.NavigateToHome -> onNavigateToHome()
                is AuthUiEffect.ShowToast -> {
                    Toast.makeText(context, effect.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    AuthContainer(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AuthContainer(
    uiState: AuthUiState,
    onIntent: (AuthIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    val bgDrawableRes = if (uiState.authMode == AuthMode.SIGN_IN) {
        R.drawable.bg_sign_in
    } else {
        R.drawable.bg_sign_up
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Creative Animated Background Transition
        Crossfade(
            targetState = bgDrawableRes,
            animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
            label = "BackgroundTransition"
        ) { drawable ->
            Image(
                painter = painterResource(id = drawable),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Scrollable Container for Form Contents
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // Creative 3D Depth & Slide Card Transition between Sign In and Sign Up
            AnimatedContent(
                targetState = uiState.authMode,
                transitionSpec = authTransition(),
                label = "AuthModeTransition",
                modifier = Modifier.fillMaxWidth()
            ) { mode ->
                when (mode) {
                    AuthMode.SIGN_IN -> {
                        SignInContent(
                            uiState = uiState,
                            onIntent = onIntent
                        )
                    }
                    AuthMode.SIGN_UP -> {
                        SignUpContent(
                            uiState = uiState,
                            onIntent = onIntent
                        )
                    }
                }
            }
        }
    }
}

private fun authTransition(): AnimatedContentTransitionScope<AuthMode>.() -> ContentTransform =
    {
        if (targetState == AuthMode.SIGN_UP) {
            (
                slideInHorizontally(tween(450)) { it } +
                    fadeIn(tween(450)) +
                    scaleIn(initialScale = 0.94f)
            ).togetherWith(
                slideOutHorizontally(tween(400)) { -it / 2 } +
                    fadeOut(tween(350)) +
                    scaleOut(targetScale = 0.94f)
            )
        } else {
            (
                slideInHorizontally(tween(450)) { -it } +
                    fadeIn(tween(450)) +
                    scaleIn(initialScale = 0.94f)
            ).togetherWith(
                slideOutHorizontally(tween(400)) { it / 2 } +
                    fadeOut(tween(350)) +
                    scaleOut(targetScale = 0.94f)
            )
        }
    }

@Preview(name = "Sign In Screen (Light)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun SignInScreenPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        AuthContainer(
            uiState = AuthUiState(authMode = AuthMode.SIGN_IN),
            onIntent = {}
        )
    }
}

@Preview(name = "Sign Up Screen (Light)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun SignUpScreenPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT) {
        AuthContainer(
            uiState = AuthUiState(authMode = AuthMode.SIGN_UP),
            onIntent = {}
        )
    }
}

@Preview(name = "Sign In Screen (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun SignInScreenDarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        AuthContainer(
            uiState = AuthUiState(authMode = AuthMode.SIGN_IN),
            onIntent = {}
        )
    }
}

@Preview(name = "Sign In Screen (Arabic RTL)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun SignInScreenArabicPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT, appLanguage = AppLanguage.ARABIC) {
        AuthContainer(
            uiState = AuthUiState(authMode = AuthMode.SIGN_IN),
            onIntent = {}
        )
    }
}
