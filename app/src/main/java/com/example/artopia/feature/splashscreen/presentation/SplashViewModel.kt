package com.example.artopia.feature.splashscreen.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.artopia.feature.splashscreen.presentation.contract.SplashIntent
import com.example.artopia.feature.splashscreen.presentation.contract.SplashStep
import com.example.artopia.feature.splashscreen.presentation.contract.SplashUiEffect
import com.example.artopia.feature.splashscreen.presentation.contract.SplashUiState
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
class SplashViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    private val _effect = Channel<SplashUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        startSplashTimer()
    }

    fun onIntent(intent: SplashIntent) {
        when (intent) {
            SplashIntent.OnNextClicked -> handleNextClicked()
            SplashIntent.OnSkipClicked -> handleSkipClicked()
            is SplashIntent.OnPageSelected -> handlePageSelected(intent.index)
            SplashIntent.OnSplashCompleted -> handleSplashCompleted()
            SplashIntent.OnRestartFlow -> restartFlow()
        }
    }

    private fun startSplashTimer() {
        viewModelScope.launch {
            // Animate progress smoothly over 2.5 seconds
            val steps = 100
            val stepDelay = 15L
            for (i in 1..steps) {
                delay(stepDelay)
                val progress = i / steps.toFloat()
                _uiState.update { it.copy(splashProgress = progress) }
            }
            onIntent(SplashIntent.OnSplashCompleted)
        }
    }

    private fun handleSplashCompleted() {
        _uiState.update { state ->
            if (state.step == SplashStep.SPLASH) {
                state.copy(
                    step = SplashStep.ONBOARDING,
                    currentPageIndex = 0
                )
            } else {
                state
            }
        }
    }

    private fun handleNextClicked() {
        val currentState = _uiState.value
        when (currentState.step) {
            SplashStep.SPLASH -> {
                _uiState.update {
                    it.copy(
                        step = SplashStep.ONBOARDING,
                        currentPageIndex = 0
                    )
                }
            }
            SplashStep.ONBOARDING -> {
                if (currentState.currentPageIndex < currentState.pageCount - 1) {
                    _uiState.update {
                        it.copy(currentPageIndex = it.currentPageIndex + 1)
                    }
                } else {
                    completeOnboarding()
                }
            }
        }
    }

    private fun handleSkipClicked() {
        completeOnboarding()
    }

    private fun handlePageSelected(index: Int) {
        if (index in 0 until _uiState.value.pageCount) {
            _uiState.update { it.copy(currentPageIndex = index) }
        }
    }

    private fun completeOnboarding() {
        _uiState.update { it.copy(isCompleted = true) }
        viewModelScope.launch {
            _effect.send(SplashUiEffect.NavigateToHome)
        }
    }

    private fun restartFlow() {
        _uiState.value = SplashUiState()
        startSplashTimer()
    }
}
