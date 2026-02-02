package com.klikbanggai.news.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

// Simple state holder for theme (without DataStore for simplicity)
class ThemeState {
    var isDarkMode by mutableStateOf(false)
        private set
    
    var useSystemTheme by mutableStateOf(true)
        private set
    
    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
        useSystemTheme = false
    }
    
    fun updateDarkMode(dark: Boolean) {
        isDarkMode = dark
        useSystemTheme = false
    }
    
    fun setUseSystemTheme() {
        useSystemTheme = true
    }
}

val LocalThemeState = staticCompositionLocalOf { ThemeState() }
