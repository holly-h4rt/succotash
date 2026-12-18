package com.succotash.browser.settings.screens

import com.succotash.browser.R
import com.succotash.browser.database.bookmark.BookmarkExporter
import com.succotash.browser.database.bookmark.BookmarkRepository
import com.succotash.browser.resources.ResourceProvider
import com.succotash.browser.settings.framework.ClickableOnClick
import com.succotash.browser.settings.framework.ClickableState
import com.succotash.browser.settings.framework.SettingsDialogConfirmationState
import com.succotash.browser.settings.framework.SettingsFrameworkState
import com.succotash.browser.settings.framework.SettingsSnackBarState
import javax.inject.Inject

class BookmarkSettingsScreen @Inject constructor(
    private val resourceProvider: ResourceProvider,
    private val bookmarkExporter: BookmarkExporter,
    private val bookmarkRepository: BookmarkRepository,
) {
    fun createSettingsFrameworkState(): SettingsFrameworkState = SettingsFrameworkState(
        title = resourceProvider.stringResource(R.string.bookmark_settings),
        content = listOf(
            ClickableState(
                title = resourceProvider.stringResource(R.string.export_bookmarks),
                onClick = ClickableOnClick.FileCreator(
                    fileName = "ExportedBookmarks.txt",
                    onCreated = {
                        if (it != null) {
                            ClickableOnClick.Snackbar {
                                val exportFile = bookmarkExporter.exportBookmarksToUri(it)
                                if (exportFile == null) {
                                    SettingsSnackBarState(
                                        resourceProvider.stringResource(R.string.bookmark_export_failure)
                                    )
                                } else {
                                    SettingsSnackBarState(
                                        resourceProvider.stringResource(
                                            R.string.bookmark_export_path
                                        ) + " $exportFile"
                                    )
                                }
                            }
                        } else {
                            ClickableOnClick.Snackbar {
                                SettingsSnackBarState(resourceProvider.stringResource(R.string.action_message_canceled))
                            }
                        }
                    }
                )
            ),
            ClickableState(
                title = resourceProvider.stringResource(R.string.import_backup),
                onClick = ClickableOnClick.FileChooser(
                    mimeType = "text/*",
                    onSelected = {
                        if (it != null) {
                            ClickableOnClick.Snackbar {
                                val imported = bookmarkExporter.importBookmarksFromUri(it)
                                if (imported == null) {
                                    SettingsSnackBarState(
                                        resourceProvider.stringResource(R.string.import_bookmark_error)
                                    )
                                } else {
                                    SettingsSnackBarState(
                                        "${imported.size} " + resourceProvider.stringResource(
                                            R.string.message_import
                                        )
                                    )
                                }
                            }
                        } else {
                            ClickableOnClick.Snackbar {
                                SettingsSnackBarState(resourceProvider.stringResource(R.string.action_message_canceled))
                            }
                        }
                    }
                )
            ),
            ClickableState(
                title = resourceProvider.stringResource(R.string.action_delete_all_bookmarks),
                onClick = ClickableOnClick.Confirmation(
                    produceState = {
                        SettingsDialogConfirmationState(
                            title = resourceProvider.stringResource(R.string.action_delete),
                            message = resourceProvider.stringResource(R.string.action_delete_all_bookmarks),
                            negativeAction = resourceProvider.stringResource(R.string.no),
                            positiveAction = resourceProvider.stringResource(R.string.yes),
                        )
                    },
                    onConfirmed = {
                        ClickableOnClick.Action {
                            if (it) {
                                bookmarkRepository.deleteAllBookmarks()
                            }
                        }
                    }
                )
            )
        )
    )
}
