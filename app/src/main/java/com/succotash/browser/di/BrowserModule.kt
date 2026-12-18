package com.succotash.browser.di

import com.succotash.browser.AppTheme
import com.succotash.browser.browser.BrowserContract
import com.succotash.browser.browser.history.DefaultHistoryRecord
import com.succotash.browser.browser.history.HistoryRecord
import com.succotash.browser.browser.history.NoOpHistoryRecord
import com.succotash.browser.browser.notification.DefaultTabCountNotifier
import com.succotash.browser.browser.notification.IncognitoTabCountNotifier
import com.succotash.browser.browser.notification.TabCountNotifier
import com.succotash.browser.browser.search.IntentExtractor
import com.succotash.browser.browser.tab.bundle.BundleStore
import com.succotash.browser.browser.tab.bundle.DefaultBundleStore
import com.succotash.browser.browser.tab.bundle.IncognitoBundleStore
import com.succotash.browser.concurrency.AppCoroutineScope
import com.succotash.browser.shortcuts.DefaultShortcutGenerator
import com.succotash.browser.shortcuts.LegacyShortcutGenerator
import com.succotash.browser.shortcuts.ShortcutGenerator
import com.succotash.browser.theme.ThemeProvider
import android.content.Intent
import android.os.Build
import dagger.Module
import dagger.Provides
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Named
import javax.inject.Provider

/**
 * Constructs dependencies for the browser scope.
 */
@Module
class BrowserModule {

    @Provides
    @InitialAction
    fun providesInitialUrl(
        @InitialIntent initialIntent: Intent?,
        intentExtractor: IntentExtractor
    ): BrowserContract.Action? = intentExtractor.extractUrlFromIntent(initialIntent)

    @Provides
    fun providesHistoryRecord(
        @IncognitoMode incognitoMode: Boolean,
        defaultHistoryRecord: DefaultHistoryRecord
    ): HistoryRecord = if (incognitoMode) {
        NoOpHistoryRecord
    } else {
        defaultHistoryRecord
    }

    @Provides
    fun providesTabCountNotifier(
        @IncognitoMode incognitoMode: Boolean,
        incognitoTabCountNotifier: Provider<IncognitoTabCountNotifier>
    ): TabCountNotifier = if (incognitoMode && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        incognitoTabCountNotifier.get()
    } else {
        DefaultTabCountNotifier
    }

    @Provides
    fun providesShortcutGenerator(
        legacyShortcutGenerator: Provider<LegacyShortcutGenerator>,
        defaultShortcutGenerator: Provider<DefaultShortcutGenerator>,
    ): ShortcutGenerator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        defaultShortcutGenerator.get()
    } else {
        legacyShortcutGenerator.get()
    }

    @Provides
    fun providesBundleStore(
        @IncognitoMode incognitoMode: Boolean,
        defaultBundleStore: DefaultBundleStore
    ): BundleStore = if (incognitoMode) {
        IncognitoBundleStore
    } else {
        defaultBundleStore
    }

    @Named("theme")
    @BrowserScope
    @Provides
    fun providesAppThemeStateFlow(
        themeProvider: ThemeProvider,
        appCoroutineScope: AppCoroutineScope,
    ): StateFlow<AppTheme?> = themeProvider.appThemeValues()
        .stateIn(appCoroutineScope, SharingStarted.Eagerly, null)
}
