package com.succotash.browser.di

import com.succotash.browser.browser.BrowserContract
import com.succotash.browser.browser.BrowserNavigator
import com.succotash.browser.browser.cleanup.DelegatingExitCleanup
import com.succotash.browser.browser.cleanup.ExitCleanup
import com.succotash.browser.browser.tab.TabsRepository
import com.succotash.browser.theme.DefaultThemeProvider
import com.succotash.browser.theme.ThemeProvider
import android.app.Activity
import androidx.fragment.app.FragmentActivity
import dagger.Binds
import dagger.Module

/**
 * Binds implementations to interfaces for the browser scope.
 */
@Module
interface BrowserBindsModule {

    @Binds
    fun bindsActivity(fragmentActivity: FragmentActivity): Activity

    @Binds
    fun bindsBrowserModel(tabsRepository: TabsRepository): BrowserContract.Model

    @Binds
    fun bindsBrowserNavigator(browserNavigator: BrowserNavigator): BrowserContract.Navigator

    @Binds
    fun bindsExitCleanup(delegatingExitCleanup: DelegatingExitCleanup): ExitCleanup

    @Binds
    fun bindsThemeProvider(themeProvider: DefaultThemeProvider): ThemeProvider
}
