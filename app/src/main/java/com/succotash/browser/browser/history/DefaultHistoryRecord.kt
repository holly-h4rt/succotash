package com.succotash.browser.browser.history

import com.succotash.browser.concurrency.AppCoroutineScope
import com.succotash.browser.database.history.HistoryRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The default history record that records the history in a permanent data store.
 */
class DefaultHistoryRecord @Inject constructor(
    private val historyRepository: HistoryRepository,
    private val appCoroutineScope: AppCoroutineScope,
) : HistoryRecord {
    override fun visit(title: String, url: String) {
        appCoroutineScope.launch {
            historyRepository.visitHistoryEntry(url, title)
        }
    }
}
