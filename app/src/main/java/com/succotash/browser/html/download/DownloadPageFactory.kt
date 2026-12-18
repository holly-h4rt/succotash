package com.succotash.browser.html.download

import com.succotash.browser.R
import com.succotash.browser.compose.toRgbHexString
import com.succotash.browser.concurrency.CoroutineDispatchers
import com.succotash.browser.constant.FILE
import com.succotash.browser.database.downloads.DownloadEntry
import com.succotash.browser.database.downloads.DownloadsRepository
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
 * The factory for the downloads page.
 */
class DownloadPageFactory @Inject constructor(
    private val application: Application,
    private val manager: DownloadsRepository,
    private val listPageReader: ListPageReader,
    private val themeProvider: ThemeProvider,
    private val coroutineDispatchers: CoroutineDispatchers,
    @GeneratedHtmlDir private val generatedHtmlDir: ThreadSafeFileProvider,
) : HtmlPageFactory {

    override suspend fun buildPage(): String = withContext(coroutineDispatchers.io) {
        val colorScheme = themeProvider.colorScheme()
        val downloads = manager.getAllDownloads()
        val content = parse(listPageReader.provideHtml()) andBuild {
            title { application.getString(R.string.action_downloads) }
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
                val repeatableElement = findId("repeated").removeElement()
                id("content") {
                    downloads.forEach { download ->
                        appendChild(repeatableElement.clone {
                            tag("a") { attr("href", download.location) }
                            id("title") { text(createFileTitle(download)) }
                            id("url") { text(download.url) }
                        })
                    }
                }
            }
        }
        val page = createDownloadsPageFile()
        FileWriter(page, false).use { it.write(content) }

        "$FILE$page"
    }

    private suspend fun createDownloadsPageFile(): File {
        val generatedHtml = generatedHtmlDir.file()
        generatedHtml.mkdirs()
        return File(generatedHtml, FILENAME)
    }

    private fun createFileTitle(downloadItem: DownloadEntry): String {
        val contentSize = if (downloadItem.contentSize.isNotBlank()) {
            "[${downloadItem.contentSize}]"
        } else {
            ""
        }

        return "${downloadItem.title} $contentSize"
    }

    companion object {

        const val FILENAME = "downloads.html"

    }

}
