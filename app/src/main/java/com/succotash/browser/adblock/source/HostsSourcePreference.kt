package com.succotash.browser.adblock.source

import com.succotash.browser.preference.IntEnum

/**
 * The available hosts source options.
 */
enum class HostsSourcePreference(override val value: Int) : IntEnum {
    DEFAULT(0),
    LOCAL(1),
    REMOTE(2)
}
