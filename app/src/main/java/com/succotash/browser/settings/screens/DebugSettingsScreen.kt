package com.succotash.browser.settings.screens

import com.succotash.browser.R
import com.succotash.browser.preference.DeveloperPreferenceStore
import com.succotash.browser.resources.ResourceProvider
import com.succotash.browser.settings.framework.SettingsFrameworkState
import com.succotash.browser.settings.framework.SettingsSnackBarState
import com.succotash.browser.settings.framework.ToggleState
import javax.inject.Inject

class DebugSettingsScreen @Inject constructor(
    private val resourceProvider: ResourceProvider,
    private val developerPreferenceStore: DeveloperPreferenceStore
) {
    fun createSettingsFrameworkState(): SettingsFrameworkState = SettingsFrameworkState(
        title = resourceProvider.stringResource(R.string.debug_title),
        content = listOf(
            ToggleState(
                title = resourceProvider.stringResource(R.string.debug_leak_canary),
                isChecked = { developerPreferenceStore.useLeakCanary.get() },
                onToggle = {
                    developerPreferenceStore.useLeakCanary.set(it)
                    SettingsSnackBarState(
                        resourceProvider.stringResource(R.string.app_restart)
                    )
                }
            )
        )
    )
}
