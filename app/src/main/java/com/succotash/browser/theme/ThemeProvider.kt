package com.succotash.browser.theme

import com.succotash.browser.AppTheme
import androidx.compose.material3.ColorScheme
import kotlinx.coroutines.flow.Flow

/**
 * Provides the current app theme.
 */
interface ThemeProvider {

    /**
     * Emit the current [AppTheme] and all changes to it.
     */
    fun appThemeValues(): Flow<AppTheme>

    /**
     * The current app theme.
     */
    suspend fun appTheme(): AppTheme

    /**
     * The current app color scheme.
     */
    suspend fun colorScheme(): ColorScheme

}
