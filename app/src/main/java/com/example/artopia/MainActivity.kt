package com.example.artopia

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.artopia.core.preferences.AppLanguage
import com.example.artopia.core.preferences.AppTheme
import com.example.artopia.core.preferences.UserPreferencesRepository
import com.example.artopia.feature.splashscreen.presentation.SplashScreen
import com.example.artopia.ui.theme.ArtopiaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val repository = remember { UserPreferencesRepository(applicationContext) }
            val appTheme by repository.userThemeFlow.collectAsState(initial = AppTheme.SYSTEM)
            val appLanguage by repository.userLanguageFlow.collectAsState(initial = AppLanguage.SYSTEM)

            ArtopiaTheme(
                appTheme = appTheme,
                appLanguage = appLanguage
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SplashScreen(
                        onNavigateToHome = {
                            Toast.makeText(this, "Navigating to Home Gallery...", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}
