package com.example.artopia.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK
}

enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.find { it.code == code } ?: SYSTEM
        }
    }
}

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val APP_THEME = stringPreferencesKey("app_theme")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val userThemeFlow: Flow<AppTheme> = context.userPreferencesDataStore.data.map { preferences ->
        val themeName = preferences[PreferencesKeys.APP_THEME] ?: AppTheme.SYSTEM.name
        runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.SYSTEM)
    }

    val userLanguageFlow: Flow<AppLanguage> = context.userPreferencesDataStore.data.map { preferences ->
        val langCode = preferences[PreferencesKeys.APP_LANGUAGE] ?: AppLanguage.SYSTEM.code
        AppLanguage.fromCode(langCode)
    }

    suspend fun setTheme(theme: AppTheme) {
        context.userPreferencesDataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_THEME] = theme.name
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.userPreferencesDataStore.edit { preferences ->
            preferences[PreferencesKeys.APP_LANGUAGE] = language.code
        }
    }
}
