package com.succotash.browser.search.suggestions

import com.succotash.browser.concurrency.FakeCoroutineDispatchers
import com.succotash.browser.log.NoOpLogger
import com.succotash.browser.resources.FakeResourceProvider
import com.succotash.browser.unimplemented
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runTest
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import java.util.Locale

/**
 * Unit tests for [GoogleSuggestionsModel].
 */
class GoogleSuggestionsModelTest {

    private val httpClient = CompletableDeferred(OkHttpClient.Builder().build())
    private val requestFactory = object : RequestFactory {
        override fun createSuggestionsRequest(httpUrl: HttpUrl, encoding: String) = unimplemented()
    }

    @Test
    fun `verify query url`() = runTest {
        val suggestionsModel = GoogleSuggestionsModel(
            httpClient,
            requestFactory,
            Locale.ROOT,
            FakeResourceProvider(),
            NoOpLogger(),
            FakeCoroutineDispatchers(testScheduler)
        )

        (0..100).forEach {
            val result =
                "https://suggestqueries.google.com/complete/search?output=toolbar&hl=$it&q=$it"

            assertThat(suggestionsModel.createQueryUrl(it.toString(), it.toString())).isEqualTo(
                result.toHttpUrlOrNull()
            )
        }
    }
}
