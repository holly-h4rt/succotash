package com.succotash.browser.browser.compose.sheets

import com.succotash.browser.BrowserUiEvent
import com.succotash.browser.R
import com.succotash.browser.browser.BrowserPresenter
import com.succotash.browser.dialog.DialogItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun PageToolsSheet(
    areAdsAllowed: Boolean,
    shouldShowAdBlockOption: Boolean,
    presenter: BrowserPresenter,
) {
    ListItemSheet(
        title = stringResource(R.string.dialog_tools_title),
        items = listOf(
            DialogItem(
                icon = R.drawable.ic_action_desktop,
                title = R.string.dialog_toggle_desktop,
                isConditionMet = true,
                onClick = { presenter.onEvent(BrowserUiEvent.ToggleDesktopAgentClick) }
            ),
            DialogItem(
                icon = R.drawable.ic_block,
                colorTint = if (areAdsAllowed) {
                    R.color.error_red
                } else {
                    null
                },
                title = if (areAdsAllowed) {
                    R.string.dialog_adblock_enable_for_site
                } else {
                    R.string.dialog_adblock_disable_for_site
                },
                isConditionMet = shouldShowAdBlockOption,
                onClick = { presenter.onEvent(BrowserUiEvent.ToggleAdBlockingClick) }
            )
        ),
        presenter = presenter
    )
}
