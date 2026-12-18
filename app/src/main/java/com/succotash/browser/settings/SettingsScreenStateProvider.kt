package com.succotash.browser.settings

import com.succotash.browser.settings.framework.SettingsFrameworkState
import com.succotash.browser.settings.navigation.SettingsNavigation
import com.succotash.browser.settings.screens.AboutSettingsScreen
import com.succotash.browser.settings.screens.AdBlockSettingsScreen
import com.succotash.browser.settings.screens.AdvancedSettingsScreen
import com.succotash.browser.settings.screens.BookmarkSettingsScreen
import com.succotash.browser.settings.screens.DebugSettingsScreen
import com.succotash.browser.settings.screens.DisplaySettingsScreen
import com.succotash.browser.settings.screens.GeneralSettingsScreen
import com.succotash.browser.settings.screens.PrivacySettingsScreen
import com.succotash.browser.settings.screens.RootSettingsScreen
import javax.inject.Inject

class SettingsScreenStateProvider @Inject constructor(
    private val rootSettingsScreen: RootSettingsScreen,
    private val aboutSettingsScreen: AboutSettingsScreen,
    private val adBlockSettingsScreen: AdBlockSettingsScreen,
    private val advancedSettingsScreen: AdvancedSettingsScreen,
    private val bookmarkSettingsScreen: BookmarkSettingsScreen,
    private val debugSettingsScreen: DebugSettingsScreen,
    private val displaySettingsScreen: DisplaySettingsScreen,
    private val generalSettingsScreen: GeneralSettingsScreen,
    private val privacySettingsScreen: PrivacySettingsScreen,
) {

    fun provideState(
        settingsNavigation: SettingsNavigation
    ): SettingsFrameworkState = when (settingsNavigation) {
        SettingsNavigation.ROOT -> rootSettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.ADBLOCK -> adBlockSettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.GENERAL -> generalSettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.BOOKMARK -> bookmarkSettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.DISPLAY -> displaySettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.PRIVACY -> privacySettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.ADVANCED -> advancedSettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.ABOUT -> aboutSettingsScreen.createSettingsFrameworkState()
        SettingsNavigation.LICENSES -> error("Unsupported")
        SettingsNavigation.DEBUG -> debugSettingsScreen.createSettingsFrameworkState()
    }
}
