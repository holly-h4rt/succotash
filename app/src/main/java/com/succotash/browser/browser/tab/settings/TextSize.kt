package com.succotash.browser.browser.tab.settings

import com.succotash.browser.preference.IntEnum

/**
 * The text sizes supported by the browser.
 */
enum class TextSize(override val value: Int) : IntEnum {
    X_SMALL(5),
    SMALL(4),
    MEDIUM(3),
    LARGE(2),
    X_LARGE(1),
    XX_LARGE(0)
}
