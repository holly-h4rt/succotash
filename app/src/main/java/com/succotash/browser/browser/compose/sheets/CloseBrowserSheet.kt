package com.succotash.browser.browser.compose.sheets

import com.succotash.browser.R
import com.succotash.browser.browser.BrowserContract
import com.succotash.browser.browser.BrowserPresenter
import com.succotash.browser.dialog.DialogItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource

@Composable
fun CloseBrowserSheet(
    presenter: BrowserPresenter,
    onClick: (BrowserContract.CloseTabEvent) -> Unit
) {
    ListItemSheet(
        title = stringResource(R.string.dialog_title_close_browser),
        items = listOf(
            DialogItem(title = R.string.close_tab) {
                onClick(BrowserContract.CloseTabEvent.CLOSE_CURRENT)
            },
            DialogItem(title = R.string.close_other_tabs) {
                onClick(BrowserContract.CloseTabEvent.CLOSE_OTHERS)
            },
            DialogItem(title = R.string.close_all_tabs) {
                onClick(BrowserContract.CloseTabEvent.CLOSE_ALL)
            },
        ),
        presenter = presenter
    )
}
