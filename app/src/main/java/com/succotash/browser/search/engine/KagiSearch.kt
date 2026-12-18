package com.succotash.browser.search.engine

import com.succotash.browser.R

/**
 * The Kagi search engine.
 * TODO: Warn that requires login.
 *
 * See TODO: for the icon.
 */
class KagiSearch : BaseSearchEngine(
    "file:///android_asset/kagi.png",
    "https://kagi.com/search?&q=",
    R.string.search_engine_kagi
)
