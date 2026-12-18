package com.succotash.browser.html.homepage

import com.succotash.browser.R
import com.succotash.browser.compose.toRgbHexString
import com.succotash.browser.concurrency.CoroutineDispatchers
import com.succotash.browser.constant.FILE
import com.succotash.browser.constant.UTF8
import com.succotash.browser.di.GeneratedHtmlDir
import com.succotash.browser.html.HtmlPageFactory
import com.succotash.browser.html.jsoup.andBuild
import com.succotash.browser.html.jsoup.body
import com.succotash.browser.html.jsoup.charset
import com.succotash.browser.html.jsoup.id
import com.succotash.browser.html.jsoup.parse
import com.succotash.browser.html.jsoup.style
import com.succotash.browser.html.jsoup.tag
import com.succotash.browser.html.jsoup.title
import com.succotash.browser.search.SearchEngineProvider
import com.succotash.browser.theme.ThemeProvider
import com.succotash.browser.utils.ThreadSafeFileProvider
import android.app.Application
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileWriter
import javax.inject.Inject

/**
 * A factory for the home page.
 */
class HomePageFactory @Inject constructor(
    application: Application,
    private val searchEngineProvider: SearchEngineProvider,
    private val homePageReader: HomePageReader,
    private val themeProvider: ThemeProvider,
    private val coroutineDispatchers: CoroutineDispatchers,
    @GeneratedHtmlDir private val generatedHtmlDir: ThreadSafeFileProvider,
) : HtmlPageFactory {

    private val title = application.getString(R.string.home)

    override suspend fun buildPage(): String = withContext(coroutineDispatchers.io) {
        val colorScheme = themeProvider.colorScheme()
        val (iconUrl, queryUrl, _) = searchEngineProvider.provideSearchEngine()
        val content = parse(homePageReader.provideHtml()) andBuild {
            title { title }
            style { content ->
                content.replace(
                    "--body-bg: {COLOR}",
                    "--body-bg: #${colorScheme.surface.toRgbHexString()};"
                ).replace(
                    "--box-bg: {COLOR}",
                    "--box-bg: #${colorScheme.surfaceContainer.toRgbHexString()};"
                ).replace(
                    "--box-txt: {COLOR}",
                    "--box-txt: #${colorScheme.onSurfaceVariant.toRgbHexString()};"
                )
            }
            charset { UTF8 }
            body {
                id("image_url") { attr("src", iconUrl) }
                tag("script") {
                    html(
                        html()
                            .replace($$"${BASE_URL}", queryUrl)
                            .replace("&", "\\u0026")
                    )
                }
            }
        }
        val page = createHomePage()
        FileWriter(page, false).use {
            it.write(content)
        }

        "$FILE$page"
    }

    /**
     * Create the home page file.
     */
    private suspend fun createHomePage(): File {
        val generatedHtml = generatedHtmlDir.file()
        generatedHtml.mkdirs()
        return File(generatedHtml, FILENAME)
    }

    companion object {

        const val FILENAME = "homepage.html"

    }

}
