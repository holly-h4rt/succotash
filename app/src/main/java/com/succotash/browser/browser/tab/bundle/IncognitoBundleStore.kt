package com.succotash.browser.browser.tab.bundle

import com.succotash.browser.browser.tab.FreezableInitializer
import com.succotash.browser.browser.tab.TabModel

/**
 * A bundle store implementation that no-ops for incognito mode.
 */
object IncognitoBundleStore : BundleStore {
    override suspend fun save(tabs: List<TabModel>) = Unit

    override suspend fun retrieve(): List<FreezableInitializer> = emptyList()

    override suspend fun deleteAll() = Unit
}
