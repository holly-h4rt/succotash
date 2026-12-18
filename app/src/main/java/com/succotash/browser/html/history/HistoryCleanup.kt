package com.succotash.browser.html.history

import com.succotash.browser.concurrency.CoroutineDispatchers
import com.succotash.browser.migration.Cleanup
import android.app.Application
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Cleans up the old storage space for the history pages on versions 102 and under.
 */
class HistoryCleanup @Inject constructor(
    private val application: Application,
    private val coroutineDispatchers: CoroutineDispatchers,
) : Cleanup.Action {
    override val fixedInVersionCode: Int = 103

    override suspend fun execute() {
        withContext(coroutineDispatchers.io) {
            application.filesDir.listFiles()
                ?.filter { it.endsWith(HistoryPageFactory.FILENAME) }
                ?.forEach(File::delete)
        }
    }
}
