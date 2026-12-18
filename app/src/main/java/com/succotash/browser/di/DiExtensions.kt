package com.succotash.browser.di

import com.succotash.browser.BrowserApp
import android.content.Context

/**
 * The [AppComponent] attached to the application [Context].
 */
val Context.injector: AppComponent
    get() = (applicationContext as BrowserApp).applicationComponent

