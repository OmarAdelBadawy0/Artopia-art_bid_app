package com.example.artopia.feature.splashscreen.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.feature.splashscreen.presentation.contract.SplashIntent
import com.example.artopia.feature.splashscreen.presentation.contract.SplashStep
import com.example.artopia.feature.splashscreen.presentation.contract.SplashUiEffect
import com.example.artopia.feature.splashscreen.presentation.contract.SplashUiState
import com.example.artopia.feature.splashscreen.presentation.contract.defaultOnboardingPages
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.artopia.ui.theme.ArtopiaTheme
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onNavigateToHome: () -> Unit = {},
    viewModel: SplashViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(viewModel.effect) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                SplashUiEffect.NavigateToHome -> onNavigateToHome()
                is SplashUiEffect.ShowMessage -> {
                    // Handle toast or message if needed
                }
            }
        }
    }

    SplashContainer(
        uiState = uiState,
        onIntent = viewModel::onIntent,
        modifier = modifier
    )
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun SplashContainer(
    uiState: SplashUiState,
    onIntent: (SplashIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = uiState.step,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "SplashStepTransition",
        modifier = modifier.fillMaxSize()
    ) { step ->
        when (step) {
            SplashStep.SPLASH -> {
                BrandSplashContent(
                    progress = uiState.splashProgress,
                    onTap = { onIntent(SplashIntent.OnNextClicked) }
                )
            }
            SplashStep.ONBOARDING -> {
                val currentPage = uiState.currentOnboardingPage ?: defaultOnboardingPages.first()
                OnboardingContent(
                    page = currentPage,
                    currentPageIndex = uiState.currentPageIndex,
                    pageCount = uiState.pageCount,
                    onIntent = onIntent
                )
            }
        }
    }
}

@Preview(name = "Brand Splash (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun BrandSplashPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK) {
        SplashContainer(
            uiState = SplashUiState(
                step = SplashStep.SPLASH,
                splashProgress = 0.45f
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "Onboarding Step 1 (Light)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun OnboardingStep1LightPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT, appLanguage = AppLanguage.ENGLISH) {
        SplashContainer(
            uiState = SplashUiState(
                step = SplashStep.ONBOARDING,
                currentPageIndex = 0
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "Onboarding Step 1 (Dark)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun OnboardingStep1DarkPreview() {
    ArtopiaTheme(appTheme = AppTheme.DARK, appLanguage = AppLanguage.ENGLISH) {
        SplashContainer(
            uiState = SplashUiState(
                step = SplashStep.ONBOARDING,
                currentPageIndex = 0
            ),
            onIntent = {}
        )
    }
}

@Preview(name = "Onboarding Step 1 (Arabic RTL)", device = "spec:width=380dp,height=800dp,dpi=440")
@Composable
private fun OnboardingStep1ArabicPreview() {
    ArtopiaTheme(appTheme = AppTheme.LIGHT, appLanguage = AppLanguage.ARABIC) {
        SplashContainer(
            uiState = SplashUiState(
                step = SplashStep.ONBOARDING,
                currentPageIndex = 0
            ),
            onIntent = {}
        )
    }
}
