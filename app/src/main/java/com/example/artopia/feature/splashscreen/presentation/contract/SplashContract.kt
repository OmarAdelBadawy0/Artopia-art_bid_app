package com.example.artopia.feature.splashscreen.presentation.contract

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.example.artopia.R

enum class SplashStep {
    SPLASH,
    ONBOARDING
}

@Immutable
data class OnboardingPage(
    val id: Int,
    @param:StringRes val headlineRes: Int,
    @param:StringRes val subtitleRes: Int,
    @param:DrawableRes val imageRes: Int,
    @param:StringRes val badgeRes: Int? = null
)

@Immutable
data class SplashUiState(
    val step: SplashStep = SplashStep.SPLASH,
    val currentPageIndex: Int = 0,
    val splashProgress: Float = 0.35f,
    val onboardingPages: List<OnboardingPage> = defaultOnboardingPages,
    val isCompleted: Boolean = false
) {
    val pageCount: Int get() = onboardingPages.size
    val currentOnboardingPage: OnboardingPage?
        get() = onboardingPages.getOrNull(currentPageIndex)
}

val defaultOnboardingPages = listOf(
    OnboardingPage(
        id = 1,
        headlineRes = R.string.onboarding_1_title,
        subtitleRes = R.string.onboarding_1_subtitle,
        imageRes = R.drawable.onboarding_art_1_portrait,
        badgeRes = R.string.badge_masterpieces
    ),
    OnboardingPage(
        id = 2,
        headlineRes = R.string.onboarding_2_title,
        subtitleRes = R.string.onboarding_2_subtitle,
        imageRes = R.drawable.onboarding_art_2_sculpture,
        badgeRes = R.string.badge_curated
    ),
    OnboardingPage(
        id = 3,
        headlineRes = R.string.onboarding_3_title,
        subtitleRes = R.string.onboarding_3_subtitle,
        imageRes = R.drawable.onboarding_art_3_abstract,
        badgeRes = R.string.badge_exclusives
    )
)

sealed interface SplashIntent {
    data object OnNextClicked : SplashIntent
    data object OnSkipClicked : SplashIntent
    data class OnPageSelected(val index: Int) : SplashIntent
    data object OnSplashCompleted : SplashIntent
    data object OnRestartFlow : SplashIntent
}

sealed interface SplashUiEffect {
    data object NavigateToHome : SplashUiEffect
    data class ShowMessage(val message: String) : SplashUiEffect
}
