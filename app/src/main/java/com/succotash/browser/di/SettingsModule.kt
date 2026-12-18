package com.succotash.browser.di

import com.succotash.browser.AppTheme
import com.succotash.browser.concurrency.AppCoroutineScope
import com.succotash.browser.theme.ThemeProvider
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Named

@Module
class SettingsModule {

    @Named("theme")
    @Provides
    fun providesAppThemeStateFlow(
        themeProvider: ThemeProvider,
        appCoroutineScope: AppCoroutineScope,
    ): StateFlow<AppTheme?> = themeProvider.appThemeValues()
        .stateIn(appCoroutineScope, SharingStarted.Eagerly, null)
}
