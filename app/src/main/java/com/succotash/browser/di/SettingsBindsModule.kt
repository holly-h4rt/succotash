package com.succotash.browser.di

import com.succotash.browser.theme.DefaultThemeProvider
import com.succotash.browser.theme.ThemeProvider
import dagger.Binds
import dagger.Module

@Module
interface SettingsBindsModule {

    @Binds
    fun bindsThemeProvider(themeProvider: DefaultThemeProvider): ThemeProvider
}
