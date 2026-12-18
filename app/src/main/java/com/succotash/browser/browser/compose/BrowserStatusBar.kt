package com.succotash.browser.browser.compose

import com.succotash.browser.browser.BrowserComposeState
import com.succotash.browser.browser.BrowserViewState
import com.succotash.browser.compose.StatusBar
import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.StateFlow

@Composable
fun BrowserStatusBar(
    browserComposeState: BrowserComposeState,
    useBlackStatusBarStateFlow: StateFlow<Boolean?>,
) {
    StatusBar(
        paintSurfaceColor = browserComposeState.toolbarVisibility != BrowserViewState.ToolbarVisibility.FIXED,
        useBlackStatusBarStateFlow = useBlackStatusBarStateFlow,
    )
}
