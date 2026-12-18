package com.succotash.browser.utils

import com.succotash.browser.concurrency.AppCoroutineScope
import com.succotash.browser.concurrency.CoroutineDispatchers
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Provides deferred thread safe access to a file.
 */
class ThreadSafeFileProvider @AssistedInject constructor(
    appCoroutineScope: AppCoroutineScope,
    private val coroutineDispatchers: CoroutineDispatchers,
    @Assisted private val fileProducer: () -> File
) {

    @AssistedFactory
    interface Factory {
        fun create(fileProducer: () -> File): ThreadSafeFileProvider
    }

    private val file: Deferred<File> = appCoroutineScope.async(coroutineDispatchers.io) {
        fileProducer()
    }

    /**
     * Suspends until the file is available and ensures all directories are created.
     */
    suspend fun file(): File = withContext(coroutineDispatchers.io) {
        file.await().apply {
            mkdirs()
        }
    }
}
