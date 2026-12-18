package com.succotash.browser.html.history

import com.succotash.browser.R
import com.succotash.browser.compose.toRgbHexString
import com.succotash.browser.concurrency.CoroutineDispatchers
import com.succotash.browser.constant.FILE
import com.succotash.browser.database.history.HistoryRepository
import com.succotash.browser.di.GeneratedHtmlDir
import com.succotash.browser.html.HtmlPageFactory
import com.succotash.browser.html.ListPageReader
import com.succotash.browser.html.jsoup.andBuild
import com.succotash.browser.html.jsoup.body
import com.succotash.browser.html.jsoup.clone
import com.succotash.browser.html.jsoup.findId
import com.succotash.browser.html.jsoup.id
import com.succotash.browser.html.jsoup.parse
import com.succotash.browser.html.jsoup.removeElement
import com.succotash.browser.html.jsoup.style
import com.succotash.browser.html.jsoup.tag
import com.succotash.browser.html.jsoup.title
import com.succotash.browser.theme.ThemeProvider
import com.succotash.browser.utils.ThreadSafeFileProvider
import android.app.Application
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import javax.inject.Inject

/**
 * Factory for the history page.
 */
class HistoryPageFactory @Inject constructor(
    private val listPageReader: ListPageReader,
    application: Application,
    private val historyRepository: HistoryRepository,
    private val themeProvider: ThemeProvider,
    private val coroutineDispatchers: CoroutineDispatchers,
    @GeneratedHtmlDir private val generatedHtmlDir: ThreadSafeFileProvider,
) : HtmlPageFactory {

    private val title = application.getString(R.string.action_history)

    override suspend fun buildPage(): String = withContext(coroutineDispatchers.io) {
        val colorScheme = themeProvider.colorScheme()
        val list = historyRepository.lastHundredVisitedHistoryEntries()
        val content = parse(listPageReader.provideHtml()) andBuild {
            title { title }
            style { content ->
                content.replace(
                    "--body-bg: {COLOR}",
                    "--body-bg: #${colorScheme.surface.toRgbHexString()};"
                ).replace(
                    "--divider-color: {COLOR}",
                    "--divider-color: #${colorScheme.outlineVariant.toRgbHexString()};"
                ).replace(
                    "--title-color: {COLOR}",
                    "--title-color: #${colorScheme.onSurface.toRgbHexString()};"
                ).replace(
                    "--subtitle-color: {COLOR}",
                    "--subtitle-color: #${colorScheme.onSurfaceVariant.toRgbHexString()};"
                )
            }
            body {
                val repeatedElement = findId("repeated").removeElement()
                id("content") {
                    list.forEach {
                        appendChild(repeatedElement.clone {
                            tag("a") { attr("href", it.url) }
                            id("title") { text(it.title) }
                            id("url") { text(it.url) }
                        })
                    }
                }
            }
        }

        val page = createHistoryPage()
        FileWriter(page, false).use { it.write(content) }

        "$FILE$page"
    }

    /**
     * Use this observable to immediately delete the history page. This will clear the cached
     * history page that was stored on file.
     *
     * @return a completable that deletes the history page when subscribed to.
     */
    suspend fun deleteHistoryPage(): Unit = withContext(coroutineDispatchers.io) {
        with(createHistoryPage()) {
            if (exists()) {
                delete()
            }
        }
    }

    private suspend fun createHistoryPage(): File {
        val generatedHtml = generatedHtmlDir.file()
        generatedHtml.mkdirs()
        return File(generatedHtml, FILENAME)
    }

    companion object {
        const val FILENAME = "history.html"
    }

}
