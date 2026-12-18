package com.example.artopia.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.core.preferences.UserPreferencesRepository
import com.example.artopia.navigation.ArtopiaNavHost
import com.example.artopia.ui.theme.ArtopiaTheme

@Composable
fun ArtopiaApp(
    userPreferencesRepository: UserPreferencesRepository,
    modifier: Modifier = Modifier
) {
    val appTheme by userPreferencesRepository.userThemeFlow.collectAsStateWithLifecycle(initialValue = AppTheme.SYSTEM)
    val appLanguage by userPreferencesRepository.userLanguageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.SYSTEM)

    ArtopiaTheme(
        appTheme = appTheme,
        appLanguage = appLanguage
    ) {
        Surface(modifier = modifier.fillMaxSize()) {
            ArtopiaNavHost()
        }
    }
}
